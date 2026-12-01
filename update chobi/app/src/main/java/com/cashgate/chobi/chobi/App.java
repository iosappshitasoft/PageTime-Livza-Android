package com.cashgate.chobi.chobi;

import static androidx.lifecycle.ProcessLifecycleOwner.TIMEOUT_MS;
import static com.cashgate.chobi.addon.livestream.external.utils.Constants.KEY_LAST_BG_TIME;
import static com.cashgate.chobi.utils.intercepter.IPAddressUtils.getIPAddress;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.StrictMode;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.Zego.game.BaishunGamesBottomSheet;
import com.cashgate.chobi.Zego.game.GameListBottomSheetFragment;
import com.cashgate.chobi.Zego.pkbattle.ZEGOSDKKeyCenter;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.fragments.GameBottomSheetFragment;
import com.cashgate.chobi.Zego.pkbattle.fragments.VoiceEffectDialogUtil;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.callbacks.UnfollowCallback;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.logging.FileTree;
import com.cashgate.chobi.model.QuitePKUserRequest;
import com.cashgate.chobi.model.QuitePKUserResponse;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.CommonApi;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.utils.intercepter.XDeviceInfo;
import com.google.android.exoplayer2.database.StandaloneDatabaseProvider;
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor;
import com.google.android.exoplayer2.upstream.cache.SimpleCache;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textview.MaterialTextView;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.StorageUtils;
import com.cashgate.chobi.model.GetSet;
import com.meicam.sdk.NvsStreamingContext;

import org.greenrobot.eventbus.EventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import tech.sud.gip.core.SudInitSDKParamModel;
import timber.log.Timber;

public class App extends Application implements LifecycleObserver {
    /*
     *
     * private static final String KEY_BG_TIME = "app_bg_time";
     * private static final String KEY_BG_EXCEEDED = "bg_time_exceeded";
     * private static final long BG_TIMEOUT_MS = 120 * 1000;
     */

    public static View floatingView = null;
    public static LinearLayout gameLayout = null;
    public static WindowManager windowManager;
    private static ViewGroup floatingParent = null;

    private static final String TAG = /* App.class.getSimpleName(); */"AppLifecycle";
    private static final Logger log = LoggerFactory.getLogger(App.class);
    /*
     * private final BroadcastReceiver logoutReceiver = new BroadcastReceiver() {
     *
     * @Override
     * public void onReceive(Context context, Intent intent) {
     * if (intent != null && "ACTION_LOGOUT".equals(intent.getAction())) {
     * Log.d("LogoutReceiver", "Logging out...");
     * CommonFun.INSTANCE.HandleUnauthAccess((Activity) context);
     *//*
        * // Redirect user to LoginActivity and clear all activities
        * Intent loginIntent = new Intent(context, LoginActivity.class);
        * loginIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
        * Intent.FLAG_ACTIVITY_CLEAR_TASK);
        * context.startActivity(loginIntent);
        *//*
           * }
           * }
           * };
           */

    /*
     * private static final String KEY_LAST_BG_TIME = "last_bg_time";
     * private static final long TIMEOUT_MS = 10 * 1000;
     */ /* 150 * 1000; */

    private static App instance;
    private static Activity mCurrentActivity = null;
    private Locale locale;

    public static boolean onAppForegrounded = false, isAppOpened = false;
    public static boolean isCacheEnabled = true;

    public static RequestOptions profileImageRequest;
    private StorageUtils storageUtils;

    public static SimpleCache simpleCache = null;
    LeastRecentlyUsedCacheEvictor leastRecentlyUsedCacheEvictor = null;
    StandaloneDatabaseProvider databaseProvider;
    long exoPlayerCacheSize = 500 * 1024 * 1024;

    private static long mLastClicked = 0;
    private static Gson sGson;
    public static String deviceID;
    public static String deviceIP;



    private static AppBackgroundListener listener; // Static listener for one activity only

    @Override
    public void onCreate() {
        super.onCreate();
        clearAppCache(this);
        instance = this;
        deviceID = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        deviceIP = getIPAddress(this);

        if (BuildConfig.DEBUG) {
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
                    .detectLeakedClosableObjects()
                    .detectActivityLeaks()
                    .detectLeakedRegistrationObjects()
                    .detectFileUriExposure()
                    .penaltyLog()
                    .build());
        }

        SudInitSDKParamModel paramModel = new SudInitSDKParamModel();
        paramModel.appId = "1957344867599224832";
        paramModel.appKey = "63m9mq7lqu87l7d63qvfmzotipuii1oa";

