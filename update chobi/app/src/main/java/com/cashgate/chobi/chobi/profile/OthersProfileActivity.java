package com.cashgate.chobi.chobi.profile;

import static android.view.View.INVISIBLE;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.webkit.URLUtil;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.LabeledCountTextView;
import com.cashgate.chobi.Zego.GoldenTextview;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.BaseFragmentActivity;
import com.cashgate.chobi.chobi.ChatActivity;
import com.cashgate.chobi.chobi.FollowersActivity;
import com.cashgate.chobi.chobi.LikedVideosFragment;
import com.cashgate.chobi.chobi.LoginActivity;
import com.cashgate.chobi.chobi.MyVideosFragment;
import com.cashgate.chobi.chobi.SettingsActivity;
import com.cashgate.chobi.chobi.SingleImageActivity;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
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
import com.cashgate.chobi.chobi.home.eventbus.OtherProfileToForYouProfile;
import com.cashgate.chobi.chobi.home.eventbus.OtherProfileUpdate;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.FollowRequest;
import com.cashgate.chobi.model.ColorData;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.ReportResponse;
import com.makeramen.roundedimageview.RoundedImageView;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;


public class OthersProfileActivity extends BaseFragmentActivity implements  ApiCallback {

    private static final String TAG = "OthersProfileActivity";
    private Context mContext;
    private AppBarLayout appBarLayout;
    private LinearLayout contentLay  , full_screen;
    private ImageView btnBack;
    private ImageView btnSettings;
    private TextView txtTitle;
    private RoundedImageView profileImage;

    private GoldenTextview txtName;
    private GoldenTextview userBio,userBioLink;
    ImageButton btnInsta,btnFB,btnSnapchat;
    private ConstraintLayout profileMessageLay;
    private MaterialButton btnFollow,messageLay;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ProgressBar progressBar;

    ImageView img_crown_rank;
    ProgressDialog pdLoading;
    private ApiInterface apiInterface;
    private ProfileResponse profile;
    private String profileId = "", from = "", profileUserName = "" , delete_status ="" , activate_status="";
    public String chatId;
    private String blockStatus = Constants.TAG_FALSE;
    boolean videoEnabled = false;
    private HomePagerAdapter pagerAdapter;
    private int NUM_OF_TABS = 4;
    private BottomSheetDialog menuDialog, reportDialog;
    private RecyclerView reportsView;
    private UserReportAdapter reportAdapter;
    private DBHelper dbHelper;
    private boolean isProfileUpdated = false;

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(OtherProfileUpdate event) {
        Timber.d("onMessageEvent: %s", event.id);
        getProfile(event.id, "");
        if (btnFollow != null) btnFollow.setEnabled(false);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.fragment_following_profile);

        Log.e(TAG, "onCreate: "+"i am Prakash" );


        Window window = getWindow();
        WindowCompat.setDecorFitsSystemWindows(window, false);
        int customColor = ContextCompat.getColor(this, R.color.surface_color);
        window.setStatusBarColor(customColor);
        window.setNavigationBarColor(customColor);
        WindowInsetsControllerCompat insetsController =
                new WindowInsetsControllerCompat(window, window.getDecorView());
        insetsController.setAppearanceLightStatusBars(false);
        insetsController.setAppearanceLightNavigationBars(false);

        mContext = this;
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        from = getIntent().getStringExtra(Constants.TAG_FROM);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        profileId = getIntent().getStringExtra(Constants.TAG_USER_ID);
        profileUserName = getIntent().getStringExtra(Constants.TAG_USER_NAME) == null ? "" : getIntent().getStringExtra(Constants.TAG_USER_NAME);

        dbHelper = DBHelper.getInstance(this);
        chatId = GetSet.getUserId() + profileId;
        blockStatus = dbHelper.getBlockStatus(chatId);
        changesStatusBarColor(true);
        findViews();
        initView();
        if (getIntent().hasExtra(Constants.TAG_INTENT_DATA)) {
            String jsonData = getIntent().getStringExtra(Constants.TAG_INTENT_DATA);
            profile = new Gson().fromJson(jsonData, ProfileResponse.class);
            setProfileView(profile);
        }

