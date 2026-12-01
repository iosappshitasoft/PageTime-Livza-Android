package com.app.pagetime.zego.pkbattle.internal.sdk;

import android.app.Application;
import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.app.pagetime.zego.ZegoTokenHelper;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.MergeCallBack;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.app.pagetime.zego.pkbattle.internal.sdk.express.ExpressService;
import com.app.pagetime.zego.pkbattle.internal.sdk.express.MyCustomCallback;
import com.app.pagetime.zego.pkbattle.internal.sdk.zim.ZIMService;

import org.json.JSONObject;

import im.zego.zegoexpress.callback.IZegoRoomLoginCallback;
import im.zego.zegoexpress.callback.IZegoRoomLogoutCallback;
import im.zego.zegoexpress.callback.IZegoUploadLogResultCallback;
import im.zego.zegoexpress.constants.ZegoScenario;
import im.zego.zim.callback.ZIMLogUploadedCallback;
import im.zego.zim.callback.ZIMLoggedInCallback;
import im.zego.zim.callback.ZIMRoomEnteredCallback;
import im.zego.zim.callback.ZIMRoomLeftCallback;
import im.zego.zim.entity.ZIMError;
import im.zego.zim.entity.ZIMRoomFullInfo;
import im.zego.zim.enums.ZIMErrorCode;
import timber.log.Timber;

/**
 * Full Chobi-parity ZEGOSDKManager (Express + ZIM login/room).
 * Beauty/Meishe effects are deferred — enableZEGOEffects is a no-op until effects module is ported.
 */
public class ZEGOSDKManager {

    private static final String TAG = "ZEGOSDKManager";
    public static final int ZIM_ALREADY_LOGGED_IN = 6000111;

    public ExpressService expressService = new ExpressService();
    public ZIMService zimService = new ZIMService();

    private Context context;
    private long appID;
    private String appSign;
    private boolean initialized;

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

    public void CustomCallback(MyCustomCallback callback) {
        expressService.CustomCallback(callback);
    }

    public void initSDK(Application application, long appID, String appSign, ZegoScenario scenario) {
        if (initialized) {
            return;
        }
        this.appID = appID;
        this.appSign = appSign != null ? appSign : "";
        this.context = application.getApplicationContext();
        expressService.initSDK(application, appID, this.appSign, scenario);
        zimService.initSDK(application, appID, this.appSign);
        initialized = true;
        Log.i(TAG, "initSDK done appID=" + appID);
    }

