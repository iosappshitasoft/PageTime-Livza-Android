package com.app.pagetime.zego.pkbattle.internal.sdk.components.express;

import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.view.TextureView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.constants.ZegoViewMode;
import im.zego.zegoexpress.entity.ZegoCanvas;

/**
 * Same role as Chobi {@code ZEGOVideoView} — TextureView host for local preview / publish / play.
 */
public class ZEGOVideoView extends TextureView {

    private static final String TAG = "ZEGOVideoView";

    private String userID;
    private String streamID;

    public ZEGOVideoView(@NonNull Context context) {
        super(context);
    }

    public ZEGOVideoView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ZEGOVideoView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ZEGOVideoView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getStreamID() {
        return streamID;
    }

    public void setStreamID(String streamID) {
        this.streamID = streamID;
    }

    /**
     * Chobi: ZEGOSDKManager.getInstance().expressService.startPreview(this, ASPECT_FILL)
     */
    public void startPreviewOnly() {
        try {
            ZEGOSDKManager.getInstance().expressService.startPreview(this, ZegoViewMode.ASPECT_FILL);
        } catch (Exception e) {
            Log.e(TAG, "startPreviewOnly via SDK failed, fallback engine: " + e.getMessage());
            ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
            if (engine == null) {
                return;
            }
            engine.enableCamera(true);
            ZegoCanvas canvas = new ZegoCanvas(this);
            canvas.viewMode = ZegoViewMode.ASPECT_FILL;
            engine.startPreview(canvas);
        }
    }

    public void stopPreviewOnly() {
        try {
            ZEGOSDKManager.getInstance().expressService.stopPreview();
        } catch (Exception e) {
            ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
            if (engine != null) {
                try {
                    engine.stopPreview();
                } catch (Exception ignored) {
                }
            }
        }
    }

    public void startPublishAudioVideo() {
        if (TextUtils.isEmpty(streamID)) {
            return;
        }
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine != null) {
            engine.startPublishingStream(streamID);
        }
    }

    public void stopPublishAudioVideo() {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine != null) {
            engine.stopPublishingStream();
        }
    }

    public void startPlayRemoteAudioVideo() {
        if (TextUtils.isEmpty(streamID)) {
            return;
        }
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null) {
            return;
        }
        ZegoCanvas canvas = new ZegoCanvas(this);
        canvas.viewMode = ZegoViewMode.ASPECT_FILL;
        engine.startPlayingStream(streamID, canvas);
        try {
            engine.mutePlayStreamAudio(streamID, false);
            engine.setAudioRouteToSpeaker(true);
        } catch (Exception ignored) {
        }
    }

    public void stopPlayRemoteAudioVideo() {
        if (TextUtils.isEmpty(streamID)) {
            return;
        }
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine != null) {
            engine.stopPlayingStream(streamID);
        }
    }

    public void mutePlayAudio(boolean mute) {
        if (TextUtils.isEmpty(streamID)) {
            return;
        }
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine != null) {
            engine.mutePlayStreamAudio(streamID, mute);
        }
    }
}
