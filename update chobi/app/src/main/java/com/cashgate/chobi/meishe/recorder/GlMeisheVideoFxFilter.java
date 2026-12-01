package com.cashgate.chobi.meishe.recorder;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLES11Ext;
import android.util.Log;

import androidx.annotation.Nullable;

import com.daasuu.gpuv.egl.GlFramebufferObject;
import com.daasuu.gpuv.egl.filter.GlFilter;
import com.meicam.effect.sdk.NvsVideoEffect;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.lang.reflect.Method;

/**
 * GPUVideo-android GlFilter that renders a real Meishe VIDEOFX package onto the recorder GL texture.
 *
 * Input: camera texture (GL_TEXTURE_2D)
 * Output: writes into {@link GlFramebufferObject#getTexName()} for downstream recorder pipeline.
 */
public final class GlMeisheVideoFxFilter extends GlFilter {
    private static final String TAG = "GlMeisheVideoFx";

    /**
     * IMPORTANT (stability):
     * Some Meicam objects crash if their native finalizers run on FinalizerDaemon (wrong thread / no EGL context).
     * To avoid SIGSEGV during/after recording, we keep released objects strongly referenced for process lifetime.
     * This trades memory for stability on devices that aggressively GC during activity transitions (e.g. to trimmer).
     */
    private static final ConcurrentLinkedQueue<Object> FINALIZER_GUARD = new ConcurrentLinkedQueue<>();

    private final Context appContext;
    private final String selection;

    private int frameW;
    private int frameH;

    /**
     * Incremented on stop/release request. Each GL thread (preview + encoder) compares against its own
     * {@link EffectState#handledReleaseGeneration} — a single shared boolean would let the first thread
     * clear the flag before the second runs, leaving one thread's NvsVideoEffect to be GC/finalized →
     * SIGSEGV on FinalizerDaemon. Encoder thread may also never draw again after stop, so we pin fx at
     * creation in {@link #tryBuildFxIfNeeded} as well.
     */
    private final AtomicLong releaseGeneration = new AtomicLong(0L);

    private static final class EffectState {
        @Nullable NvsVideoEffect fx;
        long effectStartUptimeMs;
        long handledReleaseGeneration;
    }

    /**
     * GPUCameraRecorder may use different GL threads for preview vs encoder.
     * Keep one Meishe VideoEffect instance per thread to avoid cross-thread native crashes.
     */
    private final ThreadLocal<EffectState> effectStateTL = new ThreadLocal<>();

    // Some GPUVideo camera pipelines provide OES external textures. Meishe renderEffect expects 2D.
    // We convert OES→2D into a temp FBO only if renderEffect fails.
    private GlFramebufferObject tmp2dFbo;
    private int oesProgram;
    private int oesVbo;
    private int oesPosLoc;
    private int oesUvLoc;
    private int oesSamplerLoc;

    public GlMeisheVideoFxFilter(Context context, @Nullable String selection) {
        super();
        this.appContext = context.getApplicationContext();
        this.selection = selection != null ? selection : "";
    }

    @Override
    public void setFrameSize(int width, int height) {
        super.setFrameSize(width, height);
        frameW = Math.max(1, width);
        frameH = Math.max(1, height);
        // (Re)build effect when frame size becomes known (aspect is needed for createVideoEffect).
        tryBuildFxIfNeeded();
    }

    @Override
    public void setup() {
        super.setup();
        tryBuildFxIfNeeded();
    }

    @Override
    public void release() {
        // Keep default release lightweight; explicit cleanup should be done on GL thread via
        // {@link #releaseMeisheResourcesOnCurrentThread()} before stopping the recorder.
        EffectState s = effectStateTL.get();
        if (s != null) {
            try {
                if (s.fx != null) {
                    FINALIZER_GUARD.add(s.fx);
                }
            } catch (Throwable ignored) {
            }
            s.fx = null;
            s.effectStartUptimeMs = 0L;
        }
        releaseOesResources();
        super.release();
    }

