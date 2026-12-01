package com.cashgate.chobi.chobi;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.POST_NOTIFICATIONS;
import static android.Manifest.permission.READ_MEDIA_AUDIO;
import static android.Manifest.permission.READ_MEDIA_IMAGES;
import static android.Manifest.permission.READ_MEDIA_VIDEO;
import static android.Manifest.permission.READ_PHONE_STATE;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.os.Build.VERSION.SDK_INT;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.hardware.fingerprint.FingerprintManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.provider.Settings;
import android.provider.Settings.Secure;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.viewpager.widget.ViewPager;

import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.ChooseLiveTypeActivity;
import com.cashgate.chobi.Zego.Screenshare.GameScreenShareActivity;
import com.cashgate.chobi.Zego.Screenshare.LiveScreenShareActivity;
import com.cashgate.chobi.Zego.Screenshare.ScreenShareSwipeLiveActivity;
import com.cashgate.chobi.Zego.TokenResponse;
import com.cashgate.chobi.Zego.liveaudioroom.AudioRoomListActivity;
import com.cashgate.chobi.Zego.liveaudioroom.AudioSwipeLiveActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.SwipeLiveActivity;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.addon.livestream.PlayerActivity;
import com.cashgate.chobi.addon.livestream.StreamListFragment;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.home.CustomViewPager;
import com.cashgate.chobi.chobi.home.HomeFragment;
import com.cashgate.chobi.chobi.home.eventbus.FollowingSwipePrevent;
import com.cashgate.chobi.chobi.joysdk.JoyGameWebActivity;
import com.cashgate.chobi.chobi.profile.NewProfileFragment;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.chobi.search.SearchFragment;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.external.MediaPlayerUtils;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.OkayCancelCallback;
import com.cashgate.chobi.helper.PermissionsUtils;
import com.cashgate.chobi.helper.callback.CompositeOnNetworkChangedListener;
import com.cashgate.chobi.helper.callback.FingerPrintCallBack;
import com.cashgate.chobi.model.AddDeviceRequest;
import com.cashgate.chobi.model.AdminMessageResponse;
import com.cashgate.chobi.model.ChatResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.ReferFriendResponse;
import com.cashgate.chobi.model.SignInRequest;
import com.cashgate.chobi.model.SignInResponse;
import com.cashgate.chobi.model.event.FollowingScrollEvent;
import com.cashgate.chobi.model.event.ForYouScrollEvent;
import com.cashgate.chobi.model.event.GetProfileEvent;
import com.cashgate.chobi.model.event.GetSearchEvent;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.InfoUtils;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.Util;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.api.CommonApi;
import com.cashgate.chobi.view.CustomGameView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;

import org.greenrobot.eventbus.EventBus;
import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")
public class MainActivity extends BaseFragmentActivity /*implements OSSubscriptionObserver*/ {
    private static final int PERMISSIONS_REQUEST_CODE_STORAGE = 0x2;
    private static final String TAG = MainActivity.class.getSimpleName();
    private static final int REQUEST_PERMISSION = 101;

    CoordinatorLayout parentLay;
    public CustomViewPager viewPager;
    BottomNavigationView bottomNavigation;
    RelativeLayout splashLay;
    ImageView menuAddStory;

    NewProfileFragment profileFragment;
    HomeFragment homeFragment;
    SearchFragment searchFragment;
    StreamListFragment streamListFragment;
    ChatFragment chatFragment;
    com.cashgate.chobi.chobi.notification.NotificationFragment notificationFragment;
    public String[] permissionArray;
    private MenuItem prevMenuItem;
    private ApiInterface apiInterface;
    DialogProfile profileDialog;
    DialogProfileImage imageDialog;
    DialogFreeGems gemsDialog;
    DialogInterest interestDialog;
    private ActivityResultLauncher<String[]> galleryResultLauncher;
    boolean doubleBackToExit = false;
    Handler onlineHandler = new Handler();
    int delay = 5000; //milliseconds
    private int previousPosition;
    DBHelper dbHelper;
    List<String> skuList = new ArrayList<>();
    private String from = null, scope = null;
    private BiometricPrompt.PromptInfo promptInfo;
    private ExecutorService executor;
    private BiometricPrompt biometricPrompt;
    private KeyStore mKeyStore;
    private KeyGenerator mKeyGenerator;
    Cipher defaultCipher;
    Cipher cipherNotInvalidated;
    private AppUtils appUtils;

    SignInRequest signUpRequest;

    Boolean isSettinsIn = false;
    Boolean isAutoStartIn = false;
    Boolean checkpostpermission = false;

    private boolean isOverlayPermissionRequested = false;

    SharedPreferences pref;
    SharedPreferences.Editor editor;

    CustomGameView customGameView;

    public CompositeOnNetworkChangedListener compositeOnNetworkChangedListener = new CompositeOnNetworkChangedListener();

