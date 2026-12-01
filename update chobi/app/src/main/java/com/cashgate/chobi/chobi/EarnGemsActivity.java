package com.cashgate.chobi.chobi;

import static com.cashgate.chobi.addon.livestream.external.utils.Constants.SITE_URL_NEW;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.databinding.ActivityEarnGemsBinding;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.tasks.Task;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.util.Map;
import java.util.concurrent.TimeUnit;


import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

@SuppressLint("NonConstantResourceId")
public class EarnGemsActivity extends BaseFragmentActivity {

    private static final String TAG = EarnGemsActivity.class.getSimpleName();
    ApiInterface apiInterface;


    boolean watchVideoButton = false;
    private LinearLayout.LayoutParams linearParams;
    private RewardedAd mRewardedVideoAd;
    private CountDownTimer timer;
    private AppUtils appUtils;
    private ProgressDialog progressDialog;
    private ActivityEarnGemsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEarnGemsBinding.inflate(getLayoutInflater());
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        setContentView(binding.getRoot());

        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        appUtils = new AppUtils(this);
        progressDialog = new ProgressDialog(this, R.style.CustomProgressDialog);
        progressDialog.setCancelable(false);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        progressDialog.setMessage(getString(R.string.loading));
        initView();

        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        binding.btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(binding.btnSettings);
                copyReferCode();
            }
        });

        binding.btnWatchVideo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(binding.btnWatchVideo);
                binding.btnWatchVideo.setEnabled(false);
                watchVideoButton = true;
                initRewardedVideo();
            }
        });

        binding.btnRefer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(binding.btnRefer);
                openShare();
            }
        });



    }

    private void initView() {
        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        Slidr.attach(this, config);
        if (LocaleManager.isRTL()) {
            binding.txtGemsDesc.setText(String.format(getString(R.string.free_gems_content)+ AdminData.inviteCredits));
        }else{
            binding.txtGemsDesc.setText(String.format(getString(R.string.free_gems_content), getString(R.string.empty)+AdminData.inviteCredits));
        }


        linearParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT);
        linearParams.height = (int) (getDisplayHeight() * 0.35);
        //lottieImage.setLayoutParams(linearParams);

        if (SystemClock.elapsedRealtime() > SharedPref.getLong(SharedPref.VIDEO_END_TIME, 0)) {
             binding.btnWatchVideo.setEnabled(true);
             binding.btnWatchVideo.setBackgroundTintList(getResources().getColorStateList(R.color.colorPrimary));
             binding.txtVideoTime.setText("");
             binding.txtVideoTime.setVisibility(View.INVISIBLE);
        } else {
            binding.txtVideoTime.setVisibility(View.VISIBLE);
            long endTime = SharedPref.getLong(SharedPref.VIDEO_END_TIME, 0);
            timer = new CountDownTimer(endTime - SystemClock.elapsedRealtime(), 1000) {
                @Override
                public void onTick(long l) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            long hours = (((endTime - SystemClock.elapsedRealtime()) / 1000) / 60) / 60;
                            long minutes = ((endTime - SystemClock.elapsedRealtime()) / 1000) / 60;
                            long seconds = ((endTime - SystemClock.elapsedRealtime()) / 1000) % 60;
                            String videoTime = getString(R.string.video_time) + " " + AppUtils.twoDigitString(hours) +
                                    getString(R.string.h).toLowerCase() + " " + AppUtils.twoDigitString(minutes) + getString(R.string.m).toLowerCase() +
                                    " " + AppUtils.twoDigitString(seconds) + getString(R.string.s).toLowerCase();
                             binding.txtVideoTime.setText(videoTime);
                             binding.btnWatchVideo.setEnabled(false);
                             binding.btnWatchVideo.setBackgroundTintList(getResources().getColorStateList(R.color.colorGrey));
                        }
                    });
                }

                @Override
                public void onFinish() {
                    runOnUiThread(() -> {
                        timer.cancel();
                         binding.txtVideoTime.setText("");
                         binding.txtVideoTime.setVisibility(View.INVISIBLE);
                         binding.btnWatchVideo.setEnabled(true);
                         binding.btnWatchVideo.setBackgroundTintList(getResources().getColorStateList(R.color.colorPrimary));
                    });
                }
            };
            timer.start();
        }

         binding.txtTitle.setText(getString(R.string.invite_friends));

        if (!AdminData.showVideoAd.equals("1")) {
            binding.btnWatchVideo.setVisibility(View.INVISIBLE);
        }
        loadAd();

        if (LocaleManager.isRTL()) {
            binding.btnBack.setRotation(180);
        } else {
            binding.btnBack.setRotation(0);
        }


    }

    private void loadAd() {
        Log.d(TAG, "loadAd: " + AdminData.isAdEnabled());
        if (AdminData.isAdEnabled()) {
//            MobileAds.initialize(this, AdminData.googleAdsId);
            AdRequest adRequest = new AdRequest.Builder().build();
            binding.adView.adView.loadAd(adRequest);
            binding.adView.adView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    // Code to be executed when an ad finishes loading.
                    Log.d(TAG, "onAdLoaded: ");
                    dismissLoading();
                }


                @Override
                public void onAdFailedToLoad(LoadAdError loadAdError) {
                    super.onAdFailedToLoad(loadAdError);
                    Log.d(TAG, "onAdFailedToLoad: " + loadAdError.getMessage());
                }

                @Override
                public void onAdOpened() {
                    // Code to be executed when an ad opens an overlay that
                    // covers the screen.
                    Log.d(TAG, "onAdOpened: ");
                }

                @Override
                public void onAdClicked() {
                    // Code to be executed when the user clicks on an ad.
                    Log.d(TAG, "onAdClicked: ");
                }

                /*@Override
                public void onAdLeftApplication() {
                    // Code to be executed when the user has left the app.
                    Log.d(TAG, "onAdLeftApplication: ");
                }*/

                @Override
                public void onAdClosed() {
                    // Code to be executed when the user is about to return
                    // to the app after tapping on an ad.
                    Log.d(TAG, "onAdClosed: ");
                }
            });
        }
    }

    private void showLoading() {
        if (progressDialog != null && !progressDialog.isShowing())
            progressDialog.show();
    }

    private void dismissLoading() {
        if (progressDialog != null && progressDialog.isShowing())
            progressDialog.dismiss();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(),  binding.getRoot(), isConnected);
    }


    public void onViewClicked() {

    }
    @SuppressLint("StringFormatInvalid")
    private void openShare() {

        String link = SITE_URL_NEW + "/referal_code/" + GetSet.getReferalLink();
        Log.d(TAG, "openShare_link: "+link);

        String msg = String.format(
                getString(R.string.invite_description),
                getString(R.string.app_name),
                link
        );

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, msg);

        startActivity(
                Intent.createChooser(intent, getString(R.string.share_link))
        );




