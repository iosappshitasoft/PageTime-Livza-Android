package com.cashgate.chobi.chobi;


import static android.view.View.GONE;

import static com.cashgate.chobi.utils.Constants.MAX_LENGTH_NAME;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.Zego.ActivityLoginMobile;
import com.cashgate.chobi.chobi.joysdk.JoyGameWebFragment;
import com.cashgate.chobi.chobi.profile.BottomSheetProfilePIc;
import com.cashgate.chobi.databinding.EditProfileActivityBinding;
import com.cashgate.chobi.helper.PermissionsUtils;
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener;
import com.cashgate.chobi.model.GeneralResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract;
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.gson.Gson;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")
public class EditProfileActivity extends BaseFragmentActivity implements BottomSheetProfilePIc.onProfilePicChoosed{

     private boolean isPayoneer = false;
    private static final String TAG = "EditProfileActivity";
    Uri imageUri = null;
    DialogCreditGems alertDialog;
    private ActivityResultLauncher<Intent> mobileResultLauncher;
    private ApiInterface apiInterface;
    private ProfileResponse profileResponse;
    private ActivityResultLauncher<String[]> storagePermissionResult;
    private ActivityResultLauncher<String[]> galleryPermissionResult;
    private boolean isEmailVerified = false;
    private EditProfileActivityBinding binding;

    private ActivityResultLauncher<Intent> paypalActivityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        String email = data.getStringExtra("email");
                        EditText edtPayPal = findViewById(R.id.edtPayPal);
                        edtPayPal.setText(email);
                        Toast.makeText(this, "Email received: " + email, Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = EditProfileActivityBinding.inflate(LayoutInflater.from(this));
        CommonFun.INSTANCE.setFullScreenActivity(this);
        setContentView(binding.getRoot());
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        profileResponse = (ProfileResponse) getIntent().getSerializableExtra(Constants.TAG_PROFILE_DATA);
        initPermission();
        initView();
        initActivityResultLauncher();
        populateUserData();
        loadPdf();
        setListeners();
        binding.edtName.setFilters(new InputFilter[]{AppUtils.SPECIAL_CHARACTERS_FILTER, new InputFilter.LengthFilter(Constants.MAX_LENGTH_NAME)});

        binding.edtPayPal.setOnClickListener(v -> {
            binding.edtPayPal.clearFocus();
            Intent intent = new Intent(this, JoyGameWebFragment.class);
            paypalActivityResultLauncher.launch(intent);
        });

        binding.btnSave.setOnClickListener(v -> {
            hideKeyboard(EditProfileActivity.this);

            if (isPayoneer) {
                if (TextUtils.isEmpty(binding.edtName.getText().toString())) {
                    binding.edtName.setError(getString(R.string.enter_name));
                } else if (TextUtils.isEmpty(binding.edtEmail.getText().toString())) {
                    binding.edtEmail.setError(getString(R.string.enter_your_email));
                }
                else if (TextUtils.isEmpty(binding.edtAccountNo.getText().toString())) {
                    binding.edtAccountNo.setError(getString(R.string.enter_your_account_name));
                }else if (TextUtils.isEmpty(binding.edtIbanNo.getText().toString())) {
                    binding.edtIbanNo.setError(getString(R.string.enter_your_iban_number));
                } else if (TextUtils.isEmpty(binding.edtBankName.getText().toString())) {
                    binding.edtBankName.setError(getString(R.string.enter_your_bank_name));
                }
                else if (TextUtils.isEmpty(binding.edtBankAddress.getText().toString())) {
                    binding.edtBankAddress.setError(getString(R.string.enter_your_bank_address));
                }else {
                    saveProfile(true, "", false);
                }
            } else {
                // Non-payoneer flow
                if (TextUtils.isEmpty(binding.edtName.getText().toString())) {
                    binding.edtName.setError(getString(R.string.enter_name));
                } else {
                    saveProfile(true, "", false);
                }
            }
        });

     /*   binding.btnSave.setOnClickListener(v->{
            hideKeyboard(EditProfileActivity.this);
            if (TextUtils.isEmpty(binding.edtName.getText().toString())) {
                binding.edtName.setError(getString(R.string.enter_name));
            }*//*else if(!URLUtil.isValidUrl(binding.edtAddBioLink.getText().toString().trim())){
                binding.edtAddBioLink.setError(getString(R.string.enter_valid_biolink));
            }else if(!URLUtil.isValidUrl(binding.edtInsta.getText().toString().trim())){
                binding.edtInsta.setError(getString(R.string.enter_valid_instalink));
            }else if(!URLUtil.isValidUrl(binding.edtFacebook.getText().toString().trim())){
                binding.edtFacebook.setError(getString(R.string.enter_valid_facebooklink));
            }else if(!URLUtil.isValidUrl(binding.edtSnapchat.getText().toString().trim())){
                binding.edtSnapchat.setError(getString(R.string.enter_valid_snapchatlink));
            }*//*else {
                saveProfile(true, "", false);
            }
        });
*/
        binding.btnBack.setOnClickListener(v->{
            hideKeyboard(EditProfileActivity.this);
            onBackPressed();
        });

        binding.profileImage.setOnClickListener(v->{
            App.preventMultipleClick(binding.profileImage);
            BottomSheetProfilePIc.getInstance(getSupportFragmentManager(), EditProfileActivity.this);

        });
        binding.btnEditProfile.setOnClickListener(v->{
            App.preventMultipleClick(binding.profileImage);
            BottomSheetProfilePIc.getInstance(getSupportFragmentManager(), EditProfileActivity.this);

        });

        binding.btnVerifyEmail.setOnClickListener(v->{
            if (isEmailVerified) {
                return;
            }

            if (binding.edtEmail.getText().toString().trim().length() > 0) {
                saveProfile(false, "", true);
            } else {
                showAlertDialog(getString(R.string.no_email_validation_error));
            }

        });

        binding.edtMobileNum.setOnClickListener(v->{
            //verifyMobileNumber();
            Intent in = new Intent(EditProfileActivity.this, ActivityLoginMobile.class);
            in.putExtra("Edit","true");
          //  startActivity(in);
            startActivityForResult(in, 101);
        });
    }

