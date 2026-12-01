package com.cashgate.chobi.Zego.pkbattle.internal.sdk;

import android.app.Application;
import android.content.Context;

import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.MergeCallBack;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.effect.FaceDetectionCallback;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.effect.ZegoEffectsService;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.effect.net.IGetLicenseCallback;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.effect.net.License;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.ExpressService;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.MyCustomCallback;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.ZIMService;
import com.cashgate.chobi.meishe.MeisheEffectsHelper;

import org.json.JSONObject;

import im.zego.effects.entity.ZegoEffectsVideoFrameParam;
import im.zego.effects.enums.ZegoEffectsVideoFrameFormat;
import im.zego.zegoexpress.callback.IZegoCustomVideoProcessHandler;
import im.zego.zegoexpress.callback.IZegoRoomLoginCallback;
import im.zego.zegoexpress.callback.IZegoRoomLogoutCallback;
import im.zego.zegoexpress.callback.IZegoUploadLogResultCallback;
import im.zego.zegoexpress.constants.ZegoPublishChannel;
import im.zego.zegoexpress.constants.ZegoScenario;
import im.zego.zegoexpress.constants.ZegoVideoBufferType;
import im.zego.zegoexpress.entity.ZegoCustomVideoProcessConfig;
import im.zego.zegoexpress.entity.ZegoVideoConfig;
import im.zego.zim.callback.ZIMLogUploadedCallback;
import im.zego.zim.callback.ZIMLoggedInCallback;
import im.zego.zim.callback.ZIMRoomEnteredCallback;
import im.zego.zim.callback.ZIMRoomLeftCallback;
import im.zego.zim.entity.ZIMError;
import im.zego.zim.entity.ZIMRoomFullInfo;
import im.zego.zim.enums.ZIMErrorCode;
import timber.log.Timber;

public class ZEGOSDKManager {

    public ExpressService expressService = new ExpressService();
    public ZIMService zimService = new ZIMService();
    private Context context;
    private long appID;
    private String appSign;
    public ZegoEffectsService effectsService = new ZegoEffectsService();
    private static final class Holder {

        private static final ZEGOSDKManager INSTANCE = new ZEGOSDKManager();
    }

    private ZEGOSDKManager() {

    }

    public static ZEGOSDKManager getInstance() {
        return Holder.INSTANCE;
    }

    public void initSDK(Application application, long appID, String appSign) {
        initSDK(application, appID, appSign, ZegoScenario.DEFAULT);
    }



    public void CustomCallback(MyCustomCallback callback){
        expressService.CustomCallback(callback);
    }

    public void initSDK(Application application, long appID, String appSign, ZegoScenario scenario) {
        expressService.initSDK(application, appID, appSign, scenario);
        zimService.initSDK(application, appID, appSign);
        context = application.getApplicationContext();
        // ⭐ Initialize Meishe here
        MeisheEffectsHelper.getInstance().setupMeishe(context);
        this.appID = appID;
        this.appSign = appSign;
    }

    public void connectUser(String userID, String userName, ZEGOSDKCallBack callback) {
        //Aug4 crash fixes
        if(userID != null && !userID.trim().isEmpty()) {
            expressService.connectUser(userID, userName);
            zimService.connectUser(userID, userName, new ZIMLoggedInCallback() {
                @Override
                public void onLoggedIn(ZIMError errorInfo) {
                    if (callback != null) {
                        callback.onResult(errorInfo.code.value(), errorInfo.message);
                    }
                }
            });
        }
    }

    public void connectUser(String userID, String userName, String token, ZEGOSDKCallBack callback) {
        expressService.connectUser(userID, userName);
        zimService.connectUser(userID, userName, token, new ZIMLoggedInCallback() {
            @Override
            public void onLoggedIn(ZIMError errorInfo) {
                if (callback != null) {
                    callback.onResult(errorInfo.code.value(), errorInfo.message);
                }
            }
        });
    }

    public void disconnectUser() {
        zimService.logoutRoom(null);
        expressService.logoutRoom(null);
        zimService.disconnectUser();
        expressService.disconnectUser();

    }

    public void enableZEGOEffects(boolean enable) {
        if (enable) {
            effectsService.init(context, appID, appSign, new IGetLicenseCallback() {
                @Override
                public void onGetLicense(int code, String message, License license) {
                    if (code == 0) {
                        registerChainedCustomVideoHandler();
                    } else {
                        Timber.w("Zego Effects license failed (%s) — using Meishe-only video handler", message);
                        registerMeisheOnlyVideoHandler();
                    }
                }
            });
        } else {
            registerMeisheOnlyVideoHandler();
        }
    }

    /*public void setFaceDetection(FaceDetectionCallback faceDetectionCallback){
        Timber.e("setFaceDetection() called");
        effectsService.getEffectSDK().enableFaceDetection(true);
        effectsService.setFaceDetectionCallback(faceDetectionCallback);

    }*/

