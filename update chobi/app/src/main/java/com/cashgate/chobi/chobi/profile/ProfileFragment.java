package com.cashgate.chobi.chobi.profile;

import static android.app.Activity.RESULT_OK;
import static android.view.View.GONE;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.URLUtil;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.cashgate.chobi.LabeledCountTextView;
import com.cashgate.chobi.Zego.GoldenTextview;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.DialogCreditGems;
import com.cashgate.chobi.chobi.EditProfileActivity;
import com.cashgate.chobi.chobi.FollowersActivity;
import com.cashgate.chobi.chobi.LikedVideosFragment;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.chobi.MyVideosFragment;
import com.cashgate.chobi.chobi.SettingsActivity;
import com.cashgate.chobi.chobi.SingleImageActivity;
import com.cashgate.chobi.model.event.GetProfileEvent;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.api.CommonApi;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.cashgate.chobi.R;
import com.cashgate.chobi.addon.InterstitialAdUtils;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.StorageUtils;
import com.cashgate.chobi.helper.callback.OnOkClickListener;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

public class ProfileFragment extends Fragment {

    private static final String TAG = ProfileFragment.class.getSimpleName();

    private AppBarLayout appBarLayout;
    private LinearLayout contentLay;
    private ImageView btnBack;
    private ImageView btnSettings;
    private TextView txtTitle;
    private RoundedImageView profileImage;
    private GoldenTextview txtName;
    private ImageView genderImage;
    private GoldenTextview userBio;
    private ConstraintLayout profileMessageLay;
    private MaterialButton btnFollow;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ProgressBar progressBar;

    private Context mContext;
    private ApiInterface apiInterface;
    ProfileResponse profileResponse;
    DialogCreditGems alertDialog;
    private String userId = null;
    private boolean fromEdit = false;
    private String typeWay = "";
    private AppUtils appUtils;
    private String qrImagePath;
    private boolean isVideoDeleted = false;
    private Bitmap qrBitMap;
    private StorageUtils storageUtils;
    private int NUM_OF_TABS = 4;
    private HomePagerAdapter pagerAdapter;


    Bundle bun;
    ImageView img_crown_rank;

