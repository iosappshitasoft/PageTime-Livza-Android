package com.cashgate.chobi.meishe;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.opengl.GLES20;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.meicam.effect.sdk.NvsEffect;
import com.meicam.effect.sdk.NvsEffectRenderCore;
import com.meicam.effect.sdk.NvsEffectSdkContext;
import com.meicam.effect.sdk.NvsVideoEffect;
import com.meicam.sdk.NvsAssetPackageManager;
import com.meicam.sdk.NvsCaptureVideoFx;
import com.meicam.sdk.NvsCustomVideoFx;
import com.meicam.sdk.NvsColor;
import com.meicam.sdk.NvsRational;
import com.meicam.sdk.NvsStreamingContext;
import com.meicam.sdk.NvsVideoResolution;

import com.cashgate.chobi.model.GetFilterResponse;
import com.cashgate.chobi.meishe.MeisheRemoteModelBundle;
import com.cashgate.chobi.meishe.MeisheRemoteMakeupDownloader;
import com.cashgate.chobi.meishe.MeisheRemoteMakeupRegistry;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.callback.IZegoCustomVideoProcessHandler;
import im.zego.zegoexpress.constants.ZegoPublishChannel;
import im.zego.zegoexpress.entity.ZegoVideoConfig;

public class MeisheEffectsHelper extends IZegoCustomVideoProcessHandler {

    /** Intent: Start Live → PK — API/bundled makeup filter id (e.g. {@code meishemakeupremote:…}). */
    public static final String EXTRA_MEISHE_HANDOFF_MAKEUP = "meishe_makeup";
    /** Intent: stacked color / packaged / remote / builtin filter names in tap order. */
    public static final String EXTRA_MEISHE_HANDOFF_COLOR_STACK = "meishe_color_stack";
    /** Intent: segmentation background ({@code meishebg:…}). */
    public static final String EXTRA_MEISHE_HANDOFF_BG = "meishe_bg";

    /**
     * First makeup selection in a session is slow; show UI until the first frame
     * reaches preview.
     * Second/third selections use {@link #firstMakeupPreviewReadyInSession} and
     * skip the loader.
     */
    public interface FirstMakeupLoadUiCallback {
        void onShow();

        void onHide();
    }

    private static volatile FirstMakeupLoadUiCallback firstMakeupLoadUiCallback;

    public static void setFirstMakeupLoadUiCallback(FirstMakeupLoadUiCallback callback) {
        firstMakeupLoadUiCallback = callback;
    }

    // ─────────────────────────────────────────
    // MARK: First makeup loader (session)
    // ─────────────────────────────────────────

    /** True after first successful makeup frame in preview this process. */
    private volatile boolean firstMakeupPreviewReadyInSession = false;
    /** Waiting for first preview frame to dismiss loader. */
    private volatile boolean pendingFirstMakeupLoader = false;

    private static final String TAG = "MeisheEffectsHelper";
    private static final String MAKEUP_PREFIX = "meishemakeup:";
    private static final String MAKEUP_LEVEL_PREFIX = "meishemakeup_level:";
    private static final String BACKGROUND_PREFIX = "meishebg:";
    /** API-downloaded filter; value suffix is API filter folder key. */
    private static final String REMOTE_FILTER_PREFIX = "meisheremote:";
    /** API-downloaded makeup; value suffix is API item key (usually _id). */
    private static final String REMOTE_MAKEUP_PREFIX = "meishemakeupremote:";
    /**
     * {@link NvsAssetPackageManager#getAssetPackageIdFromAssetPackageFilePath} sometimes returns this
     * when the .videofx cannot be parsed — naming the license file after it causes PERMISSION (9).
     */
    private static final String MEISHE_NULL_PACKAGE_UUID = "00000000-0000-0000-0000-000000000000";
    /**
     * Keep native Meishe objects strongly reachable when explicit release is unsafe for current EGL
     * lifecycle. This avoids FinalizerDaemon teardown on unsupported threads.
     */
    private static final ConcurrentLinkedQueue<Object> MEISHE_NATIVE_FINALIZER_GUARD =
            new ConcurrentLinkedQueue<>();

    /**
     * Meishe logs "You can't verify SDK license file more than once!" if license / packaged-FX
     * probes run on every {@link #setupMeishe} (e.g. StartLive then PK) — native crash in
     * {@code libNvStreamingSdkCore.so} during {@code NvsEffect.finalize}. Run diagnostics once.
     */
    private static final AtomicBoolean meisheLicenseDiagnosticRan = new AtomicBoolean(false);

    private static MeisheEffectsHelper instance;

    private NvsStreamingContext streamingContext;
    /** Most recently appended builtin capture FX (all tracked in {@link #stackedBuiltinCaptureFx}). */
    private NvsCaptureVideoFx currentFx;
    private final ArrayList<NvsCaptureVideoFx> stackedBuiltinCaptureFx = new ArrayList<>();
    private NvsCaptureVideoFx bridgeFx;
    private String currentFilterName;
    /** Last requested filter key (persists across screens in this process). */
    private volatile String lastRequestedFilterName = "None";
    /**
     * Logical selections for PK handoff — independent of {@link #lastRequestedFilterName}, which only
     * stores the most recent {@link #setFilter} argument (so makeup + stacked color would lose one).
     */
    private final Object handoffLock = new Object();
    @Nullable private String handoffBackgroundFilterName;
    @Nullable private String handoffMakeupFilterName;
    private final List<String> handoffColorFilterNames = new CopyOnWriteArrayList<>();
    /**
     * When applying Start→PK handoff, color filters must run after makeup bind completes
     * (see {@link #finishMakeupBindWithOptionalPkHandoffColors}).
     */
    @Nullable private volatile ArrayList<String> pkHandoffPendingColorFiltersAfterMakeup;
    private boolean packageInstalled = false;

    // Effect SDK (used to process ZEGO preview frames)
    private NvsEffectSdkContext effectSdkContext;
    private NvsEffectRenderCore effectRenderCore;
    /**
     * Packaged / API-downloaded video filters applied in order (each new selection stacks;
     * cleared on "None").
     */
    private final ArrayList<NvsVideoEffect> stackedEffectVideoFilters = new ArrayList<>();
    private NvsVideoEffect currentSegmentationEffect;
    private NvsVideoEffect currentMakeupEffect;

    /**
     * Tasks that must run on Zego's custom-video GL thread. This avoids Meishe/native finalizers
     * doing teardown on {@code FinalizerDaemon}, which can abort with
     * "pthread_mutex_lock called on a destroyed mutex".
     */
    private final ConcurrentLinkedQueue<Runnable> pendingGlThreadTasks = new ConcurrentLinkedQueue<>();
    /**
     * Full strength by default — low values can make lipstick nearly invisible on
     * some packs.
     */
    private float currentMakeupIntensity = 1.0f;
    private String currentMakeupPart = null; // e.g. "Lip"
    private String currentMakeupPackageId = null; // base package id without ".1.makeup"
    /** From .makeup filename; used to re-bind AR Scene after stacking color filters. */
    @Nullable
    private String currentMakeupVersionedPackageId = null;
    /** Active face-mesh degree key for slider-driven beauty intensity. */
    @Nullable
    private String currentFaceMeshDegreeKey = null;
    /**
     * False when makeup is applied as a direct package effect (e.g. eyelash) — no
     * "Makeup &lt;Part&gt; Intensity" AR keys.
     */
    private boolean currentMakeupUsesArScenePartParams = true;
    /**
     * Each AR Scene slot (Lip, Eyelash, …) we have applied; new makeup adds/overwrites one slot
     * without clearing others so multiple parts show together.
     */
    private static final class AppliedArMakeupSlot {
        final String basePackageId;
        @Nullable final String versionedPackageId;
        /**
         * From {@code makeupRecommendColors} in info/makeup JSON — required for tintable
         * AR lip packs; {@code null} keeps previous behavior (white = 1,1,1,1).
         */
        @Nullable final NvsColor recommendTintColor;

        AppliedArMakeupSlot(String basePkg, @Nullable String versionedPkg,
                            @Nullable NvsColor recommendTint) {
            this.basePackageId = basePkg;
            this.versionedPackageId = versionedPkg;
            this.recommendTintColor = recommendTint;
        }
    }

    /** One pending throwaway AR Scene draw to compile/warm GPU state for a preloaded makeup pack. */
    private static final class PendingMakeupShaderWarmup {
        final String part;
        final String basePackageId;
        @Nullable final String versionedPackageId;
        @Nullable final NvsColor recommendTint;

        PendingMakeupShaderWarmup(
                String part,
                String base,
                @Nullable String versioned,
                @Nullable NvsColor tint) {
            this.part = part;
            this.basePackageId = base;
            this.versionedPackageId = versioned;
            this.recommendTint = tint;
        }
    }

    private final ConcurrentHashMap<String, AppliedArMakeupSlot> stackedArSceneMakeupSlots =
            new ConcurrentHashMap<>();
    /** Active packaged filter folder under assets (e.g. meishefilter_heart). */
    private String activePackagedAssetFolder;
    private boolean makeupHumanModelLoaded = false;
    private boolean segmentationModelLoaded = false;
    private final Object makeupHumanDetLock = new Object();
    /**
     * Log once per makeup apply when renderEffect succeeds (confirms GL path is
     * running).
     */
    private volatile boolean loggedFirstMakeupRenderSuccess = false;

    /**
     * Background preload of .makeup installs so first tap does not pay sync+install
     * latency.
     */
    private final AtomicBoolean makeupPreloadStarted = new AtomicBoolean(false);
    /**
     * Cache of pre-resolved install data keyed by canonical asset folder path.
     * Populated during background preload so the first user tap can skip the entire
     * executor round-trip and call bindMakeupAfterColdInstall directly on main.
     */
    private final ConcurrentHashMap<String, MakeupColdApplyData> makeupInstallCache =
            new ConcurrentHashMap<>();
    /** Remote API makeup cold data by {@link MeisheRemoteMakeupRegistry} key — speeds PK handoff. */
    private final ConcurrentHashMap<String, MakeupColdApplyData> remoteMakeupColdCache =
            new ConcurrentHashMap<>();
    /**
     * After remote preload installs a pack, we optionally run throwaway AR Scene renders on the
     * Zego GL thread (one pack per frame) so the first user tap is not the first GPU hit.
     */
    private final ConcurrentLinkedQueue<PendingMakeupShaderWarmup> pendingMakeupShaderWarmups =
            new ConcurrentLinkedQueue<>();
    /** Dedupes {@link #pendingMakeupShaderWarmups} offers per base package id. */
    private final Set<String> makeupShaderWarmupScheduledBaseIds = ConcurrentHashMap.newKeySet();
    /**
     * `setupMeishe()` is called from multiple screens (StartLive + PK). Some of those SDK calls
     * internally re-check/verify licenses and can print:
     * "You can't verify SDK license file more than once!"
     *
     * We only want to do the heavy SDK/model/package initialization once per process; after
     * that, screen changes should only reset GL-bound render state and re-prewarm the AR Scene
     * shell for the new video pipeline.
     */
    private final AtomicBoolean meisheSdkOneTimeSetupDone = new AtomicBoolean(false);
    private ExecutorService makeupPreloadExecutor;
    /**
     * Serializes first makeup apply: resolve/install off main so the loading dialog
     * can animate.
     */
    private ExecutorService makeupApplyExecutor;
    private ExecutorService remoteFilterExecutor;
    /** Serial pre-install of API makeup packs so first tap skips native install + GPU warm delay. */
    private ExecutorService remoteMakeupPreloadExecutor;
    /** While &gt; 0, background preload yields so user apply path is not starved. */
    private final AtomicInteger remoteMakeupPreloadPauseCount = new AtomicInteger(0);

    /**
     * Bumped when the live UI is destroyed so background filter work does not run
     * {@link #applyPackagedEffectFromInternalDir} / makeup apply on the main thread after teardown
     * (sudden app close / swipe away while PK is starting).
     */
    private final AtomicInteger deferredFilterApplyGeneration = new AtomicInteger(0);

    /**
     * Generation guard for delayed AR Scene prewarm work.
     * When we reset/leave a live session, any pending prewarm tasks must not run against the
     * already-destroyed or new GL context.
     */
    private final AtomicInteger arScenePrewarmGeneration = new AtomicInteger(0);

    /**
     * Dismiss first-makeup loader only after this many consecutive successful
     * {@link NvsEffectRenderCore#renderEffect}
     * calls (err==0). A single err==0 can occur before the pack is fully visible.
     */
    private volatile int firstMakeupVisibleRenderStreak = 0;
    /**
     * Few frames — err==0 can repeat before AR makeup is actually visible; 2 balances loader vs wait.
     */
    private static final int FIRST_MAKEUP_RENDERS_TO_HIDE_LOADER = 2;

    /**
     * For the first N frames after binding AR makeup, force stronger GL sync so Zego samples the
     * updated texture immediately (otherwise lipstick can appear seconds later even though
     * renderEffect returns 0).
     */
    private final AtomicInteger makeupPostBindHardSyncFramesLeft = new AtomicInteger(0);

    /**
     * First GL frame after bind: several {@code renderEffect} calls with stepped timestamps so AR
     * Scene / face state advances (a second pass at +1ms was effectively invisible to the tracker).
     */
    private final AtomicBoolean makeupFirstFrameTimeRampBurstPending = new AtomicBoolean(false);
    /**
     * Optional extra {@code renderEffect} burst in {@link #drainGlThreadTasks()} — must
     * <b>not</b> clear {@link #makeupFirstFrameTimeRampBurstPending} or the next
     * {@link #processZegoCameraFrame} would skip its 12-pass burst (single pass was not enough
     * for first visible eyeliner).
     */
    private final AtomicBoolean makeupExtraPrimeAfterBindPending = new AtomicBoolean(false);
    private static final int MAKEUP_BIND_TIME_RAMP_PASSES = 12;
    private static final long MAKEUP_BIND_TIME_RAMP_STEP_MS = 33L;
    /** Throwaway renders after preload install — same time stepping as post-bind burst. */
    private static final int MAKEUP_PRELOAD_SHADER_WARM_PASSES = 14;
    /** Only the first N preloaded items get a GL warm (work is spread across camera frames). */
    private static final int MAKEUP_PRELOAD_SHADER_WARM_FIRST_ITEMS = 8;

    /**
     * First makeup loader stays visible at least this long before success dismiss
     * (ms).
     */
    /**
     * Keep the overlay visible briefly to avoid flicker, but do not block the preview for seconds.
     * Makeup itself can render (err==0) before the UI thread gets a chance to update, so a long
     * minimum makes it look like makeup is “delayed”.
     */
    private static final long FIRST_MAKEUP_LOADER_MIN_VISIBLE_MS = 10L;

    /**
     * Optional hook for screens (PK) that need to run work exactly when Zego custom-video starts
     * delivering frames on the GL thread (some devices start preview later even if camera is open).
     */
    public interface ZegoCustomVideoStartedCallback {
        void onZegoCustomVideoStarted();
    }

    private static volatile ZegoCustomVideoStartedCallback zegoCustomVideoStartedCallback;

    public static void setZegoCustomVideoStartedCallback(@Nullable ZegoCustomVideoStartedCallback cb) {
        zegoCustomVideoStartedCallback = cb;
    }
    /**
     * {@link SystemClock#uptimeMillis()} when
     * {@link #requestFirstMakeupLoaderIfNeeded()} showed the dialog.
     */
    private long firstMakeupLoaderShownAtUptimeMs = 0L;
    private final Runnable completeFirstMakeupLoaderHideRunnable = this::completeFirstMakeupLoaderHide;

    /**
     * Prewarmed {@code AR Scene} effect (expensive
     * {@link NvsEffectSdkContext#createVideoEffect}).
     * Consumed on first makeup tap when capture size still matches.
     */
    private NvsVideoEffect prewarmedArSceneEffect;
    private int prewarmedCaptureW;
    private int prewarmedCaptureH;

    /**
     * Live preview warmup: while no user effect is selected, render a passive AR Scene for a short
     * frame budget so face tracking + GPU are hot before first makeup tap.
     */
    private final AtomicInteger livePreviewArWarmupFramesLeft = new AtomicInteger(0);
    /**
     * After this many successful passive AR renders, mark {@link #firstMakeupPreviewReadyInSession}
     * so the first makeup tap skips the “face analysis” overlay/toast (work already happened during
     * preview).
     */
    private final AtomicInteger passiveArWarmupRenderSuccessCount = new AtomicInteger(0);
    private static final int PASSIVE_WARMUP_SUCCESSES_TO_PRIME_FIRST_MAKEUP_UI = 18;
    private final AtomicBoolean postedPassiveWarmupPrimeToMain = new AtomicBoolean(false);
    /** GL-owned passive AR Scene instance used only during warmup; can be adopted by makeup bind. */
    private NvsVideoEffect livePreviewPassiveArEffect;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Output texture for effect rendering
    private int outTexId = 0;
    private int outW = 0;
    private int outH = 0;
    private int tmpTexId = 0;
    /** Temp FBO texture size — must not reuse {@link #outW}/{@link #outH} (output tex only). */
    private int tmpW = 0;
    private int tmpH = 0;

    /**
     * Latest camera input on the Zego custom-video GL thread — lets us run a makeup prime pass
     * in {@link #drainGlThreadTasks()} right after main-thread bind without waiting for a full
     * {@link #processZegoCameraFrame} cycle to consume {@link #makeupFirstFrameTimeRampBurstPending}.
     */
    private volatile int lastCaptureTexId;
    private volatile int lastCaptureW;
    private volatile int lastCaptureH;
    private volatile long lastCapturePtsMs;

    private final Object effectLock = new Object();

    private void appendStackedEffectVideoFilter(NvsVideoEffect effect) {
        if (effect == null) {
            return;
        }
        synchronized (effectLock) {
            stackedEffectVideoFilters.add(effect);
        }
    }

    /**
     * Re-applies AR Scene makeup parameters after a color/video filter is stacked so lipstick etc.
     * stay active (installing filters or tearing down {@link NvsEffectRenderCore} can drop SDK state).
     */
    private void reassertMakeupAfterStackedFilterChange() {
        synchronized (effectLock) {
            if (currentMakeupEffect == null || stackedArSceneMakeupSlots.isEmpty()) {
                return;
            }
            try {
                syncAllStackedMakeupOntoArSceneEffect(currentMakeupEffect);
                Log.d(TAG, "reassert makeup after filter stack (slots=" + stackedArSceneMakeupSlots.size() + ")");
            } catch (Exception e) {
                Log.w(TAG, "reassertMakeupAfterStackedFilterChange: " + e.getMessage());
            }
        }
    }

    /**
     * PK host: call shortly after {@code openCamera()} when makeup was applied before Zego delivered
     * the first capture texture — re-arms GPU prime so stash-prime and the first-frame burst run on
     * real frames (same effective timing as tapping makeup on Start Live with preview already on).
     */
    public void pokeMakeupPrimeAfterCameraStarted() {
        synchronized (effectLock) {
            if (currentMakeupEffect == null) {
                return;
            }
        }
        try {
            reassertMakeupAfterStackedFilterChange();
        } catch (Throwable t) {
            Log.w(TAG, "pokeMakeupPrimeAfterCameraStarted: " + t.getMessage());
        }
        armMakeupGpuPrimeAfterBind();
        enqueueOnZegoGlThread(this::glThreadPrimeMakeupAfterBindFromStash);
    }

    /**
     * After AR makeup binds, PK (or a cold GL session) may still have no capture texture for the first
     * {@link #pokeMakeupPrimeAfterCameraStarted} from the activity. Re-post primes so we catch the
     * first real frames the same way Start Live does when preview was already running.
     */
    private void schedulePostBindMakeupPrimePokes() {
        mainHandler.post(this::pokeMakeupPrimeAfterCameraStarted);
        mainHandler.postDelayed(this::pokeMakeupPrimeAfterCameraStarted, 100);
        mainHandler.postDelayed(this::pokeMakeupPrimeAfterCameraStarted, 350);
        mainHandler.postDelayed(this::pokeMakeupPrimeAfterCameraStarted, 800);
    }

    /** Removes every builtin capture FX we appended; safe if indices shifted. */
    private void removeAllStackedBuiltinCaptureFx() {
        if (streamingContext == null || stackedBuiltinCaptureFx.isEmpty()) {
            stackedBuiltinCaptureFx.clear();
            currentFx = null;
            return;
        }
        ArrayList<Integer> idx = new ArrayList<>();
        for (NvsCaptureVideoFx fx : stackedBuiltinCaptureFx) {
            if (fx != null) {
                try {
                    idx.add(fx.getIndex());
                } catch (Throwable ignored) {
                }
            }
        }
        idx.sort(Collections.reverseOrder());
        for (int i : idx) {
            try {
                streamingContext.removeCaptureVideoFx(i);
            } catch (Throwable ignored) {
            }
        }
        stackedBuiltinCaptureFx.clear();
        currentFx = null;
    }

    public static synchronized MeisheEffectsHelper getInstance() {
        if (instance == null)
            instance = new MeisheEffectsHelper();
        return instance;
    }

    private MeisheEffectsHelper() {
    }

    private static void safeRunOnMain(Handler main, Runnable r) {
        if (r == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            main.post(r);
        }
    }

    /**
     * Show loader only before {@link #firstMakeupPreviewReadyInSession} becomes
     * true.
     */
    public void requestFirstMakeupLoaderIfNeeded() {
        if (firstMakeupPreviewReadyInSession) {
            return;
        }
        pendingFirstMakeupLoader = true;
        firstMakeupLoaderShownAtUptimeMs = SystemClock.uptimeMillis();
        FirstMakeupLoadUiCallback cb = firstMakeupLoadUiCallback;
        if (cb == null) {
            return;
        }
        // Must show synchronously on main — if we post(onShow) and run apply() in the
        // same tap
        // handler first, apply blocks the UI and the loader only appears after work
        // finishes.
        if (Looper.myLooper() == Looper.getMainLooper()) {
            cb.onShow();
        } else {
            mainHandler.post(() -> {
                FirstMakeupLoadUiCallback c = firstMakeupLoadUiCallback;
                if (c != null) {
                    c.onShow();
                }
            });
        }
    }

    private void dismissFirstMakeupLoaderIfPending() {
        if (!pendingFirstMakeupLoader) {
            return;
        }
        mainHandler.removeCallbacks(completeFirstMakeupLoaderHideRunnable);
        pendingFirstMakeupLoader = false;
        firstMakeupLoaderShownAtUptimeMs = 0L;
        FirstMakeupLoadUiCallback cb = firstMakeupLoadUiCallback;
        if (cb == null) {
            return;
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            cb.onHide();
        } else {
            mainHandler.post(() -> {
                FirstMakeupLoadUiCallback c = firstMakeupLoadUiCallback;
                if (c != null) {
                    c.onHide();
                }
            });
        }
    }