    Runnable onlineRunnable = new Runnable() {
        @Override
        public void run() {
            if (NetworkReceiver.isConnected()) {
                JSONObject jsonObject = new JSONObject();
                try {
                    jsonObject.put(Constants.TAG_TYPE, Constants.TAG_UPDATE_LIVE);
                    jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                    jsonObject.put(Constants.TAG_TIMESTAMP, AppUtils.getCurrentUTCTime(getApplicationContext()));
                    AppWebSocket.getInstance(MainActivity.this).send(jsonObject.toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            onlineHandler.postDelayed(onlineRunnable, delay);
        }
    };


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        /*getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);*/

       // WindowCompat.setDecorFitsSystemWindows(getWindow(), true);

        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancelAll();
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        appUtils = new AppUtils(this);
        executor = Executors.newSingleThreadExecutor();
//        ZEGOLiveStreamingManager.getInstance().init();
        Log.d(TAG, "onCreate12: "+ AdminData.api_key );
        StrictMode.ThreadPolicy policy = new
                StrictMode.ThreadPolicy.Builder().permitAll().build();
        StrictMode.setThreadPolicy(policy);
        overridePendingTransition(0, 0);
        setContentView(R.layout.activity_main);

        Window window = getWindow();
       // com.cashgate.chobi.addon.livestream.external.utils.Constants.ROOM_NOT_EXIST = false;
       // Log.e("Mainactivity : " , com.cashgate.chobi.addon.livestream.external.utils.Constants.ROOM_NOT_EXIST +"TEST");
// Tells Android: "I'll handle padding and bar styling myself"
        WindowCompat.setDecorFitsSystemWindows(window, false);

// Set your custom color (use from colors.xml or hardcoded)
        int customColor = ContextCompat.getColor(this, R.color.surface_color);

// Apply custom color to status and navigation bars
        window.setStatusBarColor(customColor);
        window.setNavigationBarColor(customColor);

// Ensure icons on status/nav bars are white (dark background)
        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(window, window.getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);

/*// OPTIONAL: Fix BottomNavigationView shifting with inset
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (view, insets) -> {
            int bottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            view.setPadding(0, 0, 0, bottom);
            return insets;
        });*/

        findViews();


        /*Window window = getWindow();

        // Edge-to-edge layout
        WindowCompat.setDecorFitsSystemWindows(window, false);

        // Set dark background for status and navigation bars
        window.setStatusBarColor(Color.parseColor("#181A20"));
        window.setNavigationBarColor(Color.parseColor("#181A20"));

        // Set white icons for status and nav bars
        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(window, window.getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);

        // Handle insets for BottomNavigationView
        ViewCompat.setOnApplyWindowInsetsListener(bottomNavigation, (view, insets) -> {
            int bottomInset = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            view.setPadding(0, 5, 0, 0);
            return insets;
        });*/
        if(GetSet.isLogged()) {
            dbHelper = DBHelper.getInstance(this);
            checkUserIsActive();
            updateWatchCount();
            signInZEGOSDK(com.cashgate.chobi.addon.livestream.external.utils.GetSet.getUserId(), com.cashgate.chobi.addon.livestream.external.utils.GetSet.getUserName(),(err, msg)->{
                Log.e(TAG, "onClick: ::::::StreamList ZEGo login :::"+err+"::::"+msg );
            });

            sendPing();
            getstreamToken();

            Log.e(TAG, "onResume: :::::::hellow "+SharedPref.getBoolean(SharedPref.IS_LOGGED,false)+"   "+GetSet.isLogged() );
            checkUserDetails();
        }

        setupCustomViewPager(viewPager);
/*

        HttpChannelAuthorizer channelAuthorizer = new HttpChannelAuthorizer(com.cashgate.chobi.addon.livestream.external.utils.Constants.PUSHER_AUTH_URL);
        PusherOptions options = new PusherOptions()
                */
/*.setCluster("mt1")*//*

                .setChannelAuthorizer(channelAuthorizer);

        new Pusher(com.cashgate.chobi.addon.livestream.external.utils.Constants.PUSHER_KEY, options);
*/

        final String token = DevicePref.getInstance(getApplicationContext()).getDeviceToken();
        @SuppressLint("HardwareIds") final String deviceId = Secure.getString(getApplicationContext().getContentResolver(), Secure.ANDROID_ID);
        /*Logging.i(TAG, "onCreate: " + token);
        Logging.i(TAG, "onCreate: " + deviceId);*/
        registerNetworkReceiver();

        if (getIntent().hasExtra(Constants.NOTIFICATION)) {
            from = getIntent().getStringExtra(Constants.NOTIFICATION);
            if (getIntent().hasExtra(Constants.TAG_SCOPE)) {
                scope = getIntent().getStringExtra(Constants.TAG_SCOPE);
            }
            if (getIntent().getBooleanExtra(Constants.TAG_FROM_FOREGROUND, false)) {
                checkFromNotification();
            } else {
                if (App.isAppOpened) {
                    checkFromNotification();
                } else {
                    if (SharedPref.getBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false) && appUtils.checkIsDeviceEnabled(this)) {
                        splashLay.setVisibility(View.VISIBLE);
                        bottomNavigation.setVisibility(View.INVISIBLE);
                        checkFingerPrintEnabled();
                    } else {
                        SharedPref.putBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false);
                        checkFromNotification();
                    }
                }
            }
            if (from.equals("gift")) {
                viewPager.setCurrentItem(3);
            }
        } else if (getIntent().hasExtra(Constants.TAG_FROM)) {
           /* if (getIntent().getStringExtra(Constants.TAG_FROM).equals(Constants.TAG_LIVE)) {
                getStreamDetails(getIntent().getStringExtra(StreamConstants.TAG_STREAM_NAME));
            }*/
            if (getIntent().getStringExtra(Constants.TAG_FROM).equals(Constants.TAG_PROFILE)) {
                bottomNavigation.setSelectedItemId(R.id.menuProfile);
            }else if (getIntent().getStringExtra(Constants.TAG_FROM).equals("checkLink")) {
                Intent intent = new Intent(this, OthersProfileActivity.class);
                intent.putExtra(Constants.TAG_FROM, "checkLink");
                intent.putExtra(Constants.TAG_USER_NAME, getIntent().getStringExtra(Constants.TAG_USER_NAME));
                intent.putExtra(Constants.TAG_USER_ID, getIntent().getStringExtra(Constants.TAG_USER_ID));
                startActivity(intent);
            }
        }

//        OneSignal.addSubscriptionObserver(this);
/*
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivityForResult(intent, 0);
            }//        showProfileDialog();
        }
*/
//        showGemsDialog();
//        showProfileImageDialog();
//        showInterest();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          /*  if (ActivityCompat.checkSelfPermission(getApplicationContext(), CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(getApplicationContext(), RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(MainActivity.this, new String[]{
                                CAMERA, READ_MEDIA_AUDIO, READ_MEDIA_IMAGES, RECORD_AUDIO, READ_MEDIA_VIDEO},
                        PERMISSIONS_REQUEST_CODE_STORAGE);
            }*/

            if(ContextCompat.checkSelfPermission(getApplicationContext(), CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(getApplicationContext(), RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(), READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(getApplicationContext(), READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED)
            {
                if(ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE))
                {

                }
                else
                {
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{
                            CAMERA, READ_MEDIA_AUDIO, READ_MEDIA_IMAGES, RECORD_AUDIO, READ_MEDIA_VIDEO,READ_PHONE_STATE},REQUEST_PERMISSION);
                }
            }
            else {
                requestStoragePermission();

            }
        } else if (ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(MainActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // Permissions have not been granted, so request them
            ActivityCompat.requestPermissions(MainActivity.this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQUEST_CODE_STORAGE);
        } else {
            //permissions already there
        }



    }

    private  void requestStoragePermission()
    {
        if(ActivityCompat.shouldShowRequestPermissionRationale(this, CAMERA))
        {
            new AlertDialog.Builder(this)
                    .setTitle("Permission Needed")
                    .setMessage("Permission is needed to access files from your device...")
                    .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions(MainActivity.this,new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},REQUEST_PERMISSION);
                        }
                    })
                    .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    }).create().show();
        }
        else
        {
            ActivityCompat.requestPermissions(this,new String[]{CAMERA},REQUEST_PERMISSION);
        }
    }

    private void initZEGOExpressSDK() {
        // ExpressManager.getInstance().createEngine(getApplication(), AppCenter.appID);
//        ZEGOSDKManager.getInstance().initSDK(getApplication(), ZEGOSDKKeyCenter.appID, ZEGOSDKKeyCenter.appSign);
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        //Aug4
        if (!TextUtils.isEmpty(userID)) {
        ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
    }}


    private void getstreamToken() {
        Call<TokenResponse> call = apiInterface.getStreamToken(GetSet.getUserId());
        call.enqueue(new Callback<TokenResponse>() {
            @Override
            public void onResponse(Call<TokenResponse> call, Response<TokenResponse> response) {
                TokenResponse tokenResponse = response.body();
                Log.e(TAG, "streamToken : " + new Gson().toJson(response.body()));
                if (tokenResponse!=null) {
                    GetSet.setStreamToken(tokenResponse.getStream_token());
                }
            }

            @Override
            public void onFailure(Call<TokenResponse> call, Throwable t) {

            }
        });
    }

    public void enablePostNotification(){
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(MainActivity.this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                if (!checkpostpermission) {
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{
                            android.Manifest.permission.POST_NOTIFICATIONS}, 103);
                }

                Log.e("Notification permission","enablePostNotification true--");
            }else{
            }
            /*if(ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.this, Manifest.permission.POST_NOTIFICATIONS))
            {
                openPermissionDialog();
            }
            else
            {
                ActivityCompat.requestPermissions(MainActivity.this, new String[]{
                        android.Manifest.permission.POST_NOTIFICATIONS},103);
            }*/
        }else {
            Log.e("Notification permission","enablePostNotification False");
        }

    }


    private void openPermissionDialog() {
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this);
        builder.setMessage("Allow Notifications permission");
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                Intent settingsIntent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                startActivity(settingsIntent);
            }
        });
        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();
        dialog.setCancelable(false);
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }


    private void findViews() {
        parentLay = findViewById(R.id.parentLay);
        viewPager = findViewById(R.id.fragment_home_viewpager);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        splashLay = findViewById(R.id.splashLay);
        menuAddStory = findViewById(R.id.menuAddStory);

        //Adding Game View CallBack
        customGameView = findViewById(R.id.custom_game_view);
        customGameView.setCallBack(() -> {
            openGameWebView(this);
            return null;
        });

        galleryResultLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {
                    if (homeFragment != null && homeFragment.homeForYou != null)
                        homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
                   /* Intent newIntent = new Intent(MainActivity.this, CameraActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                    animateZoom(MainActivity.this);*/
                    Intent newIntent = new Intent(MainActivity.this, CameraLiveChooserActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(MainActivity.this, x.getKey())) {
                                galleryResultLauncher.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                openPermissionsDialog(MainActivity.this, new OkayCancelCallback() {
                                    @Override
                                    public void onOkayClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, MainActivity.this.getString(R.string.need_video_permission_to_access));
                            }
                            break;
                        }
                    }
                }

            }
        });


    }

    public static void openPermissionsDialog(Context mContext, OkayCancelCallback callback, String description) {
        new AlertDialog.Builder(mContext)
                .setMessage(description)
                .setPositiveButton(mContext.getString(R.string.okay), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        callback.onOkayClicked("");
                        dialog.dismiss();
                    }
                })
                .setNegativeButton(mContext.getString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        callback.onCancelClicked("");
                        dialog.cancel();
                    }
                })
                .create()
                .show();
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 || requestCode == 101) {
            if (checkPermissions(permissions, MainActivity.this)) {
                //  ImagePicker.pickImage(this, getString(R.string.select_your_image));
            } else {
                if (checkPermissions(permissions, MainActivity.this)) {
                    ActivityCompat.requestPermissions(MainActivity.this, permissions, 100);
                } else {
                    Toast.makeText(getApplicationContext(), getString(R.string.need_permission_to_access), Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getPackageName(), null);
                    intent.setData(uri);
                    intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    startActivityForResult(intent, 100);
                }
            }
        }else if (requestCode == 103) {
            if (checkPermissions(permissions, MainActivity.this)) {
                Log.e("Notification permission","enablePostNotification False--1");

                //  ImagePicker.pickImage(this, getString(R.string.select_your_image));
            } else if (Build.VERSION.SDK_INT >= 33) {
                if(shouldShowRequestPermissionRationale(POST_NOTIFICATIONS)){
                    checkpostpermission = true;
                    Log.e("Notification permission","enablePostNotification False--2");
                    openPermissionDialog();
                }
            }
        }
        switch (requestCode) {
            case 11:
                if ((grantResults.length > 0) && (grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                    //TODO
                }
                break;

            default:
                break;
        }
    }

    private boolean checkPermissions(String[] permissionList, MainActivity activity) {
        boolean isPermissionsGranted = false;
        for (String permission : permissionList) {
            if (ContextCompat.checkSelfPermission(activity, permission) == PackageManager.PERMISSION_GRANTED) {
                isPermissionsGranted = true;
            } else {
                isPermissionsGranted = false;
                break;
            }
        }
        return isPermissionsGranted;
    }

    private boolean shouldShowRationale(String[] permissions, MainActivity activity) {
        boolean showRationale = false;
        for (String permission : permissions) {
            if (ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)) {
                showRationale = true;
            } else {
                showRationale = false;
                break;
            }
        }
        return showRationale;
    }