    public ProfileFragment() {
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        Log.e(TAG, "onCreate: "+"i am Prakash" );
        super.onCreate(savedInstanceState);
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_USER_ID)) {
            userId = getArguments().getString(Constants.TAG_USER_ID);
        }
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_EDIT)) {
            fromEdit = getArguments().getBoolean(Constants.TAG_EDIT, false);
        }
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_TYPE)) {
            typeWay = getArguments().getString(Constants.TAG_TYPE);
        }
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_following_profile, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        storageUtils = StorageUtils.getInstance(mContext);
        changesStatusBarColor(true);
        isVideoDeleted = false;
        bun = new Bundle();
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        findViews(view);
        initView();
        initViewPager();
    }

    LabeledCountTextView following_txt,followers_txt,likes_txt,postCounts;
    ImageButton btnInsta;
    private void findViews(View view) {
        appBarLayout = view.findViewById(R.id.appBarLay);
        contentLay = view.findViewById(R.id.contentLay);
        btnBack = view.findViewById(R.id.btnBack);
        btnSettings = view.findViewById(R.id.menu);
        txtTitle = view.findViewById(R.id.headerUserName);
        profileImage = view.findViewById(R.id.profileImage);
        txtName = view.findViewById(R.id.txtName);

        following_txt = view.findViewById(R.id.followings);
        followers_txt = view.findViewById(R.id.followers);
        likes_txt = view.findViewById(R.id.likes);
        postCounts = view.findViewById(R.id.postCount);

        userBio = view.findViewById(R.id.userBio);
        profileMessageLay = view.findViewById(R.id.profileMessageLay);
        btnFollow = view.findViewById(R.id.btnFollow);
        tabLayout = view.findViewById(R.id.tabLayout);
        viewPager = view.findViewById(R.id.viewPager);
        progressBar = view.findViewById(R.id.progressBar);
        img_crown_rank = view.findViewById(R.id.img_crown_rank);
        btnInsta = view.findViewById(R.id.btnInsta);
    }

    private void initView() {
        progressBar.setVisibility(GONE);
        btnSettings.setVisibility(View.VISIBLE);
//        editLay.setVisibility(View.VISIBLE);
        if(userId!=null&& userId.equals(GetSet.getUserId())){
            profileMessageLay.setVisibility(View.GONE);
        }else{
            profileMessageLay.setVisibility(View.VISIBLE);
        }

    /*    if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }*/
      /*  if (typeWay.equals("MyProfile")) {
//            editLay.setVisibility(View.VISIBLE);
            btnBack.setVisibility(View.VISIBLE);
            if (LocaleManager.isRTL()) {
                btnBack.setRotation(180);
            } else {
                btnBack.setRotation(0);
            }
        } else if (fromEdit) {
//            editLay.setVisibility(View.VISIBLE);
            btnBack.setVisibility(View.INVISIBLE);
        } else {
            btnBack.setVisibility(View.VISIBLE);
//            editLay.setVisibility(GONE);
        }
*/
        initClickListener();
    }

    private void initClickListener() {
        btnBack.setOnClickListener(v->getActivity().finish());
        profileImage.setOnClickListener(v->{
            App.preventMultipleClick(profileImage);
           /*     Intent intent = new Intent(getActivity(), ImageViewActivity.class);
                intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
                startActivityForResult(intent, Constants.INTENT_REQUEST_CODE);*/
            Intent singleImage = new Intent(getContext(), SingleImageActivity.class);
            singleImage.putExtra("image", String.valueOf(GetSet.getUserImage()));
            startActivity(singleImage);
            animateZoom(getActivity());
        });
      /*  newEditLay.setOnClickListener(v->{
            App.preventMultipleClick(newEditLay);
//                if (AdminData.isAdEnabled() && Constants.ADDON_INTERSTITIAL_AD) {
//                    loadInterstitialAd();
//                } else {
//                    Intent profileIntent = new Intent(getActivity(), EditProfileActivity.class);
//                    profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
//                    startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
//                    requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
//                }
            Intent profileIntent = new Intent(getActivity(), EditProfileActivity.class);
            profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
            startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
            requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);

        });

        editLay.setOnClickListener(v->{
            App.preventMultipleClick(newEditLay);
//                if (AdminData.isAdEnabled() && Constants.ADDON_INTERSTITIAL_AD) {
//                    loadInterstitialAd();
//                } else {
//                    Intent profileIntent = new Intent(getActivity(), EditProfileActivity.class);
//                    profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
//                    startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
//                    requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
//                }
            Intent profileIntent = new Intent(getActivity(), EditProfileActivity.class);
            profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
            startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
            requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);

        });

        btnRenewal.setOnClickListener(v->{
            App.preventMultipleClick(renewalLay);
            App.preventMultipleClick(subscribeLay);
            if (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                Intent primeIntent = new Intent(getActivity(), PrimeActivity.class);
                primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(primeIntent);
            }

        });
        renewalLay.setOnClickListener(v->{
            App.preventMultipleClick(renewalLay);
            App.preventMultipleClick(subscribeLay);
            if (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                Intent primeIntent = new Intent(getActivity(), PrimeActivity.class);
                primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(primeIntent);
            }

        });
        btnSubscribe.setOnClickListener(v->{
            App.preventMultipleClick(renewalLay);
            App.preventMultipleClick(subscribeLay);
            if (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                Intent primeIntent = new Intent(getActivity(), PrimeActivity.class);
                primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(primeIntent);
            }

        });
        subscribeLay.setOnClickListener(v->{
            App.preventMultipleClick(renewalLay);
            App.preventMultipleClick(subscribeLay);
            if (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                Intent primeIntent = new Intent(getActivity(), PrimeActivity.class);
                primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(primeIntent);
            }

        });*/
        btnSettings.setOnClickListener(v->{
            App.preventMultipleClick(btnSettings);
            Intent primeIntent = new Intent(getActivity(), SettingsActivity.class);
            primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(primeIntent);
            animateZoom(getContext());
        });

        following_txt.setOnClickListener(v->{
            App.preventMultipleClick(following_txt);
            Intent followersIntent = new Intent(getActivity(), FollowersActivity.class);
            followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS);
            followersIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId());
            startActivity(followersIntent);
        });

        followers_txt.setOnClickListener(v->{
            App.preventMultipleClick(followers_txt);
            Intent followingsIntent = new Intent(getActivity(), FollowersActivity.class);
            followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS);
            followingsIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId());
            startActivity(followingsIntent);
        });

       /* giftsLay.setOnClickListener(v->{
            App.preventMultipleClick(giftsLay);
            if (AdminData.is_wallet.equalsIgnoreCase("1")) {
                if (Double.parseDouble(Util.formatArToNumber(GetSet.getGiftEarnings())) == 0) {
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
                } else {
                    Intent giftIntent = new Intent(getActivity(), ConvertGiftActivity.class);
                    giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(giftIntent);
                }
            } else {
                Toast.makeText(mContext, R.string.wallet_service_under_maintenance, Toast.LENGTH_SHORT).show();
            }

        });*/

