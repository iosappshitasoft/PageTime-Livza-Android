package com.cashgate.chobi.chobi.home;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.cashgate.chobi.LabeledCountTextView;
import com.cashgate.chobi.Zego.GoldenTextview;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.ChatActivity;
import com.cashgate.chobi.chobi.FollowersActivity;
import com.cashgate.chobi.chobi.LikedVideosFragment;
import com.cashgate.chobi.chobi.MyVideosFragment;
import com.cashgate.chobi.chobi.PrimeActivity;
import com.cashgate.chobi.chobi.SettingsActivity;
import com.cashgate.chobi.chobi.SingleImageActivity;
import com.cashgate.chobi.chobi.profile.FavVideoFragment;
import com.cashgate.chobi.chobi.profile.PrivateVideoFragment;
import com.cashgate.chobi.chobi.profile.UserReportAdapter;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.api.ApiCallback;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.cashgate.chobi.utils.api.CommonApi;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.chobi.home.eventbus.FollowingFollowFollowing;
import com.cashgate.chobi.chobi.home.eventbus.ForYouFollowFollowing;
import com.cashgate.chobi.chobi.home.eventbus.OtherProfileToFollowingProfile;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.callback.ProfileImageClickListener;
import com.cashgate.chobi.model.FollowRequest;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.ReportResponse;
import com.makeramen.roundedimageview.RoundedImageView;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;


/*public class FollowingProfileFragment extends BaseFragment {*/
public class FollowingProfileFragment extends Fragment implements ApiCallback {

    private static final String TAG = FollowingProfileFragment.class.getSimpleName();
    private Context mContext;
    ImageView img_crown_rank;
    private AppBarLayout appBarLayout;
    private LinearLayout contentLay;
    private ImageView btnBack;
    private ImageView btnSettings;
    private TextView txtTitle;
    private RoundedImageView profileImage;
    private GoldenTextview txtName;
    MaterialButton followText,messageLay;
    private GoldenTextview userBio;
    ImageButton btnInsta;
    private ConstraintLayout profileMessageLay;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ProgressBar progressBar;

    private ProfilePagerAdapter pagerAdapter;
    AppUtils appUtils;
    ProfileResponse profile;
    ProfileImageClickListener profileImageClickListener;
    private ApiInterface apiInterface;
    private String profileId = null;
    Call<ProfileResponse> call;
    boolean videoEnabled = false;
    private String from = null;
    private BottomSheetDialog menuDialog, reportDialog;
    private RecyclerView rvReports;
    private UserReportAdapter reportAdapter;

    private DBHelper dbHelper;
    private String blockStatus = Constants.TAG_FALSE;
    private String chatId;

    public FollowingProfileFragment() {
        // Required empty public constructor
    }

    public static FollowingProfileFragment newInstance(ProfileImageClickListener mprofileImageClickListener) {
        FollowingProfileFragment fragment = new FollowingProfileFragment();
        fragment.profileImageClickListener = mprofileImageClickListener;
        return fragment;
    }