        // SudGIP.initSDK(paramModel, new ISudListenerInitSDK() {
        // @Override
        // public void onSuccess() {
        // Log.d("SudGIP", "SudGIP SDK initialized");
        // }
        //
        // @Override
        // public void onFailure(int code, String msg) {
        // Log.e("SudGIP", "SudGIP SDK init failed: " + code + " - " + msg);
        // }
        // });

        storageUtils = StorageUtils.getInstance(this);

        EventBus.getDefault().removeAllStickyEvents();
        SharedPref.initPref(instance);

        // Apply saved dark/light theme mode on app startup
        applyThemeMode();

        isAppOpened = false;
        CommonApi.getAppDefaultData(this);

        Timber.plant(new Timber.DebugTree(), new FileTree(this));
        // OneSignal notification
        // initOneSignal();

        if (isCacheEnabled) {
            initCache();
        }
        ZEGOSDKKeyCenter.init(this);
        initMeisheSDK();

        /*
         * Added on aprl15 - if i add this, streamer_left not yet called new Thread(()
         * -> {
         * ZEGOSDKManager.getInstance().initSDK(this, ZEGOSDKKeyCenter.appID,
         * ZEGOSDKKeyCenter.appSign);
         * }).start();
         */

        // ZEGOSDKManager.getInstance().initSDK(this, ZEGOSDKKeyCenter.appID,
        // ZEGOSDKKeyCenter.appSign);
        try {
            // Zego SDK initialization code
            ZEGOSDKManager.getInstance().initSDK(this, ZEGOSDKKeyCenter.appID, ZEGOSDKKeyCenter.appSign);
            ZEGOSDKManager.getInstance().enableZEGOEffects(true);
        } catch (UnsatisfiedLinkError e) {
            Log.e("ZegoSDK", "Error loading native library: " + e.getMessage());
            // Handle the error gracefully, perhaps display a user-friendly error message.
        } catch (Exception e) {
            Log.e("ZegoSDK", "General initialization error: " + e.getMessage());
            // Handle the error gracefully.
        }

        profileImageRequest = new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .dontAnimate()
                .circleCrop();
        ProcessLifecycleOwner.get().getLifecycle().addObserver(new AppLifecycleObserver().getLifecycleObserver());