        getProfile(profileId, profileUserName);

    }

    LabeledCountTextView following_txt,followers_txt,likes_txt,postCounts;
    TextView btnShare;
    private void findViews() {
        appBarLayout = findViewById(R.id.appBarLay);
        contentLay = findViewById(R.id.contentLay);
        btnBack = findViewById(R.id.btnBack);
        btnSettings = findViewById(R.id.menu);
        txtTitle = findViewById(R.id.headerUserName);
        profileImage = findViewById(R.id.profileImage);
        txtName = findViewById(R.id.txtName);
        userBio = findViewById(R.id.userBio);
        userBioLink = findViewById(R.id.bioLink);
        profileMessageLay = findViewById(R.id.profileMessageLay);
        btnFollow = findViewById(R.id.btnFollow);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        progressBar = findViewById(R.id.progressBar);
        full_screen = findViewById(R.id.full_screen);
        img_crown_rank = findViewById(R.id.img_crown_rank);
        following_txt = findViewById(R.id.followings);
        followers_txt = findViewById(R.id.followers);
        likes_txt = findViewById(R.id.likes);
        postCounts = findViewById(R.id.postCount);
        messageLay = findViewById(R.id.btnMessage);
        btnInsta = findViewById(R.id.btnInsta);
        btnFB = findViewById(R.id.btnFB);
        btnSnapchat = findViewById(R.id.btnSnapchat);
        btnShare = findViewById(R.id.btnShare);
        if(profileId!=null&& profileId.equals(GetSet.getUserId())){
            profileMessageLay.setVisibility(View.GONE);
        }else{
            profileMessageLay.setVisibility(View.VISIBLE);
        }
    }

    public void initView() {
   /*     SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.75f)
                .build();
        SlidrInterface slidrInterface = Slidr.attach(this, config);*///
        if (profileId !=null && GetSet.getUserId() !=null && profileId.equals(GetSet.getUserId())) {
            tabLayout.setVisibility(View.VISIBLE);
        } else {
            tabLayout.setVisibility(View.GONE);
        }
        // Waiting for API Data so the Views are disabled
        followers_txt.setEnabled(false);
        profileImage.setEnabled(false);
        following_txt.setEnabled(false);
        btnFollow.setEnabled(false);
        messageLay.setEnabled(false);

       /* if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }*/

        pdLoading = new ProgressDialog(OthersProfileActivity.this, R.style.CameraAlertDialog);
        pdLoading.setCancelable(false);

        btnBack.setVisibility(View.VISIBLE);
        btnSettings.setVisibility(View.VISIBLE);

        contentLay.setVisibility(View.GONE);
        appBarLayout.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);

        // Avoid restoring stale Fragment state for ViewPager2
        viewPager.setSaveEnabled(false);


        followers_txt.setOnClickListener(v->{
            App.preventMultipleClick(v);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                Intent followersIntent = new Intent(OthersProfileActivity.this, FollowersActivity.class);
                followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS);
                followersIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                followersIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                startActivity(followersIntent);
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        following_txt.setOnClickListener(v->{
            App.preventMultipleClick(v);
            Log.d(TAG, "onClick_blockStatus: "+blockStatus);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                Intent followingsIntent = new Intent(OthersProfileActivity.this, FollowersActivity.class);
                followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS);
                followingsIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                followingsIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                startActivity(followingsIntent);
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });
        btnFollow.setOnClickListener(v->{
            App.preventMultipleClick(btnFollow);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                followUnFollowUser();
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        btnBack.setOnClickListener(v->{
            App.preventMultipleClick(btnBack);
            onBackPressed();
        });
        btnSettings.setOnClickListener(v->{

            App.preventMultipleClick(btnSettings);
            if (profileId!=null){
                if (profileId.equals(GetSet.getUserId())) {
                    Intent primeIntent = new Intent(this, SettingsActivity.class);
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
        });

        messageLay.setOnClickListener(v->{
            App.preventMultipleClick(messageLay);
//            ToastUtil.show(this,"This feature is under maintenance");
            if (blockStatus.equals(Constants.TAG_FALSE)) {  //todo message
                messageCheck();
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        profileImage.setOnClickListener(v->{
            App.preventMultipleClick(profileImage);
            if (blockStatus.equals(Constants.TAG_FALSE)) {
                Intent singleImage = new Intent(OthersProfileActivity.this, SingleImageActivity.class);
                singleImage.putExtra("image", String.valueOf(profile.getUserImage()));
                startActivity(singleImage);
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
            } else {
                App.makeToast(mContext.getString(R.string.unblock_description));
            }
        });

        btnInsta.setOnClickListener(v->{
            if(profile.getInsta_id()!=null) {
                openInstagramInBrowser(profile.getInsta_id());
            } else {
                Toast.makeText(this, "Invalid Instagram URL", Toast.LENGTH_SHORT).show();
            }
        });

        btnFB.setOnClickListener(v->{
            if(profile.getFacebook_id()!=null) {
                openFacebookInBrowser(profile.getFacebook_id());
            } else {
                Toast.makeText(this, "Invalid Facebook URL", Toast.LENGTH_SHORT).show();
            }
        });
        btnSnapchat.setOnClickListener(v->{
            if(profile.getSnapchatLink()!=null) {
                openSnapchatInBrowser(profile.getSnapchatLink());
            } else {
                Toast.makeText(this, "Invalid Snapchat URL", Toast.LENGTH_SHORT).show();
            }
        });
        userBioLink.setOnClickListener(v->{
            if(profile.getBioLink()!=null) {
                openBioLinkInBrowser(profile.getBioLink());
            } else {
                Toast.makeText(this, "Invalid URL", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void openSnapchatInBrowser( String url) {

        String finalUrl = CommonFun.INSTANCE.validateAndFormatUrl(url);
        if (URLUtil.isValidUrl(finalUrl) &&( finalUrl.startsWith("https://www.snapchat.com")|| finalUrl.startsWith("https://snapchat.com"))) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
            startActivity(intent);
        } else {
            Toast.makeText(this, "Invalid Snapchat URL", Toast.LENGTH_SHORT).show();
        }
    }
    private void openInstagramInBrowser( String instagramUrl) {

        String finalUrl = CommonFun.INSTANCE.validateAndFormatUrl(instagramUrl);
        if (URLUtil.isValidUrl(finalUrl) && (finalUrl.startsWith("https://www.instagram.com")|| finalUrl.startsWith("https://instagram.com"))) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
            startActivity(intent);
        } else {
            Toast.makeText(this, "Invalid Instagram URL", Toast.LENGTH_SHORT).show();
        }
    }

 private void openFacebookInBrowser( String url) {

     String finalUrl = CommonFun.INSTANCE.validateAndFormatUrl(url);
        if (URLUtil.isValidUrl(finalUrl) && (finalUrl.startsWith("https://www.facebook.com")|| finalUrl.startsWith("https://facebook.com"))) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
            startActivity(intent);
        } else {
            Toast.makeText(this, "Invalid Facebook URL", Toast.LENGTH_SHORT).show();
        }
    }
 private void openBioLinkInBrowser( String url) {
     
        String finalUrl = CommonFun.INSTANCE.validateAndFormatUrl(url);
        if (URLUtil.isValidUrl(finalUrl) ) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
            startActivity(intent);
        } else {
            Toast.makeText(this, "Invalid URL", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        EventBus.getDefault().register(this);
    }

    @Override
    protected void onStop() {
        super.onStop();
        EventBus.getDefault().unregister(this);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(this, findViewById(R.id.parentLay), false);
        }
    }

    private void getProfile(String getUserId, String userName) {
        if (GetSet.getUserId() != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(getUserId);
            if (!userName.equals("")) request.setUser_name(userName);
            else request.setProfileId(getUserId);
            Timber.d("getProfile params: %s", App.getGsonPrettyInstance().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);

            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    try{
                        if (response.isSuccessful()) {
                            profile = response.body();
                            if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                                delete_status = profile.getDeleted_status();
                                activate_status = profile.getActivate_status();
                                Log.d(TAG, "onResponsedelete_status_other: "+delete_status);

                                if(!profile.getIs_crown_url().isEmpty()) {
                                    playGiftAnimation(profile.getIs_crown_url());
                                }else {
                                    if (profile.getCurrent_crown_rank().equals("1")) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.gold);

                                    } else if (profile.getCurrent_crown_rank().equals("2")) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.silver);
                                    } else if (profile.getCurrent_crown_rank().equals("3")) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.bronze);
                                    } else if (profile.getPrevious_crown_rank().equals("1")) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.gold);
                                    } else if (profile.getPrevious_crown_rank().equals("2")) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.silver);
                                    } else if (profile.getPrevious_crown_rank().equals("3")) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.bronze);
                                    } else if (profile.getLevel() >= 60) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.level_60);
                                    } else if (profile.getLevel() >= 40) {
                                        img_crown_rank.setVisibility(View.VISIBLE);
                                        img_crown_rank.setImageResource(R.drawable.level_40);
                                    } else {
                                        // Convert 130dp to pixels
                                        int newSize = (int) TypedValue.applyDimension(
                                                TypedValue.COMPLEX_UNIT_DIP, 130f, getResources().getDisplayMetrics()
                                        );
                                        ViewGroup.LayoutParams layoutParams = img_crown_rank.getLayoutParams();
                                        layoutParams.width = newSize;
                                        layoutParams.height = newSize;
                                        img_crown_rank.setLayoutParams(layoutParams);
                                        img_crown_rank.setVisibility(INVISIBLE);
                                        profileImage.setVisibility(View.VISIBLE);
                                    }
                                }


                                    if (delete_status.equals("1")) {
                                        full_screen.setVisibility(View.GONE);
                                        contentLay.setVisibility(View.GONE);
                                        opendeleteDialog();
                                    }
                                    if (activate_status.equals("false")) {
                                        full_screen.setVisibility(View.GONE);
                                        contentLay.setVisibility(View.GONE);
                                        opendeactivateDialog();
                                    }
                                    if (profileId == null) {
                                        profileId = profile.getUserId();
                                    } else if (profileId.equals(""))
                                        profileId = profile.getUserId();
                                    if (!GetSet.getUserId().equals(profile.getUserId())) {
                                        blockStatus = profile.getBlockedByMe();
                                        chatId = GetSet.getUserId() + profileId;
                                    }

                                    initViewPager();
                                    setProfileView(profile);
                                    contentLay.setVisibility(View.VISIBLE);
                                    appBarLayout.setVisibility(View.VISIBLE);
                                    progressBar.setVisibility(View.GONE);
                                    initReportDialog();

                            }else if (profile.getStatus().equals(Constants.TAG_ACCOUNT_BLOCKED)) {
                                App.makeToast(getString(R.string.Account_block));
                                GetSet.reset();
                                SharedPref.clearAll();
                                DBHelper.getInstance(OthersProfileActivity.this).clearDB();
                                Intent logout = new Intent(OthersProfileActivity.this, LoginActivity.class);
                                logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(logout);
                            }
                        }
                    }catch (NullPointerException e){
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }

                }

                @Override
                public void onFailure(@NotNull Call<ProfileResponse> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void playGiftAnimation(String isCrownUrl) {

        SVGAImageView svgaImage = findViewById(R.id.svgaImage);
        svgaImage.setVisibility(View.VISIBLE);
        SVGAParser parser = new SVGAParser(this);

        try {
            parser.decodeFromURL(
                    new URL(isCrownUrl),
                    new SVGAParser.ParseCompletion() {

                        @Override
                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                            SVGADrawable drawable = new SVGADrawable(videoItem);
                            svgaImage.setImageDrawable(drawable);
                            svgaImage.startAnimation();
                        }

                        @Override
                        public void onError() {
                            svgaImage.setVisibility(View.INVISIBLE);
                        }
                    },
                    null   // ✅ REQUIRED third argument
            );

        } catch (MalformedURLException e) {
            e.printStackTrace();
            svgaImage.setVisibility(View.INVISIBLE);
        }

    }



    private void opendeleteDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(OthersProfileActivity.this);
        builder.setMessage(getString(R.string.notification_del_acc));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                finish();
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

    private void opendeactivateDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(OthersProfileActivity.this);
        builder.setMessage(getString(R.string.deactive_admin));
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

    private void setProfileView(ProfileResponse profile) {

        Log.e(TAG, "setProfileView: :::::::::"+new Gson().toJson(profile.getVerified_user()));

        // When text_color has value: use that color only (no level 60/40 gradient).
        // When text_color empty: level 60/40 users get gradient, others get default.
        Integer textColorFromProfile = null;
        int txtPrimary = Color.WHITE;
        List<ColorData> colorList = CommonFun.INSTANCE.getColorList(OthersProfileActivity.this);
        try {
            String textColorStr = profile.getText_color();
            if (textColorStr != null && !textColorStr.trim().isEmpty()) {
                int textColorId = Integer.parseInt(textColorStr.trim());
                for (ColorData cd : colorList) {
                    if (cd.id == textColorId) {
                        textColorFromProfile = Color.parseColor(cd.colorHex);
                        txtPrimary = textColorFromProfile;
                        break;
                    }
                }
            }
        } catch (NumberFormatException ignored) {}

        txtTitle.setTextColor(txtPrimary);

        if(profile.getVerified_user().equals("1") ){
            txtName.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0);
        }else{
            txtName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }

        txtTitle.setText(profile.getName());
        if (GetSet.getUserId().equals(profile.getUserId())) {
//            txtTitle.setText(mContext.getString(R.string.my_profile));

          /*  newEditLay.setOnClickListener(v->{
                App.preventMultipleClick(newEditLay);
                Intent profileIntent = new Intent(OthersProfileActivity.this, EditProfileActivity.class);
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profile);
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE);
                overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
            });*/
        } else {
           /* addBioBtn.setVisibility(View.GONE);
            txtTitle.setText(profile.getName());
            newEditLay.setVisibility(View.GONE);*/
        }
        //  txtUserName.setText(profile.getUserName());
        //  txtHeartCount.setText(profile.getLikes() != null ? "" + profile.getLikes() : "" + 0);

