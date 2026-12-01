package com.app.pagetime.pagetime.profile;

import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Point;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;

import com.app.pagetime.BuildConfig;
import com.app.pagetime.R;
import com.app.pagetime.apprtc.util.AppRTCUtils;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.qrgenerator.QRGContents;
import com.app.pagetime.external.qrgenerator.QRGEncoder;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.StorageUtils;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.BaseFragmentActivity;
import com.app.pagetime.pagetime.BlockedUsersActivity;
import com.app.pagetime.pagetime.ChatActivity;
import com.app.pagetime.pagetime.FollowersActivity;
import com.app.pagetime.pagetime.ImageViewActivity;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.UserVideoActivity;
import com.app.pagetime.model.FollowRequest;
import com.app.pagetime.model.FollowResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.ProfileRequest;
import com.app.pagetime.model.ProfileResponse;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OthersProfileActivity extends BaseFragmentActivity {

    private static String TAG = OthersProfileActivity.class.getSimpleName();
    @BindView(R.id.profileImage)
    RoundedImageView profileImage;
    @BindView(R.id.txtName)
    TextView txtName;
    @BindView(R.id.txtLocation)
    TextView txtLocation;
    @BindView(R.id.txtFollowersCount)
    TextView txtFollowersCount;
    @BindView(R.id.txtFollowingsCount)
    TextView txtFollowingsCount;
    @BindView(R.id.genderImage)
    ImageView genderImage;
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.btnSettings)
    ImageView btnSettings;
    @BindView(R.id.btnShare)
    ImageView btnShare;
    @BindView(R.id.followersLay)
    LinearLayout followersLay;
    @BindView(R.id.followingsLay)
    LinearLayout followingsLay;
    @BindView(R.id.premiumImage)
    ImageView premiumImage;
    @BindView(R.id.btnFollow)
    Button btnFollow;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.parentLay)
    RelativeLayout parentLay;
    @BindView(R.id.chatLay)
    RelativeLayout chatLay;
    @BindView(R.id.videoLay)
    RelativeLayout videoLay;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.adView)
    AdView adView;
    @BindView(R.id.contactLay)
    LinearLayout contactLay;
    @BindView(R.id.txtVideoCount)
    TextView txtVideoCount;
    @BindView(R.id.progressLay)
    LinearLayout progressLay;
    ApiInterface apiInterface;
    @BindView(R.id.imageLay)
    RelativeLayout imageLay;
    @BindView(R.id.txtFollowers)
    AppCompatTextView txtFollowers;
    @BindView(R.id.txtFollowings)
    AppCompatTextView txtFollowings;
    @BindView(R.id.followLay)
    LinearLayout followLay;
    @BindView(R.id.btnBlock)
    Button btnBlock;
    @BindView(R.id.delete_option)
    LinearLayout delete_option;

    private String partnerId = "", chatId, from = null;
    ProfileResponse othersProfile;
    private RequestOptions profileImageRequest;
    private AppUtils appUtils;
    private QRGEncoder qrgEncoder;
    private String qrImagePath;
    private Bitmap qrBitMap;
    private StorageUtils storageUtils;
    private DBHelper dbHelper;
    private String Account_status ="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        setContentView(R.layout.activity_others_profile);
        ButterKnife.bind(this);
        showLoading();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        if (getIntent().hasExtra(Constants.TAG_FROM))
            from = getIntent().getStringExtra(Constants.TAG_FROM);
        partnerId = getIntent().getStringExtra(Constants.TAG_PARTNER_ID);
        chatId = GetSet.getUserId() + partnerId;
        profileImageRequest = new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.avatar)
                .error(R.drawable.avatar)
                .dontAnimate();
        appUtils = new AppUtils(this);
        storageUtils = StorageUtils.getInstance(this);
        dbHelper = DBHelper.getInstance(this);

        initView();
        setFromIntent(getIntent());
        getProfile(partnerId);
    }

    private void initView() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = AppUtils.getStatusBarHeight(getApplicationContext());
        toolbar.setLayoutParams(params);
        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
        btnBack.setVisibility(View.VISIBLE);
        btnBack.setImageDrawable(getDrawable(R.drawable.arrow_w_l));
        followLay.setVisibility(View.GONE);

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);
        if (("" + partnerId).equals(GetSet.getUserId())) {
            btnFollow.setVisibility(View.GONE);
        }
        loadAd();

    }

    private void setFromIntent(Intent intent) {
        if (from != null) {
            switch (from) {
                case Constants.TAG_MESSAGE:
                case Constants.TAG_SEARCH:
                case Constants.TAG_GIFT:
                    txtName.setText("" + intent.getStringExtra(Constants.TAG_PARTNER_NAME));
                    Glide.with(getApplicationContext())
                            .load(Constants.IMAGE_URL + intent.getStringExtra(Constants.TAG_PARTNER_IMAGE))
                            .apply(profileImageRequest)
                            .into(profileImage);
                    getProfile(partnerId);
                    break;
                case Constants.TAG_QR_CODE:
                    othersProfile = (ProfileResponse) getIntent().getExtras().get(Constants.TAG_PROFILE_DATA);
                    setProfileData(othersProfile);
                    getProfile(partnerId);
                    break;
                case Constants.TAG_FOLLOW:
                    getProfile(partnerId);
                    break;
                default:
                    getProfile(partnerId);
                    break;
            }
        } else {
            if (intent.hasExtra(Constants.TAG_PARTNER_ID)) {
                othersProfile = new ProfileResponse();
                othersProfile.setName(intent.getStringExtra(Constants.TAG_PARTNER_NAME));
                othersProfile.setAge(intent.getStringExtra(Constants.TAG_AGE));
                othersProfile.setUserImage(intent.getStringExtra(Constants.TAG_PARTNER_IMAGE));
                othersProfile.setGender(intent.getStringExtra(Constants.TAG_GENDER));
                othersProfile.setBlockedByMe(intent.getStringExtra(Constants.TAG_BLOCKED_BY_ME));
                othersProfile.setLocation(intent.getStringExtra(Constants.TAG_LOCATION));
                othersProfile.setFollow(intent.getStringExtra(Constants.TAG_FOLLOW));
                othersProfile.setPrivacyAge(intent.getStringExtra(Constants.TAG_PRIVACY_AGE));
                othersProfile.setPrivacyContactMe(intent.getStringExtra(Constants.TAG_PRIVACY_CONTACT_ME));
                othersProfile.setFollowers(intent.getStringExtra(Constants.TAG_FOLLOWERS));
                othersProfile.setFollowings(intent.getStringExtra(Constants.TAG_FOLLOWINGS));
                othersProfile.setPremiumMember(intent.getStringExtra(Constants.TAG_PREMIUM_MEBER));
                setProfileData(othersProfile);
                getProfile(partnerId);
            }
        }
    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
            MobileAds.initialize(this,
                    AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
            adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                    Log.i(TAG, "onAdLoaded: ");
                }

                @Override
                public void onAdFailedToLoad(int errorCode) {
                    // Code to be executed when an ad request fails.
                    Log.e(TAG, "onAdFailedToLoad: " + errorCode);
                }

                @Override
                public void onAdOpened() {
                    // Code to be executed when an ad opens an overlay that
                    // covers the screen.
                    Log.i(TAG, "onAdOpened: ");
                }

                @Override
                public void onAdClicked() {
                    // Code to be executed when the user clicks on an ad.
                }

                @Override
                public void onAdLeftApplication() {
                    // Code to be executed when the user has left the app.
                }

                @Override
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                }
            });
        }
    }

    private void opendeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(OthersProfileActivity.this,R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.acc_delete));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                finish();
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
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }

    private void getProfile(String userId) {
        if (NetworkReceiver.isConnected()) {
            showLoading();
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(userId);
            Log.d(TAG, "getProfile: "+new Gson().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                    ProfileResponse profile = response.body();
                    if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                       /* Account_status = profile.getAccount_status();
                        Log.d(TAG, "onResponse_otherprofile: "+ Account_status);
                        if (Account_status.equals("deleted")){
                            delete_option.setVisibility(View.GONE);
                            opendeleteDialog();
                        }*/

                        othersProfile = profile;
                        if (dbHelper.isChatIdExists(chatId)) {
                            dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, othersProfile.getBlockedByMe());
                        } else {
                            dbHelper.insertBlockStatus(chatId, othersProfile.getUserId(), othersProfile.getName(), othersProfile.getUserImage(), othersProfile.getBlockedByMe());
                        }
                        setProfileData(profile);
                        setFollowData(profile);
                    }else if (profile.getStatus().equals("deleted")) {
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(OthersProfileActivity.this).clearDB();
                        AppWebSocket.getInstance(OthersProfileActivity.this).disconnect();
                        Intent logout = new Intent(OthersProfileActivity.this, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        finish();
                        Toast.makeText(OthersProfileActivity.this, "This Account is deleted", Toast.LENGTH_SHORT).show();
                    }
                    else {
                        hideLoading();
                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    hideLoading();
                }
            });
        }
    }

    private void setProfileData(ProfileResponse profile) {
        followLay.setVisibility(View.VISIBLE);
        btnShare.setVisibility(("" + partnerId).equals(GetSet.getUserId()) ? View.GONE : View.VISIBLE);
        if (("" + profile.getPrivacyAge()).equals(Constants.TAG_TRUE)) {
            txtName.setText("" + profile.getName());
        } else {
            txtName.setText(profile.getName() + ", " + profile.getAge());
        }
        contactLay.setVisibility(profile.getPrivacyContactMe().equals(Constants.TAG_TRUE) ? View.GONE : View.VISIBLE);
        premiumImage.setVisibility(profile.getPremiumMember().equals(Constants.TAG_TRUE) ? View.VISIBLE : View.GONE);
        txtLocation.setText(AppUtils.formatWord(profile.getLocation()));

        Glide.with(getApplicationContext())
                .load(Constants.IMAGE_URL + profile.getUserImage())
                .apply(profileImageRequest)
                .into(profileImage);

        genderImage.setImageDrawable(profile.getGender().equals(Constants.TAG_MALE) ?
                getDrawable(R.drawable.men) : getDrawable(R.drawable.women));

    }

    private void setFollowData(ProfileResponse profile) {
        if (profile.getBlockedMe().equals(Constants.TAG_TRUE)) {
            contactLay.setVisibility(View.GONE);
            btnFollow.setVisibility(View.GONE);
        } else {
            contactLay.setVisibility(profile.getPrivacyContactMe().equals(Constants.TAG_TRUE) ? View.GONE : View.VISIBLE);
            btnFollow.setVisibility(View.VISIBLE);
        }

        setFollowButton(profile.getFollow().equals(Constants.TAG_TRUE));
        txtFollowersCount.setText("" + profile.getFollowers());
        txtFollowingsCount.setText("" + profile.getFollowings());
        txtVideoCount.setText(profile.getVideosCount());

        if (profile.getBlockedByMe() != null && !TextUtils.isEmpty(profile.getBlockedByMe())) {
            btnBlock.setVisibility(View.VISIBLE);
            if (profile.getBlockedByMe().equals(Constants.TAG_TRUE)) {
                btnBlock.setText(getString(R.string.unblock));
            } else {
                btnBlock.setText(getString(R.string.block));
            }
        } else {
            btnBlock.setVisibility(View.GONE);
        }
        hideLoading();
    }

    private void setFollowButton(boolean status) {
        if (status) {
            btnFollow.setText(getString(R.string.unfollow));
            btnFollow.setBackground(getResources().getDrawable(R.drawable.btn_bg_white));
            btnFollow.setTextColor(getResources().getColor(R.color.colorPrimaryTexts));
        } else {
            btnFollow.setText(getString(R.string.follow));
            btnFollow.setBackground(getResources().getDrawable(R.drawable.btn_bg_primary));
            btnFollow.setTextColor(getResources().getColor(R.color.colorWhiteText));
        }
    }

    @OnClick({R.id.profileImage, R.id.btnSettings, R.id.followersLay, R.id.followingsLay,
            R.id.btnFollow, R.id.btnBack, R.id.chatLay, R.id.videoLay, R.id.videoCountLay,
            R.id.btnBlock, R.id.btnShare})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.profileImage:
                if (othersProfile != null) {
                    Intent profile = new Intent(getApplicationContext(), ImageViewActivity.class);
                    profile.putExtra(Constants.TAG_USER_IMAGE, othersProfile.getUserImage());
                    profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE);
                    startActivityForResult(profile, Constants.INTENT_REQUEST_CODE);
                    overridePendingTransition(R.anim.anim_slide_up, R.anim.anim_stay);
                }
                break;
            case R.id.btnSettings:
                break;
            case R.id.followersLay:
                if (!othersProfile.getBlockedMe().equals(Constants.TAG_TRUE)) {
                    App.preventMultipleClick(followersLay);
                    Intent followersIntent = new Intent(getApplicationContext(), FollowersActivity.class);
                    followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS);
                    followersIntent.putExtra(Constants.TAG_PARTNER_ID, partnerId);
                    startActivity(followersIntent);
                }
                break;
            case R.id.followingsLay:
                if (!othersProfile.getBlockedMe().equals(Constants.TAG_TRUE)) {
                    App.preventMultipleClick(followingsLay);
                    Intent followingsIntent = new Intent(getApplicationContext(), FollowersActivity.class);
                    followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS);
                    followingsIntent.putExtra(Constants.TAG_PARTNER_ID, partnerId);
                    startActivity(followingsIntent);
                }
                break;
            case R.id.btnFollow:
                if (othersProfile.getBlockedByMe().equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_follow_description));
                } else {
                    App.preventMultipleClick(btnFollow);
                    followUnFollowUser(partnerId);
                }
                break;
            case R.id.btnBack:
                onBackPressed();
                break;
            case R.id.chatLay:
                Intent chatIntent = new Intent(getApplicationContext(), ChatActivity.class);
                chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                chatIntent.putExtra(Constants.TAG_PARTNER_ID, partnerId);
                chatIntent.putExtra(Constants.TAG_PARTNER_NAME, othersProfile.getName());
                chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, othersProfile.getUserImage());
                chatIntent.putExtra(Constants.TAG_BLOCKED_BY_ME, othersProfile.getBlockedByMe());
                startActivity(chatIntent);
                break;
            case R.id.videoLay:
                if (othersProfile.getBlockedByMe().equals(Constants.TAG_FALSE)) {
                    if (GetSet.getGems() >= AdminData.videoCallsGems) {
                        if (NetworkReceiver.isConnected()) {
                            App.preventMultipleClick(videoLay);
                            AppRTCUtils appRTCUtils = new AppRTCUtils(getApplicationContext());
                            Intent callIntent = appRTCUtils.connectToRoom(partnerId, Constants.TAG_SEND, Constants.TAG_VIDEO);
                            callIntent.putExtra(Constants.TAG_USER_NAME, othersProfile.getName());
                            callIntent.putExtra(Constants.TAG_USER_IMAGE, othersProfile.getUserImage());
                            callIntent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                            startActivity(callIntent);
                        } else {
                            App.makeToast(getString(R.string.no_internet_connection));
                        }
                    } else {
                        App.makeToast(getString(R.string.not_enough_gems));
                    }
                } else {
                    App.makeToast(getString(R.string.unblock_call_description));
                }
                break;
            case R.id.videoCountLay: {
                if (!othersProfile.getBlockedMe().equals(Constants.TAG_TRUE)) {
                    Intent profile = new Intent(getApplicationContext(), UserVideoActivity.class);
                    profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    profile.putExtra(Constants.TAG_PARTNER_ID, partnerId);
                    profile.putExtra(Constants.TAG_PARTNER_NAME, othersProfile.getName());
                    profile.putExtra(Constants.TAG_PARTNER_IMAGE, othersProfile.getUserImage());
                    profile.putExtra(Constants.TAG_FROM, Constants.TAG_OTHER_PROFILE);
                    startActivity(profile);
                }
            }
            break;
            case R.id.btnBlock:
                App.preventMultipleClick(btnBlock);
                blockUnBlockUser(partnerId);
                break;
            case R.id.btnShare:
                btnShare.setEnabled(false);
                new GetQRCodeTask().execute();
                break;
        }
    }

    private void followUnFollowUser(String partnerId) {
        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(partnerId);
            followRequest.setFollowerId(GetSet.getUserId());
            if (othersProfile.getFollow().equals(Constants.TAG_TRUE)) {
                followRequest.setType(Constants.TAG_UNFOLLOW_USER);
            } else {
                followRequest.setType(Constants.TAG_FOLLOW_USER);
            }
            Call<FollowResponse> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<FollowResponse>() {
                @Override
                public void onResponse(Call<FollowResponse> call, Response<FollowResponse> response) {
                    FollowResponse followResponse = response.body();
                    if (followResponse.getStatus().equals(Constants.TAG_TRUE)) {
                        if (followRequest.getType().equals(Constants.TAG_FOLLOW_USER)) {
//                            App.makeToast(getString(R.string.followed_successfully));
                            othersProfile.setFollow("" + Constants.TAG_TRUE);
                            setFollowButton(true);
                        } else {
//                            App.makeToast(getString(R.string.unfollowed_successfully));
                            othersProfile.setFollow("" + Constants.TAG_FALSE);
                            setFollowButton(false);
                        }
                    }
                    getProfile(partnerId);
                }

                @Override
                public void onFailure(Call<FollowResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void blockUnBlockUser(String partnerId) {
        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> requestMap = new HashMap<>();
            requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
            requestMap.put(Constants.TAG_BLOCK_USER_ID, partnerId);
            Call<HashMap<String, String>> call = apiInterface.blockUser(requestMap);
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        HashMap<String, String> responseMap = response.body();
                        if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            if (from != null && from.equals(Constants.TAG_BLOCKED)) {
                                BlockedUsersActivity.hasBlockChanges = true;
                            }
                            String chatId = GetSet.getUserId() + othersProfile.getUserId();
                            if (responseMap.get(Constants.TAG_BLOCK_STATUS).equals("1")) {
                                othersProfile.setBlockedByMe(Constants.TAG_TRUE);
                                btnBlock.setText(getString(R.string.unblock));
                                App.makeToast(getString(R.string.user_blocked_successfully));
                                if (dbHelper.isChatIdExists(chatId)) {
                                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_TRUE);
                                } else {
                                    dbHelper.insertBlockStatus(chatId, othersProfile.getUserId(), othersProfile.getName(), othersProfile.getUserImage(), Constants.TAG_TRUE);
                                }
                            } else {
                                if (dbHelper.isChatIdExists(chatId)) {
                                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_FALSE);
                                } else {
                                    dbHelper.insertBlockStatus(chatId, othersProfile.getUserId(), othersProfile.getName(), othersProfile.getUserImage(), Constants.TAG_FALSE);
                                }
                                othersProfile.setBlockedByMe(Constants.TAG_FALSE);
                                btnBlock.setText(getString(R.string.block));
                                App.makeToast(getString(R.string.unblocked_successfully));
                            }
                            getProfile(partnerId);
                        }
                    }
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    call.cancel();
                    t.printStackTrace();
                }
            });
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class GetQRCodeTask extends AsyncTask<Void, Void, String> {
        String profileData;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showLoading();
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put(Constants.TAG_USER_ID, AppUtils.encryptMessage(othersProfile.getUserId()));
                jsonObject.put(Constants.TAG_NAME, AppUtils.encryptMessage(othersProfile.getName()));
                jsonObject.put(Constants.TAG_USER_IMAGE, othersProfile.getUserImage());
                jsonObject.put(Constants.TAG_AGE, Integer.parseInt(othersProfile.getAge()));
                jsonObject.put(Constants.TAG_GENDER, othersProfile.getGender());
                jsonObject.put(Constants.TAG_LOCATION, othersProfile.getLocation());
                jsonObject.put(Constants.TAG_PREMIUM_MEBER, Boolean.parseBoolean(othersProfile.getPremiumMember()));
                jsonObject.put(Constants.TAG_PRIVACY_CONTACT_ME, Boolean.parseBoolean(othersProfile.getPrivacyContactMe()));
                jsonObject.put(Constants.TAG_PRIVACY_AGE, Boolean.parseBoolean(othersProfile.getPrivacyAge()));
                profileData = "" + jsonObject;
            } catch (JSONException e) {
                e.printStackTrace();
            }
