package com.cashgate.chobi.chobi;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

import timber.log.Timber;

/**
 * GLSurfaceView that wraps the Renderer passed in via {@link #setRenderer(Renderer)} so that any
 * exception thrown from the renderer callbacks (most notably the third-party
 * com.daasuu.gpuv.egl.filter.GlFilter.getHandle "Could not get attrib or uniform location"
 * IllegalStateException) does not escape and kill the GL thread / crash the process.
 *
 * Camera preview / recording behavior is unchanged for the success path.
 */
public class SafeGLSurfaceView extends GLSurfaceView {

    public SafeGLSurfaceView(Context context) {
        super(context);
    }

    public SafeGLSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    public void setRenderer(final Renderer renderer) {
        if (renderer == null) {
            super.setRenderer(null);
            return;
        }
        super.setRenderer(new Renderer() {
            @Override
            public void onSurfaceCreated(GL10 gl, EGLConfig config) {
                try {
                    renderer.onSurfaceCreated(gl, config);
                } catch (Throwable t) {
                    Timber.e(t, "SafeGLSurfaceView.onSurfaceCreated swallowed");
                }
            }

            @Override
            public void onSurfaceChanged(GL10 gl, int width, int height) {
                try {
                    renderer.onSurfaceChanged(gl, width, height);
                } catch (Throwable t) {
                    Timber.e(t, "SafeGLSurfaceView.onSurfaceChanged swallowed");
                }
            }

            @Override
            public void onDrawFrame(GL10 gl) {
                try {
                    renderer.onDrawFrame(gl);
                } catch (Throwable t) {
                    Timber.e(t, "SafeGLSurfaceView.onDrawFrame swallowed");
                }
            }
        });
    }
}
