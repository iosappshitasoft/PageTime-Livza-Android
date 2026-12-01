package com.cashgate.chobi.meishe.recorder;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.cashgate.chobi.meishe.MeisheFilterCatalog;
import com.cashgate.chobi.meishe.MeisheRemoteFilterDownloader;
import com.cashgate.chobi.meishe.MeisheRemoteFilterRegistry;
import com.cashgate.chobi.model.GetFilterResponse;
import com.meicam.effect.sdk.NvsEffectRenderCore;
import com.meicam.effect.sdk.NvsEffectSdkContext;
import com.meicam.effect.sdk.NvsVideoEffect;
import com.meicam.sdk.NvsAssetPackageManager;
import com.meicam.sdk.NvsRational;
import com.meicam.sdk.NvsVideoResolution;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Minimal Meishe EffectSDK engine for GPUCameraRecorder pipeline (GlFilter).
 *
 * This is intentionally separate from {@code MeisheEffectsHelper} (do not modify that file).
 */
public final class MeisheRecorderEffectEngine {
    private static final String TAG = "MeisheRecEngine";
    private static final String LICENSE_ASSET_PATH = "assets:/36034-1874-da643cef398fe434e79c802f93fabeb0.lic";

    /**
     * IMPORTANT (stability):
     * Some Meicam objects crash if their native finalizers run on FinalizerDaemon (wrong thread / no EGL context),
     * and some builds also crash if we explicitly destroy them after EGL has already been torn down.
     *
     * For the recorder pipeline we prioritize stability: keep old instances strongly referenced for process
     * lifetime to prevent finalization, and avoid explicit destroy/cleanup calls during shutdown/retry.
     */
    private static final ConcurrentLinkedQueue<Object> FINALIZER_GUARD = new ConcurrentLinkedQueue<>();

    private static volatile MeisheRecorderEffectEngine instance;

    public static MeisheRecorderEffectEngine getInstance() {
        if (instance == null) {
            synchronized (MeisheRecorderEffectEngine.class) {
                if (instance == null) {
                    instance = new MeisheRecorderEffectEngine();
                }
            }
        }
        return instance;
    }

    private final Object lock = new Object();
    private volatile boolean inited = false;
    private NvsEffectSdkContext sdk;

    /**
     * EffectRenderCore must not be shared across GL threads.
     * GPUCameraRecorder may render preview and encoder on different GL threads.
     *
     * Keep one render-core per calling thread to avoid "MRAA wrong thread" and native crashes.
     */
    private static final class CoreState {
        NvsEffectRenderCore core;
        java.lang.reflect.Method renderEffectMethod;
        boolean renderEffectMethodLookupFailedLogged;
    }

    private final ThreadLocal<CoreState> coreStateTL = new ThreadLocal<>();

    /** cache: selection value -> installed package id (or UUID) */
    private final Map<String, String> videoFxPackageIdCache = new ConcurrentHashMap<>();