//        txtUserName.setGradientText(profile.getUserName() , profile.getLevel() , true );
        txtName.setGradientText(profile.getName(), profile.getLevel(), true, textColorFromProfile);
        followers_txt.isGoldenText(String.valueOf(profile.getFollowers() != null ? profile.getFollowers() : 0), getString(R.string.followers), profile.getLevel(), true, textColorFromProfile);
        following_txt.isGoldenText(String.valueOf(profile.getFollowings() != null ? profile.getFollowings() : 0), getString(R.string.followings), profile.getLevel(), true, textColorFromProfile);
        likes_txt.isGoldenText(String.valueOf(profile.getLikes() != null ? profile.getLikes() : 0), getString(R.string.likes), profile.getLevel(), true, textColorFromProfile);
        postCounts.isGoldenText(String.valueOf(profile.getVideosCount() != null ? profile.getVideosCount() : 0), getString(R.string.posts), profile.getLevel(), true, textColorFromProfile);

        if (btnShare != null) {
            btnShare.setTextColor(txtPrimary);
            for (android.graphics.drawable.Drawable d : btnShare.getCompoundDrawables()) {
                if (d != null) d.setTint(txtPrimary);
            }
        }

      /*  if (LocaleManager.isRTL()) {
            LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            llp.setMargins(50, 0, 0, 0); // llp.setMargins(left, top, right, bottom);
            userBio.setLayoutParams(llp);
        }*/

        if (TextUtils.isEmpty(profile.getBio())) {
            userBio.setVisibility(View.GONE);
        }
        else {
            userBio.setGradientText(profile.getBio(), profile.getLevel(), false, textColorFromProfile);
            userBio.setVisibility(View.VISIBLE);
        }

        if (TextUtils.isEmpty(profile.getBioLink())) {
            userBioLink.setVisibility(View.GONE);
        } else {
            userBioLink.setGradientText(profile.getBioLink(), profile.getLevel(), false, textColorFromProfile);
            userBioLink.setVisibility(View.VISIBLE);
        }

        if (TextUtils.isEmpty(profile.getInsta_id())) {
            btnInsta.setVisibility(View.GONE);
        }else {
            btnInsta.setVisibility(View.VISIBLE);
        }


        if (TextUtils.isEmpty(profile.getFacebook_id())) {
            btnFB.setVisibility(View.GONE);
        }else {
            btnFB.setVisibility(View.VISIBLE);
        }
        if (TextUtils.isEmpty(profile.getSnapchatLink())) {
            btnSnapchat.setVisibility(View.GONE);
        }else {
            btnSnapchat.setVisibility(View.VISIBLE);
        }

        //    txtFollowersCount.setText(String.valueOf(profile.getFollowers() != null ? profile.getFollowers() : "0"));
        //   txtFollowingsCount.setText(String.valueOf(profile.getFollowings() != null ? profile.getFollowings() : "0"));
     /*   if (profile.getGender() != null) {
            genderImage.setVisibility(View.INVISIBLE);
            genderImage.setImageDrawable(profile.getGender().equals(Constants.TAG_MALE) ?
                    getResources().getDrawable(R.drawable.men) : getResources().getDrawable(R.drawable.women));
        } else {
            genderImage.setVisibility(View.INVISIBLE);
        }*/