    @Override
    public void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null && getArguments().containsKey(Constants.TAG_FROM)) {
            from = getArguments().getString(Constants.TAG_FROM);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        ViewGroup view = (ViewGroup) inflater.inflate(
                R.layout.fragment_following_profile, container, false);
        apiInterface = ApiClient.INSTANCE.getClient(requireActivity()).create(ApiInterface.class);
        appUtils = new AppUtils(getActivity());
        dbHelper = DBHelper.getInstance(getActivity());
        changesStatusBarColor(true);
        findViews(view);


        return view;
    }

    LabeledCountTextView following,followers,likes,postCounts;
    private void findViews(ViewGroup view) {
        appBarLayout = view.findViewById(R.id.appBarLay);
        contentLay = view.findViewById(R.id.contentLay);
        btnBack = view.findViewById(R.id.btnBack);
        btnSettings = view.findViewById(R.id.menu);
        txtTitle = view.findViewById(R.id.headerUserName);
        profileImage = view.findViewById(R.id.profileImage);
        followText=view.findViewById(R.id.btnFollow);
        txtName = view.findViewById(R.id.txtName);
        userBio = view.findViewById(R.id.userBio);
        profileMessageLay = view.findViewById(R.id.profileMessageLay);
        tabLayout = view.findViewById(R.id.tabLayout);
        viewPager = view.findViewById(R.id.viewPager);
        progressBar = view.findViewById(R.id.progressBar);
        img_crown_rank = view.findViewById(R.id.img_crown_rank);
        followers = view.findViewById(R.id.followers);
        following = view.findViewById(R.id.followings);
        postCounts = view.findViewById(R.id.postCount);
        likes = view.findViewById(R.id.likes);
        messageLay = view.findViewById(R.id.btnMessage);
        btnInsta = view.findViewById(R.id.btnInsta);

        if(profileId!=null&& profileId.equals(GetSet.getUserId())){
            profileMessageLay.setVisibility(View.GONE);
        }else{
            profileMessageLay.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView();
    }

    private void initView() {
        contentLay.setVisibility(View.GONE);
//        appBarLayout.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
       /* if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }*/

        btnSettings.setVisibility(View.VISIBLE);

        followers.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                Intent followersIntent = new Intent(getContext(), FollowersActivity.class);
                followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS);
                followersIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                followersIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                followersIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(followersIntent);
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        following.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                Intent followingsIntent = new Intent(getContext(), FollowersActivity.class);
                followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS);
                followingsIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                followingsIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                followingsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(followingsIntent);
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        profileImage.setOnClickListener(v -> {
            App.preventMultipleClick(profileImage);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                Intent intent = new Intent(getContext(), SingleImageActivity.class);
                intent.putExtra("image", String.valueOf(profile.getUserImage()));
                startActivity(intent);
                animateZoom(getActivity());
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        followText.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                followUnfollowUser(profile.getUserId());
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        btnBack.setOnClickListener(v -> {
            profileImageClickListener.onUserClicked(false, null);
        });

        messageLay.setOnClickListener(v -> {
            App.preventMultipleClick(messageLay);
//            ToastUtil.show(getActivity(),"This feature is under maintenance");
            if (!TextUtils.isEmpty(profileId)) {  //todo message
                if (blockStatus.equals(Constants.TAG_FALSE)) {
                    messageCheck();
                } else {
                    App.makeToast(mContext.getString(R.string.unblock_description));
                }
            }
          /*  Intent chatIntent = new Intent(getContext(), ChatActivity.class);
            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage());
            chatIntent.putExtra(Constants.TAG_BLOCKED_BY_ME, profile.getBlockedByMe());
            startActivity(chatIntent);*/
        });
/*
        giftsLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(giftsLay);
                if (AdminData.is_wallet.equalsIgnoreCase("1")) {
                    if (GetSet.getGifts() == 0) {
                        DialogCreditGems alertDialog = new DialogCreditGems();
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
                }else{
                    Toast.makeText(mContext, R.string.wallet_service_under_maintenance, Toast.LENGTH_SHORT).show();
                }
            }
        });

        coinsLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(coinsLay);
                Intent gemsIntent = new Intent(getActivity(), GemsStoreActivity.class);
                gemsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(gemsIntent);
            }
        });*/
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(btnSettings);
                if (profileId!=null){
                    if (profileId.equals(GetSet.getUserId())) {
                        Intent primeIntent = new Intent(getActivity(), SettingsActivity.class);
                        primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        startActivity(primeIntent);
                    } else {
                        if (menuDialog != null && !menuDialog.isShowing()) {
                            TextView txtReport = menuDialog.findViewById(R.id.txtReport);
                            TextView txtBlock = menuDialog.findViewById(R.id.txtBlock);

                            if (blockStatus.equals(Constants.TAG_FALSE))
                                txtBlock.setText(getString(R.string.block));
                            else txtBlock.setText(getString(R.string.unblock));


                            if (profile.getReport() == null) {
                            } else if (profile.getReport())
                                txtReport.setText(getString(R.string.unreported));
                            else txtReport.setText(getString(R.string.report_user));

                            menuDialog.show();
                        }
                    }
                }
            }
        });


        btnInsta.setOnClickListener(v->{
            if(profile.getInsta_id()!=null) {
                openInstagramInBrowser(profile.getInsta_id());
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
            Toast.makeText(getContext(), "Invalid Instagram URL", Toast.LENGTH_SHORT).show();
        }
    }
    // Came Data From OthersProfileActivity
    @Subscribe(priority = 1)
    public void onMessageEvent(OtherProfileToFollowingProfile event) {
        if (profileId != null && profileId.equals(event.id))
            getUserProfile(event.id, "");
    }

    private void initViewPager() {
        if (pagerAdapter != null) {
            pagerAdapter.resetViewPager();
        }
        if (isAdded()) {
            pagerAdapter = new ProfilePagerAdapter(getActivity());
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


            if (profileId != null && profileId.equals(GetSet.getUserId())) {

                View view3 = getLayoutInflater().inflate(R.layout.tab_item_profile, null);
                ImageView iv3 =  view3.findViewById(R.id.tab_icon);
                iv3.setImageResource(R.drawable.new_tab_bookmark);
                tabLayout.addTab(tabLayout.newTab().setCustomView(iv3));

                View view4 = getLayoutInflater().inflate(R.layout.tab_item_profile, null);
                ImageView iv4 =  view4.findViewById(R.id.tab_icon);
                iv4.setImageResource(R.drawable.new_tab_heart);
                tabLayout.addTab(tabLayout.newTab().setCustomView(iv4));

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

    private void getUserProfile(String profileUserId, String getProfileImage) {
        if (NetworkReceiver.isConnected()) {
            if (call != null) call.cancel();
            blockStatus = Constants.TAG_FALSE;
            if (GetSet.getUserId() != null) {
                contentLay.setVisibility(View.GONE);
                appBarLayout.setVisibility(View.GONE);
                profileMessageLay.setVisibility(View.GONE);
                progressBar.setVisibility(View.VISIBLE);
                Glide.with(this)
                        .load(getProfileImage)
                        .placeholder(R.drawable.default_profile_image)
                        .into(profileImage);

                userBio.setText("");
                txtName.setText("");

                ProfileRequest request = new ProfileRequest();
                request.setUserId(GetSet.getUserId());
                request.setProfileId(profileUserId);
                call = apiInterface.getProfile(request);
                call.enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {

                        try{
                            if (response.isSuccessful()) {
//                            Timber.d("getUserProfile: %s", new Gson().toJson(response.body()));
                                if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                    profile = response.body();
                                    if (!GetSet.getUserId().equals(profile.getUserId())) {
                                        blockStatus = profile.getBlockedByMe();
                                        chatId = GetSet.getUserId() + profileId;
                                    }
                                    initReportDialog();
                                    setProfileView(profile);
                                }
                            }

                        }catch(NullPointerException e){
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                        Timber.e("getUserProfile: %s", t.getMessage());
                    }
                });
            }
        } else {
//            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    private void setProfileView(final ProfileResponse profile) {
        Timber.tag(TAG).d("setProfileView: %s", new Gson().toJson(profile));
        if (getActivity() != null) {
            getActivity().runOnUiThread(new Runnable() {
                public void run() {
                    initViewPager();
                    contentLay.setVisibility(View.VISIBLE);
                    appBarLayout.setVisibility(View.VISIBLE);
                    progressBar.setVisibility(View.GONE);

                    if (profile.getUserId().equals(GetSet.getUserId())) {
                        tabLayout.setVisibility(View.VISIBLE);

                    } else {
                        tabLayout.setVisibility(View.GONE);
                        setFollowStatus(profile.getFollow());
                        profileMessageLay.setVisibility(View.VISIBLE);
                    }


                    if(profile.getPrevious_crown_rank().equals("0")){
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
                    }else if(profile.getPrevious_crown_rank().equals("1")){
                        img_crown_rank.setVisibility(View.VISIBLE);
                        img_crown_rank.setImageResource(R.drawable.gold);
                    }else if(profile.getPrevious_crown_rank().equals("2")){
                        img_crown_rank.setVisibility(View.VISIBLE);
                        img_crown_rank.setImageResource(R.drawable.silver);
                    }else if(profile.getPrevious_crown_rank().equals("3")){
                        img_crown_rank.setVisibility(View.VISIBLE);
                        img_crown_rank.setImageResource(R.drawable.bronze);
                    }

                    txtName.setText(profile.getName());
                    if (GetSet.getUserId().equals(profile.getUserId())) {
                        txtTitle.setText(mContext.getString(R.string.my_profile));
                    } else {
                        txtTitle.setText(profile.getName());
                    }

                    if (TextUtils.isEmpty(profile.getBio())) userBio.setVisibility(View.GONE);
                    else {
                        userBio.setGradientText(profile.getBio(),profile.getLevel(),false);
                        userBio.setVisibility(View.VISIBLE);
                    }


                    if (TextUtils.isEmpty(profile.getInsta_id())) {
                        btnInsta.setVisibility(View.GONE);
                    }else {
                        btnInsta.setVisibility(View.VISIBLE);
                    }

                    txtName.setGradientText(profile.getName() , profile.getLevel() , true );
                    followers.isGoldenText(String.valueOf(profile.getFollowers() != null ? profile.getFollowers() : 0) ,getString(R.string.followers) , profile.getLevel() , true );
                    following.isGoldenText(String.valueOf(profile.getFollowings() != null ? profile.getFollowings() : 0) , getString(R.string.followings) ,profile.getLevel() , true );
                    likes.isGoldenText(String.valueOf(profile.getLikes() != null ? profile.getLikes() : 0) ,getString(R.string.likes) , profile.getLevel() , true );
                    postCounts.isGoldenText(String.valueOf(profile.getVideosCount() != null ? profile.getVideosCount() : 0),getString(R.string.posts),profile.getLevel(),true);

                  /*  if (profile.getGender() != null) {
                        genderImage.setVisibility(View.VISIBLE);
                        genderImage.setImageDrawable(profile.getGender().equals(Constants.TAG_MALE) ?
                                mContext.getResources().getDrawable(R.drawable.men) : mContext.getResources().getDrawable(R.drawable.women));
                    } else {
                        genderImage.setVisibility(View.INVISIBLE);
                    }*/

                    if (followText != null) followText.setEnabled(true);
                    // Click event activated
                    profileImage.setEnabled(true);
                    messageLay.setEnabled(true);
                    following.setEnabled(true);
                    profileImage.setEnabled(true);
                    followers.setEnabled(true);
                    followText.setEnabled(true);
                    messageLay.setEnabled(true);

                    Glide.with(mContext.getApplicationContext())
                            .load(profile.getUserImage())
                            .error(R.drawable.default_profile_image)
                            .placeholder(R.drawable.default_profile_image)
                            /*.addListener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable @org.jetbrains.annotations.Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    Log.e(TAG, "Profile Image: onLoadFailed: " + e.getMessage(), e);
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    return false;
                                }
                            })*/
                            .into(profileImage);
                }
            });
        }
    }

    private void setFollowStatus(String follow) {
        if (follow.equals(Constants.TAG_FALSE)) {
            followText.setText(this.getText(R.string.follow));
            // followLay.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_secondary_outline));
            // btnFollow.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.added));
        } else {
            followText.setText(this.getText(R.string.unfollow));
            // followLay.setBackground(ContextCompat.getDrawable(mContext, R.drawable.follow_round_corner));
            // btnFollow.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.add_friend));
        }
    }


    private void initReportDialog() {
        if (getActivity() != null) {
            if (menuDialog != null) {
                menuDialog = null;
            }
            View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_profile, null);
            menuDialog = new BottomSheetDialog(getActivity(), R.style.SimpleBottomDialog); // Style here
            menuDialog.setContentView(sheetView);
            BottomSheetBehavior<View> mBehavior = BottomSheetBehavior.from((View) sheetView.getParent());
            int maxHeight = (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
            mBehavior.setPeekHeight(maxHeight);
            sheetView.requestLayout();
            menuDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface dialogInterface) {
                    BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                    View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                    BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                    BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                    BottomSheetBehavior.from(bottomSheet).setHideable(true);
                }
            });

            menuDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {
                    BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                    View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                    BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                    BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                    BottomSheetBehavior.from(bottomSheet).setHideable(true);
                }
            });
            TextView txtBlock = sheetView.findViewById(R.id.txtBlock);
            TextView txtReport = sheetView.findViewById(R.id.txtReport);

            if (profile.getReport() == null) {
            } else if (profile.getReport())
                txtReport.setText(getString(R.string.unreported));
            else txtReport.setText(getString(R.string.report_user));

            if (blockStatus.equals(Constants.TAG_FALSE))
                txtBlock.setText(getString(R.string.block));
            else txtBlock.setText(getString(R.string.unblock));

            txtBlock.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    JSONObject json = new JSONObject();
                    try {
                        json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
                        json.put(Constants.TAG_RECEIVER_ID, profileId);
                        json.put(Constants.TAG_BLOCKED, true);
                        Timber.i("blockUser: " + json);
                        AppWebSocket.getInstance(mContext).send(json.toString());
                        blockUnBlockUser(profileId);
                        if (dbHelper.isChatIdExists(chatId)) {
                            dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_TRUE);
                            dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                            dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                        } else {
                            dbHelper.insertBlockStatus(chatId, profileId, profile.getUserName(), profile.getUserImage(), Constants.TAG_TRUE);
                            if (dbHelper.isChatIdExists(chatId)) {
                                dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                                dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                            }
                        }
                        EventBus.getDefault().postSticky(profileId);

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }
            });
            txtReport.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    App.preventMultipleClick(view);
                    if (txtReport.getText().toString().equals(getString(R.string.unreported)))
                        reportUser(profileId, "");
                    else openReportDialog();
                }
            });
        }
    }

    private void blockUnBlockUser(String partnerId) {
        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> requestMap = new HashMap<>();
            requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
            requestMap.put(Constants.TAG_BLOCK_USER_ID, partnerId);
            if (LocaleManager.isRTL()) {
                requestMap.put(Constants.TAG_LANGUAGE_CODE, "ar");
            }else{
                requestMap.put(Constants.TAG_LANGUAGE_CODE, "en");
            }
            Call<HashMap<String, String>> call = apiInterface.blockUser(requestMap);
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        menuDialog.dismiss();
                        HashMap<String, String> responseMap = response.body();
                        if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            if (blockStatus.equals(Constants.TAG_FALSE))
                                blockStatus = Constants.TAG_TRUE;
                            else blockStatus = Constants.TAG_FALSE;
//                            Log.i(TAG, "onResponse: " + responseMap);
//                            App.makeToast(responseMap.get(Constants.TAG_MESSAGE));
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

    private void openReportDialog() {
        if (getActivity() != null) {
            View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_user_report, null);
            reportDialog = new BottomSheetDialog(getActivity(), R.style.Bottom_ReportDialog); // Style here
            reportDialog.setContentView(sheetView);
            BottomSheetBehavior mBehavior = BottomSheetBehavior.from((View) sheetView.getParent());
            int maxHeight = (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
            mBehavior.setPeekHeight(maxHeight);
            sheetView.requestLayout();
            rvReports = sheetView.findViewById(R.id.reportView);
            reportDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {

                }
            });

            loadReports();
        }
    }

    private void loadReports() {
        reportAdapter = new UserReportAdapter(mContext, AdminData.userReportList, profileId, this);
        rvReports.setLayoutManager(new LinearLayoutManager(mContext));
        rvReports.setAdapter(reportAdapter);
        reportAdapter.notifyDataSetChanged();
        reportDialog.show();
    }

    @Override
    public void onResponse(Object apiResponse) {
        if (menuDialog != null && menuDialog.isShowing())
            menuDialog.cancel();
        if (reportDialog != null && reportDialog.isShowing())
            reportDialog.dismiss();
        Response<ReportResponse> response = (Response<ReportResponse>) apiResponse;
        if (response.isSuccessful()) {
            ReportResponse responseMap = response.body();
            if (responseMap.getStatus().equals(Constants.TAG_TRUE)) {
                profile.setReport(!profile.getReport());
                Toast.makeText(mContext, getString(R.string.success_unreport), Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onFailure(Throwable t) {
        if (menuDialog != null && menuDialog.isShowing())
            menuDialog.cancel();
    }

    private void reportUser(String partnerId, String title) {
        if (NetworkReceiver.isConnected()) {
            CommonApi.reportUser(requireActivity(),partnerId, title, new ApiCallback() {
                @Override
                public void onResponse(Object apiResponse) {
                    if (menuDialog != null && menuDialog.isShowing())
                        menuDialog.cancel();
                    Response<ReportResponse> response = (Response<ReportResponse>) apiResponse;
                    if (response.isSuccessful()) {
                        ReportResponse responseMap = response.body();
                        if (responseMap.getStatus().equals(Constants.TAG_TRUE)) {
                            profile.setReport(!profile.getReport());
                            Toast.makeText(mContext, R.string.success_report, Toast.LENGTH_LONG).show();

                        }
                    }

                }

                @Override
                public void onFailure(Throwable t) {
                    t.printStackTrace();
                }
            });
        }
    }

    private void messageCheck() {
        if (NetworkReceiver.isConnected()) {

            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_PROFILE_ID, profileId);
            Timber.i("messageCheck: params=> %s", new Gson().toJson(map));

            Call<Map<String, String>> call = apiInterface.messagecheck(map);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        if (response.body().get("status").equals("true")) {
                            Intent chatIntent = new Intent(getContext(), ChatActivity.class);
                            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage());
                            chatIntent.putExtra(Constants.TAG_BLOCKED_BY_ME, profile.getBlockedByMe());

                            startActivity(chatIntent);
                        } else {
                            App.dialog(mContext, "", mContext.getResources().getString(R.string.user_alert_message), mContext.getResources().getColor(R.color.colorBlack));
                        }
                    }

                }

                @Override
                public void onFailure
                        (@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        } else {
            Toasty.error(mContext, mContext.getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }

    }

    public static void animateZoom(Context context) {
        ((Activity) context).
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }

    private void followUnfollowUser(String publisherId) {

        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(publisherId);
            followRequest.setFollowerId(GetSet.getUserId());
            if (profile.getFollow().equals(Constants.TAG_FALSE))
                followRequest.setType(Constants.TAG_FOLLOW_USER);
            else
                followRequest.setType(Constants.TAG_UNFOLLOW_USER);

            Call<Map<String, String>> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<java.util.Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {


                    try{                    if (response.isSuccessful()) {
                        Map<String, String> followResponse = response.body();
                        if (followResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                                Timber.d("onResponse: %s=> ", App.getGsonPrettyInstance().toJson(followResponse));
                            followers.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_in));
                            int getCount = Integer.parseInt(followers.getNumberTextValue().toString().replace("-", "0"));

                            if (followResponse.get(Constants.TAG_MESSAGE).equals("Followed successfully")) {
                                followers.setNumber(String.valueOf(getCount + 1));
                                profile.setFollow(Constants.TAG_TRUE);
                            } else if (followResponse.get(Constants.TAG_MESSAGE).equals("Unfollowed successfully")) {
                                followers.setNumber(String.valueOf(getCount - 1));
                                profile.setFollow(Constants.TAG_FALSE);
                            }

                            if (profile.getFollow().equals(Constants.TAG_FOLLOW_USER)) {
                                EventBus.getDefault().post(new ForYouFollowFollowing(false, publisherId));
                                EventBus.getDefault().post(new FollowingFollowFollowing(false, publisherId));

                            } else {
                                EventBus.getDefault().post(new ForYouFollowFollowing(true, publisherId));
                                EventBus.getDefault().post(new FollowingFollowFollowing(true, publisherId));
                            }
                            setFollowStatus(profile.getFollow());

                            followers.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.anim_zoom_out));
                        }

                    }


                    }catch(NullPointerException e){
                        e.printStackTrace();
                    }
                }

                @Override
                public void onFailure(@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void goToPrime() {
        Intent prime = new Intent(getActivity(), PrimeActivity.class);
        prime.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        startActivity(prime);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        mContext = context;
    }

    public void refreshProfile(FollowingProfileUpdate profileUpdate) {
        Timber.tag(TAG).d("refreshProfile: %s", profileUpdate.id);
        if (profileUpdate != null && getActivity() != null) {
            profileId = profileUpdate.id;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Timber.d("onResume: %s", profileId);
        if (!TextUtils.isEmpty(profileId)) {
            getUserProfile(profileId, "");
        }
    }

    @Override
    public void onPause() {
        if (call != null) call.cancel();
        super.onPause();
    }

    @Override
    public void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    public class ProfilePagerAdapter extends FragmentStateAdapter {
        int NUM_OF_TABS = 4;

        public ProfilePagerAdapter(FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                default: {
                    return new MyVideosFragment(profileId, getString(R.string.videos), Constants.TAG_OTHER_PROFILE , blockStatus);
                }
                case 2: {
                    return new LikedVideosFragment(GetSet.getUserId(), getString(R.string.liked_videos), Constants.TAG_OWN_PROFILE);
                }
                case 1: {
                    return new FavVideoFragment(GetSet.getUserId());
                }
                case 3: {
                    return new PrivateVideoFragment(GetSet.getUserId(),"ProfilePagerAdapter");
                }
            }
        }

        @Override
        public int getItemCount() {
            if (profileId != null && profileId.equals(GetSet.getUserId())) NUM_OF_TABS = 4;
            else NUM_OF_TABS = 1;
            return NUM_OF_TABS;
        }

        public void resetViewPager() {

        }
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