package com.app.pagetime.pagetime;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.avloading.AVLoadingIndicatorView;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.ProfileRequest;
import com.app.pagetime.model.ProfileResponse;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.reward.RewardItem;
import com.google.android.gms.ads.reward.RewardedVideoAd;
import com.google.android.gms.ads.reward.RewardedVideoAdListener;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static com.app.pagetime.utils.AppUtils.UTC_DATE_PATTERN;

public class EarnGemsActivity extends BaseFragmentActivity implements RewardedVideoAdListener {

    private static final String TAG = EarnGemsActivity.class.getSimpleName();
    ApiInterface apiInterface;
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.txtGemsDesc)
    TextView txtGemsDesc;
    @BindView(R.id.btnSettings)
    ImageView btnCopy;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.btnWatchVideo)
    Button btnWatchVideo;
    @BindView(R.id.adView)
    AdView adView;
    @BindView(R.id.lottieImage)
    LottieAnimationView lottieImage;
    @BindView(R.id.btnRefer)
    Button btnRefer;
    @BindView(R.id.txtVideoTime)
    TextView txtVideoTime;
    @BindView(R.id.progress)
    AVLoadingIndicatorView loadingProgress;
    private LinearLayout.LayoutParams linearParams;
    private RewardedVideoAd mRewardedVideoAd;
    private CountDownTimer timer;
    private AppUtils appUtils;
    long difference_In_Time = 0l;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.colorBlack));
        }
        setContentView(R.layout.activity_earn_gems);
        ButterKnife.bind(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(this);
        initView();
    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        Slidr.attach(this, config);
        btnCopy.setVisibility(View.VISIBLE);
        btnCopy.setImageDrawable(getResources().getDrawable(R.drawable.copy));
        txtGemsDesc.setText(String.format(getString(R.string.free_gems_content), getString(R.string.app_name)));

        linearParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        linearParams.height = (int) (getDisplayHeight() * 0.35);
        lottieImage.setLayoutParams(linearParams);

        String utctimeStr = AppUtils.getCurrentUTCTime(this);


        //Log.e("timezoneDate","-"+TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration)+" DATE "+getDate(utctimeStr)+" utc "+getDate(SharedPref.getString(SharedPref.VIDEO_END_TIME, "0")));

        Date currentDate = getDate(utctimeStr);
        Date endDate = null;
        if(!SharedPref.getString(SharedPref.VIDEO_END_TIME,"").equalsIgnoreCase(""))
        endDate = getDate(SharedPref.getString(SharedPref.VIDEO_END_TIME, "0"));

        if(endDate!=null) {
            if ((endDate.getTime() + TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration) > currentDate.getTime())) {
                difference_In_Time = (endDate.getTime() + TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration)) - currentDate.getTime();
            } else {
                difference_In_Time
                        = currentDate.getTime() - (endDate.getTime() + TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration));
            }

            //Log.e("bestDate","-"+difference_In_Time+" "+currentDate.getTime()+" "+(endDate.getTime()+TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration)));

            //if (SystemClock.elapsedRealtime() > SharedPref.getLong(SharedPref.VIDEO_END_TIME, 0)) {
            if (currentDate.getTime() > (endDate.getTime() + TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration))) {
                setWatchVideoPrimaryEnabled(true);
                txtVideoTime.setText("");
                txtVideoTime.setVisibility(View.INVISIBLE);
            } else {
                txtVideoTime.setVisibility(View.VISIBLE);
                String endTime = SharedPref.getString(SharedPref.VIDEO_END_TIME, "");
                //Toast.makeText(getApplicationContext(),""+difference_In_Time,Toast.LENGTH_SHORT).show();
                timer = new CountDownTimer(difference_In_Time, 1000) {
                    @Override
                    public void onTick(long l) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Log.e("bestDate", "-onTick " + l);
                                long hours = ((l / 1000) / 60) / 60;
                                long minutes = (l / 1000) / 60;
                                long seconds = (l / 1000) % 60;
                                String videoTime = getString(R.string.video_time) + " " + AppUtils.twoDigitString(hours) +
                                        getString(R.string.h).toLowerCase() + " " + AppUtils.twoDigitString(minutes) + getString(R.string.m).toLowerCase() +
                                        " " + AppUtils.twoDigitString(seconds) + getString(R.string.s).toLowerCase();
                                txtVideoTime.setText(videoTime);
                                setWatchVideoPrimaryEnabled(false);
                            }
                        });
                    }

                    @Override
                    public void onFinish() {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Log.e("bestDate", "-onFinish " + SystemClock.elapsedRealtime());
                                timer.cancel();
                                txtVideoTime.setText("");
                                txtVideoTime.setVisibility(View.INVISIBLE);
                                setWatchVideoPrimaryEnabled(true);
                            }
                        });
                    }
                };
                timer.start();
            }
        }else{

        }

        btnCopy.setImageDrawable(getDrawable(R.drawable.copy));
        txtTitle.setText(getString(R.string.earn_gems));
        mRewardedVideoAd = MobileAds.getRewardedVideoAdInstance(this);

        if (!AdminData.showVideoAd.equals("1")) {
            btnWatchVideo.setVisibility(View.INVISIBLE);
        }
        loadAd();

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }


    }



    private Date getDate(String utctime) {
        DateFormat utcFormat = new SimpleDateFormat(UTC_DATE_PATTERN, LocaleManager.getLocale(getResources()));
        Date sdate = null;
        TimeZone utcZone = TimeZone.getTimeZone("UTC");
        utcFormat.setTimeZone(utcZone);
        try {
            sdate = utcFormat.parse(utctime);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return sdate;
    }


    public  String getDateCurrentTimeZone(long timestamp) {
        try{
            Calendar calendar = Calendar.getInstance();
            TimeZone tz = TimeZone.getDefault();
            calendar.setTimeInMillis(timestamp * 1000);
            calendar.add(Calendar.MILLISECOND, tz.getOffset(calendar.getTimeInMillis()));
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date currenTimeZone = (Date) calendar.getTime();
            return sdf.format(currenTimeZone);
        }catch (Exception e) {
        }
        return "";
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

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
    }

    @OnClick({R.id.btnBack, R.id.btnSettings, R.id.btnWatchVideo, R.id.btnRefer})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnBack:
                onBackPressed();
                break;
            case R.id.btnSettings:
                App.preventMultipleClick(btnCopy);
                copyReferCode();
                break;
            case R.id.btnWatchVideo:
                loadingProgress.setVisibility(View.VISIBLE);
                btnWatchVideo.setVisibility(View.GONE);
                btnWatchVideo.setEnabled(false);
                openVideo();
                break;
            case R.id.btnRefer:
                App.preventMultipleClick(btnRefer);
                openShare();
                break;
        }
    }


    private void loadRewardedVideoAd() {
        mRewardedVideoAd.loadAd(getString(R.string.video_ad_id), new AdRequest.Builder().build());
        mRewardedVideoAd.setRewardedVideoAdListener(this);
    }

    private void openShare() {
        Task<ShortDynamicLink> shortLinkTask = appUtils.getDynamicLink();

        shortLinkTask.addOnCompleteListener(this, new OnCompleteListener<ShortDynamicLink>() {
            @Override
            public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                if (task.isSuccessful()) {
                    // Short link created
                    Uri shortLink = task.getResult().getShortLink();
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    String msg = String.format(getString(R.string.invite_description), getString(R.string.app_name), shortLink);
                    intent.putExtra(Intent.EXTRA_TEXT, msg);
                    startActivity(Intent.createChooser(intent, getString(R.string.share_link)));
                } else {
                    // Error
                    // ...
                    Log.e(TAG, "onComplete: ");
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e(TAG, "onFailure: " + e.getMessage());
            }
        });
    }

    private void copyReferCode() {

        Task<ShortDynamicLink> shortLinkTask = appUtils.getDynamicLink();

        shortLinkTask.addOnCompleteListener(this, new OnCompleteListener<ShortDynamicLink>() {
            @Override
            public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                if (task.isSuccessful()) {
                    // Short link created
                    // Short link created
                    Uri shortLink = task.getResult().getShortLink();
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    String msg = String.format(getString(R.string.invite_description), getString(R.string.app_name), shortLink);
                    ClipData clip = ClipData.newPlainText("label", "" + msg);
                    clipboard.setPrimaryClip(clip);
                    App.makeToast(getString(R.string.referral_code_copied));
                } else {
                    // Error
                    // ...
                    Log.e(TAG, "onComplete: ");
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.e(TAG, "onFailure: " + e.getMessage());
            }
        });

    }

    private void openVideo() {
        loadRewardedVideoAd();
    }

    @Override
    public void onRewardedVideoAdLoaded() {
        if (mRewardedVideoAd.isLoaded()) {
            mRewardedVideoAd.show();
        }
    }

    @Override
    public void onRewardedVideoAdOpened() {
        loadingProgress.setVisibility(View.GONE);
        btnWatchVideo.setVisibility(View.VISIBLE);
    }

    @Override
    public void onRewardedVideoStarted() {

    }

    @Override
    public void onRewardedVideoAdClosed() {

    }

    @Override
    public void onRewarded(RewardItem rewardItem) {
        updateRewards(rewardItem.getAmount());
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        String timeInMili =  AppUtils.getCurrentUTCTime(this);

        Date currentDate = getDate(timeInMili);
        Long milliSecond = currentDate.getTime()+TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration);

        //saveProfile((SystemClock.elapsedRealtime() + TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration)));
        saveProfile(timeInMili);
        SharedPref.putString(SharedPref.VIDEO_END_TIME, timeInMili);
        Long endTime = SystemClock.elapsedRealtime() + TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration);
        setWatchVideoPrimaryEnabled(false);
        txtVideoTime.setVisibility(View.VISIBLE);
        timer = new CountDownTimer(TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration), 1000) {
            @Override
            public void onTick(long l) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        btnWatchVideo.setEnabled(false);
                        long hours = (((endTime - SystemClock.elapsedRealtime()) / 1000) / 60) / 60;
                        long minutes = ((endTime - SystemClock.elapsedRealtime()) / 1000) / 60;
                        long seconds = ((endTime - SystemClock.elapsedRealtime()) / 1000) % 60;
                        String videoTime = getString(R.string.video_time) + " " + AppUtils.twoDigitString(hours) + " " +
                                getString(R.string.h).toLowerCase() + " " + AppUtils.twoDigitString(minutes) + getString(R.string.m).toLowerCase() +
                                " " + AppUtils.twoDigitString(seconds) + getString(R.string.s).toLowerCase();
                        txtVideoTime.setText(videoTime);
                    }
                });
            }

            @Override
            public void onFinish() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        timer.cancel();
                        txtVideoTime.setVisibility(View.INVISIBLE);
                        btnWatchVideo.setEnabled(true);
                        setWatchVideoPrimaryEnabled(true);
                    }
                });
            }
        };
        timer.start();
    }

    private void setWatchVideoPrimaryEnabled(boolean enabled) {
        btnWatchVideo.setEnabled(enabled);
        if (enabled) {
            btnWatchVideo.setBackgroundTintList(null);
            btnWatchVideo.setBackground(ContextCompat.getDrawable(this, R.drawable.btn_bg_primary));
        } else {
            btnWatchVideo.setBackgroundTintList(getResources().getColorStateList(R.color.colorGrey));
        }
    }

    @Override
    public void onRewardedVideoAdLeftApplication() {
    }

    @Override
    public void onRewardedVideoAdFailedToLoad(int i) {
    }

    @Override
    public void onRewardedVideoCompleted() {
    }

    private void saveProfile(String time) {
        if (NetworkReceiver.isConnected()) {
//            showLoading();
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());
            request.setAcccountType("watch_video_enddate");
            request.setWatch_video_enddate(String.valueOf(time));
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
//                    hideLoading();
                    ProfileResponse profile = response.body();
                    if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                 //       Toast.makeText(getApplicationContext(),"Success",Toast.LENGTH_LONG).show();
                    }else if (profile.getStatus().equals("deleted")) {
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(EarnGemsActivity.this).clearDB();
                        AppWebSocket.getInstance(EarnGemsActivity.this).disconnect();
                        Intent logout = new Intent(EarnGemsActivity.this, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        finish();
                        Toast.makeText(EarnGemsActivity.this, "This Account is deleted", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
//                    hideLoading();
                    call.cancel();
                }
            });
        } else {
            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        btnWatchVideo.setEnabled(true);
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
        mRewardedVideoAd.resume(this);
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        mRewardedVideoAd.destroy(this);
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroy();
    }

    @Override
    public void onPause() {
        mRewardedVideoAd.pause(this);
        super.onPause();
    }

    private void updateRewards(int amount) {
        Call<Map<String, String>> call = apiInterface.updateVideoGems(GetSet.getUserId());
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Map<String, String> map = response.body();
                if (map != null && map.get(Constants.TAG_STATUS) != null
                        && map.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                    GetSet.setGems(Long.valueOf(map.get(Constants.TAG_TOTAL_GEMS)));
                    SharedPref.putLong(SharedPref.GEMS, GetSet.getGems());
                    App.makeToast(getString(R.string.gems_added_to_your_account));
                } else {
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }


    private void saveWatchTime() {
        if (NetworkReceiver.isConnected()) {
//            showLoading();
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            request.setProfileId(GetSet.getUserId());

            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
//                    hideLoading();
                    ProfileResponse profile = response.body();
                    if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                    }else if (profile.getStatus().equals("deleted")) {
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(EarnGemsActivity.this).clearDB();
                        AppWebSocket.getInstance(EarnGemsActivity.this).disconnect();
                        Intent logout = new Intent(EarnGemsActivity.this, LoginActivity.class);
                        logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(logout);
                        finish();
                        Toast.makeText(EarnGemsActivity.this, "This Account is deleted", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
//                    hideLoading();
                    call.cancel();
                }
            });
        } else {
            App.makeToast(getString(R.string.no_internet_connection));
        }
    }


}