    private void openPayPalWebView() {
    }


    @SuppressLint("UseCompatLoadingForDrawables")
    private void initView() {
//        binding.edtBinance.clearFocus();

        if(getIntent().hasExtra("from") && getIntent().hasExtra("scrollTo")){
            binding.nestedScrollView.post(new Runnable() {
                @Override
                public void run() {
                    String scrollTo = getIntent().getStringExtra("scrollTo");
                    if (scrollTo.equalsIgnoreCase("payoneer")){
                        isPayoneer =true;
                    }
                    int scrollY = switch (scrollTo) {
                        case "binance" ->
                                binding.edtBinance.getTop() + ((View) binding.edtBinance.getParent()).getTop();
                        case "payoneer" ->
                                binding.edtIbanNo.getTop() + ((View) binding.edtIbanNo.getParent()).getTop();
                        default ->
                                binding.edtPayPal.getTop() + ((View) binding.edtPayPal.getParent()).getTop();
                    };

                    binding.nestedScrollView.smoothScrollTo(0, scrollY);
                }
            });

        }

        updateEditTextLimit(binding.edtName, binding.tvLabelNameCounter, MAX_LENGTH_NAME);
        updateEditTextLimit(binding.edtEmail, binding.tvLabelEmailCounter, 50);
        updateEditTextLimit(binding.edtPayPal, binding.tvLabelPaymentCounter, 30);
        updateEditTextLimit(binding.edtAddBio, binding.tvLabelBioCounter, 120);
        updateEditTextLimit(binding.edtAddBioLink, binding.tvLabelBioLinkCounter, 120);
        updateEditTextLimit(binding.edtInsta, binding.tvLabelInstaCounter, 120);
        updateEditTextLimit(binding.edtFacebook, binding.tvLabelFacebookCounter, 120);
        updateEditTextLimit(binding.edtSnapchat, binding.tvLabelSnapchatCounter, 120);
      /*  updateEditTextLimit(binding.edtAccountNo, binding.tvLabelAccountNumber, 60);
        updateEditTextLimit(binding.edtIbanNo, binding.tvLabelIban, 60);
        updateEditTextLimit(binding.edtBankName, binding.tvLabelBankName, 60);*/


        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        //Slidr.attach(this, config);


        if (LocaleManager.isRTL()) {
            binding.btnBack.setRotation(180);
        } else {
            binding.btnBack.setRotation(0);
        }


        if (AdminData.withDrawl.equalsIgnoreCase("manual")) {
            binding.paymentLay.setVisibility(View.VISIBLE);
        } else {
            binding.paymentLay.setVisibility(GONE);
        }
        binding.tvLabelNickName.setText(getString(
                R.string.your_nickname_can_only_be_changed_once_every_days,
                AdminData.profile_name_update_day_limit));

        loadAd();
    }

    private void populateUserData() {
        if (GetSet.getUserId() != null) {
            profileResponse = new ProfileResponse();
            profileResponse.setUserId(GetSet.getUserId());
            /*profileResponse.setLoginId(GetSet.getLoginId());*/
            profileResponse.setName(GetSet.getName());
            profileResponse.setAcct_mailid(GetSet.getEmail());
            profileResponse.setUserName(GetSet.getUserName());
            profileResponse.setUserImage(GetSet.getUserImage());
            profileResponse.setDob(GetSet.getDob());
            profileResponse.setGender(GetSet.getGender());
            /*profileResponse.setAge(GetSet.getAge());*/
            profileResponse.setFollowings(safeParseInt(GetSet.getFollowingCount(), 0));
            profileResponse.setFollowers(safeParseInt(GetSet.getFollowersCount(), 0));
            /*
            profileResponse.setLocation(GetSet.getLocation());
            profileResponse.setLoginId(GetSet.getLoginId());
            */
            profileResponse.setAvailableGems(String.valueOf(GetSet.getGems()));
            profileResponse.setAvailableGifts(Integer.valueOf("" + GetSet.getGifts()));
            profileResponse.setVideosCount(Integer.valueOf("" + GetSet.getVideos()));
            /*profileResponse.setWatchedCount(GetSet.getVideosHistory());*/
            profileResponse.setPremiumMember(GetSet.getPremiumMember());
            profileResponse.setPremiumExpiryDate(GetSet.getPremiumExpiry());
            /*profileResponse.setPrivacyAge(GetSet.getPrivacyAge());*/
            /*profileResponse.setUserCanMessage(GetSet.geti());*/
            profileResponse.setBio(GetSet.getBio());
            profileResponse.setLikes(GetSet.getLikes());
            profileResponse.setAge(safeParseInt(GetSet.getAge(), 0));
            profileResponse.setPaypalId(GetSet.getPaypal_id());
            profileResponse.setAccount_no(GetSet.getAccount_no());
            profileResponse.setIban_no(GetSet.getIban_no());
            profileResponse.setBank_name(GetSet.getBank_name());
            profileResponse.setBinance_address(GetSet.getBinance_address());
            profileResponse.setEmailVerified(GetSet.isIsEmailVerified());
            profileResponse.setProfileVerified(GetSet.isIsProfileVerified());
            profileResponse.setVerified_user(GetSet.getVerified_user());
            profileResponse.setPhoneVerified(GetSet.isIsPhoneVerified());
            profileResponse.setIDVerified(GetSet.isIsIDVerified());
            profileResponse.setPhotoVerified(GetSet.isIsPhotoVerified());
            profileResponse.setPhoneNumber(GetSet.getPhoneNumber());
            profileResponse.setUser_name_updated_on(GetSet.getUser_name_updated_on());
            profileResponse.setInsta_id(GetSet.getInstaId());
            profileResponse.setFacebook_id(GetSet.getFacebookId());
            profileResponse.setSnapchatLink(GetSet.getSnapchatId());
            profileResponse.setBioLink(GetSet.getBioLink());
            profileResponse.setBank_address(GetSet.getBank_address());
            setProfile(profileResponse);
        }

    }

    private static int safeParseInt(String value, int fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }


