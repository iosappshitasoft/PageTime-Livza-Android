package com.cashgate.chobi.chobi;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowManager;
import android.widget.CompoundButton;

import androidx.annotation.Nullable;

import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.databinding.ActivityAccountPrivacyBinding;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.google.gson.Gson;
import com.cashgate.chobi.R;
import com.cashgate.chobi.chobi.Video.DynamicPrivacyActivity;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.VideoPrivacyModel;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TimeZone;

import es.dmoral.toasty.Toasty;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;

@SuppressLint("NonConstantResourceId")
public class AccountPrivacy extends BaseFragmentActivity {

    private static final String TAG = AccountPrivacy.class.getSimpleName();



    private ApiInterface apiInterface;

    private final List<VideoPrivacyModel> postCommandList = new ArrayList<>();
    private final List<VideoPrivacyModel> postMessageList = new ArrayList<>();


    private ActivityAccountPrivacyBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAccountPrivacyBinding.inflate(getLayoutInflater());
        CommonFun.INSTANCE.changesStatusBarColor(this,true);
        setContentView(binding.getRoot());


        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);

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
        binding.txtTitle.setText(getString(R.string.privacy));


        if (LocaleManager.isRTL()) {
            binding.btnBack.setScaleX(-1);
        } else {
            binding.btnBack.setScaleX(1);
        }


        binding.blockLay.setOnClickListener(v -> startActivity(new Intent(AccountPrivacy.this, BlockedUsersActivity.class)));

        binding.postCommandLay.setOnClickListener(v -> {
            Intent intent = new Intent(this, DynamicPrivacyActivity.class);
            intent.putExtra("data", (Serializable) postCommandList);
            Log.d(TAG, "postCommandLay: " + new Gson().toJson(postCommandList));
            intent.putExtra(Constants.TAG_TITLE, getResources().getString(R.string.who_can_post_comments));
            startActivityForResult(intent, Constants.SETTING_POST_COMMAND);
        });

        binding.messageLay.setOnClickListener(v -> {
            Intent intent = new Intent(this, DynamicPrivacyActivity.class);
            intent.putExtra("data", (Serializable) postMessageList);
            Log.d(TAG, "postmessageLay: " + new Gson().toJson(postMessageList));
            intent.putExtra(Constants.TAG_TITLE, getResources().getString(R.string.who_can_send_message));
            startActivityForResult(intent, Constants.SETTING_POST_MESSAGE);
        });

        binding.btnBack.setOnClickListener(v -> {
            onBackPressed();
        });
        setSettings();

        binding.hideMyRank.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                saveProfile(isChecked,"rank");
            }
        });

        binding.hideMyLevel.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveProfile(b,"level");
            }
        });

        binding.hideMyRankHour.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveProfile(b,"hour");
            }
        });

        binding.hideMyRankDaily.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveProfile(b,"daily");
            }
        });

        binding.hideMyRankWeek.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveProfile(b,"week");
            }
        });


        binding.hideMyRankMonth.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveProfile(b,"month");
            }
        });

        binding.hideMyRankHourDailyWeekly.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                saveProfile(b,"dailyhourlyweekly");
            }
        });

    }

    private void saveProfile(boolean isChecked, String from) {

        if (NetworkReceiver.isConnected()) {
            showLoading();
            ProfileRequest request = new ProfileRequest();
            request.setUserId(GetSet.getUserId());
            if(from.equals("rank")){
                request.setHide_my_ranking(String.valueOf(isChecked));
            }else if(from.equals("level")){
                request.setHide_my_level(String.valueOf(isChecked));
            }else if(from.equals("hour")){
                request.setHide_my_ranking_hour(String.valueOf(isChecked));
            }else if(from.equals("daily")){
                request.setHide_my_ranking_daily(String.valueOf(isChecked));
            }else if(from.equals("week")){
                request.setHide_my_ranking_week(String.valueOf(isChecked));
            }else if(from.equals("month")){
                request.setHide_my_ranking_month(String.valueOf(isChecked));
            }else if(from.equals("dailyhourlyweekly")){
                request.setHide_my_ranking_hour(String.valueOf(isChecked));
                request.setHide_my_ranking_daily(String.valueOf(isChecked));
                request.setHide_my_ranking_week(String.valueOf(isChecked));
            }
            request.setProfileId(GetSet.getUserId());
            request.setTime_zone(TimeZone.getDefault().getID());
            //request.setLocation("" + edtBio.getText());
            Log.e(TAG, "saveProfile: ::::::::"+new Gson().toJson(request) );
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {

                    try{
                        ProfileResponse profile = response.body();
                        Log.e(TAG, "saveProfile: ::::::::"+new Gson().toJson(response.body()) );
                        if (profile.getStatus().equalsIgnoreCase(Constants.TAG_TRUE)) {

                            App.makeToast(getString(R.string.profile_updated_successfully));
                            hideLoading();
                            if(from.equals("rank")) {
                                SharedPref.putBoolean("hide_my_rank", isChecked);
                                GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                            }else if(from.equals("level")){
                                SharedPref.putBoolean("hide_my_level", isChecked);
                                GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                            }else if(from.equals("hour")) {
                                SharedPref.putBoolean("hide_my_rank_hourly", isChecked);
                                GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                            }else if(from.equals("daily")) {
                                SharedPref.putBoolean("hide_my_rank_daily", isChecked);
                                GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));
                            }else if(from.equals("week")) {
                                SharedPref.putBoolean("hide_my_rank_weekly", isChecked);
                                GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                            }else if(from.equals("month")) {
                                SharedPref.putBoolean("hide_my_rank_monthly", isChecked);
                                GetSet.setHide_my_rank_monthly(profile.getHide_my_ranking_month().equals("true"));
                            }else if(from.equals("dailyhourlyweekly")){
                                SharedPref.putBoolean("hide_my_rank_daily", isChecked);
                                SharedPref.putBoolean("hide_my_rank_weekly", isChecked);
                                SharedPref.putBoolean("hide_my_rank_monthly", isChecked);
                                GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));
                                GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                                GetSet.setHide_my_rank_monthly(profile.getHide_my_ranking_month().equals("true"));
                            }


                        }else {
                            hideLoading();
//                        Toast.makeText(this, profile.getPhonenumbermessage(), Toast.LENGTH_LONG).show();
                        }
                    }catch(NullPointerException e){
                        e.printStackTrace();
                    }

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

    public void showLoading() {
//        mProgressbar.setVisibility(View.VISIBLE);
        binding.mProgressbar.setAlpha(1f);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public void hideLoading() {
        binding.mProgressbar.setAlpha(0f);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
//        mProgressbar.setVisibility(GONE);
    }


    private void updatePrivateChat(String type, String getData) {
        ProfileRequest request = new ProfileRequest();
        if (type.equals("postCommand"))
            request.setComment_privacy(getData);
        else if (type.equals("postMessage"))
            request.setMessage_privacy(getData);
        updateSettings(type, request);
    }

    private void updateSettings(String type, ProfileRequest request) {
        if (NetworkReceiver.isConnected()) {
            if (GetSet.getUserId() != null) {
                request.setUserId(GetSet.getUserId());
                request.setProfileId(GetSet.getUserId());
                // request.setTime_zone(TimeZone.getDefault().getID());
                Timber.d("getProfile request: %s", new Gson().toJson(request));

                Call<ProfileResponse> call = apiInterface.getProfile(request);
                call.enqueue(new Callback<ProfileResponse>() {
                    @Override
                    public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {

                        try{

                            ProfileResponse profile = response.body();

                            if (profile.getStatus().equals(Constants.TAG_TRUE)) {
                                Timber.d("onResponse: %s", new Gson().toJson(profile));

                                if (type.equalsIgnoreCase("postCommand")) {
                                    GetSet.setPostCommand(profile.getCommentPrivacy());

                                    GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                                    GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                                    GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                                    GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                                    GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));
                                    //  GetSet.setHide_my_rank_monthly(profile.getHide_my_ranking_month().equals("true"));

                                    Log.d(TAG, "onResponse_api: " + profile.getCommentPrivacy());
                                    SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand());

                                    if (Constants.TAG_FRIENDS.equals(profile.getCommentPrivacy()) || Constants.TAG_FANS.equals(profile.getCommentPrivacy()))
                                        binding.resultPostCommand.setText(getResources().getString(R.string.settings_Fans));
                                    else if (profile.getCommentPrivacy().equals(getString(R.string.settings_everyone))){
                                        binding.resultPostCommand.setText(getString(R.string.settings_everyone));
                                    }else if (profile.getCommentPrivacy().equals(getString(R.string.settings_Off))){
                                        binding.resultPostCommand.setText(getString(R.string.settings_Off));
                                    }


                                    Log.d(TAG, "onResponse_tostringpost: "+binding.resultPostCommand.getText().toString());

                                } else if (type.equalsIgnoreCase("postMessage")) {


                                    GetSet.setSendMessage(profile.getMessagePrivacy());
                                    Log.d(TAG, "onResponse_apigetmessage: " + profile.getMessagePrivacy());
                                    SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage());
                                    if (Constants.TAG_FRIENDS.equals(profile.getMessagePrivacy()) || Constants.TAG_FANS.equals(profile.getMessagePrivacy()))
                                        binding.resultPostMessage.setText(getResources().getString(R.string.settings_Fans));
                                    else if (profile.getMessagePrivacy().equals(getString(R.string.settings_everyone))){
                                        binding.resultPostMessage.setText(getString(R.string.settings_everyone));
                                    }else if (profile.getMessagePrivacy().equals(getString(R.string.settings_Off))){
                                        binding.resultPostMessage.setText(getString(R.string.settings_Off));
                                    }


                                    Log.d(TAG, "onResponse_resultPostMessage: "+new Gson().toJson(profile.getMessagePrivacy()));
                                    Log.d(TAG, "onResponse_tostring: "+binding.resultPostMessage.getText().toString());

                               /* if (Constants.TAG_FRIENDS.equals(profile.getMessagePrivacy()))
                                    resultPostMessage.setText(getResources().getString(R.string.settings_Fans));
                                else
                                    resultPostMessage.setText(profile.getMessagePrivacy());*/
                                }

                                binding.mainLay.setAlpha(1.0f);
                                binding.mProgressbar.setAlpha(0f);

                                binding.postCommandLay.setEnabled(true);
                                binding.blockLay.setEnabled(true);
                                binding.messageLay.setEnabled(true);
                                binding.btnBack.setEnabled(true);
                            }
                        }catch(NullPointerException e){
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onFailure(Call<ProfileResponse> call, Throwable t) {
                        call.cancel();
                    }
                });
            }
        } else {
            Toasty.error(this, getResources().getString(R.string.no_internet_connection), Toasty.LENGTH_SHORT).show();
        }
    }

    private void setSettings() {
        Log.e(TAG,"E : HOUR " +GetSet.isHide_my_rank_hourly());
        Log.e(TAG,"E : week " +GetSet.isHide_my_rank_weekly());
        Log.e(TAG,"E : daily " +GetSet.isHide_my_rank_daily());

        binding.hideMyLevel.setChecked(GetSet.isHide_my_level());
        binding.hideMyRankHour.setChecked(GetSet.isHide_my_rank_hourly());
        binding.hideMyRankDaily.setChecked(GetSet.isHide_my_rank_daily());
        binding.hideMyRankWeek.setChecked(GetSet.isHide_my_rank_weekly());
        // hide_my_rank_month.setChecked(GetSet.isHide_my_rank_monthly());

        boolean isHideDaily = GetSet.isHide_my_rank_daily();
        boolean isHideHourly = GetSet.isHide_my_rank_hourly();
        boolean isHideWeekly = GetSet.isHide_my_rank_weekly();

        binding.hideMyRankHourDailyWeekly.setChecked(isHideDaily && isHideHourly && isHideWeekly);

        Log.d(TAG, "setSettings: " + GetSet.getPostCommand());
        postCommandList.add(0, new VideoPrivacyModel(getResources().getString(R.string.settings_everyone), GetSet.getPostCommand().equals(Constants.TAG_EVERYONE)));
        postCommandList.add(1, new VideoPrivacyModel(getResources().getString(R.string.settings_Fans), (GetSet.getPostCommand().equals(Constants.TAG_FANS) || GetSet.getPostCommand().equals(Constants.TAG_FRIENDS))));
        postCommandList.add(2, new VideoPrivacyModel(getResources().getString(R.string.settings_Off), GetSet.getPostCommand().equals(Constants.TAG_OFF)));

        Log.d(TAG, "setSettings_message: " + GetSet.getSendMessage());
        postMessageList.add(0, new VideoPrivacyModel(getResources().getString(R.string.settings_everyone), GetSet.getSendMessage().equals(Constants.TAG_EVERYONE)));
        postMessageList.add(1, new VideoPrivacyModel(getResources().getString(R.string.settings_Fans), (GetSet.getSendMessage().equals(Constants.TAG_FANS) || GetSet.getSendMessage().equals(Constants.TAG_FRIENDS))));
        postMessageList.add(2, new VideoPrivacyModel(getResources().getString(R.string.settings_Off), GetSet.getSendMessage().equals(Constants.TAG_OFF)));


        /*switch (GetSet.getSendMessage()) {
            case Constants.TAG_EVERYONE:
                postMessageList.add(0, new VideoPrivacyModel(getResources().getString(R.string.settings_everyone), true));
                postMessageList.add(1, new VideoPrivacyModel(getResources().getString(R.string.settings_Fans), false));
                postMessageList.add(2, new VideoPrivacyModel(getResources().getString(R.string.settings_Off), false));
                break;
            case Constants.TAG_FRIENDS:
                postMessageList.add(0, new VideoPrivacyModel(getResources().getString(R.string.settings_everyone), false));
                postMessageList.add(1, new VideoPrivacyModel(getResources().getString(R.string.settings_Fans), true));
                postMessageList.add(2, new VideoPrivacyModel(getResources().getString(R.string.settings_Off), false));
                break;
            case Constants.TAG_OFF:
                postMessageList.add(0, new VideoPrivacyModel(getResources().getString(R.string.settings_everyone), false));
                postMessageList.add(1, new VideoPrivacyModel(getResources().getString(R.string.settings_Fans), false));
                postMessageList.add(2, new VideoPrivacyModel(getResources().getString(R.string.settings_Off), true));
                break;
        }*/


        Log.d(TAG, "setSettings: " + GetSet.getPostCommand());
        if (GetSet.getPostCommand().equals(Constants.TAG_EVERYONE)) {
            binding.resultPostCommand.setText(getResources().getString(R.string.settings_everyone));
        } else if (GetSet.getPostCommand().equals(Constants.TAG_FRIENDS) || GetSet.getPostCommand().equals(Constants.TAG_FANS)) {
            binding.resultPostCommand.setText(getResources().getString(R.string.settings_Fans));
        } else {
            binding.resultPostCommand.setText(getResources().getString(R.string.settings_Off));
        }

        Log.e(TAG, "setSettings: ::::hide_my_rank:::"+GetSet.isHide_my_rank());
        binding.hideMyRank.setChecked(GetSet.isHide_my_rank());

        Log.d(TAG, "setSettings_sendmessage: " + GetSet.getSendMessage());
        if (GetSet.getSendMessage().equals(Constants.TAG_EVERYONE)) {
            binding.resultPostMessage.setText(getResources().getString(R.string.settings_everyone));
        } else if (GetSet.getSendMessage().equals(Constants.TAG_FRIENDS) || GetSet.getSendMessage().equals(Constants.TAG_FANS)) {
            binding.resultPostMessage.setText(getResources().getString(R.string.settings_Fans));
        } else {
            binding.resultPostMessage.setText(getResources().getString(R.string.settings_Off));
        }

        Log.d(TAG, "setSettings_resultPostMessage: "+binding.resultPostMessage);


        binding.mainLay.setAlpha(1.0f);
        binding.mProgressbar.setAlpha(0f);

        Timber.i("postCommandList %s", App.getGsonPrettyInstance().toJson(postCommandList));
        Timber.i("postSendMessageList %s", App.getGsonPrettyInstance().toJson(postMessageList));
    }


    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(),  binding.parentLay, NetworkReceiver.isConnected());
        // registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        //unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable @org.jetbrains.annotations.Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);


        Timber.d("requestCode: %s", requestCode);
        Timber.d("resultcode: %s", resultCode);

        if (requestCode == Constants.SETTING_POST_COMMAND) {

            if (resultCode != RESULT_CANCELED) {

                binding.postCommandLay.setEnabled(false);
                binding.blockLay.setEnabled(false);
                binding.messageLay.setEnabled(false);
                binding.btnBack.setEnabled(false);

                binding.mainLay.setAlpha(0.5f);
                binding.mProgressbar.setAlpha(1.0f);

                postCommandList.clear();

                String getData = Objects.requireNonNull(data).getStringExtra("privacyName");
                Log.d(TAG, "onActivityResult_getData: " + getData);

                if (getData.equals(Constants.TAG_FANS) || getData.equals(Constants.TAG_FRIENDS))
                    updatePrivateChat("postCommand", Constants.TAG_FRIENDS);
                else
                    updatePrivateChat("postCommand", getData);

                postCommandList.add(0, new VideoPrivacyModel(getResources().getString(R.string.settings_everyone), getData.equals(Constants.TAG_EVERYONE)));
                postCommandList.add(1, new VideoPrivacyModel(getResources().getString(R.string.settings_Fans), (getData.equals(Constants.TAG_FANS) || getData.equals(Constants.TAG_FRIENDS))));
                postCommandList.add(2, new VideoPrivacyModel(getResources().getString(R.string.settings_Off), getData.equals(Constants.TAG_OFF)));
            }

        } else if (requestCode == Constants.SETTING_POST_MESSAGE) {

            if (resultCode != RESULT_CANCELED) {
                binding.postCommandLay.setEnabled(false);
                binding.blockLay.setEnabled(false);
                binding.messageLay.setEnabled(false);
                binding.btnBack.setEnabled(false);

                binding.mainLay.setAlpha(0.5f);
                binding.mProgressbar.setAlpha(1.0f);
                postMessageList.clear();
                String getData = Objects.requireNonNull(data).getStringExtra("privacyName");
                Log.d(TAG, "onActivityResult_getData_message: " + getData);

                if (getData.equals(Constants.TAG_FANS) || getData.equals(Constants.TAG_FRIENDS))
                    updatePrivateChat("postMessage", Constants.TAG_FRIENDS);
                else
                    updatePrivateChat("postMessage", getData);

                postMessageList.add(0, new VideoPrivacyModel(getResources().getString(R.string.settings_everyone), getData.equals(Constants.TAG_EVERYONE)));
                postMessageList.add(1, new VideoPrivacyModel(getResources().getString(R.string.settings_Fans), (getData.equals(Constants.TAG_FANS) || getData.equals(Constants.TAG_FRIENDS))));
                postMessageList.add(2, new VideoPrivacyModel(getResources().getString(R.string.settings_Off), getData.equals(Constants.TAG_OFF)));
            }
        }
    }
}