        // ProcessLifecycleOwner.get().getLifecycle().addObserver(lifecycleObserver);
        AppUtils.resetFilter();
        if (SharedPref.getBoolean(SharedPref.IS_LOGGED, false)) {

            AppWebSocket.getInstance(this);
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
            /* GetSet.setLocation(SharedPref.getString(SharedPref.LOCATION, null)); */

            GetSet.setGems(SharedPref.getFloat(SharedPref.GEMS, 0F));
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
            GetSet.setReferalLink(SharedPref.getString(SharedPref.REFERAL_LINK, ""));
            GetSet.setCreatedAt(SharedPref.getString(SharedPref.CREATED_AT, ""));
            SharedPref.putString(SharedPref.POST_COMMAND, "Everyone");

            GetSet.setPostCommand(SharedPref.getString(SharedPref.POST_COMMAND, "Everyone"));
            GetSet.setHide_my_rank(SharedPref.getBoolean("hide_my_rank", false));

            GetSet.setSendMessage(SharedPref.getString(SharedPref.SEND_MESSAGE, "Everyone"));

            if (GetSet.getPremiumMember() != null && GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                GetSet.setOncePurchased(true);
            } else {
                GetSet.setOncePurchased(SharedPref.getBoolean(SharedPref.ONCE_PAID, false));
            }
            if (!SharedPref.getString("lastStreamId", "").equals("")) {
                // Aug4 crash fixes
                if (!TextUtils.isEmpty(GetSet.getUserId())) {
                    ZEGOSDKManager.getInstance().connectUser(GetSet.getUserId(), GetSet.getName(),
                            new ZEGOSDKCallBack() {
                                @Override
                                public void onResult(int errorCode, String message) {
                                    Log.e(TAG, "onResult: ::connect user lastStreamId::" + errorCode + ":::" + message);
                                    pushStreamLeft(SharedPref.getString("lastStreamId", ""));

                                }
                            });
                }
            }
        }
    }

    private void handleANR() {
        // Log the ANR issue (Don't stop essential threads like streaming)
        Log.e("ANR HANDLER", "App might be experiencing an ANR. Checking resources...");
    }

    private void callQuitePKUser(String liveId) {
        String streamName = liveId;
        QuitePKUserRequest request = new QuitePKUserRequest(streamName, liveId);
        Log.d("TAG_ZEGO", "Request Quite User : " + new Gson().toJson(request));
        ApiInterface apiInterface = ApiClient.INSTANCE.getClient().create(ApiInterface.class);
        Call<QuitePKUserResponse> call = apiInterface.quiteUserFromPK(request);
        call.enqueue(new Callback<QuitePKUserResponse>() {
            @Override
            public void onResponse(Call<QuitePKUserResponse> call, Response<QuitePKUserResponse> response) {
                Log.d("TAG_ZEGO", "QuiteUserFromPK Response : " + new Gson().toJson(response.body()));

                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        QuitePKUserResponse quitePKUserResponse = response.body();
                        Log.d("TAG_ZEGO", "QuiteUserFromPK Response : " + new Gson().toJson(quitePKUserResponse));

                    }
                }
            }

            @Override
            public void onFailure(Call<QuitePKUserResponse> call, Throwable t) {
                Log.d("QuiteUserFromPK Response Fail  : ", t.getMessage());

            }
        });
    }

    private void pushStreamLeft(String lastStreamId) {

        ApiClient.INSTANCE.getClient().create(ApiInterface.class)
                .pushStreamerLeft(
                        GetSet.getUserId(),
                        lastStreamId)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call,
                            Response<HashMap<String, String>> response) {
                        // ZEGOSDKManager.getInstance().logoutRoom(null);
                        ZEGOSDKManager.getInstance().logoutRoomWithRoomID(SharedPref.getString("lastStreamId", ""),
                                new ZEGOSDKCallBack() {
                                    @Override
                                    public void onResult(int errorCode, String message) {
                                        Log.e(TAG,
                                                "onResult: :::::LastStreamId:::"
                                                        + SharedPref.getString("lastStreamId", "") + "::::::"
                                                        + errorCode + "::::" + message);
                                        SharedPref.getString("lastStreamId", "");
                                        SharedPref.getString("pkInfo", "");
                                    }
                                });
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

                    }
                });

    }

    public static String getXDeviceInfo() {
        XDeviceInfo deviceInfo = new XDeviceInfo(
                deviceID,
                "Android",
                Build.MODEL,
                Build.VERSION.RELEASE,
                BuildConfig.VERSION_NAME);

        /*
         * XUserInfo userInfo = new XUserInfo(
         * com.cashgate.chobi.addon.livestream.external.utils.GetSet.getUserId(),""
         * );
         *
         * XCompleteInfo completeInfo = new XCompleteInfo(deviceInfo, userInfo);
         */
        // Making it manual because of named cache issue in Gson
        return "{" + "\"device_id\":\"" + deviceID + "\"," + "\"device_name\":\"" + deviceInfo.getDeviceName() + "\"," +
                "\"device_type\":\"" + deviceInfo.getDeviceType() + "\"," +
                "\"device_model\":\"" + deviceInfo.getDeviceModel() + "\"," +
                "\"device_os\": \"" + deviceInfo.getDeviceName() + "\"," +
                "\"app_version\":\"" + deviceInfo.getAppVersion() + "\"," +
                "\"ip\":\"" + deviceIP + "\"" + "}";

    }

    private void initOneSignal() {
        /*
         * OneSignal.setLogLevel(OneSignal.LOG_LEVEL.VERBOSE, OneSignal.LOG_LEVEL.NONE);
         * // OneSignal Initialization
         * OneSignal.initWithContext(this);
         * OneSignal.setAppId(Constants.ONESIGNAL_APP_ID);
         */
    }

    public static void setCurrentActivity(Activity activity) {
        mCurrentActivity = activity;
    }

    public static Activity getCurrentActivity() {
        return mCurrentActivity;
    }

    private static boolean isActivityContextSafeForDialog(Context ctx) {
        if (!(ctx instanceof Activity)) {
            return true;
        }
        Activity activity = (Activity) ctx;
        if (activity.isFinishing()) {
            return false;
        }
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1 || !activity.isDestroyed();
    }

    @SuppressLint("ResourceAsColor")
    public static void dialog(Context ctx, String title, String content, int color_green) {
        if (!isActivityContextSafeForDialog(ctx)) {
            return;
        }

        final Dialog dialog = new Dialog(ctx, R.style.AlertDialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.default_dialog);
        dialog.getWindow().setLayout(DevicePref.getInstance(ctx).getInt(DevicePref.SCREEN_WIDTH, 0) * 90 / 100,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(true);

        if (dialog.isShowing()) {
            dialog.dismiss();
        }

        MaterialTextView alertTitle = (MaterialTextView) dialog.findViewById(R.id.alert_title);
        MaterialTextView alertMsg = (MaterialTextView) dialog.findViewById(R.id.alert_msg);
        MaterialButton alertOk = (MaterialButton) dialog.findViewById(R.id.alert_button);

        alertMsg.setTextColor(color_green);

        alertTitle.setText(title);
        alertMsg.setText(content);

        alertOk.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                dialog.dismiss();

            }
        });

        try {
            if (!dialog.isShowing()) {
                dialog.show();
            } else {
                dialog.dismiss();
            }
        } catch (WindowManager.BadTokenException e) {
            Log.w("App", "dialog: window token invalid (activity gone?)", e);
        }
    }

    @SuppressLint("ResourceAsColor")
    public static void showUnfollowDialog(Context ctx, String title, String content, int color_green,
            UnfollowCallback unfollowCallback) {
        if (!isActivityContextSafeForDialog(ctx)) {
            return;
        }

        final Dialog dialog = new Dialog(ctx, R.style.AlertDialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.unfollow_cancel_dialog);
        dialog.getWindow().setLayout(DevicePref.getInstance(ctx).getInt(DevicePref.SCREEN_WIDTH, 0) * 90 / 100,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(true);

        if (dialog.isShowing()) {
            dialog.dismiss();
        }

        MaterialTextView alertTitle = (MaterialTextView) dialog.findViewById(R.id.alert_title);
        MaterialTextView alertMsg = (MaterialTextView) dialog.findViewById(R.id.alert_msg);
        MaterialButton alertOk = (MaterialButton) dialog.findViewById(R.id.alert_button);
        MaterialButton btnUnfollow = (MaterialButton) dialog.findViewById(R.id.btnUnfollow);

        alertMsg.setTextColor(color_green);

        alertTitle.setText(title);
        alertMsg.setText(content);

        alertOk.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        btnUnfollow.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                unfollowCallback.unFollowClicked();
                dialog.dismiss();
            }
        });

        try {
            if (!dialog.isShowing()) {
                dialog.show();
            } else {
                dialog.dismiss();
            }
        } catch (WindowManager.BadTokenException e) {
            Log.w("App", "showUnfollowDialog: window token invalid (activity gone?)", e);
        }

    }

    public static Gson getGsonPrettyInstance() {
        if (sGson == null) {
            sGson = new GsonBuilder().setLenient().setPrettyPrinting().create();
        }
        return sGson;
    }

    /**
     * Apply the saved theme mode (dark/light) from SharedPreferences.
     * Called on app startup to restore user's theme preference.
     */
    public static void applyThemeMode() {
        boolean isDarkMode = SharedPref.getBoolean(SharedPref.IS_DARK_MODE, false);
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

    /**
     * Toggle between dark and light mode, save the preference, and apply it.
     *
     * @return true if dark mode is now enabled, false if light mode is enabled
     */
    public static boolean toggleDarkMode(Activity activity) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        boolean isDarkMode = SharedPref.getBoolean(SharedPref.IS_DARK_MODE, false);
        boolean newDarkMode = !isDarkMode;
        SharedPref.putBoolean(SharedPref.IS_DARK_MODE, newDarkMode);


        activity.recreate(); // 🔥 REQUIRED

        return newDarkMode;
    }


    /**
     * Check if dark mode is currently enabled.
     *
     * @return true if dark mode is enabled, false otherwise
     */
    public static boolean isDarkModeEnabled() {
        return SharedPref.getBoolean(SharedPref.IS_DARK_MODE, false);
    }

    public static int dpToPx(Context context, int dp) {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        int px = Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT));
        return px;
    }

    public static synchronized App getInstance() {
        return instance;
    }

    public static void makeToast(String message) {
        Toast.makeText(instance.getApplicationContext(), message, Toast.LENGTH_SHORT).show();
    }

    public static void makeCustomToast(String message) {

        /*
         * Toast toast = Toast.makeText(instance, message, Toast.LENGTH_SHORT);
         * LayoutInflater li = (LayoutInflater)
         * instance.getSystemService(Context.LAYOUT_INFLATER_SERVICE );
         * View toastView = li.inflate(R.layout.toast_hint_layout, null);
         * TextView text = (TextView) toastView.findViewById(R.id.hint_text_tv);
         * text.setText(message);
         * text.setTextColor(instance.getResources().getColor(R.color.colorWhite));
         * toastView.setBackgroundTintList(ColorStateList.valueOf(instance.getResources(
         * ).getColor(R.color.colorBlack)));
         * toastView.setBackgroundColor(Color.BLACK);
         * toast.setView(toastView);
         * toast.setDuration(Toast.LENGTH_SHORT);
         * toast.setGravity(Gravity.CENTER, 0, 0);
         * toast.show();
         */

        Toast toast = Toast.makeText(instance, message, Toast.LENGTH_SHORT);
        toast.getView()
                .setBackgroundTintList(ColorStateList.valueOf(instance.getResources().getColor(R.color.colorBlack)));
        ((TextView) toast.getView().findViewById(android.R.id.message))
                .setTextColor(instance.getResources().getColor(R.color.colorWhite));
        toast.getView()
                .setBackgroundTintList(ColorStateList.valueOf(instance.getResources().getColor(R.color.colorBlack)));
        ((TextView) toast.getView().findViewById(android.R.id.message))
                .setTextColor(instance.getResources().getColor(R.color.colorWhite));
        toast.show();

        /*
         * Toast toast = Toast.makeText(instance, message, Toast.LENGTH_SHORT);
         * toast.getView().setBackgroundColor(Color.parseColor("#F6AE2D"));
         */
        /*
         * toast.getView()
         * .setBackgroundTintList(ColorStateList.valueOf(instance.getResources().
         * getColor(R.color.colorBlack)));
         * ((TextView) toast.getView().findViewById(android.R.id.message))
         * .setTextColor(instance.getResources().getColor(R.color.colorWhite));
         */ // toast.show();
    }

    private void initCache() {
        Timber.d("initCache: %s", bytesIntoHumanReadable(exoPlayerCacheSize));
        if (leastRecentlyUsedCacheEvictor == null) {
            leastRecentlyUsedCacheEvictor = new LeastRecentlyUsedCacheEvictor(exoPlayerCacheSize);
        }

        if (databaseProvider != null) {
            databaseProvider = new StandaloneDatabaseProvider(this);
        }
        /*
         * File cacheDir = StorageUtils.getInstance(this).getVideoCacheDir(true);
         * if (!cacheDir.exists()) cacheDir.mkdirs();
         * if (simpleCache == null) {
         * simpleCache = new SimpleCache(cacheDir, leastRecentlyUsedCacheEvictor,
         * databaseProvider);
         * }
         */

        File cacheDir = StorageUtils.getInstance(this).getVideoCacheDir(true);
        if (cacheDir != null) {
            if (!cacheDir.exists())
                cacheDir.mkdirs();
            if (simpleCache == null) {
                simpleCache = new SimpleCache(cacheDir, leastRecentlyUsedCacheEvictor, databaseProvider);
            }
        } else {
            Timber.e("initCache: cacheDir is null");
        }
    }

    public static SimpleCache getSimpleCache() {
        return simpleCache;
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

    private String bytesIntoHumanReadable(long bytes) {
        long kilobyte = 1024;
        long megabyte = kilobyte * 1024;
        long gigabyte = megabyte * 1024;
        long terabyte = gigabyte * 1024;

        if ((bytes >= 0) && (bytes < kilobyte)) {
            return bytes + " B";

        } else if ((bytes >= kilobyte) && (bytes < megabyte)) {
            return (bytes / kilobyte) + " KB";

        } else if ((bytes >= megabyte) && (bytes < gigabyte)) {
            return (bytes / megabyte) + " MB";

        } else if ((bytes >= gigabyte) && (bytes < terabyte)) {
            return (bytes / gigabyte) + " GB";

        } else if (bytes >= terabyte) {
            return (bytes / terabyte) + " TB";

        } else {
            return bytes + " Bytes";
        }
    }

    @SuppressLint("DefaultLocale")
    public static String fmtFloat(float d) {
        if (d == (long) d)
            return String.format("%d", (long) d);
        else
            return String.format("%s", d);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        LocaleManager.setLocale(this);
    }

    public static boolean isOnAppForegrounded() {
        Log.e("App : ", "app foregrounded");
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

    // TODO: 26/10/21 @VishnuKumar
    public static boolean isPreventMultipleClick() {
        Log.e("lastElap", "-" + mLastClicked);
        if (SystemClock.elapsedRealtime() - mLastClicked < 1000) {
            return true;
        }
        mLastClicked = SystemClock.elapsedRealtime();
        return false;
    }

    public static void preventMultipleClick(final View view) {
        view.setEnabled(false);
        view.postDelayed(new Runnable() {
            @Override
            public void run() {
                view.setEnabled(true);
            }
        }, 2000);
    }

    public static RequestOptions getProfileImageRequest() {
        return profileImageRequest;
    }

    public static int getScreenOrientation(Activity context) {
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        int orientation;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        context.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        orientation = context.getResources().getConfiguration().orientation;
        return orientation;
    }

    public static void hideKeyboardFragment(Context context, View view) {

        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        /*
         * imm.hideSoftInputFromWindow(context.getWindow().getDecorView().getWindowToken
         * (), 0);
         */
        imm.hideSoftInputFromWindow(view.getRootView().getWindowToken(), 0);
    }

    public static void hideKeyboardActivity(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
    }

    public static void pauseExternalAudio(Context mContext) {
        AudioManager manager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        if (manager.isMusicActive()) {
            AppUtils.isExternalPlay = true;
            Intent i = new Intent("com.android.music.musicservicecommand");
            i.putExtra("command", "pause");
            mContext.sendBroadcast(i);
        }
    }

    public static String milliSecondsToTimer(long milliseconds) {
        if (milliseconds > 0) {
            String finalTimerString = "";
            String secondsString = "";

            // Convert total duration into time
            int hours = (int) (milliseconds / (1000 * 60 * 60));
            int minutes = (int) (milliseconds % (1000 * 60 * 60)) / (1000 * 60);
            int seconds = (int) ((milliseconds % (1000 * 60 * 60)) % (1000 * 60) / 1000);
            // Add hours if there
            if (hours > 0) {
                finalTimerString = hours + ":";
            }

            // Prepending 0 to seconds if it is one digit
            if (seconds < 10) {
                secondsString = "0" + seconds;
            } else {
                secondsString = "" + seconds;
            }
            finalTimerString = finalTimerString + minutes + ":" + secondsString;

            // Timber.d("milliSecondsToTimer: %s", finalTimerString);
            // return timer string
            return finalTimerString;
        } else {
            return "00:00";
        }
    }

    public static void openImage(Context context, String url, String from, ImageView view) {
        preventMultipleClick(view);
        Intent intent = new Intent(context, ImageViewActivity.class);
        intent.putExtra(Constants.TAG_USER_IMAGE, url);
        intent.putExtra(Constants.TAG_FROM, from);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        context.startActivity(intent);
    }

    public static void openImage(Context context, Uri uri, String from, ImageView view) {
        preventMultipleClick(view);
        Intent intent = new Intent(context, ImageViewActivity.class);
        intent.setData(uri);
        intent.putExtra(Constants.TAG_FROM, from);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        context.startActivity(intent);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        Log.e(TAG, "onTerminate: :::::::");
        // unregisterReceiver(logoutReceiver); // Unregister when app is closed
    }

    public class AppLifecycleObserver {

        private static final String TAG = "AppLifecycleObserver";
        private static AppBackgroundListener listener;

        private final DefaultLifecycleObserver lifecycleObserver = new DefaultLifecycleObserver() {

            @Override
            public void onCreate(@NonNull LifecycleOwner owner) {
                DefaultLifecycleObserver.super.onCreate(owner);
            }

            @Override
            public void onStart(@NonNull LifecycleOwner owner) {
                DefaultLifecycleObserver.super.onStart(owner);
                Log.d("AppLifecycle", "onStart - App came to foreground");

                Activity currentActivity = App.getCurrentActivity();

                if (currentActivity instanceof PkLiveStreamingActivity) {
                    long lastBgTime = SharedPref.getLong(KEY_LAST_BG_TIME, 0);
                    long now = System.currentTimeMillis();
                    Log.d("AppLifecycle", "lastBgTime - " + lastBgTime + "test");
                    if (lastBgTime > 0) {
                        long diff = now - lastBgTime;
                        Log.d("AppLifecycle", "PkLiveStreamingActivity was in background for " + diff + " ms");

                        if (diff > TIMEOUT_MS) {
                            Log.d("AppLifecycle", "Timeout exceeded. Restarting MainActivity");

                            Intent intent = new Intent(currentActivity, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            currentActivity.startActivity(intent);
                        }
                    }
                }

            }

            @Override
            public void onResume(@NonNull LifecycleOwner owner) {
                Log.d("AppLifecycle", "onResume");
                onAppForegrounded = true;

                if (!(App.getCurrentActivity() instanceof SplashActivity)) {
                    AppWebSocket.mInstance = null;
                    AppWebSocket.getInstance(instance);
                }
            }

            @Override
            public void onPause(@NonNull LifecycleOwner owner) {
                onAppForegrounded = false;
                Log.d("AppLifecycle", "onPause");
                DefaultLifecycleObserver.super.onPause(owner);
            }

            @Override
            public void onStop(@NonNull LifecycleOwner owner) {
                Log.d("AppLifecycle", "onStop - App went to background");
                onAppForegrounded = false;

                // SharedPref.putLong(KEY_BG_TIME, System.currentTimeMillis());

                // if (App.getCurrentActivity() instanceof PkLiveStreamingActivity) {
                // SharedPref.putLong(KEY_LAST_BG_TIME, System.currentTimeMillis());
                // Log.d("AppLifecycle", "Background time saved for PkLiveStreamingActivity");
                // }

                if (GetSet.isIsLogged() && AppWebSocket.getInstance(instance) != null) {
                    AppWebSocket.getInstance(instance).disconnect();

                    if (listener != null) {
                        listener.onAppBackgrounded(); // Execute only if a listener is set
                    }

                    if (App.getCurrentActivity() instanceof PkLiveStreamingActivity) {
                        Log.e(TAG, "onStop: ::::::");
                    }
                }
            }

            @Override
            public void onDestroy(@NonNull LifecycleOwner owner) {
                Log.d("AppLifecycle", "onDestroy");
            }
        };

        // Set listener for a specific activity
        public static void setAppBackgroundListener(AppBackgroundListener backgroundListener) {
            listener = backgroundListener;
        }

        // Remove listener when activity is destroyed
        public static void removeAppBackgroundListener() {
            listener = null;
        }

        public DefaultLifecycleObserver getLifecycleObserver() {
            return lifecycleObserver;
        }
    }

    public interface AppBackgroundListener {
        void onAppBackgrounded();
    }

    // Clear App Cache

    public static void clearAppCache(Context context) {
        try {
            File cacheDir = context.getCacheDir();
            if (cacheDir != null && cacheDir.isDirectory()) {
                deleteDir(cacheDir);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showFloatingIcon(Context applicationContext) {
        Activity activity = getCurrentActivity();
        if (activity == null)
            return; // Activity not ready yet
        // Remove previous floating view if any
        removeFloatingIcon();

        LayoutInflater inflater = LayoutInflater.from(activity);
        floatingView = inflater.inflate(R.layout.floating_icon, null); // create this layout

        gameLayout = floatingView.findViewById(R.id.gameLayout);

        ImageView btnGame = floatingView.findViewById(R.id.btnGame);

        // Option 1: setColorFilter
        btnGame.setColorFilter(ContextCompat.getColor(applicationContext, R.color.white), PorterDuff.Mode.SRC_IN);

        // Option 2: setImageTintList
        btnGame.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(applicationContext, R.color.white)));

        // Add inside app window (no overlay permission required)
        View root = activity.findViewById(android.R.id.content);
        if (!(root instanceof ViewGroup)) return;
        floatingParent = (ViewGroup) root;
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        floatingParent.addView(floatingView, params);

        // initial position: left, centered vertically
        final View fv = floatingView;
        final ViewGroup parent = floatingParent;
        fv.post(() -> {
            // View might be removed before this runnable runs
            if (parent == null || fv.getParent() == null) return;
            fv.setX(0f);
            fv.setY((parent.getHeight() / 2f) - (fv.getHeight() / 2f));
        });

        gameLayout.setOnTouchListener(new View.OnTouchListener() {
            private float initialX;
            private float initialY;
            private float initialTouchX;
            private float initialTouchY;
            private long touchStartTime;

            private long lastClickTime = 0;
            private static final long CLICK_DELAY = 800; // ms

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // Save initial touch position
                        if (floatingView == null || floatingParent == null) return false;
                        initialX = floatingView.getX();
                        initialY = floatingView.getY();
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        touchStartTime = System.currentTimeMillis();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        // Update position while dragging
                        if (floatingView == null || floatingParent == null) return false;
                        float newX = initialX + (event.getRawX() - initialTouchX);
                        float newY = initialY + (event.getRawY() - initialTouchY);

                        // clamp inside parent
                        float maxX = Math.max(0, floatingParent.getWidth() - floatingView.getWidth());
                        float maxY = Math.max(0, floatingParent.getHeight() - floatingView.getHeight());
                        if (newX < 0) newX = 0;
                        if (newX > maxX) newX = maxX;
                        if (newY < 0) newY = 0;
                        if (newY > maxY) newY = maxY;

                        floatingView.setX(newX);
                        floatingView.setY(newY);
                        return true;

                    case MotionEvent.ACTION_UP:
                        if (floatingView == null || floatingParent == null) return false;

                        float dx = event.getRawX() - initialTouchX;
                        float dy = event.getRawY() - initialTouchY;
                        long clickDuration = System.currentTimeMillis() - touchStartTime;

                        if (Math.abs(dx) < 10 && Math.abs(dy) < 10 && clickDuration < 200) {

                            long currentTime = System.currentTimeMillis();

                            // ✅ Prevent fast multiple clicks
                            if (currentTime - lastClickTime < CLICK_DELAY) {
                                return true;
                            }
                            lastClickTime = currentTime;

                            FragmentManager fm = ((FragmentActivity) activity).getSupportFragmentManager();

                            // ✅ Prevent multiple BottomSheets
                            Fragment existing = fm.findFragmentByTag("GameListBottomSheet");
                            if (existing != null && existing.isAdded()) {
                                return true;
                            }

                            if (!fm.isStateSaved()) {
                                if (NetworkReceiver.isConnected()) {
                                    if (GetSet.isLogged()) {

                                        GameListBottomSheetFragment bottomSheet = new GameListBottomSheetFragment();
                                        bottomSheet.show(fm, "GameListBottomSheet");

                                    } else {
                                        CommonFun.INSTANCE.showLoginBottomsheet(
                                                applicationContext,
                                                fm,
                                                TAG,
                                                new Function0<Unit>() {
                                                    @Override
                                                    public Unit invoke() {
                                                        Log.e(TAG, "invoke: ::::::Login Main2");
                                                        return null;
                                                    }
                                                });
                                    }
                                } else {
                                    Toast.makeText(v.getContext(), R.string.connectivity_loss, Toast.LENGTH_SHORT).show();
                                }
                            }
                        } else {
                            // --- SNAP WITH ANIMATION ---
                            int screenWidth = floatingParent.getWidth();
                            int screenHeight = floatingParent.getHeight();
                            int viewWidth = floatingView.getWidth();
                            int viewHeight = floatingView.getHeight();

                            // Decide target X (left or right)
                            float targetX;
                            if (floatingView.getX() + viewWidth / 2f >= screenWidth / 2f) {
                                targetX = screenWidth - viewWidth; // snap right
                            } else {
                                targetX = 0f; // snap left
                            }

                            // Clamp Y inside screen
                            float clampedY = floatingView.getY();
                            if (clampedY < 0) clampedY = 0;
                            if (clampedY > screenHeight - viewHeight) clampedY = screenHeight - viewHeight;
                            floatingView.setY(clampedY);

                            // Animate X movement
                            final View snapView = floatingView;
                            ValueAnimator animator = ValueAnimator.ofFloat(snapView.getX(), targetX);
                            animator.setDuration(350); // smooth 300ms
                            animator.addUpdateListener(animation -> {
                                float x = (float) animation.getAnimatedValue();
                                if (snapView.getParent() != null) {
                                    snapView.setX(x);
                                }
                            });
                            animator.start();
                        }
                        return true;
                }
                return false;
            }
        });

    }

    public static void removeFloatingIcon() {
        if (floatingView != null && floatingParent != null) {
            try {
                floatingParent.removeView(floatingView);
                floatingView = null;
                floatingParent = null;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    boolean success = deleteDir(new File(dir, child));
                    if (!success) {
                        return false;
                    }
                }
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        }
        return false;
    }

    public static String getDeviceId(Context context) {
        return Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ANDROID_ID);
    }


    private void initMeisheSDK() {

        try {

            String licensePath = "assets:/36034-1874-da643cef398fe434e79c802f93fabeb0.lic";

            NvsStreamingContext context = NvsStreamingContext.init(
                    this,
                    licensePath,
                    NvsStreamingContext.STREAMING_CONTEXT_FLAG_SUPPORT_4K_EDIT
            );

            if (context == null) {
                Log.e("MEISHE", "❌Meishe SDK init failed");
                Log.e("LICENSE_CHECK", "❌ NvsStreamingContext License: INVALID");
            } else {
                Log.d("MEISHE", "✅Meishe SDK initialized successfully");
                Log.d("LICENSE_CHECK", "✅ Effect License: VALID");
            }

        } catch (Exception e) {
            Log.e("MEISHE", "Init error: " + e.getMessage());
        }
    }

    // @Override
    // public void onTerminate() {
    // super.onTerminate();
    // if (floatingView != null) {
    // windowManager.removeView(floatingView);
    // }
    // }
}