    private void setListeners() {

        binding.edtBinance.setInputType(InputType.TYPE_NULL);
        binding.edtBinance.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                Log.e(TAG, "onFocusChange: ::::::::" + hasFocus);
                if (hasFocus) {
                    showBinanceDialog();
                }
            }
        });

        binding.edtEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.toString().equalsIgnoreCase(profileResponse.getAcct_mailid())) {
                    if (profileResponse.isEmailVerified()) {
                        isEmailVerified = true;
                        binding.btnVerifyEmail.setText(getString(R.string.verified));
                        binding.btnVerifyEmail.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(), R.color.color_green));
                    } else {
                        isEmailVerified = false;
                        binding.btnVerifyEmail.setText(getString(R.string.verify));
                        binding.btnVerifyEmail.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(), R.color.colorRed));
                    }
                } else {
                    isEmailVerified = false;
                    binding.btnVerifyEmail.setText(getString(R.string.verify));
                    binding.btnVerifyEmail.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(), R.color.colorRed));
                }

            }
        });

    }

    private void showBinanceDialog() {
        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
        alertDialogBuilder.setMessage(R.string.binance_alert_msg);
        alertDialogBuilder.setPositiveButton(getString(R.string.okay), (dialog, which) -> {
            // Request focus for EditText to show keyboard
            binding.edtBinance.setInputType(InputType.TYPE_CLASS_TEXT);
            binding.edtBinance.requestFocus();
            InputMethodManager inputMethodManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                inputMethodManager.showSoftInput(binding.edtBinance, InputMethodManager.SHOW_IMPLICIT);
            }
            dialog.dismiss();
        });
        alertDialogBuilder.setCancelable(false);
        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
    }


    private void initPermission() {
        storagePermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {
                    selectPdf();
                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(EditProfileActivity.this, x.getKey())) {
                                storagePermissionResult.launch(result.keySet().toArray(new String[result.size()]));
                            } else {
                                PermissionsUtils.openPermissionDialog(EditProfileActivity.this, new OnOkCancelClickListener() {
                                    @Override
                                    public void onOkClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {

                                    }
                                }, "getString(R.string.storage_error)");
                            }
                            break;
                        }
                    }
                }

            }
        });

        galleryPermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {
                    selectPdf();
                } else {
                    boolean neverAsked = false;
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(EditProfileActivity.this, x.getKey())) {
                                galleryPermissionResult.launch(result.keySet().toArray(new String[result.size()]));

                            } else {
                                /*PermissionsUtils.openPermissionDialogg(getApplicationContext(), new OkayCancelCallback() {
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
                                }, ChatActivity.this.getString(R.string.storage_error));*/
                            }
                            break;
                        }
                    }
                }

            }
        });
    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
