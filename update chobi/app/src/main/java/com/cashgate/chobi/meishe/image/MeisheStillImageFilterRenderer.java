package com.cashgate.chobi.meishe.image;

import android.content.Context;
import android.graphics.Bitmap;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;

import androidx.annotation.Nullable;

import com.cashgate.chobi.meishe.recorder.MeisheRecorderEffectEngine;
import com.meicam.effect.sdk.NvsVideoEffect;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Offscreen renderer to apply Meishe VIDEOFX to a still bitmap.
 *
 * Uses a dedicated EGL pbuffer GL thread to keep Meishe EffectRenderCore on one GL thread.
 */
public final class MeisheStillImageFilterRenderer {
    private static final String TAG = "MeisheStillImage";

    public interface Callback {
        void onRendered(@Nullable Bitmap bitmap);
    }

    private static volatile MeisheStillImageFilterRenderer instance;

    public static MeisheStillImageFilterRenderer getInstance() {
        if (instance == null) {
            synchronized (MeisheStillImageFilterRenderer.class) {
                if (instance == null) instance = new MeisheStillImageFilterRenderer();
            }
        }
        return instance;
    }

    private final HandlerThread ht;
    private final Handler h;

    private EGLDisplay display = EGL14.EGL_NO_DISPLAY;
    private EGLContext context = EGL14.EGL_NO_CONTEXT;
    private EGLSurface surface = EGL14.EGL_NO_SURFACE;
    private EGLConfig config;
    private int surfW = 0;
    private int surfH = 0;

    private MeisheStillImageFilterRenderer() {
        ht = new HandlerThread("MeisheStillImageGL");
        ht.start();
        h = new Handler(ht.getLooper());
    }

    public void renderAsync(Context ctx,
                            Bitmap src,
                            @Nullable String selection,
                            Callback cb) {
        final Context appCtx = ctx.getApplicationContext();
        final Bitmap srcCopy = src;
        final String sel = selection;
        h.post(() -> {
            Bitmap out = null;
            try {
                out = renderBlockingOnGlThread(appCtx, srcCopy, sel);
            } catch (Throwable t) {
                Log.w(TAG, "renderAsync failed: " + t.getMessage());
            }
            final Bitmap outFinal = out;
            // callback on main thread
            new Handler(android.os.Looper.getMainLooper()).post(() -> cb.onRendered(outFinal));
        });
    }

    private Bitmap renderBlockingOnGlThread(Context appCtx, Bitmap src, @Nullable String selection) {
        if (src == null) return null;
        final int w = Math.max(1, src.getWidth());
        final int h = Math.max(1, src.getHeight());

        ensureEgl(w, h);
        if (display == EGL14.EGL_NO_DISPLAY || context == EGL14.EGL_NO_CONTEXT || surface == EGL14.EGL_NO_SURFACE) {
            return null;
        }
        EGL14.eglMakeCurrent(display, surface, surface, context);
        GLES20.glViewport(0, 0, w, h);

        // Build effect (must happen on the same GL thread that will call renderEffect).
        MeisheRecorderEffectEngine eng = MeisheRecorderEffectEngine.getInstance();
        eng.ensureInit(appCtx);
        if (!eng.isReady()) return null;
        NvsVideoEffect fx = eng.buildVideoFxForSelection(appCtx, selection != null ? selection : "", w, h);
        if (fx == null) {
            // "None" or invalid selection: return original bitmap
            return src;
        }

        int inTex = createTextureFromBitmap(src);
        int outTex = createEmptyTexture(w, h);
        if (inTex == 0 || outTex == 0) {
            safeDeleteTex(inTex);
            safeDeleteTex(outTex);
            return null;
        }

        // Meishe renders into outTex by name; we then read it back using an FBO.
        int err = eng.renderVideoFx(fx, inTex, outTex, w, h, 0L);
        if (err != 0) {
            Log.w(TAG, "renderVideoFx err=" + err + " selection=" + selection);
            safeDeleteTex(inTex);
            safeDeleteTex(outTex);
            return null;
        }

        Bitmap out = readTextureToBitmap(outTex, w, h);
        safeDeleteTex(inTex);
        safeDeleteTex(outTex);
        return out != null ? out : null;
    }

