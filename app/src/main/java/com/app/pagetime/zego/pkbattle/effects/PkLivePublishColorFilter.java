package com.app.pagetime.zego.pkbattle.effects;

import android.graphics.Color;
import android.opengl.GLES20;
import android.util.Log;

import androidx.annotation.Nullable;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * OpenGL color filter for Zego custom video preprocessing (published stream → viewers).
 */
public class PkLivePublishColorFilter {

    private static final String TAG = "PkLivePublishFilter";

    private static final String VERTEX =
            "attribute vec4 aPosition;\n"
                    + "attribute vec2 aTexCoord;\n"
                    + "varying vec2 vTexCoord;\n"
                    + "void main() {\n"
                    + "  gl_Position = aPosition;\n"
                    + "  vTexCoord = aTexCoord;\n"
                    + "}\n";

    private static final String FRAGMENT =
            "precision mediump float;\n"
                    + "uniform sampler2D uTexture;\n"
                    + "uniform vec4 uOverlay;\n"
                    + "uniform float uSaturation;\n"
                    + "uniform float uBrightness;\n"
                    + "varying vec2 vTexCoord;\n"
                    + "void main() {\n"
                    + "  vec4 c = texture2D(uTexture, vTexCoord);\n"
                    + "  float g = dot(c.rgb, vec3(0.299, 0.587, 0.114));\n"
                    + "  vec3 sat = mix(vec3(g), c.rgb, uSaturation);\n"
                    + "  sat = clamp(sat * uBrightness, 0.0, 1.0);\n"
                    + "  vec3 outc = mix(sat, uOverlay.rgb, clamp(uOverlay.a, 0.0, 1.0));\n"
                    + "  gl_FragColor = vec4(outc, 1.0);\n"
                    + "}\n";

    private final float[] overlayRgba = new float[]{0f, 0f, 0f, 0f};
    private volatile float saturation = 1f;
    private volatile float brightness = 1f;
    private volatile boolean filterEnabled;

    private int program;
    private int aPosition;
    private int aTexCoord;
    private int uTexture;
    private int uOverlay;
    private int uSaturation;
    private int uBrightness;
    private int fbo;
    private int outTex;
    private int outW;
    private int outH;
    private FloatBuffer vertexBuffer;
    private FloatBuffer texBuffer;
    private boolean glReady;

    public void setEffect(@Nullable PkLiveEffectModel model) {
        if (model == null || !model.isEffectsEnabled()) {
            filterEnabled = false;
            synchronized (overlayRgba) {
                overlayRgba[0] = overlayRgba[1] = overlayRgba[2] = overlayRgba[3] = 0f;
            }
            saturation = 1f;
            brightness = 1f;
            return;
        }
        int oc = model.getOverlayColor();
        synchronized (overlayRgba) {
            overlayRgba[0] = Color.red(oc) / 255f;
            overlayRgba[1] = Color.green(oc) / 255f;
            overlayRgba[2] = Color.blue(oc) / 255f;
            overlayRgba[3] = Color.alpha(oc) / 255f;
        }
        saturation = Math.max(0f, model.getSaturation());
        brightness = Math.max(0.1f, model.getBrightness());
        filterEnabled = true;
    }

    public boolean isFilterEnabled() {
        return filterEnabled;
    }

    public void onGlStart() {
        // New GL context — old GL ids are invalid; do not glDelete them here.
        resetGlIds();
    }

    public void onGlStop() {
        releaseGl();
    }

    /** Clears Java-side GL handles without issuing GLES deletes (safe across context recreate). */
    private void resetGlIds() {
        program = 0;
        fbo = 0;
        outTex = 0;
        outW = 0;
        outH = 0;
        glReady = false;
        vertexBuffer = null;
        texBuffer = null;
    }

    /**
     * @return output texture id (processed) or input texture when filter off
     */
    public int process(int inputTextureId, int width, int height) {
        if (!filterEnabled || inputTextureId <= 0 || width <= 0 || height <= 0) {
            return inputTextureId;
        }
        try {
            ensureGl(width, height);
            if (!glReady) {
                return inputTextureId;
            }

            float oR, oG, oB, oA;
            synchronized (overlayRgba) {
                oR = overlayRgba[0];
                oG = overlayRgba[1];
                oB = overlayRgba[2];
                oA = overlayRgba[3];
            }

            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo);
            GLES20.glViewport(0, 0, width, height);
            GLES20.glClearColor(0f, 0f, 0f, 1f);
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

            GLES20.glUseProgram(program);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, inputTextureId);
            GLES20.glUniform1i(uTexture, 0);
            GLES20.glUniform4f(uOverlay, oR, oG, oB, oA);
            GLES20.glUniform1f(uSaturation, saturation);
            GLES20.glUniform1f(uBrightness, brightness);

