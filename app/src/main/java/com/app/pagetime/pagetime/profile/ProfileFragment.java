package com.app.pagetime.pagetime.profile;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Point;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Display;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.app.pagetime.BuildConfig;
import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.qrgenerator.QRGContents;
import com.app.pagetime.external.qrgenerator.QRGEncoder;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.StorageUtils;
import com.app.pagetime.helper.callback.OnOkCancelClickListener;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.ConvertGiftActivity;
import com.app.pagetime.pagetime.DialogCreditGems;
import com.app.pagetime.pagetime.EditProfileActivity;
import com.app.pagetime.pagetime.FollowersActivity;
import com.app.pagetime.pagetime.GemsStoreActivity;
import com.app.pagetime.pagetime.ImageViewActivity;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.PrimeActivity;
import com.app.pagetime.pagetime.SettingsActivity;
import com.app.pagetime.pagetime.UserVideoActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.ProfileRequest;
import com.app.pagetime.model.ProfileResponse;
import com.app.pagetime.model.event.GetProfileEvent;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;
import com.google.android.gms.ads.MobileAds;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.app.Activity.RESULT_OK;
import static android.content.Context.WINDOW_SERVICE;
import static com.app.pagetime.utils.Constants.InterstitialAd_ID;

public class ProfileFragment extends Fragment {