/*        coinsLay.setOnClickListener(v->{
            App.preventMultipleClick(coinsLay);
            Intent gemsIntent = new Intent(getActivity(), GemsStoreActivity.class);
            gemsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(gemsIntent);
        });*/

  /*      notification.setOnClickListener(v->{
            startActivity(new Intent(mContext, NotificationFragment.class));
        });
*/
        /*btnRenewal.setOnClickListener(this);
        followingsLay.setOnClickListener(this);
        gemsLay.setOnClickListener(this);
        videoCountLay.setOnClickListener(this);
        btnShare.setOnClickListener(this);*/

  /*      levelbtn.setOnClickListener(v->{
            startActivity(new Intent(getContext(), LevelMainActivity.class));
        });*/

        btnInsta.setOnClickListener(v->{
            if(profileResponse.getInsta_id()!=null) {
                openInstagramInBrowser(profileResponse.getInsta_id());
            } else {
                Toast.makeText(getActivity(), "Invalid Instagram URL", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void openInstagramInBrowser( String instagramUrl) {
        if (URLUtil.isValidUrl(instagramUrl) && instagramUrl.startsWith("https://www.instagram.com/")) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(instagramUrl));
            startActivity(intent);
        } else {
            Toast.makeText(getActivity(), "Invalid Instagram URL", Toast.LENGTH_SHORT).show();
        }
    }
    private void initViewPager() {
        if (pagerAdapter != null) {
            pagerAdapter.resetViewPager();
        }
        if (isAdded()) {
            pagerAdapter = new HomePagerAdapter(getActivity());
            viewPager.setAdapter(pagerAdapter);
            viewPager.setOffscreenPageLimit(1);
            viewPager.setCurrentItem(0);
            new TabLayoutMediator(tabLayout, viewPager,
                    new TabLayoutMediator.TabConfigurationStrategy() {
                        @Override
                        public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {

                        }
                    }).attach();
            tabLayout.removeAllTabs();
            View view1 = getLayoutInflater().inflate(R.layout.tab_item_profile, null);
            ImageView iv1 =  view1.findViewById(R.id.tab_icon);
            iv1.setImageResource(R.drawable.new_tab_category);
            tabLayout.addTab(tabLayout.newTab().setCustomView(iv1));

            View view3 = getLayoutInflater().inflate(R.layout.tab_item_profile, null);
            ImageView iv3 =  view3.findViewById(R.id.tab_icon);
            iv3.setImageResource(R.drawable.new_tab_bookmark);
            tabLayout.addTab(tabLayout.newTab().setCustomView(iv3));

            View view4 = getLayoutInflater().inflate(R.layout.tab_item_profile, null);
            ImageView iv4 =  view4.findViewById(R.id.tab_icon);
            iv4.setImageResource(R.drawable.new_tab_heart);
            tabLayout.addTab(tabLayout.newTab().setCustomView(iv4));

            if (userId != null && userId.equals(GetSet.getUserId())) {
                View view2 = getLayoutInflater().inflate(R.layout.tab_item_profile, null);
                ImageView iv2 =  view2.findViewById(R.id.tab_icon);
                iv2.setImageResource(R.drawable.new_tab_lock);
                tabLayout.addTab(tabLayout.newTab().setCustomView(iv2));
            }
            tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
                @Override
                public void onTabSelected(TabLayout.Tab tab) {

                }

                @Override
                public void onTabUnselected(TabLayout.Tab tab) {

                }

                @Override
                public void onTabReselected(TabLayout.Tab tab) {

                }
            });
        }
    }

    public class HomePagerAdapter extends FragmentStateAdapter {
        public HomePagerAdapter(FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            Log.e(TAG, "createFragment: "+position);
            switch (position) {
                case 0:
                default: {
                    return new MyVideosFragment(GetSet.getUserId(), getString(R.string.videos), Constants.TAG_OWN_PROFILE, "profile");
                }
                case 2: {
                    return new LikedVideosFragment(GetSet.getUserId(), getString(R.string.liked_videos), Constants.TAG_OWN_PROFILE);
                }
                case 1: {
                    return new FavVideoFragment(GetSet.getUserId());
                }
                case 3: {
                    return new PrivateVideoFragment(GetSet.getUserId(),"HomePagerAdapter");
                }

            }
        }

        @Override
        public int getItemCount() {
            if (userId != null && userId.equals(GetSet.getUserId())) NUM_OF_TABS = 4;
            else NUM_OF_TABS = 3;
            return NUM_OF_TABS;
        }

        public void resetViewPager() {

        }
    }

    private void loadInterstitialAd() {
        InterstitialAdUtils.loadInterstitialAd(getActivity(), Constants.TAG_PROFILE, new OnOkClickListener() {
            @Override
            public void onOkClicked(Object o, String type) {
                Intent profileIntent = new Intent(mContext, EditProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse);
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
                getActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
            }
        });
    }

    private void initProfile() {
        if (GetSet.getUserId() != null) {
            profileResponse = new ProfileResponse();
            profileResponse.setUserId(GetSet.getUserId());
            /*profileResponse.setLoginId(GetSet.getLoginId());*/
            profileResponse.setName(GetSet.getName());
            profileResponse.setUserName(GetSet.getUserName());
            profileResponse.setUserImage(GetSet.getUserImage());
            profileResponse.setDob(GetSet.getDob());
            profileResponse.setGender(GetSet.getGender());
            /*profileResponse.setAge(GetSet.getAge());*/
            profileResponse.setFollowings(Integer.valueOf(GetSet.getFollowingCount()));
            profileResponse.setFollowers(Integer.valueOf(GetSet.getFollowersCount()));
            /*profileResponse.setLocation(GetSet.getLocation());
            profileResponse.setLoginId(GetSet.getLoginId());*/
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
            profileResponse.setAge(Integer.valueOf(GetSet.getAge()));
            setProfile(profileResponse);
        }
    }

    private void getProfile() {
        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());

            Timber.d("getProfile: %s", new Gson().toJson(request));

            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    try{
                        if (response.isSuccessful()&&response.body() != null && response.body().getStatus() != null)
                            if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                                Timber.d("getProfile: %s", new Gson().toJson(response.body()));

                                ProfileResponse profile = response.body();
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
                                GetSet.setIdDocumentFilename(profile.getIdDocumentFilename());
                                GetSet.setIsProfileVerified(profile.isProfileVerified());
                                GetSet.setVerified_user(profile.getVerified_user());
                                GetSet.setLevel(profile.getLevel());
                                GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                                GetSet.setLast_gifted_date(profile.getLast_gifted_date());
                                GetSet.setIsPhoneVerified(profile.isPhoneVerified());
                                GetSet.setIsEmailVerified(profile.isEmailVerified());
                                GetSet.setIsPhotoVerified(profile.isPhotoVerified());
                                GetSet.setIsIDVerified(profile.isIDVerified());
                                GetSet.setPhoneNumber(profile.getPhoneNumber());
                                GetSet.setEmail(profile.getAcct_mailid());
                                GetSet.setInstaId(profile.getInsta_id());
                                GetSet.setFacebookId(profile.getFacebook_id());
                                GetSet.setCoinPurchaseCount(profile.getCoin_purchase_count());

                                GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                                GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                                GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));

                                GetSet.setAccount_no(profile.getAccount_no());
                                GetSet.setIban_no(profile.getIban_no());
                                GetSet.setBank_name(profile.getBank_name());
                                GetSet.setBinance_address(profile.getBinance_address());

                                 /*if(profile.getPrevious_crown_rank().equals("0")){
                                    img_crown_rank.setVisibility(View.INVISIBLE);
                                    if (profile.getLevel() >= 40){
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.level_40);
                                    }
                                }else*/

                                if (profile.getCurrent_crown_rank().equals("1")){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.gold);

                                }else if (profile.getCurrent_crown_rank().equals("2")){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.silver);

                                }else if (profile.getCurrent_crown_rank().equals("3")){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.bronze);
                                }
                                else if(profile.getPrevious_crown_rank().equals("1")){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.gold);
                                }else if(profile.getPrevious_crown_rank().equals("2")){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.silver);
                                }else if(profile.getPrevious_crown_rank().equals("3")){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.bronze);
                                }else if (profile.getLevel() >= 60){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.level_60);
                                }else if (profile.getLevel() >= 40){
                                    img_crown_rank.setVisibility(View.VISIBLE);
                                    img_crown_rank.setImageResource(R.drawable.level_40);
                                }else{
                                    // Convert 130dp to pixels
                                    int newSize = (int) TypedValue.applyDimension(
                                            TypedValue.COMPLEX_UNIT_DIP, 130f, getResources().getDisplayMetrics()
                                    );

// Update layout parameters
                                    ViewGroup.LayoutParams layoutParams = img_crown_rank.getLayoutParams();
                                    layoutParams.width = newSize;
                                    layoutParams.height = newSize;
                                    img_crown_rank.setLayoutParams(layoutParams);
                                    img_crown_rank.setVisibility(View.INVISIBLE);
                                    profileImage.setVisibility(View.VISIBLE);
                                }

                                Log.d(TAG, "onResponse_1: "+AdminData.aws_pinpoint_status);
                                Log.d(TAG, "onResponse_2: "+GetSet.isHide_my_level());
                               /* if (AdminData.aws_pinpoint_status.equalsIgnoreCase("false")||GetSet.isHide_my_level()){
                                    levelbtn.setVisibility(View.GONE);
                                }else{
                                    levelbtn.setVisibility(View.VISIBLE);
                                }

                                if (profile.getVerified_user() != null &&
                                        profile.getVerified_user().equalsIgnoreCase("1")) {
                                    imgVerification.setVisibility(View.VISIBLE);
                                    imgVerification.setImageResource(R.drawable.ic_verified);
                                } else {
                                    imgVerification.setImageResource(R.drawable.ic_unverified);
                                }*//*
                        if (profile.isProfileVerified()){
                            imgVerification.setImageResource(R.drawable.ic_verified);
                        }else {
                            imgVerification.setImageResource(R.drawable.ic_unverified);
                        }*/
                                /*GetSet.setLocation(profile.getLocation());*/
                                GetSet.setFollowingCount(String.valueOf(profile.getFollowings()));
                                GetSet.setFollowersCount(String.valueOf(profile.getFollowers()));
                                GetSet.setGifts(profile.getAvailableGifts() != null ? Long.parseLong(String.valueOf(profile.getAvailableGifts())) : 0L);
                                GetSet.setGems(profile.getAvailableGems() != null ? Float.valueOf((profile.getAvailableGems())) : 0F);
                                GetSet.setVideos(profile.getVideosCount() != null ? Long.parseLong(String.valueOf(profile.getVideosCount())) : 0L);
                                /*GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0L);*/
                                GetSet.setPremiumMember(profile.getPremiumMember());
                                GetSet.setPremiumExpiry(profile.getPremiumExpiryDate());
                                /*GetSet.setPrivacyAge(profile.getPrivacyAge());*/
                                GetSet.setPrivacyContactMe(String.valueOf(profile.getUserCanMessage()));
                                /*GetSet.setShowNotification(profile.getShowNotification());*/
                                GetSet.setFollowNotification(String.valueOf(profile.getFollowNotification()));
                                GetSet.setChatNotification(String.valueOf(profile.getChatNotification()));
                                GetSet.setGiftEarnings(String.format("%.0f", profile.getGiftEarnings()));
                                GetSet.setAvailableGems(String.valueOf(profile.getAvailableGems()));
                                GetSet.setReferalLink(profile.getReferalLink());
                                GetSet.setCreatedAt(profile.getCreatedAt());
                                GetSet.setBio(profile.getBio());

                                GetSet.setBioLink(profile.getBioLink());
                                GetSet.setSnapchatId(profile.getSnapchatLink());
                                GetSet.setLikes(profile.getLikes());
                                GetSet.setCurrencySymbol(profile.getMoneyCurrencySymbol());

                                GetSet.setAge(String.valueOf(profile.getAge()));
                                GetSet.setPostCommand(profile.getCommentPrivacy());
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                                GetSet.setSendMessage(profile.getMessagePrivacy());

                                GetSet.setDebitedAmountFor24Hour(profile.getDebited_amount_for_24hr());
                                GetSet.setMaximumWithDrawlAmountFor24Hour(profile.getMaximum_withdraw_amount_per_24hr());

                                // Gift to money
                                GetSet.setPaypal_id(profile.getPaypalId());
                                SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id());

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
                                SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink());
                                SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt());
                                SharedPref.putString(SharedPref.INTEREST_LIST, profile.getInterestList());

                                SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());
                                SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());


                                if (profile.getVideosCount() != null && Long.parseLong(String.valueOf(profile.getVideosCount())) > 0) {
                                    isVideoDeleted = false;
                                }
                                setProfile(profile);
                            }
                            else if (response.body().getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast(getString(R.string.Account_block));
                                GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(mContext).clearDB();
                                Intent logout = new Intent(mContext, LoginActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(logout);
                            } else {
                                initProfile();
                            }
                    }catch (NullPointerException e){
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }

                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    Log.e(TAG, "getProfile: " + t.getMessage());
                    call.cancel();
                    initProfile();
                }
            });
        }
    }

    private void setProfile(ProfileResponse profile) {
        if (profile != null && getActivity() != null && mContext != null) {
            Timber.tag(TAG).d("setProfile: %s", profile.getName());
            txtTitle.setText(profile.getName());
            Glide.with(mContext)
                    .load(profile.getUserImage())
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image)
                    .into(profileImage);

            if (TextUtils.isEmpty(profile.getBio())) {
                userBio.setVisibility(View.GONE);
            }else {
                userBio.setGradientText(profile.getBio(),profile.getLevel(),false);
                userBio.setVisibility(View.VISIBLE);
            }

            if (TextUtils.isEmpty(profile.getInsta_id())) {
                btnInsta.setVisibility(View.GONE);
            }else {
               btnInsta.setVisibility(View.VISIBLE);
            }

//            txtUserName.setGradientText(profile.getUserName() , profile.getLevel() , true );
            txtName.setGradientText(profile.getName() , profile.getLevel() , true );
            if(profile.getVerified_user().equals("1") ){
                txtName.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0);
            }else{
                txtName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
            }
            followers_txt.isGoldenText(String.valueOf(profile.getFollowers() != null ? profile.getFollowers() : 0) ,getString(R.string.followers) , profile.getLevel() , true );
            following_txt.isGoldenText(String.valueOf(profile.getFollowings() != null ? profile.getFollowings() : 0) , getString(R.string.followings) ,profile.getLevel() , true );
            likes_txt.isGoldenText(String.valueOf(profile.getLikes() != null ? profile.getLikes() : 0) ,getString(R.string.likes) , profile.getLevel() , true );
            postCounts.isGoldenText(String.valueOf(profile.getVideosCount() != null ? profile.getVideosCount() : 0),getString(R.string.posts),profile.getLevel(),true);


            // txtName.setText(profile.getName());
            //  txtUserName.setText(profile.getUserName());
            // txtFollowersCount.setText(String.valueOf(profile.getFollowers() != null ? profile.getFollowers() : 0));
            // txtFollowingsCount.setText(String.valueOf(profile.getFollowings() != null ? profile.getFollowings() : 0));
            // txtHeartCount.setText(String.valueOf(profile.getLikes() != null ? profile.getLikes() : 0));
           /* genderImage.setImageResource(profile.getGender().equals(Constants.TAG_MALE) ?
                    R.drawable.men : R.drawable.women);*/


            // txtGemsCount.setText(String.valueOf((profile.getAvailableGems() != null ? profile.getAvailableGems() : 0)));
