package com.app.pagetime.pagetime;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.os.Handler;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.camera.camera2.Camera2Config;
import androidx.camera.core.CameraXConfig;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.preference.PreferenceManager;

import com.app.pagetime.R;
import com.app.pagetime.BuildConfig;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.CallNotificationService;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.MyJobIntentService;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.StorageUtils;
import com.app.pagetime.helper.ThemeHelper;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.randou.RandouCallActivity;
import com.app.pagetime.randou.RandouWebSocket;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.EdgeToEdgeHelper;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.SharedPref;
import com.app.pagetime.zego.ZegoLiveManager;
import com.app.pagetime.zego.pkbattle.ZEGOSDKKeyCenter;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.signature.ObjectKey;
import com.danikula.videocache.HttpProxyCacheServer;
import com.facebook.stetho.Stetho;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Locale;

import static com.app.pagetime.pagetime.VideoCallActivity.isInCall;


public class App extends android.app.Application implements LifecycleObserver, CameraXConfig.Provider {
    private static final String TAG = App.class.getSimpleName();
    private static App instance;
    private static Activity mCurrentActivity = null;
    private Locale locale;
    public static boolean onShareExternal = false, onAppForegrounded = false, isAppOpened = false;
    public static RequestOptions profileImageRequest;
    private StorageUtils storageUtils;
    private HttpProxyCacheServer proxy;

    public static void setCurrentActivity(Activity activity) {
        mCurrentActivity = activity;
    }

    public static Activity getCurrentActivity() {
        return mCurrentActivity;
    }

