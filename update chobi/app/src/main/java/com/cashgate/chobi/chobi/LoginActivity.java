package com.cashgate.chobi.chobi;

import static android.Manifest.permission.ACCESS_COARSE_LOCATION;
import static android.Manifest.permission.ACCESS_FINE_LOCATION;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.graphics.Typeface;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.text.Html;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.ActivityLoginMobile;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.AddDeviceRequest;
import com.cashgate.chobi.model.AdminMessageResponse;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.SignInRequest;
import com.cashgate.chobi.model.SignInResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.InfoUtils;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract;
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult;
import com.google.android.gms.auth.api.Auth;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInResult;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;

import java.io.IOException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class LoginActivity extends BaseFragmentActivity
        /*implements OSSubscriptionObserver */ {

    private static final String TAG = LoginActivity.class.getSimpleName();
    MaterialButton btnMobile, btnInsta;
    MaterialButton btnGoogle;
    MaterialButton btnAws;
    MaterialButton btnFacebook;
    TextView txtTerms;
    FrameLayout parentLay;
    ProgressBar progressBar;
    ImageView iconAppLogo;
    MaterialCheckBox mCheckBox;
    TextureView textureView;
    private ActivityResultLauncher<Intent> mobileResultLauncher;
    private ApiInterface apiInterface;
    private MediaPlayer mMediaPlayer;
    // MediaPlayer instance to control playback of video file.
    private DBHelper dbHelper;
    String oneSignalId = null;

    String location = "";

    private GoogleSignInClient mGoogleSignInClient;
    boolean mSignInClicked;
    private static final int RC_SIGN_IN = 9001;
    private AlertDialog liveEndDialog;

    double lat = 0, lng = 0;

    // initializing
    // FusedLocationProviderClient
    // object
    FusedLocationProviderClient mFusedLocationClient;
    int PERMISSION_ID = 44;

    // To logout from gplus account
    private void googleLogout() {
        if (mGoogleSignInClient != null) {
            mGoogleSignInClient.signOut()
                    .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            // ...
                        }
                    });
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

      /*  getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);*/
  /*      View decorView = getWindow().getDecorView();
        //int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;
        int uiOptions = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        decorView.setSystemUiVisibility(uiOptions);*/

        overridePendingTransition(0, 0);
        setContentView(R.layout.activity_login);
        startActivity(new Intent(this,MainActivity.class));
        finish();
//        findViews();
       /* dbHelper = DBHelper.getInstance(this);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        Initializer.context = this;
        findViews();
        initActivityResultLauncher();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
//                .requestIdToken(getString(R.string.glog))
                .requestEmail()
                .requestProfile()
                .build();

        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        initClickListener();
        initZEGOSDK();
        //Addon
//        textureView.setSurfaceTextureListener(this);

        *//*parentLay.setOnApplyWindowInsetsListener((view, windowInsets) -> {
            int bottomNavHeight = view.getPaddingBottom() + windowInsets.getSystemWindowInsetBottom() + AppUtils.dpToPx(LoginActivity.this, 10);
            txtTerms.setTranslationY(-bottomNavHeight);
            return windowInsets.consumeSystemWindowInsets();
        });*//*

        txtTerms.setText(Html.fromHtml(getString(R.string.terms_and_conditions_des)));
        //OneSignal.addSubscriptionObserver(this);

        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
*/
        // method to get the location