//            txtGemsCount.setText(fmtFloat(profile.getAvailableGems()));
//            txtGiftsCount.setText(String.valueOf((profile.getAvailableGifts() != null ? profile.getAvailableGifts() : 0)));

//           setPrimeView(profile);
//            editLay.setVisibility(View.VISIBLE);

        }
    }


    public static void animateZoom(Context context) {
        ((Activity) context).
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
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
        CommonApi.getAppDefaultData(getActivity());
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfileUpdated(GetProfileEvent profileEvent) {
        Timber.d("onProfileUpdated: uptadted");
        setProfile(profileEvent.getProfileResponse());
    }

    /*@Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        App.makeToast(TAG + ":" + hidden);
    }*/

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == Constants.INTENT_REQUEST_CODE) {
            if (mContext != null) {
                /*Glide.with(context)
                        .load(  GetSet.getUserImage())
                        .apply(App.getProfileImageRequest())
                        .into(profileImage);*/

                Glide.with(mContext)
                        .load(GetSet.getUserImage())
                        .error(R.drawable.default_profile_image)
                        .placeholder(R.drawable.default_profile_image)
                        // .apply(App.getProfileImageRequest())
                        .into(profileImage);
            }
        } else if (resultCode == RESULT_OK && requestCode == Constants.PROFILE_REQUEST_CODE) {
            if (mContext != null) {
                assert data != null;
                profileResponse = (ProfileResponse) data.getSerializableExtra(Constants.TAG_PROFILE_DATA);
                setProfile(profileResponse);
            }
        } /*else if (resultCode == RESULT_OK && requestCode == StreamConstants.DELETE_REQUEST_CODE) {
            isVideoDeleted = data.getBooleanExtra(Constants.IS_VIDEO_DELETED, false);
        }*/
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        this.mContext = context;
    }

    public void updateProfile() {
        getProfile();
    }

    public void changesStatusBarColor(boolean bool){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getActivity().getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            int tint = R.color.colorBlack;
            if(bool){
                tint = R.color.surface_color;
            }
            window.setStatusBarColor(ContextCompat.getColor(getActivity(), tint)); // Set status bar color to 181A20
            // Remove the SYSTEM_UI_FLAG_LIGHT_STATUS_BAR flag to use light icons
            int flags = window.getDecorView().getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; // Clear the flag for light status bar icons
            window.getDecorView().setSystemUiVisibility(flags);

        }


    }
}