    private Thread.UncaughtExceptionHandler defaultUEH;
    private Thread.UncaughtExceptionHandler uncaughtExceptionHandler = new Thread.UncaughtExceptionHandler() {

        @Override
        public void uncaughtException(Thread thread, Throwable ex) {
            Log.d(TAG, "Uncaught exception start!");
            ex.printStackTrace();

            //Same as done in onTaskRemoved()
            PendingIntent service = PendingIntent.getService(
                    getApplicationContext(),
                    1001,
                    new Intent(getApplicationContext(), MyJobIntentService.class),
                    PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP, 1000, service);
            System.exit(2);
        }
    };
    @NonNull
    @Override
    public CameraXConfig getCameraXConfig() {
        return Camera2Config.defaultConfig();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        EdgeToEdgeHelper.installFirebaseUiInsetFix(this);
        // for dark theme addon
        SharedPreferences sharedPreferences =
                PreferenceManager.getDefaultSharedPreferences(this);
        String themePref = sharedPreferences.getString("themePref", ThemeHelper.DEFAULT_MODE);
        ThemeHelper.applyTheme(themePref);
        Log.i(TAG, "themePrefonCreate: "+themePref);
        storageUtils = StorageUtils.getInstance(this);
        EventBus.getDefault().removeAllStickyEvents();
        SharedPref.initPref(instance);
        if (BuildConfig.DEBUG) {
            Stetho.initializeWithDefaults(this);
        }
        isAppOpened = false;

        profileImageRequest = new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .dontAnimate()
                .circleCrop();

        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
        AppUtils.resetFilter();
        if (Constants.isZegoLiveEnabled()) {
            try {
                // Full Express + ZIM SDK (Chobi parity for login/room)
                ZEGOSDKManager.getInstance().initSDK(this, ZEGOSDKKeyCenter.appID, ZEGOSDKKeyCenter.appSign);
                // Keep legacy helper in sync if engine already created by SDK
                ZegoLiveManager.ensureEngine(this);
            } catch (Exception e) {
                Log.e(TAG, "ZEGOCLOUD engine init failed: " + e.getMessage());
            }
        }
        if (SharedPref.getBoolean(SharedPref.IS_LOGGED, false)) {
//            AppWebSocket.mInstance = null;
//            AppWebSocket.getInstance(this);
            GetSet.setLogged(true);
            GetSet.setUserId(SharedPref.getString(SharedPref.USER_ID, null));
            GetSet.setLoginId(SharedPref.getString(SharedPref.LOGIN_ID, null));
            GetSet.setLoginType(SharedPref.getString(SharedPref.LOGIN_TYPE, null));
            GetSet.setAuthToken(SharedPref.getString(SharedPref.AUTH_TOKEN, null));
            GetSet.setName(SharedPref.getString(SharedPref.NAME, null));
            GetSet.setUserName(SharedPref.getString(SharedPref.USER_NAME, null));
            GetSet.setUserImage(SharedPref.getString(SharedPref.USER_IMAGE, null));
            GetSet.setAge(SharedPref.getString(SharedPref.AGE, null));
            GetSet.setDob(SharedPref.getString(SharedPref.DOB, null));
            GetSet.setGender(SharedPref.getString(SharedPref.GENDER, null));
            GetSet.setLocation(SharedPref.getString(SharedPref.LOCATION, null));
            GetSet.setGems(SharedPref.getLong(SharedPref.GEMS, 0L));
            GetSet.setGifts(SharedPref.getLong(SharedPref.GIFTS, 0L));
            GetSet.setVideos(SharedPref.getLong(SharedPref.VIDEOS, 0L));
            GetSet.setVideosHistory(SharedPref.getLong(SharedPref.VIDEOS_HISTORY, 0L));
            GetSet.setFollowersCount(SharedPref.getString(SharedPref.FOLLOWERS_COUNT, "0"));
            GetSet.setFollowingCount(SharedPref.getString(SharedPref.FOLLOWINGS_COUNT, "0"));
            GetSet.setFriendsCount(SharedPref.getInt(SharedPref.FRIENDS_COUNT, 0));
            GetSet.setInterestsCount(SharedPref.getInt(SharedPref.INTEREST_COUNT, 0));
            GetSet.setUnlocksLeft(SharedPref.getInt(SharedPref.UNLOCKS_LEFT, 0));
            GetSet.setPremiumMember(SharedPref.getString(SharedPref.IS_PREMIUM_MEMBER, Constants.TAG_FALSE));
            GetSet.setPremiumExpiry(SharedPref.getString(SharedPref.PREMIUM_EXPIRY, Constants.TAG_FALSE));
            GetSet.setPrivacyAge(SharedPref.getString(SharedPref.PRIVACY_AGE, Constants.TAG_FALSE));
            GetSet.setPrivacyContactMe(SharedPref.getString(SharedPref.PRIVACY_CONTACT_ME, Constants.TAG_FALSE));
            GetSet.setShowNotification(SharedPref.getString(SharedPref.SHOW_NOTIFICATION, Constants.TAG_FALSE));
            GetSet.setChatNotification(SharedPref.getString(SharedPref.CHAT_NOTIFICATION, Constants.TAG_FALSE));
            GetSet.setFollowNotification(SharedPref.getString(SharedPref.FOLLOW_NOTIFICATION, Constants.TAG_FALSE));
            GetSet.setInterestNotification(SharedPref.getBoolean(SharedPref.INTEREST_NOTIFICATION, false));
            GetSet.setGiftEarnings(SharedPref.getString(SharedPref.GIFT_EARNINGS, "0"));

            GetSet.setGiftCoversionEarnings(SharedPref.getString(SharedPref.GIFT_CONVERSION_EARNINGS, "0"));
            GetSet.setGiftConversionValue(SharedPref.getString(SharedPref.GIFT_CONVERSION_VALUE, "0"));

            GetSet.setReferalLink(SharedPref.getString(SharedPref.REFERAL_LINK, ""));
            GetSet.setCreatedAt(SharedPref.getString(SharedPref.CREATED_AT, ""));
            if (GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                GetSet.setOncePurchased(true);
            } else {
                GetSet.setOncePurchased(SharedPref.getBoolean(SharedPref.ONCE_PAID, false));
            }
        }

    }


    public static synchronized App getInstance() {
        return instance;
    }