/*    @Override
    public void onAttachFragment(@NonNull Fragment fragment) {
        super.onAttachFragment(fragment);
    }*/

    private void checkFromNotification() {
       /* if(!TAG_STREAM_HOST) {*/
            App.isAppOpened = true;
            splashLay.setVisibility(View.GONE);
            bottomNavigation.setVisibility(View.VISIBLE);
            switch (from) {
                case Constants.TAG_FOLLOW: {
                    Intent profileIntent = new Intent(getApplicationContext(), OthersProfileActivity.class);
                    profileIntent.putExtra(Constants.TAG_USER_ID, getIntent().getStringExtra(Constants.TAG_PARTNER_ID));
                    profileIntent.putExtra(Constants.TAG_USER_IMAGE, getIntent().getStringExtra(Constants.TAG_PARTNER_IMAGE));
                    profileIntent.putExtra(Constants.TAG_FROM, Constants.NOTIFICATION);
                    startActivity(profileIntent);
                    break;
                }
                case Constants.TAG_PROFILE: {
                    Intent profileIntent = new Intent(getApplicationContext(), ChatActivity.class);
                    profileIntent.putExtra(Constants.TAG_PARTNER_ID, getIntent().getStringExtra(Constants.TAG_PARTNER_ID));
                    profileIntent.putExtra(Constants.TAG_PARTNER_NAME, getIntent().getStringExtra(Constants.TAG_PARTNER_NAME));
                    profileIntent.putExtra(Constants.TAG_PARTNER_IMAGE, getIntent().getStringExtra(Constants.TAG_PARTNER_IMAGE));
                    startActivity(profileIntent);
                    break;
                }
                case Constants.TAG_ADMIN: {
                    Intent profileIntent = new Intent(getApplicationContext(), ChatActivity.class);
                    ChatResponse adminChat = dbHelper.getAdminChat(GetSet.getUserId());
                    profileIntent.putExtra(Constants.TAG_FROM, Constants.TAG_ADMIN);
                    profileIntent.putExtra(Constants.TAG_PARTNER_NAME, adminChat.getUserName());
                    startActivity(profileIntent);
                    break;
                }
                case Constants.TAG_NOTIFICATION_PAGE:
                    if (scope != null) {
                        final Pattern mainLaunchPattern = Pattern.compile("like|gift|comment|mention|follow");
                        if (scope.matches(mainLaunchPattern.pattern())) {
                            bottomNavigation.setSelectedItemId(R.id.menuChat);
                            startActivity(new Intent(MainActivity.this,NotificationFragment.class));
                        } else if (scope.equals(Constants.TAG_FOLLOWER_ON_LIVE)) {
                            Intent intent = new Intent(this, SingleVideoActivity.class);
                            intent.putExtra(Constants.TAG_VIDEO_ID, getIntent().getStringExtra(Constants.TAG_VIDEO_ID));
                            intent.putExtra(Constants.TAG_NAME, getIntent().getStringExtra(Constants.TAG_NAME));
                            intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, "");
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                            startActivity(intent);
                        }
                    }
                    //startActivity(new Intent(MainActivity.this, NotificationActivity.class));
                    break;
           /* case Constants.TAG_LIVE: {
                Intent intent = new Intent(this, StreamListActivity.class);
                intent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                intent.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                intent.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                intent.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                startActivity(intent);
                break;
            }*/
                case Constants.TAG_LIVE: {
                    if (App.getCurrentActivity() != null && App.getCurrentActivity() instanceof PkLiveStreamingActivity) {
                        Intent intent = new Intent("switchLive");
                        // You can add extra data to the intent if needed
                        // intent.putExtra("key", "value");
                        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
                    }

                    getStreamDetails(getIntent().getStringExtra(StreamConstants.TAG_STREAM_NAME) , getIntent().getStringExtra("stream_type"));
                    break;
                }
            }
        //}
       /* App.isAppOpened = true;
        splashLay.setVisibility(View.GONE);
        bottomNavigation.setVisibility(View.VISIBLE);
        switch (from) {
            case Constants.TAG_FOLLOW: {
                Intent profileIntent = new Intent(getApplicationContext(), OthersProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_USER_ID, getIntent().getStringExtra(Constants.TAG_PARTNER_ID));
                profileIntent.putExtra(Constants.TAG_USER_IMAGE, getIntent().getStringExtra(Constants.TAG_PARTNER_IMAGE));
                profileIntent.putExtra(Constants.TAG_FROM, Constants.NOTIFICATION);
                startActivity(profileIntent);
                break;
            }
            case Constants.TAG_PROFILE: {
                Intent profileIntent = new Intent(getApplicationContext(), ChatActivity.class);
                profileIntent.putExtra(Constants.TAG_PARTNER_ID, getIntent().getStringExtra(Constants.TAG_PARTNER_ID));
                profileIntent.putExtra(Constants.TAG_PARTNER_NAME, getIntent().getStringExtra(Constants.TAG_PARTNER_NAME));
                profileIntent.putExtra(Constants.TAG_PARTNER_IMAGE, getIntent().getStringExtra(Constants.TAG_PARTNER_IMAGE));
                startActivity(profileIntent);
                break;
            }
            case Constants.TAG_ADMIN: {
                Intent profileIntent = new Intent(getApplicationContext(), ChatActivity.class);
                ChatResponse adminChat = dbHelper.getAdminChat(GetSet.getUserId());
                profileIntent.putExtra(Constants.TAG_FROM, Constants.TAG_ADMIN);
                profileIntent.putExtra(Constants.TAG_PARTNER_NAME, adminChat.getUserName());
                startActivity(profileIntent);
                break;
            }
            case Constants.TAG_NOTIFICATION_PAGE:
                if (scope != null) {
                    final Pattern mainLaunchPattern = Pattern.compile("like|gift|comment|mention|follow");
                    if (scope.matches(mainLaunchPattern.pattern())) {
                        bottomNavigation.setSelectedItemId(R.id.menuChat);
                        startActivity(new Intent(MainActivity.this,NotificationFragment.class));
                    } else if (scope.equals(Constants.TAG_FOLLOWER_ON_LIVE)) {
                        Intent intent = new Intent(this, SingleVideoActivity.class);
                        intent.putExtra(Constants.TAG_VIDEO_ID, getIntent().getStringExtra(Constants.TAG_VIDEO_ID));
                        intent.putExtra(Constants.TAG_NAME, getIntent().getStringExtra(Constants.TAG_NAME));
                        intent.putExtra(Constants.TAG_VIDEO_THUMBANIL, "");
                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE);
                        startActivity(intent);
                    }
                }
                //startActivity(new Intent(MainActivity.this, NotificationActivity.class));
                break;
           *//* case Constants.TAG_LIVE: {
                Intent intent = new Intent(this, StreamListActivity.class);
                intent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                intent.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                intent.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                intent.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                startActivity(intent);
                break;
            }*//*
            case Constants.TAG_LIVE: {
                if (App.getCurrentActivity() != null && App.getCurrentActivity() instanceof PkLiveStreamingActivity) {
                    Intent intent = new Intent("switchLive");
                    // You can add extra data to the intent if needed
                    // intent.putExtra("key", "value");
                    LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
                }

                getStreamDetails(getIntent().getStringExtra(StreamConstants.TAG_STREAM_NAME));
                break;
            }
        }*/
    }

    private void checkUserIsActive() {
        Call<HashMap<String, String>> call = apiInterface.isActive(GetSet.getUserId());
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<HashMap<String, String>> call, @NotNull Response<HashMap<String, String>> response) {
                HashMap<String, String> Response = response.body();

                Timber.i("checkUserIsActive=> %s", new Gson().toJson(response.body()));

                if (response.isSuccessful()) {
                    if (Objects.requireNonNull(Response.get(Constants.TAG_STATUS)).equals(Constants.TAG_FALSE)) {

                        App.makeToast(getString(R.string.account_deactivated_by_admin));
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(MainActivity.this).clearDB();
                     /*   Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                        startActivity(intent);
                        finish();*/
                    }
                }
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

            }
        });
    }

    @SuppressLint("NonConstantResourceId")
    private void setupCustomViewPager(CustomViewPager viewPager) {
        bottomNavigation.setItemIconTintList(null);
        bottomNavigation.getMenu().clear();
        bottomNavigation.inflateMenu(R.menu.fundoo_home_menu);
        viewPager.setOffscreenPageLimit(1);

        MainPagerAdapter adapter = new MainPagerAdapter(getSupportFragmentManager(), this);

        viewPager.setAdapter(adapter);
        setLivzaNavigation(0);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                Timber.d("onPageSelected: %d", position);
                switch (position) {
                    case 0:
                        Log.e(TAG, "getItem: ::::crash issue 11" );
                        // Resume video play screen
                        if (homeFragment != null) {
                            if (homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 0) {
                                if (homeFragment.homeForYou != null)
                                    homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(true);
                            } else if (GetSet.isLogged()&&homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 1) {
                                if (homeFragment.homeFollowing != null)
                                    homeFragment.homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setPlayControl(true);
                            }
                        }
                        break;
                    case 3:
                    case 4:
                        Log.e(TAG, "getItem: ::::crash issue 12" );
                        //resetTyping();
                        pauseVideoPlayed();
                        break;
                    case 1: Log.e(TAG, "getItem: ::::crash issue 13" );
                        pauseVideoPlayed();
                        //resetTyping();
                        break;
                    case 2: Log.e(TAG, "getItem: ::::crash issue 14" );
                        pauseVideoPlayed();
                        //resetTyping();
                        break;
                    default: Log.e(TAG, "getItem: ::::crash issue 15" );
                        break;
                }

                if (prevMenuItem != null)
                    prevMenuItem.setChecked(false);
                     bottomNavigation.getMenu().getItem(0).setChecked(false);
                    bottomNavigation.getMenu().getItem(position).setChecked(true);
                    prevMenuItem = bottomNavigation.getMenu().getItem(position);


                setLivzaNavigation(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });


        bottomNavigation.setOnItemSelectedListener(menuItem -> {
            int id =menuItem.getItemId();
            if (id == R.id.menuLive){
                customGameView.setVisibility(setGameViewVisibility(true));
                if (viewPager.getCurrentItem() == 0) {
                    if (homeFragment!=null&&homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 0) {
                        EventBus.getDefault().post(new ForYouScrollEvent(true));
                    } else if (GetSet.isLogged()&&homeFragment!=null&&homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 1) {
                        EventBus.getDefault().post(new FollowingScrollEvent(true));
                    }
                } else {
                    viewPager.setCurrentItem(0, false); // crash
                }
            }else {
                if(GetSet.isLogged()){
                    if (id == R.id.menuChannel){
                        if(AdminData.is_livestream.equals("0")){
                            Toast.makeText(this,getString(R.string.live_stream_service_unavailable),Toast.LENGTH_SHORT).show();
                        }else{
                        customGameView.setVisibility(setGameViewVisibility(true));
                        EventBus.getDefault().post(new FollowingSwipePrevent(true));
                            Intent intent = new Intent(this, ChooseLiveTypeActivity.class);
                            startActivity(intent);
                           // finish();

                           /* Intent intent = new Intent(this, SwipeLiveActivity.class);
                            //Intent intent = new Intent(this, AudioSwipeLiveActivity.class);
                            startActivity(intent);
                            finish();*/
                          //  showChooseTypeDialog();
                        }

                    }else if (id == R.id.menuProfile){
                        customGameView.setVisibility(setGameViewVisibility(true));
                     /*   if (viewPager.getAdapter() != null && viewPager.getAdapter().getCount() > 4) {
                            viewPager.setCurrentItem(4, false);
                        }*/

                        //sep1 newly added
                        try {
                            if (viewPager.getAdapter() != null && viewPager.getAdapter().getCount() > 4) {
                                viewPager.setCurrentItem(4, false);
                            }
                        } catch (IllegalStateException e) {
                            Log.w(TAG, "Tried to switch ViewPager page but fragment no longer exists", e);
                        }
                    }else if (id == R.id.menuChat){
                        customGameView.setVisibility(setGameViewVisibility(true));
//                ToastUtil.show(this,"This feature is under maintenance");
                        viewPager.setCurrentItem(3, false);
                    }else {

                    }
                }else{
                    CommonFun.INSTANCE.showLoginBottomsheet(
                            this,
                            getSupportFragmentManager(),
                            TAG,
                            new Function0<Unit>() {
                                @Override
                                public Unit invoke() {
                                    Log.e(TAG, "invoke: ::::::Login Main1" );
                                    return null;
                                }
                            }
                    );
                }
            }

            return false;
        });
    }


    /*private void resetTyping() {
        if (chatFragment != null) {
            dbHelper.updateChatsTyping();
            dbHelper.updateChatsOnline();
        }
    }*/

    @Override
    public void onNetworkChanged(boolean isConnected) {
        Timber.i("onNetworkChanged isConnected %s", isConnected);

        compositeOnNetworkChangedListener.onNetworkChanged(isConnected);

        AppUtils.showSnack(this, parentLay, isConnected);
//        CommonApi.getAppDefaultData(MainActivity.this);
        if (isConnected && GetSet.isIsLogged()) {
            AppWebSocket.mInstance = null;
            AppWebSocket.getInstance(MainActivity.this);
            onlineHandler.post(onlineRunnable);

        } else {
            onlineHandler.removeCallbacks(onlineRunnable);
            AppWebSocket.getInstance(this).disconnect();
        }

    }

    private void sendPing() {
        onlineHandler.post(onlineRunnable);
    }

    private void removePing() {
        onlineHandler.removeCallbacks(onlineRunnable);
    }

    public void onClickAddStory(View view) {
        if(GetSet.isLogged()) {
       /* try {
            if (homeFragment != null && homeFragment.homeForYou != null)
                homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
            Intent newIntent = new Intent(MainActivity.this, CameraActivity.class);
            startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
            animateZoom(MainActivity.this);
        } catch (Exception e) {
            Timber.i("Error onClickAddStory %s", e.getMessage());
        }*/

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionArray = PermissionsUtils.CAMERA_STORAGE_PERMISSION_V13;
                if (PermissionsUtils.checkPermissionsArray(permissionArray, MainActivity.this)) {
                    if (homeFragment != null && homeFragment.homeForYou != null)
                        homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
                /*    Intent newIntent = new Intent(MainActivity.this, CameraActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                    animateZoom(MainActivity.this);*/
                    Intent newIntent = new Intent(MainActivity.this, CameraLiveChooserActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                } else {
                    if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        galleryResultLauncher.launch(PermissionsUtils.CAMERA_STORAGE_PERMISSION_V13);
                    } else {
                        ActivityCompat.requestPermissions(MainActivity.this, permissionArray,
                                100);
                    }
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(MainActivity.this, RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{CAMERA, RECORD_AUDIO}, 100);
                } else {
                    if (homeFragment != null && homeFragment.homeForYou != null)
                        homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
                   /* Intent newIntent = new Intent(MainActivity.this, CameraActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                    animateZoom(MainActivity.this);*/
                    Intent newIntent = new Intent(MainActivity.this, CameraLiveChooserActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(MainActivity.this, RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{CAMERA, RECORD_AUDIO}, 100);
                } else {
                    if (homeFragment != null && homeFragment.homeForYou != null)
                        homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
                  /*  Intent newIntent = new Intent(MainActivity.this, CameraActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                    animateZoom(MainActivity.this);*/
                    Intent newIntent = new Intent(MainActivity.this, CameraLiveChooserActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                }
            } else {
                if (ContextCompat.checkSelfPermission(MainActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED
                        || ContextCompat.checkSelfPermission(MainActivity.this, RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(MainActivity.this, new String[]{CAMERA, RECORD_AUDIO}, 100);
                } else {
                    if (homeFragment != null && homeFragment.homeForYou != null)
                        homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
                    /*Intent newIntent = new Intent(MainActivity.this, CameraActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                    animateZoom(MainActivity.this);*/
                    Intent newIntent = new Intent(MainActivity.this, CameraLiveChooserActivity.class);
                    startActivityForResult(newIntent, Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE);
                }
            }

        }else CommonFun.INSTANCE.showLoginBottomsheet(this,getSupportFragmentManager(),TAG
                ,
                new Function0<Unit>() {
                    @Override
                    public Unit invoke() {
                        Log.e(TAG, "invoke: ::::::Login Main2" );
                        return null;
                    }
                });

    }

    public static void animateZoom(Context context) {
        ((Activity) context).overridePendingTransition(R.anim.anim_zoom_in, R.anim.anim_zoom_out);
    }


    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (!intent.hasExtra(Constants.NOTIFICATION)) {
            return;
        }
        from = intent.getStringExtra(Constants.NOTIFICATION);
        if (intent.hasExtra(Constants.TAG_SCOPE)) {
            scope = intent.getStringExtra(Constants.TAG_SCOPE);
        } else {
            scope = null;
        }
        if (intent.getBooleanExtra(Constants.TAG_FROM_FOREGROUND, false)) {
            checkFromNotification();
        } else if (App.isAppOpened) {
            checkFromNotification();
        } else {
            if (SharedPref.getBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false) && appUtils.checkIsDeviceEnabled(this)) {
                splashLay.setVisibility(View.VISIBLE);
                bottomNavigation.setVisibility(View.INVISIBLE);
                checkFingerPrintEnabled();
            } else {
                SharedPref.putBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false);
                checkFromNotification();
            }
        }
        if (from != null && from.equals("gift")) {
            viewPager.setCurrentItem(3, false);
        }
    }

    /*@Override
    public void onOSSubscriptionChanged(OSSubscriptionStateChanges osSubscriptionStateChanges) {
        if (!osSubscriptionStateChanges.getFrom().isSubscribed() &&
                osSubscriptionStateChanges.getTo().isSubscribed()) {
            if (osSubscriptionStateChanges.getTo().getUserId() != null) {
                oneSignalId = osSubscriptionStateChanges.getTo().getUserId();
                Log.i(TAG, "onOSSubscriptionChanged: " + oneSignalId);
            }
        }
    }*/

    public class MainPagerAdapter extends FragmentPagerAdapter {

        Activity activity;

        public MainPagerAdapter(FragmentManager fm, MainActivity mainActivity) {
            super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
            activity = mainActivity;
        }

        @Override
        public @NotNull Fragment getItem(int position) {
            switch (position) {

                case 0:
                default:
                    Log.e(TAG, "getItem: ::::crash issue 1" );
                    homeFragment = new HomeFragment();
                    return homeFragment;
                case 1:
                        Log.e(TAG, "getItem: ::::crash issue 21" );
                        streamListFragment = new StreamListFragment();
                        Bundle bundle = new Bundle();
                        bundle.putString(Constants.TAG_USER_ID, GetSet.getUserId());
                        bundle.putString(Constants.TAG_USER_NAME, GetSet.getName());
                        bundle.putString(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                        bundle.putString(Constants.TAG_TOKEN, GetSet.getAuthToken());
                        bundle.putString(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                        streamListFragment.setArguments(bundle);
                        return streamListFragment;
                case 2:

                case 3:
                        notificationFragment = new com.cashgate.chobi.chobi.notification.NotificationFragment();
                        return notificationFragment;
                case 4:
                        profileFragment = new NewProfileFragment();
                        Bundle profile = new Bundle();
                        profile.putString(Constants.TAG_USER_ID, GetSet.getUserId());
                        profile.putBoolean(Constants.TAG_EDIT, true);
                        profileFragment.setArguments(profile);
                        return profileFragment;
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void setLivzaNavigation(int position) {
        switch (position) {
            case 0:
                Log.e(TAG, "getItem: ::::crash issue 2" );
                bottomNavigation.setVisibility(View.VISIBLE);
                bottomNavigation.getMenu().findItem(R.id.menuLive).setIcon(getDrawable(R.drawable.new_btm_home_active));
                bottomNavigation.getMenu().findItem(R.id.menuChannel).setIcon(getDrawable(R.drawable.new_btm_discover_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuChat).setIcon(getDrawable(R.drawable.new_btm_chat_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuProfile).setIcon(getDrawable(R.drawable.new_btm_profile_inactive));
                break;
            case 1:
                Log.e(TAG, "getItem: ::::crash issue 3" );
                pauseVideoPlayed();
                bottomNavigation.setVisibility(View.VISIBLE);
                bottomNavigation.getMenu().findItem(R.id.menuLive).setIcon(getDrawable(R.drawable.new_btm_home_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuChannel).setIcon(getDrawable(R.drawable.new_btm_discover_active));
                bottomNavigation.getMenu().findItem(R.id.menuChat).setIcon(getDrawable(R.drawable.new_btm_chat_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuProfile).setIcon(getDrawable(R.drawable.new_btm_profile_inactive));
                break;
            case 2:
                Log.e(TAG, "getItem: ::::crash issue 4" );
                pauseVideoPlayed();
                bottomNavigation.setVisibility(View.GONE);
                break;
            case 3:
                Log.e(TAG, "getItem: ::::crash issue 5" );
                pauseVideoPlayed();
                bottomNavigation.setVisibility(View.VISIBLE);
                bottomNavigation.getMenu().findItem(R.id.menuLive).setIcon(getDrawable(R.drawable.new_btm_home_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuChannel).setIcon(getDrawable(R.drawable.new_btm_discover_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuChat).setIcon(getDrawable(R.drawable.new_btm_chat_active));
                bottomNavigation.getMenu().findItem(R.id.menuProfile).setIcon(getDrawable(R.drawable.new_btm_profile_inactive));
                break;
            case 4:
                Log.e(TAG, "getItem: ::::crash issue 6");
                pauseVideoPlayed();
                bottomNavigation.setVisibility(View.VISIBLE);
                bottomNavigation.getMenu().findItem(R.id.menuLive).setIcon(getDrawable(R.drawable.new_btm_home_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuChannel).setIcon(getDrawable(R.drawable.new_btm_discover_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuChat).setIcon(getDrawable(R.drawable.new_btm_chat_inactive));
                bottomNavigation.getMenu().findItem(R.id.menuProfile).setIcon(getDrawable(R.drawable.new_btm_profile_active));
                break;
        }
        changesStatusBarColor((position==4||position==3||position==1));
    }


    public void checkFingerPrintEnabled() {
        if (SharedPref.getBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false) && appUtils.checkIsDeviceEnabled(this)) {
            try {
                mKeyStore = KeyStore.getInstance("AndroidKeyStore");
            } catch (KeyStoreException e) {
                throw new RuntimeException("Failed to get an instance of KeyStore", e);
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    mKeyGenerator = KeyGenerator
                            .getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
                }
            } catch (NoSuchAlgorithmException | NoSuchProviderException e) {
                throw new RuntimeException("Failed to get an instance of KeyGenerator", e);
            }

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    defaultCipher = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                            + KeyProperties.BLOCK_MODE_CBC + "/"
                            + KeyProperties.ENCRYPTION_PADDING_PKCS7);
                    cipherNotInvalidated = Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                            + KeyProperties.BLOCK_MODE_CBC + "/"
                            + KeyProperties.ENCRYPTION_PADDING_PKCS7);
                }
            } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
                throw new RuntimeException("Failed to get an instance of Cipher", e);
            }

            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (BiometricManager.from(this).canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    createKey(Constants.DEFAULT_KEY_NAME, true);
                    createKey(Constants.KEY_NAME_NOT_INVALIDATED, false);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    openBioMetricDialog();
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    openFingerPrintDialog();
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                FingerprintManager fingerprintManager = getSystemService(FingerprintManager.class);

                if (fingerprintManager != null && fingerprintManager.hasEnrolledFingerprints()) {
                    createKey(Constants.DEFAULT_KEY_NAME, true);
                    createKey(Constants.KEY_NAME_NOT_INVALIDATED, false);
                    openFingerPrintDialog();
                } else if (km != null && km.isKeyguardSecure()) {
                    Intent i = km.createConfirmDeviceCredentialIntent(getString(R.string.authentication_required), getString(R.string.password));
                    startActivityForResult(i, Constants.DEVICE_LOCK_REQUEST_CODE);
                } else {
                    checkFromNotification();
                }
            }
        } else {
            SharedPref.putBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false);
            checkFromNotification();
        }
    }

    private void openBioMetricDialog() {
        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Log.i(TAG, "onAuthenticationError: " + errorCode);
                if (errorCode == 7) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            App.makeToast(getString(R.string.too_many_attempts));
                            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
                            if (km != null && km.isKeyguardSecure()) {
                                Intent i = km.createConfirmDeviceCredentialIntent(getString(R.string.authentication_required), getString(R.string.password));
                                startActivityForResult(i, Constants.DEVICE_LOCK_REQUEST_CODE);
                            }
                        }
                    });
                } else if (errorCode == 13) {
                    Logging.i(TAG, "onAuthenticationError: " + "Cancel");
                }
                finish();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        checkFromNotification();
                    }
                });
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(R.string.security))
                .setSubtitle("")
                .setDescription(getString(R.string.touch_fingerprint_description))
                .setNegativeButtonText(getString(R.string.cancel))
                .build();
        biometricPrompt.authenticate(promptInfo);


    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void openFingerPrintDialog() {
        FingerprintManager fingerprintManager = getSystemService(FingerprintManager.class);
        if (fingerprintManager != null && !fingerprintManager.hasEnrolledFingerprints()) {
            checkFromNotification();
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                initCipher(defaultCipher, Constants.DEFAULT_KEY_NAME);
            }
            DialogFingerPrint dialogFingerPrint = new DialogFingerPrint();
            dialogFingerPrint.setContext(MainActivity.this);
            dialogFingerPrint.setCallBack(new FingerPrintCallBack() {
                @Override
                public void onPurchased(boolean withFingerprint, @Nullable FingerprintManager.CryptoObject cryptoObject) {
                    if (withFingerprint) {
                        // If the user has authenticated with fingerprint, verify that using cryptography and
                        // then show the confirmation message.
                        assert cryptoObject != null;
                        tryEncrypt(cryptoObject.getCipher());
                    } else {
                        // Authentication happened with backup password. Just show the confirmation message.

                    }
                }

                @Override
                public void onError(String errorMsg) {
                    App.makeToast(errorMsg);
                }
            });
            dialogFingerPrint.setCryptoObject(new FingerprintManager.CryptoObject(defaultCipher));
            dialogFingerPrint.show(getSupportFragmentManager(), TAG);
        }
    }

    /**
     * Initialize the {@link Cipher} instance with the created key in the
     * {@link #createKey(String, boolean)} method.
     *
     * @param keyName the key name to init the cipher
     * @return {@code true} if initialization is successful, {@code false} if the lock screen has
     * been disabled or reset after the key was generated, or if a fingerprint got enrolled after
     * the key was generated.
     */
    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean initCipher(Cipher cipher, String keyName) {
        try {
            mKeyStore.load(null);
            SecretKey key = (SecretKey) mKeyStore.getKey(keyName, null);
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return true;
        } catch (KeyPermanentlyInvalidatedException e) {
            return false;
        } catch (KeyStoreException | CertificateException | UnrecoverableKeyException | IOException
                 | NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to init Cipher", e);
        }
    }

    /**
     * Creates a symmetric key in the Android Key Store which can only be used after the user has
     * authenticated with fingerprint.
     *
     * @param keyName                          the name of the key to be created
     * @param invalidatedByBiometricEnrollment if {@code false} is passed, the created key will not
     *                                         be invalidated even if a new fingerprint is enrolled.
     *                                         The default value is {@code true}, so passing
     *                                         {@code true} doesn't change the behavior
     *                                         (the key will be invalidated if a new fingerprint is
     *                                         enrolled.). Note that this parameter is only valid if
     *                                         the app works on Android N developer preview.
     */
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void createKey(String keyName, boolean invalidatedByBiometricEnrollment) {
        // The enrolling flow for fingerprint. This is where you ask the user to set up fingerprint
        // for your flow. Use of keys is necessary if you need to know if the set of
        // enrolled fingerprints has changed.
        try {
            mKeyStore.load(null);
            // Set the alias of the entry in Android KeyStore where the key will appear
            // and the constrains (purposes) in the constructor of the Builder

            KeyGenParameterSpec.Builder builder = new KeyGenParameterSpec.Builder(keyName,
                    KeyProperties.PURPOSE_ENCRYPT |
                            KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                    // Require the user to authenticate with a fingerprint to authorize every use
                    // of the key
                    .setUserAuthenticationRequired(true)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7);

            // This is a workaround to avoid crashes on devices whose API level is < 24
            // because KeyGenParameterSpec.Builder#setInvalidatedByBiometricEnrollment is only
            // visible on API level +24.
            // Ideally there should be a compat library for KeyGenParameterSpec.Builder but
            // which isn't available yet.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                builder.setInvalidatedByBiometricEnrollment(invalidatedByBiometricEnrollment);
            }
            mKeyGenerator.init(builder.build());
            mKeyGenerator.generateKey();
        } catch (NoSuchAlgorithmException | InvalidAlgorithmParameterException
                 | CertificateException | IOException e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * Tries to encrypt some data with the generated key in {@link #createKey} which is
     * only works if the user has just authenticated via fingerprint.
     */
    private void tryEncrypt(Cipher cipher) {
        try {
            byte[] encrypted = cipher.doFinal(Constants.SECRET_MESSAGE.getBytes());
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    checkFromNotification();
                }
            });
        } catch (BadPaddingException | IllegalBlockSizeException e) {
            App.makeToast("Failed to encrypt the data with the generated key. " + "Retry the purchase");
            Log.e(TAG, "Failed to encrypt the data with the generated key." + e.getMessage());
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.DEVICE_LOCK_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                checkFromNotification();
            } else {
                App.makeToast(getString(R.string.unable_to_verify));
                finish();
            }
        } else if (requestCode == Constants.MAIN_ACTIVITY_TO_CAMERA__REQUEST_CODE) {
            //Timber.d("onActivityResult: %s" , HomeForYou home = new HomeForYou().viewPager.getCurrentItem());
        }
    }

    public void checkUserDetails(){
        if (SharedPref.getBoolean(SharedPref.IS_LOGGED,false)) {

            if( GetSet.getName() == null){
                showProfileDialog();
            } else {
                getUserProfile(GetSet.getUserId());
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (redirectToLiveScreenShareIfNeeded()) {
            return;
        }
        enablePostNotification();
        if (checkOverLayPermission()) {
            if (Build.BRAND.equalsIgnoreCase("TECNO")) {
                enableProtectesApps();
            }
        }
        if (isSettinsIn) {
            if (Build.BRAND.equalsIgnoreCase("TECNO")) {
                enableAutoStart();
            }
        }
        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, parentLay, false);
        }
        CommonApi.getAppDefaultData(MainActivity.this);
        App.setCurrentActivity(this);
        App.showFloatingIcon(this);

    }

    /**
     * If the user had an active live screen-share when Android 12+ killed it via
     * the PiP "X" button (which we cannot intercept), the system lands them on
     * MainActivity instead of LiveScreenShareActivity (the Android 11 behavior).
     * Detect that case here and bounce them straight back to the live screen so
     * the experience matches Android 11.
     */
    private boolean redirectToLiveScreenShareIfNeeded() {
        if (!LiveScreenShareActivity.isLiveActive()) {
            return false;
        }
        if (LiveScreenShareActivity.isLiveScreenShareInForeground()) {
            // The live screen is still alive (e.g. transient lifecycle blip while
            // entering/exiting PiP). The OS will route the user back there itself.
            return false;
        }
        Intent launchIntent = getIntent();
        if (launchIntent != null) {
            if (launchIntent.hasExtra(Constants.NOTIFICATION)
                    || launchIntent.hasExtra(Constants.TAG_FROM_FOREGROUND)) {
                // Notification / FCM flows should land where the notification
                // points — do not hijack them.
                return false;
            }
        }
        try {
            Intent resume = LiveScreenShareActivity.buildResumeIntent(this);
            startActivity(resume);
            overridePendingTransition(0, 0);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "redirectToLiveScreenShareIfNeeded failed", t);
            return false;
        }
    }


    private void pauseVideoPlayed() {
        if (homeFragment != null) {
            if (homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 0) {
                if (homeFragment.homeForYou != null)
                    homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(false);
            } else if (GetSet.isLogged()&&homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 1) {
                if (homeFragment.homeFollowing != null)
                    homeFragment.homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setPlayControl(false);
            }
        }
    }

    private void resumeVideoPlayed() {
        if (!Constants.overLaysDialogShown) {
            if (homeFragment != null) {
                if (homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 0) {
                    if (homeFragment.homeForYou != null)
                        homeFragment.homeForYou.getForYouVideoFragment().exoplayerRecyclerViewForYou.setPlayControl(true);
                } else if (homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 1) {
                    if (homeFragment.homeFollowing != null)
                        homeFragment.homeFollowing.getFollowingVideoFragment().followingExoplayerRecyclerView.setPlayControl(true);
                }
            }
        }
    }


    @Override
    protected void onStart() {
        super.onStart();
        //EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        super.onStop();
        //EventBus.getDefault().unregister(this);
    }

    private boolean checkOverLayPermission() {
        //Android M Or Over
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            boolean isOverLayEnabled = Settings.canDrawOverlays(this);
            Log.d(TAG, "checkOverLayPermission: " + isOverLayEnabled);
            SharedPref.putBoolean(SharedPref.POP_UP_WINDOW_PERMISSION, !isOverLayEnabled);
            return isOverLayEnabled;
        }
        return true;
    }

    private void enableAutoStart() {
        Log.d(TAG, "enableAutoStart: " + Build.BRAND);
        pref = getSharedPreferences("MyPref", 0);
        editor = pref.edit();
        isAutoStartIn = pref.getBoolean("isAutoStartIn", false);
        if (!isAutoStartIn) {

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            ViewGroup viewGroup = findViewById(android.R.id.content);
            View dialogView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.dialog_overlay_permission_autostart, viewGroup, false);
            builder.setView(dialogView);
            AlertDialog alertDialog = builder.create();
            alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.transparent)));
            Button allowButton = dialogView.findViewById(R.id.btnAllow);
            Button denyButton = dialogView.findViewById(R.id.btnDeny);
            allowButton.setOnClickListener(v -> {
                editor.putBoolean("isAutoStartIn", true);
                editor.apply();
                Intent intent = new Intent();
                intent.setClassName("com.transsion.phonemaster",
                        "com.cyin.himgr.widget.activity.MainActivity");
                startActivity(intent);
                alertDialog.dismiss();
            });
            denyButton.setOnClickListener(v -> {
                alertDialog.dismiss();
            });
            alertDialog.show();
        }
    }


    private void enableProtectesApps() {
        Log.d(TAG, "enableAutoStart: " + Build.BRAND);
        SharedPreferences pref = getSharedPreferences("MyPref", 0);
        SharedPreferences.Editor editor = pref.edit();
        isSettinsIn = pref.getBoolean("isSettingsIn", false);
        if (!isSettinsIn) {

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            ViewGroup viewGroup = findViewById(android.R.id.content);
            View dialogView = LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.dialog_overlay_permission_call, viewGroup, false);
            builder.setView(dialogView);
            AlertDialog alertDialog = builder.create();
            alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.transparent)));
            Button allowButton = dialogView.findViewById(R.id.btnAllow);
            Button denyButton = dialogView.findViewById(R.id.btnDeny);
            allowButton.setOnClickListener(v -> {
                editor.putBoolean("isSettingsIn", true);
                editor.apply();
                Intent intent = new Intent();
                intent.setClassName("com.transsion.phonemaster",
                        "com.cyin.himgr.widget.activity.MainSettingGpActivity");
                startActivity(intent);
                alertDialog.dismiss();
            });
            denyButton.setOnClickListener(v -> {
                alertDialog.dismiss();
            });
            alertDialog.show();
        }
    }

    @Override
    protected void onDestroy() {
        App.removeFloatingIcon();
        AppUtils.resetFilter();
        removePing();
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        super.onPause();
        App.removeFloatingIcon();
//        Timber.d("onPause: ");
    }

    private void showProfileDialog() {

        profileDialog = new DialogProfile();
        profileDialog.setContext(MainActivity.this);

        profileDialog.setCallBack((object, bio) -> {
            if (NetworkReceiver.isConnected()) {
                signUpRequest = (SignInRequest) object;
                showProfileImageDialog(signUpRequest);

            } else {
                AppUtils.showSnack(MainActivity.this, parentLay, false);
            }
        });
        profileDialog.setCancelable(false);
        profileDialog.show(getSupportFragmentManager(), TAG);
    }

    private void signUp(SignInRequest request, InputStream imageStream) {
        request.setUser_name_updated_on(Util.getCurrentDate());

        Timber.d("onResponse: signup %s", App.getGsonPrettyInstance().toJson(request));

        Call<SignInResponse> call = apiInterface.callSignUp(request);
        call.enqueue(new Callback<SignInResponse>() {
            @Override
            public void onResponse(Call<SignInResponse> call, Response<SignInResponse> response) {
                SignInResponse signin = response.body();
                Log.d(TAG, "onResponse_response: "+response);

                // crash log fixes
                if (signin.getStatus() != null && !signin.getStatus().equals("") && signin.getStatus().equals(Constants.TAG_TRUE)) {
                    GetSet.setUserId(signin.getUserId());
                    GetSet.setLoginId(signin.getLoginId());
                    GetSet.setName(signin.getName());
                    GetSet.setUserName(signin.getUserName());
                    GetSet.setDob(signin.getDob());
                    GetSet.setAge(signin.getAge());
                    GetSet.setGender(signin.getGender());
                    GetSet.setAuthToken(signin.getAuthToken());
                    GetSet.setFollowersCount("0");
                    GetSet.setFollowingCount("0");
                    GetSet.setGems(0F);
                    GetSet.setGifts(0L);
                    GetSet.setPremiumMember(Constants.TAG_FALSE);
                    GetSet.setPremiumExpiry("");
                    GetSet.setPrivacyAge(signin.getPrivacyAge());
                    GetSet.setPrivacyContactMe(signin.getPrivacyContactMe());
                    GetSet.setFollowNotification(signin.getFollowNotification());
                    GetSet.setChatNotification(signin.getChatNotification());
                    GetSet.setShowNotification(signin.getShowNotification());
                    GetSet.setRefreshToken(signin.getRefreshtoken());
                    SharedPref.putString("refresh_token",signin.getRefreshtoken());

                    /*GetSet.setPostCommand(signin.getCommentPrivacy());
                    GetSet.setSendMessage(profile.getMessagePrivacy());*/

                    SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                    SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                    SharedPref.putString(SharedPref.NAME, GetSet.getName());
                    SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                    SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                    SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                    SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                    SharedPref.putString(SharedPref.AUTH_TOKEN, GetSet.getAuthToken());
                    SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                    SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                    SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                    SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                    SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                    SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                    SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                    SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                    SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                    SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                    SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                    SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                    apiInterface = ApiClient.INSTANCE.getClient(MainActivity.this).create(ApiInterface.class);

                    if (!TextUtils.isEmpty(SharedPref.getString(SharedPref.REFERAL_CODE, ""))) {
                        updateGems(SharedPref.getString(SharedPref.REFERAL_CODE, ""));
                    }
                    addDeviceID();
                    AppUtils.callerList.clear();
                    AppUtils.callerList.add(GetSet.getUserId());
                    addAdminMessages();


                    signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
                        if (errorCode == 0||errorCode==6000111) {

                        }else {

                        }
                    });

                    if (imageStream == null) {
//                        addDeviceID();
                    } else {
                        try {
                            uploadImage(AppUtils.getBytes(imageStream));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }

                } else {
                    profileDialog.hideLoading();
                    App.makeToast(signin.getMessage());
                }
            }

            @Override
            public void onFailure(Call<SignInResponse> call, Throwable t) {
                call.cancel();
                profileDialog.hideLoading();
            }
        });
    }

    public void getStreamDetails(String streamName ,  String streamType) {

        com.cashgate.chobi.addon.livestream.external.utils.ApiInterface apiInterfacelive;
        apiInterfacelive = com.cashgate.chobi.addon.livestream.external.utils.ApiClient.INSTANCE.getClient().create(com.cashgate.chobi.addon.livestream.external.utils.ApiInterface.class);
        Call<StreamDetails> call3 = apiInterfacelive.getStreamDetails1( SharedPref.getString(SharedPref.USER_ID, ""), streamName);
        call3.enqueue(new Callback<StreamDetails>() {
            @Override
            public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                if (response.isSuccessful()) {

                    if (response.body().getStatus().equals(com.cashgate.chobi.addon.livestream.external.utils.Constants.TAG_TRUE)) {
                        StreamDetails streamData = response.body();

                        if (!streamData.getType().equals(com.cashgate.chobi.addon.livestream.external.utils.Constants.TAG_LIVE)) {
                            appUtils.pauseExternalAudio();
                            Intent intent = new Intent(getApplicationContext(), PlayerActivity.class);
                            intent.putExtra("stream_data", streamData);
                            intent.putExtra("from", Constants.TAG_HOME);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
//                            startActivity(intent);
                        } else {

                            try{
                                appUtils.pauseExternalAudio();
                            if (MediaPlayerUtils.isPlaying()) {
                                MediaPlayerUtils.pauseMediaPlayer();
                            }
                            }catch (Exception e){
                                e.printStackTrace();
                            }

                            signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
                                if (errorCode == 0||errorCode==6000111) {

                                }else {

                                }
                            });

                            if(streamData.streamblock.equals("false")){
                                if(streamData.streamkickout.equals("false")) {
                                    ZEGOLiveStreamingManager.getInstance().init();
                                    if("single".equals(streamType)){
                                        Intent intent = new Intent(MainActivity.this, SwipeLiveActivity.class);
                                        intent.putExtra("from", "viewer"); //from this page
                                        intent.putExtra("type", streamData.getStreamType());
                                        intent.putExtra("publisherName", streamData.getPostedBy());
                                        intent.putExtra(StreamConstants.TAG_TITLE, streamData.getTitle());
                                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamData.getName());
                                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, streamData.getInviteLink());
                                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                                        intent.putExtra("hostId", streamData.publisherId);
                                        intent.putExtra("hostName", streamData.postedBy);
                                        intent.putExtra("hostImage", streamData.publisherImage);
                                        intent.putExtra("host", false);
                                        intent.putExtra("liveID", streamData.getName());
                                        intent.putExtra("profile_verified", streamData.getProfile_verified()+"");
                                        startActivity(intent);
                                        Log.d(TAG, "onResponse__11: ");
                                    }else if("games".equals(streamType)){
                                        Intent intent = new Intent(MainActivity.this, ScreenShareSwipeLiveActivity.class);
                                        intent.putExtra("from", "viewer"); //from this page
                                        intent.putExtra("type", streamData.getStreamType());
                                        intent.putExtra("publisherName", streamData.getPostedBy());
                                        intent.putExtra(StreamConstants.TAG_TITLE, streamData.getTitle());
                                        intent.putExtra("STREAM_ID", streamData.getName());
                                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, streamData.getInviteLink());
                                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                                        intent.putExtra("hostId", streamData.publisherId);
                                        intent.putExtra("hostName", streamData.postedBy);
                                        intent.putExtra("STREAMER_IMAGE", streamData.publisherImage);
                                        intent.putExtra("host", false);
                                        intent.putExtra("liveID", streamData.getName());
                                        intent.putExtra("profile_verified", streamData.getProfile_verified()+"");
                                        startActivity(intent);
                                        Log.d(TAG, "onResponse__12: ");
                                    }else if("audio".equals(streamType)){
                                        Intent intent = new Intent(MainActivity.this, AudioSwipeLiveActivity.class);
                                        intent.putExtra("from", "viewer"); //from this page
                                        intent.putExtra("type", streamData.getStreamType());
                                        intent.putExtra("publisherName", streamData.getPostedBy());
                                        intent.putExtra(StreamConstants.TAG_TITLE, streamData.getTitle());
                                        intent.putExtra("STREAM_ID", streamData.getName());
                                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, streamData.getInviteLink());
                                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                                        intent.putExtra("hostId", streamData.publisherId);
                                        intent.putExtra("hostName", streamData.postedBy);
                                        intent.putExtra("STREAMER_IMAGE", streamData.publisherImage);
                                        intent.putExtra("host", false);
                                        intent.putExtra("liveID", streamData.getName());
                                        intent.putExtra("profile_verified", streamData.getProfile_verified()+"");
                                        startActivity(intent);
                                        Log.d(TAG, "onResponse__13: ");
                                    }else{
                                        Intent intent = new Intent(MainActivity.this, SwipeLiveActivity.class);
                                        intent.putExtra("from", "viewer"); //from this page
                                        intent.putExtra("type", streamData.getStreamType());
                                        intent.putExtra("publisherName", streamData.getPostedBy());
                                        intent.putExtra(StreamConstants.TAG_TITLE, streamData.getTitle());
                                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamData.getName());
                                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, streamData.getInviteLink());
                                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                                        intent.putExtra("hostId", streamData.publisherId);
                                        intent.putExtra("hostName", streamData.postedBy);
                                        intent.putExtra("hostImage", streamData.publisherImage);
                                        intent.putExtra("host", false);
                                        intent.putExtra("liveID", streamData.getName());
                                        intent.putExtra("profile_verified", streamData.getProfile_verified()+"");
                                        startActivity(intent);
                                        Log.d(TAG, "onResponse__14: ");
                                    }


                                }else{
                                    Toast.makeText(getApplicationContext(), getString(R.string.stream_kickOut_aleart), Toast.LENGTH_SHORT).show();
                                }
                            }else{
                                Toast.makeText(getApplicationContext(), getString(R.string.stream_block_alert), Toast.LENGTH_SHORT).show();
                            }

                            /*Intent intent = new Intent(MainActivity.this, SubscribeActivity.class);
                            intent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                            intent.putExtra(Constants.TAG_USER_NAME, GetSet.getName());
                            intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                            intent.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken());
                            intent.putExtra(Constants.TAG_STREAM_BASE_URL, GetSet.getStreamBaseUrl());
                            Bundle arguments = new Bundle();
                            arguments.putSerializable(StreamConstants.TAG_STREAM_DATA, streamData);
                            intent.putExtras(arguments);
                            intent.putExtra(Constants.TAG_FROM, com.app.chobi.addon.livestream.external.utils.Constants.TAG_SUBSCRIBE);
                            //intent.putExtra("stream_data",streamData);
                            startActivity(intent);*/
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<StreamDetails> call, Throwable t) {
                call.cancel();
                Log.e(TAG, "onFailure: " + t.getMessage());
            }
        });

    }



    private void addDeviceID() {
        final String token = DevicePref.getInstance(getApplicationContext()).getDeviceToken();
        @SuppressLint("HardwareIds") final String deviceId = Secure.getString(getApplicationContext().getContentResolver(), Secure.ANDROID_ID);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());
        /*request.setOneSignalId(oneSignalId);*/
        request.setAppVersion( InfoUtils.INSTANCE.getVersionName(this));
        Call<Map<String, String>> call3 = apiInterface.pushSignIn(request);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {

                if (GetSet.getUserId() != null) {
                    AppWebSocket.mInstance = null;
                    AppWebSocket.getInstance(MainActivity.this);
                }
                if (homeFragment != null) {
                    /*RecentStreamEvent streamEvent = new RecentStreamEvent();
                    streamEvent.setUserId(GetSet.getUserId());
                    EventBus.getDefault().post(streamEvent);*/
                }
                if (searchFragment != null) {
                    GetSearchEvent searchEvent = new GetSearchEvent();
                    searchEvent.setUserId(GetSet.getUserId());
                    EventBus.getDefault().post(searchEvent);
                }

                if (SharedPref.getString(SharedPref.FACEBOOK_IMAGE, null) != null) {
                    try {
                        Logging.e(TAG, "onResponse:fbImage " + SharedPref.getString(SharedPref.FACEBOOK_IMAGE, null));
                        InputStream imageStream = new URL(SharedPref.getString(SharedPref.FACEBOOK_IMAGE, null)).openStream();
                        uploadImage(AppUtils.getBytes(imageStream));
                    } catch (Exception e) {
                        Logging.e(TAG, "onResponse: " + e.getMessage());
                        e.printStackTrace();
                    }
                } else {

                    profileDialog.hideLoading();
                    getUserProfile(GetSet.getUserId());
                    showInterest();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }

    private void addAdminMessages() {
        AdminMessageResponse.MessageData messageData = new AdminMessageResponse().new MessageData();
        messageData.setMsgFrom(Constants.TAG_ADMIN);
        messageData.setMsgId("0");
        messageData.setMsgType(Constants.TAG_TEXT);
        messageData.setMsgData(AdminData.welcomeMessage);
        String msgAt = "" + (System.currentTimeMillis() / 1000);
        String createdAt = AppUtils.getCurrentUTCTime(getApplicationContext());
        messageData.setMsgAt(msgAt);
        messageData.setCreateaAt(createdAt);
        dbHelper.addAdminMessage(messageData);
        messageData.setMsgAt(createdAt);
        messageData.setCreateaAt(msgAt);
        int unseenCount = dbHelper.getUnseenMessagesCount(GetSet.getUserId());
        dbHelper.addAdminRecentMessage(messageData, unseenCount);
    }

    private void updateGems(String referalCode) {
        Log.e(TAG, "updateGems: " + referalCode);
        Call<ReferFriendResponse> call = apiInterface.updateReferal(referalCode);
        call.enqueue(new Callback<ReferFriendResponse>() {
            @Override
            public void onResponse(Call<ReferFriendResponse> call, Response<ReferFriendResponse> response) {
                if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                    SharedPref.putString(SharedPref.REFERAL_CODE, "");
                }
            }

            @Override
            public void onFailure(Call<ReferFriendResponse> call, Throwable t) {

            }
        });
    }

    private void showProfileImageDialog(SignInRequest signUpRequest) {
        imageDialog = new DialogProfileImage();
        imageDialog.setContext(MainActivity.this);

        imageDialog.setCallBack((object, bio) -> {
            InputStream imageStream = (InputStream) object;
            imageDialog.showLoading();
            signUpRequest.setBio(bio); // Added bio here
            signUp(signUpRequest, imageStream);

            /**
             * Code for check profile image upload*/
            /*try {
                uploadImage(AppUtils.getBytes(imageStream));
            } catch (IOException e) {
                e.printStackTrace();
            }*/
        });

        imageDialog.setCancelable(false);
        imageDialog.show(getSupportFragmentManager(), TAG);
        /*profileDialog.dismiss();*/
    }

    private void uploadImage(byte[] imageBytes) {

        RequestBody requestFile = RequestBody.create(imageBytes, MediaType.parse("image/*"));
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_PROFILE_IMAGE, "image.jpg", requestFile);
        RequestBody userid = RequestBody.create(GetSet.getUserId(), MediaType.parse("multipart/form-data"));
        ApiInterface apiInterface = ApiClient.INSTANCE.getUploadClient().create(ApiInterface.class);
        Call<Map<String, String>> call3 = apiInterface.uploadProfileImage(body, userid);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Map<String, String> data = response.body();
                if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                    Timber.d("data username onResponse: %s", data.get(Constants.TAG_USER_IMAGE));
                    GetSet.setUserImage(data.get(Constants.TAG_USER_IMAGE));
                    SharedPref.putString(Constants.TAG_USER_IMAGE, data.get(Constants.TAG_USER_IMAGE));

                    if (imageDialog != null) {
                        imageDialog.hideLoading();
                    }

                    if (profileDialog != null) {
                        profileDialog.hideLoading();
                        //  profileDialog.dismiss();
                    }

                    getUserProfile(GetSet.getUserId());
                    showInterest();

                } else if (data.get(Constants.TAG_STATUS) != null && Objects.equals(data.get(Constants.TAG_STATUS), Constants.TAG_REJECTED)) {
                    if (imageDialog != null) {
                        imageDialog.hideLoading();
                    }
                    if (profileDialog != null) {
                        profileDialog.dismiss();
                    }
                    App.makeToast(data.get(Constants.TAG_MESSAGE));
                } else {
                    App.makeToast(data.get(Constants.TAG_MESSAGE));
                    if (imageDialog != null) {
                        imageDialog.hideLoading();
                    }
                }
            }

            @Override
            public void onFailure(@NotNull Call<Map<String, String>> call, Throwable t) {
                if (imageDialog != null) {
                    imageDialog.hideLoading();
                }
                Timber.e("uploadImage: %s", t.getMessage());
                call.cancel();
            }
        });
    }

    private void showGemsDialog() {
        gemsDialog = new DialogFreeGems();
        gemsDialog.setContext(MainActivity.this);
        gemsDialog.setCallBack((o, trim) -> gemsDialog.dismiss());
        gemsDialog.setCancelable(false);
        gemsDialog.show(getSupportFragmentManager(), TAG);
    }

    private void showInterest() {

        interestDialog = new DialogInterest();
        interestDialog.setContext(MainActivity.this);
        interestDialog.setFrom(Constants.TAG_SIGNUP);
        interestDialog.setCallBack((o, trim) -> {
            startActivity(new Intent(MainActivity.this, MainActivity.class));
            finish();

            profileDialog.dismiss();
            imageDialog.dismiss();
            interestDialog.dismiss();

/*            if (trim.equals("skip")) {

            } else {

                startActivity(new Intent(MainActivity.this, MainActivity.class));
                finish();
            }*/

        });
        interestDialog.setCancelable(false);
       // interestDialog.show(getSupportFragmentManager(), TAG);
        // Aug9 for crash
        if (!isFinishing() && !isDestroyed() && !getSupportFragmentManager().isStateSaved()) {
            interestDialog.show(getSupportFragmentManager(), TAG);
        }
    }



    private void getUserProfile(String userId) {

        if (NetworkReceiver.isConnected()) {
            if (GetSet.getUserId() != null) {
                ProfileRequest request = new ProfileRequest();
                request.setUserId(userId);
                request.setProfileId(userId);
                Call<ProfileResponse> call = apiInterface.getProfile(request);
                call.enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {

                        try{

                            Log.e("Profile Response", new Gson().toJson(response.body()));
                            ProfileResponse profile = response.body();
                            if (profile!=null&&profile.getStatus().equals(Constants.TAG_TRUE)) {
                                GetSet.setUserId(profile.getUserId());
                                GetSet.setName(profile.getName());
                                GetSet.setUser_name_updated_on(profile.getUser_name_updated_on());
                                GetSet.setTextcolor(profile.getText_color());
                                Log.d(TAG, "onResponse_textColor: "+profile.getText_color());
                                /*GetSet.setUserName(profile.getUserName());*/
                                GetSet.setDob(profile.getDob());
                                GetSet.setVerified_user(profile.getVerified_user());
                                GetSet.setLevel(profile.getLevel());
                                GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                                GetSet.setLast_gifted_date(profile.getLast_gifted_date());
                                GetSet.setGender(profile.getGender());
                                GetSet.setUserImage(profile.getUserImage());
                                /*GetSet.setLocation(profile.getLocation());*/
                                /*GetSet.setLoginId(profile.getLoginId());*/
                            /*GetSet.setPrivacyAge(profile.getPrivacyAge());
                            GetSet.setPrivacyContactMe(profile.getPrivacyContactMe());*/

                                GetSet.setPrivacyContactMe(profile.getBlockedByMe());

                                GetSet.setAccount_no(profile.getAccount_no());
                                GetSet.setIban_no(profile.getIban_no());
                                GetSet.setBank_name(profile.getBank_name());
                                GetSet.setBinance_address(profile.getBinance_address());

                                GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                                GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                                GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));

                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                                GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                                GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0L);
                                GetSet.setGems(profile.getAvailableGems() != null ? Float.valueOf(profile.getAvailableGems()) : 0F);

                                GetSet.setShowNotification(String.valueOf(profile.getShowNotification()));
                                GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                                GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                                GetSet.setGiftEarnings(String.format("%.0f", profile.getGiftEarnings()));
                                GetSet.setAvailableGems(String.valueOf(profile.getAvailableGems()));

                                GetSet.setPremiumMember(profile.getPremiumMember());
                                GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());

                                GetSet.setReferalLink(profile.getReferalLink());
                                GetSet.setCreatedAt(profile.getCreatedAt());
                                GetSet.setBio(profile.getBio());
                                GetSet.setHide_my_rank(Boolean.parseBoolean(profile.isHide_my_ranking()));
                                GetSet.setIs_crown_url(profile.getIs_crown_url());

                                GetSet.setEmail(profile.getAcct_mailid());
                                GetSet.setInstaId(profile.getInsta_id());
                                GetSet.setFacebookId(profile.getFacebook_id());
                                // Livza
                                GetSet.setBio(profile.getBio());
                                GetSet.setBioLink(profile.getBioLink());
                                GetSet.setSnapchatId(profile.getSnapchatLink());
                                GetSet.setLikes(profile.getLikes());
                                GetSet.setPostCommand(profile.getCommentPrivacy());
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                                GetSet.setSendMessage(profile.getMessagePrivacy());
                                //set_joy_option
                                GetSet.setHide_joy_option(profile.getIsHide_joy_option());
//                                GetSet.setHide_joy_option("true");

                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                                /*SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());*/
                                SharedPref.putString(SharedPref.NAME, GetSet.getName());
                                SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                                /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                                SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                                SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                                SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                                SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                                SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                                SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                                SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                                SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings());
                                SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink());
                                SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt());
                                SharedPref.putString(SharedPref.BIO, GetSet.getBio());
                                SharedPref.putString(SharedPref.INTEREST_LIST, profile.getInterestList());
                                SharedPref.putBoolean("hide_my_rank", profile.isHide_my_ranking().equals("true"));


                                SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                                SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());


                                if (GetSet.getPremiumMember() != null && !GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                                    AppUtils.filterLocation = new ArrayList<>();
                                }

                                /*Message Event*/
                                if (chatFragment != null) {
//                                    EventBus.getDefault().postSticky(GetSet.getUserId());
                                }

                                /*New Streams Event*/
                                if (homeFragment != null) {
                                /*NewStreamEvent event = new NewStreamEvent();
                                event.setHasNewStreams(profile.hasUnReadBroadcasts());
                                EventBus.getDefault().postSticky(event);*/
                                }

                                /*Profile Update Event*/
                                if (profileFragment != null) {
                                    GetProfileEvent profileEvent = new GetProfileEvent();
                                    profileEvent.setProfileResponse(profile);
                                    EventBus.getDefault().postSticky(profileEvent);
                                }

                                customGameView.setVisibility(setGameViewVisibility(true));
                            }
                        }catch(NullPointerException e){
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onFailure(Call<ProfileResponse> call, Throwable t) {

                    }
                });
            }
        } else {
//            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    @Override
    public void onBackPressed() {
        //boolean consumed = tellFragments();
        // Timber.d("onBack: consumed %s", consumed);
        //if (!consumed) {
        if (doubleBackToExit) {
            overridePendingTransition(0, 0);
            finishAffinity();
        } else {
            if (viewPager != null && viewPager.getCurrentItem() != 0) {
                viewPager.setCurrentItem(0, false);
            } else if (homeFragment != null && homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 0) {
                if (homeFragment.homeForYou != null && homeFragment.homeForYou.viewPager.getCurrentItem() == 1) {
                    homeFragment.homeForYou.viewPager.setCurrentItem(0);
                } else if (homeFragment.homeForYou != null && homeFragment.homeForYou.viewPager.getCurrentItem() == 0) {

                    this.doubleBackToExit = true;
                    App.makeToast(getString(R.string.back_button_exit_description));
                    new Handler().postDelayed(() -> doubleBackToExit = false, 1500);
                }
            } else if (homeFragment != null && homeFragment.homeFragViewPager != null && homeFragment.homeFragViewPager.getCurrentItem() == 1) {
                if (homeFragment.homeFollowing != null && homeFragment.homeFollowing.viewPager.getCurrentItem() == 1) {
                    homeFragment.homeFollowing.viewPager.setCurrentItem(0);
                } else if (homeFragment.homeFollowing != null && homeFragment.homeFollowing.viewPager.getCurrentItem() == 0) {

                    this.doubleBackToExit = true;
                    App.makeToast(getString(R.string.back_button_exit_description));
                    new Handler().postDelayed(() -> doubleBackToExit = false, 1500);
                }
            }
        }
    }

    private boolean tellFragments() {
        List<Fragment> fragments = getSupportFragmentManager().getFragments();
//        Timber.d("onBack: total fragments %d %s", fragments.size(), fragments);
        for (Fragment f : fragments) {
            if (f instanceof BaseFragment) {
                Timber.d("onBack: telling %s", f);
                if (((BaseFragment) f).onBackPressed()) {
                    return true;
                }
            }
        }
        return false;
    }

    /*@Override
    public void onBackPressed() {

        if (doubleBackToExit) {
            overridePendingTransition(0, 0);
            System.exit(0);
        }

        if (viewPager != null && viewPager.getCurrentItem() != 0) {
            viewPager.setCurrentItem(0);
        } else {
            this.doubleBackToExit = true;
            App.makeToast(getString(R.string.back_button_exit_description));

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    doubleBackToExit = false;
                }
            }, 2000);
        }
    }*/

    private void updateWatchCount() {
        if (NetworkReceiver.isConnected()) {
            List<String> videoList = dbHelper.getWatchedVideos();
            Log.d(TAG, "updateWatchCount: " + videoList);
            if (videoList.size() > 0) {
                dbHelper.updateVideoStatus(1);
            }
            /*Call<AppDefaultResponse> call = apiInterface.getAppDefaultData(Constants.TAG_ANDROID);
            call.enqueue(new Callback<AppDefaultResponse>() {
                @Override
                public void onResponse(Call<AppDefaultResponse> call, Response<AppDefaultResponse> response) {
                    if (response.isSuccessful()) {

                    }
                }

                @Override
                public void onFailure(Call<AppDefaultResponse> call, Throwable t) {
                    call.cancel();
                }
            });*/
        }
    }

    public HomeFragment getHomeFragment() {
        return homeFragment;
    }

    public static void openGameWebView(Context context) {
        Intent intent = new Intent(context, JoyGameWebActivity.class);
        context.startActivity(intent);
    }

    public static int setGameViewVisibility(boolean isVisibile){
        if(isVisibile && GetSet.isHide_joy_option()){
            return View.VISIBLE;
        }else{
            return View.GONE;
        }
    }

    public void changesStatusBarColor(boolean bool){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            int tint = R.color.colorBlack;
            if(bool){
                tint = R.color.surface_color;
            }
                window.setStatusBarColor(ContextCompat.getColor(this, tint)); // Set status bar color to 181A20
                // Remove the SYSTEM_UI_FLAG_LIGHT_STATUS_BAR flag to use light icons
                int flags = window.getDecorView().getSystemUiVisibility();
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; // Clear the flag for light status bar icons

        }


    }

    public void setStatusBarAppearanceDarkBackground() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.colorBlack));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.colorBlack));

            View decorView = window.getDecorView();
            int flags = decorView.getSystemUiVisibility();

            // Remove light status bar (which makes icons dark)
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;

            decorView.setSystemUiVisibility(flags);
        }
    }

    //choose type dialog
    private void showChooseTypeDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottomsheet_choose_type, null);

        dialog.setContentView(view);

        // Views
        FrameLayout liveLay = view.findViewById(R.id.LiveLay);
        FrameLayout audioLay = view.findViewById(R.id.AudioLay);
        FrameLayout gameLay = view.findViewById(R.id.GameLay);

        // Click listeners
        liveLay.setOnClickListener(v -> {
            dialog.dismiss();
            customGameView.setVisibility(setGameViewVisibility(true));
            EventBus.getDefault().post(new FollowingSwipePrevent(true));
            Intent intent = new Intent(this, SwipeLiveActivity.class);
            //Intent intent = new Intent(this, AudioSwipeLiveActivity.class);
            startActivity(intent);
            finish();
        });

        audioLay.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, AudioRoomListActivity.class);
            startActivity(intent);
        });

        gameLay.setOnClickListener(v -> {
            dialog.dismiss();
           // Toast.makeText(this, "Game clicked", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, GameScreenShareActivity.class);
            startActivity(intent);
        });

        dialog.show();
    }

}