    private static String TAG = ProfileFragment.class.getSimpleName();
    @BindView(R.id.profileImage)
    RoundedImageView profileImage;
    @BindView(R.id.btnEdit)
    ImageView btnEdit;
    @BindView(R.id.txtName)
    TextView txtName;
    @BindView(R.id.txtLocation)
    TextView txtLocation;
    @BindView(R.id.txtFollowersCount)
    TextView txtFollowersCount;
    @BindView(R.id.txtFollowingsCount)
    TextView txtFollowingsCount;
    @BindView(R.id.txtGemsCount)
    TextView txtGemsCount;
    @BindView(R.id.txtGiftsCount)
    TextView txtGiftsCount;
    @BindView(R.id.btnRenewal)
    TextView btnRenewal;
    @BindView(R.id.renewalLay)
    RelativeLayout renewalLay;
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
    @BindView(R.id.scrollView)
    ScrollView scrollView;
    @BindView(R.id.txtPrimeTitle)
    TextView txtPrimeTitle;
    @BindView(R.id.txtPrice)
    TextView txtPrice;
    @BindView(R.id.premiumLay)
    RelativeLayout premiumLay;
    @BindView(R.id.btnSubscribe)
    Button btnSubscribe;
    @BindView(R.id.subscribeLay)
    RelativeLayout subscribeLay;
    @BindView(R.id.topLay)
    RelativeLayout topLay;
    @BindView(R.id.gemsLay)
    CardView gemsLay;
    @BindView(R.id.giftsLay)
    CardView giftsLay;
    @BindView(R.id.adView)
    AdView adView;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.imageLay)
    RelativeLayout imageLay;
    @BindView(R.id.divider)
    View divider;
    @BindView(R.id.txtMyVideo)
    TextView txtMyVideo;
    @BindView(R.id.txtVideoCount)
    TextView txtVideoCount;
    @BindView(R.id.videoCountLay)
    CardView videoCountLay;
    @BindView(R.id.iconDiamond)
    ImageView iconDiamond;
    @BindView(R.id.txtRenewalTitle)
    TextView txtRenewalTitle;
    @BindView(R.id.txtRenewalDes)
    TextView txtRenewalDes;
    @BindView(R.id.contentLay)
    LinearLayout contentLay;
    @BindView(R.id.parentLay)
    FrameLayout parentLay;
    @BindView(R.id.primeBgLay)
    RelativeLayout primeBgLay;
    @BindView(R.id.renewalBgLay)
    RelativeLayout renewalBgLay;
    @BindView(R.id.txtFollowers)
    TextView txtFollowers;
    @BindView(R.id.txtFollowings)
    TextView txtFollowings;
    @BindView(R.id.txtHistoryCount)
    TextView txtHistoryCount;
    @BindView(R.id.videoHistoryLay)
    CardView videoHistoryLay;
    private Context context;

    ApiInterface apiInterface;
    ProfileResponse profileResponse;
    DialogCreditGems alertDialog;
    private String userId = null;
    private AppUtils appUtils;
    private QRGEncoder qrgEncoder;
    private String qrImagePath;
    private boolean isVideoDeleted = false;
    private Bitmap qrBitMap;
    private StorageUtils storageUtils;

    private InterstitialAd mInterstitialAd;
    private String from;

    public ProfileFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_USER_ID)) {
            userId = getArguments().getString(Constants.TAG_USER_ID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_profile, container, false);
        ButterKnife.bind(this, rootView);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(context);
        storageUtils = StorageUtils.getInstance(context);
        setHasOptionsMenu(true);
        btnShare.setVisibility(View.GONE);
        isVideoDeleted = false;
        if (LocaleManager.isRTL()) {
            btnBack.setScaleX(-1);
        } else {
            btnBack.setScaleX(1);
        }
        // for interstitial advertisements addon
//        loadInterstitialAds();

        return rootView;
    }

    private void loadAd() {
        if (AdminData.isAdEnabled()) {
            MobileAds.initialize(context,
                    AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
            adView.loadAd(adRequest);
            adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                }

                @Override
                public void onAdFailedToLoad(int errorCode) {
                    // Code to be executed when an ad request fails.
                }

                @Override
                public void onAdOpened() {
                    // Code to be executed when an ad opens an overlay that
                    // covers the screen.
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

    private void loadInterstitialAds() {
        mInterstitialAd = new InterstitialAd(getContext());
        mInterstitialAd.setAdUnitId(InterstitialAd_ID);
        mInterstitialAd.loadAd(new AdRequest.Builder().addTestDevice("2B125C77FEDAAAACF9E05411F4E1BDFE").build());
        mInterstitialAd.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                Log.d(TAG, "onAdLoaded: ");
                // Code to be executed when an ad finishes loading.
            }

            @Override
            public void onAdFailedToLoad(int errorCode) {
                // Code to be executed when an ad request fails.
                Log.e("TAG", "FailedToLoad: " + errorCode);

            }

            @Override
            public void onAdOpened() {
                // Code to be executed when the ad is displayed.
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
                // Code to be executed when the interstitial ad is closed.
                if (from.equals("Gems")){
                    Log.i(TAG, "onAdClosedpro: "+from);
                    mInterstitialAd.loadAd(new AdRequest.Builder().build());
                    Intent freeGems = new Intent(getContext(), GemsStoreActivity.class);
                    freeGems.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(freeGems);
                }else {
                    Log.i(TAG, "onAdClosedprof: "+from);
                    mInterstitialAd.loadAd(new AdRequest.Builder().build());
                    Intent freeGems = new Intent(getContext(), SettingsActivity.class);
                    freeGems.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(freeGems);
                }


            }
        });



    }
    private void initProfile() {

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }

        btnBack.setVisibility(View.INVISIBLE);
        btnSettings.setVisibility(View.VISIBLE);
        btnSettings.setImageDrawable(context.getDrawable(R.drawable.settings));

        if (GetSet.getUserId() != null) {
            profileResponse = new ProfileResponse();
            profileResponse.setUserId(GetSet.getUserId());
            profileResponse.setLoginId(GetSet.getLoginId());
            profileResponse.setName(GetSet.getName());
            profileResponse.setUserName(GetSet.getUserName());
            profileResponse.setUserImage(GetSet.getUserImage());
            profileResponse.setDob(GetSet.getDob());
            profileResponse.setGender(GetSet.getGender());
            profileResponse.setAge(GetSet.getAge());
            profileResponse.setFollowings(GetSet.getFollowingCount());
            profileResponse.setFollowers(GetSet.getFollowersCount());
            profileResponse.setLocation(GetSet.getLocation());
            profileResponse.setLoginId(GetSet.getLoginId());
            profileResponse.setAvailableGems("" + GetSet.getGems());
            profileResponse.setAvailableGifts("" + GetSet.getGifts());
            profileResponse.setVideosCount("" + GetSet.getVideos());
            profileResponse.setWatchedCount(GetSet.getVideosHistory());
            profileResponse.setPremiumMember(GetSet.getPremiumMember());
            profileResponse.setPremiumExpiryDate(GetSet.getPremiumExpiry());
            profileResponse.setPrivacyAge(GetSet.getPrivacyAge());
            profileResponse.setPrivacyContactMe(GetSet.getPrivacyContactMe());
            setProfile(profileResponse);
        }
    }

    private void getProfile() {
        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());
            Log.i(TAG, "getProfilepr: "+request);
            Log.i(TAG, "getProfilepro: "+request.getUserId());
            Log.i(TAG, "getProfileprof: "+request.getProfileId());
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                    ProfileResponse profile = response.body();
                    Log.e("profileResponse","-"+new Gson().toJson(profile));
                    if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                        profileResponse = profile;
                        GetSet.setUserId(profile.getUserId());
                        GetSet.setLoginId(profile.getLoginId());
                        GetSet.setName(profile.getName());
                        GetSet.setUserName(profile.getUserName());
                        GetSet.setDob(profile.getDob());
                        GetSet.setAge(profile.getAge());
                        GetSet.setGender(profile.getGender());
                        GetSet.setUserImage(profile.getUserImage());
                        GetSet.setLocation(profile.getLocation());
                        GetSet.setFollowingCount(profile.getFollowings());
                        GetSet.setFollowersCount(profile.getFollowers());
                        GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(profile.getAvailableGifts()) : 0L);
                        GetSet.setGems(profile.getAvailableGems() != null ? Long.parseLong(profile.getAvailableGems()) : 0L);
                        GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(profile.getVideosCount()) : 0L);
                        GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0L);
                        GetSet.setPremiumMember(profile.getPremiumMember());
                        GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                        GetSet.setPrivacyAge(profile.getPrivacyAge());
                        GetSet.setPrivacyContactMe(profile.getPrivacyContactMe());
                        GetSet.setShowNotification(profile.getShowNotification());
                        GetSet.setFollowNotification(profile.getFollowNotification());
                        GetSet.setChatNotification(profile.getChatNotification());
                        GetSet.setGiftEarnings(profile.getGiftEarnings());

                        Log.e("getValue","-"+profile.getWatch_video_enddate());
                        if(!profile.getWatch_video_enddate().equalsIgnoreCase(""))
                        SharedPref.putString(SharedPref.VIDEO_END_TIME, profile.getWatch_video_enddate());
                        //SharedPref.putLong(SharedPref.VIDEO_END_TIME, Long.parseLong(profile.getWatch_video_enddate()));
                        GetSet.setGiftCoversionEarnings(profile.getGiftCoversionEarnings());
                        GetSet.setGiftConversionValue(profile.getGiftConversionValue());

                        GetSet.setReferalLink(profile.getReferalLink());
                        GetSet.setCreatedAt(profile.getCreatedAt());

                        SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId());
                        SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId());
                        SharedPref.putString(SharedPref.NAME, GetSet.getName());
                        SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName());
                        SharedPref.putString(SharedPref.DOB, GetSet.getDob());
                        SharedPref.putString(SharedPref.AGE, GetSet.getAge());
                        SharedPref.putString(SharedPref.GENDER, GetSet.getGender());
                        SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage());
                        SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());
                        SharedPref.putString(SharedPref.FOLLOWINGS_COUNT, GetSet.getFollowingCount());
                        SharedPref.putString(SharedPref.FOLLOWERS_COUNT, GetSet.getFollowersCount());
                        SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts());
                        SharedPref.putLong(SharedPref.GEMS, GetSet.getGems());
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

                        SharedPref.putString(SharedPref.GIFT_CONVERSION_EARNINGS, GetSet.getGiftCoversionEarnings());
                        SharedPref.putString(SharedPref.GIFT_CONVERSION_VALUE, GetSet.getGiftConversionValue());

                        SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink());
                        SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt());
                        if (profile.getVideosCount() != null && Long.parseLong(profile.getVideosCount()) > 0) {
                            isVideoDeleted = false;
                        }
                        setProfile(profile);
                    }else if (profile.getStatus().equals("deleted")) {
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(getContext()).clearDB();
                        AppWebSocket.getInstance(getContext()).disconnect();
                        Intent logout = new Intent(getContext(), LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        Toast.makeText(getContext(), "This Account is deleted", Toast.LENGTH_SHORT).show();

                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void bindOwnProfileImage(String userImage) {
        App.bindOwnProfileImage(context, profileImage, userImage, true);
    }

    private void setProfile(ProfileResponse profile) {
        if (getActivity() != null && context != null) {
            setPrimeView(profile);
            txtName.setText(profile.getName() + ", " + profile.getAge());
            bindOwnProfileImage(profile.getUserImage());
            Log.i(TAG, "setProfilefr: "+Constants.IMAGE_URL+profile.getUserImage());
            txtFollowers.setText(getString(R.string.followers));
            txtFollowings.setText(getString(R.string.followings));
            txtFollowersCount.setText(profile.getFollowers() != null ? profile.getFollowers() : "");
            txtFollowingsCount.setText(profile.getFollowings() != null ? profile.getFollowings() : "");
            genderImage.setImageDrawable(profile.getGender().equals(Constants.TAG_MALE) ?
                    context.getResources().getDrawable(R.drawable.men) : context.getResources().getDrawable(R.drawable.women));
            txtLocation.setText(AppUtils.formatWord(profile.getLocation()));

            txtGemsCount.setText((profile.getAvailableGems() != null ? profile.getAvailableGems() : "0"));
            txtGiftsCount.setText((profile.getAvailableGifts() != null ? profile.getAvailableGifts() : "0"));
            txtVideoCount.setText(profile.getVideosCount() != null ? profile.getVideosCount() : "0");
            txtHistoryCount.setText(profile.getWatchedCount() != null ? "" + profile.getWatchedCount() : "0");
        }

    }

    private void setPrimeView(ProfileResponse profile) {
        if (profile.getPremiumMember().equals(Constants.TAG_TRUE)) {
            premiumImage.setVisibility(View.VISIBLE);
            renewalLay.setVisibility(View.GONE);
            subscribeLay.setVisibility(View.VISIBLE);
            premiumLay.setVisibility(View.VISIBLE);
            btnSubscribe.setVisibility(View.GONE);
            txtPrimeTitle.setText(AppUtils.getPrimeTitle(context));
            txtPrice.setText(AppUtils.getPrimeContent(context));
        } else if (GetSet.isOncePurchased()) {
            renewalLay.setVisibility(View.VISIBLE);
            subscribeLay.setVisibility(View.GONE);
            premiumImage.setVisibility(View.GONE);
        } else {
            premiumImage.setVisibility(View.GONE);
            premiumLay.setVisibility(View.GONE);
            subscribeLay.setVisibility(View.VISIBLE);
            btnSubscribe.setVisibility(View.VISIBLE);
            txtPrimeTitle.setText(AppUtils.getPrimeTitle(context));
            txtPrice.setText(AppUtils.getPrimeContent(context));
        }
    }

    @OnClick({R.id.profileImage, R.id.btnEdit, R.id.btnRenewal, R.id.renewalLay, R.id.btnSettings, R.id.followersLay,
            R.id.followingsLay, R.id.btnSubscribe, R.id.subscribeLay, R.id.gemsLay, R.id.giftsLay, R.id.videoCountLay,
            R.id.videoHistoryLay, R.id.btnShare})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.profileImage: {
                App.preventMultipleClick(profileImage);
                Intent intent = new Intent(getActivity(), ImageViewActivity.class);
                intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
                startActivityForResult(intent, Constants.INTENT_REQUEST_CODE);
                getActivity().overridePendingTransition(R.anim.anim_slide_up, R.anim.anim_stay);
            }
            break;
            case R.id.btnEdit:
                App.preventMultipleClick(btnEdit);
                Intent profileIntent = new Intent(getActivity(), EditProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
                break;
            case R.id.btnRenewal:
            case R.id.renewalLay:
            case R.id.btnSubscribe:
            case R.id.subscribeLay:
                if (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                    Intent primeIntent = new Intent(getActivity(), PrimeActivity.class);
                    primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(primeIntent);
                }
                break;
            case R.id.btnSettings:
                if (mInterstitialAd != null && mInterstitialAd.isLoaded()) {
                    from = "Setting";
                    mInterstitialAd.show();

                }else {
                    Intent primeIntent = new Intent(getActivity(), SettingsActivity.class);
                    primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(primeIntent);
                }
                break;
            case R.id.followersLay:
                Intent followersIntent = new Intent(getActivity(), FollowersActivity.class);
                followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS);
                followersIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId());
                followersIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(followersIntent);
                break;
            case R.id.followingsLay:
                Intent followingsIntent = new Intent(getActivity(), FollowersActivity.class);
                followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS);
                followingsIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId());
                followingsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(followingsIntent);
                break;
            case R.id.giftsLay:
             /*   if (GetSet.getGifts() == 0) {
                    if (alertDialog != null && alertDialog.isAdded()) {
                        return;
                    }
                    alertDialog = new DialogCreditGems();
                    alertDialog.setCallBack(new OnOkCancelClickListener() {
                        @Override
                        public void onOkClicked(Object o) {
                            alertDialog.dismissAllowingStateLoss();
                        }

                        @Override
                        public void onCancelClicked(Object o) {

                        }
                    });
                    alertDialog.setContext(getActivity());
                    alertDialog.setMessage(getString(R.string.you_dont_have_any_gifts));
                    alertDialog.show(getChildFragmentManager(), TAG);
                } else {*/
                if (GetSet.getGifts() > 0) {
                    Intent giftIntent = new Intent(getActivity(), ConvertGiftActivity.class);
                    giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(giftIntent);
                }else showAlertDialog(getString(R.string.you_dont_have_any_gifts));