    /**
     * Explicitly release Meishe native resources on the CURRENT thread.
     * Call this on the recorder's GL thread (e.g., GLSurfaceView.queueEvent) before stopping/releasing
     * GPUCameraRecorder to avoid wrong-thread native teardown crashes.
     */
    public void releaseMeisheResourcesOnCurrentThread() {
        // IMPORTANT:
        // Meicam objects can SIGSEGV if their native finalizers run on FinalizerDaemon (wrong thread).
        // We therefore keep strong references to old instances to prevent finalization crashes.
        try {
            EffectState s2 = effectStateTL.get();
            if (s2 != null) {
                try {
                    if (s2.fx != null) {
                        FINALIZER_GUARD.add(s2.fx);
                    }
                } catch (Throwable ignored) {
                }
                s2.fx = null;
                s2.effectStartUptimeMs = 0L;
            }
        } catch (Throwable ignored) {
        }
    }

    /** Request release on both preview & encoder GL threads (each processes on its next draw). */
    public void requestReleaseOnNextDraw() {
        releaseGeneration.incrementAndGet();
    }

    /** Passthrough draw; never crash the GL thread if the shader program was torn down. */
    private void safeSuperDraw(int texName, GlFramebufferObject fbo) {
        try {
            super.draw(texName, fbo);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void draw(int texName, GlFramebufferObject fbo) {
        if (fbo == null) return;
        final EffectState rs = state();
        long gen = releaseGeneration.get();
        if (gen > 0L && rs.handledReleaseGeneration < gen) {
            releaseMeisheResourcesOnCurrentThread();
            // Use latest generation in case another request arrived during cleanup.
            rs.handledReleaseGeneration = releaseGeneration.get();
            safeSuperDraw(texName, fbo);
            return;
        }
        final int[] prevFbo = new int[1];
        final int[] prevViewport = new int[4];
        GLES20.glGetIntegerv(GLES20.GL_FRAMEBUFFER_BINDING, prevFbo, 0);
        GLES20.glGetIntegerv(GLES20.GL_VIEWPORT, prevViewport, 0);
        if (!tryBuildFxIfNeeded()) {
            safeSuperDraw(texName, fbo);
            return;
        }
        EffectState s = state();
        NvsVideoEffect localFx = s.fx;
        if (localFx == null) {
            safeSuperDraw(texName, fbo);
            return;
        }
        try {
            // Ensure target is the expected size.
            if (frameW <= 0 || frameH <= 0) {
                frameW = fbo.getWidth();
                frameH = fbo.getHeight();
            }
            // Do not force-bind/unbind framebuffers here; GPUVideo's renderer manages FBO chaining.
            // Use a relative timeline starting at 0 for animated VIDEOFX.
            // Meishe EffectSDK expects timestamps in microseconds on many builds; if we pass ms,
            // animations look "frozen" (1000× slower).
            final long now = android.os.SystemClock.uptimeMillis();
            if (s.effectStartUptimeMs <= 0L) {
                s.effectStartUptimeMs = now;
            }
            long t = Math.max(0L, now - s.effectStartUptimeMs) * 1000L;
            int err = MeisheRecorderEffectEngine.getInstance()
                    .renderVideoFx(localFx, texName, fbo.getTexName(), fbo.getWidth(), fbo.getHeight(), t);
            if (err != 0) {
                // Likely an OES texture input. Convert OES→2D and retry once.
                int converted2d = convertOesTo2dIfPossible(texName, fbo.getWidth(), fbo.getHeight());
                if (converted2d != 0) {
                    int err2 = MeisheRecorderEffectEngine.getInstance()
                            .renderVideoFx(localFx, converted2d, fbo.getTexName(), fbo.getWidth(), fbo.getHeight(), t);
                    if (err2 != 0) {
                        Log.w(TAG, "renderEffect retry err=" + err2 + " selection=" + selection);
                        safeSuperDraw(texName, fbo);
                    }
                } else {
                    Log.w(TAG, "renderEffect err=" + err + " selection=" + selection);
                    safeSuperDraw(texName, fbo);
                }
            }
        } catch (Throwable th) {
            Log.w(TAG, "draw failed: " + th.getMessage());
            safeSuperDraw(texName, fbo);
        } finally {
            // Restore GL state for downstream renderer stages.
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, prevFbo[0]);
            GLES20.glViewport(prevViewport[0], prevViewport[1], prevViewport[2], prevViewport[3]);
        }
    }

    private boolean tryBuildFxIfNeeded() {
        if (selection == null || selection.isEmpty() || "None".equalsIgnoreCase(selection)) {
            EffectState s = state();
            try {
                if (s.fx != null) {
                    FINALIZER_GUARD.add(s.fx);
                }
            } catch (Throwable ignored) {
            }
            s.fx = null;
            s.effectStartUptimeMs = 0L;
            return false;
        }
        EffectState s = state();
        if (s.fx != null) {
            return true;
        }
        if (frameW <= 0 || frameH <= 0) {
            return false;
        }
        try {
            // Build on the active GL thread/EGL context (same thread that will renderEffect).
            MeisheRecorderEffectEngine eng = MeisheRecorderEffectEngine.getInstance();
            eng.ensureInit(appContext);
            s.fx = eng.buildVideoFxForSelection(appContext, selection, frameW, frameH);
            if (s.fx != null) {
                // Encoder thread may exit without another draw after stop; ThreadLocal fx would become
                // unreachable and native finalizer can run on FinalizerDaemon. Pin immediately.
                try {
                    FINALIZER_GUARD.add(s.fx);
                } catch (Throwable ignored) {
                }
                s.effectStartUptimeMs = android.os.SystemClock.uptimeMillis();
            } else {
                s.effectStartUptimeMs = 0L;
            }
            return s.fx != null;
        } catch (Throwable t) {
            Log.w(TAG, "tryBuildFxIfNeeded: " + t.getMessage());
            s.fx = null;
            s.effectStartUptimeMs = 0L;
            return false;
        }
    }

    private EffectState state() {
        EffectState s = effectStateTL.get();
        if (s == null) {
            s = new EffectState();
            s.fx = null;
            s.effectStartUptimeMs = 0L;
            effectStateTL.set(s);
        }
        return s;
    }

    private int convertOesTo2dIfPossible(int inputTex, int w, int h) {
        try {
            if (w <= 0 || h <= 0) return 0;
            final int[] prevFbo = new int[1];
            final int[] prevViewport = new int[4];
            GLES20.glGetIntegerv(GLES20.GL_FRAMEBUFFER_BINDING, prevFbo, 0);
            GLES20.glGetIntegerv(GLES20.GL_VIEWPORT, prevViewport, 0);
            if (tmp2dFbo == null) {
                tmp2dFbo = new GlFramebufferObject();
            }
            if (tmp2dFbo.getWidth() != w || tmp2dFbo.getHeight() != h || tmp2dFbo.getTexName() == 0) {
                tmp2dFbo.setup(w, h);
            }
            ensureOesProgram();
            if (oesProgram == 0) return 0;

            tmp2dFbo.enable();
            GLES20.glViewport(0, 0, w, h);
            GLES20.glUseProgram(oesProgram);

            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, oesVbo);
            GLES20.glEnableVertexAttribArray(oesPosLoc);
            GLES20.glVertexAttribPointer(oesPosLoc, 3, GLES20.GL_FLOAT, false, 20, 0);
            GLES20.glEnableVertexAttribArray(oesUvLoc);
            GLES20.glVertexAttribPointer(oesUvLoc, 2, GLES20.GL_FLOAT, false, 20, 12);

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            // Bind as external OES. If input is already 2D, sampling will fail; we only call this after err!=0.
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, inputTex);
            GLES20.glUniform1i(oesSamplerLoc, 0);

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

            GLES20.glDisableVertexAttribArray(oesPosLoc);
            GLES20.glDisableVertexAttribArray(oesUvLoc);
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, 0);
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
            // Restore previous framebuffer/viewport so we don't break the recorder pipeline.
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, prevFbo[0]);
            GLES20.glViewport(prevViewport[0], prevViewport[1], prevViewport[2], prevViewport[3]);
            return tmp2dFbo.getTexName();
        } catch (Throwable t) {
            Log.w(TAG, "convertOesTo2dIfPossible: " + t.getMessage());
            return 0;
        }
    }

    private void ensureOesProgram() {
        if (oesProgram != 0) return;
        final String vs =
                "attribute highp vec4 aPosition;\n" +
                "attribute highp vec4 aTextureCoord;\n" +
                "varying highp vec2 vTextureCoord;\n" +
                "void main(){\n" +
                "  gl_Position = aPosition;\n" +
                "  vTextureCoord = aTextureCoord.xy;\n" +
                "}\n";
        final String fs =
                "#extension GL_OES_EGL_image_external : require\n" +
                "precision mediump float;\n" +
                "varying highp vec2 vTextureCoord;\n" +
                "uniform samplerExternalOES sTexture;\n" +
                "void main(){\n" +
                "  gl_FragColor = texture2D(sTexture, vTextureCoord);\n" +
                "}\n";
        int v = compileShader(GLES20.GL_VERTEX_SHADER, vs);
        int f = compileShader(GLES20.GL_FRAGMENT_SHADER, fs);
        if (v == 0 || f == 0) return;
        int p = GLES20.glCreateProgram();
        GLES20.glAttachShader(p, v);
        GLES20.glAttachShader(p, f);
        GLES20.glLinkProgram(p);
        int[] link = new int[1];
        GLES20.glGetProgramiv(p, GLES20.GL_LINK_STATUS, link, 0);
        if (link[0] == 0) {
            Log.w(TAG, "OES program link failed: " + GLES20.glGetProgramInfoLog(p));
            GLES20.glDeleteProgram(p);
            return;
        }
        oesProgram = p;
        oesPosLoc = GLES20.glGetAttribLocation(oesProgram, "aPosition");
        oesUvLoc = GLES20.glGetAttribLocation(oesProgram, "aTextureCoord");
        oesSamplerLoc = GLES20.glGetUniformLocation(oesProgram, "sTexture");

        // VBO: (x,y,z,u,v) * 4
        float[] vtx = new float[] {
                -1f,  1f, 0f, 0f, 1f,
                 1f,  1f, 0f, 1f, 1f,
                -1f, -1f, 0f, 0f, 0f,
                 1f, -1f, 0f, 1f, 0f
        };
        FloatBuffer fb = ByteBuffer.allocateDirect(vtx.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        fb.put(vtx).position(0);
        int[] b = new int[1];
        GLES20.glGenBuffers(1, b, 0);
        oesVbo = b[0];
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, oesVbo);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, vtx.length * 4, fb, GLES20.GL_STATIC_DRAW);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
    }

    private static int compileShader(int type, String src) {
        int s = GLES20.glCreateShader(type);
        GLES20.glShaderSource(s, src);
        GLES20.glCompileShader(s);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) {
            GLES20.glDeleteShader(s);
            return 0;
        }
        return s;
    }

    private void releaseOesResources() {
        try {
            if (oesVbo != 0) {
                GLES20.glDeleteBuffers(1, new int[]{oesVbo}, 0);
            }
        } catch (Throwable ignored) {}
        oesVbo = 0;
        try {
            if (oesProgram != 0) {
                GLES20.glDeleteProgram(oesProgram);
            }
        } catch (Throwable ignored) {}
        oesProgram = 0;
        oesPosLoc = 0;
        oesUvLoc = 0;
        oesSamplerLoc = 0;
        try {
            if (tmp2dFbo != null) {
                tmp2dFbo.release();
            }
        } catch (Throwable ignored) {}
        tmp2dFbo = null;
    }
}

