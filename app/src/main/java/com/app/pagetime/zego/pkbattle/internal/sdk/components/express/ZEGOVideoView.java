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
        if (isAvailable()) {
            executeStartPreview();
        } else {
            setSurfaceTextureListener(new SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(@NonNull android.graphics.SurfaceTexture surface, int width, int height) {
                    executeStartPreview();
                }

                @Override
                public void onSurfaceTextureSizeChanged(@NonNull android.graphics.SurfaceTexture surface, int width, int height) {}

                @Override
                public boolean onSurfaceTextureDestroyed(@NonNull android.graphics.SurfaceTexture surface) {
                    stopPreviewOnly();
                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(@NonNull android.graphics.SurfaceTexture surface) {}
            });
        }
    }

    private void executeStartPreview() {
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
        if (isAvailable()) {
            executeStartPlayingStream();
        } else {
            setSurfaceTextureListener(new SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(@NonNull android.graphics.SurfaceTexture surface, int width, int height) {
                    executeStartPlayingStream();
                }

                @Override
                public void onSurfaceTextureSizeChanged(@NonNull android.graphics.SurfaceTexture surface, int width, int height) {}

                @Override
                public boolean onSurfaceTextureDestroyed(@NonNull android.graphics.SurfaceTexture surface) {
                    stopPlayRemoteAudioVideo();
                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(@NonNull android.graphics.SurfaceTexture surface) {}
            });
        }
    }

    private void executeStartPlayingStream() {
        if (TextUtils.isEmpty(streamID)) {
            return;
        }
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null) {
            return;
        }
        ZegoCanvas canvas = new ZegoCanvas(this);
        canvas.viewMode = ZegoViewMode.ASPECT_FILL;

        String currentRoomId = ZEGOSDKManager.getInstance().expressService.getCurrentRoomID();
        String parsedRoomId = extractRoomIdFromStreamId(streamID, userID);
        if (TextUtils.isEmpty(parsedRoomId)) {
            parsedRoomId = currentRoomId;
        }

        if (!TextUtils.isEmpty(parsedRoomId)) {
            im.zego.zegoexpress.entity.ZegoPlayerConfig config = new im.zego.zegoexpress.entity.ZegoPlayerConfig();
            config.roomID = parsedRoomId;
            Log.e(TAG, "executeStartPlayingStream with roomID=" + parsedRoomId + " streamID=" + streamID);
            engine.startPlayingStream(streamID, canvas, config);
        } else {
            Log.e(TAG, "executeStartPlayingStream fallback streamID=" + streamID);
            engine.startPlayingStream(streamID, canvas);
        }

        try {
            engine.mutePlayStreamAudio(streamID, false);
            engine.setAudioRouteToSpeaker(true);
        } catch (Exception ignored) {
        }
    }

    public static String extractRoomIdFromStreamId(String streamID, String userID) {
        if (TextUtils.isEmpty(streamID)) {
            return "";
        }
        if (!TextUtils.isEmpty(userID) && streamID.contains("_" + userID + "_")) {
            int index = streamID.indexOf("_" + userID + "_");
            if (index > 0) {
                return streamID.substring(0, index);
            }
        }
        if (streamID.contains("_main_")) {
            int index = streamID.indexOf("_main_");
            String prefix = streamID.substring(0, index);
            int lastUnderscore = prefix.lastIndexOf("_");
            if (lastUnderscore > 0) {
                return prefix.substring(0, lastUnderscore);
            }
            return prefix;
        }
        return "";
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
