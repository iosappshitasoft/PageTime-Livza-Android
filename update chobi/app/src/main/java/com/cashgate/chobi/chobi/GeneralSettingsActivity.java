package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.databinding.ActivityGeneralSettingsBinding;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.BannerAdUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.helper.StorageUtils;
import com.cashgate.chobi.helper.workers.SettingsUpdateWorker;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;


import es.dmoral.toasty.Toasty;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")
public class GeneralSettingsActivity extends BaseFragmentActivity implements AppWebSocket.WebSocketChannelEvents {

    private static final String TAG = GeneralSettingsActivity.class.getSimpleName();






    private ApiInterface apiInterface;
    private AppUtils appUtils;
    private DBHelper dbHelper;
    private StorageUtils storageUtils;
    ProgressDialog pdLoading;
    private Boolean isLoading = false;
    private Boolean isChat = false;
    private ActivityGeneralSettingsBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGeneralSettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        appUtils = new AppUtils(this);
        dbHelper = DBHelper.getInstance(this);
        storageUtils = StorageUtils.getInstance(this);
        initView();
    }

    private void initView() {

        pdLoading = new ProgressDialog(GeneralSettingsActivity.this, R.style.CameraAlertDialog);
        pdLoading.setCancelable(false);

        SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        Slidr.attach(this, config);
        binding.txtTitle.setText(getString(R.string.general_settings));
        setSettings();
        loadAd();

        if (LocaleManager.isRTL()) {
            binding.btnBack.setScaleX(-1);
        } else {
            binding.btnBack.setScaleX(1);
        }

        binding.btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               onBackPressed();
            }
        });

        binding.btnPrivateChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NetworkReceiver.isConnected()) {
                    updatePrivateChat();
                }
            }
        });

        binding.btnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NetworkReceiver.isConnected()) {
                    updateFollow();
                }
            }
        });

    }

    private void loadAd() {
        BannerAdUtils.loadBannerAd(this, (FrameLayout) findViewById(R.id.adLay));
    }


    private void setSettings() {
        binding.btnPrivateChat.setChecked(GetSet.getChatNotification().equals(Constants.TAG_TRUE));
        binding.txtFollow.setText(getString(R.string.notify_if_anyone_follows));
        binding.btnFollow.setChecked(GetSet.getFollowNotification().equals(Constants.TAG_TRUE));
    }

    private void updateSettings(String type, ProfileRequest request) {
        if (NetworkReceiver.isConnected()) {
//            showLoading();
            if (GetSet.getUserId() != null) {
                if (type.equalsIgnoreCase("chat")) {
                    GetSet.setChatNotification(String.valueOf(request.getChatNotification()));
                    SharedPref.putString(SharedPref.CHAT_NOTIFICATION, GetSet.getChatNotification());
                    binding.btnPrivateChat.setChecked(GetSet.getChatNotification().equals(Constants.TAG_TRUE));
                    binding.btnPrivateChat.setEnabled(true);
                } else if (type.equalsIgnoreCase("follow")) {
                    GetSet.setFollowNotification(String.valueOf(request.getFollowNotification()));
                    SharedPref.putString(SharedPref.FOLLOW_NOTIFICATION, GetSet.getFollowNotification());
                    binding.btnFollow.setChecked(GetSet.getFollowNotification().equals(Constants.TAG_TRUE));
                    binding.btnFollow.setEnabled(true);
                }
                OneTimeWorkRequest workRequest =
                        new OneTimeWorkRequest.Builder(SettingsUpdateWorker.class)
                                .setInputData(createInputData(request))
                                .setConstraints(new Constraints.Builder()
                                        .setRequiredNetworkType(NetworkType.CONNECTED)
                                        .build())
                                .build();
                WorkManager workManager = WorkManager.getInstance(getApplicationContext());
                workManager.enqueue(workRequest);
                workManager.getWorkInfoByIdLiveData(workRequest.getId()).observe(GeneralSettingsActivity.this, workInfo -> {
                    if (workInfo.getState().isFinished()) {
                        if (workInfo.getState() == WorkInfo.State.SUCCEEDED) {
                            String downloadPath = workInfo.getOutputData().getString(Constants.TAG_PROFILE_DATA);
                            Timber.tag(TAG).d("updateSettings: %s", downloadPath);
                        }
                    }
                });
            }
        } else {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private Data createInputData(final ProfileRequest request) {
        Data.Builder builder = new Data.Builder();
        builder.putString(Constants.TAG_PROFILE_DATA, new Gson().toJson(request));
        return builder.build();
    }

    public void showLoading() {
        /*Disable touch options*/
        isLoading = true;
        if(!pdLoading.isShowing())
            pdLoading.show();
    /*    getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);*/
    }

    public void hideLoading() {
        /*Enable touch options*/
        isLoading = false;
        if(pdLoading.isShowing())
            pdLoading.cancel();

        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this,  binding.parentLay, isConnected);
    }

    @Override
    public void onWebSocketConnected() {

    }

    @Override
    public void onWebSocketMessage(String message) {

    }

    @Override
    public void onWebSocketClose() {

    }

    @Override
    public void onWebSocketError(String description) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(this,  binding.parentLay, NetworkReceiver.isConnected());
    }




    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        /*if (requestCode == Constants.PRIME_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            setSettings();
            loadAd();
        }*/
    }

    private void updatePrivateChat() {
        binding.btnPrivateChat.setEnabled(false);
        ProfileRequest request = new ProfileRequest();
        request.setChatNotification("" + binding.btnPrivateChat.isChecked());
        updateSettings("chat", request);
    }

    private void updateDND() {
        /*ProfileRequest request = new ProfileRequest();
        request.setShowNotification("" + btnDnD.isChecked());
        if (btnDnD.isChecked()) {
            request.setChatNotification("" + btnPrivateChat.isChecked());
            request.setFollowNotification("" + btnFollow.isChecked());
        }
        updateSettings(request);*/
    }

    private void updateFollow() {
        binding.btnFollow.setEnabled(false);
        ProfileRequest request = new ProfileRequest();
        request.setFollowNotification("" + binding.btnFollow.isChecked());
        updateSettings("follow", request);
    }


}