    /**
     * Zego Effects (beauty) first, then Meishe AR makeup / filters on the same GL texture.
     * Required because {@link #setCustomVideoProcessHandler} only supports one handler — Meishe
     * was previously overwritten when the Zego license callback ran after the live screen opened.
     */
    public void registerChainedCustomVideoHandler() {
        if (expressService == null) {
            return;
        }
        ZegoCustomVideoProcessConfig config = new ZegoCustomVideoProcessConfig();
        config.bufferType = ZegoVideoBufferType.GL_TEXTURE_2D;
        expressService.enableCustomVideoProcessing(true, config, ZegoPublishChannel.MAIN);
        expressService.setCustomVideoProcessHandler(new IZegoCustomVideoProcessHandler() {
            @Override
            public void onStart(ZegoPublishChannel channel) {
                try {
                    effectsService.uninitEnv();
                    ZegoVideoConfig videoConfig = expressService.getVideoConfig();
                    if (videoConfig != null) {
                        effectsService.initEnv(videoConfig.captureWidth, videoConfig.captureHeight);
                    }
                    // Same GL thread as custom video — warm Meishe EffectRenderCore before first makeup tap.
                    MeisheEffectsHelper.getInstance().warmupEffectRenderCoreOnGlThread();
                    // Also warm the AR Scene face path during live preview (no user effect selected yet).
                    MeisheEffectsHelper.getInstance().requestLivePreviewArSceneRenderWarmup(1200);
                } catch (Exception e) {
                    Timber.e(e, "ZegoEffects onStart");
                }
            }

            @Override
            public void onStop(ZegoPublishChannel channel) {
                try {
                    effectsService.uninitEnv();
                } catch (Exception ignored) {
                }
            }

            @Override
            public void onCapturedUnprocessedTextureData(int textureID, int width, int height,
                                                           long referenceTimeMillisecond, ZegoPublishChannel channel) {
                int tex = textureID;
                try {
                    ZegoEffectsVideoFrameParam effectsVideoFrameParam = new ZegoEffectsVideoFrameParam();
                    effectsVideoFrameParam.format = ZegoEffectsVideoFrameFormat.RGBA32;
                    effectsVideoFrameParam.width = width;
                    effectsVideoFrameParam.height = height;
                    int processedTextureID = effectsService.processTexture(textureID, effectsVideoFrameParam);
                    if (processedTextureID > 0) {
                        tex = processedTextureID;
                    }
                } catch (Throwable t) {
                    Timber.w(t, "ZegoEffects processTexture — pass-through to Meishe");
                }
                MeisheEffectsHelper.getInstance().processZegoCameraFrame(
                        tex, width, height, referenceTimeMillisecond, channel);
            }
        });
        Timber.d("registerChainedCustomVideoHandler: ZegoEffects → Meishe");
    }

    /** Meishe only (no Zego Effects pass). Used when beauty license fails or effects disabled. */
    public void registerMeisheOnlyVideoHandler() {
        if (expressService == null) {
            return;
        }
        ZegoCustomVideoProcessConfig config = new ZegoCustomVideoProcessConfig();
        config.bufferType = ZegoVideoBufferType.GL_TEXTURE_2D;
        expressService.enableCustomVideoProcessing(true, config, ZegoPublishChannel.MAIN);
        expressService.setCustomVideoProcessHandler(MeisheEffectsHelper.getInstance());
        Timber.d("registerMeisheOnlyVideoHandler");
    }