    /**
     * Called when first makeup is ready to dismiss loader (GL path). Enforces a
     * minimum visible time
     * of {@link #FIRST_MAKEUP_LOADER_MIN_VISIBLE_MS} on the first apply.
     */
    private void notifyFirstMakeupVisibleInPreview() {
        if (!pendingFirstMakeupLoader) {
            return;
        }
        mainHandler.removeCallbacks(completeFirstMakeupLoaderHideRunnable);
        long elapsed = SystemClock.uptimeMillis() - firstMakeupLoaderShownAtUptimeMs;
        long waitMore = Math.max(0L, FIRST_MAKEUP_LOADER_MIN_VISIBLE_MS - elapsed);
        if (waitMore <= 0L) {
            completeFirstMakeupLoaderHide();
        } else {
            mainHandler.postDelayed(completeFirstMakeupLoaderHideRunnable, waitMore);
        }
    }

    /**
     * Finishes first-makeup session state and hides UI after min duration is
     * satisfied.
     */
    private void completeFirstMakeupLoaderHide() {
        if (!pendingFirstMakeupLoader) {
            return;
        }
        pendingFirstMakeupLoader = false;
        firstMakeupPreviewReadyInSession = true;
        firstMakeupLoaderShownAtUptimeMs = 0L;
        if (firstMakeupLoadUiCallback != null) {
            mainHandler.post(() -> {
                FirstMakeupLoadUiCallback cb = firstMakeupLoadUiCallback;
                if (cb != null) {
                    cb.onHide();
                }
            });
        }
    }

    // ─────────────────────────────────────────
    // MARK: Setup
    // ─────────────────────────────────────────

    public void setupMeishe(Context context) {
        try {
            streamingContext = NvsStreamingContext.getInstance();
            if (streamingContext == null) {
                Log.e(TAG, "❌ NvsStreamingContext null");
                return;
            }
            Log.d(TAG, "✅ NvsStreamingContext ready");
            Log.d(TAG, "Builtin fx: " + streamingContext.getAllBuiltinCaptureVideoFxNames());
            if (meisheSdkOneTimeSetupDone.compareAndSet(false, true)) {
                // One-time heavy initialization: SDK context, license diagnostics (disabled), models
                // and packaged filter installs.
                if (effectSdkContext == null) {
                    effectSdkContext = NvsEffectSdkContext.init(
                            context.getApplicationContext(),
                            "assets:/36034-1874-da643cef398fe434e79c802f93fabeb0.lic",
                            0);
                    Log.d(TAG, effectSdkContext != null
                            ? "✅ NvsEffectSdkContext ready"
                            : "❌ NvsEffectSdkContext init failed");
                }
                if (meisheLicenseDiagnosticRan.compareAndSet(false, true)) {
                    checkLicenseStatus(context);
                }
                // AR Scene (makeup) requires human detection model initialization.
                ensureMakeupHumanDetectionModelLoaded(context);
                installPackagedFilter(context);
                // Start early — before live / Zego bridge — so first makeup tap skips disk +
                // package install.
                preloadMakeupPackagesInBackground(context.getApplicationContext());
            } else {
                // If the process survived but effectSdkContext was unexpectedly cleared, recover once.
                if (effectSdkContext == null) {
                    effectSdkContext = NvsEffectSdkContext.init(
                            context.getApplicationContext(),
                            "assets:/36034-1874-da643cef398fe434e79c802f93fabeb0.lic",
                            0);
                }
            }

            // Always prewarm AR Scene shell for the current screen GL/video pipeline.
            scheduleArSceneEffectPrewarm();
        } catch (Exception e) {
            Log.e(TAG, "setupMeishe: " + e.getMessage());
        }
    }

    /**
     * Run human-detection model init off the UI thread. Even if {@link #setupMeishe} ran,
     * some devices delay native init until the camera GL path is active; running again here
     * is safe due to internal guards and ensures first makeup tap doesn't wait seconds.
     */
    public void prewarmMakeupHumanDetectionAsync(Context context) {
        final Context app = context != null ? context.getApplicationContext() : null;
        if (app == null) return;
        new Thread(() -> {
            try {
                MeisheRemoteModelBundle.ensureDownloaded(app);
                ensureMakeupHumanDetectionModelLoaded(app);
                Log.d(TAG, "✅ prewarmMakeupHumanDetectionAsync complete");
            } catch (Throwable t) {
                Log.w(TAG, "prewarmMakeupHumanDetectionAsync: " + t.getMessage());
            }
        }, "MeisheHumanDetPrewarm").start();
    }