//                }
                break;
            case R.id.gemsLay: {
                if (mInterstitialAd != null && mInterstitialAd.isLoaded()) {
                    from="Gems";
                    mInterstitialAd.show();

                }else {
                    Intent gemsIntent = new Intent(getActivity(), GemsStoreActivity.class);
                    gemsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(gemsIntent);
                }
            }
            break;
            case R.id.videoCountLay:
                Intent profile = new Intent(context, UserVideoActivity.class);
                profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                profile.putExtra(Constants.TAG_PARTNER_ID, profileResponse.getUserId());
                profile.putExtra(Constants.TAG_PARTNER_NAME, profileResponse.getName());
                profile.putExtra(Constants.TAG_PARTNER_IMAGE, profileResponse.getUserImage());
                profile.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
                startActivity(profile);
                break;
            case R.id.videoHistoryLay: {
                Intent intent = new Intent(context, UserVideoActivity.class);
                intent.putExtra(Constants.TAG_PARTNER_ID, profileResponse.getUserId());
                intent.putExtra(Constants.TAG_PARTNER_NAME, profileResponse.getName());
                intent.putExtra(Constants.TAG_PARTNER_IMAGE, profileResponse.getUserImage());
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_HISTORY);
                intent.putExtra(Constants.IS_VIDEO_DELETED, isVideoDeleted);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivityForResult(intent, StreamConstants.DELETE_REQUEST_CODE);
            }
            break;
            case R.id.btnShare:
                btnShare.setEnabled(false);
                new GetQRCodeTask().execute();
                break;
            default:
                break;
        }
    }

    private void showAlertDialog(String message) {
        alertDialog = new DialogCreditGems();
        alertDialog.setContext(getActivity());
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
        alertDialog.show(getChildFragmentManager(), TAG);
    }


    @SuppressLint("StaticFieldLeak")
    private class GetQRCodeTask extends AsyncTask<Void, Void, String> {
        String profileData;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
//            showLoading();
            JSONObject jsonObject = new JSONObject();
            try {
                jsonObject.put(Constants.TAG_USER_ID, AppUtils.encryptMessage(profileResponse.getUserId()));
                jsonObject.put(Constants.TAG_NAME, AppUtils.encryptMessage(profileResponse.getName()));
                jsonObject.put(Constants.TAG_USER_IMAGE, profileResponse.getUserImage());
                jsonObject.put(Constants.TAG_AGE, Integer.parseInt(profileResponse.getAge()));
                jsonObject.put(Constants.TAG_GENDER, profileResponse.getGender());
                jsonObject.put(Constants.TAG_LOCATION, profileResponse.getLocation());
                jsonObject.put(Constants.TAG_PREMIUM_MEBER, Boolean.parseBoolean(profileResponse.getPremiumMember()));
                jsonObject.put(Constants.TAG_PRIVACY_CONTACT_ME, Boolean.parseBoolean(profileResponse.getPrivacyContactMe()));
                jsonObject.put(Constants.TAG_PRIVACY_AGE, Boolean.parseBoolean(profileResponse.getPrivacyAge()));
                profileData = "" + jsonObject;
            } catch (JSONException e) {
                e.printStackTrace();
            }
            Log.i(TAG, "onPreExecute: " + profileData);
        }

        @Override
        protected String doInBackground(Void... voids) {
            WindowManager manager = (WindowManager) context.getSystemService(WINDOW_SERVICE);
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
                File file = storageUtils.getTempFile(context, System.currentTimeMillis() + "jpg");
                if (file.exists()) file.delete();
                try {
                    FileOutputStream out = new FileOutputStream(file);
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
                    out.flush();
                    out.close();
                    //getting the logo
                    Bitmap overlay = BitmapFactory.decodeResource(getResources(), R.drawable.qr_code_logo);
                    overlay = Bitmap.createScaledBitmap(overlay, AppUtils.dpToPx(context, 60),
                            AppUtils.dpToPx(context, 60), false);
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
//            hideLoading();
            btnShare.setEnabled(true);
            if (filePath != null) {
                qrImagePath = filePath;
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("image/jpg");
                Uri uri;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    uri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".provider", new File(qrImagePath));
                } else {
                    uri = Uri.fromFile(new File(qrImagePath));
                }
                share.putExtra(Intent.EXTRA_STREAM, uri);
                /*share.putExtra(Intent.EXTRA_TEXT, getString(R.string.checkout_this_profile_from) + " " + getString(R.string.app_name) + ": " +
                        "https://play.google.com/store/apps/details?id=" + context.getPackageName() + "&hl=" + LocaleManager.getLanguageCode(context));*/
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
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        initProfile();
        getProfile();
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfileUpdated(GetProfileEvent profileEvent) {
        setProfile(profileEvent.getProfileResponse());
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        App.makeToast(TAG + ":" + hidden);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == Constants.INTENT_REQUEST_CODE) {
            if (context != null) {
                bindOwnProfileImage(GetSet.getUserImage());
            }
        } else if (resultCode == RESULT_OK && requestCode == Constants.PROFILE_REQUEST_CODE) {
            if (context != null) {
                profileResponse = (ProfileResponse) data.getSerializableExtra(Constants.TAG_PROFILE_DATA);
                setProfile(profileResponse);
            }
        } else if (resultCode == RESULT_OK && requestCode == StreamConstants.DELETE_REQUEST_CODE) {
            isVideoDeleted = data.getBooleanExtra(Constants.IS_VIDEO_DELETED, false);
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.context = context;
    }

    public void updateProfile() {
        getProfile();
    }
}