            GLES20.glEnableVertexAttribArray(aPosition);
            GLES20.glEnableVertexAttribArray(aTexCoord);
            vertexBuffer.position(0);
            texBuffer.position(0);
            GLES20.glVertexAttribPointer(aPosition, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer);
            GLES20.glVertexAttribPointer(aTexCoord, 2, GLES20.GL_FLOAT, false, 0, texBuffer);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
            GLES20.glDisableVertexAttribArray(aPosition);
            GLES20.glDisableVertexAttribArray(aTexCoord);

            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
            GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
            GLES20.glFlush();
            return outTex;
        } catch (Throwable t) {
            Log.w(TAG, "process: " + t.getMessage());
            glReady = false;
            return inputTextureId;
        }
    }

    private void ensureGl(int width, int height) {
        if (!glReady) {
            // Clean partial state before retry (handles intermittent GL init failure).
            if (program != 0 || fbo != 0 || outTex != 0) {
                releaseGl();
            }
            initProgram();
            initBuffers();
            createFbo(width, height);
            glReady = program != 0 && fbo != 0 && outTex != 0;
            Log.e(TAG, "GL init ready=" + glReady + " " + width + "x" + height);
            return;
        }
        if (width != outW || height != outH) {
            deleteFbo();
            createFbo(width, height);
            if (fbo == 0 || outTex == 0) {
                glReady = false;
            }
        }
    }

    private void initProgram() {
        int vs = compile(GLES20.GL_VERTEX_SHADER, VERTEX);
        int fs = compile(GLES20.GL_FRAGMENT_SHADER, FRAGMENT);
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vs);
        GLES20.glAttachShader(program, fs);
        GLES20.glLinkProgram(program);
        int[] link = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, link, 0);
        if (link[0] == 0) {
            Log.e(TAG, "link fail: " + GLES20.glGetProgramInfoLog(program));
            program = 0;
            return;
        }
        aPosition = GLES20.glGetAttribLocation(program, "aPosition");
        aTexCoord = GLES20.glGetAttribLocation(program, "aTexCoord");
        uTexture = GLES20.glGetUniformLocation(program, "uTexture");
        uOverlay = GLES20.glGetUniformLocation(program, "uOverlay");
        uSaturation = GLES20.glGetUniformLocation(program, "uSaturation");
        uBrightness = GLES20.glGetUniformLocation(program, "uBrightness");
        GLES20.glDeleteShader(vs);
        GLES20.glDeleteShader(fs);
    }

    private void initBuffers() {
        float[] verts = {
                -1f, -1f,
                1f, -1f,
                -1f, 1f,
                1f, 1f
        };
        // Keep Zego GL_TEXTURE_2D orientation (do NOT flip Y — that rotates preview/publish 180°)
        float[] tex = {
                0f, 0f,
                1f, 0f,
                0f, 1f,
                1f, 1f
        };
        vertexBuffer = ByteBuffer.allocateDirect(verts.length * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        vertexBuffer.put(verts).position(0);
        texBuffer = ByteBuffer.allocateDirect(tex.length * 4)
                .order(ByteOrder.nativeOrder()).asFloatBuffer();
        texBuffer.put(tex).position(0);
    }

    private void createFbo(int width, int height) {
        int[] texIds = new int[1];
        GLES20.glGenTextures(1, texIds, 0);
        outTex = texIds[0];
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, outTex);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, width, height, 0,
                GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null);

        int[] fbos = new int[1];
        GLES20.glGenFramebuffers(1, fbos, 0);
        fbo = fbos[0];
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, fbo);
        GLES20.glFramebufferTexture2D(GLES20.GL_FRAMEBUFFER, GLES20.GL_COLOR_ATTACHMENT0,
                GLES20.GL_TEXTURE_2D, outTex, 0);
        int status = GLES20.glCheckFramebufferStatus(GLES20.GL_FRAMEBUFFER);
        if (status != GLES20.GL_FRAMEBUFFER_COMPLETE) {
            Log.e(TAG, "FBO incomplete: " + status);
        }
        GLES20.glBindFramebuffer(GLES20.GL_FRAMEBUFFER, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);
        outW = width;
        outH = height;
    }

    private void deleteFbo() {
        if (fbo != 0) {
            GLES20.glDeleteFramebuffers(1, new int[]{fbo}, 0);
            fbo = 0;
        }
        if (outTex != 0) {
            GLES20.glDeleteTextures(1, new int[]{outTex}, 0);
            outTex = 0;
        }
        outW = 0;
        outH = 0;
    }

    private void releaseGl() {
        try {
            deleteFbo();
            if (program != 0) {
                GLES20.glDeleteProgram(program);
                program = 0;
            }
        } catch (Throwable t) {
            Log.w(TAG, "releaseGl: " + t.getMessage());
            // Context may already be gone — still clear Java handles.
            program = 0;
            fbo = 0;
            outTex = 0;
            outW = 0;
            outH = 0;
        }
        vertexBuffer = null;
        texBuffer = null;
        glReady = false;
    }

    private static int compile(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] compiled = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0);
        if (compiled[0] == 0) {
            Log.e(TAG, "compile fail: " + GLES20.glGetShaderInfoLog(shader));
            GLES20.glDeleteShader(shader);
            return 0;
        }
        return shader;
    }
}