//        getLastLocation();/* dbHelper = DBHelper.getInstance(this);
//        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
//        Initializer.context = this;
//        findViews();
//        initActivityResultLauncher();
//
//        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
////                .requestIdToken(getString(R.string.glog))
//                .requestEmail()
//                .requestProfile()
//                .build();
//
//        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
//
//        initClickListener();
//        initZEGOSDK();
//        //Addon
////        textureView.setSurfaceTextureListener(this);
//
//        *//*parentLay.setOnApplyWindowInsetsListener((view, windowInsets) -> {
//            int bottomNavHeight = view.getPaddingBottom() + windowInsets.getSystemWindowInsetBottom() + AppUtils.dpToPx(LoginActivity.this, 10);
//            txtTerms.setTranslationY(-bottomNavHeight);
//            return windowInsets.consumeSystemWindowInsets();
//        });*//*
//
//        txtTerms.setText(Html.fromHtml(getString(R.string.terms_and_conditions_des)));
//        //OneSignal.addSubscriptionObserver(this);
//
//        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
//*/
    }

    @SuppressLint("MissingPermission")
    private void getLastLocation(String from) {
        // check if permissions are given

        List<String> permissions = Arrays.asList(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION);
        requestPermissionIfNeeded(permissions, new RequestCallback() {

            @Override
            public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                 @NonNull List<String> deniedList) {

                if (allGranted) {
                    // check if location is enabled
                    if (isLocationEnabled()) {

                        // getting last
                        // location from
                        // FusedLocationClient
                        // object
                        mFusedLocationClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                            @Override
                            public void onComplete(@NonNull Task<Location> task) {
                                if (task.isSuccessful()) {
                                    Location location = task.getResult();
                                    if (location == null) {
                                        requestNewLocationData();
                                    } else {
                                        lat = location.getLatitude();
                                        lng = location.getLongitude();
                                        getLocation(LoginActivity.this, lat, lng);
                                    }
                                }
                            }
                        });
                        switch (from) {
                            case "google":
                                mSignInClicked = true;
                                googleLogout();
                                Intent signInIntent = mGoogleSignInClient.getSignInIntent();
                                startActivityForResult(signInIntent, RC_SIGN_IN);
                                break;
                            case "mobile":
                                App.preventMultipleClick(btnMobile);
                                verifyMobileNumber();
                                break;
                            case "aws":
                                App.preventMultipleClick(btnAws);
                                startActivity(new Intent(getApplicationContext(), ActivityLoginMobile.class));
                                break;
                            case "insta":
                                App.preventMultipleClick(btnInsta);
                                instaAuth();
                                break;
                        }
                    } else {
                        new AlertDialog.Builder(LoginActivity.this)
                                .setMessage("Turn on your location service!")
                                .setPositiveButton("Settings", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface paramDialogInterface, int paramInt) {
                                        startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                                    }
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
//                        Toast.makeText(LoginActivity.this, "Turn on your location service!", Toast.LENGTH_SHORT).show();
                    }
                }


            }
        });