//        txtOtherUserVCount.setText(String.valueOf(profile.getVideosCount() != null ? profile.getVideosCount() : "0"));
        setFollowStatus(profile.getFollow());
        if (btnFollow != null) btnFollow.setEnabled(true);
        // Click event activated
        following_txt.setEnabled(true);
        profileImage.setEnabled(true);
        followers_txt.setEnabled(true);
        btnFollow.setEnabled(true);
        messageLay.setEnabled(true);

        Glide.with(getApplicationContext())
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

    private void initViewPager() {
        if (viewPager.getAdapter() != null) {
            viewPager.setAdapter(null);
        }
            pagerAdapter = new HomePagerAdapter(this);
            // Prevent restoring stale Fragment state before data is ready
            pagerAdapter.setStateRestorationPolicy(RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY);
            viewPager.setOffscreenPageLimit(4);
            viewPager.setAdapter(pagerAdapter);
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

    private void initReportDialog() {
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_profile, null);
        menuDialog = new BottomSheetDialog(this, R.style.SimpleBottomDialog); // Style here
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
                    Logging.i(TAG, "blockUser: " + json);
                    AppWebSocket.getInstance(OthersProfileActivity.this).send(json.toString());
                    blockUnBlockUser(profileId);
                    if (dbHelper.isChatIdExists(chatId)) {
                        dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_TRUE);
                        dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                        dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                    } else {
                        dbHelper.insertBlockStatus(chatId, profileId, profileUserName, profile.getUserImage(), Constants.TAG_TRUE);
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
                if (txtReport.getText().toString().equals(getString(R.string.unreported)))
                    reportUser(profileId, "");
                else openReportDialog();
            }
        });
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
                            /*if (blockStatus.equals(Constants.TAG_FALSE))
                                blockStatus = Constants.TAG_TRUE;
                            else blockStatus = Constants.TAG_FALSE;

*/
                            if (responseMap.get(Constants.TAG_BLOCK_STATUS).equals("1")) {
                                blockStatus = Constants.TAG_TRUE;
                                App.makeToast(getString(R.string.user_blocked_successfully));
                                if (dbHelper.isChatIdExists(chatId)) {
                                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, "true");
                                } else {
                                    dbHelper.insertBlockStatus(chatId, profileId, profileUserName, profile.getUserImage(), Constants.TAG_TRUE);
                                }
                            } else {
                                blockStatus = Constants.TAG_FALSE;
                                if (dbHelper.isChatIdExists(chatId)) {
                                    dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_FALSE);
                                } else {
                                    dbHelper.insertBlockStatus(chatId, profileId, profileUserName, profile.getUserImage(), Constants.TAG_TRUE);
                                }

                                App.makeToast(getString(R.string.unblocked_successfully));
                            }
                            //    Log.i(TAG, "onResponse: " + responseMap);
                            isProfileUpdated = true;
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
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_user_report, null);
        reportDialog = new BottomSheetDialog(this, R.style.Bottom_ReportDialog); // Style here
        reportDialog.setContentView(sheetView);
        BottomSheetBehavior mBehavior = BottomSheetBehavior.from((View) sheetView.getParent());
        int maxHeight = (DevicePref.getInstance(mContext).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
        mBehavior.setPeekHeight(maxHeight);
        sheetView.requestLayout();
        reportsView = sheetView.findViewById(R.id.reportView);
        reportDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {

            }
        });

        loadReports();
    }

    private void loadReports() {
        reportAdapter = new UserReportAdapter(mContext, AdminData.userReportList, profileId, this);
        reportsView.setLayoutManager(new LinearLayoutManager(mContext));
        reportsView.setAdapter(reportAdapter);
        reportAdapter.notifyDataSetChanged();
        reportDialog.show();
    }

    @Override
    public void onResponse(Object apiResponse) {
        if (menuDialog != null && menuDialog.isShowing())
            menuDialog.cancel();
        Response<ReportResponse> response = (Response<ReportResponse>) apiResponse;
        if (response.isSuccessful()) {
            ReportResponse responseMap = response.body();
            if (responseMap.getStatus().equals(Constants.TAG_TRUE)) {
                profile.setReport(!profile.getReport());
                Toast.makeText(mContext, responseMap.getMessage(), Toast.LENGTH_LONG).show();
                Log.d(TAG, "onResponse_Message: "+responseMap.getMessage());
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
            CommonApi.reportUser(this,partnerId, title, new ApiCallback() {
                @Override
                public void onResponse(Object apiResponse) {
                    if (menuDialog != null && menuDialog.isShowing())
                        menuDialog.cancel();
                    Response<ReportResponse> response = (Response<ReportResponse>) apiResponse;
                    if (response.isSuccessful()) {
                        ReportResponse responseMap = response.body();
                        Log.d(TAG, "onResponse_response: "+new Gson().toJson(response.body()));
                        if (responseMap.getStatus().equals(Constants.TAG_TRUE)) {
                            profile.setReport(!profile.getReport());
                            Toast.makeText(mContext, responseMap.getMessage(), Toast.LENGTH_LONG).show();
                            Log.d(TAG, "onResponse_getMessage: "+responseMap.getMessage());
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

    private void followUnFollowUser() {
        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            if (profileId != null) followRequest.setUserId(profileId);
            else followRequest.setUser_name(profileUserName);
            followRequest.setFollowerId(GetSet.getUserId());

            if (profile.getFollow().equals(Constants.TAG_FALSE))
                followRequest.setType(Constants.TAG_FOLLOW_USER);
            else
                followRequest.setType(Constants.TAG_UNFOLLOW_USER);

            Call<Map<String, String>> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    Map<String, String> followResponse = response.body();
                    if (response.isSuccessful() && followResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                        isProfileUpdated = true;
                        followers_txt.startAnimation(AnimationUtils.loadAnimation(getBaseContext(), R.anim.anim_zoom_in));
                        int getCount = Integer.parseInt(followers_txt.getNumberTextValue().toString().replace("-", "0"));

                        if (followResponse.get(Constants.TAG_MESSAGE).equals("Followed successfully")) {
                            followers_txt.setNumber(String.valueOf(getCount + 1));
                            profile.setFollow(Constants.TAG_TRUE);
                        } else if (followResponse.get(Constants.TAG_MESSAGE).equals("Unfollowed successfully")) {
                            if (getCount!=0){
                                followers_txt.setNumber(String.valueOf(getCount - 1));
                                profile.setFollow(Constants.TAG_FALSE);
                            }else{
                                followers_txt.setNumber("0");
                                profile.setFollow(Constants.TAG_FALSE);
                            }
                        }
                        if (profile.getFollow().equals(Constants.TAG_FOLLOW_USER)) {
                            EventBus.getDefault().post(new ForYouFollowFollowing(false, profileId));
                            EventBus.getDefault().post(new FollowingFollowFollowing(false, profileId));
                        } else {
                            EventBus.getDefault().post(new ForYouFollowFollowing(true, profileId));
                            EventBus.getDefault().post(new FollowingFollowFollowing(true, profileId));
                        }
                        setFollowStatus(profile.getFollow());

                        EventBus.getDefault().post(new OtherProfileToForYouProfile(profileId));
                        EventBus.getDefault().post(new OtherProfileToFollowingProfile(profileId));
                        followers_txt.startAnimation(AnimationUtils.loadAnimation(OthersProfileActivity.this, R.anim.anim_zoom_out));
                    }
                }

                @Override
                public void onFailure
                        (@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void setFollowStatus(String follow) {
        if (follow.equals(Constants.TAG_FALSE)) {
            //   followText.setText(this.getString(R.string.follow));
            btnFollow.setText(this.getString(R.string.follow));
            //    followLay.setBackground(ContextCompat.getDrawable(mContext, R.drawable.bg_secondary_outline));
            //  btnFollow.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.added));
        } else {
            btnFollow.setText(this.getString(R.string.unfollow));
            //   followLay.setBackground(ContextCompat.getDrawable(mContext, R.drawable.follow_round_corner));
            //   btnFollow.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.add_friend));
        }
    }


    private void messageCheck() {

        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_PROFILE_ID, profile.getUserId());

            Call<Map<String, String>> call = apiInterface.messagecheck(map);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {

                    if (response.body() != null) {
                        if (response.body().get("status").equals("true")) {
                            Intent chatIntent = new Intent(OthersProfileActivity.this, ChatActivity.class);
                            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage());
                            chatIntent.putExtra(Constants.TAG_BLOCKED_BY_ME, profile.getBlockedByMe());

                            startActivity(chatIntent);

/*                            chatIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
                            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
                            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage());
*//*                            chatIntent.putExtra(Constants.TAG_BLOCKED_BY_ME, profile.getBlockedByMe());*//*
                            startActivity(chatIntent);*/
                        } else {
                            App.dialog(OthersProfileActivity.this, "", getResources().getString(R.string.user_alert_message), getResources().getColor(R.color.colorBlack));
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
            Toasty.error(OthersProfileActivity.this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }

    }

    public class HomePagerAdapter extends FragmentStateAdapter {
        public HomePagerAdapter(FragmentActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {

                case 0:
                default: {
                    if (profileId.equals(""))
                        profileId = profileUserName;
                    Log.d(TAG, "createFragment_blockStatus:1 "+blockStatus);
                    return new MyVideosFragment(profileId, getString(R.string.videos), Constants.TAG_OTHER_PROFILE ,  profileUserName
                    );

                }
                case 2: {
                    Log.d(TAG, "createFragment_blockStatus:2 "+blockStatus);
                    return new LikedVideosFragment(GetSet.getUserId(), getString(R.string.liked_videos), Constants.TAG_OWN_PROFILE);
                }
                case 1: {
                    Log.d(TAG, "createFragment_blockStatus:3 "+blockStatus);
                    return new FavVideoFragment(GetSet.getUserId());
                }
                case 3: {
                    Log.d(TAG, "createFragment_blockStatus:4 "+blockStatus);
                    return new PrivateVideoFragment(GetSet.getUserId(),"HomePagerAdapter");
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

        @Override
        public long getItemId(int position) {
            // stable id by position
            return position;
        }

        @Override
        public boolean containsItem(long itemId) {
            return itemId >= 0 && itemId < getItemCount();
        }
    }

    @Override
    protected void onDestroy() {
        //unregisterNetworkReceiver();
        super.onDestroy();
        /*if (!this.isDestroyed()) {
            Glide.with(getApplicationContext()).pauseRequests();
        }*/
    }

    @Override
    public void onBackPressed() {
        if (from != null && from.equals(Constants.TAG_SINGLE_VIDEO)) {
            if (isProfileUpdated) {
                Intent intent = new Intent();
                intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(profile));
                setResult(RESULT_OK, intent);
            }
            finish();
        }/* else if (from!=null && from.equals("checkLink")){
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
            finish();
        }*/else if (profile != null) {
            Intent intent = new Intent();
            intent.putExtra(Constants.TAG_INTENT_DATA, new Gson().toJson(profile));
            setResult(RESULT_OK, intent);
            finish();
        } else {
            super.onBackPressed();
        }
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);

    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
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
            window.getDecorView().setSystemUiVisibility(flags);

        }


    }
    /*@Override
    public void onNetworkChanged(boolean isConnected) {
        //AppUtils.showSnack(this, parentLay, isConnected);
    }*/

}