//            MobileAds.initialize(this, AdminData.googleAdsId);
//            AdRequest adRequest = new AdRequest.Builder().build();
//            binding.adView.loadAd(adRequest);
//            binding. adView.setAdListener(new AdListener() {
//                @Override
//                public void onAdLoaded() {
//                    // Code to be executed when an ad finishes loading.
//                }
//
//                @Override
//                public void onAdOpened() {
//                    // Code to be executed when an ad opens an overlay that
//                    // covers the screen.
//                }
//
//                @Override
//                public void onAdClicked() {
//                    // Code to be executed when the user clicks on an ad.
//                }
//
//                @Override
//                public void onAdClosed() {
//                    // Code to be executed when the user is about to return
//                    // to the app after tapping on an ad.
//                }
//            });
        }
    }

    private void verifyMobileNumber() {
        // Choose authentication providers
        // Create and launch sign-in intent
        List<AuthUI.IdpConfig> providers = Arrays.asList(
                new AuthUI.IdpConfig.PhoneBuilder().build());
        mobileResultLauncher.launch(
                AuthUI.getInstance()
                        .createSignInIntentBuilder()
                        .setAvailableProviders(providers)
                        .setTheme(R.style.CustomFirebase)
                        .setIsSmartLockEnabled(false)
                        .build());
        /*Intent intent = new Intent(getApplicationContext(), ActivityLoginMobile.class);
        intent.putExtra("Edit","true");
        startActivityForResult(intent,101);*/
    }

    private void initActivityResultLauncher() {
        mobileResultLauncher = registerForActivityResult(new FirebaseAuthUIActivityResultContract(), new ActivityResultCallback<FirebaseAuthUIAuthenticationResult>() {
            @Override
            public void onActivityResult(FirebaseAuthUIAuthenticationResult result) {
                if (result.getResultCode() == RESULT_OK) {
                    // Successfully signed in
                    FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                    if (user != null && user.getPhoneNumber() != null) {

                        binding.edtMobileNum.setText(user.getPhoneNumber());
                        saveProfile(false, user.getPhoneNumber(), false);
                        //verifyMobileNum(user.getPhoneNumber());
                        //signIn(user.getPhoneNumber(), Constants.TAG_PHONENUMBER, null, null, null);
                    }
                    // ...
                } else {
                    // Sign in failed. If response is null the user canceled the
                    // sign-in flow using the back button. Otherwise check
                    // response.getError().getErrorCode() and handle the error.
                    // ...
//                    Timber.e("onActivityResult: %s", new Gson().toJson(result));
                    Timber.e("onActivityResult: %s", result.getResultCode());
                }
            }
        });
    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            galleryPermissionResult.launch(PermissionsUtils.READ_STORAGE_PERMISSION13);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            storagePermissionResult.launch(PermissionsUtils.READ_STORAGE_PERMISSION);
        } else {
            storagePermissionResult.launch(PermissionsUtils.READ_WRITE_PERMISSIONS);
        }
    }

    private void saveProfile(boolean finishActivity, String phoneNum, boolean isEmailVerified) {
        if (binding.edtName.getText().toString().trim().length() < 4 || binding.edtName.getText().toString().length() > MAX_LENGTH_NAME) {
            showAlertDialog(getString(R.string.name_length));
            return;
        }

        if (binding.edtEmail.getText().toString().length() > 0) {
            if (!AppUtils.isValidEmail(binding.edtEmail.getText().toString())) {
                showAlertDialog(getString(R.string.enter_valid_email));
                return;
            }
        }

        if (NetworkReceiver.isConnected()) {
            showLoading();
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());
            request.setName(binding.edtName.getText().toString());
            request.setPayPalId("" + binding.edtPayPal.getText());
            request.setBio(binding.edtAddBio.getText().toString());

            if (!binding.edtName.getText().toString().equalsIgnoreCase(GetSet.getName())) {
                request.setUser_name_updated_on(com.cashgate.chobi.utils.Util.getCurrentDate());
            }

            if (phoneNum.length() > 0) {
                request.setPhoneNumber(binding.edtMobileNum.getText().toString());
            }

            if (binding.edtEmail.getText().toString().length() > 0) {
                request.setEmail(binding.edtEmail.getText().toString());
            }

//            if (binding.edtFacebook.getText().toString().length() > 0) {
                request.setFacebook_id(binding.edtFacebook.getText().toString());
//            }

//            if (binding.edtInsta.getText().toString().length() > 0) {
                request.setInsta_id(binding.edtInsta.getText().toString());
//            }

//            if (binding.edtAddBioLink.getText().toString().length() > 0) {
                request.setBioLink(binding.edtAddBioLink.getText().toString());
//            }
//            if (binding.edtSnapchat.getText().toString().length() > 0) {
                request.setSnapchatLink(binding.edtSnapchat.getText().toString());
//            }


            if (binding.edtAccountNo.getText().toString().length() > 0) {
                request.setAccount_no(binding.edtAccountNo.getText().toString());
            }else{
                request.setAccount_no("");
            }


            if (binding.edtIbanNo.getText().toString().length() > 0) {
                request.setIban_no(binding.edtIbanNo.getText().toString());
            }else{
                request.setIban_no("");
            }


            if (binding.edtBankName.getText().toString().length() > 0) {
                request.setBank_name(binding.edtBankName.getText().toString());
            }else{
                request.setBank_name("");
            }

            if (binding.edtBankAddress.getText().toString().length() > 0) {
                request.setBank_address(binding.edtBankAddress.getText().toString());
            }else{
                request.setBank_address("");
            }

            if (binding.edtBinance.getText().toString().length() > 0) {
                request.setBinance_address(binding.edtBinance.getText().toString());
            }else{
                request.setBinance_address("");
            }



            //request.setLocation("" + edtBio.getText());
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {

                    try {
                        ProfileResponse profile = response.body();
                        Log.e(TAG,"response :"+ new Gson().toJson(response.body()));
                        if (profile != null & profile.getStatus() != null)
                            if (profile.getStatus().equalsIgnoreCase(Constants.TAG_TRUE)) {
                                if (isEmailVerified) {
                                    showAlertDialog(getString(R.string.email_request_sent));
                                } else {
                                    App.makeToast(getString(R.string.profile_updated_successfully));
                                }

//                        MainActivity.profileResponse = profile;
                                profileResponse = profile;
                                GetSet.setUserId(profile.getUserId());
                                com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserId(profile.getUserId());

                                /*GetSet.setLoginId(profile.getLoginId());*/
                                GetSet.setName(profile.getName());
                                com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserName(profile.getName());
                                GetSet.setUser_name_updated_on(profile.getUser_name_updated_on());
                                GetSet.setUserName(profile.getUserName());
                                GetSet.setDob(profile.getDob());
                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setGender(profile.getGender());
                                GetSet.setUserImage(profile.getUserImage());
                                /*GetSet.setLocation(profile.getLocation());*/
                                GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                                GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                                GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0);
                                GetSet.setGems(profile.getAvailableGems() != null ? Float.valueOf(profile.getAvailableGems()) : 0F);
                                GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(String.valueOf(profile.getVideosCount())) : 0);
                                /*GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0);*/
                                GetSet.setPremiumMember(profile.getPremiumMember());
                                GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                                /*GetSet.setPrivacyAge(profile.getPrivacyAge());*/
                                GetSet.setPrivacyContactMe(profile.getBlockedByMe());
                                GetSet.setShowNotification(String.valueOf(profile.getShowNotification()));
                                GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                                GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                                GetSet.setGiftEarnings(String.format("%.0f", profile.getGiftEarnings()));
                                GetSet.setAvailableGems(String.valueOf(profile.getAvailableGems()));
                                GetSet.setBio(profile.getBio());
                                GetSet.setSnapchatId(profile.getSnapchatLink());

                                GetSet.setBioLink(profile.getBioLink());
                                GetSet.setSnapchatId(profile.getSnapchatLink());
                                GetSet.setPostCommand(profile.getCommentPrivacy());
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                                GetSet.setSendMessage(profile.getMessagePrivacy());

                                GetSet.setPaypal_id(profile.getPaypalId());
                                GetSet.setEmail(profile.getAcct_mailid());

                                GetSet.setAccount_no(profile.getAccount_no());
                                GetSet.setIban_no(profile.getIban_no());
                                GetSet.setBank_name(profile.getBank_name());
                                GetSet.setBank_address(profile.getBank_address());
                                GetSet.setBinance_address(profile.getBinance_address());

                                GetSet.setInstaId(profile.getInsta_id());
                                GetSet.setFacebookId(profile.getFacebook_id());
                                GetSet.setPhoneNumber(profile.getPhoneNumber());
                                GetSet.setIdDocumentFilename(profile.getIdDocumentFilename());
                                GetSet.setCoinPurchaseCount(profile.getCoin_purchase_count());
                                GetSet.setHide_my_rank(Boolean.parseBoolean(profile.getHide_my_ranking()));

                                GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                                GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                                GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));


                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                                SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                                SharedPref.putString(SharedPref.NAME, GetSet.getName());
                                SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                                /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                                SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                                SharedPref.putInt(SharedPref.INTEREST_COUNT, GetSet.getInterestsCount());
                                SharedPref.putInt(SharedPref.FRIENDS_COUNT, GetSet.getFriendsCount());
                                SharedPref.putInt(SharedPref.UNLOCKS_LEFT, GetSet.getUnlocksLeft());
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                                SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                                SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                                SharedPref.putLong(SharedPref.VIDEOS_HISTORY, GetSet.getVideosHistory());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                                SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                                SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                                SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                                SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                                SharedPref.putBoolean(SharedPref.INTEREST_NOTIFICATION, GetSet.getInterestNotification());
                                SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings());
                                SharedPref.putInt(SharedPref.INTEREST_COUNT, GetSet.getInterestsCount());
                                SharedPref.putInt(SharedPref.FRIENDS_COUNT, GetSet.getFriendsCount());
                                SharedPref.putString(SharedPref.BIO, GetSet.getBio());
                                SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());

                                SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                                SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());

                                hideLoading();

                                loadPdf();
                                setProfile(profileResponse);
                                if (finishActivity) {
                                    isPayoneer = false;
                                    Intent intent = new Intent();
                                    intent.putExtra(Constants.TAG_PROFILE_DATA, profile);
                                    setResult(RESULT_OK, intent);
                                    finish();
                                }
                            } else {
                                hideLoading();
                                if (profile.getPhonenumbermessage() != null && profile.getPhonenumbermessage().length() > 0) {
                                    showAlertDialog(profile.getPhonenumbermessage());
//                            Toasty.error(EditProfileActivity.this, profile.getPhonenumbermessage(), Toasty.LENGTH_SHORT).show();
                                }
                                //Toast.makeText(EditProfileActivity.this, profileResponse.getPhonenumbermessage(), Toast.LENGTH_LONG).show();
                            }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }
//                    swipeRefreshLayout.setRefreshing(false);

                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {

                    Log.d(TAG, "API onFailure: " + t.getMessage());
//                    swipeRefreshLayout.setRefreshing(false);
                    hideLoading();
                    call.cancel();
                }
            });
        } else {
            /*App.makeToast(getString(R.string.no_internet_connection));*/
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }


    private void setProfile(ProfileResponse profile) {

        Glide.with(getApplicationContext())
                .load(profile.getUserImage())
                .error(R.drawable.default_profile_image)
                .placeholder(R.drawable.default_profile_image)
                .into(binding.profileImage);

        binding.edtAddBio.setText(profile.getBio());
        binding.edtAddBioLink.setText(profile.getBioLink());
        binding.edtPayPal.setText(profile.getPaypalId());
        binding.edtAccountNo.setText(profile.getAccount_no());
        binding.edtIbanNo.setText(profile.getIban_no());
        binding.edtBankName.setText(profile.getBank_name());
        binding.edtBankAddress.setText(profile.getBank_address());
        binding.edtBinance.setText(profile.getBinance_address());
        Log.e("*************", "email: " + profile.getName());
        binding.edtEmail.setText(profile.getAcct_mailid());
//        edtName.setText(profile.getName());
        binding.edtName.setText(profile.getName());

        if (profile.getBio() == null || profile.getBio().equalsIgnoreCase("")) {
            binding.edtAddBio.setHint(getString(R.string.add_bio));
        }
        if (profile.getBioLink() == null || profile.getBioLink().equalsIgnoreCase("")) {
            binding.edtAddBioLink.setHint(getString(R.string.add_bio_link));
        }
        if (profile.getAcct_mailid() == null || profile.getAcct_mailid().equalsIgnoreCase("")) {
            binding.edtEmail.setHint(getString(R.string.add_email));
        }
        if (profile.getPhoneNumber() == null || profile.getPhoneNumber().equalsIgnoreCase("")) {
            binding.edtMobileNum.setHint(getString(R.string.add_phone));
        }
        if (profile.getPaypalId() == null || profile.getPaypalId().equalsIgnoreCase("")) {
            binding.edtPayPal.setHint(getString(R.string.add_paypal));
        }
        if (profile.getInsta_id() == null || profile.getInsta_id().equalsIgnoreCase("")) {
            binding.edtInsta.setHint(getString(R.string.add_inst));
        }
        if (profile.getFacebook_id() == null || profile.getFacebook_id().equalsIgnoreCase("")) {
            binding.edtFacebook.setHint(getString(R.string.add_facebook));
        }
        if (profile.getSnapchatLink() == null || profile.getSnapchatLink().equalsIgnoreCase("")) {
            binding.edtSnapchat.setHint(getString(R.string.add_snapchat));
        }
        if (profile.getAccount_no() != null ) {
            binding.edtAccountNo.setText(profile.getAccount_no());
        }
        if (profile.getIban_no() != null ) {
            binding.edtIbanNo.setText(profile.getIban_no());
        }
        if (profile.getBank_name() != null ) {
            binding.edtBankName.setText(profile.getBank_name());
        }

        if (profile.getBank_address() != null ) {
            binding.edtBankAddress.setText(profile.getBank_address());
        }

        if (profile.getBinance_address() != null ) {
            binding.edtBinance.setText(profile.getBinance_address());
        }

        if (profile.getUser_name_updated_on() != null && com.cashgate.chobi.utils.Util.isDateReached(profile.getUser_name_updated_on(), AdminData.profile_name_update_day_limit)) {
            Log.e(TAG, "setProfile: :::::1");
            // enable editing
          /*  edtName.setFocusable(true);
            edtName.setFocusableInTouchMode(true);
            edtName.setInputType(InputType.TYPE_CLASS_TEXT);
            */
        } else {
            Log.e(TAG, "setProfile: :::::2");
            if (profile.getUser_name_updated_on() == null) {
                Log.e(TAG, "setProfile: :::::3");
               /* // enable editing
                edtName.setFocusable(true);
                edtName.setFocusableInTouchMode(true);
                edtName.setInputType(InputType.TYPE_CLASS_TEXT);*/
            } else {
                Log.e(TAG, "setProfile: :::::4");
                // Disable editing
                binding.edtName.setOnClickListener(null);
              /*  edtName.setFocusable(false);
                edtName.setFocusableInTouchMode(false);
                edtName.setInputType(InputType.TYPE_NULL);*/
            }

        }


        if (profile.isEmailVerified()) {
            binding.btnVerifyEmail.setText(getString(R.string.verified));
            binding.btnVerifyEmail.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(), R.color.color_green));
        } else {
            binding.btnVerifyEmail.setText(getString(R.string.verify));
            binding.btnVerifyEmail.setBackgroundTintList(ContextCompat.getColorStateList(getApplicationContext(), R.color.colorRed));
        }

        binding.edtMobileNum.setText(profile.getPhoneNumber());
        isEmailVerified = profileResponse.isEmailVerified();

        binding.edtInsta.setText(profile.getInsta_id() + "");
        binding.edtFacebook.setText(profile.getFacebook_id() + "");
        binding.edtSnapchat.setText(profile.getSnapchatLink() + "");
        binding.edtAddBioLink.setText(profile.getBioLink() + "");

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && requestCode == Constants.INTENT_REQUEST_CODE) {

            //profileResponse.setUserImage(GetSet.getUserImage());
            saveProfile(false, "", false);
            //verifyUser("photo");
            Glide.with(getApplicationContext())
                    .load(GetSet.getUserImage())
                    .into(binding.profileImage);
        } else if (resultCode == Activity.RESULT_OK && requestCode == Constants.PDF_REQUEST_CODE) {
            if (data != null) {

                Uri uri = data.getData();

                String uriString = uri.toString();
                String pdfName = "";
                if (uriString.startsWith("content://")) {

                    Cursor myCursor = null;
                    try {
                        // Setting the PDF to the TextView
                        String[] filePathColumn = {MediaStore.Images.Media.DATA};
                        myCursor = getApplicationContext().getContentResolver().query(uri, null, null, null, null);
                        if (myCursor != null && myCursor.moveToFirst()) {
                            int index = myCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                            pdfName = myCursor.getString(index);
                            int columnIndex = myCursor.getColumnIndex(filePathColumn[0]);
                            //String filePath = myCursor.getString(columnIndex);
//                            Toast.makeText(EditProfileActivity.this, "filePath: " + filePath, Toast.LENGTH_LONG).show();


                        }
                        myCursor.close();
                    } finally {
                        myCursor.close();
                    }
                }


                File file = uriToFile(uri, pdfName);

                Log.e("file", "file: " + file.exists());

                uploadPdf(file.getName(), file);
                verifyUser("identity");

                //String uriString = uri.toString();

                //String filePath = FileUtils.getRealPath(EditProfileActivity.this, uri);
                //Log.e("************", "path: " + filePath);
                //File myFile = new File(uriString);
                //String fileName = getFileName(uri);


                /*if (uri != null) {
//                    File file = uriToFile(uri);
//                    if (file != null && file.exists()){
//                        uploadPdf(file.getName(), file);
//                        txtPdfName.setText(file.getName());
//                    }
                    String uriString = uri.toString();
                    String pdfName = "";
                    if (uriString.startsWith("content://")) {

                        Cursor myCursor = null;
                        try {
                            // Setting the PDF to the TextView
                            String[] filePathColumn = {MediaStore.Images.Media.DATA};
                            myCursor = getApplicationContext().getContentResolver().query(uri, null, null, null, null);
                            if (myCursor != null && myCursor.moveToFirst()) {
                                int index = myCursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                                pdfName = myCursor.getString(index);
                                int columnIndex = myCursor.getColumnIndex(filePathColumn[0]);
                                String filePath = myCursor.getString(columnIndex);
                                Toast.makeText(EditProfileActivity.this, "filePath: " + filePath, Toast.LENGTH_LONG).show();
                                txtPdfName.setText(pdfName);


                                uploadPdf(pdfName,new File(uri.getPath()));
                            }
                        } finally {
                            myCursor.close();
                        }
                    }
                }*/
            }

        } else if (resultCode == 101) {
            if (data != null) {
                String result = data.getStringExtra("phone");
                binding.edtMobileNum.setText(result);
                Log.e(TAG,"response Hi hello");
                savePhoneNumber(false, result);
            }
        }
    }

    private void savePhoneNumber(boolean finishActivity, String phoneNum) {

        if (NetworkReceiver.isConnected()) {
            showLoading();
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());
            if (phoneNum.length() > 0) {
                request.setPhoneNumber(phoneNum);
            }


           /* request.setName(binding.edtName.getText().toString());
            request.setPayPalId("" + binding.edtPayPal.getText());
            request.setBio(binding.edtAddBio.getText().toString());

            if (!binding.edtName.getText().toString().equalsIgnoreCase(GetSet.getName())) {
                request.setUser_name_updated_on(com.cashgate.chobi.utils.Util.getCurrentDate());
            }

            request.setBioLink(binding.edtAddBioLink.getText().toString());
            request.setSnapchatLink(binding.edtSnapchat.getText().toString());
            if (binding.edtAccountNo.getText().toString().length() > 0) {
                request.setAccount_no(binding.edtAccountNo.getText().toString());
            }else{
                request.setAccount_no("");
            }


            if (binding.edtIbanNo.getText().toString().length() > 0) {
                request.setIban_no(binding.edtIbanNo.getText().toString());
            }else{
                request.setIban_no("");
            }


            if (binding.edtBankName.getText().toString().length() > 0) {
                request.setBank_name(binding.edtBankName.getText().toString());
            }else{
                request.setBank_name("");
            }

            if (binding.edtBankAddress.getText().toString().length() > 0) {
                request.setBank_address(binding.edtBankAddress.getText().toString());
            }else{
                request.setBank_address("");
            }

            if (binding.edtBinance.getText().toString().length() > 0) {
                request.setBinance_address(binding.edtBinance.getText().toString());
            }else{
                request.setBinance_address("");
            }*/

            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {

                    try {
                        ProfileResponse profile = response.body();
                        Log.e(TAG,"response Hi:"+ new Gson().toJson(response.body()));
                        if (profile != null & profile.getStatus() != null)
                            if (profile.getStatus().equalsIgnoreCase(Constants.TAG_TRUE)) {
                                App.makeToast(getString(R.string.profile_updated_successfully));
                                profileResponse = profile;
                                GetSet.setUserId(profile.getUserId());
                                /*GetSet.setLoginId(profile.getLoginId());*/
                                GetSet.setName(profile.getName());
                                GetSet.setUser_name_updated_on(profile.getUser_name_updated_on());
                                GetSet.setUserName(profile.getUserName());
                                GetSet.setDob(profile.getDob());
                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setGender(profile.getGender());
                                GetSet.setUserImage(profile.getUserImage());
                                /*GetSet.setLocation(profile.getLocation());*/
                                GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                                GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                                GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0);
                                GetSet.setGems(profile.getAvailableGems() != null ? Float.valueOf(profile.getAvailableGems()) : 0F);
                                GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(String.valueOf(profile.getVideosCount())) : 0);
                                /*GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0);*/
                                GetSet.setPremiumMember(profile.getPremiumMember());
                                GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                                /*GetSet.setPrivacyAge(profile.getPrivacyAge());*/
                                GetSet.setPrivacyContactMe(profile.getBlockedByMe());
                                GetSet.setShowNotification(String.valueOf(profile.getShowNotification()));
                                GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                                GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                                GetSet.setGiftEarnings(String.format("%.0f", profile.getGiftEarnings()));
                                GetSet.setAvailableGems(String.valueOf(profile.getAvailableGems()));
                                GetSet.setBio(profile.getBio());
                                GetSet.setSnapchatId(profile.getSnapchatLink());

                                GetSet.setBioLink(profile.getBioLink());
                                GetSet.setSnapchatId(profile.getSnapchatLink());
                                GetSet.setPostCommand(profile.getCommentPrivacy());
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                                GetSet.setSendMessage(profile.getMessagePrivacy());

                                GetSet.setPaypal_id(profile.getPaypalId());
                                GetSet.setEmail(profile.getAcct_mailid());

                                GetSet.setAccount_no(profile.getAccount_no());
                                GetSet.setIban_no(profile.getIban_no());
                                GetSet.setBank_name(profile.getBank_name());
                                GetSet.setBank_address(profile.getBank_address());
                                GetSet.setBinance_address(profile.getBinance_address());

                                GetSet.setInstaId(profile.getInsta_id());
                                GetSet.setFacebookId(profile.getFacebook_id());
                                GetSet.setPhoneNumber(profile.getPhoneNumber());
                                GetSet.setIdDocumentFilename(profile.getIdDocumentFilename());
                                GetSet.setCoinPurchaseCount(profile.getCoin_purchase_count());
                                GetSet.setHide_my_rank(Boolean.parseBoolean(profile.getHide_my_ranking()));

                                GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                                GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                                GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));


                                SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                                SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                                SharedPref.putString(SharedPref.NAME, GetSet.getName());
                                SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                                SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                                SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                                SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                                SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                                /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                                SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                                SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                                SharedPref.putInt(SharedPref.INTEREST_COUNT, GetSet.getInterestsCount());
                                SharedPref.putInt(SharedPref.FRIENDS_COUNT, GetSet.getFriendsCount());
                                SharedPref.putInt(SharedPref.UNLOCKS_LEFT, GetSet.getUnlocksLeft());
                                SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                                SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                                SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos());
                                SharedPref.putLong(SharedPref.VIDEOS_HISTORY, GetSet.getVideosHistory());
                                SharedPref.putString(SharedPref.IS_PREMIUM_MEMBER, GetSet.getPremiumMember());
                                SharedPref.putString(SharedPref.PREMIUM_EXPIRY, GetSet.getPremiumExpiry());
                                SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge());
                                SharedPref.putString(SharedPref.PRIVACY_CONTACT_ME, GetSet.getPrivacyContactMe());
                                SharedPref.putString(SharedPref.SHOW_NOTIFICATION, GetSet.getShowNotification());
                                SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                                SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                                SharedPref.putBoolean(SharedPref.INTEREST_NOTIFICATION, GetSet.getInterestNotification());
                                SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings());
                                SharedPref.putInt(SharedPref.INTEREST_COUNT, GetSet.getInterestsCount());
                                SharedPref.putInt(SharedPref.FRIENDS_COUNT, GetSet.getFriendsCount());
                                SharedPref.putString(SharedPref.BIO, GetSet.getBio());
                                SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());

                                SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                                SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());

                                hideLoading();

                                loadPdf();
                                setProfile(profileResponse);
                                if (finishActivity) {
                                    Intent intent = new Intent();
                                    intent.putExtra(Constants.TAG_PROFILE_DATA, profile);
                                    setResult(RESULT_OK, intent);
                                    finish();
                                }
                            } else {
                                hideLoading();
                                if (profile.getPhonenumbermessage() != null && profile.getPhonenumbermessage().length() > 0) {
                                    showAlertDialog(profile.getPhonenumbermessage());
                                }
                            }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }
//                    swipeRefreshLayout.setRefreshing(false);

                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {

                    Log.d(TAG, "API onFailure: " + t.getMessage());
//                    swipeRefreshLayout.setRefreshing(false);
                    hideLoading();
                    call.cancel();
                }
            });
        } else {
            /*App.makeToast(getString(R.string.no_internet_connection));*/
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private File uriToFile(Uri uri, String pdfName) {
        if (uri == null) {
            return null;
        }

        try {
            // Check if the Uri scheme is "file" first.
            String scheme = uri.getScheme();
            if (scheme != null && scheme.equalsIgnoreCase("file")) {
                return new File(uri.getPath());
            }

            // For content URIs, open an input stream to read the data and create a temporary file.
            ContentResolver contentResolver = getContentResolver();
            InputStream inputStream = contentResolver.openInputStream(uri);
            if (inputStream == null) {
                return null; // Unable to open the input stream.
            }

            // Create a temporary file in your app's cache directory or any other desired location.
            File tempFile = createTempFile(pdfName); // Implement this method to create a temporary file.

            // Write the data from the input stream to the temporary file.
            OutputStream outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[4 * 1024]; // 4KB buffer, you can adjust the size as needed.
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            // Close the streams.
            inputStream.close();
            outputStream.close();

            return tempFile;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null; // Return null if any exception occurs during the conversion or if the filePath is null.
    }

    private File createTempFile(String pdfName) throws IOException {
        // Get the application's cache directory where you want to store the temporary file.
        File cacheDir = getApplicationContext().getCacheDir();

        // Create a unique filename for the temporary file.
//        String fileName = pdfName + System.currentTimeMillis() + ".pdf";
//        String fileName = pdfName + ".pdf";
        String fileName = pdfName;

        // Combine the cache directory and the filename to get the full file path.
        File tempFile = new File(cacheDir, fileName);

        // Ensure the parent directory exists.
        if (!tempFile.getParentFile().exists()) {
            tempFile.getParentFile().mkdirs();
        }

        // Create the temporary file if it does not exist.
        if (!tempFile.exists()) {
            tempFile.createNewFile();
        }

        return tempFile;
    }

    private void loadPdf() {


    }

    public void showLoading() {
        binding.progressBar.setVisibility(View.VISIBLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public void hideLoading() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        binding.progressBar.setVisibility(GONE);
    }


    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this,  binding.parentLay, isConnected);
    }


    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_CANCELED);
        super.onBackPressed();
    }


    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    private void selectPdf() {
        Intent pdfIntent = new Intent(Intent.ACTION_GET_CONTENT);
        pdfIntent.setType("application/pdf");
        startActivityForResult(pdfIntent, Constants.PDF_REQUEST_CODE);
    }

    private void uploadPdf(String fileName, File pdfBytes) {
        showLoading();
        RequestBody requestFile = RequestBody.create(MediaType.parse("application/pdf"), pdfBytes);
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_IDENTITY_IMAGE, fileName, requestFile);
        RequestBody userid = RequestBody.create(MediaType.parse("multipart/form-data"), GetSet.getUserId());
        Call<Map<String, String>> call3 = apiInterface.uploadIdentity(body, userid);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                Map<String, String> data = response.body();
                hideLoading();