    private MeisheRecorderEffectEngine() {}

    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());

    public void ensureInit(Context context) {
        if (inited) return;
        synchronized (lock) {
            if (inited) return;
            try {
                sdk = NvsEffectSdkContext.init(context.getApplicationContext(), LICENSE_ASSET_PATH, 0);
                if (sdk == null) {
                    Log.e(TAG, "NvsEffectSdkContext init failed");
                    return;
                }
                inited = true;
                Log.d(TAG, "✅ Meishe recorder engine ready");
            } catch (Throwable t) {
                Log.e(TAG, "ensureInit failed", t);
            }
        }
    }

    public boolean isReady() {
        return inited && sdk != null;
    }

    private CoreState state() {
        CoreState s = coreStateTL.get();
        if (s == null) {
            s = new CoreState();
            coreStateTL.set(s);
        }
        return s;
    }

    private boolean ensureCoreOnCurrentGlThread() {
        if (sdk == null) return false;
        final CoreState s = state();
        if (s.core != null) return true;
        try {
            NvsEffectRenderCore c = sdk.createEffectRenderCore();
            if (c != null) {
                c.initialize(0);
                s.core = c;
                s.renderEffectMethod = null;
                s.renderEffectMethodLookupFailedLogged = false;
                // Pin for process lifetime: encoder GL thread often exits right after stop without
                // dropCoreForCurrentThread(); otherwise core can be GC'd → FinalizerDaemon SIGSEGV.
                try {
                    FINALIZER_GUARD.add(c);
                } catch (Throwable ignored) {
                }
                Log.d(TAG, "✅ EffectRenderCore created on GL thread");
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "ensureCoreOnCurrentGlThread: " + t.getMessage());
        }
        return false;
    }

    private void dropCoreOnCurrentThread() {
        try {
            final CoreState s = state();
            NvsEffectRenderCore c = s.core;
            s.core = null;
            s.renderEffectMethod = null;
            s.renderEffectMethodLookupFailedLogged = false;
            if (c != null) {
                // Do NOT explicitly destroy/cleanup here. If EGL is already gone, Meicam may crash or
                // log "Cleanup() was not called..." and later SIGSEGV on FinalizerDaemon.
                // Keep a strong reference so the finalizer won't run.
                try {
                    FINALIZER_GUARD.add(c);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Drop the EffectRenderCore for the calling thread.
     * Must be called on the same GL thread that created/used the core.
     */
    public void dropCoreForCurrentThread() {
        dropCoreOnCurrentThread();
    }

    @Nullable
    public NvsVideoEffect buildVideoFxForSelection(Context context, String selection, int frameW, int frameH) {
        if (selection == null || selection.isEmpty() || "None".equalsIgnoreCase(selection)) {
            return null;
        }
        ensureInit(context);
        if (!isReady()) {
            return null;
        }
        try {
            // Must be on GL thread / active EGL context.
            if (!ensureCoreOnCurrentGlThread()) {
                return null;
            }
            final String pkgId = ensureVideoFxInstalledOnMainThread(context, selection);
            if (pkgId == null || pkgId.isEmpty()) {
                return null;
            }
            // Some Meicam builds enforce "main thread" for createVideoEffect; create on main and
            // render with a GL-thread-created EffectRenderCore.
            return createVideoEffectOnMainThread(pkgId);
        } catch (Throwable t) {
            Log.w(TAG, "buildVideoFxForSelection: " + t.getMessage());
            return null;
        }
    }

    @Nullable
    private NvsVideoEffect createVideoEffectOnMainThread(String pkgId) {
        if (sdk == null || pkgId == null || pkgId.isEmpty()) {
            return null;
        }
        final NvsVideoEffect[] out = new NvsVideoEffect[1];
        final CountDownLatch latch = new CountDownLatch(1);
        MAIN.post(() -> {
            try {
                // Use the same aspect as the live pipeline (MeisheEffectsHelper): many packaged "post"
                // / animated packs expect 9:16.
                out[0] = sdk.createVideoEffect(pkgId, new NvsRational(9, 16), true);
            } catch (Throwable t) {
                Log.w(TAG, "createVideoEffectOnMainThread: " + t.getMessage());
                out[0] = null;
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return out[0];
    }

    public int renderVideoFx(NvsVideoEffect fx, int inTex, int outTex, int w, int h, long timeMs) {
        if (!isReady() || fx == null) return -1;
        try {
            if (!ensureCoreOnCurrentGlThread()) {
                return -1;
            }
            final CoreState s = state();
            final NvsEffectRenderCore localCore = s.core;
            if (localCore == null) return -1;
            NvsVideoResolution res = new NvsVideoResolution();
            res.imageWidth = w;
            res.imageHeight = h;
            res.imagePAR = new NvsRational(1, 1);
            int r = invokeRenderEffectCompat(s, localCore, fx, inTex, res, outTex, timeMs, 0);
            if (r != 0) {
                // Common failure when EGL context changed: recreate core and retry once.
                dropCoreOnCurrentThread();
                if (ensureCoreOnCurrentGlThread()) {
                    final CoreState s2 = state();
                    final NvsEffectRenderCore localCore2 = s2.core;
                    if (localCore2 != null) {
                        r = invokeRenderEffectCompat(s2, localCore2, fx, inTex, res, outTex, timeMs, 0);
                    }
                }
            }
            return r;
        } catch (Throwable t) {
            Log.w(TAG, "renderVideoFx: " + t.getMessage());
            return -1;
        }
    }

    /**
     * Meishe SDK jars differ across versions (some use NvsEffect parameter, some overload signatures).
     * Use reflection so this module compiles against the current jar.
     */
    private int invokeRenderEffectCompat(CoreState s,
                                        NvsEffectRenderCore core,
                                        Object fx,
                                        int inTex,
                                        NvsVideoResolution res,
                                        int outTex,
                                        long timeMs,
                                        int flags) {
        if (core == null || fx == null || s == null) {
            return -1;
        }
        try {
            java.lang.reflect.Method m = s.renderEffectMethod;
            if (m == null) {
                // Prefer the common 6-arg renderEffect(Effect, int, NvsVideoResolution, int, long, int flags)
                for (java.lang.reflect.Method mm : core.getClass().getMethods()) {
                    if (!"renderEffect".equals(mm.getName())) continue;
                    Class<?>[] p = mm.getParameterTypes();
                    if (p == null || p.length != 6) continue;
                    // (effect, int, NvsVideoResolution, int, long, int)
                    if (p[1] == int.class
                            && p[2] != null
                            && "com.meicam.sdk.NvsVideoResolution".equals(p[2].getName())
                            && p[3] == int.class
                            && p[4] == long.class
                            && p[5] == int.class) {
                        s.renderEffectMethod = mm;
                        m = mm;
                        break;
                    }
                }
                if (m == null) {
                    // Fallback: some SDKs had 5-arg renderEffect without flags.
                    for (java.lang.reflect.Method mm : core.getClass().getMethods()) {
                        if (!"renderEffect".equals(mm.getName())) continue;
                        Class<?>[] p = mm.getParameterTypes();
                        if (p == null || p.length != 5) continue;
                        if (p[1] == int.class
                                && p[2] != null
                                && "com.meicam.sdk.NvsVideoResolution".equals(p[2].getName())
                                && p[3] == int.class
                                && p[4] == long.class) {
                            s.renderEffectMethod = mm;
                            m = mm;
                            break;
                        }
                    }
                }
            }
            if (m == null) {
                if (!s.renderEffectMethodLookupFailedLogged) {
                    s.renderEffectMethodLookupFailedLogged = true;
                    Log.w(TAG, "renderEffect method not found via reflection");
                }
                return -1;
            }
            Object r;
            if (m.getParameterTypes().length == 6) {
                r = m.invoke(core, fx, inTex, res, outTex, timeMs, flags);
            } else {
                r = m.invoke(core, fx, inTex, res, outTex, timeMs);
            }
            if (r instanceof Integer) {
                return (Integer) r;
            }
            // Some versions may return void; treat as success.
            return 0;
        } catch (Throwable t) {
            Log.w(TAG, "invokeRenderEffectCompat: " + t.getMessage());
            return -1;
        }
    }

    @Nullable
    private String ensureVideoFxInstalledOnMainThread(Context context, String selection) throws Exception {
        String cached = videoFxPackageIdCache.get(selection);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        final Context appCtx = context.getApplicationContext();
        final String[] out = new String[1];
        final Throwable[] errOut = new Throwable[1];
        final CountDownLatch latch = new CountDownLatch(1);
        MAIN.post(() -> {
            try {
                out[0] = ensureVideoFxInstalledInternal(appCtx, selection);
            } catch (Throwable t) {
                errOut[0] = t;
            } finally {
                latch.countDown();
            }
        });
        try {
            latch.await(8, TimeUnit.SECONDS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
        if (errOut[0] != null) {
            if (errOut[0] instanceof Exception) {
                throw (Exception) errOut[0];
            }
            throw new Exception(errOut[0]);
        }
        return out[0];
    }

    @Nullable
    private String ensureVideoFxInstalledInternal(Context context, String selection) throws Exception {
        String cached = videoFxPackageIdCache.get(selection);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        NvsAssetPackageManager pkgMgr = sdk.getAssetPackageManager();
        if (pkgMgr == null) {
            return null;
        }

        String outId;
        if (selection.startsWith("meisheremote:")) {
            String key = selection.substring("meisheremote:".length()).trim();
            GetFilterResponse.FilterItem item = MeisheRemoteFilterRegistry.get(key);
            if (item == null) {
                return null;
            }
            MeisheRemoteFilterDownloader.ensureDownloaded(context.getApplicationContext(), item);
            File dir = MeisheRemoteFilterDownloader.getLocalRootDir(context.getApplicationContext(), item);
            if (dir == null || !dir.isDirectory()) {
                return null;
            }
            File lic = firstFileWithSuffix(dir, ".lic");
            String licPath = lic != null ? lic.getAbsolutePath() : "";
            StringBuilder outPkgId = new StringBuilder();
            File videofxForId = firstFileWithSuffix(dir, ".videofx");
            String uuidFromInfo = readUuidFromInfoJson(dir);

            // Prefer folder-based install so animated packs can load extra resources.
            int err = pkgMgr.installAssetPackage(
                    dir.getAbsolutePath(),
                    licPath,
                    NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                    true,
                    outPkgId);
            if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                    && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                // Fallback: install the single .videofx file.
                if (videofxForId == null) {
                    Log.w(TAG, "Remote filter missing .videofx in " + dir);
                    return null;
                }
                outPkgId = new StringBuilder();
                err = pkgMgr.installAssetPackage(
                        videofxForId.getAbsolutePath(),
                        licPath,
                        NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                        true,
                        outPkgId);
            }
            if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                    && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                Log.w(TAG, "Remote videofx install failed err=" + err);
                return null;
            }
            outId = outPkgId.length() > 0 ? outPkgId.toString() : "";
            if ((outId == null || outId.isEmpty()) && videofxForId != null) {
                try {
                    String realId = pkgMgr.getAssetPackageIdFromAssetPackageFilePath(videofxForId.getAbsolutePath());
                    if (realId != null && !realId.trim().isEmpty()) {
                        outId = realId.trim();
                    }
                } catch (Throwable ignored) {
                }
            }
            if ((outId == null || outId.isEmpty()) && uuidFromInfo != null && !uuidFromInfo.isEmpty()) {
                outId = uuidFromInfo;
            }
        } else {
            // Packaged asset folder name (e.g. meishefilter_butterfly)
            String folder = MeisheFilterCatalog.resolveCanonicalAssetFolder(context, selection);
            File cacheDir = new File(context.getCacheDir(), "meishe_videofx");
            if (!cacheDir.exists()) cacheDir.mkdirs();
            File internalDir = new File(cacheDir, folder.replace('/', '_'));
            // Copy full folder so animated packs have their extra assets available.
            copyAssetDirFully(context, folder, internalDir);
            File lic = firstFileWithSuffix(internalDir, ".lic");
            String licPath = lic != null ? lic.getAbsolutePath() : "";
            StringBuilder outPkgId = new StringBuilder();
            File videofxForId = firstFileWithSuffix(internalDir, ".videofx");
            String uuidFromInfo = readUuidFromInfoJson(internalDir);
            // Prefer folder-based install.
            int err = pkgMgr.installAssetPackage(
                    internalDir.getAbsolutePath(),
                    licPath,
                    NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                    true,
                    outPkgId);
            if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                    && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                // Fallback to installing the .videofx file in the copied dir.
                if (videofxForId == null) {
                    Log.w(TAG, "Packaged filter missing .videofx in assets folder=" + folder);
                    return null;
                }
                outPkgId = new StringBuilder();
                err = pkgMgr.installAssetPackage(
                        videofxForId.getAbsolutePath(),
                        licPath,
                        NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                        true,
                        outPkgId);
            }
            if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                    && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                Log.w(TAG, "Packaged videofx install failed err=" + err);
                return null;
            }
            outId = outPkgId.length() > 0 ? outPkgId.toString() : "";
            if ((outId == null || outId.isEmpty()) && videofxForId != null) {
                try {
                    String realId = pkgMgr.getAssetPackageIdFromAssetPackageFilePath(videofxForId.getAbsolutePath());
                    if (realId != null && !realId.trim().isEmpty()) {
                        outId = realId.trim();
                    }
                } catch (Throwable ignored) {
                }
            }
            if ((outId == null || outId.isEmpty()) && uuidFromInfo != null && !uuidFromInfo.isEmpty()) {
                outId = uuidFromInfo;
            }
        }

        if (outId == null) outId = "";
        if (outId.endsWith(".videofx")) {
            outId = outId.substring(0, outId.length() - ".videofx".length());
        }
        videoFxPackageIdCache.put(selection, outId);
        return outId;
    }

    @Nullable
    private static File firstFileWithSuffix(File dir, String suffix) {
        File[] files = dir.listFiles();
        if (files == null) return null;
        for (File f : files) {
            if (f != null && f.isFile() && f.getName().endsWith(suffix)) {
                return f;
            }
        }
        return null;
    }

    private static void copyAssetIfNeeded(Context ctx, String assetPath, File out) throws Exception {
        if (out.exists() && out.length() > 0) {
            return;
        }
        try (InputStream in = ctx.getAssets().open(assetPath);
             FileOutputStream fos = new FileOutputStream(out)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                fos.write(buf, 0, n);
            }
            fos.flush();
        }
    }

    private static void copyAssetDirFully(Context ctx, String assetDir, File outDir) throws Exception {
        if (outDir.exists() && outDir.isDirectory()) {
            // Still ensure all files are present (assets may change between builds).
        } else {
            //noinspection ResultOfMethodCallIgnored
            outDir.mkdirs();
        }
        String[] names = ctx.getAssets().list(assetDir);
        if (names == null) return;
        for (String n : names) {
            if (n == null || n.isEmpty()) continue;
            String p = assetDir + "/" + n;
            String[] nested = null;
            try {
                nested = ctx.getAssets().list(p);
            } catch (Throwable ignored) {
            }
            if (nested != null && nested.length > 0) {
                // Subdirectory
                File childDir = new File(outDir, n);
                copyAssetDirFully(ctx, p, childDir);
            } else {
                File out = new File(outDir, n);
                copyAssetIfNeeded(ctx, p, out);
            }
        }
    }

    @Nullable
    private static String readUuidFromInfoJson(File dir) {
        try {
            File info = new File(dir, "info.json");
            if (!info.isFile()) return null;
            byte[] data;
            try (java.io.FileInputStream in = new java.io.FileInputStream(info)) {
                data = new byte[(int) info.length()];
                int r = in.read(data);
                if (r <= 0) return null;
            }
            String json = new String(data, StandardCharsets.UTF_8);
            org.json.JSONObject o = new org.json.JSONObject(json);
            String uuid = o.optString("uuid", "");
            return uuid != null ? uuid.trim() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}