    private void ensureEgl(int w, int h) {
        if (display != EGL14.EGL_NO_DISPLAY && context != EGL14.EGL_NO_CONTEXT && surface != EGL14.EGL_NO_SURFACE
                && w == surfW && h == surfH) {
            return;
        }
        releaseEglSurfaceOnly();
        if (display == EGL14.EGL_NO_DISPLAY || context == EGL14.EGL_NO_CONTEXT) {
            initEglContext();
        }
        if (display == EGL14.EGL_NO_DISPLAY || context == EGL14.EGL_NO_CONTEXT) return;
        surface = createPbufferSurface(w, h);
        surfW = w;
        surfH = h;
    }

    private void initEglContext() {
        display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
        if (display == EGL14.EGL_NO_DISPLAY) return;
        int[] version = new int[2];
        if (!EGL14.eglInitialize(display, version, 0, version, 1)) {
            display = EGL14.EGL_NO_DISPLAY;
            return;
        }
        int[] attribList = {
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_NONE
        };
        EGLConfig[] configs = new EGLConfig[1];
        int[] num = new int[1];
        if (!EGL14.eglChooseConfig(display, attribList, 0, configs, 0, configs.length, num, 0)) {
            return;
        }
        config = configs[0];
        int[] ctxAttrib = {
                EGL14.EGL_CONTEXT_CLIENT_VERSION, 2,
                EGL14.EGL_NONE
        };
        context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, ctxAttrib, 0);
        if (context == null) context = EGL14.EGL_NO_CONTEXT;
    }

    private EGLSurface createPbufferSurface(int w, int h) {
        int[] surfaceAttribs = {
                EGL14.EGL_WIDTH, w,
                EGL14.EGL_HEIGHT, h,
                EGL14.EGL_NONE
        };
        EGLSurface s = EGL14.eglCreatePbufferSurface(display, config, surfaceAttribs, 0);
        return s != null ? s : EGL14.EGL_NO_SURFACE;
    }

    private void releaseEglSurfaceOnly() {
        try {
            if (display != EGL14.EGL_NO_DISPLAY && surface != EGL14.EGL_NO_SURFACE) {
                EGL14.eglDestroySurface(display, surface);
            }
        } catch (Throwable ignored) {
        }
        surface = EGL14.EGL_NO_SURFACE;
        surfW = 0;
        surfH = 0;
    }

    private int createTextureFromBitmap(Bitmap bmp) {
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        int t = tex[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, t);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        return t;
    }

    private int createEmptyTexture(int w, int h) {
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        int t = tex[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, t);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, w, h, 0,
                GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        return t;
    }

    private Bitmap readTextureToBitmap(int tex, int w, int h) {
        int[] fbo = new int[1];
        GLES20.glGenFramebuffers(1, fbo, 0);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo[0]);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0,
                GLES20.GL_TEXTURE_2D, tex, 0);
        int status = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER);
        if (status != GLES20.GL_FRAMEBUFFER_COMPLETE) {
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            GLES20.glDeleteFramebuffers(1, fbo, 0);
            return null;
        }
        ByteBuffer buf = ByteBuffer.allocateDirect(w * h * 4);
        buf.order(ByteOrder.LITTLE_ENDIAN);
        GLES20.glReadPixels(0, 0, w, h, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, buf);
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        GLES20.glDeleteFramebuffers(1, fbo, 0);

        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        buf.rewind();
        bmp.copyPixelsFromBuffer(buf);
        // Do NOT flip here.
        // EffectSDK render output already matches the expected orientation for our ImageView preview.
        return bmp;
    }

    private void safeDeleteTex(int tex) {
        if (tex == 0) return;
        try {
            int[] t = new int[]{tex};
            GLES20.glDeleteTextures(1, t, 0);
        } catch (Throwable ignored) {
        }
    }
}