//                resultCode = -1;
                if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {

                    Toast.makeText(EditProfileActivity.this, "Success", Toast.LENGTH_LONG).show();

                    //GetSet.setUserImage(Constants.USER_IMAGE_URL + data.get(Constants.TAG_USER_IMAGE));

                    Timber.d("getUserImage: %s", GetSet.getUserImage());
                    Timber.d("getUserImage data: %s", data.get(Constants.TAG_USER_IMAGE));

                    saveProfile(false, "", false);
                    //SharedPref.putString(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
//                    txtChangePhototo.setText(R.string.profile_image_updated);
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(EditProfileActivity.this, "Error", Toast.LENGTH_LONG).show();
                call.cancel();
                hideLoading();
//                txtChangePhoto.setText(R.string.swipe_change_photo);
//                lottieImage.setVisibility(View.VISIBLE);
            }
        });
    }

    public static void loadPdfThumbnailFromUrl(Context context, String pdfUrl, ImageView thumbnailImageView) {
        try {
            ParcelFileDescriptor fileDescriptor = downloadAndOpenPdf(context, pdfUrl);
            if (fileDescriptor != null) {
                PdfRenderer renderer = new PdfRenderer(fileDescriptor);
                PdfRenderer.Page page = renderer.openPage(0);

                Bitmap thumbnailBitmap = Bitmap.createBitmap(page.getWidth(), page.getHeight(), Bitmap.Config.ARGB_8888);
                page.render(thumbnailBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

                thumbnailImageView.setImageBitmap(thumbnailBitmap);

                page.close();
                renderer.close();
                fileDescriptor.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static ParcelFileDescriptor downloadAndOpenPdf(Context context, String pdfUrl) {
        try {
            URL url = new URL(pdfUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setDoInput(true);
            connection.connect();

            InputStream inputStream = connection.getInputStream();
            File tempFile = new File(context.getCacheDir(), "temp.pdf");
            FileOutputStream outputStream = new FileOutputStream(tempFile);

            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            outputStream.close();
            inputStream.close();

            return ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_ONLY);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void verifyUser(String type) {
        if (NetworkReceiver.isConnected()) {
            showLoading();
            Call<GeneralResponse> call = apiInterface.verifyUserRequest(GetSet.getUserId(), type);
            call.enqueue(new Callback<GeneralResponse>() {
                @Override
                public void onResponse(Call<GeneralResponse> call, Response<GeneralResponse> response) {
                    hideLoading();
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        showAlertDialog(response.body().getMessage());
                    }
                }

                @Override
                public void onFailure(Call<GeneralResponse> call, Throwable t) {
                    hideLoading();
                }
            });
        }
    }

    private void showAlertDialog(String message) {
        alertDialog = new DialogCreditGems();
        alertDialog.setContext(this);
        alertDialog.setCancelable(false);
        alertDialog.setMessage(message);
        alertDialog.setCallBack(new OnOkCancelClickListener() {
            @Override
            public void onOkClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
            }

            @Override
            public void onCancelClicked(Object o) {
                alertDialog.dismissAllowingStateLoss();
            }
        });
//        progressBar.setVisibility(View.GONE);
        alertDialog.show(getSupportFragmentManager(), TAG);
    }

    @Override
    public void onDataPass(Uri uri) {
        imageUri = uri;
        Glide.with(getApplicationContext())
                .load(uri)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(binding.profileImage);
    }


    public void updateEditTextLimit(EditText editText, TextView textView, int maxLength) {
        if (LocaleManager.isRTL()) {
            editText.setGravity(Gravity.RIGHT);
        }
        InputFilter[] inputFilters = new InputFilter[1];
        inputFilters[0] = new InputFilter.LengthFilter(maxLength);
        editText.setFilters(inputFilters);

        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (editText.getId() == R.id.edtName && editText.hasFocus()) {
                    binding.tvLabelNickName.setVisibility(View.VISIBLE);
                }

            }

            @Override
            public void afterTextChanged(Editable s) {
                if (editText.hasFocus()) {
                    textView.setVisibility(View.VISIBLE);
                } else {
                    textView.setVisibility(View.INVISIBLE);
                }
                String count = s.length() + "/" + maxLength;
                textView.setText(count);
            }
        });


        editText.setOnFocusChangeListener((view, hasFocus) -> {
            if (editText.hasFocus()) {
                if (editText.getId() == R.id.edtName && editText.hasFocus()) {
                    binding.tvLabelNickName.setVisibility(View.VISIBLE);
                }
                textView.setVisibility(View.VISIBLE);
            }
            String count = editText.getText().length() + "/" + maxLength;
            textView.setText(count);
        });

    }


}