    public static void makeToast(String message) {
        Toast.makeText(instance.getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    public static void makeCustomToast(String message) {
        Toast toast = Toast.makeText(instance, message, Toast.LENGTH_SHORT);
        toast.getView()
                .setBackgroundTintList(ColorStateList.valueOf(instance.getResources().getColor(R.color.colorBlack)));
        ((TextView) toast.getView().findViewById(android.R.id.message))
                .setTextColor(instance.getResources().getColor(R.color.colorWhite));
        toast.show();
    }

    public static HttpProxyCacheServer getProxy(Context context) {
        App app = (App) context.getApplicationContext();
        return app.proxy == null ? (app.proxy = app.newProxy()) : app.proxy;
    }

    private HttpProxyCacheServer newProxy() {
        return new HttpProxyCacheServer(this);
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
        fix();
    }

    public static void fix() {
        try {
            Class clazz = Class.forName("java.lang.Daemons$FinalizerWatchdogDaemon");
            Method method = clazz.getSuperclass().getDeclaredMethod("stop");
            method.setAccessible(true);

            Field field = clazz.getDeclaredField("INSTANCE");
            field.setAccessible(true);

            method.invoke(field.get(null));

        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LocaleManager.setLocale(this);
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    private void onAppForegrounded() {
        onAppForegrounded = true;

        if (NetworkReceiver.isConnected()) {
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_UPDATE_LIVE);
                jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                jsonObject.put(Constants.TAG_TIMESTAMP, AppUtils.getCurrentUTCTime(getApplicationContext()));
                Log.i(TAG, "_updateLive: " + jsonObject.toString());
                AppWebSocket.getInstance(getApplicationContext()).send(jsonObject.toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        if (!(App.getCurrentActivity() instanceof SplashActivity)) {
            AppWebSocket.mInstance = null;
            AppWebSocket.getInstance(instance);
        }

        if (App.getCurrentActivity() instanceof RandouCallActivity) {
            RandouWebSocket.mInstance = null;
            RandouWebSocket.getInstance(instance);
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (RandouCallActivity.isInCall && !isInCall) {
                        try {
                            JSONObject jsonObject = new JSONObject();
                            jsonObject.put(Constants.TAG_TYPE, Constants.TAG_NOTIFY_USER);
                            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                            jsonObject.put(Constants.TAG_PARTNER_ID, RandouCallActivity.partnerId);
                            jsonObject.put(Constants.TAG_MSG_TYPE, Constants.ONLINE);
                            Log.i(TAG, "onAppForegrounded: " + jsonObject);
                            RandouWebSocket.getInstance(instance).send(jsonObject.toString());
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }, 1000);
        } else if ((App.getCurrentActivity() instanceof VideoCallActivity)) {
            if (NetworkReceiver.isConnected()) {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (isInCall && !RandouCallActivity.isInCall && AppWebSocket.getInstance(instance) != null) {
                            try {
                                JSONObject jsonObject = new JSONObject();
                                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_NOTIFY_USER);
                                jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                                jsonObject.put(Constants.TAG_RECEIVER_ID, VideoCallActivity.receiverId.equals(GetSet.getUserId())
                                        ? VideoCallActivity.userId : VideoCallActivity.receiverId);
                                jsonObject.put(Constants.TAG_MSG_TYPE, Constants.ONLINE);
                                Log.i(TAG, "onAppForegrounded: " + jsonObject);
                                AppWebSocket.getInstance(instance).send(jsonObject.toString());
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }, 1000);
            }
        } else {
           /* if (SharedPref.getBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false)) {
                DialogAppLock dialogAppLock = new DialogAppLock();
                dialogAppLock.setCallBack(new FingerPrintCallBack() {
                    @Override
                    public void onPurchased(boolean withFingerprint, @Nullable FingerprintManager.CryptoObject cryptoObject) {

                    }

                    @Override
                    public void onError(String errString) {

                    }
                });
                dialogAppLock.setCancelable(false);
                dialogAppLock.show(get());
            }*/
        }
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    private void onAppBackgrounded() {
        onAppForegrounded = false;
        Log.e("foreapp","stop");
        if (GetSet.isIsLogged() && AppWebSocket.getInstance(this) != null) {
            if (isInCall) {
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put(Constants.TAG_TYPE, Constants.TAG_NOTIFY_USER);
                    jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                    jsonObject.put(Constants.TAG_RECEIVER_ID, VideoCallActivity.receiverId.equals(GetSet.getUserId())
                            ? VideoCallActivity.userId : VideoCallActivity.receiverId);
                    jsonObject.put(Constants.TAG_MSG_TYPE, Constants.OFFLINE);
                    Log.i(TAG, "onAppBackgrounded: " + jsonObject);
                    AppWebSocket.getInstance(this).send(jsonObject.toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            AppWebSocket.getInstance(instance).disconnect();
            AppWebSocket.mInstance = null;

            if (isInCall) {
                startService(new Intent(getBaseContext(), CallNotificationService.class));
            }
        }


        if (GetSet.isIsLogged() && Constants.RANDOU_ENABLED && RandouWebSocket.getInstance(instance) != null) {
            if (RandouCallActivity.isInCall) {
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put(Constants.TAG_TYPE, Constants.TAG_NOTIFY_USER);
                    jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                    jsonObject.put(Constants.TAG_PARTNER_ID, RandouCallActivity.partnerId);
                    jsonObject.put(Constants.TAG_MSG_TYPE, Constants.OFFLINE);
                    Log.i(TAG, "onAppBackgrounded: " + jsonObject);
                    RandouWebSocket.getInstance(instance).send(jsonObject.toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }


        Intent restartServiceTask = new Intent(getBaseContext(),this.getClass());
        restartServiceTask.setPackage(getPackageName());
        PendingIntent restartPendingIntent = PendingIntent.getService(
                getApplicationContext(), 1, restartServiceTask,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager myAlarmService = (AlarmManager) getApplicationContext().getSystemService(Context.ALARM_SERVICE);
        myAlarmService.set(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + 1000,
                restartPendingIntent);

    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    private void onAppDestroy() {
        Intent restartServiceTask = new Intent(getBaseContext(),this.getClass());
        restartServiceTask.setPackage(getPackageName());
        PendingIntent restartPendingIntent = PendingIntent.getService(
                getApplicationContext(), 1, restartServiceTask,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager myAlarmService = (AlarmManager) getApplicationContext().getSystemService(Context.ALARM_SERVICE);
        myAlarmService.set(
                AlarmManager.ELAPSED_REALTIME,
                SystemClock.elapsedRealtime() + 1000,
                restartPendingIntent);

    }

    public static boolean isOnAppForegrounded() {
        return onAppForegrounded;
    }

    public void changeLocale(Context context) {
        Configuration config = context.getResources().getConfiguration();
        String lang = SharedPref
                .getString(Constants.TAG_LANGUAGE_CODE, Constants.DEFAULT_LANGUAGE_CODE);
        if (!(config.locale.getLanguage().equals(lang))) {
            locale = new Locale(lang);
            Locale.setDefault(locale);
            config.locale = locale;
            Logging.i(TAG, "changeLocale: " + lang);
            context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());
        }
    }

    public static void preventMultipleClick(final View view) {
        view.setEnabled(false);
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                view.setEnabled(true);
            }
        }, 1000);
    }

    public static RequestOptions getProfileImageRequest() {
        return profileImageRequest;
    }

    /**
     * Own profile photo. Server often overwrites the same filename, so Glide would
     * keep showing the cached bitmap unless the signature changes after upload.
     */
    public static RequestOptions getMyProfileImageRequest() {
        RequestOptions options = profileImageRequest != null
                ? profileImageRequest.clone()
                : new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .dontAnimate()
                .circleCrop();
        return withMyProfileSignature(options);
    }

    public static RequestOptions getMyProfileImageRequest(boolean circleCrop) {
        RequestOptions options = new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .dontAnimate();
        if (circleCrop) {
            options = options.circleCrop();
        }
        return withMyProfileSignature(options);
    }

    private static RequestOptions withMyProfileSignature(RequestOptions options) {
        return options.signature(new ObjectKey("user_img_" + SharedPref.getLong(SharedPref.USER_IMAGE_TS, 0)));
    }

    public static boolean hasProfileImage(String userImage) {
        if (TextUtils.isEmpty(userImage)) {
            return false;
        }
        String name = userImage.trim();
        if (name.isEmpty() || "null".equalsIgnoreCase(name) || "undefined".equalsIgnoreCase(name)) {
            return false;
        }
        String lower = name.toLowerCase();
        return !lower.equals("default.png")
                && !lower.equals("default.jpg")
                && !lower.equals("avatar.png")
                && !lower.equals("avatar.jpg")
                && !lower.equals("placeholder.png")
                && !lower.equals("nophoto.png");
    }

    public static void saveUploadedUserImage(String imageName) {
        if (imageName == null) {
            return;
        }
        GetSet.setUserImage(imageName);
        SharedPref.putString(SharedPref.USER_IMAGE, imageName);
        SharedPref.putLong(SharedPref.USER_IMAGE_TS, System.currentTimeMillis());
    }

    /**
     * No photo → app logo. User uploaded a photo → show that photo.
     */
    public static void bindOwnProfileImage(Context context, ImageView imageView, String userImage, boolean circleCrop) {
        if (context == null || imageView == null) {
            return;
        }
        RequestOptions options = circleCrop ? getMyProfileImageRequest() : getMyProfileImageRequest(false);
        if (!hasProfileImage(userImage)) {
            Glide.with(context)
                    .load(R.mipmap.ic_launcher)
                    .apply(options)
                    .into(imageView);
            return;
        }
        String path = userImage.trim();
        Object model = (path.startsWith("http://") || path.startsWith("https://"))
                ? path
                : Constants.IMAGE_URL + path;
        Glide.with(context)
                .load(model)
                .apply(options)
                .into(imageView);
    }

    public static int getScreenOrientation(Activity context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        int orientation;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        context.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        orientation = context.getResources().getConfiguration().orientation;
        return orientation;
    }

}
