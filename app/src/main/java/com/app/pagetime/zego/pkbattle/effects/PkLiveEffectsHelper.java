package com.app.pagetime.zego.pkbattle.effects;

import android.graphics.Color;
import android.graphics.SurfaceTexture;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.callback.IZegoCustomVideoProcessHandler;
import im.zego.zegoexpress.constants.ZegoProcessedDataUsageType;
import im.zego.zegoexpress.constants.ZegoPublishChannel;
import im.zego.zegoexpress.constants.ZegoVideoBufferType;
import im.zego.zegoexpress.entity.ZegoColorEnhancementParams;
import im.zego.zegoexpress.entity.ZegoCustomVideoProcessConfig;
import im.zego.zegoexpress.entity.ZegoEffectsBeautyParam;
import im.zego.zegoexpress.entity.ZegoVideoFrameParam;

/**
 * Host effects for local preview + published stream (viewers).
 * <p>
 * Custom video processing stays installed on the shared Zego engine with a
 * passthrough handler. Ending a live only clears the color filter — it does
 * NOT disable processing (that broke 2nd-live effects). GoLive keeps a black
 * preview only when processing is on with no handler; we always keep a handler.
 */
public class PkLiveEffectsHelper {

    private static final String TAG = "PkLiveEffects";

    /** Shared across live sessions so end→start new live keeps the process path alive. */
    private static final PkLivePublishColorFilter ENGINE_FILTER = new PkLivePublishColorFilter();
    private static final AtomicReference<PkLiveEffectModel> ENGINE_LAST_MODEL = new AtomicReference<>();
    private static volatile String engineSelectedId = PkLiveEffectModel.ID_NONE;
    private static volatile boolean enginePipelineOn;
    private static volatile boolean engineEnvStarted;
    private static final AtomicInteger frameLogCounter = new AtomicInteger();

    private static final IZegoCustomVideoProcessHandler ENGINE_HANDLER =
            new IZegoCustomVideoProcessHandler() {
                @Override
                public void onStart(ZegoPublishChannel channel) {
                    Log.e(TAG, "custom process onStart channel=" + channel);
                    ENGINE_FILTER.onGlStart();
                    PkLiveEffectModel model = ENGINE_LAST_MODEL.get();
                    if (model != null) {
                        ENGINE_FILTER.setEffect(model);
                    }
                }

                @Override
                public void onStop(ZegoPublishChannel channel) {
                    Log.e(TAG, "custom process onStop channel=" + channel);
                    ENGINE_FILTER.onGlStop();
                }

                @Override
                public void onCapturedUnprocessedRawData(ByteBuffer data, int[] dataLength,
                                                         ZegoVideoFrameParam param,
                                                         long referenceTimeMillisecond,
                                                         ZegoPublishChannel channel) {
                }

                @Override
                public void onCapturedUnprocessedTextureData(int textureID, int width, int height,
                                                             long referenceTimeMillisecond,
                                                             ZegoPublishChannel channel) {
                    ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
                    if (engine == null) {
                        return;
                    }
                    // Always send a frame (passthrough when filter off) — never drop or UI sticks black.
                    int outTex = ENGINE_FILTER.process(textureID, width, height);
                    if (outTex <= 0) {
                        outTex = textureID;
                    }
                    if (frameLogCounter.getAndIncrement() % 60 == 0) {
                        Log.e(TAG, "process frame in=" + textureID + " out=" + outTex
                                + " " + width + "x" + height
                                + " filterOn=" + ENGINE_FILTER.isFilterEnabled()
                                + " id=" + engineSelectedId);
                    }
                    ZegoPublishChannel ch = channel != null ? channel : ZegoPublishChannel.MAIN;
                    try {
                        engine.sendCustomVideoProcessedTextureData(
                                outTex, width, height, referenceTimeMillisecond,
                                ZegoProcessedDataUsageType.BOTH, ch);
                    } catch (Throwable t) {
                        try {
                            engine.sendCustomVideoProcessedTextureData(
                                    outTex, width, height, referenceTimeMillisecond);
                        } catch (Throwable t2) {
                            Log.w(TAG, "send processed texture failed: " + t2.getMessage());
                        }
                    }
                }

                @Override
                public SurfaceTexture getCustomVideoProcessInputSurfaceTexture(int width, int height,
                                                                               ZegoPublishChannel channel) {
                    return null;
                }
            };

    @Nullable
    private View hostVideoView;
    @Nullable
    private View overlayView;

    public void bindViews(@Nullable View hostVideoView, @Nullable View overlayView) {
        this.hostVideoView = hostVideoView;
        this.overlayView = overlayView;
    }