//            profileData = new Gson().toJson(MainActivity.profileResponse);
//            profileData = AppUtils.encryptMessage(profileData);
            Log.i(TAG, "onPreExecute: " + profileData);
        }

        @Override
        protected String doInBackground(Void... voids) {
            WindowManager manager = (WindowManager) getSystemService(WINDOW_SERVICE);
            Display display = manager.getDefaultDisplay();
            Point point = new Point();
            display.getSize(point);
            int width = point.x;
            int height = point.y;
            int smallerDimension = Math.min(width, height);
            smallerDimension = smallerDimension * 3 / 4;

            qrgEncoder = new QRGEncoder(
                    profileData, null,
                    QRGContents.Type.TEXT,
                    smallerDimension);
            qrgEncoder.setColorBlack(Color.BLACK);
            qrgEncoder.setColorWhite(Color.WHITE);
            Bitmap bitmap = qrgEncoder.getBitmap();
            if (bitmap != null) {
                File file = storageUtils.getTempFile(OthersProfileActivity.this, System.currentTimeMillis() + "jpg");
                if (file.exists()) file.delete();
                try {
                    FileOutputStream out = new FileOutputStream(file);
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                    out.flush();
                    out.close();
                    //getting the logo
                    Bitmap overlay = BitmapFactory.decodeResource(getResources(), R.drawable.qr_code_logo);
                    overlay = Bitmap.createScaledBitmap(overlay, AppUtils.dpToPx(OthersProfileActivity.this, 60),
                            AppUtils.dpToPx(OthersProfileActivity.this, 60), false);
                    qrBitMap = mergeQRWithLogo(overlay, bitmap);
                    File tempFile = storageUtils.saveToCacheDir(qrBitMap, System.currentTimeMillis() + ".jpg");
                    return tempFile != null ? tempFile.getAbsolutePath() : null;
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(String filePath) {
            super.onPostExecute(filePath);
            hideLoading();
            btnShare.setEnabled(true);
            if (filePath != null) {
                qrImagePath = filePath;
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("image/jpg");
                Uri uri;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    uri = FileProvider.getUriForFile(OthersProfileActivity.this, BuildConfig.APPLICATION_ID + ".provider", new File(qrImagePath));
                } else {
                    uri = Uri.fromFile(new File(qrImagePath));
                }
                share.putExtra(Intent.EXTRA_STREAM, uri);
                /*share.putExtra(Intent.EXTRA_TEXT, getString(R.string.checkout_this_profile_from) + " " + getString(R.string.app_name) + ": " +
                        "https://play.google.com/store/apps/details?id=" + getPackageName() + "&hl=" + LocaleManager.getLanguageCode(OthersProfileActivity.this));*/
                startActivity(Intent.createChooser(share, "Share Image"));
            } else {
                qrImagePath = null;
            }
        }
    }

    public Bitmap mergeQRWithLogo(Bitmap overlay, Bitmap bitmap) {

        int height = bitmap.getHeight();
        int width = bitmap.getWidth();

        Bitmap combined = Bitmap.createBitmap(width, height, bitmap.getConfig());
        Canvas canvas = new Canvas(combined);
        int canvasWidth = canvas.getWidth();
        int canvasHeight = canvas.getHeight();

        canvas.drawBitmap(bitmap, new Matrix(), null);

        int centreX = (canvasWidth - overlay.getWidth()) / 2;
        int centreY = (canvasHeight - overlay.getHeight()) / 2;
        canvas.drawBitmap(overlay, centreX, centreY, null);

        return combined;
    }

    @Override
    protected void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerNetworkReceiver();
    }

    @Override
    protected void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, parentLay, isConnected);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(String userId) {
        if (partnerId.equals(userId)) {
            getProfile(partnerId);
        }
    }

    public void showLoading() {
        /*Disable touch options*/
        progressLay.setVisibility(View.VISIBLE);
        /*getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);*/
    }

    public void hideLoading() {
        /*Enable touch options*/
        progressLay.setVisibility(View.GONE);
        /*getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);*/
    }
}