    /**
     * Chobi StartLiveFragment.signInZEGOSDK → connectUser (Express user + ZIM login with Token04).
     */
    public void connectUser(String userID, String userName, ZEGOSDKCallBack callback) {
        if (userID == null || userID.trim().isEmpty()) {
            if (callback != null) {
                callback.onResult(-1, "empty userId");
            }
            return;
        }
        expressService.connectUser(userID, userName);
        String token = "";
        try {
            token = ZegoTokenHelper.generateToken(userID);
        } catch (Exception e) {
            Log.e(TAG, "Token generate failed, trying empty token: " + e.getMessage());
        }
        zimService.connectUser(userID, userName, token, new ZIMLoggedInCallback() {
            @Override
            public void onLoggedIn(ZIMError errorInfo) {
                int code = -1;
                String message = "unknown";
                if (errorInfo == null) {
                    // ZIM unavailable — Express user is already bound; allow GoLive to continue
                    code = 0;
                    message = "express-only";
                } else if (errorInfo.code != null) {
                    code = errorInfo.code.value();
                    message = errorInfo.message;
                    if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                        code = 0;
                    }
                }
                Log.e(TAG, "connectUser result code=" + code + " msg=" + message);
                if (callback != null) {
                    callback.onResult(code, message);
                }
            }
        });
    }

    public void connectUser(String userID, String userName, String token, ZEGOSDKCallBack callback) {
        if (userID == null || userID.trim().isEmpty()) {
            if (callback != null) {
                callback.onResult(-1, "empty userId");
            }
            return;
        }
        expressService.connectUser(userID, userName);
        String loginToken = token;
        if (TextUtils.isEmpty(loginToken)) {
            try {
                loginToken = ZegoTokenHelper.generateToken(userID);
            } catch (Exception ignored) {
            }
        }
        zimService.connectUser(userID, userName, loginToken, errorInfo -> {
            int code = errorInfo != null && errorInfo.code != null ? errorInfo.code.value() : -1;
            String message = errorInfo != null ? errorInfo.message : "unknown";
            if (callback != null) {
                callback.onResult(code, message);
            }
        });
    }

    public void disconnectUser() {
        zimService.logoutRoom(null);
        expressService.logoutRoom(null);
        zimService.disconnectUser();
        expressService.disconnectUser();
    }

    /** Beauty/effects not ported yet — kept for Chobi API compatibility. */
    public void enableZEGOEffects(boolean enable) {
        Timber.w("enableZEGOEffects(%s) — effects module not ported yet", enable);
    }

    public void loginRoom(String roomID, ZegoScenario scenario, ZEGOSDKCallBack callback) {
        Timber.d("loginRoom() roomID=[%s] scenario=[%s]", roomID, scenario);
        zimService.loginRoom(roomID, new ZIMRoomEnteredCallback() {
            @Override
            public void onRoomEntered(ZIMRoomFullInfo roomInfo, ZIMError errorInfo) {
                if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                    expressService.setRoomScenario(scenario);
                    String token = buildExpressToken();
                    if (!TextUtils.isEmpty(token)) {
                        expressService.loginRoom(roomID, token, (errorCode, extendedData) -> {
                            if (callback != null) {
                                callback.onResult(errorCode, "express error:" + String.valueOf(extendedData));
                            }
                        });
                    } else {
                        expressService.loginRoom(roomID, (errorCode, extendedData) -> {
                            if (callback != null) {
                                callback.onResult(errorCode, "express error:" + String.valueOf(extendedData));
                            }
                        });
                    }
                } else if (callback != null) {
                    callback.onResult(errorInfo.code.value(), "zim error:" + errorInfo.message);
                }
            }
        });
    }

    private void loginRoom(String roomID, ZEGOSDKCallBack callback) {
        zimService.loginRoom(roomID, new ZIMRoomEnteredCallback() {
            @Override
            public void onRoomEntered(ZIMRoomFullInfo roomInfo, ZIMError errorInfo) {
                if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                    String token = buildExpressToken();
                    IZegoRoomLoginCallback expressCb = (errorCode, extendedData) -> {
                        if (callback != null) {
                            callback.onResult(errorCode, "express error:" + String.valueOf(extendedData));
                        }
                    };
                    if (!TextUtils.isEmpty(token)) {
                        expressService.loginRoom(roomID, token, expressCb);
                    } else {
                        expressService.loginRoom(roomID, expressCb);
                    }
                } else if (callback != null) {
                    callback.onResult(errorInfo.code.value(), "zim error:" + errorInfo.message);
                }
            }
        });
    }

    public void switchRoom(String fromRoomID, String toRoomID, ZEGOSDKCallBack callback) {
        logoutRoom((errorCode, message) -> loginRoom(toRoomID, callback));
    }

    public void loginRoom(String roomID, String token, ZegoScenario scenario, ZEGOSDKCallBack callback) {
        zimService.loginRoom(roomID, new ZIMRoomEnteredCallback() {
            @Override
            public void onRoomEntered(ZIMRoomFullInfo roomInfo, ZIMError errorInfo) {
                if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                    expressService.setRoomScenario(scenario);
                    expressService.loginRoom(roomID, token, (errorCode, extendedData) -> {
                        if (callback != null) {
                            callback.onResult(errorCode, "express error:" + String.valueOf(extendedData));
                        }
                    });
                } else if (callback != null) {
                    callback.onResult(errorInfo.code.value(), "zim error:" + errorInfo.message);
                }
            }
        });
    }

    public void logoutRoom(ZEGOSDKCallBack callBack) {
        Timber.d("logoutRoom()");
        MergeCallBack<Integer, ZIMError> mergeCallBack = new MergeCallBack<Integer, ZIMError>() {
            @Override
            public void onResult(Integer integer, ZIMError zimError) {
                int errorCode;
                String errorMessage = "";
                if (integer == 0) {
                    errorMessage = zimError != null ? zimError.message : "";
                    errorCode = zimError != null && zimError.code != null ? zimError.code.value() : 0;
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
                mergeCallBack.setResult1(errorCode);
            }
        });
        zimService.logoutRoom(new ZIMRoomLeftCallback() {
            @Override
            public void onRoomLeft(String roomID, ZIMError errorInfo) {
                mergeCallBack.setResult2(errorInfo);
            }
        });
    }

    public void logoutRoomWithRoomID(String roomID, ZEGOSDKCallBack callBack) {
        MergeCallBack<Integer, ZIMError> mergeCallBack = new MergeCallBack<Integer, ZIMError>() {
            @Override
            public void onResult(Integer integer, ZIMError zimError) {
                int errorCode;
                String errorMessage = "";
                if (integer == 0) {
                    errorMessage = zimError != null ? zimError.message : "";
                    errorCode = zimError != null && zimError.code != null ? zimError.code.value() : 0;
                } else {
                    errorCode = integer;
                }
                if (callBack != null) {
                    callBack.onResult(errorCode, errorMessage);
                }
            }
        };

        expressService.logoutWithRoomId(roomID, (errorCode, extendedData) -> mergeCallBack.setResult1(errorCode));
        zimService.logoutWithRoomId(roomID, (leftRoomID, errorInfo) -> mergeCallBack.setResult2(errorInfo));
    }

    public void uploadLog(ZEGOSDKCallBack callBack) {
        MergeCallBack<Integer, ZIMError> mergeCallBack = new MergeCallBack<Integer, ZIMError>() {
            @Override
            public void onResult(Integer integer, ZIMError zimError) {
                int errorCode;
                String errorMessage = "";
                if (integer == 0) {
                    errorMessage = zimError != null ? zimError.message : "";
                    errorCode = zimError != null && zimError.code != null ? zimError.code.value() : 0;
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

    public boolean isInitialized() {
        return initialized;
    }

    public long getAppID() {
        return appID;
    }

    private String buildExpressToken() {
        try {
            if (expressService.getCurrentUser() != null
                    && !TextUtils.isEmpty(expressService.getCurrentUser().userID)) {
                return ZegoTokenHelper.generateToken(expressService.getCurrentUser().userID);
            }
        } catch (Exception e) {
            Log.e(TAG, "buildExpressToken: " + e.getMessage());
        }
        return "";
    }
}