//        Task<ShortDynamicLink> shortLinkTask = appUtils.getDynamicLink();
//
//        shortLinkTask.addOnCompleteListener(this, task -> {
//            if (task.isSuccessful()) {
//                // Short link created
//                Uri shortLink = task.getResult().getShortLink();
//                Intent intent = new Intent(Intent.ACTION_SEND);
//                intent.setType("text/plain");
//
//                startActivity(Intent.createChooser(intent, getString(R.string.share_link)));
//            } else {
//                // Error
//                // ...
//                Log.e(TAG, "onComplete: ");
//            }
//        }).addOnFailureListener(e -> Log.e(TAG, "onFailure: " + e.getMessage()));
    }

    @SuppressLint("StringFormatInvalid")
    private void copyReferCode() {
        String link = SITE_URL_NEW + "/referal_code/" + GetSet.getReferalLink();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        String msg = String.format(
                getString(R.string.invite_description),
                getString(R.string.app_name),
                link
        );

        ClipData clip = ClipData.newPlainText("label", "" + msg);
        clipboard.setPrimaryClip(clip);
        Toasty.success(EarnGemsActivity.this, getString(R.string.referral_code_copied), Toasty.LENGTH_SHORT).show();


//        Task<ShortDynamicLink> shortLinkTask = appUtils.getDynamicLink();
//
//        shortLinkTask.addOnCompleteListener(this, task -> {
//            if (task.isSuccessful()) {
//                // Short link created
//                // Short link created
//                Uri shortLink = task.getResult().getShortLink();
//                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
//                String msg = String.format(getString(R.string.invite_description), getString(R.string.app_name), shortLink);
//                ClipData clip = ClipData.newPlainText("label", "" + msg);
//                clipboard.setPrimaryClip(clip);
//                Toasty.success(EarnGemsActivity.this, getString(R.string.referral_code_copied), Toasty.LENGTH_SHORT).show();
//            } else {
//                // Error
//                // ...
//                Log.e(TAG, "onComplete: ");
//            }
//        }).addOnFailureListener(e -> Log.e(TAG, "onFailure: " + e.getMessage()));

    }

    private void initRewardedVideo() {
        showLoading();
        AdRequest adRequest = new AdRequest.Builder().build();
        RewardedAd.load(this, getString(R.string.video_ad_id),
                adRequest, new RewardedAdLoadCallback() {
                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error.
                        Log.e(TAG, "initRewardedVideo: " + loadAdError.getMessage());
                        mRewardedVideoAd = null;
                        dismissLoading();
                        binding.btnWatchVideo.setVisibility(View.VISIBLE);
                        binding.btnWatchVideo.setEnabled(true);
                    }

                    @Override
                    public void onAdLoaded(@NonNull RewardedAd rewardedAd) {
                        mRewardedVideoAd = rewardedAd;
                        openVideo();
                    }
                });
    }

    private void openVideo() {
        if (mRewardedVideoAd != null) {
            mRewardedVideoAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                @Override
                public void onAdClicked() {
                    super.onAdClicked();
                }

                @Override
                public void onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent();
                }

                @Override
                public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                    super.onAdFailedToShowFullScreenContent(adError);
                }

                @Override
                public void onAdImpression() {
                    super.onAdImpression();
                }

                @Override
                public void onAdShowedFullScreenContent() {
                    super.onAdShowedFullScreenContent();
                    dismissLoading();
                    binding.btnWatchVideo.setVisibility(View.VISIBLE);
                }
            });

            mRewardedVideoAd.show(this, new OnUserEarnedRewardListener() {
                @Override
                public void onUserEarnedReward(@NonNull RewardItem rewardItem) {
                    watchVideoButton = false;
                    Log.d(TAG, "onRewarded: ");
                    updateRewards(rewardItem.getAmount());
                    SharedPref.putLong(SharedPref.VIDEO_END_TIME, (SystemClock.elapsedRealtime() + TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration)));
                    Long endTime = SharedPref.getLong(SharedPref.VIDEO_END_TIME, 0);
                    binding.btnWatchVideo.setEnabled(false);
                    binding.btnWatchVideo.setBackgroundTintList(getResources().getColorStateList(R.color.colorGrey));
                    binding.txtVideoTime.setVisibility(View.VISIBLE);
                    timer = new CountDownTimer(TimeUnit.MINUTES.toMillis(AdminData.videoAdsDuration), 1000) {
                        @Override
                        public void onTick(long l) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.btnWatchVideo.setEnabled(false);
                                    long hours = (((endTime - SystemClock.elapsedRealtime()) / 1000) / 60) / 60;
                                    long minutes = ((endTime - SystemClock.elapsedRealtime()) / 1000) / 60;
                                    long seconds = ((endTime - SystemClock.elapsedRealtime()) / 1000) % 60;
                                    String videoTime = getString(R.string.video_time) + " " + AppUtils.twoDigitString(hours) + " " +
                                            getString(R.string.h).toLowerCase() + " " + AppUtils.twoDigitString(minutes) + getString(R.string.m).toLowerCase() +
                                            " " + AppUtils.twoDigitString(seconds) + getString(R.string.s).toLowerCase();
                                    binding.txtVideoTime.setText(videoTime);
                                }
                            });
                        }

                        @Override
                        public void onFinish() {
                            runOnUiThread(() -> {
                                timer.cancel();
                                binding.txtVideoTime.setVisibility(View.INVISIBLE);
                                binding.btnWatchVideo.setEnabled(true);
                                binding.btnWatchVideo.setBackgroundTintList(getResources().getColorStateList(R.color.colorPrimary));
                            });
                        }
                    };
                    timer.start();
                }
            });
        } else {
            binding.btnWatchVideo.setEnabled(true);
            binding.btnWatchVideo.setVisibility(View.VISIBLE);
            dismissLoading();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.btnWatchVideo.setEnabled(true);
        AppUtils.showSnack(getApplicationContext(),  binding.getRoot(), NetworkReceiver.isConnected());
//        mRewardedVideoAd.resume(this);
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
//        mRewardedVideoAd.destroy(this);
        if (timer != null) {
            timer.cancel();
        }
        super.onDestroy();
    }

    @Override
    public void onPause() {
//        mRewardedVideoAd.pause(this);
        super.onPause();
    }

    private void updateRewards(int amount) {
        Call<Map<String, String>> call = apiInterface.updateVideoGems(GetSet.getUserId());
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call, @NonNull Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, String> map = response.body();
                    if (map.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                        GetSet.setGems(Float.valueOf((map.get(Constants.TAG_TOTAL_GEMS))));
                        SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems());
                        App.makeToast(getString(R.string.gems_added_to_your_account));
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                call.cancel();
            }
        });
    }
}
