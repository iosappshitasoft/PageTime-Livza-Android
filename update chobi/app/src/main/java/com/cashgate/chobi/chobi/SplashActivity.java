package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.app.KeyguardManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.hardware.fingerprint.FingerprintManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.RemoteException;
import android.provider.Settings;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyPermanentlyInvalidatedException;
import android.security.keystore.KeyProperties;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.biometric.BiometricManager;
import androidx.biometric.BiometricPrompt;

import com.airbnb.lottie.L;
import com.android.installreferrer.api.InstallReferrerClient;
import com.android.installreferrer.api.InstallReferrerStateListener;
import com.android.installreferrer.api.ReferrerDetails;
import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.SwipeLiveActivity;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.StorageUtils;
import com.cashgate.chobi.helper.callback.FingerPrintCallBack;
import com.cashgate.chobi.model.AddDeviceRequest;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.StreamDetails;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.InfoUtils;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.api.CommonApi;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.appupdate.AppUpdateOptions;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.ActivityResult;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.gson.Gson;

import org.json.JSONException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.UnrecoverableKeyException;
import java.security.cert.CertificateException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class SplashActivity extends BaseFragmentActivity /* implements OSSubscriptionObserver */ {

    private static final String TAG = SplashActivity.class.getSimpleName();
    private static final Logger log = LoggerFactory.getLogger(SplashActivity.class);
    private ApiInterface apiInterface;
    DBHelper dbHelper;
    ImageView splashImage;
    private BiometricPrompt.PromptInfo promptInfo;
    private ExecutorService executor;
    private BiometricPrompt biometricPrompt;
    private AppUpdateManager appUpdateManager;
    boolean isWentToLive = false;
    InstallStateUpdatedListener listener;
    private boolean isMandatoryUpdate = true;
    private KeyStore mKeyStore;
    private KeyGenerator mKeyGenerator;
    Cipher defaultCipher;
    SecretKey secretKey;
    Cipher cipherNotInvalidated;
    private AppUtils appUtils;
    private boolean hasStream = false;
    private String streamName = null;
    private static final String KEY_NAME = "hitasoft";
    private char[] KEY_PASSWORD = KEY_NAME.toCharArray();
    String oneSignalId = null;

    TextureView textureView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /*
         * getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
         * WindowManager.LayoutParams.FLAG_FULLSCREEN);
         * View decorView = getWindow().getDecorView();
         * int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
         * View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
         * decorView.setSystemUiVisibility(uiOptions);
         */

        overridePendingTransition(0, 0);
        CommonFun.INSTANCE.changesStatusBarColor(this, true);
        setContentView(R.layout.activity_splash);

        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        // OneSignal.addSubscriptionObserver(this);

        try {
            StorageUtils.getInstance(this).clearVideoCache();
            StorageUtils.getInstance(this).deleteCacheDir();
        } catch (Exception e) {
            e.printStackTrace();
        }

        DevicePref.getInstance(getApplicationContext());
        DevicePref.putInt(DevicePref.SCREEN_WIDTH, AppUtils.getScreenWidth(this));
        DevicePref.putInt(DevicePref.SCREEN_HEIGHT, AppUtils.getScreenHeight(this));
        Timber.d("onCreate: %d, %d", DevicePref.getInstance(this).getInt(DevicePref.SCREEN_HEIGHT, 0),
                DevicePref.getInstance(this).getInt(DevicePref.SCREEN_WIDTH, 0));
        new GetAppDefaultTask().execute();

        App.isAppOpened = false;
        appUtils = new AppUtils(this);

        executor = Executors.newSingleThreadExecutor();
        appUtils.hideKeyboard(this);
        initView();

        // printHashKey(SplashActivity.this);
        // start service for observing intents
        // startService(new Intent(this, LockscreenService.class));
        // printHashKey();
        // checkUser();
        TextView textView = findViewById(R.id.tvVersionName);
        textView.setText("App Version : " + InfoUtils.INSTANCE.getVersionName(this));
        fromPlayStore();
      //  getClipboardData();
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void initView() {
        // splashImage = findViewById(R.id.splashImage);
        AppUtils.callerList = new ArrayList<>();
        dbHelper = DBHelper.getInstance(this);
        // splashImage.setImageDrawable(getDrawable(R.drawable.ic_splash));
        textureView = findViewById(R.id.textureView);
        // VideoAddon.initVideo(textureView, SplashActivity.this, "splash.mp4");
    }

    public static void printHashKey(Context pContext) {
        try {
            PackageInfo info = pContext.getPackageManager().getPackageInfo(pContext.getPackageName(),
                    PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String hashKey = new String(Base64.encode(md.digest(), 0));
                Log.i("TAG", "printHashKey() Hash Key: " + hashKey);
            }
        } catch (NoSuchAlgorithmException e) {
            // Log.e(TAG, "printHashKey()", e);
        } catch (Exception e) {
            // Log.e(TAG, "printHashKey()", e);
        }
    }

    private void checkForUpdate() {
        /*
         * FakeAppUpdateManager fakeAppUpdateManager = new FakeAppUpdateManager(this);
         * fakeAppUpdateManager.setUpdateAvailable(3); // add app version code greater
         * than current version.
         * fakeAppUpdateManager.getAppUpdateInfo().addOnSuccessListener(new
         * OnSuccessListener<AppUpdateInfo>() {
         * 
         * @Override
         * public void onSuccess(AppUpdateInfo appUpdateInfo) {
         * if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
         * && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
         * System.out.println("checkForAppUpdateAvailability");
         * }
         * }
         * });
         */
        if (Constants.INAPP_UPDATE) {
            int appUpdateType = isMandatoryUpdate ? AppUpdateType.IMMEDIATE : AppUpdateType.FLEXIBLE;
            int requestCode = isMandatoryUpdate ? Constants.REQUEST_APP_UPDATE_IMMEDIATE
                    : Constants.REQUEST_APP_UPDATE_FLEXIBLE;
            // Creates instance of the manager.
            appUpdateManager = AppUpdateManagerFactory.create(getApplicationContext());
            listener = state -> {
                Timber.d("checkForUpdate: %s", state.installStatus());
                // (Optional) Provide a download progress bar.
                if (state.installStatus() == InstallStatus.DOWNLOADING) {
                    long bytesDownloaded = state.bytesDownloaded();
                    long totalBytesToDownload = state.totalBytesToDownload();
                    // Implement progress bar.

                } else if (state.installStatus() == InstallStatus.DOWNLOADED) {
                    // After the update is downloaded, show a notification
                    // and request user confirmation to restart the app.
                    // When status updates are no longer needed, unregister the listener.
                    appUpdateManager.completeUpdate();
                    appUpdateManager.unregisterListener(listener);
                    popupSnackbarForCompleteUpdate();
                }
            };

            // Returns an intent object that you use to check for an update.
            Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();
            // Checks that the platform will allow the specified type of update.
            appUpdateInfoTask.addOnSuccessListener(appUpdateInfo -> {
                if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                    if (appUpdateType == AppUpdateType.IMMEDIATE && appUpdateInfo.isUpdateTypeAllowed(appUpdateType)) {
                        // Request the update.
                        startAppUpdateImmediate(appUpdateInfo);
                    } else if (appUpdateType == AppUpdateType.FLEXIBLE
                            && appUpdateInfo.isUpdateTypeAllowed(appUpdateType)) {
                        // Request the update.
                        appUpdateManager.registerListener(listener);
                        startAppUpdateFlexible(appUpdateInfo);
                    }
                } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_NOT_AVAILABLE) {
                    checkUser();
                } else {
                    checkUser();
                }
            }).addOnFailureListener(e -> {
                checkUser();
            });
        } else {
            checkUser();
        }
    }

    private void startAppUpdateImmediate(AppUpdateInfo appUpdateInfo) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    this,
                    AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE)
                            .setAllowAssetPackDeletion(false)
                            .build(),
                    Constants.REQUEST_APP_UPDATE_IMMEDIATE);
        } catch (IntentSender.SendIntentException e) {
            e.printStackTrace();
        }
    }

    private void startAppUpdateFlexible(AppUpdateInfo appUpdateInfo) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    this,
                    AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE)
                            .setAllowAssetPackDeletion(false)
                            .build(),
                    // Include a request code to later monitor this update request.
                    Constants.REQUEST_APP_UPDATE_FLEXIBLE);
        } catch (IntentSender.SendIntentException e) {
            e.printStackTrace();
            unregisterInstallStateUpdListener();
        }
    }

    /**
     * Checks that the update is not stalled during 'onResume()'.
     * However, you should execute this check at all app entry points.
     */
    private void checkNewAppVersionState() {
        if (appUpdateManager != null) {
            appUpdateManager
                    .getAppUpdateInfo()
                    .addOnSuccessListener(
                            appUpdateInfo -> {
                                // FLEXIBLE:
                                // If the update is downloaded but not installed,
                                // notify the user to complete the update.
                                if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                                    popupSnackbarForCompleteUpdate();
                                }
                                Timber.d("checkNewAppVersionState: %s", appUpdateInfo.updateAvailability());
                                // IMMEDIATE:
                                if (appUpdateInfo
                                        .updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                                    // If an in-app update is already running, resume the update.
                                    startAppUpdateImmediate(appUpdateInfo);
                                } else if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                                    // If an in-app update is already running, resume the update.
                                    int versionCode = BuildConfig.VERSION_CODE;
                                    Timber.d("checkNewAppVersionState: %s", versionCode);
                                } else {

                                }
                            })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Timber.e("checkNewAppVersionState: %s", e.getMessage());
                            checkUser();
                        }
                    });
        }

    }

    private void checkUser() {
        App.isAppOpened = true;
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        checkIsFromLink();
                    }
                }, 500);
            }
        });
    }

    private void checkUserIsLoggedIn() {
        Log.e(TAG, "checkUserIsLoggedIn1" + Constants.TAG_STREAM_HOST);
        if (SharedPref.getBoolean("isLogged", false)) {

            if (!AppUtils.callerList.contains(GetSet.getUserId())) {
                AppUtils.callerList.add(GetSet.getUserId());
            }
            dbHelper.updateChatsOnline();
            dbHelper.updateChatsTyping();
            GetSet.setLogged(true);
            GetSet.setUserId(SharedPref.getString(SharedPref.USER_ID, null));
            GetSet.setLoginId(SharedPref.getString(SharedPref.LOGIN_ID, null));
            GetSet.setAuthToken(SharedPref.getString(SharedPref.AUTH_TOKEN, null));
            GetSet.setName(SharedPref.getString(SharedPref.NAME, null));
            GetSet.setUserImage(SharedPref.getString(SharedPref.USER_IMAGE, null));
            GetSet.setAge(SharedPref.getString(SharedPref.AGE, null));
            GetSet.setDob(SharedPref.getString(SharedPref.DOB, null));
            GetSet.setGender(SharedPref.getString(SharedPref.GENDER, null));
            /* GetSet.setLocation(SharedPref.getString(SharedPref.LOCATION, null)); */
            GetSet.setGems(SharedPref.getFloat(SharedPref.GEMS, 0));
            GetSet.setGifts(SharedPref.getLong(SharedPref.GIFTS, 0));
            Log.d(TAG, "checkUserIsLoggedIn_getGifts: " + GetSet.getGifts());
            GetSet.setVideos(SharedPref.getLong(SharedPref.VIDEOS, 0));
            GetSet.setVideosHistory(SharedPref.getLong(SharedPref.VIDEOS_HISTORY, 0));
            GetSet.setFollowersCount(SharedPref.getString(SharedPref.FOLLOWERS_COUNT, null));
            GetSet.setFollowingCount(SharedPref.getString(SharedPref.FOLLOWINGS_COUNT, null));
            GetSet.setInterestsCount(SharedPref.getInt(SharedPref.INTEREST_COUNT, 0));
            GetSet.setFriendsCount(SharedPref.getInt(SharedPref.FRIENDS_COUNT, 0));
            GetSet.setUnlocksLeft(SharedPref.getInt(SharedPref.UNLOCKS_LEFT, 0));
            View decorView = getWindow().getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);

            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Timber.d("splashTest: LoginActivity enter");
            if (SharedPref.getString("storyBoard", "false").equals("false")) {
                // Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                Intent intent = new Intent(getApplicationContext(), StoryBoardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            } else {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
            }
            finish();

            // showInterest();
        }

        /* SplashActivity.this.finish(); */
    }

    DialogInterest interestDialog;

    private void showInterest() {

        interestDialog = new DialogInterest();
        interestDialog.setContext(SplashActivity.this);
        interestDialog.setFrom(Constants.TAG_SIGNUP);
        interestDialog.setCallBack((o, trim) -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();

            // profileDialog.dismiss();
            // imageDialog.dismiss();
            interestDialog.dismiss();

            /*
             * if (trim.equals("skip")) {
             * 
             * } else {
             * 
             * startActivity(new Intent(MainActivity.this, MainActivity.class));
             * finish();
             * }
             */

        });
        interestDialog.setCancelable(false);
        interestDialog.show(getSupportFragmentManager(), TAG);
    }

    public void checkFingerPrintEnabled() {
        if (SharedPref.getBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false) && appUtils.checkIsDeviceEnabled(this)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                secretKey = getSecretKey();
                defaultCipher = getCipher();
                generateSecretKey();
                if (defaultCipher != null && secretKey != null) {
                    try {
                        defaultCipher.init(Cipher.ENCRYPT_MODE, secretKey);
                    } catch (InvalidKeyException e) {
                        e.printStackTrace();
                    }
                }
            }

            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
            if (BiometricManager.from(this).canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS) {
                // if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // generateSecretKey();
                // createKey(Constants.DEFAULT_KEY_NAME, true);
                // createKey(Constants.KEY_NAME_NOT_INVALIDATED, false);
                // }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    openBioMetricDialog();
                    // openFingerPrintDialog();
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
                    Intent i = km.createConfirmDeviceCredentialIntent(getString(R.string.authentication_required),
                            getString(R.string.password));
                    startActivityForResult(i, Constants.DEVICE_LOCK_REQUEST_CODE);
                } else {
                    checkUser();
                }
            }
        } else {
            SharedPref.putBoolean(SharedPref.IS_FINGERPRINT_LOCKED, false);
            checkForUpdate();
        }
    }

   /* private void checkIsFromLink() {
        Log.e(TAG, "checkIsFromLink : ");
        if (SharedPref.getBoolean("isLogged", false)) {
            // FirebaseDynamicLinks.getInstance().getDynamicLink(getIntent()).addOnSuccessListener(new
            // OnSuccessListener<PendingDynamicLinkData>()
            // {
            // @Override
            // public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
            // Uri deepLink = null;
            // if (pendingDynamicLinkData != null) {
            // deepLink = pendingDynamicLinkData.getLink();
            // }
            // Log.e(TAG, "onSuccess::::::::: " + deepLink);
            // if (deepLink != null) {
            // if (deepLink.getQueryParameter("referal_code") != null) {
            // String referalCode = deepLink.getQueryParameter("referal_code");
            // SharedPref.putString(SharedPref.REFERAL_CODE, referalCode);
            // } else if (deepLink.getQueryParameter("stream_name") != null) {
            // streamName = deepLink.getQueryParameter("stream_name");
            // hasStream = true;
            // getStreamDetails(streamName);
            // } else if (deepLink.getQueryParameter("profile") != null) {
            // String profileId = deepLink.getQueryParameter("profile");
            // getProfile(profileId);
            // }
            // } else {
            // checkUserIsLoggedIn();
            // SharedPref.putString(SharedPref.REFERAL_CODE, "");
            // }
            // }
            // }).addOnFailureListener(new OnFailureListener()
            // {
            // @Override
            // public void onFailure(@NonNull Exception e) {
            // checkUserIsLoggedIn();
            // Log.e(TAG, "onFailure::::::: " + e.getMessage());
            // }
            // });

            Uri data = getIntent().getData();
            if (data != null && data.getPath().startsWith("/referal_code")) {
                //old code
                String referal_code = data.getLastPathSegment();
                Log.d(TAG, "referal_cod_new : " + referal_code);
                SharedPref.putString(SharedPref.REFERAL_CODE, referal_code);


            } else if (data != null && data.getPath().startsWith("/stream_name")) {
                String video = data.getLastPathSegment();
                streamName = video;
                hasStream = true;
                getStreamDetails(streamName);
            } else if (data != null && data.getPath().startsWith("/shareprofile")) {
                String shareprofile = data.getLastPathSegment();
                getProfile(shareprofile);
            } else {
                checkUserIsLoggedIn();
                SharedPref.putString(SharedPref.REFERAL_CODE, "");
            }

        } else {
            checkUserIsLoggedIn();
        }

    }*/


    //new code
    private void checkIsFromLink() {
        Log.e(TAG, "checkIsFromLink : ");
        Uri data = getIntent().getData();
        if (data != null) {
            if (data.getPath().startsWith("/referal_code")) {
                String referal_code = data.getQueryParameter("referal_code");
                if (referal_code == null || referal_code.isEmpty()) {
                    referal_code = data.getLastPathSegment();
                }
                SharedPref.putString(SharedPref.REFERAL_CODE, referal_code);
                Log.d(TAG, "referal_cod_new : " + referal_code);
            } else if (data.getPath().startsWith("/stream_name")) {
                streamName = data.getLastPathSegment();
                hasStream = true;
            } else if (data.getPath().startsWith("/shareprofile")) {
                if (SharedPref.getBoolean("isLogged", false)) {
                    String shareprofile = data.getLastPathSegment();
                    getProfile(shareprofile);
                }else{
                    checkUserIsLoggedIn();
                }

            }
        }

        // THEN check login state
        if (SharedPref.getBoolean("isLogged", false)) {
            if (hasStream && streamName != null) {
                getStreamDetails(streamName);
            } else {
                checkUserIsLoggedIn();
            }
        } else {
            checkUserIsLoggedIn(); // → StoryBoardActivity, but referral code is already saved
        }
    }

    private void fromPlayStore() {
        InstallReferrerClient referrerClient = InstallReferrerClient.newBuilder(this).build();
        referrerClient.startConnection(new InstallReferrerStateListener() {
            @Override
            public void onInstallReferrerSetupFinished(int responseCode) {
                if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                    try {
                        ReferrerDetails response = referrerClient.getInstallReferrer();
                        String referrerUrl = response.getInstallReferrer();
                        Log.d(TAG, "referrerUrl: " + referrerUrl);

                        if (referrerUrl != null && !referrerUrl.isEmpty() && referrerUrl.startsWith("referal_code=")) {

                            String code = referrerUrl.replace("referal_code=", "").trim();
                            Log.d(TAG, "referral_code from store: " + code);

                            // Check 1: Ignore default/organic/invalid Play Store values
                            boolean isDefaultValue = code.isEmpty()
                                    || code.equalsIgnoreCase("appstore")
                                    || code.equalsIgnoreCase("organic")
                                    || code.equalsIgnoreCase("utm_source")
                                    || code.equalsIgnoreCase("(not set)")
                                    || code.equalsIgnoreCase("unknown");

                            if (isDefaultValue) {
                                Log.d(TAG, "Ignored default referrer value: " + code);
                                return;
                            }

                            // Check 2: Skip if already sent to server
                            boolean alreadySent = SharedPref.getBoolean("referral_sent", false);
                            if (alreadySent) {
                                Log.d(TAG, "Referral already sent to server, skipping: " + code);
                                return;
                            }

                            // Check 3: Only save if REFERAL_CODE is currently empty
                            String existingCode = SharedPref.getString(SharedPref.REFERAL_CODE, "");
                            if (existingCode == null || existingCode.isEmpty()) {
                                SharedPref.putString(SharedPref.REFERAL_CODE, code); //save code
                                Log.d(TAG, "Referral code saved: " + code);
                            } else {
                                Log.d(TAG, "Referral code already pending, skipping: " + existingCode);
                            }
                        }

                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onInstallReferrerServiceDisconnected() {}
        });
    }


   /* private void getClipboardData() {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null && clipboard.hasPrimaryClip()) {
            ClipData clipData = clipboard.getPrimaryClip();
            if (clipData != null && clipData.getItemCount() > 0) {
                ClipData.Item item = clipData.getItemAt(0);
                CharSequence pasteData = item.getText();
                if (pasteData != null) {
                    String text = pasteData.toString().trim();
                    Log.d("Clipboard", "Clipboard text: " + text);
                    //only allow 8 characters
                    if (text.length() == 8 && text.matches("^[A-Za-z0-9]+$")) {
                        Log.d(TAG, "referral_code: " + text);
                        SharedPref.putString(SharedPref.REFERAL_CODE, text);

                    } else {
                        // ❌ invalid → use existing local value
                        Log.d(TAG, "Invalid referrer code: " + text);

                    }
                }
            }
        }
    }*/


    private void getProfile(String profileId) {
        Log.e(TAG, "getProfile: ::::::::" + profileId);
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.putExtra(Constants.TAG_FROM, "checkLink");
        intent.putExtra(Constants.TAG_USER_ID, profileId);
        intent.putExtra(Constants.TAG_USER_NAME, "");
        startActivity(intent);
    }

    public void getStreamDetails(String streamName) {
        Log.e(TAG, "getstreamdetails : " + Constants.TAG_STREAM_HOST);
        if (SharedPref.getBoolean("isLogged", false)) {
            if (NetworkReceiver.isConnected()) {
                apiInterface.getStreamDetails(GetSet.getUserId(), streamName).enqueue(new Callback<StreamDetails>() {
                    @Override
                    public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                        if (response.isSuccessful()) {
                            if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                StreamDetails streamDetails = response.body();
                                if (streamDetails.getStreamBlocked() == 1) {
                                    App.makeToast(getString(R.string.broadcast_deactivated_by_admin));
                                } else {
                                    boolean isAccess = false;
                                    String mode = streamDetails.mode;
                                    if (Objects.equals(mode, "private")) {
                                        String publisher_id = streamDetails.publisherId;
                                        List<String> groupmembers = streamDetails.getGroup_members();
                                        if ((groupmembers != null && groupmembers.contains(GetSet.getUserId()))
                                                || publisher_id == GetSet.getUserId()) {
                                            isAccess = true;
                                        } else {
                                            isAccess = false;
                                        }
                                    } else {
                                        isAccess = true;
                                    }

                                    if (isAccess) {
                                        if (streamDetails.type.equals(StreamConstants.TAG_LIVE)) {

                                            // Aug4 crash fixes
                                            if (!TextUtils.isEmpty(GetSet.getUserId())) {
                                                ZEGOSDKManager.getInstance().connectUser(GetSet.getUserId(),
                                                        GetSet.getUserName(), new ZEGOSDKCallBack() {
                                                            @Override
                                                            public void onResult(int errorCode, String message) {

                                                            }
                                                        });
                                                if (streamDetails.streamblock.equals("false")) {
                                                    if (streamDetails.streamkickout.equals("false")) {
                                                        ZEGOLiveStreamingManager.getInstance().init();
                                                        isWentToLive = true;
                                                        Intent intent = new Intent(SplashActivity.this,
                                                                /* PkLiveStreamingActivity.class */SwipeLiveActivity.class);
                                                        intent.putExtra("from", "viewer"); // from this page
                                                        intent.putExtra("isfromLink", "true"); // from this page
                                                        intent.putExtra("type", streamDetails.type);
                                                        intent.putExtra("publisherName", streamDetails.getPostedBy());
                                                        intent.putExtra(StreamConstants.TAG_TITLE,
                                                                streamDetails.getTitle());
                                                        intent.putExtra(StreamConstants.TAG_STREAM_NAME,
                                                                streamDetails.getName());
                                                        intent.putExtra(StreamConstants.TAG_INVITE_LINK,
                                                                streamDetails.getInviteLink());
                                                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                                                        intent.putExtra("hostId", streamDetails.publisherId);
                                                        intent.putExtra("hostName", streamDetails.postedBy);
                                                        intent.putExtra("hostImage", streamDetails.publisherImage);
                                                        intent.putExtra("host", false);
                                                        intent.putExtra("liveID", streamDetails.getName());
                                                        intent.putExtra("profile_verified",
                                                                streamDetails.getProfile_verified() + "");
                                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                                | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                                        startActivity(intent);
                                                    } else {
                                                        Toast.makeText(getApplicationContext(),
                                                                getString(R.string.stream_kickOut_aleart),
                                                                Toast.LENGTH_SHORT).show();
                                                        Intent intent = new Intent(getApplicationContext(),
                                                                MainActivity.class);
                                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                                | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                                        startActivity(intent);
                                                        finish();
                                                    }
                                                } else {
                                                    Toast.makeText(getApplicationContext(),
                                                            getString(R.string.stream_block_alert), Toast.LENGTH_SHORT)
                                                            .show();
                                                    Intent intent = new Intent(getApplicationContext(),
                                                            MainActivity.class);
                                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                            | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                                    startActivity(intent);
                                                    finish();
                                                }

                                            }

                                        } else {
                                            Toast.makeText(SplashActivity.this, getString(R.string.text_end_stream)
                                                    + " " + streamDetails.getPostedBy(), Toast.LENGTH_SHORT).show();
                                            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                            startActivity(intent);
                                            finish();
                                        }
                                    }

                                    /*
                                     * if (streamDetails.getType().equals(Constants.TAG_LIVE)) {
                                     * appUtils.pauseExternalAudio();
                                     * Intent i = new Intent(getApplicationContext(), SubscribeActivity.class);
                                     * Bundle arguments = new Bundle();
                                     * arguments.putSerializable(StreamConstants.TAG_STREAM_DATA, streamDetails);
                                     * i.putExtra(Constants.TAG_FROM, Constants.TAG_CHAT);
                                     * i.putExtras(arguments);
                                     * i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                     * Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                     * startActivity(i);
                                     * } else {
                                     * appUtils.pauseExternalAudio();
                                     * Intent intent = new Intent(getApplicationContext(), PlayerActivity.class);
                                     * intent.putExtra(StreamConstants.TAG_STREAM_DATA, streamDetails);
                                     * intent.putExtra(Constants.TAG_FROM, Constants.TAG_CHAT);
                                     * intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                     * Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                     * startActivity(intent);
                                     * }
                                     */
                                }
                            } else {
                                if (response.body().getMessage() != null
                                        && response.body().getMessage().equals("No Stream found")) {
                                    App.makeToast(getString(R.string.no_stream_found));
                                } else {
                                    App.makeToast(getString(R.string.something_went_wrong));
                                }
                            }
                        } else {
                            App.makeToast(getString(R.string.something_went_wrong));
                        }
                    }

                    @Override
                    public void onFailure(Call<StreamDetails> call, Throwable t) {
                        if (!call.isCanceled()) {
                            call.cancel();
                        }
                        Log.e(TAG, "onFailure: " + t.getMessage());
                    }
                });

            } else {
                App.makeToast(getString(R.string.no_internet_connection));
            }
        } else {
            // Toast.makeText(getApplicationContext(), "", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            finish();
        }
    }

    private void openBioMetricDialog() {
        biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Log.e(TAG, "onAuthenticationError: " + errorCode);
                Log.e(TAG, "onAuthenticationError: " + errString);
                if (errorCode == 7) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            App.makeToast(getString(R.string.too_many_attempts));
                            KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
                            if (km != null && km.isKeyguardSecure()) {
                                Intent i = km.createConfirmDeviceCredentialIntent(
                                        getString(R.string.authentication_required), getString(R.string.password));
                                startActivityForResult(i, Constants.DEVICE_LOCK_REQUEST_CODE);
                            }
                        }
                    });
                } else {
                    finishAndRemoveTask();
                }
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Log.e(TAG, "onAuthenticationSucceeded: " + new Gson().toJson(result));
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        checkUserIsLoggedIn();
                    }
                });
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Log.e(TAG, "onAuthenticationFailed: ");
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle(getString(R.string.security))
                .setSubtitle("")
                .setDescription(getString(R.string.touch_fingerprint_description))
                // Cannot call setNegativeButtonText() and
                // setDeviceCredentialAllowed() at the same time.
                .setNegativeButtonText(getString(R.string.cancel))
                // .setDeviceCredentialAllowed(true)
                .setConfirmationRequired(false)
                .build();

        if (defaultCipher != null) {
            biometricPrompt.authenticate(promptInfo);
        }
    }

    private void generateSecretKey() {
        // The enrolling flow for fingerprint. This is where you ask the user to set up
        // fingerprint
        // for your flow. Use of keys is necessary if you need to know if the set of
        // enrolled fingerprints has changed.
        try {
            mKeyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            KeyGenParameterSpec keyGenParameterSpec = null;
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                keyGenParameterSpec = new KeyGenParameterSpec.Builder(
                        KEY_NAME,
                        KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                        .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                        .setUserAuthenticationRequired(false)
                        .setUserAuthenticationValidityDurationSeconds(120)
                        .build();
                mKeyGenerator.init(keyGenParameterSpec);
                mKeyGenerator.generateKey();
            }
        } catch (NoSuchAlgorithmException | NoSuchProviderException | InvalidAlgorithmParameterException e) {
            e.printStackTrace();
        }
    }

    private SecretKey getSecretKey() {
        try {
            mKeyStore = KeyStore.getInstance("AndroidKeyStore");
            // Before the keystore can be accessed, it must be loaded.
            mKeyStore.load(null);
            return ((SecretKey) mKeyStore.getKey(KEY_NAME, KEY_PASSWORD));
        } catch (KeyStoreException | CertificateException | UnrecoverableKeyException | NoSuchAlgorithmException
                | IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Cipher getCipher() {
        try {
            return Cipher.getInstance(KeyProperties.KEY_ALGORITHM_AES + "/"
                    + KeyProperties.BLOCK_MODE_CBC + "/"
                    + KeyProperties.ENCRYPTION_PADDING_PKCS7);
        } catch (NoSuchAlgorithmException | NoSuchPaddingException e) {
            e.printStackTrace();
        }
        return null;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void openFingerPrintDialog() {
        FingerprintManager fingerprintManager = getSystemService(FingerprintManager.class);
        if (fingerprintManager != null && !fingerprintManager.hasEnrolledFingerprints()) {
            checkUser();
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                initCipher(defaultCipher, Constants.DEFAULT_KEY_NAME);
            }
            DialogFingerPrint dialogFingerPrint = new DialogFingerPrint();
            dialogFingerPrint.setContext(this);
            dialogFingerPrint.setCallBack(new FingerPrintCallBack() {
                @Override
                public void onPurchased(boolean withFingerprint,
                        @Nullable FingerprintManager.CryptoObject cryptoObject) {
                    if (withFingerprint) {
                        // If the user has authenticated with fingerprint, verify that using
                        // cryptography and
                        // then show the confirmation message.
                        assert cryptoObject != null;
                        tryEncrypt(cryptoObject.getCipher());
                    } else {
                        // Authentication happened with backup password. Just show the confirmation
                        // message.

                    }
                }

                @Override
                public void onError(String errorMsg) {
                    App.makeToast(errorMsg);
                    Timber.i("openFingerPrintDialog=> %s", errorMsg);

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
     * @return {@code true} if initialization is successful, {@code false} if the
     *         lock screen has
     *         been disabled or reset after the key was generated, or if a
     *         fingerprint got enrolled after
     *         the key was generated.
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
     * Creates a symmetric key in the Android Key Store which can only be used after
     * the user has
     * authenticated with fingerprint.
     *
     * @param keyName                          the name of the key to be created
     * @param invalidatedByBiometricEnrollment if {@code false} is passed, the
     *                                         created key will not
     *                                         be invalidated even if a new
     *                                         fingerprint is enrolled.
     *                                         The default value is {@code true}, so
     *                                         passing
     *                                         {@code true} doesn't change the
     *                                         behavior
     *                                         (the key will be invalidated if a new
     *                                         fingerprint is
     *                                         enrolled.). Note that this parameter
     *                                         is only valid if
     *                                         the app works on Android N developer
     *                                         preview.
     */
    @RequiresApi(api = Build.VERSION_CODES.M)
    public void createKey(String keyName, boolean invalidatedByBiometricEnrollment) {
        // The enrolling flow for fingerprint. This is where you ask the user to set up
        // fingerprint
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
            // because KeyGenParameterSpec.Builder#setInvalidatedByBiometricEnrollment is
            // only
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
     * Tries to encrypt some data with the generated key in {@link #createKey} which
     * is
     * only works if the user has just authenticated via fingerprint.
     */
    private void tryEncrypt(Cipher cipher) {
        try {
            byte[] encrypted = cipher.doFinal(Constants.SECRET_MESSAGE.getBytes());
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    checkUserIsLoggedIn();
                }
            });
        } catch (BadPaddingException | IllegalBlockSizeException e) {
            App.makeToast("Failed to encrypt the data with the generated key. " + "Retry the purchase");
            Log.e(TAG, "Failed to encrypt the data with the generated key." + e.getMessage());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        /*
         * getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
         * WindowManager.LayoutParams.FLAG_FULLSCREEN);
         * View decorView = getWindow().getDecorView();
         * int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
         * View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
         * decorView.setSystemUiVisibility(uiOptions);
         */

        if (isWentToLive) {
            // Toast.makeText(this, "hey", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);

        } else {
            checkNewAppVersionState();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterInstallStateUpdListener();
    }

    /* Displays the snackbar notification and call to action. */
    private void popupSnackbarForCompleteUpdate() {
        Snackbar snackbar = Snackbar.make(
                findViewById(R.id.splashLay),
                "An update has just been downloaded.",
                Snackbar.LENGTH_INDEFINITE);
        snackbar.setAction("RESTART", view -> appUpdateManager.completeUpdate());
        snackbar.setActionTextColor(
                getResources().getColor(R.color.colorPrimary));
        snackbar.show();
        unregisterInstallStateUpdListener();
    }

    private void addDeviceID() {
        final String token = DevicePref.getInstance(getApplicationContext()).getDeviceToken();
        final String deviceId = Settings.Secure.getString(getApplicationContext().getContentResolver(),
                Settings.Secure.ANDROID_ID);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());
        /* request.setOneSignalId(oneSignalId); */
        request.setAppVersion(InfoUtils.INSTANCE.getVersionName(this));

        Call<Map<String, String>> call3 = apiInterface.pushSignIn(request);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {

            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    public void printHashKey() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                Logging.d(TAG, "printHashKey: " + Base64.encodeToString(md.digest(), Base64.DEFAULT));
            }
        } catch (Exception e) {
            Logging.e(TAG, "printHashKey" + e.getMessage());
        }
    }

    /*
     * @Override
     * public void onOSSubscriptionChanged(OSSubscriptionStateChanges
     * osSubscriptionStateChanges) {
     * if (!osSubscriptionStateChanges.getFrom().isSubscribed() &&
     * osSubscriptionStateChanges.getTo().isSubscribed()) {
     * // get player ID
     * if (osSubscriptionStateChanges.getTo().getUserId() != null) {
     * oneSignalId = osSubscriptionStateChanges.getTo().getUserId();
     * }
     * }
     * }
     */

    @SuppressLint("StaticFieldLeak")
    private class GetAppDefaultTask extends AsyncTask<Void, Void, Void> {
        @Override
        protected Void doInBackground(Void... voids) {
            CommonApi.getAppDefaultData(SplashActivity.this);
            if (SharedPref.getBoolean("isLogged", false)) {
                addDeviceID();
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            checkFingerPrintEnabled();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.DEVICE_LOCK_REQUEST_CODE) {
            if (resultCode == RESULT_OK) {
                checkForUpdate();
            } else {
                App.makeToast(getString(R.string.unable_to_verify));
                finish();
            }
        } else if (requestCode == Constants.REQUEST_APP_UPDATE_IMMEDIATE
                || requestCode == Constants.REQUEST_APP_UPDATE_FLEXIBLE) {
            Timber.e("onActivityResult: %s, %s", requestCode, resultCode);
            if (resultCode == ActivityResult.RESULT_IN_APP_UPDATE_FAILED) {
            } else if (resultCode != RESULT_OK) {
                // If the update is cancelled or fails,
                // you can request to start the update again.
                unregisterInstallStateUpdListener();
                if (requestCode == Constants.REQUEST_APP_UPDATE_FLEXIBLE && resultCode == RESULT_CANCELED) {
                    checkUserIsLoggedIn();
                }
            }
        }
    }

    /**
     * Needed only for FLEXIBLE update
     */
    private void unregisterInstallStateUpdListener() {
        if (appUpdateManager != null && listener != null)
            appUpdateManager.unregisterListener(listener);
    }
}
