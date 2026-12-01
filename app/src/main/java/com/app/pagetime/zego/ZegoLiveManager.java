package com.app.pagetime.zego;

import android.app.Application;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.TextureView;

import androidx.annotation.Nullable;

import com.app.pagetime.model.GetSet;
import com.app.pagetime.utils.Constants;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.callback.IZegoEventHandler;
import im.zego.zegoexpress.callback.IZegoPublisherTakeSnapshotCallback;
import im.zego.zegoexpress.constants.ZegoPlayerState;
import im.zego.zegoexpress.constants.ZegoPublisherState;
import im.zego.zegoexpress.constants.ZegoRoomStateChangedReason;
import im.zego.zegoexpress.constants.ZegoScenario;
import im.zego.zegoexpress.constants.ZegoStreamResourceMode;
import im.zego.zegoexpress.constants.ZegoUpdateType;
import im.zego.zegoexpress.constants.ZegoViewMode;
import im.zego.zegoexpress.entity.ZegoCanvas;
import im.zego.zegoexpress.entity.ZegoEngineConfig;
import im.zego.zegoexpress.entity.ZegoEngineProfile;
import im.zego.zegoexpress.entity.ZegoPlayerConfig;
import im.zego.zegoexpress.entity.ZegoRoomConfig;
import im.zego.zegoexpress.entity.ZegoStream;
import im.zego.zegoexpress.entity.ZegoUser;

/**
 * ZEGOCLOUD Express wrapper for one-to-many live broadcast.
 */
public final class ZegoLiveManager {

    private static final String TAG = "ZegoLiveManager";

    public interface LiveCallback {
        void onPublishStarted(String streamId);

        void onPublishStopped(String streamId);

        void onPlayStarted(String streamId);

        void onPlayEnded(String streamId);

        void onError(int errorCode, String message);
    }

    public interface SnapshotCallback {
        void onSnapshot(@Nullable Bitmap bitmap);
    }

    private static volatile boolean engineCreated;
    private static final ZegoLiveManager INSTANCE = new ZegoLiveManager();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private String currentRoomId;
    private String currentStreamId;
    private boolean publishing;
    private boolean playing;
    private boolean frontCamera = true;
    private LiveCallback callback;

    private ZegoLiveManager() {
    }

    public static ZegoLiveManager getInstance() {
        return INSTANCE;
    }

    public static synchronized void ensureEngine(Application application) {
        if (engineCreated && ZegoExpressEngine.getEngine() != null) {
            return;
        }
        if (!Constants.isZegoLiveEnabled()) {
            throw new IllegalStateException("ZEGOCLOUD credentials are not configured");
        }

        ZegoEngineConfig engineConfig = new ZegoEngineConfig();
        if (engineConfig.advancedConfig == null) {
            engineConfig.advancedConfig = new HashMap<>();
        }
        if (!TextUtils.isEmpty(Constants.ZEGOCLOUD_SERVERURL)) {
            engineConfig.advancedConfig.put("custom_server", Constants.ZEGOCLOUD_SERVERURL);
        }
        ZegoExpressEngine.setEngineConfig(engineConfig);

        ZegoEngineProfile profile = new ZegoEngineProfile();
        profile.appID = Constants.ZEGOCLOUD_APP_ID;
        profile.application = application;
        profile.scenario = ZegoScenario.BROADCAST;
        ZegoExpressEngine.createEngine(profile, null);
        engineCreated = true;
        Log.i(TAG, "ZEGOCLOUD engine created, version=" + ZegoExpressEngine.getVersion());
    }

    public boolean isPublishing() {
        return publishing;
    }

    public boolean isPlaying() {
        return playing;
    }

    public boolean isStreaming() {
        return publishing || playing;
    }