    public static List<PkLiveEffectModel> buildDefaultEffects() {
        List<PkLiveEffectModel> list = new ArrayList<>();
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_NONE, "Original", Color.parseColor("#5A5A5E"),
                Color.TRANSPARENT, 1f, 1f,
                0, 0, 0, 0, 0f, false));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_SOFT, "Soft", Color.parseColor("#E8D5C4"),
                Color.argb(55, 255, 230, 210), 0.9f, 1.05f,
                70, 35, 80, 20, 0.25f, true));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_WARM, "Warm", Color.parseColor("#E8913A"),
                Color.argb(90, 255, 140, 40), 1.1f, 1.05f,
                40, 85, 50, 30, 0.55f, true));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_COOL, "Cool", Color.parseColor("#4A90D9"),
                Color.argb(90, 50, 130, 220), 1.05f, 1.0f,
                85, 10, 40, 60, 0.55f, true));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_ROSY, "Rosy", Color.parseColor("#E85A8A"),
                Color.argb(95, 255, 70, 130), 1.1f, 1.05f,
                50, 100, 45, 25, 0.40f, true));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_VIVID, "Vivid", Color.parseColor("#2ECC71"),
                Color.argb(70, 40, 220, 120), 1.35f, 1.08f,
                55, 40, 30, 90, 1.0f, true));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_DARK, "Dark", Color.parseColor("#2C2C2E"),
                Color.argb(130, 0, 0, 0), 0.85f, 0.72f,
                20, 15, 40, 35, 0.20f, true));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_WHITE, "White", Color.parseColor("#FFFFFF"),
                Color.argb(120, 255, 255, 255), 0.7f, 1.25f,
                100, 20, 50, 40, 0.35f, true));
        list.add(new PkLiveEffectModel(
                PkLiveEffectModel.ID_BLACK, "Black", Color.parseColor("#000000"),
                Color.argb(150, 0, 0, 0), 0f, 0.85f,
                10, 0, 30, 50, 0.10f, true));
        return list;
    }

    public String getSelectedId() {
        return engineSelectedId;
    }

    public void ensureEffectsEnv() {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null || engineEnvStarted) {
            return;
        }
        try {
            engine.startEffectsEnv();
            engineEnvStarted = true;
            Log.e(TAG, "startEffectsEnv ok");
        } catch (Exception e) {
            Log.w(TAG, "startEffectsEnv: " + e.getMessage() + " — retry");
            try {
                engine.stopEffectsEnv();
            } catch (Exception ignored) {
            }
            try {
                engine.startEffectsEnv();
                engineEnvStarted = true;
                Log.e(TAG, "startEffectsEnv retry ok");
            } catch (Exception e2) {
                engineEnvStarted = false;
                Log.w(TAG, "startEffectsEnv retry failed: " + e2.getMessage());
            }
        }
    }

    public void ensurePublishFilterPipeline() {
        ensurePublishFilterPipeline(false);
    }

    public void ensurePublishFilterPipeline(boolean force) {
        installEnginePipeline(force);
    }

    /**
     * Install / keep shared process handler. Never leave processing ON without a handler.
     */
    public static void installEnginePipeline(boolean force) {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null) {
            Log.w(TAG, "installEnginePipeline: engine null");
            return;
        }
        if (enginePipelineOn && !force) {
            return;
        }
        try {
            engine.setCustomVideoProcessHandler(ENGINE_HANDLER);
            ZegoCustomVideoProcessConfig config = new ZegoCustomVideoProcessConfig();
            config.bufferType = ZegoVideoBufferType.GL_TEXTURE_2D;
            engine.enableCustomVideoProcessing(true, config, ZegoPublishChannel.MAIN);
            enginePipelineOn = true;
            Log.e(TAG, "engine pipeline ON force=" + force);
        } catch (Exception e) {
            enginePipelineOn = false;
            Log.e(TAG, "installEnginePipeline failed: " + e.getMessage(), e);
        }
    }

    /** Before preview/publish on each live — keep pipeline, do not tear it down. */
    public void armForNewSession() {
        ensureEffectsEnv();
        installEnginePipeline(true);
        Log.e(TAG, "armForNewSession pipeline=" + enginePipelineOn
                + " filterOn=" + ENGINE_FILTER.isFilterEnabled());
    }

    public boolean isPublishFilterEnabled() {
        return enginePipelineOn;
    }

    public void apply(@Nullable PkLiveEffectModel model) {
        if (model == null) {
            return;
        }
        engineSelectedId = model.getId();
        ENGINE_LAST_MODEL.set(model);
        ensureEffectsEnv();
        installEnginePipeline(true);
        ENGINE_FILTER.setEffect(model);
        applyZegoEffects(model);
        clearHostOnlyLook();
        Log.e(TAG, "apply effect=" + model.getId()
                + " publishPipeline=" + enginePipelineOn
                + " filterOn=" + ENGINE_FILTER.isFilterEnabled());
    }

    public void reapplySelected() {
        PkLiveEffectModel model = ENGINE_LAST_MODEL.get();
        if (model == null) {
            ensureEffectsEnv();
            installEnginePipeline(true);
            return;
        }
        apply(model);
    }

    private void clearHostOnlyLook() {
        if (overlayView != null) {
            overlayView.setBackgroundColor(Color.TRANSPARENT);
            overlayView.setVisibility(View.GONE);
        }
        if (hostVideoView != null) {
            try {
                hostVideoView.setLayerType(View.LAYER_TYPE_NONE, null);
                hostVideoView.invalidate();
            } catch (Exception ignored) {
            }
        }
    }

    private void applyZegoEffects(PkLiveEffectModel model) {
        ensureEffectsEnv();
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null) {
            return;
        }
        try {
            if (!model.isEffectsEnabled()) {
                engine.enableEffectsBeauty(false);
                ZegoColorEnhancementParams off = new ZegoColorEnhancementParams();
                off.intensity = 0f;
                off.skinToneProtectionLevel = 1f;
                off.lipColorProtectionLevel = 0f;
                engine.enableColorEnhancement(false, off, ZegoPublishChannel.MAIN);
                return;
            }

            engine.enableEffectsBeauty(true);
            ZegoEffectsBeautyParam beauty = new ZegoEffectsBeautyParam();
            beauty.whitenIntensity = clamp100(model.getWhiten());
            beauty.rosyIntensity = clamp100(model.getRosy());
            beauty.smoothIntensity = clamp100(model.getSmooth());
            beauty.sharpenIntensity = clamp100(model.getSharpen());
            engine.setEffectsBeautyParam(beauty);

            ZegoColorEnhancementParams color = new ZegoColorEnhancementParams();
            color.intensity = clamp01(model.getColorIntensity());
            color.skinToneProtectionLevel = 0.7f;
            color.lipColorProtectionLevel = 0.25f;
            engine.enableColorEnhancement(color.intensity > 0.01f, color, ZegoPublishChannel.MAIN);
        } catch (Exception e) {
            Log.w(TAG, "applyZegoEffects: " + e.getMessage());
        }
    }

    /**
     * End of one live: clear color filter to passthrough, keep process handler installed
     * so GoLive / next live camera is not black and 2nd-live effects still work.
     */
    public void release() {
        try {
            if (hostVideoView != null) {
                hostVideoView.setLayerType(View.LAYER_TYPE_NONE, null);
            }
            if (overlayView != null) {
                overlayView.setBackgroundColor(Color.TRANSPARENT);
                overlayView.setVisibility(View.GONE);
            }
        } catch (Exception ignored) {
        }
        clearEffectKeepPipeline();
    }

    /**
     * Clears active color/beauty effect but keeps the shared process pipeline
     * (passthrough frames). Use when ending live so 2nd-live effects still work.
     */
    public static void resetEngineVideoProcessing() {
        clearEffectKeepPipeline();
    }

    public static void clearEffectKeepPipeline() {
        ENGINE_FILTER.setEffect(null);
        ENGINE_LAST_MODEL.set(null);
        engineSelectedId = PkLiveEffectModel.ID_NONE;
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine != null) {
            try {
                engine.enableEffectsBeauty(false);
            } catch (Exception ignored) {
            }
            try {
                ZegoColorEnhancementParams off = new ZegoColorEnhancementParams();
                off.intensity = 0f;
                off.skinToneProtectionLevel = 1f;
                off.lipColorProtectionLevel = 0f;
                engine.enableColorEnhancement(false, off, ZegoPublishChannel.MAIN);
            } catch (Exception ignored) {
            }
        }
        // Re-bind passthrough handler — never leave processing without a callback.
        installEnginePipeline(true);
        Log.e(TAG, "clearEffectKeepPipeline (passthrough) pipeline=" + enginePipelineOn);
    }

    /**
     * Fully turn OFF custom video processing (Go Live preview only).
     * Required so {@code setVideoMirrorMode} works; process path ignores mirror.
     */
    public static void disableEngineVideoProcessingFully() {
        ENGINE_FILTER.setEffect(null);
        ENGINE_LAST_MODEL.set(null);
        engineSelectedId = PkLiveEffectModel.ID_NONE;
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null) {
            enginePipelineOn = false;
            return;
        }
        try {
            engine.enableEffectsBeauty(false);
        } catch (Exception ignored) {
        }
        try {
            ZegoColorEnhancementParams off = new ZegoColorEnhancementParams();
            off.intensity = 0f;
            off.skinToneProtectionLevel = 1f;
            off.lipColorProtectionLevel = 0f;
            engine.enableColorEnhancement(false, off, ZegoPublishChannel.MAIN);
        } catch (Exception ignored) {
        }
        try {
            ZegoCustomVideoProcessConfig config = new ZegoCustomVideoProcessConfig();
            config.bufferType = ZegoVideoBufferType.GL_TEXTURE_2D;
            engine.enableCustomVideoProcessing(false, config, ZegoPublishChannel.MAIN);
        } catch (Exception e) {
            Log.w(TAG, "disableEngineVideoProcessingFully process: " + e.getMessage());
        }
        try {
            engine.setCustomVideoProcessHandler(null);
        } catch (Exception ignored) {
        }
        try {
            ENGINE_FILTER.onGlStop();
        } catch (Exception ignored) {
        }
        enginePipelineOn = false;
        engineEnvStarted = false;
        Log.e(TAG, "disableEngineVideoProcessingFully done");
    }

    private static int clamp100(int v) {
        return Math.max(0, Math.min(100, v));
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