    public void loginRoom(String roomID, ZegoScenario scenario, ZEGOSDKCallBack callback) {
        Timber.d(
            "loginRoom() called with: roomID = [" + roomID + "], scenario = [" + scenario + "], callback = [" + callback
                + "]");
        zimService.loginRoom(roomID, new ZIMRoomEnteredCallback() {
            @Override
            public void onRoomEntered(ZIMRoomFullInfo roomInfo, ZIMError errorInfo) {
                if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                    expressService.setRoomScenario(scenario);
                    expressService.loginRoom(roomID, new IZegoRoomLoginCallback() {
                        @Override
                        public void onRoomLoginResult(int errorCode, JSONObject extendedData) {
                            if (callback != null) {
                                callback.onResult(errorCode, "express error:" + extendedData.toString());
                            }
                        }
                    });
                } else {
                    if (callback != null) {
                        callback.onResult(errorInfo.code.value(), "zim error:" + errorInfo.message);
                    }
                }
            }
        });
    }

    private void loginRoom(String roomID, ZEGOSDKCallBack callback) {
        zimService.loginRoom(roomID, new ZIMRoomEnteredCallback() {
            @Override
            public void onRoomEntered(ZIMRoomFullInfo roomInfo, ZIMError errorInfo) {
                if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                    expressService.loginRoom(roomID, new IZegoRoomLoginCallback() {
                        @Override
                        public void onRoomLoginResult(int errorCode, JSONObject extendedData) {
                            if (callback != null) {
                                callback.onResult(errorCode, "express error:" + extendedData.toString());
                            }
                        }
                    });
                } else {
                    if (callback != null) {
                        callback.onResult(errorInfo.code.value(), "zim error:" + errorInfo.message);
                    }
                }
            }
        });
    }

    public void switchRoom(String fromRoomID, String toRoomID, ZEGOSDKCallBack callback) {
        logoutRoom(new ZEGOSDKCallBack() {
            @Override
            public void onResult(int errorCode, String message) {
                loginRoom(toRoomID, callback);
            }
        });
    }

    public void loginRoom(String roomID, String token, ZegoScenario scenario, ZEGOSDKCallBack callback) {
        zimService.loginRoom(roomID, new ZIMRoomEnteredCallback() {
            @Override
            public void onRoomEntered(ZIMRoomFullInfo roomInfo, ZIMError errorInfo) {
                if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                    expressService.setRoomScenario(scenario);
                    expressService.loginRoom(roomID, token, new IZegoRoomLoginCallback() {
                        @Override
                        public void onRoomLoginResult(int errorCode, JSONObject extendedData) {
                            if (callback != null) {
                                callback.onResult(errorCode, "express error:" + extendedData.toString());
                            }
                        }
                    });
                } else {
                    if (callback != null) {
                        callback.onResult(errorInfo.code.value(), "zim error:" + errorInfo.message);
                    }
                }
            }
        });
    }

    public void logoutRoom(ZEGOSDKCallBack callBack) {
        Timber.d("logoutRoom() called with: callBack = [" + callBack + "]");
        MergeCallBack<Integer, ZIMError> mergeCallBack = new MergeCallBack<Integer, ZIMError>() {
            @Override
            public void onResult(Integer integer, ZIMError zimError) {
                int errorCode;
                String errorMessage = "";
                if (integer == 0) {
                    errorMessage = zimError.message;
                    errorCode = zimError.code.value();
                } else {
                    errorCode = integer;
                }
                if (callBack != null) {
                    callBack.onResult(errorCode, errorMessage);
                }
            }
        };

        expressService.logoutRoom(new IZegoRoomLogoutCallback() {
            @Override
            public void onRoomLogoutResult(int errorCode, JSONObject extendedData) {
                Timber.d(
                    "onRoomLogoutResult() called with: errorCode = [" + errorCode + "], extendedData = [" + extendedData
                        + "]");
                mergeCallBack.setResult1(errorCode);
            }
        });
        zimService.logoutRoom(new ZIMRoomLeftCallback() {
            @Override
            public void onRoomLeft(String roomID, ZIMError errorInfo) {
                Timber.d("onRoomLeft() called with: roomID = [" + roomID + "], errorInfo = [" + errorInfo + "]");
                mergeCallBack.setResult2(errorInfo);
            }
        });
    }


    public void logoutRoomWithRoomID(String roomID,ZEGOSDKCallBack callBack) {
        Timber.d("logoutRoom() called with: callBack = ["+roomID+"  Callback " + callBack + "]");
        MergeCallBack<Integer, ZIMError> mergeCallBack = new MergeCallBack<Integer, ZIMError>() {
            @Override
            public void onResult(Integer integer, ZIMError zimError) {
                int errorCode;
                String errorMessage = "";
                if (integer == 0) {
                    errorMessage = zimError.message;
                    errorCode = zimError.code.value();
                } else {
                    errorCode = integer;
                }
                if (callBack != null) {
                    callBack.onResult(errorCode, errorMessage);
                }
            }
        };

        expressService.logoutWithRoomId(roomID,new IZegoRoomLogoutCallback() {
            @Override
            public void onRoomLogoutResult(int errorCode, JSONObject extendedData) {
                Timber.d(
                        "onRoomLogoutResult() called with: errorCode = [" + errorCode + "], extendedData = [" + extendedData
                                + "]");
                mergeCallBack.setResult1(errorCode);
            }
        });
        zimService.logoutWithRoomId(roomID,new ZIMRoomLeftCallback() {
            @Override
            public void onRoomLeft(String roomID, ZIMError errorInfo) {
                Timber.d("onRoomLeft() called with: roomID = [" + roomID + "], errorInfo = [" + errorInfo + "]");
                mergeCallBack.setResult2(errorInfo);
            }
        });
    }


    public void uploadLog(ZEGOSDKCallBack callBack) {

        MergeCallBack<Integer, ZIMError> mergeCallBack = new MergeCallBack<Integer, ZIMError>() {
            @Override
            public void onResult(Integer integer, ZIMError zimError) {
                int errorCode;
                String errorMessage = "";
                if (integer == 0) {
                    errorMessage = zimError.message;
                    errorCode = zimError.code.value();
                } else {
                    errorCode = integer;
                }
                if (callBack != null) {
                    callBack.onResult(errorCode, errorMessage);
                }
            }
        };
        expressService.uploadLog(new IZegoUploadLogResultCallback() {

            @Override
            public void onUploadLogResult(int errorCode) {
                mergeCallBack.setResult1(errorCode);
            }
        });

        zimService.uploadLog(new ZIMLogUploadedCallback() {

            @Override
            public void onLogUploaded(ZIMError errorInfo) {
                mergeCallBack.setResult2(errorInfo);
            }
        });
    }
}