/*        if (checkPermissions()) {

            // check if location is enabled
            if (isLocationEnabled()) {

                // getting last
                // location from
                // FusedLocationClient
                // object
                mFusedLocationClient.getLastLocation().addOnCompleteListener(new OnCompleteListener<Location>() {
                    @Override
                    public void onComplete(@NonNull Task<Location> task) {
                        Location location = task.getResult();
                        if (location == null) {
                            requestNewLocationData();
                        } else {
                            lat=location.getLatitude();
                            lng=location.getLongitude();
                            getLocation(LoginActivity.this,lat,lng);
                        }
                    }
                });
            } else {
                Toast.makeText(this, "Please turn on" + " your location...", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivity(intent);
            }
        } else {
            // if permissions aren't available,
            // request for permissions
            requestPermissions();
        }*/
    }

    private void instaAuth() {

        List<String> scopes = Arrays.asList("user_profile");

        AuthUser.connectInstagram(scopes, new AuthData.AuthCallback() {
            @Override
            public void onSuccess(SocialUser socialUser) {
                Log.d(TAG, "Instalogin userId:" + new Gson().toJson(socialUser));
                signIn(socialUser.userId, "instagram", "", socialUser.username, "");
            }

            @Override
            public void onError(Throwable error) {
                Log.d(TAG, "Instalogin onError" + error.getMessage());

            }

            @Override
            public void onCancel() {
                Log.d(TAG, "Instalogin Canceled");
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void requestNewLocationData() {

        // Initializing LocationRequest
        // object with appropriate methods
        LocationRequest mLocationRequest = new LocationRequest();
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        mLocationRequest.setInterval(5);
        mLocationRequest.setFastestInterval(0);
        mLocationRequest.setNumUpdates(1);

        // setting LocationRequest
        // on FusedLocationClient
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mFusedLocationClient.requestLocationUpdates(mLocationRequest, mLocationCallback, Looper.myLooper());
    }


    private LocationCallback mLocationCallback = new LocationCallback() {

        @Override
        public void onLocationResult(LocationResult locationResult) {
            Location mLastLocation = locationResult.getLastLocation();
            lat = mLastLocation.getLatitude();
            lng = mLastLocation.getLongitude();
            getLocation(LoginActivity.this, lat, lng);
        }
    };

    // method to check for permissions
    private boolean checkPermissions() {
        return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;

        // If we want background location
        // on Android 10.0 and higher,
        // use:
        // ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    // method to request for permissions
    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_ID);
    }

    // method to check
    // if location is enabled
    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) || locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    // If everything is alright then
   /* @Override
    public void
    onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_ID) {
            boolean isPermissionEnabled = false;
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    isPermissionEnabled = false;
                    break;
                } else {
                    isPermissionEnabled = true;
                }
            }

            if (!isPermissionEnabled) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (shouldShowRequestPermissionRationale(ACCESS_COARSE_LOCATION) &&
                            shouldShowRequestPermissionRationale(ACCESS_FINE_LOCATION)) {
                        ActivityCompat.requestPermissions(this, new String[]{ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION}, PERMISSION_ID);
                    }
                }
            } else {
                getLastLocation();
            }
        }


    }*/

    public String getLocation(Context context, double latitude, double longitude) {
        Geocoder geoCoder = new Geocoder(context, Locale.US);

        String location = "";
        try {
            List<Address> addresses = geoCoder.getFromLocation(latitude, longitude, 1);
            if (addresses.size() > 0) {
                //for (int i=0; i<addresses.get(0).getMaxAddressLineIndex();i++)
                location = addresses.get(0).getLocality() + "," + addresses.get(0).getAdminArea() + "," + addresses.get(0).getCountryName();
                Log.e(TAG, "getLocation: :::::::" + location);
            }
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        GetSet.setLocation(location);
        return location;
    }

    private void findViews() {
        btnInsta = findViewById(R.id.btnInsta);
        btnMobile = findViewById(R.id.btnMobile);
        btnGoogle = findViewById(R.id.btnGoogle);
        btnAws = findViewById(R.id.btnAws);
        txtTerms = findViewById(R.id.txtTerms);
        parentLay = findViewById(R.id.parentLay);
        progressBar = findViewById(R.id.progressBar);
        iconAppLogo = findViewById(R.id.iconAppLogo);
        mCheckBox = findViewById(R.id.mcheckbox);
        textureView = findViewById(R.id.textureView);
//        if(AdminData.aws_pinpoint_status!=null&&AdminData.aws_pinpoint_status.equals("true")){
//        btnAws.setVisibility(View.VISIBLE);
//        }else {
//            btnAws.setVisibility(View.GONE);
//        }
    }

    private void initActivityResultLauncher() {
        mobileResultLauncher = registerForActivityResult(new FirebaseAuthUIActivityResultContract(), new ActivityResultCallback<FirebaseAuthUIAuthenticationResult>() {
            @Override
            public void onActivityResult(FirebaseAuthUIAuthenticationResult result) {
                if (result.getResultCode() == RESULT_OK) {
                    // Successfully signed in
                    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                    if (user != null && user.getPhoneNumber() != null) {
                        Log.e("TAG Phone", user.getPhoneNumber());
                        signIn(user.getPhoneNumber(), Constants.TAG_PHONENUMBER, null, null, null);
                    }
                    AuthUI.getInstance()
                            .signOut(LoginActivity.this)
                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                public void onComplete(@NonNull Task<Void> task) {

                                }
                            });
                    // ...
                } else {
                    // Sign in failed. If response is null the user canceled the
                    // sign-in flow using the back button. Otherwise check
                    // response.getError().getErrorCode() and handle the error.
                    // ...
//                    Timber.e("onActivityResult: %s", new Gson().toJson(result));
//                    Toast.makeText(LoginActivity.this, ""+result.getIdpResponse().getError().getLocalizedMessage(), Toast.LENGTH_SHORT).show();
//                    Timber.e("onActivityResult: %s", result.getResultCode());
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.v(TAG, "onactivity");
       /* if (requestCode == RC_SIGN_IN) {
            GoogleSignInResult result = Auth.GoogleSignInApi.getSignInResultFromIntent(data);
            if (result.isSuccess()) {
                // Sign-in was successful, handle it
                GoogleSignInAccount account = result.getSignInAccount();
                handleSignInResult(account);
                // Proceed with your app logic
            } else {
                // Sign-in failed, handle the error
                int errorCode = result.getStatus().getStatusCode();
                Log.e(TAG, "Sign-in error code: " + errorCode);
                // Handle the error based on the error code
            }
//            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
//            handleSignInResult(task);
        }*/
        /*if (callbackManager != null) {
            callbackManager.onActivityResult(requestCode, resultCode, data);
        }*/
    }


    private void handleSignInResult(GoogleSignInAccount completedTask) {
        Log.v(TAG, "handleSignInResult:" + new Gson().toJson(completedTask));
//        if (completedTask.) {
        // Signed in successfully, show authenticated UI.
        try {
            GoogleSignInAccount acct = completedTask;

            String personPhoto = "";

            if (acct.getPhotoUrl() == null) {
                personPhoto = "";

            } else {
                personPhoto = acct.getPhotoUrl().toString();
            }

            HashMap<String, String> gplusData = new HashMap<String, String>();

            gplusData.put(Constants.TAG_TYPE, "google");
            gplusData.put(Constants.TAG_EMAIL, acct.getEmail());
            gplusData.put(Constants.TAG_ID, acct.getId());
            gplusData.put(Constants.TAG_FIRST_NAME, acct.getDisplayName());
            gplusData.put(Constants.TAG_LAST_NAME, "");
            gplusData.put(Constants.TAG_IMAGE_URL, personPhoto);

            signIn(acct.getEmail(), "google", acct.getEmail(), acct.getDisplayName(), personPhoto);

            Log.v(TAG, "personName" + acct.getDisplayName());
            Log.v(TAG, "personPhoto" + personPhoto);
            Log.v(TAG, "email" + acct.getEmail());
        } catch (Exception e) {
            e.printStackTrace();
        }
//        }
    }


    private void initClickListener() {

        btnGoogle.setOnClickListener(v->{
            if (mCheckBox.isChecked()) {
                getLastLocation("google");

            } else alertToast();
        });

        btnMobile.setOnClickListener(v->{
            if (mCheckBox.isChecked()) {

                getLastLocation("mobile");
                //   signIn("+905358171222", Constants.TAG_PHONENUMBER, null, null, null);

            } else alertToast();
        });

        btnAws.setOnClickListener(v->{
            if (mCheckBox.isChecked()) {
                getLastLocation("aws");
            } else alertToast();
        });

        txtTerms.setOnClickListener(v->{
            App.preventMultipleClick(txtTerms);
            Intent intent = new Intent(getApplicationContext(), PrivacyActivity.class);
            startActivity(intent);
        });


        btnInsta.setOnClickListener(v -> {

            if (mCheckBox.isChecked()) {
                getLastLocation("insta");

            } else alertToast();

        });
    }


    private void alertToast() {
        Toasty.info(LoginActivity.this, R.string.terms_of_use_warning, Toasty.LENGTH_SHORT).show();
    }

    private void verifyMobileNumber() {
        // Choose authentication providers
        List<AuthUI.IdpConfig> providers = Arrays.asList(
                new AuthUI.IdpConfig.PhoneBuilder().build());
        // Create and launch sign-in intent
        mobileResultLauncher.launch(
                AuthUI.getInstance()
                        .createSignInIntentBuilder()
                        .setAvailableProviders(providers)
                        .setTheme(R.style.CustomFirebase)
                        .setIsSmartLockEnabled(false)
                        .build());

//        startActivity(new Intent(getApplicationContext(), ActivityLoginMobile.class));
    }

    public void printKeyHash(Context pContext) {
        try {
            PackageInfo info = pContext.getPackageManager().getPackageInfo(pContext.getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String hashKey = new String(Base64.encode(md.digest(), 0));
                Timber.i("printHashKey: %s", hashKey);
            }
        } catch (Exception e) {
            Timber.e("printHashKey: %s", e.getMessage());
        }
    }

    private void signIn(String loginId, String type, String email, String name, String image) {
        if (NetworkReceiver.isConnected()) {
            showLoading();
            final String deviceId = Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);
            SignInRequest request = new SignInRequest();
            request.setLoginId(loginId);
            request.setType(type);
            request.setLocation(GetSet.getLocation() + "");
            request.setDevice_id(deviceId);
            Log.e("paramLogin", "-" + request);
            Timber.i("signIn: %s", new Gson().toJson(request));
            Call<SignInResponse> call = apiInterface.callSignIn(request);
            call.enqueue(new Callback<SignInResponse>() {
                @Override
                public void onResponse(Call<SignInResponse> call, Response<SignInResponse> response) {
                    Log.e(TAG, "SUCC : " + new Gson().toJson(response.body()));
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

                                // App.makeToast(signin.getLocation());

                                GetSet.setUserId(signin.getUserId());
                                GetSet.setLoginId(signin.getLoginId());
                                GetSet.setName(signin.getName());
                                GetSet.setDob(signin.getDob());
                                GetSet.setAge(signin.getAge());
                                GetSet.setGender(signin.getGender());
                                /*GetSet.setLocation(signin.getLocation());*/
                                GetSet.setAuthToken(signin.getAuthToken());
                                GetSet.setUserImage(signin.getUserImage());
                                GetSet.setFollowersCount("0");
                                GetSet.setFollowingCount("0");
                                GetSet.setInterestsCount(0);
                                GetSet.setFriendsCount(0);
                                GetSet.setUnlocksLeft(0);
                                GetSet.setGems(0F);
                                GetSet.setGifts(0L);
                                GetSet.setPremiumMember(Constants.TAG_TRUE);
                                GetSet.setPremiumExpiry("");
                                GetSet.setPrivacyAge(signin.getPrivacyAge());
                                GetSet.setPrivacyContactMe(signin.getPrivacyContactMe());
                                GetSet.setFollowNotification(signin.getFollowNotification());
                                GetSet.setChatNotification(signin.getChatNotification());
                                GetSet.setShowNotification(signin.getShowNotification());
                                GetSet.setInterestNotification(signin.getInterestNotification());

                                GetSet.setPremiumMember(signin.getPremiumMember());


                                AppUtils.callerList.clear();
                                AppUtils.callerList.add(GetSet.getUserId());

                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                                SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                                SharedPref.putString(SharedPref.NAME, GetSet.getName());
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                                /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                SharedPref.putString(SharedPref.AUTH_TOKEN, GetSet.getAuthToken());
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                                SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                                SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                                SharedPref.putInt(SharedPref.INTEREST_COUNT, GetSet.getInterestsCount());
                                SharedPref.putInt(SharedPref.FRIENDS_COUNT, GetSet.getFriendsCount());
                                SharedPref.putInt(SharedPref.UNLOCKS_LEFT, GetSet.getUnlocksLeft());
                                SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                                SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.TAG_ACCESS_TOKENS, signin.getAuthToken());

                                addDeviceID();
                            }
                        } else if (signin.getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                            App.makeToast(getString(R.string.contact_admin_desc));
                            hideLoading();
                        } else if (signin.getStatus().equals("accountdeleted")) {
                            hideLoading();
                            opendeleteDialog();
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
        Log.e(TAG, "userId : " + GetSet.getUserId() + ", " + "userName : " + GetSet.getName());
        if (GetSet.getName() == null) {
            startActivity(new Intent(getApplicationContext(), MainActivity.class));
            finish();
        } else {
            signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
                if (errorCode == 0 || errorCode == 6000111) {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    finish();
                } else {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    finish();
                }
            });
        }


    }

    private void initZEGOSDK() {
//        ZEGOSDKManager.getInstance().initSDK(getApplication(), ZEGOSDKKeyCenter.appID, ZEGOSDKKeyCenter.appSign);
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        if (!TextUtils.isEmpty(userID)) {
        ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
    }}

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


    private void opendeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(LoginActivity.this);
        builder.setMessage(getString(R.string.response_del_acc));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
       /* builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });*/
        AlertDialog dialog = builder.create();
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

    private void addDeviceID() {
        /*OSDeviceState deviceState = OneSignal.getDeviceState();
        if (deviceState != null) {
            oneSignalId = deviceState.getUserId();
            Log.i(TAG, "addDeviceId: " + oneSignalId);
        }*/
        final String token = DevicePref.getInstance(getApplicationContext()).getDeviceToken();
        final String deviceId = Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);

        Log.e(TAG, "addDeviceID: :::::::::::::::" + deviceId);

        AddDeviceRequest request = new AddDeviceRequest();
        request.setUserId(GetSet.getUserId());
        request.setDeviceToken(token);
        //request.setDeviceToken(oneSignalId);
        request.setDeviceType(Constants.TAG_DEVICE_TYPE);
        request.setDeviceId(deviceId);
        request.setDeviceModel(AppUtils.getDeviceName());
        //request.setOneSignalId(oneSignalId);

        request.setAppVersion( InfoUtils.INSTANCE.getVersionName(this));
        Call<Map<String, String>> call3 = apiInterface.pushSignIn(request);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                addAdminMessages();
                goToMain();
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }

    private void addAdminMessages() {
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Constants.ADDON_LOGIN_VIDEO) {
//            VideoAddon.initVideo(textureView, LoginActivity.this);
        }
//        getLastLocation();
//        registerNetworkReceiver();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (Constants.ADDON_LOGIN_VIDEO) {
//            VideoAddon.pauseMediaPlayer();
        }
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        if (Constants.ADDON_LOGIN_VIDEO) {
//            VideoAddon.stopMediaPlayer();
        }
        super.onDestroy();
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        AppUtils.showSnack(this, parentLay, isConnected);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    private void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        PermissionX.init(LoginActivity.this).permissions(permissions).onExplainRequestReason((scope, deniedList) -> {
            String message = this.getString(R.string.permission_explain_location);
           /* if (permissions.size() == 1) {
                if (deniedList.contains(ACCESS_FINE_LOCATION)) {
                    message = this.getString(R.string.permission_explain_location);
                } else if (deniedList.contains(ACCESS_COARSE_LOCATION)) {
                    message = this.getString(R.string.permission_explain_location);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(ACCESS_FINE_LOCATION)) {
                        message = this.getString(R.string.permission_explain_location);
                    } else if (deniedList.contains(ACCESS_COARSE_LOCATION)) {
                        message = this.getString(R.string.permission_explain_location);
                    }
                } else {
                    message = this.getString(R.string.permission_explain_location);
                }
            }*/
            scope.showRequestReasonDialog(deniedList, message, getString(R.string.ok));
        }).onForwardToSettings((scope, deniedList) -> {
            String message = this.getString(R.string.settings_location);
           /* if (permissions.size() == 1) {
                Log.e(TAG, "requestPermissionIfNeeded: ::::::::1" );
                if (deniedList.contains(ACCESS_FINE_LOCATION)) {
                    Log.e(TAG, "requestPermissionIfNeeded: ::::::::2" );
                    message = this.getString(R.string.settings_location);
                } else if (deniedList.contains(ACCESS_COARSE_LOCATION)) {
                    Log.e(TAG, "requestPermissionIfNeeded: ::::::::3" );
                    message = this.getString(R.string.settings_location);
                }
            } else {
                Log.e(TAG, "requestPermissionIfNeeded: ::::::::4" );
                if (deniedList.size() == 1) {
                    Log.e(TAG, "requestPermissionIfNeeded: ::::::::5" );
                    if (deniedList.contains(ACCESS_FINE_LOCATION)) {
                        Log.e(TAG, "requestPermissionIfNeeded: ::::::::6" );
                        message = this.getString(R.string.settings_location);
                    } else if (deniedList.contains(ACCESS_COARSE_LOCATION)) {
                        Log.e(TAG, "requestPermissionIfNeeded: ::::::::7" );
                        message = this.getString(R.string.settings_location);
                    }
                } else {
                    Log.e(TAG, "requestPermissionIfNeeded: ::::::::8" );
                    message = this.getString(R.string.settings_location);
                }
            }*/
            scope.showForwardToSettingsDialog(deniedList, message, getString(R.string.settings));
        }).request(new RequestCallback() {
            @Override
            public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                 @NonNull List<String> deniedList) {
                if (requestCallback != null) {
                    requestCallback.onResult(allGranted, grantedList, deniedList);
                }
            }
        });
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
}
