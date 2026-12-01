package com.app.pagetime.pagetime;


import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.SurfaceTexture;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Html;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.AddDeviceRequest;
import com.app.pagetime.model.AdminMessageResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.SignInRequest;
import com.app.pagetime.model.SignInResponse;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.DeviceTokenPref;
import com.app.pagetime.utils.EdgeToEdgeHelper;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.SharedPref;
import com.app.pagetime.utils.TermsHelper;
import com.facebook.CallbackManager;
import com.facebook.FacebookCallback;
import com.facebook.FacebookException;
import com.facebook.FacebookSdk;
import com.facebook.GraphRequest;
import com.facebook.GraphResponse;
import com.facebook.login.LoginManager;
import com.facebook.login.LoginResult;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.IdpResponse;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends BaseFragmentActivity implements TextureView.SurfaceTextureListener {

    private static final String TAG = LoginActivity.class.getSimpleName();
    private static final int RC_SIGN_IN = 100;

    @Override
    protected boolean shouldApplyEdgeToEdgeInsets() {
        return false;
    }

    @BindView(R.id.btnMobile)
    Button btnMobile;
    @BindView(R.id.btnFacebook)
    Button btnFacebook;
    @BindView(R.id.txtTerms)
    TextView txtTerms;
    @BindView(R.id.parentLay)
    FrameLayout parentLay;
    @BindView(R.id.progressBar)
    ProgressBar progressBar;
    @BindView(R.id.textureView)
    TextureView textureView;
    @BindView(R.id.iconAppLogo)
    ImageView iconAppLogo;
    private CallbackManager callbackManager;
    private ApiInterface apiInterface;
    String fbImage, fbName, fbEmail;
    // MediaPlayer instance to control playback of video file.
    private MediaPlayer mMediaPlayer;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        setContentView(R.layout.activity_login);
        ButterKnife.bind(this);
        dbHelper = DBHelper.getInstance(this);
        textureView.setSurfaceTextureListener(this);

        ViewCompat.setOnApplyWindowInsetsListener(parentLay, (view, windowInsets) -> {
            int bottomInset = windowInsets.getSystemWindowInsetBottom();
            if (EdgeToEdgeHelper.isEdgeToEdgeRequired()) {
                bottomInset = windowInsets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            }
            int bottomNavHeight = view.getPaddingBottom() + bottomInset + AppUtils.dpToPx(LoginActivity.this, 10);
            txtTerms.setTranslationY(-bottomNavHeight);
            return windowInsets;
        });
        ViewCompat.requestApplyInsets(parentLay);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        txtTerms.setText(Html.fromHtml(getString(R.string.terms_and_conditions_des)));
        TermsHelper.prefetchTerms(this);
    }

    @OnClick({R.id.btnMobile, R.id.btnFacebook, R.id.txtTerms})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnMobile:
                App.preventMultipleClick(btnMobile);
                verifyMobileNumber();
                break;
            case R.id.btnFacebook:
                App.preventMultipleClick(btnFacebook);
                if (!isFacebookConfigured()) {
                    Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
                    break;
                }
                if (!FacebookSdk.isInitialized()) {
                    FacebookSdk.sdkInitialize(getApplicationContext());
                }
                LoginManager.getInstance().logInWithReadPermissions(LoginActivity.this, Arrays.asList("public_profile", "email"));
                loginWithFacebook();
                break;
            case R.id.txtTerms:
                App.preventMultipleClick(txtTerms);
                Intent intent = new Intent(getApplicationContext(), TermsActivity.class);
                startActivity(intent);
                break;
        }
    }

    private void verifyMobileNumber() {
        // Choose authentication providers
        List<AuthUI.IdpConfig> providers = Arrays.asList(
                new AuthUI.IdpConfig.PhoneBuilder().build());
        // Create and launch sign-in intent
        startActivityForResult(
                AuthUI.getInstance()
                        .createSignInIntentBuilder()
                        .setAvailableProviders(providers)
                        .setIsSmartLockEnabled(false)
                        .setTheme(R.style.LoginAppTheme)
                        .build(),
                RC_SIGN_IN);
    }

    private boolean isFacebookConfigured() {
        String appId = getString(R.string.facebook_app_id);
        return appId != null && !appId.trim().isEmpty() && !"00000000".equals(appId.trim());
    }

    private void loginWithFacebook() {
        LoginManager.getInstance().logOut();
        callbackManager = CallbackManager.Factory.create();
        LoginManager.getInstance().registerCallback(callbackManager, new FacebookCallback<LoginResult>() {
            @Override
            public void onSuccess(LoginResult loginResult) {
                GraphRequest request = GraphRequest.newMeRequest(loginResult.getAccessToken(), new GraphRequest.GraphJSONObjectCallback() {
                    @Override
                    public void onCompleted(JSONObject profile, GraphResponse response) {
                        try {
                            fbImage = "https://graph.facebook.com/" + profile.getString("id") + "/picture?type=large";
                            fbName = profile.getString("name");
                            fbEmail = profile.getString("email");
                            signIn(profile.optString(Constants.TAG_ID), Constants.TAG_FACEBOOK, fbEmail, fbName, fbImage);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });
                Bundle parameters = new Bundle();
                parameters.putString("fields", "id,name,link, email, first_name, last_name");
                request.setParameters(parameters);
                request.executeAsync();
            }

            @Override
            public void onCancel() {
                Logging.i(TAG, "onCancel: ");
            }

            @Override
            public void onError(FacebookException error) {
                Logging.e(TAG, "onError: " + error.getMessage());
            }
        });
    }

    @Override
    protected void onActivityResult(final int requestCode, final int resultCode, final Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_SIGN_IN) {
            if (resultCode == RESULT_OK) {
                handlePhoneSignInResult(data);
            } else {
                // Sign in failed. If response is null the user canceled the
                // sign-in flow using the back button. Otherwise check
                // response.getError().getErrorCode() and handle the error.
                // ...
            }
        } else {
            callbackManager.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void handlePhoneSignInResult(Intent data) {
        String phoneNumber = resolvePhoneNumber(data);
        if (phoneNumber != null) {
            signOutFirebaseUi();
            signIn(phoneNumber, Constants.TAG_PHONENUMBER, null, null, null);
            return;
        }
        final FirebaseAuth firebaseAuth = FirebaseAuth.getInstance();
        final FirebaseAuth.AuthStateListener authStateListener = new FirebaseAuth.AuthStateListener() {
            @Override
            public void onAuthStateChanged(@NonNull FirebaseAuth auth) {
                FirebaseUser user = auth.getCurrentUser();
                if (user != null && user.getPhoneNumber() != null) {
                    auth.removeAuthStateListener(this);
                    signOutFirebaseUi();
                    signIn(user.getPhoneNumber(), Constants.TAG_PHONENUMBER, null, null, null);
                }
            }
        };
        firebaseAuth.addAuthStateListener(authStateListener);
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                firebaseAuth.removeAuthStateListener(authStateListener);
                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null && user.getPhoneNumber() != null) {
                    signOutFirebaseUi();
                    signIn(user.getPhoneNumber(), Constants.TAG_PHONENUMBER, null, null, null);
                } else {
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            }
        }, 1500);
    }

    private String resolvePhoneNumber(Intent data) {
        if (data != null) {
            IdpResponse idpResponse = IdpResponse.fromResultIntent(data);
            if (idpResponse != null && idpResponse.isSuccessful()) {
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                if (user != null && user.getPhoneNumber() != null) {
                    return user.getPhoneNumber();
                }
            }
        }
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getPhoneNumber() != null) {
            return user.getPhoneNumber();
        }
        return null;
    }

    private void signOutFirebaseUi() {
        AuthUI.getInstance()
                .signOut(this)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                    }
                });
    }

    private void signIn(String loginId, String type, String email, String name, String image) {
        if (NetworkReceiver.isConnected()) {
            showLoading();
            SignInRequest request = new SignInRequest();
            request.setLoginId(loginId);
            request.setType(type);
            Call<SignInResponse> call = apiInterface.callSignIn(request);
            call.enqueue(new Callback<SignInResponse>() {
                @Override
                public void onResponse(Call<SignInResponse> call, Response<SignInResponse> response) {
                    if (response.isSuccessful()) {
                        SignInResponse signin = response.body();
                        if (signin.getStatus().equals(Constants.TAG_TRUE)) {
                            GetSet.setLogged(true);
                            SharedPref.putBoolean(SharedPref.IS_LOGGED, true);
                            SharedPref.putString(SharedPref.LOGIN_ID, loginId);
                            SharedPref.putString(SharedPref.LOGIN_TYPE, type);
                            if (type.equalsIgnoreCase(Constants.TAG_FACEBOOK)) {
                                SharedPref.putString(SharedPref.FACEBOOK_NAME, name);
                                SharedPref.putString(SharedPref.FACEBOOK_EMAIL, email);
                                SharedPref.putString(SharedPref.FACEBOOK_IMAGE, image);
                            }
                            GetSet.setLoginId(loginId);
                            GetSet.setLoginType(type);
                            if (!signin.isAccountExists()) {
                                hideLoading();
                                goToMain();
                            } else {
                                //                            App.makeToast(signin.getLocation());
                                GetSet.setUserId(signin.getUserId());
                                GetSet.setLoginId(signin.getLoginId());
                                GetSet.setName(signin.getName());
                                GetSet.setDob(signin.getDob());
                                GetSet.setAge(signin.getAge());
                                GetSet.setGender(signin.getGender());
                                GetSet.setLocation(signin.getLocation());
                                GetSet.setAuthToken(signin.getAuthToken());
                                GetSet.setUserImage(signin.getUserImage());
                                GetSet.setFollowersCount("0");
                                GetSet.setFollowingCount("0");
                                GetSet.setInterestsCount(0);
                                GetSet.setFriendsCount(0);
                                GetSet.setUnlocksLeft(0);
                                GetSet.setGems(0L);
                                GetSet.setGifts(0L);
                                GetSet.setPremiumMember(Constants.TAG_TRUE);
                                GetSet.setPremiumExpiry("");
                                GetSet.setPrivacyAge(signin.getPrivacyAge());
                                GetSet.setPrivacyContactMe(signin.getPrivacyContactMe());
                                GetSet.setFollowNotification(signin.getFollowNotification());
                                GetSet.setChatNotification(signin.getChatNotification());
                                GetSet.setShowNotification(signin.getShowNotification());
                                GetSet.setInterestNotification(signin.getInterestNotification());
                                AppUtils.callerList.clear();
                                AppUtils.callerList.add(GetSet.getUserId());

                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                                SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                                SharedPref.putString(SharedPref.NAME, GetSet.getName());
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                                SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());
                                SharedPref.putString(SharedPref.AUTH_TOKEN, GetSet.getAuthToken());
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                                SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                                SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                                SharedPref.putInt(SharedPref.INTEREST_COUNT, GetSet.getInterestsCount());
                                SharedPref.putInt(SharedPref.FRIENDS_COUNT, GetSet.getFriendsCount());
                                SharedPref.putInt(SharedPref.UNLOCKS_LEFT, GetSet.getUnlocksLeft());
                                SharedPref.putLong(SharedPref.GEMS, GetSet.getGems());
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                                SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());

                                addDeviceID();
                            }
                        }else if (signin.getStatus().equals("deleted")) {
                            GetSet.reset();
                            SharedPref.clearAll();
                            DBHelper.getInstance(LoginActivity.this).clearDB();
                            AppWebSocket.getInstance(LoginActivity.this).disconnect();
                            Intent logout = new Intent(getApplicationContext(), LoginActivity.class);
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(logout);
                            finish();
                            Toast.makeText(LoginActivity.this, "This Account is deleted", Toast.LENGTH_SHORT).show();
                        }else if(signin.getStatus().equals("accountdeleted")){
                            opendeleteDialog();
                            hideLoading();
                        }


                        else if (signin.getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.contact_admin_desc));
                            hideLoading();
                        } else {
                            App.makeToast(getString(R.string.something_went_wrong));
                            hideLoading();
                        }
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                        hideLoading();
                    }

                }

                @Override
                public void onFailure(Call<SignInResponse> call, Throwable t) {
                    hideLoading();
                    call.cancel();
                    String message = t != null && t.getMessage() != null
                            ? t.getMessage()
                            : getString(R.string.something_went_wrong);
                    if (message.toLowerCase().contains("failed to connect")
                            || message.toLowerCase().contains("unable to resolve")
                            || message.toLowerCase().contains("timeout")) {
                        App.makeToast(getString(R.string.no_internet_connection));
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                    Logging.e(TAG, "signIn failed: " + message);
                }
            });
        } else {
            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    private void goToMain() {
        if (GetSet.getUserId() != null) {
            AppWebSocket.mInstance = null;
            AppWebSocket.getInstance(this);
        }
        hideLoading();
        if (Constants.RANDOU_ENABLED) {
            startActivity(new Intent(getApplicationContext(), com.app.pagetime.randou.MainActivity.class));
        } else {
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
        }
        finish();
    }

    private void showLoading() {
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        progressBar.setIndeterminate(true);
        progressBar.setVisibility(View.VISIBLE);
    }

    private void hideLoading() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        progressBar.setIndeterminate(false);
        progressBar.setVisibility(View.GONE);
    }

    private void addDeviceID() {
        final String token = DeviceTokenPref.getInstance(getApplicationContext()).getDeviceToken();
        final String deviceId = Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());

        Call<Map<String, String>> call3 = apiInterface.pushSignIn(request);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                String msgAt = "" + (System.currentTimeMillis() / 1000);
                String createdAt = AppUtils.getCurrentUTCTime(getApplicationContext());

                AdminMessageResponse.MessageData messageData = new AdminMessageResponse().new MessageData();
                messageData.setMsgFrom(Constants.TAG_ADMIN);
                messageData.setMsgId(GetSet.getUserId() + (System.currentTimeMillis() / 1000));
                messageData.setMsgType(Constants.TAG_TEXT);
                messageData.setMsgData("" + AdminData.welcomeMessage);
                messageData.setMsgAt(msgAt);
                messageData.setCreateaAt(createdAt);
                dbHelper.addAdminMessage(messageData);

                messageData.setMsgAt(createdAt);
                messageData.setCreateaAt(msgAt);
                int unseenCount = dbHelper.getUnseenMessagesCount(GetSet.getUserId());
                unseenCount = unseenCount + 1;
                dbHelper.addAdminRecentMessage(messageData, unseenCount);
                goToMain();
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
                goToMain();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        AppUtils.showSnack(this, parentLay, isConnected);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int i, int i1) {
        Surface surface = new Surface(surfaceTexture);

        try {
            AssetFileDescriptor afd = getAssets().openFd("loginvideo.mp4");
            mMediaPlayer = new MediaPlayer();
            mMediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            mMediaPlayer.setSurface(surface);
            mMediaPlayer.setLooping(true);
            mMediaPlayer.prepareAsync();
            mMediaPlayer.setVolume(0, 0);

            // Play video when the media source is ready for playback.
            mMediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    mediaPlayer.start();
                }
            });

        } catch (IllegalArgumentException | SecurityException | IllegalStateException | IOException e) {
            Logging.d(TAG, "onSurfaceTextureAvailable: " + e.getMessage());
        }
    }



    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int i, int i1) {

    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
        return false;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {

    }

    private void opendeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this,R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.contact_admin));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.setCancelable(false);
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTextColor(getResources().getColor(R.color.colorPrimary));
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }
}