    /**
     * After filters API loads, pre-download + {@link NvsAssetPackageManager#installAssetPackage} for
     * the first {@code maxItems} remote makeup entries so the first user tap does not pay that cost.
     */
    public void preloadRemoteMakeupPackagesAsync(Context context, List<GetFilterResponse.FilterItem> items, int maxItems) {
        if (items == null || items.isEmpty()) {
            return;
        }
        final Context app = context.getApplicationContext();
        if (effectSdkContext == null) {
            Log.w(TAG, "preloadRemoteMakeupPackagesAsync: effectSdkContext null — skip");
            return;
        }
        final int cap = Math.max(0, Math.min(maxItems, items.size()));
        if (cap == 0) {
            return;
        }
        if (remoteMakeupPreloadExecutor == null) {
            remoteMakeupPreloadExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MeisheRemoteMakeupPreload");
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });
        }
        remoteMakeupPreloadExecutor.execute(() -> {
            try {
                MeisheRemoteModelBundle.ensureDownloaded(app);
                ensureMakeupHumanDetectionModelLoaded(app);
            } catch (Throwable ignored) {
            }
            NvsAssetPackageManager pkgMgr = effectSdkContext.getAssetPackageManager();
            if (pkgMgr == null) {
                return;
            }
            for (int i = 0; i < cap; i++) {
                while (remoteMakeupPreloadPauseCount.get() > 0) {
                    try {
                        Thread.sleep(25L);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
                GetFilterResponse.FilterItem item = items.get(i);
                if (item == null) {
                    continue;
                }
                try {
                    MeisheRemoteMakeupDownloader.ensureDownloaded(app, item);
                    File dir = MeisheRemoteMakeupDownloader.getLocalRootDir(app, item);
                    MakeupPaths paths = resolveMakeupPathsInternal(dir);
                    if (paths.makeupPath == null || paths.makeupPath.isEmpty()) {
                        continue;
                    }
                    StringBuilder outPkgId = new StringBuilder();
                    int err = pkgMgr.installAssetPackage(
                            paths.makeupPath,
                            paths.licPath,
                            NvsAssetPackageManager.ASSET_PACKAGE_TYPE_MAKEUP,
                            true,
                            outPkgId);
                    if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                            && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                        continue;
                    }
                    String installedId = outPkgId.length() > 0 ? outPkgId.toString() : "";
                    waitForMakeupAssetPackageReady(pkgMgr, installedId, 8000L);
                    try {
                        MakeupInfo info = readMakeupInfoFromInternalDir(dir);
                        String regKey = MeisheRemoteMakeupRegistry.keyFor(item);
                        if (regKey != null && !regKey.isEmpty()) {
                            remoteMakeupColdCache.put(
                                    regKey,
                                    new MakeupColdApplyData(dir.getAbsolutePath(), info, installedId));
                        }
                    } catch (Throwable cacheEx) {
                        Log.w(TAG, "remote makeup cold cache (preload): " + cacheEx.getMessage());
                    }
                    if (i < MAKEUP_PRELOAD_SHADER_WARM_FIRST_ITEMS) {
                        offerPreloadMakeupShaderWarmup(dir, installedId);
                    }
                    Log.d(TAG, "✅ preloaded remote makeup: " + MeisheRemoteMakeupRegistry.keyFor(item));
                } catch (Throwable t) {
                    Log.w(TAG, "preload remote makeup: " + t.getMessage());
                }
                try {
                    Thread.sleep(40L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });
    }

    private void pauseRemoteMakeupPreload() {
        remoteMakeupPreloadPauseCount.incrementAndGet();
    }

    private void resumeRemoteMakeupPreload() {
        remoteMakeupPreloadPauseCount.decrementAndGet();
    }

    private static void waitForMakeupAssetPackageReady(NvsAssetPackageManager pkgMgr, String packageId, long timeoutMs) {
        if (pkgMgr == null || packageId == null || packageId.isEmpty()) {
            return;
        }
        long deadline = SystemClock.uptimeMillis() + timeoutMs;
        while (SystemClock.uptimeMillis() < deadline) {
            try {
                int st = pkgMgr.getAssetPackageStatus(
                        packageId,
                        NvsAssetPackageManager.ASSET_PACKAGE_TYPE_MAKEUP);
                if (st == NvsAssetPackageManager.ASSET_PACKAGE_STATUS_READY) {
                    return;
                }
            } catch (Throwable ignored) {
            }
            try {
                Thread.sleep(12L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        Log.w(TAG, "waitForMakeupAssetPackageReady timeout id=" + packageId);
    }

    /**
     * Enqueue a throwaway AR Scene shader warm for a preloaded pack (background thread).
     * Actual GPU work runs in {@link #maybeDrainOnePendingMakeupShaderWarmup} on the Zego GL thread.
     */
    private void offerPreloadMakeupShaderWarmup(File dir, String installedPackageId) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        try {
            MakeupInfo mi = readMakeupInfoFromInternalDir(dir);
            String part = canonicalArMakeupPartKey(mi.makeupPart);
            String base = (installedPackageId != null && !installedPackageId.isEmpty())
                    ? installedPackageId
                    : mi.makeupBasePackageId;
            if (base == null || base.isEmpty()) {
                return;
            }
            if (!makeupShaderWarmupScheduledBaseIds.add(base)) {
                return;
            }
            String versioned = parseMakeupVersionedPackageIdFromInfo(mi);
            pendingMakeupShaderWarmups.offer(
                    new PendingMakeupShaderWarmup(part, base, versioned, mi.recommendTintColor));
            Log.d(TAG, "queued pre-tap GPU shader warm part=" + part + " base=" + base);
        } catch (Throwable t) {
            Log.w(TAG, "offerPreloadMakeupShaderWarmup: " + t.getMessage());
        }
    }

    /**
     * Runs at most one pending preload shader-warm per camera frame on the Zego custom-video GL
     * thread, using the live capture texture (must match real preview for AR / aspect).
     */
    private void maybeDrainOnePendingMakeupShaderWarmup() {
        if (effectSdkContext == null) {
            return;
        }
        if (pendingMakeupShaderWarmups.peek() == null) {
            return;
        }
        int tex = lastCaptureTexId;
        int w = lastCaptureW;
        int h = lastCaptureH;
        if (tex == 0 || w <= 0 || h <= 0) {
            return;
        }
        PendingMakeupShaderWarmup spec = pendingMakeupShaderWarmups.poll();
        if (spec == null) {
            return;
        }
        NvsVideoEffect fx = null;
        try {
            if (effectRenderCore == null) {
                effectRenderCore = effectSdkContext.createEffectRenderCore();
                if (effectRenderCore != null) {
                    effectRenderCore.initialize(0);
                }
            }
            if (effectRenderCore == null) {
                pendingMakeupShaderWarmups.offer(spec);
                return;
            }
            NvsRational arAspect = captureAspectRationalForArScene();
            fx = effectSdkContext.createVideoEffect("AR Scene", arAspect, true);
            if (fx == null) {
                pendingMakeupShaderWarmups.offer(spec);
                return;
            }
            configureArSceneBaseParams(fx);
            applyMakeupParamsToArSceneEffect(
                    fx,
                    spec.part,
                    spec.basePackageId,
                    spec.versionedPackageId,
                    1.0f,
                    spec.recommendTint);
            int out = ensureTmpTex(w, h);
            if (out == 0) {
                pendingMakeupShaderWarmups.offer(spec);
                return;
            }
            NvsVideoResolution res = new NvsVideoResolution();
            res.imageWidth = w;
            res.imageHeight = h;
            res.imagePAR = new NvsRational(1, 1);
            long pts = lastCapturePtsMs;
            for (int k = 0; k < MAKEUP_PRELOAD_SHADER_WARM_PASSES; k++) {
                int e = renderEffectWithGlRetry(
                        (NvsEffect) fx,
                        tex,
                        res,
                        out,
                        pts + k * MAKEUP_BIND_TIME_RAMP_STEP_MS);
                if (e != 0) {
                    Log.w(TAG, "preload shader warm render err=" + e + " k=" + k
                            + " pkg=" + spec.basePackageId);
                    break;
                }
            }
            GLES20.glFinish();
            Log.d(TAG, "✅ pre-tap shader warm done part=" + spec.part + " pkg=" + spec.basePackageId);
        } catch (Throwable t) {
            Log.w(TAG, "preload shader warm: " + t.getMessage());
        } finally {
            tryReleaseMeisheObjectOnGlThread(fx);
        }
    }

    // ─────────────────────────────────────────
    // MARK: Install packaged filter
    //
    // IMPORTANT: AssetManager.list() returns empty/null for folders whose
    // name contains a dot (e.g. "meishefilter.butterfly"). We work around
    // this by copying each known file by name individually.
    // ─────────────────────────────────────────

    private void installPackagedFilter(Context context) {
        try {
            List<String> folders = MeisheFilterCatalog.getPackagedAssetFolders(context);
            NvsAssetPackageManager pkgMgr = streamingContext.getAssetPackageManager();
            if (pkgMgr == null) {
                Log.e(TAG, "❌ AssetPackageManager null");
                return;
            }

            pkgMgr.setCallbackInterface(new NvsAssetPackageManager.AssetPackageManagerCallback() {
                @Override
                public void onFinishAssetPackageInstallation(
                        String packageId, String packageFilePath, int type, int errorCode) {
                    if (errorCode == NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                            || errorCode == NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                        packageInstalled = true;
                        Log.d(TAG, "✅ Filter installed: " + packageId);
                    } else {
                        Log.e(TAG, "❌ Install failed err=" + errorCode);
                    }
                }

                @Override
                public void onFinishAssetPackageUpgrading(
                        String packageId, String packageFilePath, int type, int errorCode) {
                }
            });

            for (String assetFolder : folders) {
                try {
                    MeisheFilterCatalog.PackageInfo meta = MeisheFilterCatalog.readPackageInfoFromAssets(context,
                            assetFolder);
                    String destDir = context.getFilesDir() + "/meishefilters/" + assetFolder;
                    File dir = new File(destDir);
                    if (!dir.exists()) {
                        Log.d(TAG, "Copying filter → " + destDir);
                        copyPackagedFolder(context, assetFolder, destDir, meta);
                    }
                    if (!dir.exists() || dir.list() == null || dir.list().length == 0) {
                        Log.e(TAG, "❌ Filter folder empty: " + destDir);
                        continue;
                    }
                    Log.d(TAG, "Filter folder ready [" + assetFolder + "]: "
                            + java.util.Arrays.toString(dir.list()));

                    int status = pkgMgr.getAssetPackageStatus(
                            meta.uuid, NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX);
                    Log.d(TAG, "Package status [" + meta.uuid + "]=" + status);
                    if (status == NvsAssetPackageManager.ASSET_PACKAGE_STATUS_READY) {
                        packageInstalled = true;
                        continue;
                    }

                    String licPath = destDir + "/" + meta.uuid + ".lic";
                    if (!new File(licPath).exists())
                        licPath = "";

                    StringBuilder errMsg = new StringBuilder();
                    int result = pkgMgr.installAssetPackage(
                            destDir, licPath,
                            NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                            false, errMsg);
                    Log.d(TAG, "installAssetPackage [" + assetFolder + "] result=" + result + " msg=" + errMsg);

                    if (result == NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                        packageInstalled = true;
                    }
                } catch (Exception ex) {
                    Log.e(TAG, "skip packaged folder " + assetFolder + ": " + ex.getMessage());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "installPackagedFilter: " + e.getMessage());
        }
    }

    /**
     * Copy filter folder from assets to internal storage.
     * Uses explicit file list because AssetManager.list() fails for
     * folders with dots in their name (Android limitation).
     */
    private void copyPackagedFolder(Context context, String assetFolder, String destPath,
                                    MeisheFilterCatalog.PackageInfo info) {
        new File(destPath).mkdirs();
        String uuid = info.uuid;

        java.util.ArrayList<String> names = new java.util.ArrayList<>();
        names.add("info.json");
        names.add(uuid + ".json");
        names.add(uuid + ".lic");
        names.add(uuid + ".mp4");
        names.add(uuid + ".webp");
        names.add(uuid + ".videofx");
        for (int v = 1; v <= 9; v++) {
            names.add(uuid + "." + v + ".videofx");
        }
        if (info.packageFileName != null && !info.packageFileName.isEmpty()) {
            names.add(info.packageFileName);
        }

        for (String fileName : names) {
            try (InputStream in = context.getAssets().open(assetFolder + "/" + fileName);
                 FileOutputStream out = new FileOutputStream(new File(destPath, fileName))) {
                byte[] buf = new byte[8192];
                int len;
                while ((len = in.read(buf)) > 0)
                    out.write(buf, 0, len);
                Log.d(TAG, "Copied: " + assetFolder + "/" + fileName);
            } catch (FileNotFoundException e) {
                // optional file
            } catch (Exception e) {
                Log.w(TAG, "copyPackagedFolder [" + fileName + "]: " + e.getMessage());
            }
        }
    }

    private static boolean isPackagedAssetFolder(String filterName) {
        return filterName != null && filterName.startsWith("meishefilter_");
    }

    /** Ensure files are on disk; return paths for Effect SDK install. */
    private PackagedPaths resolvePackagedPaths(Context context, String assetFolder) throws Exception {
        String destDir = context.getFilesDir() + "/meishefilters/" + assetFolder;
        File dir = new File(destDir);
        MeisheFilterCatalog.PackageInfo info = MeisheFilterCatalog.readPackageInfoFromAssets(context, assetFolder);
        dir.mkdirs();

        // Always refresh small metadata from assets (fixes: .lic added after first
        // copy)
        syncSmallPackagedFilesFromAssets(context, assetFolder, destDir, info);

        boolean needCopy = !dir.exists() || dir.list() == null || dir.list().length == 0;
        if (!needCopy && info.packageFileName != null && !info.packageFileName.isEmpty()) {
            needCopy = !new File(destDir, info.packageFileName).exists();
        }
        if (needCopy) {
            copyPackagedFolder(context, assetFolder, destDir, info);
        }

        String videofx = null;
        if (info.packageFileName != null && !info.packageFileName.isEmpty()) {
            File f = new File(destDir, info.packageFileName);
            if (f.exists())
                videofx = f.getAbsolutePath();
        }
        if (videofx == null) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().endsWith(".videofx")) {
                        videofx = f.getAbsolutePath();
                        break;
                    }
                }
            }
        }

        String lic = destDir + "/" + info.uuid + ".lic";
        if (!new File(lic).exists())
            lic = null;

        PackagedPaths p = new PackagedPaths();
        p.videofxPath = videofx;
        p.licPath = lic;
        p.uuid = info.uuid;
        p.displayName = info.displayName;
        p.internalDir = destDir;
        p.isPostPackage = info.isPostPackage == 1;
        p.kind = info.kind;
        return p;
    }

    /**
     * Copy info.json + .lic from assets if missing or bytes differ (e.g. user added
     * .lic later).
     */
    private void syncSmallPackagedFilesFromAssets(Context context, String assetFolder,
                                                  String destDir, MeisheFilterCatalog.PackageInfo info) {
        syncOneAssetIfChanged(context, assetFolder, destDir, "info.json");
        syncOneAssetIfChanged(context, assetFolder, destDir, info.uuid + ".lic");
    }

    private void syncOneAssetIfChanged(Context context, String assetFolder, String destDir, String fileName) {
        try (InputStream in = context.getAssets().open(assetFolder + "/" + fileName)) {
            byte[] fromAsset = readAllBytesFromStream(in);
            if (fromAsset.length == 0)
                return;
            File dest = new File(destDir, fileName);
            if (!dest.exists() || dest.length() != fromAsset.length
                    || !fileContentEquals(dest, fromAsset)) {
                try (FileOutputStream out = new FileOutputStream(dest)) {
                    out.write(fromAsset);
                }
                Log.d(TAG, "Synced from assets → internal: " + assetFolder + "/" + fileName);
            }
        } catch (FileNotFoundException e) {
            // optional
        } catch (Exception e) {
            Log.w(TAG, "sync " + fileName + ": " + e.getMessage());
        }
    }

    private static byte[] readAllBytesFromStream(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = in.read(b)) != -1)
            bos.write(b, 0, n);
        return bos.toByteArray();
    }

    private static boolean fileContentEquals(File file, byte[] expected) {
        if (!file.exists() || file.length() != expected.length)
            return false;
        try (FileInputStream fi = new FileInputStream(file)) {
            int off = 0;
            byte[] buf = new byte[8192];
            while (off < expected.length) {
                int r = fi.read(buf);
                if (r <= 0)
                    return false;
                for (int i = 0; i < r; i++) {
                    if (buf[i] != expected[off + i])
                        return false;
                }
                off += r;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static final class PackagedPaths {
        String videofxPath;
        String licPath;
        String uuid;
        String displayName;
        /** Internal copy dir (for folder-based install fallback) */
        String internalDir;
        boolean isPostPackage;
        int kind;
    }

    // ─────────────────────────────────────────
    // MARK: ZEGO Bridge
    // ─────────────────────────────────────────

    public void setupMeisheZegoBridge() {
        if (streamingContext == null) {
            Log.e(TAG, "❌ call setupMeishe() first");
            return;
        }
        try {
            // App also calls enableZEGOEffects() which registers its own handler. Register
            // one
            // chained pipeline (Zego Effects → Meishe) so lipstick is not overwritten.
            com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager.getInstance()
                    .registerChainedCustomVideoHandler();
            Log.d(TAG, "✅ ZEGO custom video: chained ZegoEffects → Meishe");
        } catch (Exception e) {
            Log.e(TAG, "setupMeisheZegoBridge: " + e.getMessage());
        }
    }

    /**
     * Pre-sync assets and {@link NvsAssetPackageManager#installAssetPackage} for
     * every makeup entry
     * in {@code meishemakeup_manifest.json}. First tap was slow because this work
     * ran on the tap path.
     */
    public void preloadMakeupPackagesInBackground(Context context) {
        if (!makeupPreloadStarted.compareAndSet(false, true)) {
            return;
        }
        if (effectSdkContext == null) {
            makeupPreloadStarted.set(false);
            return;
        }
        final Context app = context.getApplicationContext();
        if (makeupPreloadExecutor == null) {
            makeupPreloadExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MeisheMakeupPreload");
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });
        }
        makeupPreloadExecutor.execute(() -> {
            try {
                List<String> folders = MeisheMakeupCatalog.getResolvedMakeupFolderPaths(app);
                for (String folder : folders) {
                    try {
                        preloadSingleMakeupPackageInstall(app, folder);
                    } catch (Exception ex) {
                        Log.w(TAG, "preload makeup pack: " + folder + " — " + ex.getMessage());
                    }
                }
                Log.d(TAG, "✅ Makeup preload done (" + folders.size() + " folder(s))");
            } catch (Exception e) {
                Log.e(TAG, "preloadMakeupPackagesInBackground: " + e.getMessage());
            }
        });
    }

    /**
     * Copy pack files from assets + install .makeup (no AR Scene yet — that stays
     * on first select).
     */
    private void preloadSingleMakeupPackageInstall(Context context, String assetFolder) throws Exception {
        assetFolder = MeisheMakeupCatalog.resolveCanonicalAssetFolder(context, assetFolder);
        MakeupPaths paths = resolveMakeupPaths(context, assetFolder);
        if (paths.makeupPath == null || paths.makeupPath.isEmpty()) {
            return;
        }
        NvsAssetPackageManager pkgMgr = effectSdkContext.getAssetPackageManager();
        if (pkgMgr == null) {
            return;
        }
        StringBuilder outPkgId = new StringBuilder();
        int err = pkgMgr.installAssetPackage(
                paths.makeupPath,
                paths.licPath,
                NvsAssetPackageManager.ASSET_PACKAGE_TYPE_MAKEUP,
                true,
                outPkgId);
        if (err == NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                || err == NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
            Log.d(TAG, "preload install OK: " + assetFolder);
            // Store in cache so first user tap can skip background executor entirely.
            try {
                String pkgId = outPkgId.length() > 0 ? outPkgId.toString() : "";
                MakeupInfo info = readMakeupInfoFromAssets(context, assetFolder);
                makeupInstallCache.put(assetFolder, new MakeupColdApplyData(assetFolder, info, pkgId));
                Log.d(TAG, "\u2705 Makeup fast-path cache populated: " + assetFolder);
            } catch (Exception cacheEx) {
                Log.w(TAG, "preload cache populate failed for " + assetFolder + ": " + cacheEx.getMessage());
            }
        } else {
            Log.w(TAG, "preload install code=" + err + " for " + assetFolder);
        }
    }

    /**
     * Clears ping-pong texture bookkeeping on this thread (no GL calls). The render core itself
     * must not be dropped without {@code release()} — otherwise native code finalizes on
     * FinalizerDaemon and can SIGSEGV (see {@link NvsEffectRenderCore#}).
     */
    private void clearPingPongTextureBookkeepingOnly() {
        outTexId = 0;
        tmpTexId = 0;
        outW = 0;
        outH = 0;
        tmpW = 0;
        tmpH = 0;
    }

    /**
     * Detach {@link #effectRenderCore} from the field and enqueue native {@code release()} on the
     * Zego custom-video GL thread. Safe from the main thread.
     */
    private void discardZegoGlBoundEffectRenderState() {
        final NvsEffectRenderCore oldCore = effectRenderCore;
        effectRenderCore = null;
        clearPingPongTextureBookkeepingOnly();
        if (oldCore != null) {
            enqueueOnZegoGlThread(() -> tryReleaseMeisheObjectOnGlThread(oldCore));
        }
    }

    private void enqueueOnZegoGlThread(Runnable r) {
        if (r == null) return;
        pendingGlThreadTasks.add(r);
    }

    private void drainGlThreadTasks() {
        for (;;) {
            Runnable r = pendingGlThreadTasks.poll();
            if (r == null) return;
            try {
                r.run();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void tryReleaseMeisheObjectOnGlThread(Object obj) {
        if (obj == null) return;
        // NvsEffectRenderCore.release is a frequent native crash point during EGL teardown/race windows.
        // Prefer leaking a small number of stale cores over process death in production live sessions.
        if (obj instanceof NvsEffectRenderCore) {
            try {
                MEISHE_NATIVE_FINALIZER_GUARD.add(obj);
            } catch (Throwable ignored) {
            }
            return;
        }
        // Meishe SDK types differ by version; use reflection so we never break compilation.
        // Goal: deterministic native teardown on the GL thread (not FinalizerDaemon).
        String[] methodNames = new String[] { "release", "destroy", "close" };
        for (String m : methodNames) {
            try {
                java.lang.reflect.Method mm = obj.getClass().getMethod(m);
                mm.setAccessible(true);
                mm.invoke(obj);
                return;
            } catch (Throwable ignored) {
            }
        }
    }

    private void scheduleReleaseAllEffectsAndGlResources() {
        // Snapshot current SDK objects and drop Java references immediately.
        final NvsVideoEffect oldSeg;
        final ArrayList<NvsVideoEffect> oldEffectStack;
        final NvsVideoEffect oldMakeup;
        final NvsEffectRenderCore coreSnapshot = effectRenderCore;
        synchronized (effectLock) {
            oldSeg = currentSegmentationEffect;
            oldEffectStack = new ArrayList<>(stackedEffectVideoFilters);
            stackedEffectVideoFilters.clear();
            oldMakeup = currentMakeupEffect;
            currentSegmentationEffect = null;
            currentMakeupEffect = null;
            currentMakeupPart = null;
            currentMakeupPackageId = null;
            currentMakeupVersionedPackageId = null;
            currentMakeupUsesArScenePartParams = true;
            stackedArSceneMakeupSlots.clear();
        }

        // Release on GL thread (when it is alive). If it never runs, we still avoid touching
        // destroyed EGL contexts on UI thread; next onStart/onCaptured will drain.
        enqueueOnZegoGlThread(() -> {
            tryReleaseMeisheObjectOnGlThread(oldSeg);
            tryReleaseMeisheObjectOnGlThread(oldMakeup);
            if (oldEffectStack != null) {
                for (NvsVideoEffect e : oldEffectStack) {
                    tryReleaseMeisheObjectOnGlThread(e);
                }
            }

            // Also delete our intermediate textures and drop render core.
            try {
                if (outTexId != 0) {
                    int[] t = new int[] { outTexId };
                    GLES20.glDeleteTextures(1, t, 0);
                }
            } catch (Throwable ignored) {
            }
            try {
                if (tmpTexId != 0) {
                    int[] t = new int[] { tmpTexId };
                    GLES20.glDeleteTextures(1, t, 0);
                }
            } catch (Throwable ignored) {
            }
            outTexId = 0;
            tmpTexId = 0;
            outW = 0;
            outH = 0;
            tmpW = 0;
            tmpH = 0;
            tryReleaseMeisheObjectOnGlThread(coreSnapshot);
            if (effectRenderCore == coreSnapshot) {
                effectRenderCore = null;
            }
        });
    }

    /**
     * Lightweight transition helper for leaving one live screen and entering another.
     * Avoids heavy {@link NvsStreamingContext} capture-fx remove work on the UI thread which can
     * freeze/white-screen during publish navigation.
     *
     * Keeps {@link #lastRequestedFilterName} intact so the next screen can re-apply.
     */
    public void prepareForPkHandoff() {
        // Cancel any pending async work (remote filters/makeup) and prewarm tasks.
        deferredFilterApplyGeneration.incrementAndGet();
        arScenePrewarmGeneration.incrementAndGet();

        // Drop render core first so scheduleRelease does not double-release the same native object.
        discardZegoGlBoundEffectRenderState();

        // Schedule GL-thread teardown so native resources are not finalized on FinalizerDaemon.
        scheduleReleaseAllEffectsAndGlResources();

        // Drop Effect SDK handles (they are tied to previous session).
        synchronized (effectLock) {
            stackedEffectVideoFilters.clear();
            currentSegmentationEffect = null;
            currentMakeupEffect = null;
            currentMakeupPart = null;
            currentMakeupPackageId = null;
            currentMakeupVersionedPackageId = null;
            currentMakeupUsesArScenePartParams = true;
            stackedArSceneMakeupSlots.clear();
        }
        currentFilterName = null;
        activePackagedAssetFolder = null;
        loggedFirstMakeupRenderSuccess = false;
        firstMakeupVisibleRenderStreak = 0;

        // Do NOT call streamingContext.removeCaptureVideoFx(...) here.
        // stopPreview()/screen change will rebuild capture chain, and removing FX here can block UI.
    }

    /**
     * PK entry cleanup: remove any Meishe capture FX that might still be attached to the shared
     * {@link NvsStreamingContext} from StartLive preview. Leaving those FX installed can crash
     * native-side when PK sets up its own capture/publish pipeline (white screen → process death).
     *
     * Call this on the UI thread from PK {@code onCreate} before publishing starts.
     */
    public void cleanupMeisheCaptureVideoFxIfAny() {
        try {
            if (streamingContext == null) {
                streamingContext = NvsStreamingContext.getInstance();
            }
            if (streamingContext == null) {
                return;
            }
            removeAllStackedBuiltinCaptureFx();
            if (bridgeFx != null) {
                try {
                    streamingContext.removeCaptureVideoFx(bridgeFx.getIndex());
                } catch (Throwable ignored) {
                }
                bridgeFx = null;
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Create {@link NvsEffectRenderCore} early on the Zego custom-video (GL) thread
     * so the first
     * makeup frame does not pay one-time GPU init cost.
     * <p>
     * Each Zego custom-video {@code onStart} uses a new EGL context; reusing a previous
     * {@link NvsEffectRenderCore} after {@code stopPreview} / activity change causes corrupt frames.
     */
    public void warmupEffectRenderCoreOnGlThread() {
        if (effectSdkContext == null) {
            return;
        }
        tryReleaseMeisheObjectOnGlThread(effectRenderCore);
        effectRenderCore = null;
        clearPingPongTextureBookkeepingOnly();
        try {
            effectRenderCore = effectSdkContext.createEffectRenderCore();
            if (effectRenderCore != null) {
                effectRenderCore.initialize(0);
                Log.d(TAG, "✅ EffectRenderCore warmed up (Zego custom-video session)");
            }
        } catch (Exception e) {
            Log.w(TAG, "warmupEffectRenderCoreOnGlThread: " + e.getMessage());
        }
    }

    /**
     * Drop GPU-bound Meishe state tied to the previous Zego custom-video GL context.
     * Call when the Zego EGL context is torn down (end live, handoff between screens). Clears
     * stale {@link #effectRenderCore} / prewarm; {@link #warmupEffectRenderCoreOnGlThread} also
     * recreates the core on each Zego custom-video {@code onStart}.
     * <p>
     * Safe to call from the main thread; do not call {@code glDeleteTextures} here — the
     * old context may already be invalid. Next frame on the new context reallocates.
     */
    public void resetEffectRenderPipelineForNewCameraSession() {
        // Invalidate any pending async work.
        deferredFilterApplyGeneration.incrementAndGet();
        arScenePrewarmGeneration.incrementAndGet();
        passiveArWarmupRenderSuccessCount.set(0);
        postedPassiveWarmupPrimeToMain.set(false);
        firstMakeupPreviewReadyInSession = false;
        // Drop passive AR frame budget from Start Live / Zego so PK frames are not spent on empty AR
        // while makeup is still binding (makeup looked “late” vs normal filters).
        stopLivePreviewArSceneRenderWarmup();
        // Ensure any old effects/textures are released on the GL thread (not FinalizerDaemon).
        discardZegoGlBoundEffectRenderState();
        scheduleReleaseAllEffectsAndGlResources();
        // Critical: NvsVideoEffect from the previous Zego GL session must not be used after the
        // context is torn down — only clearing EffectRenderCore caused native crashes (no Java log)
        // when PK re-applied the same remote filter after StartLive.
        removeCurrentFilter();
        prewarmedArSceneEffect = null;
        prewarmedCaptureW = 0;
        prewarmedCaptureH = 0;
        loggedFirstMakeupRenderSuccess = false;
        firstMakeupVisibleRenderStreak = 0;
        pendingMakeupShaderWarmups.clear();
        makeupShaderWarmupScheduledBaseIds.clear();
        Log.d(TAG, "resetEffectRenderPipelineForNewCameraSession (new Zego GL session)");
    }

    /** Invalidate pending async filter/makeup apply runnables (call from live activity {@code onDestroy}). */
    public void cancelDeferredFilterApplyWork() {
        deferredFilterApplyGeneration.incrementAndGet();
    }

    /**
     * Builds {@code AR Scene} once (expensive) before the user taps makeup — idle +
     * delayed runs so
     * Zego {@link ZegoVideoConfig} is usually available for correct aspect.
     */
    public void scheduleArSceneEffectPrewarm() {
        final int gen = arScenePrewarmGeneration.incrementAndGet();
        mainHandler.postDelayed(() -> {
            if (gen != arScenePrewarmGeneration.get()) return;
            prewarmArSceneEffectShell();
        }, 250);
        mainHandler.postDelayed(() -> {
            if (gen != arScenePrewarmGeneration.get()) return;
            prewarmArSceneEffectShell();
        }, 1200);
        try {
            Looper.myQueue().addIdleHandler(() -> {
                if (gen != arScenePrewarmGeneration.get()) return false;
                prewarmArSceneEffectShell();
                return false;
            });
        } catch (Exception e) {
            Log.w(TAG, "scheduleArSceneEffectPrewarm idle: " + e.getMessage());
        }
    }

    /**
     * Synchronously create/replace the prewarmed AR Scene shell when makeup is about to hand off
     * (e.g. PK {@code onCreate}) so the first bind does not wait on delayed prewarm callbacks.
     */
    public void prewarmArSceneShellNowForLiveHandoff() {
        try {
            prewarmArSceneEffectShell();
        } catch (Throwable t) {
            Log.w(TAG, "prewarmArSceneShellNowForLiveHandoff: " + t.getMessage());
        }
    }

    /**
     * While camera preview runs with no filter/makeup active, render passive AR Scene for up to
     * {@code maxFrames} frames so first lipstick appears immediately.
     */
    public void requestLivePreviewArSceneRenderWarmup(int maxFrames) {
        if (maxFrames <= 0 || effectSdkContext == null) {
            return;
        }
        int cap = Math.min(maxFrames, 2000);
        livePreviewArWarmupFramesLeft.updateAndGet(cur -> Math.max(cur, cap));
        Log.d(TAG, "live preview AR warmup: budget ≤ " + cap + " frames");

        // Create the passive AR Scene on main thread immediately so it is ready to render on GL
        // frames (creating inside the GL callback can be unreliable depending on SDK build).
        mainHandler.post(() -> {
            if (effectSdkContext == null) {
                return;
            }
            synchronized (effectLock) {
                if (livePreviewPassiveArEffect != null) {
                    return;
                }
                // Reuse prewarmed shell if we have one (same AR Scene config), so warmup can start
                // with a valid instance right away.
                if (prewarmedArSceneEffect != null) {
                    livePreviewPassiveArEffect = prewarmedArSceneEffect;
                    prewarmedArSceneEffect = null;
                    Log.d(TAG, "✅ promoted prewarmed AR Scene → passive warmup instance");
                    return;
                }
            }
            try {
                NvsRational arAspect = captureAspectRationalForArScene();
                NvsVideoEffect e = effectSdkContext.createVideoEffect(
                        "AR Scene",
                        arAspect,
                        true);
                if (e != null) {
                    configureArSceneBaseParams(e);
                    synchronized (effectLock) {
                        if (livePreviewPassiveArEffect == null) {
                            livePreviewPassiveArEffect = e;
                            Log.d(TAG, "✅ passive AR Scene created (main thread warmup)");
                            e = null;
                        }
                    }
                    if (e != null) {
                        // Lost race: another thread created; release ours.
                        NvsVideoEffect finalE = e;
                        enqueueOnZegoGlThread(() -> tryReleaseMeisheObjectOnGlThread(finalE));
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "passive AR warmup main create: " + t.getMessage());
            }
        });
    }

    public void stopLivePreviewArSceneRenderWarmup() {
        livePreviewArWarmupFramesLeft.set(0);
        passiveArWarmupRenderSuccessCount.set(0);
        postedPassiveWarmupPrimeToMain.set(false);
        enqueueOnZegoGlThread(this::releaseLivePreviewPassiveArEffectOnGlThread);
    }

    /** Runs on main: marks first-makeup UI as satisfied after passive preview warmup. */
    private void applyPassiveWarmupFirstMakeupUiPrime() {
        if (firstMakeupPreviewReadyInSession) {
            return;
        }
        firstMakeupPreviewReadyInSession = true;
        // If a loader was somehow shown before warmup completed, dismiss it now.
        dismissFirstMakeupLoaderIfPending();
        Log.d(TAG, "✅ Passive AR preview warmed face/GPU — first makeup skips analysis overlay");
    }

    private void notePassiveArWarmupRenderSuccess() {
        int n = passiveArWarmupRenderSuccessCount.incrementAndGet();
        if (n < PASSIVE_WARMUP_SUCCESSES_TO_PRIME_FIRST_MAKEUP_UI) {
            return;
        }
        if (!postedPassiveWarmupPrimeToMain.compareAndSet(false, true)) {
            return;
        }
        mainHandler.post(this::applyPassiveWarmupFirstMakeupUiPrime);
    }

    private void releaseLivePreviewPassiveArEffectOnGlThread() {
        NvsVideoEffect e;
        synchronized (effectLock) {
            e = livePreviewPassiveArEffect;
            livePreviewPassiveArEffect = null;
        }
        tryReleaseMeisheObjectOnGlThread(e);
    }

    private void prewarmArSceneEffectShell() {
        if (effectSdkContext == null) {
            return;
        }
        int cw = 0;
        int ch = 0;
        try {
            ZegoExpressEngine eng = ZegoExpressEngine.getEngine();
            if (eng != null) {
                ZegoVideoConfig cfg = eng.getVideoConfig();
                if (cfg != null) {
                    cw = cfg.captureWidth;
                    ch = cfg.captureHeight;
                }
            }
        } catch (Throwable ignored) {
        }

        if (prewarmedArSceneEffect != null) {
            boolean hadSize = prewarmedCaptureW > 0 && prewarmedCaptureH > 0;
            boolean haveZego = cw > 0 && ch > 0;
            boolean same = hadSize && haveZego && prewarmedCaptureW == cw && prewarmedCaptureH == ch;
            if (same) {
                return;
            }
            // Still waiting for Zego to report size — keep the first placeholder shell.
            if (!hadSize && !haveZego) {
                return;
            }
            Log.d(TAG, "AR Scene prewarm: rebuilding shell (had " + prewarmedCaptureW + "x" + prewarmedCaptureH
                    + ", zego " + cw + "x" + ch + ")");
            prewarmedArSceneEffect = null;
        }

        try {
            prewarmedCaptureW = cw;
            prewarmedCaptureH = ch;
            NvsRational arAspect = captureAspectRationalForArScene();
            NvsVideoEffect e = effectSdkContext.createVideoEffect(
                    "AR Scene",
                    arAspect,
                    true);
            if (e == null) {
                Log.w(TAG, "prewarmArSceneEffectShell: createVideoEffect null");
                return;
            }
            configureArSceneBaseParams(e);
            prewarmedArSceneEffect = e;
            Log.d(TAG, "✅ AR Scene shell prewarmed (capture " + prewarmedCaptureW + "x" + prewarmedCaptureH + ")");
        } catch (Exception ex) {
            Log.w(TAG, "prewarmArSceneEffectShell: " + ex.getMessage());
        }
    }

    /**
     * Returns prewarmed shell if capture resolution still matches Zego (otherwise
     * drops cache).
     */
    private NvsVideoEffect takePrewarmedArSceneEffectMatchingAspect() {
        if (prewarmedArSceneEffect == null) {
            return null;
        }
        if (prewarmedCaptureW > 0 && prewarmedCaptureH > 0) {
            try {
                ZegoExpressEngine eng = ZegoExpressEngine.getEngine();
                if (eng != null) {
                    ZegoVideoConfig cur = eng.getVideoConfig();
                    if (cur != null && cur.captureWidth > 0 && cur.captureHeight > 0
                            && (cur.captureWidth != prewarmedCaptureW
                            || cur.captureHeight != prewarmedCaptureH)) {
                        Log.d(TAG, "Drop prewarmed AR Scene (capture size changed)");
                        prewarmedArSceneEffect = null;
                        return null;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        NvsVideoEffect e = prewarmedArSceneEffect;
        prewarmedArSceneEffect = null;
        return e;
    }

    /**
     * Static AR Scene setup shared by prewarm and live create (no per-pack ids).
     */
    /** Call after any AR Scene makeup bind (new instance, passive adopt, or reuse). */
    private void armMakeupGpuPrimeAfterBind() {
        // Always prime: passive AR warmup has no makeup package loaded. Skipping the burst when
        // {@link #firstMakeupPreviewReadyInSession} is true (UI-only priming) made the first pack
        // bind look “late” on video despite fast setStringVal logs.
        makeupFirstFrameTimeRampBurstPending.set(true);
        makeupPostBindHardSyncFramesLeft.set(15);
        makeupExtraPrimeAfterBindPending.set(true);
        Log.d(TAG, "armMakeupGpuPrimeAfterBind: time-ramp burst + hard-sync frames");
    }

    /**
     * Runs on Zego custom-video GL thread (via {@link #enqueueOnZegoGlThread} + {@link #drainGlThreadTasks}).
     * Extra {@code renderEffect} passes on the last camera texture — does not consume
     * {@link #makeupFirstFrameTimeRampBurstPending}; the following {@link #processZegoCameraFrame}
     * still runs the full 12-pass burst into the texture Zego displays.
     */
    private void glThreadPrimeMakeupAfterBindFromStash() {
        if (!makeupExtraPrimeAfterBindPending.get()) {
            return;
        }
        NvsVideoEffect makeup;
        synchronized (effectLock) {
            makeup = currentMakeupEffect;
        }
        if (makeup == null || effectSdkContext == null) {
            return;
        }
        int tex = lastCaptureTexId;
        int w = lastCaptureW;
        int h = lastCaptureH;
        long pts = lastCapturePtsMs;
        if (tex == 0 || w <= 0 || h <= 0) {
            // No camera texture yet — do not CAS; a later drain can still prime.
            return;
        }
        if (!makeupExtraPrimeAfterBindPending.compareAndSet(true, false)) {
            return;
        }
        try {
            if (effectRenderCore == null) {
                effectRenderCore = effectSdkContext.createEffectRenderCore();
                if (effectRenderCore != null) {
                    effectRenderCore.initialize(0);
                }
            }
            if (effectRenderCore == null) {
                return;
            }
            int out = ensureTmpTex(w, h);
            if (out == 0) {
                return;
            }
            NvsVideoResolution res = new NvsVideoResolution();
            res.imageWidth = w;
            res.imageHeight = h;
            res.imagePAR = new NvsRational(1, 1);
            int lastErr = 0;
            for (int k = 0; k < MAKEUP_BIND_TIME_RAMP_PASSES; k++) {
                int e = renderEffectWithGlRetry(
                        (NvsEffect) makeup,
                        tex,
                        res,
                        out,
                        pts + k * MAKEUP_BIND_TIME_RAMP_STEP_MS);
                lastErr = e;
                if (e != 0) {
                    break;
                }
            }
            GLES20.glFinish();
            if (lastErr != 0) {
                Log.w(TAG, "makeup stash-prime render err=" + lastErr);
            } else {
                Log.d(TAG, "✅ makeup stash-prime OK (" + MAKEUP_BIND_TIME_RAMP_PASSES
                        + " passes) — next frame still runs full time-ramp burst");
            }
        } catch (Throwable t) {
            Log.w(TAG, "makeup stash-prime: " + t.getMessage());
        }
    }

    private void configureArSceneBaseParams(NvsVideoEffect effect) {
        try {
            effect.setBooleanVal("Single Buffer Mode", false);
        } catch (Exception e) {
            Log.w(TAG, "Single Buffer Mode: " + e.getMessage());
        }
        try {
            java.lang.reflect.Method getManipulate = effect.getClass().getMethod("getARSceneManipulate");
            Object manipulate = getManipulate.invoke(effect);
            if (manipulate != null) {
                int detectionMode = resolveArSceneVideoDetectionMode();
                java.lang.reflect.Method m = manipulate.getClass().getMethod(
                        "setDetectionMode",
                        int.class);
                m.invoke(manipulate, detectionMode);
                try {
                    java.lang.reflect.Method probe = manipulate.getClass().getMethod(
                            "setDetectionAutoProbe",
                            boolean.class);
                    probe.invoke(manipulate, true);
                } catch (Exception ignored) {
                }
                // Default face confidence 0.7 can delay first detection; slightly lower helps live preview.
                try {
                    java.lang.reflect.Method conf = manipulate.getClass().getMethod(
                            "setFaceConfidenceThresh",
                            float.class);
                    conf.invoke(manipulate, 0.35f);
                } catch (Exception ignored) {
                }
                // Disable landmark smoothing so makeup aligns sooner (may be slightly less stable).
                try {
                    java.lang.reflect.Method sm = manipulate.getClass().getMethod(
                            "setDisableDetectionSmooth",
                            boolean.class);
                    sm.invoke(manipulate, true);
                } catch (Exception ignored) {
                }
            }
        } catch (Exception setDetErr) {
            Log.w(TAG, "ARScene base params: " + setDetErr.getMessage());
        }
        try {
            effect.setBooleanVal("Makeup Enabled", true);
        } catch (Exception setErr) {
            Log.e(TAG, "❌ setBooleanVal(Makeup Enabled) failed: " + setErr.getMessage());
        }
    }

    /**
     * Known AR Scene makeup slot names (must match {@code Makeup &lt;Part&gt; Package Id} keys).
     */
    private static final String[] AR_SCENE_MAKEUP_PART_IDS = {
            "Lip", "Eyelash", "Eyebrow", "Eyeshadow", "Eyeliner", "Blusher",
            "ColoredContact", "Shadow", "Brighten"
    };

    private static String canonicalArMakeupPartKey(String part) {
        if (part == null || part.trim().isEmpty()) {
            return "Lip";
        }
        String t = part.trim();
        for (String slot : AR_SCENE_MAKEUP_PART_IDS) {
            if (slot.equalsIgnoreCase(t)) {
                return slot;
            }
        }
        if (t.length() == 1) {
            return t.toUpperCase(Locale.US);
        }
        return t.substring(0, 1).toUpperCase(Locale.US) + t.substring(1);
    }

    /**
     * Re-binds every tracked makeup slot onto the given AR Scene (e.g. new effect instance or
     * after render-core reset). Callers on the main thread only.
     */
    private void syncAllStackedMakeupOntoArSceneEffect(NvsVideoEffect effect) {
        if (effect == null || stackedArSceneMakeupSlots.isEmpty()) {
            return;
        }
        for (Map.Entry<String, AppliedArMakeupSlot> e : stackedArSceneMakeupSlots.entrySet()) {
            AppliedArMakeupSlot slot = e.getValue();
            if (slot == null || slot.basePackageId == null || slot.basePackageId.isEmpty()) {
                continue;
            }
            applyMakeupParamsToArSceneEffect(
                    effect,
                    e.getKey(),
                    slot.basePackageId,
                    slot.versionedPackageId,
                    currentMakeupIntensity,
                    slot.recommendTintColor);
        }
    }

    private void applyMakeupParamsToArSceneEffect(
            NvsVideoEffect effect,
            String part,
            String basePackageId,
            String versionedPackageId,
            float intensity,
            @Nullable NvsColor recommendTintColor) {
        String p = canonicalArMakeupPartKey(part);
        // Do not clear other AR slots — allows Lip + Eyelash + … together. Same slot overwrites below.
        effect.setFloatVal("Makeup Intensity", intensity);
        applyArSceneMakeupPackageAndIntensity(
                effect, p, basePackageId, versionedPackageId, intensity, recommendTintColor);
    }

    // ─────────────────────────────────────────
    // MARK: Filter Selection
    // ─────────────────────────────────────────

    private void clearHandoffSelections() {
        synchronized (handoffLock) {
            handoffBackgroundFilterName = null;
            handoffMakeupFilterName = null;
            handoffColorFilterNames.clear();
        }
    }

    /** Clears only logical handoff ids (not GL state). Call from Start Live after packing PK intent. */
    public void clearHandoffFilterSelections() {
        clearHandoffSelections();
    }

    /**
     * Call on Start Live <b>before</b> {@link #prepareForPkHandoff()} while the current AR makeup is
     * still bound. Ensures {@link #makeupInstallCache} / {@link #remoteMakeupColdCache} are warm so PK
     * skips the slow install + human-detection path and makeup appears as soon as the new GL session
     * delivers frames.
     */
    public void warmMakeupInstallCacheForPkHandoff(Context context) {
        Context app = context.getApplicationContext();
        try {
            String fn = lastRequestedFilterName;
            if (fn == null || fn.isEmpty() || "None".equalsIgnoreCase(fn)) {
                return;
            }
            if (fn.startsWith(MAKEUP_PREFIX)) {
                String raw = fn.substring(MAKEUP_PREFIX.length());
                String folder = MeisheMakeupCatalog.resolveCanonicalAssetFolder(app, raw);
                if (folder == null || folder.isEmpty()) {
                    return;
                }
                if (makeupInstallCache.get(folder) != null) {
                    return;
                }
                String pkgId;
                synchronized (effectLock) {
                    pkgId = currentMakeupPackageId;
                }
                if (pkgId == null || pkgId.isEmpty()) {
                    return;
                }
                MakeupInfo info = readMakeupInfoFromAssets(app, folder);
                makeupInstallCache.put(folder, new MakeupColdApplyData(folder, info, pkgId));
                Log.d(TAG, "PK handoff: warmed makeupInstallCache folder=" + folder + " pkg=" + pkgId);
            } else if (fn.startsWith(REMOTE_MAKEUP_PREFIX)) {
                String lookupKey = fn.substring(REMOTE_MAKEUP_PREFIX.length());
                if (lookupKey.isEmpty()) {
                    return;
                }
                GetFilterResponse.FilterItem item = MeisheRemoteMakeupRegistry.get(lookupKey);
                if (item == null) {
                    return;
                }
                String cacheKey = MeisheRemoteMakeupRegistry.keyFor(item);
                if (cacheKey.isEmpty() || remoteMakeupColdCache.get(cacheKey) != null) {
                    return;
                }
                File dir = MeisheRemoteMakeupDownloader.getLocalRootDir(app, item);
                if (dir == null || !dir.isDirectory()) {
                    return;
                }
                String pkgId;
                synchronized (effectLock) {
                    pkgId = currentMakeupPackageId;
                }
                if (pkgId == null || pkgId.isEmpty()) {
                    return;
                }
                MakeupInfo info = readMakeupInfoFromInternalDir(dir);
                remoteMakeupColdCache.put(cacheKey, new MakeupColdApplyData(dir.getAbsolutePath(), info, pkgId));
                Log.d(TAG, "PK handoff: warmed remoteMakeupColdCache key=" + cacheKey);
            }
        } catch (Throwable t) {
            Log.w(TAG, "warmMakeupInstallCacheForPkHandoff: " + t.getMessage());
        }
    }

    private void recordHandoffMakeup(@Nullable String fullFilterName) {
        if (fullFilterName == null || fullFilterName.isEmpty()) {
            return;
        }
        synchronized (handoffLock) {
            handoffMakeupFilterName = fullFilterName;
        }
    }

    private void recordHandoffBackground(@Nullable String fullFilterName) {
        if (fullFilterName == null || fullFilterName.isEmpty()) {
            return;
        }
        synchronized (handoffLock) {
            handoffBackgroundFilterName = fullFilterName;
        }
    }

    private void appendHandoffColorFilter(@Nullable String filterName) {
        if (filterName == null || filterName.isEmpty() || "None".equalsIgnoreCase(filterName)) {
            return;
        }
        handoffColorFilterNames.add(filterName);
    }

    private static boolean hasText(@Nullable String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * API "Beauty" rows can be metadata-only (json/lic/facemesh) with no installable .videofx/.makeup.
     * Detect that shape so we can fallback to a built-in capture beauty effect instead of no-op.
     */
    private static boolean isRemoteBeautyMetaOnly(@Nullable GetFilterResponse.FilterItem item) {
        if (item == null) {
            return false;
        }
        boolean noVideoFx = !hasText(item.getVideofx_path());
        boolean noMakeupPack = !hasText(item.getMakeup_path())
                && !hasText(item.getMakeup_json_path())
                && !hasText(item.getExtra_json_path());
        boolean hasFaceMesh = hasText(item.getFacesmash_path());
        String category = item.getCategory_name() != null ? item.getCategory_name().trim().toLowerCase(Locale.ROOT) : "";
        boolean beautyCategory = category.contains("beauty");
        return noVideoFx && noMakeupPack && (hasFaceMesh || beautyCategory);
    }

    /**
     * Remote "beauty" rows should layer with the currently selected normal color filter.
     * They often represent face-mesh/makeup-like adjustments, not replacement color LUTs.
     */
    private static boolean isRemoteBeautySelection(@Nullable GetFilterResponse.FilterItem item) {
        if (item == null) {
            return false;
        }
        if (isRemoteBeautyMetaOnly(item)) {
            return true;
        }
        String category = item.getCategory_name() != null
                ? item.getCategory_name().trim().toLowerCase(Locale.ROOT)
                : "";
        if (category.contains("beauty")) {
            return true;
        }
        String name = item.getName() != null ? item.getName().trim().toLowerCase(Locale.ROOT) : "";
        return name.contains("beauty");
    }

    private static String normalizeBeautyBuiltinCandidate(@Nullable String rawName) {
        if (rawName == null) {
            return "";
        }
        String v = rawName.trim();
        if (v.isEmpty()) {
            return "";
        }
        // API naming often uses suffixes like "_DY" that built-in effect names may not expose.
        v = v.replace("_DY", "").replace("_dy", "").trim();
        return v;
    }

    private static final class FaceMeshParamBinding {
        final String customPackageIdKey;
        final String degreeKey;
        final float defaultDegree;

        FaceMeshParamBinding(String customPackageIdKey, String degreeKey, float defaultDegree) {
            this.customPackageIdKey = customPackageIdKey;
            this.degreeKey = degreeKey;
            this.defaultDegree = defaultDegree;
        }
    }

    @Nullable
    private static FaceMeshParamBinding resolveFaceMeshBinding(@Nullable GetFilterResponse.FilterItem item) {
        String name = item != null ? normalizeBeautyBuiltinCandidate(item.getName()) : "";
        if (name.isEmpty()) {
            return null;
        }
        String n = name.toLowerCase(Locale.ROOT).replace("_", " ");
        if (n.contains("nose width")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Nose Width Custom Package Id",
                    "Face Mesh Nose Width Degree",
                    1.0f);
        }
        if (n.contains("nose length")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Nose Length Custom Package Id",
                    "Face Mesh Nose Length Degree",
                    1.0f);
        }
        if (n.contains("face width")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Face Width Custom Package Id",
                    "Face Mesh Face Width Degree",
                    1.0f);
        }
        if (n.contains("face size")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Face Size Custom Package Id",
                    "Face Mesh Face Size Degree",
                    1.0f);
        }
        if (n.contains("malar width") || n.contains("cheek width")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Malar Width Custom Package Id",
                    "Face Mesh Malar Width Degree",
                    1.0f);
        }
        if (n.contains("jaw width")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Jaw Width Custom Package Id",
                    "Face Mesh Jaw Width Degree",
                    1.0f);
        }
        if (n.contains("chin length")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Chin Length Custom Package Id",
                    "Face Mesh Chin Length Degree",
                    1.0f);
        }
        if (n.contains("eye distance")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eye Distance Custom Package Id",
                    "Face Mesh Eye Distance Degree",
                    1.0f);
        }
        if (n.contains("nose bridge width")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Nose Bridge Width Custom Package Id",
                    "Face Mesh Nose Bridge Width Degree",
                    1.0f);
        }
        if (n.contains("nose head width") || n.contains("nose tip")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Nose Head Width Custom Package Id",
                    "Face Mesh Nose Head Width Degree",
                    1.0f);
        }
        if (n.contains("temple width")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Temple Width Custom Package Id",
                    "Face Mesh Temple Width Degree",
                    1.0f);
        }
        if (n.contains("head size")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Head Size Custom Package Id",
                    "Face Mesh Head Size Degree",
                    1.0f);
        }
        if (n.contains("philtrum")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Philtrum Length Custom Package Id",
                    "Face Mesh Philtrum Length Degree",
                    1.0f);
        }
        if (n.contains("eye size")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eye Size Custom Package Id",
                    "Face Mesh Eye Size Degree",
                    1.0f);
        }
        if (n.contains("eye corner stretch")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eye Corner Stretch Custom Package Id",
                    "Face Mesh Eye Corner Stretch Degree",
                    1.0f);
        }
        if (n.contains("eye angle")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eye Angle Custom Package Id",
                    "Face Mesh Eye Angle Degree",
                    1.0f);
        }
        if (n.contains("eye arc")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eye Arc Custom Package Id",
                    "Face Mesh Eye Arc Degree",
                    1.0f);
        }
        if (n.contains("eye width")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eye Width Custom Package Id",
                    "Face Mesh Eye Width Degree",
                    1.0f);
        }
        if (n.contains("eye height")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eye Height Custom Package Id",
                    "Face Mesh Eye Height Degree",
                    1.0f);
        }
        if (n.contains("eyebrow angle")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eyebrow Angle Custom Package Id",
                    "Face Mesh Eyebrow Angle Degree",
                    1.0f);
        }
        if (n.contains("eyebrow thickness")) {
            return new FaceMeshParamBinding(
                    "Face Mesh Eyebrow Thickness Custom Package Id",
                    "Face Mesh Eyebrow Thickness Degree",
                    1.0f);
        }
        return null;
    }

    private static int resolveFaceMeshAssetPackageType() {
        for (String field : new String[]{
                "ASSET_PACKAGE_TYPE_FACE_MESH",
                "ASSET_PACKAGE_TYPE_FACEMESH"
        }) {
            try {
                java.lang.reflect.Field f = NvsAssetPackageManager.class.getField(field);
                return f.getInt(null);
            } catch (Throwable ignored) {
            }
        }
        return NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX;
    }

    private static String stripSuffix(String name, String suffix) {
        if (name == null || suffix == null || !name.endsWith(suffix)) {
            return name;
        }
        return name.substring(0, name.length() - suffix.length());
    }

    private static List<String> buildFaceMeshPackageIdCandidates(String installedPackageId, File faceMeshFile) {
        ArrayList<String> out = new ArrayList<>();
        if (installedPackageId != null && !installedPackageId.trim().isEmpty()) {
            out.add(installedPackageId.trim());
        }
        if (faceMeshFile != null) {
            String base = stripSuffix(faceMeshFile.getName(), ".facemesh");
            if (base != null && !base.isEmpty() && !out.contains(base)) {
                out.add(base);
            }
            if (base != null) {
                String unversioned = base.replaceFirst("\\.\\d+$", "");
                if (!unversioned.isEmpty() && !out.contains(unversioned)) {
                    out.add(unversioned);
                }
            }
        }
        return out;
    }

    private String installRemoteFaceMeshPackage(@NonNull File localRootDir, @Nullable String preferredLicPath)
            throws Exception {
        if (effectSdkContext == null) {
            throw new IllegalStateException("EffectSdkContext null");
        }
        File faceMesh = findFirstFileWithSuffix(localRootDir, ".facemesh");
        if (faceMesh == null) {
            throw new IllegalStateException("No .facemesh in " + localRootDir);
        }
        NvsAssetPackageManager pkgMgr = effectSdkContext.getAssetPackageManager();
        if (pkgMgr == null) {
            throw new IllegalStateException("AssetPackageManager null");
        }
        String lic = preferredLicPath;
        if (lic == null || lic.isEmpty()) {
            File licFile = findFirstFileWithSuffix(localRootDir, ".lic");
            lic = licFile != null ? licFile.getAbsolutePath() : "";
        }

        int type = resolveFaceMeshAssetPackageType();
        StringBuilder outPkgId = new StringBuilder();
        int err = pkgMgr.installAssetPackage(
                faceMesh.getAbsolutePath(),
                lic,
                type,
                true,
                outPkgId);
        if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
            outPkgId.setLength(0);
            err = pkgMgr.installAssetPackage(
                    localRootDir.getAbsolutePath(),
                    lic,
                    type,
                    true,
                    outPkgId);
        }
        if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED
                && type != NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX) {
            outPkgId.setLength(0);
            err = pkgMgr.installAssetPackage(
                    faceMesh.getAbsolutePath(),
                    lic,
                    NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                    true,
                    outPkgId);
        }
        if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
            throw new IllegalStateException("FaceMesh install failed code=" + err);
        }

        String pkgId = outPkgId.toString();
        if (pkgId == null || pkgId.trim().isEmpty()) {
            pkgId = pkgMgr.getAssetPackageIdFromAssetPackageFilePath(faceMesh.getAbsolutePath());
        }
        if (pkgId == null || pkgId.trim().isEmpty()) {
            throw new IllegalStateException("FaceMesh package id empty after install");
        }
        return pkgId.trim();
    }

    private NvsVideoEffect obtainOrCreateArSceneEffectForFaceMesh() {
        synchronized (effectLock) {
            if (currentMakeupEffect != null) {
                return currentMakeupEffect;
            }
        }
        NvsVideoEffect effect = takePrewarmedArSceneEffectMatchingAspect();
        if (effect == null) {
            NvsRational arAspect = captureAspectRationalForArScene();
            effect = effectSdkContext.createVideoEffect("AR Scene", arAspect, true);
            if (effect == null) {
                return null;
            }
            configureArSceneBaseParams(effect);
        }
        synchronized (effectLock) {
            if (currentMakeupEffect == null) {
                currentMakeupEffect = effect;
            } else {
                effect = currentMakeupEffect;
            }
        }
        return effect;
    }

    private boolean applyRemoteBeautyFaceMeshFromInternalDir(
            Context appCtx,
            @Nullable GetFilterResponse.FilterItem item,
            @NonNull File localRootDir) {
        try {
            FaceMeshParamBinding binding = resolveFaceMeshBinding(item);
            if (binding == null) {
                Log.w(TAG, "FaceMesh mapping unavailable for beauty name=" + (item != null ? item.getName() : "null"));
                return false;
            }
            File faceMesh = findFirstFileWithSuffix(localRootDir, ".facemesh");
            if (faceMesh == null) {
                Log.w(TAG, "No .facemesh in remote beauty folder: " + localRootDir);
                return false;
            }

            String packageId = installRemoteFaceMeshPackage(localRootDir, null);
            NvsVideoEffect arScene = obtainOrCreateArSceneEffectForFaceMesh();
            if (arScene == null) {
                Log.e(TAG, "FaceMesh apply failed: AR Scene is null");
                return false;
            }

            try {
                arScene.setBooleanVal("Beauty Shape", true);
            } catch (Exception ignored) {
            }
            arScene.setBooleanVal("Face Mesh Internal Enabled", true);

            List<String> ids = buildFaceMeshPackageIdCandidates(packageId, faceMesh);
            boolean pkgBound = false;
            for (String id : ids) {
                try {
                    arScene.setStringVal(binding.customPackageIdKey, id);
                    pkgBound = true;
                    break;
                } catch (Exception e) {
                    Log.w(TAG, "FaceMesh setStringVal failed: " + binding.customPackageIdKey + "=" + id + " :: " + e.getMessage());
                }
            }
            if (!pkgBound) {
                Log.e(TAG, "FaceMesh package bind failed for key=" + binding.customPackageIdKey + " ids=" + ids);
                return false;
            }

            arScene.setFloatVal(binding.degreeKey, binding.defaultDegree);
            synchronized (effectLock) {
                currentMakeupUsesArScenePartParams = true;
                currentFaceMeshDegreeKey = binding.degreeKey;
                currentFilterName = item != null && hasText(item.getName()) ? item.getName() : "FaceMeshBeauty";
            }
            armMakeupGpuPrimeAfterBind();
            enqueueOnZegoGlThread(this::glThreadPrimeMakeupAfterBindFromStash);
            schedulePostBindMakeupPrimePokes();
            Log.d(TAG, "✅ Remote beauty facemesh applied on AR Scene key=" + binding.customPackageIdKey + " degreeKey=" + binding.degreeKey);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "applyRemoteBeautyFaceMeshFromInternalDir failed", t);
            return false;
        }
    }

    private void applyRemoteBeautyBuiltinFallback(@Nullable GetFilterResponse.FilterItem item) {
        if (streamingContext == null) {
            Log.e(TAG, "❌ Beauty fallback failed: streamingContext null");
            moveBridgeToEnd();
            return;
        }

        String rawName = item != null ? item.getName() : null;
        String normalized = normalizeBeautyBuiltinCandidate(rawName);
        String[] candidates = new String[] {
                rawName != null ? rawName.trim() : "",
                normalized,
                normalized.replace("_", " "),
                "Beauty"
        };

        for (String candidate : candidates) {
            if (candidate == null || candidate.isEmpty()) {
                continue;
            }
            try {
                NvsCaptureVideoFx fx = streamingContext.appendBuiltinCaptureVideoFx(candidate);
                if (fx != null) {
                    stackedBuiltinCaptureFx.add(fx);
                    currentFx = fx;
                    currentFilterName = rawName != null && !rawName.isEmpty() ? rawName : candidate;
                    activePackagedAssetFolder = null;
                    synchronized (effectLock) {
                        currentFaceMeshDegreeKey = null;
                    }
                    Log.d(TAG, "✅ Remote beauty fallback applied as builtin capture FX: " + candidate);
                    reassertMakeupAfterStackedFilterChange();
                    moveBridgeToEnd();
                    return;
                }
            } catch (Throwable ignored) {
            }
        }

        Log.e(TAG, "❌ Remote beauty fallback failed: no matching builtin FX. name="
                + (rawName != null ? rawName : "null"));
        moveBridgeToEnd();
    }

    public void setFilter(Context context, String filterName) {
        // Remember selection so other screens (e.g. PK) can re-apply after their GL pipeline restarts.
        lastRequestedFilterName = (filterName == null || filterName.isEmpty()) ? "None" : filterName;

        // Do NOT call discardZegoGlBoundEffectRenderState() on every selection: releasing
        // NvsEffectRenderCore here breaks AR Scene makeup when the user stacks a normal filter
        // after makeup. Session handoff uses resetEffectRenderPipelineForNewCameraSession();
        // renderEffectWithGlRetry recreates the core if the EGL context is stale.

        if (filterName != null && filterName.startsWith(MAKEUP_LEVEL_PREFIX)) {
            try {
                float v = Float.parseFloat(filterName.substring(MAKEUP_LEVEL_PREFIX.length()));
                setMakeupIntensity(v);
            } catch (Exception ignored) {
            }
            moveBridgeToEnd();
            return;
        }

        if (filterName != null && filterName.startsWith(MAKEUP_PREFIX)) {
            recordHandoffMakeup(filterName);
            final String folder = filterName.substring(MAKEUP_PREFIX.length());
            final Context ctx = context.getApplicationContext();
            final int applyGen = deferredFilterApplyGeneration.get();
            // 1) Show loader on main. 2) Double-post apply so ProgressDialog can attach +
            // draw before
            // heavy work. 3) resolve/install run off main (see applyPackagedMakeupSdk).
            final Runnable applyAndBridge = () -> {
                if (applyGen != deferredFilterApplyGeneration.get()) {
                    moveBridgeToEnd();
                    return;
                }
                applyPackagedMakeupSdk(ctx, folder, this::moveBridgeToEnd);
            };
            if (Looper.myLooper() == Looper.getMainLooper()) {
                requestFirstMakeupLoaderIfNeeded();
                applyAndBridge.run();
            } else {
                mainHandler.post(() -> {
                    requestFirstMakeupLoaderIfNeeded();
                    mainHandler.post(applyAndBridge);
                });
            }
            return;
        }

        if (filterName != null && filterName.startsWith(REMOTE_MAKEUP_PREFIX)) {
            final String key = filterName.substring(REMOTE_MAKEUP_PREFIX.length());
            final GetFilterResponse.FilterItem item = MeisheRemoteMakeupRegistry.get(key);
            if (item == null) {
                Log.e(TAG, "Remote makeup not registered: " + key);
                dismissFirstMakeupLoaderIfPending();
                moveBridgeToEnd();
                return;
            }
            recordHandoffMakeup(filterName);
            final Context appCtx = context.getApplicationContext();
            final int applyGenRm = deferredFilterApplyGeneration.get();
            MakeupColdApplyData warmRm = remoteMakeupColdCache.get(key);
            if (warmRm != null && effectSdkContext != null) {
                Log.d(TAG, "Remote makeup fast apply from cold cache: " + key);
                final Runnable bindAndBridge = () -> {
                    if (applyGenRm != deferredFilterApplyGeneration.get()) {
                        moveBridgeToEnd();
                        return;
                    }
                    bindMakeupAfterColdInstall(appCtx, warmRm, this::moveBridgeToEnd);
                };
                if (Looper.myLooper() == Looper.getMainLooper()) {
                    requestFirstMakeupLoaderIfNeeded();
                    bindAndBridge.run();
                } else {
                    mainHandler.post(() -> {
                        requestFirstMakeupLoaderIfNeeded();
                        mainHandler.post(bindAndBridge);
                    });
                }
                return;
            }
            final Runnable applyAndBridge = () -> {
                if (applyGenRm != deferredFilterApplyGeneration.get()) {
                    moveBridgeToEnd();
                    return;
                }
                applyRemoteMakeupFromInternalDir(appCtx, item, this::moveBridgeToEnd);
            };
            if (Looper.myLooper() == Looper.getMainLooper()) {
                requestFirstMakeupLoaderIfNeeded();
                applyAndBridge.run();
            } else {
                mainHandler.post(() -> {
                    requestFirstMakeupLoaderIfNeeded();
                    mainHandler.post(applyAndBridge);
                });
            }
            return;
        }

        if (filterName != null && filterName.startsWith(BACKGROUND_PREFIX)) {
            recordHandoffBackground(filterName);
            final String key = filterName.substring(BACKGROUND_PREFIX.length());
            applySegmentationBackground(context, key);
            moveBridgeToEnd();
            return;
        }

        if (filterName != null && filterName.startsWith(REMOTE_FILTER_PREFIX)) {
            String key = filterName.substring(REMOTE_FILTER_PREFIX.length());
            final GetFilterResponse.FilterItem item = MeisheRemoteFilterRegistry.get(key);
            if (item == null) {
                Log.e(TAG, "Remote filter not registered: " + key);
                moveBridgeToEnd();
                return;
            }
            final boolean preserveExistingNormalFilters = isRemoteBeautySelection(item);
            if (!preserveExistingNormalFilters) {
                // Normal color filters should REPLACE the old normal filter, not stack.
                synchronized (handoffLock) {
                    handoffColorFilterNames.clear();
                }
                removeNormalFiltersOnlyPreserveMakeupAndSegmentation();
                appendHandoffColorFilter(filterName);
            } else {
                Log.d(TAG, "Remote beauty selection keeps existing normal filter: " + item.getName());
            }
            final Context appCtx = context.getApplicationContext();
            final int applyGenRf = deferredFilterApplyGeneration.get();
            if (remoteFilterExecutor == null) {
                remoteFilterExecutor = Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r, "MeisheRemoteFilter");
                    t.setPriority(Thread.NORM_PRIORITY - 1);
                    return t;
                });
            }
            remoteFilterExecutor.execute(() -> {
                try {
                    MeisheRemoteFilterDownloader.ensureDownloaded(appCtx, item);
                    final File localRootDir = MeisheRemoteFilterDownloader.getLocalRootDir(appCtx, item);
                    final String dir = localRootDir.getAbsolutePath();
                    mainHandler.post(() -> {
                        if (applyGenRf != deferredFilterApplyGeneration.get()) {
                            return;
                        }
                        if (isRemoteBeautyMetaOnly(item)
                                && findFirstFileWithSuffix(localRootDir, ".videofx") == null) {
                            if (applyRemoteBeautyFaceMeshFromInternalDir(appCtx, item, localRootDir)) {
                                moveBridgeToEnd();
                                return;
                            }
                            Log.w(TAG, "No remote .videofx for beauty metadata-only item; "
                                    + "falling back to builtin capture beauty. name=" + item.getName());
                            applyRemoteBeautyBuiltinFallback(item);
                            return;
                        }
                        try {
                            applyPackagedEffectFromInternalDir(appCtx, dir);
                        } catch (Throwable t) {
                            Log.e(TAG, "Remote filter apply on main failed", t);
                            moveBridgeToEnd();
                        }
                    });
                } catch (Exception e) {
                    Log.e(TAG, "Remote filter download failed", e);
                    mainHandler.post(() -> {
                        if (applyGenRf != deferredFilterApplyGeneration.get()) {
                            return;
                        }
                        moveBridgeToEnd();
                    });
                }
            });
            return;
        }

        // "None" clears segmentation, makeup, stacked Effect SDK filters, and builtin capture FX.
        if (filterName == null || filterName.isEmpty() || filterName.equals("None")) {
            lastRequestedFilterName = "None";
            clearHandoffSelections();
            removeCurrentFilter();
            Log.d(TAG, "Filter cleared (all stacked filters)");
            moveBridgeToEnd();
            return;
        }
        if (streamingContext == null) {
            Log.e(TAG, "❌ streamingContext null");
            return;
        }

        if (isPackagedAssetFolder(filterName)) {
            // Normal filters should REPLACE the old normal filter, not stack.
            synchronized (handoffLock) {
                handoffColorFilterNames.clear();
            }
            removeNormalFiltersOnlyPreserveMakeupAndSegmentation();
            appendHandoffColorFilter(filterName);
            applyPackagedEffectSdk(context, filterName);
        } else {
            // Normal filters should REPLACE the old normal filter, not stack.
            synchronized (handoffLock) {
                handoffColorFilterNames.clear();
            }
            removeNormalFiltersOnlyPreserveMakeupAndSegmentation();

            NvsCaptureVideoFx fx = streamingContext.appendBuiltinCaptureVideoFx(filterName);
            if (fx != null) {
                appendHandoffColorFilter(filterName);
                stackedBuiltinCaptureFx.add(fx);
                currentFx = fx;
                currentFilterName = filterName;
                activePackagedAssetFolder = null;
                Log.d(TAG, "✅ Builtin filter stacked: " + filterName + " (count="
                        + stackedBuiltinCaptureFx.size() + ")");
                reassertMakeupAfterStackedFilterChange();
            } else {
                Log.e(TAG, "❌ Unknown filter: " + filterName);
            }
        }
        moveBridgeToEnd();
    }

    public String getLastRequestedFilterName() {
        return lastRequestedFilterName;
    }

    /** True for bundled/API makeup id strings used on the Start→PK handoff path. */
    public static boolean isMakeupSelectionFilterName(@Nullable String filterName) {
        return filterName != null
                && !filterName.isEmpty()
                && (filterName.startsWith(MAKEUP_PREFIX) || filterName.startsWith(REMOTE_MAKEUP_PREFIX));
    }

    @Nullable
    public String getHandoffBackgroundFilterName() {
        synchronized (handoffLock) {
            return handoffBackgroundFilterName;
        }
    }

    @Nullable
    public String getHandoffMakeupFilterName() {
        synchronized (handoffLock) {
            return handoffMakeupFilterName;
        }
    }

    public ArrayList<String> getHandoffColorFilterNamesSnapshot() {
        return new ArrayList<>(handoffColorFilterNames);
    }

    /**
     * Re-apply Start Live selections on PK: background → makeup → stacked color filters.
     * When both makeup and colors are present, colors run after makeup bind completes
     * ({@link #bindMakeupAfterColdInstall}).
     */
    public void applyLiveHandoffFilterStack(
            Context context,
            @Nullable String backgroundFilterName,
            @Nullable String makeupFilterName,
            @Nullable List<String> colorFilterNames) {
        Context app = context.getApplicationContext();
        synchronized (handoffLock) {
            pkHandoffPendingColorFiltersAfterMakeup = null;
        }
        if (backgroundFilterName != null && !backgroundFilterName.isEmpty()) {
            setFilter(app, backgroundFilterName);
        }
        boolean hasColors = colorFilterNames != null && !colorFilterNames.isEmpty();
        if (makeupFilterName != null && !makeupFilterName.isEmpty()) {
            if (hasColors) {
                synchronized (handoffLock) {
                    pkHandoffPendingColorFiltersAfterMakeup = new ArrayList<>(colorFilterNames);
                }
            }
            setFilter(app, makeupFilterName);
        } else if (hasColors) {
            for (String c : colorFilterNames) {
                if (c != null && !c.isEmpty() && !"None".equalsIgnoreCase(c)) {
                    setFilter(app, c);
                }
            }
        }
    }

    private void finishMakeupBindWithOptionalPkHandoffColors(Context context, @Nullable Runnable onComplete) {
        final Runnable complete = onComplete != null ? onComplete : () -> { };
        final ArrayList<String> tailColors;
        synchronized (handoffLock) {
            tailColors = pkHandoffPendingColorFiltersAfterMakeup;
            pkHandoffPendingColorFiltersAfterMakeup = null;
        }
        if (tailColors != null && !tailColors.isEmpty()) {
            Context app = context.getApplicationContext();
            mainHandler.post(() -> {
                for (String c : tailColors) {
                    if (c != null && !c.isEmpty() && !"None".equalsIgnoreCase(c)) {
                        setFilter(app, c);
                    }
                }
                safeRunOnMain(mainHandler, complete);
            });
        } else {
            safeRunOnMain(mainHandler, complete);
        }
    }

    private void applyPackagedEffectSdk(Context context, String assetFolder) {
        activePackagedAssetFolder = assetFolder;
        Log.d(TAG, "✅ Packaged filter selected (Effect SDK): " + assetFolder);

        if (effectSdkContext == null) {
            Log.e(TAG, "❌ EffectSdkContext null (call setupMeishe first)");
            return;
        }

        try {
            PackagedPaths paths = resolvePackagedPaths(context, assetFolder);
            if (paths.videofxPath == null || paths.videofxPath.isEmpty()) {
                Log.e(TAG, "❌ No .videofx found for " + assetFolder + " (copy assets into " + assetFolder + "/)");
                return;
            }

            if (paths.isPostPackage) {
                Log.d(TAG, "Package flags: isPostPackage=1 kind=" + paths.kind
                        + " — trying folder install first, then single .videofx if needed");
            }

            NvsAssetPackageManager pkgMgr = effectSdkContext.getAssetPackageManager();
            if (pkgMgr == null) {
                Log.e(TAG, "❌ EffectSDK AssetPackageManager null");
                return;
            }

            String licArg = paths.licPath != null ? paths.licPath : "";
            StringBuilder outPkgId = new StringBuilder();
            int err;

            // Post/timeline-style packages (e.g. Spring flowers: kind 9) often need full
            // folder install
            if (paths.isPostPackage && paths.internalDir != null) {
                outPkgId = new StringBuilder();
                err = pkgMgr.installAssetPackage(
                        paths.internalDir,
                        licArg,
                        NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                        true,
                        outPkgId);
                Log.d(TAG, "EffectSDK install (internal dir) result=" + err + " id=" + outPkgId);
            } else {
                err = Integer.MIN_VALUE; // force file path branch below
            }

            if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                    && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                outPkgId = new StringBuilder();
                err = pkgMgr.installAssetPackage(
                        paths.videofxPath,
                        paths.licPath,
                        NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                        true,
                        outPkgId);
                Log.d(TAG, "EffectSDK install (.videofx file) result=" + err + " id=" + outPkgId);
            }

            if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                    && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                Log.e(TAG, "❌ EffectSDK install failed code=" + err);
                return;
            }

            String fxId = outPkgId.length() > 0 ? outPkgId.toString() : paths.uuid;
            NvsVideoEffect effect = effectSdkContext.createVideoEffect(fxId, new NvsRational(9, 16), true);
            if (effect == null) {
                Log.e(TAG, "❌ createVideoEffect null for " + fxId);
                return;
            }

            appendStackedEffectVideoFilter(effect);
            currentFilterName = paths.displayName != null ? paths.displayName : assetFolder;
            int stackTotal;
            synchronized (effectLock) {
                stackTotal = stackedEffectVideoFilters.size();
            }
            Log.d(TAG, "✅ Effect SDK video effect stacked: " + fxId + " (" + currentFilterName + ") total="
                    + stackTotal);
            reassertMakeupAfterStackedFilterChange();
        } catch (Exception e) {
            Log.e(TAG, "applyPackagedEffectSdk failed for " + assetFolder, e);
        }
    }

    private static File findFirstFileWithSuffix(File dir, String suffix) {
        if (dir == null || !dir.isDirectory() || suffix == null) {
            return null;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return null;
        }
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(suffix)) {
                return f;
            }
        }
        return null;
    }

    private static void copyFileFully(File src, File dst) throws IOException {
        try (FileInputStream in = new FileInputStream(src);
             FileOutputStream out = new FileOutputStream(dst)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            out.flush();
        }
    }

    /** True if {@code id} is non-empty and not Meishe's placeholder null-UUID. */
    private static boolean isUsableMeishePackageId(@Nullable String id) {
        if (id == null) {
            return false;
        }
        String u = id.trim();
        if (u.isEmpty()) {
            return false;
        }
        String lower = u.toLowerCase(Locale.ROOT);
        if (MEISHE_NULL_PACKAGE_UUID.equals(lower)) {
            return false;
        }
        return !"00000000000000000000000000000000".equals(lower);
    }

    /**
     * Error 9 = {@link NvsAssetPackageManager#ASSET_PACKAGE_MANAGER_ERROR_PERMISSION}: asset license
     * must exist and is usually expected as {@code <packageUuid>.lic} next to the package (see
     * {@link #installPackagedFilter}).
     *
     * @param fallbackUuidFromInfo uuid from {@code info.json} (often parsed from server config json)
     */
    private String prepareRemoteAssetLicensePath(
            NvsAssetPackageManager pkgMgr,
            String internalAbsDir,
            String videofxAbsPath,
            String fallbackUuidFromInfo) {
        if (internalAbsDir == null || videofxAbsPath == null) {
            return "";
        }
        File dir = new File(internalAbsDir);
        File anyLic = findFirstFileWithSuffix(dir, ".lic");
        if (anyLic == null) {
            return "";
        }

        File bogusLic = new File(dir, MEISHE_NULL_PACKAGE_UUID + ".lic");
        if (bogusLic.exists()) {
            // noinspection ResultOfMethodCallIgnored
            bogusLic.delete();
        }

        String pkgId = null;
        if (pkgMgr != null) {
            try {
                pkgId = pkgMgr.getAssetPackageIdFromAssetPackageFilePath(videofxAbsPath);
            } catch (Throwable t) {
                Log.w(TAG, "getAssetPackageIdFromAssetPackageFilePath: " + t.getMessage());
            }
        }
        String nameId = isUsableMeishePackageId(pkgId) ? pkgId.trim() : null;
        if (nameId == null && isUsableMeishePackageId(fallbackUuidFromInfo)) {
            nameId = fallbackUuidFromInfo.trim();
        }
        if (nameId == null) {
            Log.w(TAG, "No usable package UUID for .lic naming (SDK returned placeholder or empty); "
                    + "using downloaded license as-is: " + anyLic.getName());
            return anyLic.getAbsolutePath();
        }

        Log.d(TAG, "Remote filter package id for license file: " + nameId);
        File target = new File(dir, nameId + ".lic");
        if (target.exists() && target.length() > 0) {
            return target.getAbsolutePath();
        }
        try {
            copyFileFully(anyLic, target);
            if (target.length() > 0) {
                Log.d(TAG, "Copied asset license → " + target.getName());
                return target.getAbsolutePath();
            }
        } catch (IOException e) {
            Log.w(TAG, "prepareRemoteAssetLicensePath copy: " + e.getMessage());
        }
        return anyLic.getAbsolutePath();
    }

    private int installRemoteVideoFxWithManager(
            NvsAssetPackageManager pkgMgr,
            PackagedPaths paths,
            String licArg,
            StringBuilder outPkgId) {
        if (pkgMgr == null || paths == null || outPkgId == null) {
            return NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_INVALID_PACKAGE;
        }
        String lic = licArg != null ? licArg : "";
        outPkgId.setLength(0);
        // Same order as asset pipeline: install whole folder first (post / multi-file packages).
        int err = pkgMgr.installAssetPackage(
                paths.internalDir,
                lic,
                NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                true,
                outPkgId);
        Log.d(TAG, "Remote install (folder) result=" + err + " id=" + outPkgId);

        if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
            outPkgId.setLength(0);
            err = pkgMgr.installAssetPackage(
                    paths.videofxPath,
                    lic,
                    NvsAssetPackageManager.ASSET_PACKAGE_TYPE_VIDEOFX,
                    true,
                    outPkgId);
            Log.d(TAG, "Remote install (.videofx file) result=" + err + " id=" + outPkgId);
        }
        return err;
    }

    private PackagedPaths resolvePackagedPathsInternal(String internalAbsDir) throws Exception {
        MeisheFilterCatalog.PackageInfo info = MeisheFilterCatalog.readPackageInfoFromInternalDir(internalAbsDir);
        File dir = new File(internalAbsDir);
        String videofx = null;
        if (info.packageFileName != null && !info.packageFileName.isEmpty()) {
            File f = new File(dir, info.packageFileName);
            if (f.exists()) {
                videofx = f.getAbsolutePath();
            }
        }
        if (videofx == null) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f.getName().endsWith(".videofx")) {
                        videofx = f.getAbsolutePath();
                        break;
                    }
                }
            }
        }
        String lic = null;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.getName().endsWith(".lic")) {
                    lic = f.getAbsolutePath();
                    break;
                }
            }
        }
        PackagedPaths p = new PackagedPaths();
        p.videofxPath = videofx;
        p.licPath = lic;
        p.uuid = info.uuid;
        p.displayName = info.displayName;
        p.internalDir = internalAbsDir;
        p.isPostPackage = info.isPostPackage == 1;
        p.kind = info.kind;
        return p;
    }

    /**
     * Same as {@link #applyPackagedEffectSdk} but package files live under internal storage
     * (downloaded from API). Must run on main thread; calls {@link #moveBridgeToEnd()} when done.
     */
    private void applyPackagedEffectFromInternalDir(Context context, String internalAbsDir) {
        activePackagedAssetFolder = null;
        Log.d(TAG, "✅ Remote packaged filter (Effect SDK): " + internalAbsDir);

        if (effectSdkContext == null) {
            Log.e(TAG, "❌ EffectSdkContext null (call setupMeishe first)");
            moveBridgeToEnd();
            return;
        }

        try {
            PackagedPaths paths = resolvePackagedPathsInternal(internalAbsDir);
            if (paths.videofxPath == null || paths.videofxPath.isEmpty()) {
                Log.e(TAG, "❌ No .videofx in remote folder " + internalAbsDir);
                moveBridgeToEnd();
                return;
            }

            final String uuidFromInfo = paths.uuid;

            NvsAssetPackageManager pkgMgr = effectSdkContext.getAssetPackageManager();
            if (pkgMgr == null) {
                Log.e(TAG, "❌ EffectSDK AssetPackageManager null");
                moveBridgeToEnd();
                return;
            }

            String licArg = prepareRemoteAssetLicensePath(pkgMgr, internalAbsDir, paths.videofxPath, uuidFromInfo);
            try {
                String realId = pkgMgr.getAssetPackageIdFromAssetPackageFilePath(paths.videofxPath);
                if (isUsableMeishePackageId(realId)) {
                    paths.uuid = realId.trim();
                }
            } catch (Throwable ignored) {
            }

            StringBuilder outPkgId = new StringBuilder();
            int err = installRemoteVideoFxWithManager(pkgMgr, paths, licArg, outPkgId);

            if (err == NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_PERMISSION
                    && streamingContext != null) {
                NvsAssetPackageManager streamMgr = streamingContext.getAssetPackageManager();
                if (streamMgr != null && streamMgr != pkgMgr) {
                    Log.w(TAG, "Retry remote install with streaming AssetPackageManager (permission error)");
                    licArg = prepareRemoteAssetLicensePath(streamMgr, internalAbsDir, paths.videofxPath, uuidFromInfo);
                    outPkgId.setLength(0);
                    err = installRemoteVideoFxWithManager(streamMgr, paths, licArg, outPkgId);
                }
            }

            if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                    && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                if (err == NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_PERMISSION) {
                    Log.e(TAG, "❌ Remote install PERMISSION (9): asset .lic missing/wrong for this .videofx. "
                            + "Ensure API serves a valid Meishe license for this filter. licPath="
                            + licArg);
                } else {
                    Log.e(TAG, "❌ EffectSDK remote install failed code=" + err);
                }
                moveBridgeToEnd();
                return;
            }

            String fxId = outPkgId.length() > 0 ? outPkgId.toString() : paths.uuid;
            NvsVideoEffect effect = effectSdkContext.createVideoEffect(fxId, new NvsRational(9, 16), true);
            if (effect == null) {
                Log.e(TAG, "❌ createVideoEffect null for remote " + fxId);
                moveBridgeToEnd();
                return;
            }

            appendStackedEffectVideoFilter(effect);
            currentFilterName = paths.displayName != null ? paths.displayName : internalAbsDir;
            int stackTotalRemote;
            synchronized (effectLock) {
                stackTotalRemote = stackedEffectVideoFilters.size();
            }
            Log.d(TAG, "✅ Effect SDK remote video effect stacked: " + fxId + " (" + currentFilterName + ") total="
                    + stackTotalRemote);
            reassertMakeupAfterStackedFilterChange();
        } catch (Exception e) {
            Log.e(TAG, "applyPackagedEffectFromInternalDir failed", e);
        }
        moveBridgeToEnd();
    }

    /**
     * Applies segmentation background fill as a dedicated effect that is rendered
     * before makeup.
     * This path is isolated behind {@link #BACKGROUND_PREFIX} and does not change
     * normal filters.
     */
    private void applySegmentationBackground(Context context, String backgroundKey) {
        if (effectSdkContext == null) {
            Log.e(TAG, "❌ EffectSdkContext null (call setupMeishe first)");
            return;
        }
        try {
            ensureSegmentationHumanDetectionModelLoaded(context);

            // Fixed 9:16 for segmentation (stable vs early Zego capture reporting).
            // AR Scene makeup uses {@link #captureAspectRationalForArScene()} (portrait-normalized).
            NvsRational arAspect = new NvsRational(9, 16);

            NvsVideoEffect seg = effectSdkContext.createVideoEffect(
                    "Segmentation Background Fill",
                    arAspect,
                    true);
            if (seg == null) {
                Log.e(TAG, "❌ createVideoEffect null for Segmentation Background Fill");
                return;
            }

            // Map key from UI (meishebg:<key>) to RGBA fill color.
            String key = backgroundKey != null ? backgroundKey.trim().toLowerCase(Locale.US) : "green";
            NvsColor color;
            switch (key) {
                case "blue":
                    color = new NvsColor(0f, 0f, 1f, 1f);
                    break;
                case "red":
                    color = new NvsColor(1f, 0f, 0f, 1f);
                    break;
                case "white":
                    color = new NvsColor(1f, 1f, 1f, 1f);
                    break;
                case "black":
                    color = new NvsColor(0f, 0f, 0f, 1f);
                    break;
                case "green":
                default:
                    color = new NvsColor(0f, 1f, 0f, 1f);
                    break;
            }

            // ✅ FIX 2: Do NOT call seg.setStringVal("Tex File Path", "") at all.
            // Setting it to "" may conflict with the color path — just omit it entirely.

            seg.setIntVal("Stretch Mode", 2);
            seg.setIntVal("Detect Interval", 2); // ✅ FIX 3: match iOS — was missing
            seg.setMenuVal("Segment Type", "Background");
            seg.setColorVal("Background Color", color);

            synchronized (effectLock) {
                currentSegmentationEffect = seg;
            }
            currentFilterName = "Background: " + backgroundKey;
            activePackagedAssetFolder = null;
            Log.d(TAG, "✅ Segmentation background applied: " + backgroundKey);
            reassertMakeupAfterStackedFilterChange();
        } catch (Exception e) {
            Log.e(TAG, "applySegmentationBackground failed", e);
        }
    }

    // ─────────────────────────────────────────
    // MARK: Remove filter
    // ─────────────────────────────────────────

    /**
     * Clears only normal (non-makeup, non-background) filters so that selecting a new normal filter
     * replaces the old one. Keeps AR makeup and segmentation background active.
     */
    private void removeNormalFiltersOnlyPreserveMakeupAndSegmentation() {
        // Release EffectSDK "video filter" stack (normal filters) on GL thread.
        final ArrayList<NvsVideoEffect> oldEffectStack;
        synchronized (effectLock) {
            oldEffectStack = new ArrayList<>(stackedEffectVideoFilters);
            stackedEffectVideoFilters.clear();
        }
        if (oldEffectStack != null && !oldEffectStack.isEmpty()) {
            enqueueOnZegoGlThread(() -> {
                for (NvsVideoEffect e : oldEffectStack) {
                    tryReleaseMeisheObjectOnGlThread(e);
                }
            });
        }

        // Remove builtin capture FX stack (normal filters).
        if (streamingContext != null && !stackedBuiltinCaptureFx.isEmpty()) {
            try {
                removeAllStackedBuiltinCaptureFx();
            } catch (Throwable ignored) {
            }
        } else {
            stackedBuiltinCaptureFx.clear();
        }
        currentFx = null;
        activePackagedAssetFolder = null;
    }

    private void removeCurrentFilter() {
        dismissFirstMakeupLoaderIfPending();
        // Release Meishe SDK objects on GL thread to avoid native finalizers on FinalizerDaemon.
        scheduleReleaseAllEffectsAndGlResources();
        loggedFirstMakeupRenderSuccess = false;
        firstMakeupVisibleRenderStreak = 0;
        activePackagedAssetFolder = null;
        if (streamingContext != null && !stackedBuiltinCaptureFx.isEmpty()) {
            try {
                removeAllStackedBuiltinCaptureFx();
                Log.d(TAG, "Removed stacked builtin capture FX");
            } catch (Exception e) {
                Log.e(TAG, "removeCurrentFilter: " + e.getMessage());
            }
        } else {
            stackedBuiltinCaptureFx.clear();
            currentFx = null;
        }
        currentFilterName = null;
        synchronized (effectLock) {
            currentFaceMeshDegreeKey = null;
        }
    }

    private void setMakeupIntensity(float value) {
        currentMakeupIntensity = Math.max(0f, Math.min(1f, value));
        synchronized (effectLock) {
            if (currentMakeupEffect != null) {
                try {
                    // Documented AR Scene parameters
                    currentMakeupEffect.setFloatVal("Makeup Intensity", currentMakeupIntensity);
                    if (currentMakeupUsesArScenePartParams) {
                        if (!stackedArSceneMakeupSlots.isEmpty()) {
                            for (String slot : stackedArSceneMakeupSlots.keySet()) {
                                currentMakeupEffect.setFloatVal(
                                        "Makeup " + slot + " Intensity",
                                        currentMakeupIntensity);
                            }
                        } else if (currentMakeupPart != null && !currentMakeupPart.isEmpty()) {
                            currentMakeupEffect.setFloatVal(
                                    "Makeup " + currentMakeupPart + " Intensity",
                                    currentMakeupIntensity);
                        }
                    }
                    if (currentFaceMeshDegreeKey != null && !currentFaceMeshDegreeKey.isEmpty()) {
                        currentMakeupEffect.setBooleanVal("Face Mesh Internal Enabled", true);
                        currentMakeupEffect.setFloatVal(currentFaceMeshDegreeKey, currentMakeupIntensity);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        Log.d(TAG, "Makeup intensity=" + currentMakeupIntensity);
    }

    /**
     * Background result of asset copy + install; AR Scene binding must run on the
     * main thread.
     */
    private static final class MakeupColdApplyData {
        final String assetFolder;
        final MakeupInfo info;
        /** From {@link NvsAssetPackageManager#installAssetPackage} out id. */
        final String installedPackageId;

        MakeupColdApplyData(String assetFolder, MakeupInfo info, String installedPackageId) {
            this.assetFolder = assetFolder;
            this.info = info;
            final String id = installedPackageId != null ? installedPackageId : "";
            this.installedPackageId = id;
        }
    }

    /**
     * Heavy path: human-detection ensure, asset sync, package install, and JSON
     * read run off the main
     * thread so the loading dialog stays visible and the UI doesn't freeze for
     * 15–20s.
     */
    private void applyPackagedMakeupSdk(Context context, String assetFolder, Runnable onComplete) {
        // Do NOT call removeCurrentFilter() — that would clear a previous makeup
        // selection (and stacked color filters).
        activePackagedAssetFolder = null;
        loggedFirstMakeupRenderSuccess = false;
        firstMakeupVisibleRenderStreak = 0;

        assetFolder = MeisheMakeupCatalog.resolveCanonicalAssetFolder(context, assetFolder);
        Log.d(TAG, "✅ Makeup selected (Effect SDK): " + assetFolder);

        if (effectSdkContext == null) {
            Log.e(TAG, "❌ EffectSdkContext null (call setupMeishe first)");
            dismissFirstMakeupLoaderIfPending();
            safeRunOnMain(mainHandler, onComplete);
            return;
        }

        final Context appCtx = context.getApplicationContext();
        final String folderFinal = assetFolder;

        MakeupColdApplyData cachedPackaged = makeupInstallCache.get(folderFinal);
        if (cachedPackaged != null && effectSdkContext != null) {
            Log.d(TAG, "Makeup fast apply from install cache: " + folderFinal);
            bindMakeupAfterColdInstall(context, cachedPackaged, onComplete);
            return;
        }

        if (makeupApplyExecutor == null) {
            makeupApplyExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MeisheMakeupApply");
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });
        }

        makeupApplyExecutor.execute(() -> {
            pauseRemoteMakeupPreload();
            try {
                MakeupColdApplyData coldData = null;
                try {
                    MeisheRemoteModelBundle.ensureDownloaded(appCtx);
                    ensureMakeupHumanDetectionModelLoaded(appCtx);

                    MakeupPaths paths = resolveMakeupPaths(appCtx, folderFinal);
                    if (paths.makeupPath == null || paths.makeupPath.isEmpty()) {
                        Log.e(TAG, "❌ No .makeup file found for " + folderFinal);
                        mainHandler.post(() -> {
                            dismissFirstMakeupLoaderIfPending();
                            safeRunOnMain(mainHandler, onComplete);
                        });
                        return;
                    }
                    if (paths.makeupDataJsonPath == null || paths.makeupDataJsonPath.isEmpty()) {
                        Log.w(TAG, "⚠️ makeup.json not in internal copy for " + folderFinal + " — continuing (optional)");
                    }

                    NvsAssetPackageManager pkgMgr = effectSdkContext.getAssetPackageManager();
                    if (pkgMgr == null) {
                        Log.e(TAG, "❌ EffectSDK AssetPackageManager null");
                        mainHandler.post(() -> {
                            dismissFirstMakeupLoaderIfPending();
                            safeRunOnMain(mainHandler, onComplete);
                        });
                        return;
                    }

                    StringBuilder outPkgId = new StringBuilder();
                    int err = pkgMgr.installAssetPackage(
                            paths.makeupPath,
                            paths.licPath,
                            NvsAssetPackageManager.ASSET_PACKAGE_TYPE_MAKEUP,
                            true,
                            outPkgId);
                    File licFile = paths.licPath != null ? new File(paths.licPath) : null;
                    Log.d(TAG, "EffectSDK install (makeup) result=" + err
                            + " id=" + outPkgId
                            + " licPath=" + paths.licPath
                            + " licExists=" + (licFile != null && licFile.exists())
                            + " licLen=" + (licFile != null && licFile.exists() ? licFile.length() : -1));
                    if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                            && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                        Log.e(TAG, "❌ Makeup install failed code=" + err);
                        mainHandler.post(() -> {
                            dismissFirstMakeupLoaderIfPending();
                            safeRunOnMain(mainHandler, onComplete);
                        });
                        return;
                    }

                    String installedPackageId = outPkgId.length() > 0 ? outPkgId.toString() : "";
                    waitForMakeupAssetPackageReady(pkgMgr, installedPackageId, 8000L);
                    try {
                        if (!installedPackageId.isEmpty()) {
                            int status = pkgMgr.getAssetPackageStatus(
                                    installedPackageId,
                                    NvsAssetPackageManager.ASSET_PACKAGE_TYPE_MAKEUP);
                            Log.d(TAG, "Makeup package status [" + installedPackageId + "]=" + status
                                    + " (READY=" + NvsAssetPackageManager.ASSET_PACKAGE_STATUS_READY + ")");
                        }
                    } catch (Exception statusErr) {
                        Log.w(TAG, "Makeup package status check failed: " + statusErr.getMessage());
                    }

                    MakeupInfo info = readMakeupInfoFromAssets(appCtx, folderFinal);
                    coldData = new MakeupColdApplyData(folderFinal, info, installedPackageId);
                    makeupInstallCache.put(folderFinal, coldData);
                } catch (Exception e) {
                    Log.e(TAG, "applyPackagedMakeupSdk (background) failed for " + folderFinal, e);
                    mainHandler.post(() -> {
                        dismissFirstMakeupLoaderIfPending();
                        safeRunOnMain(mainHandler, onComplete);
                    });
                    return;
                }

                final MakeupColdApplyData data = coldData;
                mainHandler.post(() -> bindMakeupAfterColdInstall(context, data, onComplete));
            } finally {
                resumeRemoteMakeupPreload();
            }
        });
    }

    /**
     * Create or reuse AR Scene on the main thread after install finished on
     * {@link #makeupApplyExecutor}.
     */
    private void bindMakeupAfterColdInstall(Context context, MakeupColdApplyData data, Runnable onComplete) {
        if (data == null) {
            dismissFirstMakeupLoaderIfPending();
            finishMakeupBindWithOptionalPkHandoffColors(context, onComplete);
            return;
        }
        if (effectSdkContext == null) {
            dismissFirstMakeupLoaderIfPending();
            finishMakeupBindWithOptionalPkHandoffColors(context, onComplete);
            return;
        }

        try {
            String assetFolder = data.assetFolder;
            MakeupInfo info = data.info;
            String part = info.makeupPart;
            String basePackageId = data.installedPackageId != null && !data.installedPackageId.isEmpty()
                    ? data.installedPackageId
                    : info.makeupBasePackageId;
            String versionedPackageId = parseMakeupVersionedPackageIdFromInfo(info);
            if (part == null || part.isEmpty()) {
                part = "Lip";
            }
            final String canonPart = canonicalArMakeupPartKey(part);
            if (basePackageId == null || basePackageId.isEmpty()) {
                Log.e(TAG, "❌ makeup base package id empty for " + assetFolder);
                dismissFirstMakeupLoaderIfPending();
                finishMakeupBindWithOptionalPkHandoffColors(context, onComplete);
                return;
            }

            stackedArSceneMakeupSlots.put(
                    canonPart,
                    new AppliedArMakeupSlot(basePackageId, versionedPackageId, info.recommendTintColor));

            Log.d(TAG, "Skipping makeup.json/extra.json registration (Android; use .makeup install + effect only): "
                    + assetFolder);

            synchronized (effectLock) {
                if (currentMakeupEffect != null) {
                    try {
                        applyMakeupParamsToArSceneEffect(
                                currentMakeupEffect,
                                canonPart,
                                basePackageId,
                                versionedPackageId,
                                currentMakeupIntensity,
                                info.recommendTintColor);
                        currentMakeupPart = canonPart;
                        currentMakeupPackageId = basePackageId;
                        currentMakeupVersionedPackageId = versionedPackageId;
                        currentMakeupUsesArScenePartParams = true;
                        currentFaceMeshDegreeKey = null;
                        armMakeupGpuPrimeAfterBind();
                        enqueueOnZegoGlThread(this::glThreadPrimeMakeupAfterBindFromStash);
                        schedulePostBindMakeupPrimePokes();
                        Log.d(TAG, "✅ Makeup applied (reuse AR Scene instance — fast)");
                        finishMakeupBindWithOptionalPkHandoffColors(context, onComplete);
                        return;
                    } catch (Exception reuseEx) {
                        Log.w(TAG, "reuse AR Scene failed, recreating: " + reuseEx.getMessage());
                    }
                }
            }

            // Do not adopt {@link #livePreviewPassiveArEffect}: it ran AR with no makeup assets;
            // rebinding the first pack on that instance often delays visible output. Release on GL
            // and use prewarmed shell or a new AR Scene.
            enqueueOnZegoGlThread(this::releaseLivePreviewPassiveArEffectOnGlThread);
            livePreviewArWarmupFramesLeft.set(0);

            NvsVideoEffect effect = takePrewarmedArSceneEffectMatchingAspect();
            boolean usedPrewarm = effect != null;
            if (effect == null) {
                NvsRational arAspect = captureAspectRationalForArScene();
                effect = effectSdkContext.createVideoEffect(
                        "AR Scene",
                        arAspect,
                        true);
                if (effect == null) {
                    Log.e(TAG, "❌ createVideoEffect null for AR Scene");
                    dismissFirstMakeupLoaderIfPending();
                    finishMakeupBindWithOptionalPkHandoffColors(context, onComplete);
                    return;
                }
                configureArSceneBaseParams(effect);
                Log.d(TAG, "AR Scene created (cold path)");
            } else {
                Log.d(TAG, "✅ Using prewarmed AR Scene shell (no passive adopt)");
            }

            try {
                syncAllStackedMakeupOntoArSceneEffect(effect);
                Log.d(TAG, "✅ Makeup AR Scene params set (part=" + canonPart + ", pkg=" + basePackageId
                        + (versionedPackageId != null ? ", versioned=" + versionedPackageId : "") + ")"
                        + (usedPrewarm ? " [prewarm]" : " [new-shell]"));
            } catch (Exception setErr) {
                Log.e(TAG, "❌ set makeup params failed: " + setErr.getMessage());
                dismissFirstMakeupLoaderIfPending();
                finishMakeupBindWithOptionalPkHandoffColors(context, onComplete);
                return;
            }

            synchronized (effectLock) {
                currentMakeupEffect = effect;
                currentMakeupPart = canonPart;
                currentMakeupPackageId = basePackageId;
                currentMakeupVersionedPackageId = versionedPackageId;
                currentMakeupUsesArScenePartParams = true;
                currentFaceMeshDegreeKey = null;
            }
            armMakeupGpuPrimeAfterBind();
            enqueueOnZegoGlThread(this::glThreadPrimeMakeupAfterBindFromStash);
            schedulePostBindMakeupPrimePokes();
            Log.d(TAG, "✅ Makeup AR Scene ready: part=" + canonPart + " pkg=" + basePackageId);
        } catch (Exception e) {
            Log.e(TAG, "bindMakeupAfterColdInstall failed", e);
            dismissFirstMakeupLoaderIfPending();
        }
        finishMakeupBindWithOptionalPkHandoffColors(context, onComplete);
    }

    private MakeupInfo readMakeupInfoFromInternalDir(File dir) throws Exception {
        File infoFile = new File(dir, "info.json");
        try (InputStream in = new FileInputStream(infoFile)) {
            byte[] buf = readAllBytes(in);
            String json = new String(buf, java.nio.charset.StandardCharsets.UTF_8);
            JSONObject o = new JSONObject(json);
            MakeupInfo info = new MakeupInfo();
            info.makeupPart = o.optString("makeupId", "Lip");
            String packageFileName = o.optString("packageFileName", "");
            if (packageFileName == null || packageFileName.isEmpty()) {
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.getName().endsWith(".makeup")) {
                            packageFileName = f.getName();
                            break;
                        }
                    }
                }
            }
            info.packageFileName = packageFileName;
            info.makeupBasePackageId = parseMakeupBasePackageId(packageFileName);
            info.recommendTintColor = parseFirstMakeupRecommendColorFromJson(o);
            if (info.recommendTintColor == null) {
                File makeupJson = new File(dir, "makeup.json");
                if (makeupJson.isFile()) {
                    try (InputStream inMj = new FileInputStream(makeupJson)) {
                        byte[] b = readAllBytes(inMj);
                        JSONObject mo = new JSONObject(
                                new String(b, java.nio.charset.StandardCharsets.UTF_8));
                        info.recommendTintColor = parseFirstMakeupRecommendColorFromJson(mo);
                    } catch (Exception ignored) {
                    }
                }
            }
            return info;
        }
    }

    private MakeupPaths resolveMakeupPathsInternal(File dir) {
        String makeupPath = null;
        String licPath = null;
        String makeupDataJsonPath = null;
        String extraJsonPath = null;
        File[] files = dir != null ? dir.listFiles() : null;
        if (files != null) {
            for (File f : files) {
                String n = f.getName();
                if (n.endsWith(".makeup") && makeupPath == null) {
                    makeupPath = f.getAbsolutePath();
                } else if (n.endsWith(".lic") && licPath == null) {
                    licPath = f.getAbsolutePath();
                } else if (n.equals("makeup.json") && makeupDataJsonPath == null) {
                    makeupDataJsonPath = f.getAbsolutePath();
                } else if (n.equals("extra.json") && extraJsonPath == null) {
                    extraJsonPath = f.getAbsolutePath();
                }
            }
        }
        MakeupPaths p = new MakeupPaths();
        p.makeupPath = makeupPath;
        p.licPath = licPath;
        p.makeupDataJsonPath = makeupDataJsonPath;
        p.extraJsonPath = extraJsonPath;
        return p;
    }

    private void applyRemoteMakeupFromInternalDir(Context appCtx, GetFilterResponse.FilterItem item, Runnable onComplete) {
        activePackagedAssetFolder = null;
        loggedFirstMakeupRenderSuccess = false;
        firstMakeupVisibleRenderStreak = 0;

        if (effectSdkContext == null) {
            Log.e(TAG, "❌ EffectSdkContext null (call setupMeishe first)");
            dismissFirstMakeupLoaderIfPending();
            safeRunOnMain(mainHandler, onComplete);
            return;
        }
        if (makeupApplyExecutor == null) {
            makeupApplyExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "MeisheRemoteMakeupApply");
                t.setPriority(Thread.NORM_PRIORITY - 1);
                return t;
            });
        }
        makeupApplyExecutor.execute(() -> {
            pauseRemoteMakeupPreload();
            try {
                MakeupColdApplyData coldData;
                try {
                    MeisheRemoteModelBundle.ensureDownloaded(appCtx);
                    ensureMakeupHumanDetectionModelLoaded(appCtx);
                    MeisheRemoteMakeupDownloader.ensureDownloaded(appCtx, item);
                    File dir = MeisheRemoteMakeupDownloader.getLocalRootDir(appCtx, item);
                    MakeupPaths paths = resolveMakeupPathsInternal(dir);
                    if (paths.makeupPath == null || paths.makeupPath.isEmpty()) {
                        throw new IllegalStateException("No .makeup in " + dir);
                    }
                    NvsAssetPackageManager pkgMgr = effectSdkContext.getAssetPackageManager();
                    if (pkgMgr == null) {
                        throw new IllegalStateException("AssetPackageManager null");
                    }
                    StringBuilder outPkgId = new StringBuilder();
                    int err = pkgMgr.installAssetPackage(
                            paths.makeupPath,
                            paths.licPath,
                            NvsAssetPackageManager.ASSET_PACKAGE_TYPE_MAKEUP,
                            true,
                            outPkgId);
                    if (err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_NO_ERROR
                            && err != NvsAssetPackageManager.ASSET_PACKAGE_MANAGER_ERROR_ALREADY_INSTALLED) {
                        throw new IllegalStateException("Makeup install failed code=" + err);
                    }
                    String installedPackageId = outPkgId.length() > 0 ? outPkgId.toString() : "";
                    waitForMakeupAssetPackageReady(pkgMgr, installedPackageId, 8000L);
                    MakeupInfo info = readMakeupInfoFromInternalDir(dir);
                    coldData = new MakeupColdApplyData(dir.getAbsolutePath(), info, installedPackageId);
                } catch (Exception e) {
                    Log.e(TAG, "applyRemoteMakeupFromInternalDir failed", e);
                    mainHandler.post(() -> {
                        dismissFirstMakeupLoaderIfPending();
                        safeRunOnMain(mainHandler, onComplete);
                    });
                    return;
                }
                final MakeupColdApplyData data = coldData;
                try {
                    String regKey = MeisheRemoteMakeupRegistry.keyFor(item);
                    if (regKey != null && !regKey.isEmpty()) {
                        remoteMakeupColdCache.put(regKey, data);
                    }
                } catch (Throwable ignored) {
                }
                mainHandler.post(() -> bindMakeupAfterColdInstall(appCtx, data, onComplete));
            } finally {
                resumeRemoteMakeupPreload();
            }
        });
    }

    /**
     * Meishe doc: {@code HUMAN_DETECTION_FEATURE_SEMI_IMAGE_MODE = 32768}.
     * Use reflection to keep compatibility with older jars; fall back to the documented value.
     */
    private static int semiImageHumanDetectionModeConst() {
        try {
            java.lang.reflect.Field f = NvsEffectSdkContext.class.getField(
                    "HUMAN_DETECTION_FEATURE_SEMI_IMAGE_MODE");
            return f.getInt(null);
        } catch (Throwable ignored) {
            final int documented = 32768;
            Log.d(TAG, "humanDet: SEMI_IMAGE_MODE field missing — using documented 0x"
                    + Integer.toHexString(documented));
            return documented;
        }
    }

    /**
     * AR Scene must choose a detection mode that was enabled during model init.
     * For live camera, SEMI_IMAGE_MODE gives continuous tracking and also detects on first frame
     * (video mode may miss the first frames and looks like “makeup delayed”).
     */
    private static int resolveArSceneVideoDetectionMode() {
        return semiImageHumanDetectionModeConst();
    }

    private static int gcdInt(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int t = a % b;
            a = b;
            b = t;
        }
        return Math.max(a, 1);
    }

    /**
     * Aspect for {@code AR Scene} makeup / passive warmup. Zego often reports capture
     * size in sensor
     * order (e.g. 1280×720) while the custom-video GL texture is portrait (720×1280),
     * same class of bug
     * as segmentation (fixed separately to 9:16). Normalize to short:long so the rational
     * matches vertical live and iOS portrait-oriented EffectKit input.
     */
    private static NvsRational captureAspectRationalForArScene() {
        try {
            ZegoExpressEngine eng = ZegoExpressEngine.getEngine();
            if (eng == null) {
                return new NvsRational(9, 16);
            }
            ZegoVideoConfig cfg = eng.getVideoConfig();
            if (cfg != null && cfg.captureWidth > 0 && cfg.captureHeight > 0) {
                int cw = cfg.captureWidth;
                int ch = cfg.captureHeight;
                int shortSide = Math.min(cw, ch);
                int longSide = Math.max(cw, ch);
                int g = gcdInt(shortSide, longSide);
                int w = shortSide / g;
                int h = longSide / g;
                Log.d(TAG, "AR Scene aspect (portrait-normalized from Zego): "
                        + cw + "x" + ch + " -> " + w + ":" + h);
                return new NvsRational(w, h);
            }
        } catch (Throwable t) {
            Log.w(TAG, "captureAspectRationalForArScene: " + t.getMessage());
        }
        return new NvsRational(9, 16);
    }

    /**
     * Meishe sample layout: {@code facemodel/ms/...} and
     * {@code facemodel/common/...}.
     * This project may ship the same files under {@code Models/model_bundle/...} —
     * pick the first that exists.
     */
    private static String resolveMeisheAssetFile(Context context, String preferredAssetsPath,
                                                 String fallbackAssetsPath) {
        // Prefer remote-downloaded model bundle if present (lets us remove assets/Models).
        // If the caller passes an assets:/Models/model_bundle/<file> fallback, try to map that file name.
        try {
            String fallbackRel = fallbackAssetsPath != null && fallbackAssetsPath.startsWith("assets:/")
                    ? fallbackAssetsPath.substring("assets:/".length())
                    : fallbackAssetsPath;
            if (fallbackRel != null && fallbackRel.contains("model_bundle/")) {
                String fileName = fallbackRel.substring(fallbackRel.lastIndexOf('/') + 1);
                String local = MeisheRemoteModelBundle.localPathIfExists(context, fileName);
                if (local != null && !local.isEmpty()) {
                    return local;
                }
            }
        } catch (Throwable ignored) {
        }
        if (isReadableMeisheModelPath(context, preferredAssetsPath)) {
            return preferredAssetsPath;
        }
        if (isReadableMeisheModelPath(context, fallbackAssetsPath)) {
            return fallbackAssetsPath;
        }
        Log.w(TAG, "Model file missing. preferred=" + preferredAssetsPath + ", fallback=" + fallbackAssetsPath);
        return null;
    }

    private static boolean isReadableMeisheModelPath(Context context, @Nullable String path) {
        if (path == null || path.isEmpty()) {
            return false;
        }
        if (path.startsWith("assets:/")) {
            String rel = path.substring("assets:/".length());
            try {
                context.getAssets().open(rel).close();
                return true;
            } catch (Exception ignored) {
                return false;
            }
        }
        try {
            File f = new File(path);
            return f.isFile() && f.canRead();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void ensureMakeupHumanDetectionModelLoaded(Context context) {
        if (context == null) {
            return;
        }
        // Meicam requires initHumanDetection* calls on main thread. First-install remote makeup/model
        // flows can invoke this from worker threads, which causes native crashes on some devices.
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final Context appCtx = context.getApplicationContext();
            final CountDownLatch latch = new CountDownLatch(1);
            mainHandler.post(() -> {
                try {
                    ensureMakeupHumanDetectionModelLoaded(appCtx);
                } finally {
                    latch.countDown();
                }
            });
            try {
                if (!latch.await(15, TimeUnit.SECONDS)) {
                    Log.w(TAG, "ensureMakeupHumanDetectionModelLoaded: main-thread init timed out");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Log.w(TAG, "ensureMakeupHumanDetectionModelLoaded interrupted while waiting for main thread");
            }
            return;
        }
        synchronized (makeupHumanDetLock) {
            if (makeupHumanModelLoaded) {
                return;
            }
            if (effectSdkContext == null) {
                Log.w(TAG, "ensureMakeupHumanDetectionModelLoaded: effectSdkContext null — skip");
                return;
            }
            try {
                // 1. Face model — support doc:
                // assets:/facemodel/ms/ms_face240_v4.0.1.next.model
                String faceModelPath = resolveMeisheAssetFile(context,
                        "assets:/facemodel/ms/ms_face240_v4.0.1.next.model",
                        "assets:/Models/model_bundle/ms_face240_v4.0.1.next.model");
                Log.d(TAG, "initHumanDetection face model path=" + faceModelPath);
                int humanDetFlags = NvsEffectSdkContext.HUMAN_DETECTION_FEATURE_FACE_LANDMARK
                        | NvsEffectSdkContext.HUMAN_DETECTION_FEATURE_FACE_ACTION
                        | NvsEffectSdkContext.HUMAN_DETECTION_FEATURE_VIDEO_MODE;
                humanDetFlags |= semiImageHumanDetectionModeConst();
                boolean faceSuccess = false;
                if (isReadableMeisheModelPath(context, faceModelPath)) {
                    faceSuccess = NvsEffectSdkContext.initHumanDetection(
                            context,
                            faceModelPath,
                            null,
                            humanDetFlags);
                } else {
                    Log.w(TAG, "Skip initHumanDetection: face model missing");
                }
                Log.d(TAG, "----faceSuccess:" + faceSuccess);

                // 2. Face common data
                String faceCommonPath = resolveMeisheAssetFile(context,
                        "assets:/facemodel/common/facecommon_v1.0.1.dat",
                        "assets:/Models/model_bundle/facecommon_v1.0.1.dat");
                Log.d(TAG, "setupHumanDetectionData FACE_COMMON path=" + faceCommonPath);
                boolean faceCommonSuccess = false;
                if (isReadableMeisheModelPath(context, faceCommonPath)) {
                    faceCommonSuccess = NvsEffectSdkContext.setupHumanDetectionData(
                            NvsEffectSdkContext.HUMAN_DETECTION_DATA_TYPE_FACE_COMMON,
                            faceCommonPath);
                } else {
                    Log.w(TAG, "Skip FACE_COMMON: model missing");
                }
                Log.d(TAG, "----faceCommonSuccess:" + faceCommonSuccess);

                // 3. Advanced beauty data
                String advancedBeautyPath = resolveMeisheAssetFile(context,
                        "assets:/facemodel/common/advancedbeauty_v1.0.1.dat",
                        "assets:/Models/model_bundle/advancedbeauty_v1.0.1.dat");
                Log.d(TAG, "setupHumanDetectionData ADVANCED_BEAUTY path=" + advancedBeautyPath);
                boolean advBeautySuccess = false;
                if (isReadableMeisheModelPath(context, advancedBeautyPath)) {
                    advBeautySuccess = NvsEffectSdkContext.setupHumanDetectionData(
                            NvsEffectSdkContext.HUMAN_DETECTION_DATA_TYPE_ADVANCED_BEAUTY,
                            advancedBeautyPath);
                } else {
                    Log.w(TAG, "Skip ADVANCED_BEAUTY: model missing");
                }
                Log.d(TAG, "----advancedBeautySuccess:" + advBeautySuccess);

                // 3b. Fake-face data (iOS setupHumanDetectionData FakeFace — improves some makeup paths)
                try {
                    String fakeFacePath = resolveMeisheAssetFile(context,
                            "assets:/facemodel/common/fakeface_v1.0.1.dat",
                            "assets:/Models/model_bundle/fakeface_v1.0.1.dat");
                    Log.d(TAG, "setupHumanDetectionData FAKE_FACE path=" + fakeFacePath);
                    boolean fakeFaceSuccess = false;
                    if (isReadableMeisheModelPath(context, fakeFacePath)) {
                        fakeFaceSuccess = NvsEffectSdkContext.setupHumanDetectionData(
                                NvsEffectSdkContext.HUMAN_DETECTION_DATA_TYPE_FAKE_FACE,
                                fakeFacePath);
                    } else {
                        Log.w(TAG, "Skip FAKE_FACE: model missing");
                    }
                    Log.d(TAG, "----fakeFaceSuccess:" + fakeFaceSuccess);
                } catch (Throwable fakeEx) {
                    Log.w(TAG, "FAKE_FACE setup skipped: " + fakeEx.getMessage());
                }

                // 4. Eye contour ext model
                String eyeContourPath = resolveMeisheAssetFile(context,
                        "assets:/facemodel/common/ms_eyecontour_v2.0.0.next.model",
                        "assets:/Models/model_bundle/ms_eyecontour_v2.0.0.next.model");
                Log.d(TAG, "initHumanDetectionExt eye contour path=" + eyeContourPath);
                boolean eyeContourSuccess = false;
                // Cross-device stability: this API is the main first-run native crash point on
                // multiple OEMs. Keep core makeup pipeline stable by skipping eye contour init.
                Log.w(TAG, "Skip initHumanDetectionExt eye contour for stability");
                Log.d(TAG, "----eyeContourSuccess:" + eyeContourSuccess);

                Log.d(TAG, "initMakeupHumanDetection done — faceSuccess=" + faceSuccess
                        + " faceCommon=" + faceCommonSuccess + " advBeauty=" + advBeautySuccess
                        + " eyeContour=" + eyeContourSuccess);
                // Mark loaded once core face pipeline succeeded so setupMeishe + first makeup
                // tap
                // do not both pay full native init cost.
                if (faceSuccess) {
                    makeupHumanModelLoaded = true;
                }
            } catch (Exception e) {
                Log.w(TAG, "initMakeupHumanDetection: " + e.getMessage());
            }
        }
    }

    private void ensureSegmentationHumanDetectionModelLoaded(Context context) {
        if (context == null) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final Context appCtx = context.getApplicationContext();
            final CountDownLatch latch = new CountDownLatch(1);
            mainHandler.post(() -> {
                try {
                    ensureSegmentationHumanDetectionModelLoaded(appCtx);
                } finally {
                    latch.countDown();
                }
            });
            try {
                if (!latch.await(15, TimeUnit.SECONDS)) {
                    Log.w(TAG, "ensureSegmentationHumanDetectionModelLoaded: main-thread init timed out");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                Log.w(TAG, "ensureSegmentationHumanDetectionModelLoaded interrupted while waiting for main thread");
            }
            return;
        }
        synchronized (makeupHumanDetLock) {
            if (segmentationModelLoaded) {
                return;
            }
            if (effectSdkContext == null) {
                Log.w(TAG, "ensureSegmentationHumanDetectionModelLoaded: effectSdkContext null — skip");
                return;
            }
            // Make sure shared human-detection core is ready first.
            ensureMakeupHumanDetectionModelLoaded(context);

            String segmentPathSmall = resolveMeisheAssetFile(context,
                    "assets:/facemodel/common/ms_humansegment_small_v2.0.0.next.model",
                    "assets:/Models/model_bundle/ms_humansegment_small_v2.0.0.next.model");
            String segmentPathMedium = resolveMeisheAssetFile(context,
                    "assets:/facemodel/common/ms_humansegment_medium_v2.0.0.next.model",
                    "assets:/Models/model_bundle/ms_humansegment_medium_v2.0.0.next.model");
            Log.d(TAG, "initHumanDetectionExt segmentation small=" + segmentPathSmall);
            Log.d(TAG, "initHumanDetectionExt segmentation medium=" + segmentPathMedium);

            // Some device/ROM combinations crash in native segmentation init. Keep it opt-in and
            // isolated to background-feature path only.
            boolean segmentSuccess = false;
            try {
                if (isReadableMeisheModelPath(context, segmentPathSmall)) {
                    segmentSuccess = NvsEffectSdkContext.initHumanDetectionExt(
                            context,
                            segmentPathSmall,
                            null,
                            NvsEffectSdkContext.HUMAN_DETECTION_FEATURE_SEGMENTATION_BACKGROUND
                                    | NvsEffectSdkContext.HUMAN_DETECTION_FEATURE_VIDEO_MODE);
                } else {
                    Log.w(TAG, "Skip small segmentation model: missing");
                }
            } catch (Throwable ignore) {
                segmentSuccess = false;
            }
            if (!segmentSuccess) {
                Log.w(TAG, "Small segmentation init failed; trying medium.");
                try {
                    if (isReadableMeisheModelPath(context, segmentPathMedium)) {
                        segmentSuccess = NvsEffectSdkContext.initHumanDetectionExt(
                                context,
                                segmentPathMedium,
                                null,
                                NvsEffectSdkContext.HUMAN_DETECTION_FEATURE_SEGMENTATION_BACKGROUND
                                        | NvsEffectSdkContext.HUMAN_DETECTION_FEATURE_VIDEO_MODE);
                    } else {
                        Log.w(TAG, "Skip medium segmentation model: missing");
                    }
                } catch (Throwable ignore) {
                    segmentSuccess = false;
                }
            }
            Log.d(TAG, "----segmentSuccess:" + segmentSuccess);
            if (segmentSuccess) {
                segmentationModelLoaded = true;
            }
        }
    }

    private static final class MakeupInfo {
        String makeupPart; // "Lip"
        String makeupBasePackageId; // "FDFB..." (no .1 suffix)
        /** e.g. {@code FDFB....1.makeup} — used for versioned AR Scene package id */
        String packageFileName;
        /**
         * First entry from {@code makeupRecommendColors} (Meishe tintable makeup). If set,
         * applied as {@code Makeup &lt;Part&gt; Color}; otherwise AR Scene uses white (legacy).
         */
        @Nullable NvsColor recommendTintColor;
    }

    /**
     * Parses {@code "r,g,b,a"} as used in Meishe {@code makeupRecommendColors.makeupColor}.
     */
    @Nullable
    private static NvsColor parseMakeupRecommendColorString(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        if (t.isEmpty()) {
            return null;
        }
        String[] parts = t.split(",");
        if (parts.length < 3) {
            return null;
        }
        try {
            float r = Float.parseFloat(parts[0].trim());
            float g = Float.parseFloat(parts[1].trim());
            float b = Float.parseFloat(parts[2].trim());
            float a = parts.length >= 4 ? Float.parseFloat(parts[3].trim()) : 1f;
            return new NvsColor(r, g, b, a);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @Nullable
    private static NvsColor parseFirstMakeupRecommendColorFromJson(JSONObject o) {
        if (o == null) {
            return null;
        }
        JSONArray arr = o.optJSONArray("makeupRecommendColors");
        if (arr == null || arr.length() == 0) {
            return null;
        }
        JSONObject first = arr.optJSONObject(0);
        if (first == null) {
            return null;
        }
        return parseMakeupRecommendColorString(first.optString("makeupColor", null));
    }

    /**
     * Some SDK builds expect {@code &lt;uuid&gt;.1} (from the .makeup filename) for
     * AR Scene,
     * others expect the bare install id — we try both in
     * {@link #applyArSceneMakeupPackageAndIntensity}.
     */
    private static String parseMakeupVersionedPackageId(String packageFileName) {
        if (packageFileName == null || !packageFileName.endsWith(".makeup")) {
            return null;
        }
        return packageFileName.substring(0, packageFileName.length() - ".makeup".length());
    }

    private static String parseMakeupVersionedPackageIdFromInfo(MakeupInfo info) {
        return parseMakeupVersionedPackageId(info.packageFileName);
    }

    /**
     * Sets AR Scene makeup package id (try versioned id first), part intensity, and
     * color.
     * Logs failures instead of swallowing them — silent failures were hiding wrong
     * package ids.
     */
    private void applyArSceneMakeupPackageAndIntensity(
            NvsVideoEffect effect,
            String part,
            String basePackageId,
            String versionedPackageId,
            float intensity,
            @Nullable NvsColor recommendTintColor) {
        String keyPkg = "Makeup " + part + " Package Id";
        String keyIntensity = "Makeup " + part + " Intensity";
        String keyColor = "Makeup " + part + " Color";

        java.util.ArrayList<String> ids = new java.util.ArrayList<>(2);
        if (versionedPackageId != null && !versionedPackageId.isEmpty()) {
            ids.add(versionedPackageId);
        }
        if (basePackageId != null && !basePackageId.isEmpty()
                && !ids.contains(basePackageId)) {
            ids.add(basePackageId);
        }
        // If versioned equals base, only one entry
        boolean pkgOk = false;
        for (String id : ids) {
            try {
                effect.setStringVal(keyPkg, id);
                pkgOk = true;
                Log.d(TAG, "AR Scene setStringVal OK: " + keyPkg + " = " + id);
                break;
            } catch (Exception e) {
                Log.w(TAG, "AR Scene setStringVal failed: " + keyPkg + " = " + id + " — " + e.getMessage());
            }
        }
        if (!pkgOk) {
            Log.e(TAG, "❌ AR Scene: could not set package id for part=" + part + " (tried " + ids + ")");
        }

        try {
            effect.setFloatVal(keyIntensity, intensity);
        } catch (Exception e) {
            Log.w(TAG, "AR Scene setFloatVal failed: " + keyIntensity + " — " + e.getMessage());
        }
        NvsColor tint = recommendTintColor != null
                ? recommendTintColor
                : new NvsColor(1f, 1f, 1f, 1f);
        try {
            effect.setColorVal(keyColor, tint);
            if (recommendTintColor != null) {
                Log.d(TAG, "AR Scene setColorVal (makeupRecommendColors): " + keyColor
                        + " r=" + tint.r + " g=" + tint.g + " b=" + tint.b + " a=" + tint.a);
            }
        } catch (Exception e) {
            Log.w(TAG, "AR Scene setColorVal failed: " + keyColor + " — " + e.getMessage());
        }
    }

    private MakeupInfo readMakeupInfoFromAssets(Context context, String assetFolder) throws Exception {
        try (InputStream in = context.getAssets().open(assetFolder + "/info.json")) {
            byte[] buf = readAllBytes(in);
            String json = new String(buf, java.nio.charset.StandardCharsets.UTF_8);
            JSONObject o = new JSONObject(json);
            MakeupInfo info = new MakeupInfo();
            // Lip, Eyelash, Eyebrow, etc. — must match AR Scene param "Makeup <Part>
            // Package Id"
            info.makeupPart = o.optString("makeupId", "Lip");
            String packageFileName = o.optString("packageFileName", "");
            if (packageFileName == null || packageFileName.isEmpty()) {
                // Some packs omit packageFileName; discover *.makeup in the folder (e.g.
                // eyelash)
                try {
                    String[] names = context.getAssets().list(assetFolder);
                    if (names != null) {
                        for (String n : names) {
                            if (n != null && n.endsWith(".makeup")) {
                                packageFileName = n;
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            info.packageFileName = packageFileName;
            info.makeupBasePackageId = parseMakeupBasePackageId(packageFileName);
            info.recommendTintColor = parseFirstMakeupRecommendColorFromJson(o);
            if (info.recommendTintColor == null) {
                try (InputStream inMj = context.getAssets().open(assetFolder + "/makeup.json")) {
                    byte[] b = readAllBytes(inMj);
                    JSONObject mo = new JSONObject(
                            new String(b, java.nio.charset.StandardCharsets.UTF_8));
                    info.recommendTintColor = parseFirstMakeupRecommendColorFromJson(mo);
                } catch (Exception ignored) {
                }
            }
            return info;
        }
    }

    private static String parseMakeupBasePackageId(String packageFileName) {
        if (packageFileName == null)
            return null;
        String s = packageFileName;
        if (s.endsWith(".makeup")) {
            s = s.substring(0, s.length() - ".makeup".length());
        }
        // Typical: "<base>.1" -> base
        s = s.replaceFirst("\\.\\d+$", "");
        return s;
    }

    private static byte[] readAllBytes(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int n;
        while ((n = in.read(b)) != -1)
            bos.write(b, 0, n);
        return bos.toByteArray();
    }

    private String resolveSegmentationBackgroundImagePath(Context context, String key) {
        String normalized = key != null ? key.trim().toLowerCase() : "";
        if (!"green".equals(normalized)) {
            normalized = "green";
        }
        File dir = new File(context.getFilesDir(), "meishefilters/segmentation");
        if (!dir.exists()) {
            // noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File out = new File(dir, normalized + ".png");
        // For solid green background, we must NOT use the dog/green-screen sample
        // image.
        // The segmentation effect expects a "background texture" for background pixels;
        // supplying a flat green bitmap makes the output a uniform green fill.
        if ("green".equals(normalized)) {
            if (out.exists()) {
                // Always overwrite to avoid reusing an older cached "dog" png.
                // noinspection ResultOfMethodCallIgnored
                out.delete();
            }
            Bitmap bmp = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888);
            bmp.eraseColor(Color.rgb(0, 255, 0));
            try (FileOutputStream fos = new FileOutputStream(out)) {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.flush();
                return out.getAbsolutePath();
            } catch (Exception e) {
                Log.e(TAG, "resolveSegmentationBackgroundImagePath (green) failed: " + e.getMessage());
                return null;
            } finally {
                try {
                    bmp.recycle();
                } catch (Exception ignored) {
                }
            }
        }

        Bitmap bmp = BitmapFactory.decodeResource(context.getResources(),
                com.cashgate.chobi.R.drawable.beauty_background_green_screen_segmentation);
        if (bmp == null)
            return null;
        if (out.exists() && out.length() > 0) {
            // noinspection ResultOfMethodCallIgnored
            bmp.recycle();
            return out.getAbsolutePath();
        }
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            return out.getAbsolutePath();
        } catch (Exception e) {
            Log.e(TAG, "resolveSegmentationBackgroundImagePath: " + e.getMessage());
            return null;
        } finally {
            try {
                bmp.recycle();
            } catch (Exception ignored) {
            }
        }
    }

    private static final class MakeupPaths {
        String makeupPath;
        String licPath;
        String makeupDataJsonPath; // e.g. makeup.json
        String extraJsonPath; // e.g. extra.json (optional)
    }

    /**
     * Copy one asset file into {@code destDir} only if missing or size mismatch vs
     * packaged asset.
     * Avoids re-copying the whole pack on every makeup tap (first tap was blocking
     * ~10–15s on slow storage).
     * Compressed APK assets may not support
     * {@link AssetFileDescriptor#getLength()}; then we skip copy
     * if a non-empty file already exists.
     */
    private static void syncMakeupAssetFileIfNeeded(Context context, String assetFolder, String name, File destDir)
            throws IOException {
        String rel = assetFolder + "/" + name;
        File outFile = new File(destDir, name);
        long expectedLen = -1L;
        try {
            AssetFileDescriptor afd = context.getAssets().openFd(rel);
            try {
                expectedLen = afd.getLength();
            } finally {
                afd.close();
            }
        } catch (Throwable ignored) {
            expectedLen = -1L;
        }
        if (expectedLen >= 0 && outFile.exists() && outFile.length() == expectedLen) {
            return;
        }
        if (expectedLen < 0 && outFile.exists() && outFile.length() > 0) {
            return;
        }
        try (InputStream in = context.getAssets().open(rel);
             FileOutputStream out = new FileOutputStream(outFile)) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            Log.d(TAG, "Synced makeup asset: " + rel + " → " + outFile.length() + "b");
        } catch (FileNotFoundException ignore) {
        }
    }

    /**
     * Ensure makeup assets are copied to internal storage and return .makeup/.lic
     * paths.
     * Structure inside assets:
     * assets/<assetFolder>/
     * <uuid>.1.makeup
     * <uuid>.lic
     * <uuid>.png
     * info.json
     */
    private MakeupPaths resolveMakeupPaths(Context context, String assetFolder) throws Exception {
        String destDir = context.getFilesDir() + "/meishefilters/" + assetFolder;
        File dir = new File(destDir);
        dir.mkdirs();

        // Incremental sync from assets → internal (full re-copy every tap caused
        // multi-second stalls).
        // If a file is corrupt but same size, user can clear app data — rare.
        String[] names = context.getAssets().list(assetFolder);
        if (names != null) {
            for (String name : names) {
                if (!name.endsWith(".makeup") && !name.endsWith(".lic")
                        && !name.endsWith(".png") && !name.endsWith(".jpg") && !name.endsWith(".jpeg")
                        && !name.endsWith(".webp")
                        && !name.endsWith(".json")) {
                    continue;
                }
                try {
                    syncMakeupAssetFileIfNeeded(context, assetFolder, name, dir);
                } catch (IOException io) {
                    Log.w(TAG, "sync makeup asset " + name + ": " + io.getMessage());
                }
            }
        }

        String makeupPath = null;
        String licPath = null;
        String makeupDataJsonPath = null;
        String extraJsonPath = null;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                String n = f.getName();
                if (n.endsWith(".makeup") && makeupPath == null) {
                    makeupPath = f.getAbsolutePath();
                } else if (n.endsWith(".lic") && licPath == null) {
                    licPath = f.getAbsolutePath();
                } else if (n.equals("makeup.json") && makeupDataJsonPath == null) {
                    makeupDataJsonPath = f.getAbsolutePath();
                } else if (n.equals("extra.json") && extraJsonPath == null) {
                    extraJsonPath = f.getAbsolutePath();
                }
            }
        }

        MakeupPaths p = new MakeupPaths();
        p.makeupPath = makeupPath;
        p.licPath = licPath;
        p.makeupDataJsonPath = makeupDataJsonPath;
        p.extraJsonPath = extraJsonPath;
        return p;
    }

    // ─────────────────────────────────────────
    // MARK: Bridge helpers
    // ─────────────────────────────────────────

    private void moveBridgeToEnd() {
        if (streamingContext == null || bridgeFx == null)
            return;
        try {
            int bridgeIndex = bridgeFx.getIndex();
            int lastIndex = streamingContext.getCaptureVideoFxCount() - 1;
            if (bridgeIndex == lastIndex)
                return;
            streamingContext.removeCaptureVideoFx(bridgeIndex);
            bridgeFx = appendBridgeFx();
            Log.d(TAG, "bridge→end idx=" + (bridgeFx != null ? bridgeFx.getIndex() : "null"));
        } catch (Exception e) {
            Log.e(TAG, "moveBridgeToEnd: " + e.getMessage());
        }
    }

    private NvsCaptureVideoFx appendBridgeFx() {
        return streamingContext.appendCustomCaptureVideoFx(new NvsCustomVideoFx.Renderer() {
            @Override
            public void onInit() {
            }

            @Override
            public void onPreloadResources() {
            }

            @Override
            public void onRender(NvsCustomVideoFx.RenderContext rc) {

                int inputTex = rc.inputVideoFrame.texId;
                int outputTex = rc.outputVideoFrame.texId; // 🔥 USE THIS

                int w = rc.inputVideoFrame.width;
                int h = rc.inputVideoFrame.height;
                long pts = rc.effectTime;

                Log.d("MeisheBridge",
                        "onRender input=" + inputTex + " output=" + outputTex + " filter=" + currentFilterName);

                // ✅ Send FILTERED texture (outputTex)
                ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                        outputTex, w, h, pts);

                // ✅ Keep output
                rc.outputVideoFrame.texId = outputTex;
                rc.outputVideoFrame.width = w;
                rc.outputVideoFrame.height = h;
            }

            @Override
            public void onCleanup() {
            }
        });
    }

    // ─────────────────────────────────────────
    // MARK: IZegoCustomVideoProcessHandler
    // ─────────────────────────────────────────

    @Override
    public void onStart(ZegoPublishChannel channel) {
        Log.d(TAG, "ZEGO onStart filter=" + currentFilterName);
        drainGlThreadTasks();
        // Meishe-only handler path (no chained wrapper) — still GL thread for custom
        // video.
        warmupEffectRenderCoreOnGlThread();
        // Ensure AR face path is already running before first makeup tap.
        requestLivePreviewArSceneRenderWarmup(1200);

        // Notify UI screens (e.g. PK) that GL frames are now flowing.
        final ZegoCustomVideoStartedCallback cb = zegoCustomVideoStartedCallback;
        if (cb != null) {
            mainHandler.post(() -> {
                try {
                    cb.onZegoCustomVideoStarted();
                } catch (Throwable ignored) {
                }
            });
        }
    }

    @Override
    public void onStop(ZegoPublishChannel channel) {
        Log.d(TAG, "ZEGO onStop");
        // Last chance to perform GL-thread teardown deterministically.
        drainGlThreadTasks();
        try {
            if (outTexId != 0) {
                int[] t = new int[] { outTexId };
                GLES20.glDeleteTextures(1, t, 0);
            }
        } catch (Throwable ignored) {
        }
        try {
            if (tmpTexId != 0) {
                int[] t = new int[] { tmpTexId };
                GLES20.glDeleteTextures(1, t, 0);
            }
        } catch (Throwable ignored) {
        }
        outTexId = 0;
        tmpTexId = 0;
        outW = 0;
        outH = 0;
        tmpW = 0;
        tmpH = 0;
        tryReleaseMeisheObjectOnGlThread(effectRenderCore);
        effectRenderCore = null;
    }

    @Override
    public void onCapturedUnprocessedTextureData(int textureID, int width, int height, long referenceTimeMillisecond,
                                                 ZegoPublishChannel channel) {
        drainGlThreadTasks();
        processZegoCameraFrame(textureID, width, height, referenceTimeMillisecond, channel);
    }

    /**
     * GL processing for one camera frame. Invoked from
     * {@link #onCapturedUnprocessedTextureData} and
     * from {@link com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager}
     * after Zego Effects
     * so lipstick / Meishe always runs even when two SDKs shared the same
     * custom-video callback.
     */
    public void processZegoCameraFrame(int textureID, int width, int height, long referenceTimeMillisecond,
                                       ZegoPublishChannel channel) {
        lastCaptureTexId = textureID;
        lastCaptureW = width;
        lastCaptureH = height;
        lastCapturePtsMs = referenceTimeMillisecond;
        maybeDrainOnePendingMakeupShaderWarmup();

        NvsVideoEffect segmentation;
        ArrayList<NvsVideoEffect> filterStackCopy;
        NvsVideoEffect makeup;
        synchronized (effectLock) {
            segmentation = currentSegmentationEffect;
            filterStackCopy = new ArrayList<>(stackedEffectVideoFilters);
            makeup = currentMakeupEffect;
        }

        boolean hasStackedFilters = filterStackCopy != null && !filterStackCopy.isEmpty();
        boolean noUserEffects = (segmentation == null && !hasStackedFilters && makeup == null);

        // Live-preview warmup: render passive AR Scene even when user selected "None".
        if (noUserEffects && effectSdkContext != null && livePreviewArWarmupFramesLeft.get() > 0) {
            // GL thread init
            if (effectRenderCore == null) {
                effectRenderCore = effectSdkContext.createEffectRenderCore();
                if (effectRenderCore != null) {
                    effectRenderCore.initialize(0);
                }
            }
            if (effectRenderCore != null) {
                int tmpTex = ensureTmpTex(width, height);
                if (tmpTex != 0) {
                    NvsVideoEffect passiveFx;
                    synchronized (effectLock) {
                        passiveFx = livePreviewPassiveArEffect;
                        if (passiveFx == null) {
                            try {
                                NvsRational arAspect = captureAspectRationalForArScene();
                                NvsVideoEffect e = effectSdkContext.createVideoEffect(
                                        "AR Scene",
                                        arAspect,
                                        true);
                                if (e != null) {
                                    configureArSceneBaseParams(e);
                                    livePreviewPassiveArEffect = e;
                                    passiveFx = e;
                                    Log.d(TAG, "✅ passive AR Scene created (live preview warmup)");
                                }
                            } catch (Exception ex) {
                                Log.w(TAG, "passive AR warmup create: " + ex.getMessage());
                            }
                        }
                    }
                    if (passiveFx != null) {
                        NvsVideoResolution res = new NvsVideoResolution();
                        res.imageWidth = width;
                        res.imageHeight = height;
                        res.imagePAR = new NvsRational(1, 1);
                        int pwErr = renderEffectWithGlRetry(
                                (NvsEffect) passiveFx,
                                textureID,
                                res,
                                tmpTex,
                                referenceTimeMillisecond);
                        if (pwErr == 0) {
                            notePassiveArWarmupRenderSuccess();
                            int left = livePreviewArWarmupFramesLeft.decrementAndGet();
                            if (left <= 0) {
                                releaseLivePreviewPassiveArEffectOnGlThread();
                            }
                            GLES20.glFlush();
                            ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                                    tmpTex, width, height, referenceTimeMillisecond);
                            return;
                        } else {
                            Log.w(TAG, "passive AR warmup render err=" + pwErr);
                        }
                    } else {
                        livePreviewArWarmupFramesLeft.set(0);
                    }
                }
            }
            // Fall through to raw if warmup failed this frame.
            ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                    textureID, width, height, referenceTimeMillisecond);
            return;
        }

        // No effect active → forward raw
        if (noUserEffects || effectSdkContext == null) {
            ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                    textureID, width, height, referenceTimeMillisecond);
            return;
        }

        // GL thread init
        if (effectRenderCore == null) {
            effectRenderCore = effectSdkContext.createEffectRenderCore();
            if (effectRenderCore != null) {
                effectRenderCore.initialize(0);
            } else {
                Log.e(TAG, "❌ createEffectRenderCore failed");
                ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                        textureID, width, height, referenceTimeMillisecond);
                return;
            }
        }

        int outputTex = ensureOutputTex(width, height);
        int tmpTex = ensureTmpTex(width, height);
        if (outputTex == 0 || tmpTex == 0) {
            ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                    textureID, width, height, referenceTimeMillisecond);
            return;
        }

        NvsVideoResolution res = new NvsVideoResolution();
        res.imageWidth = width;
        res.imageHeight = height;
        res.imagePAR = new NvsRational(1, 1);

        int err;
        int inTex = textureID;
        int currentOutTex = tmpTex;
        int outTex;
        boolean heavySyncThisFrame = false;

        // If render core is tied to a dead EGL context (common in PK when preview restarts),
        // renderEffect returns -1 and logs "MakeCurrent() failed!". Recreate and retry once.
        // Note: must not use lambdas capturing inTex/currentOutTex because they are reassigned.
        final long renderTimeMs = referenceTimeMillisecond;

        // 1) Segmentation first (optional) → currentOutTex
        if (segmentation != null) {
            err = renderEffectWithGlRetry(
                    (NvsEffect) segmentation,
                    inTex,
                    res,
                    currentOutTex,
                    renderTimeMs);
            if (err != 0) {
                Log.e(TAG, "❌ renderEffect segmentation failed err=" + err);
                ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                        textureID, width, height, referenceTimeMillisecond);
                return;
            }
            inTex = currentOutTex;
            // Swap: if we used tmpTex, next one uses outputTex (or vice versa)
            currentOutTex = (currentOutTex == tmpTex) ? outputTex : tmpTex;
        }

        // 2) Makeup next (optional) → currentOutTex
        if (makeup != null) {
            boolean timeRampBurst = makeupFirstFrameTimeRampBurstPending.compareAndSet(true, false);
            if (timeRampBurst) {
                err = -1;
                for (int k = 0; k < MAKEUP_BIND_TIME_RAMP_PASSES; k++) {
                    int e = renderEffectWithGlRetry(
                            (NvsEffect) makeup,
                            inTex,
                            res,
                            currentOutTex,
                            renderTimeMs + k * MAKEUP_BIND_TIME_RAMP_STEP_MS);
                    err = e;
                    if (e != 0) {
                        break;
                    }
                }
                heavySyncThisFrame = true;
                if (makeupPostBindHardSyncFramesLeft.get() > 0) {
                    makeupPostBindHardSyncFramesLeft.decrementAndGet();
                }
            } else {
                err = renderEffectWithGlRetry(
                        (NvsEffect) makeup,
                        inTex,
                        res,
                        currentOutTex,
                        renderTimeMs);
                // Stepped second pass so native timeline advances (was +1ms).
                if (err == 0 && makeupPostBindHardSyncFramesLeft.get() > 0) {
                    int err2 = renderEffectWithGlRetry(
                            (NvsEffect) makeup,
                            inTex,
                            res,
                            currentOutTex,
                            renderTimeMs + MAKEUP_BIND_TIME_RAMP_STEP_MS);
                    if (err2 != 0) {
                        err = err2;
                    }
                    makeupPostBindHardSyncFramesLeft.decrementAndGet();
                    heavySyncThisFrame = true;
                }
            }
            if (err != 0) {
                Log.e(TAG, "❌ renderEffect makeup failed err=" + err);
                firstMakeupVisibleRenderStreak = 0;
                dismissFirstMakeupLoaderIfPending();
                ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                        textureID, width, height, referenceTimeMillisecond);
                return;
            }
            // First successful render (err==0) can still be a "warm-up" frame; require
            // several good frames
            // before hiding the loader so it matches when lipstick is actually visible.
            if (pendingFirstMakeupLoader) {
                firstMakeupVisibleRenderStreak++;
                if (firstMakeupVisibleRenderStreak >= FIRST_MAKEUP_RENDERS_TO_HIDE_LOADER) {
                    notifyFirstMakeupVisibleInPreview();
                    firstMakeupVisibleRenderStreak = 0;
                }
            } else {
                firstMakeupVisibleRenderStreak = 0;
            }
            if (!loggedFirstMakeupRenderSuccess) {
                loggedFirstMakeupRenderSuccess = true;
                Log.d(TAG,
                        "✅ first renderEffect OK for AR Scene makeup (err=0) — if lips still invisible, check package id / face in frame");
            }
            inTex = currentOutTex;
            currentOutTex = (currentOutTex == tmpTex) ? outputTex : tmpTex;
        }

        // 3) Stacked color/video filters (optional), in tap order — ping-pong temp/output.
        if (hasStackedFilters) {
            for (int fi = 0; fi < filterStackCopy.size(); fi++) {
                NvsVideoEffect ve = filterStackCopy.get(fi);
                if (ve == null) {
                    continue;
                }
                err = renderEffectWithGlRetry(
                        (NvsEffect) ve,
                        inTex,
                        res,
                        currentOutTex,
                        renderTimeMs);
                if (err != 0) {
                    Log.e(TAG, "❌ renderEffect filter failed err=" + err + " index=" + fi);
                    ZegoExpressEngine.getEngine().sendCustomVideoProcessedTextureData(
                            textureID, width, height, referenceTimeMillisecond);
                    return;
                }
                inTex = currentOutTex;
                currentOutTex = (currentOutTex == tmpTex) ? outputTex : tmpTex;
            }
            outTex = inTex;
        } else {
            // Final result is in inTex (could be textureID, tmpTex, or outputTex depending
            // on chain)
            outTex = inTex;
        }

        // Ensure Meishe's GL commands complete before Zego samples the texture; missing
        // sync often
        // looks like a frozen still frame (especially with AR Scene + third-party
        // engines).
        if (heavySyncThisFrame) {
            GLES20.glFinish();
        } else {
            GLES20.glFlush();
        }
        try {
            ZegoExpressEngine eng = ZegoExpressEngine.getEngine();
            if (eng != null) {
                eng.sendCustomVideoProcessedTextureData(
                        outTex, width, height, referenceTimeMillisecond);
            }
        } catch (Throwable t) {
            Log.e(TAG, "sendCustomVideoProcessedTextureData failed: " + t.getMessage());
        }
    }

    private int renderEffectWithGlRetry(NvsEffect fx,
                                        int inTex,
                                        NvsVideoResolution res,
                                        int outTex,
                                        long timeMs) {
        if (fx == null || effectSdkContext == null) {
            return -1;
        }
        if (effectRenderCore == null) {
            try {
                effectRenderCore = effectSdkContext.createEffectRenderCore();
                if (effectRenderCore != null) {
                    effectRenderCore.initialize(0);
                }
            } catch (Throwable ignored) {
            }
        }
        if (effectRenderCore == null) {
            return -1;
        }
        int err = effectRenderCore.renderEffect(fx, inTex, res, outTex, timeMs, 0);
        if (err != -1) {
            return err;
        }
        // Retry once after recreating render core.
        try {
            tryReleaseMeisheObjectOnGlThread(effectRenderCore);
            effectRenderCore = null;
            effectRenderCore = effectSdkContext.createEffectRenderCore();
            if (effectRenderCore != null) {
                effectRenderCore.initialize(0);
                Log.w(TAG, "Recreated EffectRenderCore after GL context loss");
                err = effectRenderCore.renderEffect(fx, inTex, res, outTex, timeMs, 0);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Recreate EffectRenderCore failed: " + t.getMessage());
        }
        return err;
    }

    private int ensureOutputTex(int width, int height) {
        if (outTexId != 0 && outW == width && outH == height)
            return outTexId;

        if (outTexId != 0) {
            int[] old = new int[] { outTexId };
            GLES20.glDeleteTextures(1, old, 0);
            outTexId = 0;
        }

        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        outTexId = tex[0];
        outW = width;
        outH = height;

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, outTexId);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(
                GLES20.GL_TEXTURE_2D,
                0,
                GLES20.GL_RGBA,
                width,
                height,
                0,
                GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE,
                null);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        return outTexId;
    }

    private int ensureTmpTex(int width, int height) {
        if (tmpTexId != 0 && tmpW == width && tmpH == height) {
            return tmpTexId;
        }
        if (tmpTexId != 0) {
            int[] old = new int[] { tmpTexId };
            GLES20.glDeleteTextures(1, old, 0);
            tmpTexId = 0;
            tmpW = 0;
            tmpH = 0;
        }
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        tmpTexId = tex[0];
        tmpW = width;
        tmpH = height;
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tmpTexId);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(
                GLES20.GL_TEXTURE_2D,
                0,
                GLES20.GL_RGBA,
                width,
                height,
                0,
                GLES20.GL_RGBA,
                GLES20.GL_UNSIGNED_BYTE,
                null);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        return tmpTexId;
    }


    public void setMakeupIntensityPublic(float value) {
        setMakeupIntensity(value);
    }

    /**
     * Debug-only probe: must run at most once per process (see {@link #meisheLicenseDiagnosticRan}).
     */
    public void checkLicenseStatus(Context context) {
        // Important:
        // Meishe prints: "You can't verify SDK license file more than once!" when we probe license
        // by appending capture FX. Those probes also require packaged assets like
        // `meishefilter_butterfly/info.json` which may not always exist.
        //
        // This method is only diagnostic; skipping it prevents white-screen/ANR issues.
        if (streamingContext == null) {
            Log.d("LICENSE_CHECK", "Skip Meishe license diagnostics: streamingContext null");
            return;
        }
        Log.d("LICENSE_CHECK", "Skip Meishe license diagnostics to avoid native SDK verify errors");
    }
}