    /**
     * Camera preview only (StartLive / GoLive setup screen) — no room login or publish.
     */
    public void startPreviewOnly(Application application, TextureView previewView, boolean useFrontCamera) {
        ensureEngine(application);
        frontCamera = useFrontCamera;
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null) {
            notifyError(-1, "ZEGOCLOUD engine is not ready");
            return;
        }
        engine.useFrontCamera(frontCamera);
        engine.enableCamera(true);
        ZegoCanvas canvas = new ZegoCanvas(previewView);
        canvas.viewMode = ZegoViewMode.ASPECT_FILL;
        engine.startPreview(canvas);
    }

    public void stopPreviewOnly() {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine != null) {
            try {
                engine.stopPreview();
            } catch (Exception e) {
                Log.e(TAG, "stopPreviewOnly: " + e.getMessage());
            }
        }
    }

    public void startPublishing(Application application, TextureView previewView,
                                String streamName, boolean useFrontCamera, LiveCallback liveCallback) {
        this.callback = liveCallback;
        this.frontCamera = useFrontCamera;
        ensureEngine(application);
        stopInternal(false);

        final String streamId = sanitizeId(streamName, 256);
        final String userId = sanitizeId(GetSet.getUserId(), 64);
        if (TextUtils.isEmpty(streamId) || TextUtils.isEmpty(userId)) {
            notifyError(-1, "Missing stream or user id");
            return;
        }
        currentStreamId = streamId;
        currentRoomId = streamId;

        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        engine.setEventHandler(createHandler());
        engine.useFrontCamera(frontCamera);

        loginRoom(userId, () -> {
            ZegoCanvas canvas = new ZegoCanvas(previewView);
            canvas.viewMode = ZegoViewMode.ASPECT_FILL;
            engine.startPreview(canvas);
            engine.startPublishingStream(streamId);
        });
    }

    public void startPlaying(Application application, TextureView playView,
                             String streamName, LiveCallback liveCallback) {
        this.callback = liveCallback;
        ensureEngine(application);
        stopInternal(false);

        final String streamId = sanitizeId(streamName, 256);
        final String userId = sanitizeId(GetSet.getUserId(), 64);
        if (TextUtils.isEmpty(streamId) || TextUtils.isEmpty(userId)) {
            notifyError(-1, "Missing stream or user id");
            return;
        }
        currentStreamId = streamId;
        currentRoomId = streamId;

        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        engine.setEventHandler(createHandler());

        loginRoom(userId, () -> {
            ZegoCanvas canvas = new ZegoCanvas(playView);
            canvas.viewMode = ZegoViewMode.ASPECT_FILL;
            ZegoPlayerConfig config = new ZegoPlayerConfig();
            config.resourceMode = ZegoStreamResourceMode.DEFAULT;
            engine.startPlayingStream(streamId, canvas, config);
        });
    }

    public void switchCamera() {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null || !publishing) {
            return;
        }
        frontCamera = !frontCamera;
        engine.useFrontCamera(frontCamera);
    }

    public void takePublishSnapshot(SnapshotCallback snapshotCallback) {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null || snapshotCallback == null) {
            if (snapshotCallback != null) {
                snapshotCallback.onSnapshot(null);
            }
            return;
        }
        engine.takePublishStreamSnapshot(new IZegoPublisherTakeSnapshotCallback() {
            @Override
            public void onPublisherTakeSnapshotResult(int errorCode, Bitmap image) {
                snapshotCallback.onSnapshot(errorCode == 0 ? image : null);
            }
        });
    }

    public void stop() {
        stopInternal(true);
    }

    private void stopInternal(boolean clearCallback) {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine != null) {
            try {
                if (publishing) {
                    engine.stopPublishingStream();
                    engine.stopPreview();
                }
                if (playing && !TextUtils.isEmpty(currentStreamId)) {
                    engine.stopPlayingStream(currentStreamId);
                }
                if (!TextUtils.isEmpty(currentRoomId)) {
                    engine.logoutRoom(currentRoomId);
                }
                engine.setEventHandler(null);
            } catch (Exception e) {
                Log.e(TAG, "stopInternal: " + e.getMessage());
            }
        }
        publishing = false;
        playing = false;
        currentRoomId = null;
        currentStreamId = null;
        if (clearCallback) {
            callback = null;
        }
    }

    private void loginRoom(String userId, Runnable onSuccess) {
        ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
        if (engine == null) {
            notifyError(-1, "ZEGOCLOUD engine is not ready");
            return;
        }
        String token;
        try {
            token = ZegoTokenHelper.generateToken(userId);
        } catch (Exception e) {
            Log.e(TAG, "loginRoom token: " + e.getMessage());
            notifyError(-1, "Failed to generate live token");
            return;
        }

        ZegoUser user = new ZegoUser(userId, safeUserName());
        ZegoRoomConfig config = new ZegoRoomConfig();
        config.token = token;
        config.isUserStatusNotify = true;
        engine.loginRoom(currentRoomId, user, config, (errorCode, extendedData) -> {
            if (errorCode == 0) {
                onSuccess.run();
            } else {
                Log.e(TAG, "loginRoom failed: " + errorCode);
                notifyError(errorCode, "Live room login failed");
            }
        });
    }

    private IZegoEventHandler createHandler() {
        return new IZegoEventHandler() {
            @Override
            public void onRoomStateChanged(String roomID, ZegoRoomStateChangedReason reason,
                                           int errorCode, JSONObject extendedData) {
                Log.d(TAG, "onRoomStateChanged room=" + roomID + " reason=" + reason + " code=" + errorCode);
                if (reason == ZegoRoomStateChangedReason.LOGIN_FAILED
                        || reason == ZegoRoomStateChangedReason.RECONNECT_FAILED) {
                    notifyError(errorCode, "Live connection failed");
                } else if (reason == ZegoRoomStateChangedReason.KICK_OUT) {
                    notifyError(errorCode, "Removed from live room");
                }
            }

            @Override
            public void onPublisherStateUpdate(String streamID, ZegoPublisherState state,
                                               int errorCode, JSONObject extendedData) {
                Log.d(TAG, "onPublisherStateUpdate stream=" + streamID + " state=" + state + " code=" + errorCode);
                if (state == ZegoPublisherState.PUBLISHING && errorCode == 0) {
                    publishing = true;
                    notifyOnMain(() -> {
                        if (callback != null) {
                            callback.onPublishStarted(streamID);
                        }
                    });
                } else if (state == ZegoPublisherState.NO_PUBLISH) {
                    publishing = false;
                    if (errorCode != 0) {
                        notifyError(errorCode, "Live publish failed");
                    } else {
                        notifyOnMain(() -> {
                            if (callback != null) {
                                callback.onPublishStopped(streamID);
                            }
                        });
                    }
                }
            }

            @Override
            public void onPlayerStateUpdate(String streamID, ZegoPlayerState state,
                                            int errorCode, JSONObject extendedData) {
                Log.d(TAG, "onPlayerStateUpdate stream=" + streamID + " state=" + state + " code=" + errorCode);
                if (state == ZegoPlayerState.PLAYING && errorCode == 0) {
                    playing = true;
                    notifyOnMain(() -> {
                        if (callback != null) {
                            callback.onPlayStarted(streamID);
                        }
                    });
                } else if (state == ZegoPlayerState.NO_PLAY) {
                    playing = false;
                    notifyOnMain(() -> {
                        if (callback != null) {
                            callback.onPlayEnded(streamID);
                        }
                    });
                }
            }

            @Override
            public void onRoomStreamUpdate(String roomID, ZegoUpdateType updateType,
                                           ArrayList<ZegoStream> streamList, JSONObject extendedData) {
                if (updateType == ZegoUpdateType.DELETE && streamList != null) {
                    notifyOnMain(() -> {
                        if (callback == null) {
                            return;
                        }
                        for (ZegoStream stream : streamList) {
                            callback.onPlayEnded(stream.streamID);
                        }
                    });
                }
            }
        };
    }

    private void notifyError(int errorCode, String message) {
        notifyOnMain(() -> {
            if (callback != null) {
                callback.onError(errorCode, message);
            }
        });
    }

    private void notifyOnMain(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            mainHandler.post(runnable);
        }
    }

    private static String safeUserName() {
        String name = GetSet.getName();
        if (TextUtils.isEmpty(name)) {
            name = GetSet.getUserId();
        }
        if (TextUtils.isEmpty(name)) {
            return "user";
        }
        return name.length() > 64 ? name.substring(0, 64) : name;
    }

    static String sanitizeId(String value, int maxLength) {
        if (TextUtils.isEmpty(value)) {
            return "";
        }
        String sanitized = value.replaceAll("[^A-Za-z0-9_\\-]", "_");
        if (sanitized.length() > maxLength) {
            sanitized = sanitized.substring(0, maxLength);
        }
        return sanitized;
    }
}
