package com.cashgate.chobi.Zego.Screenshare;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import com.cashgate.chobi.R;
import android.os.Build;
import android.os.Bundle;
import android.view.TextureView;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModel;
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModelFactory;
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StreamUiState;
import com.cashgate.chobi.Zego.pkbattle.fragments.VoiceEffectDialogUtil;
import com.cashgate.chobi.addon.livestream.MainActivity;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.helper.MyFirebaseMessagingService;
import com.cashgate.chobi.model.GetSet;
import com.cashgate.chobi.model.StartStreamResponse;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.SharedPref;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.callback.IZegoApiCalledEventHandler;
import im.zego.zegoexpress.callback.IZegoEventHandler;
import im.zego.zegoexpress.constants.ZegoAudioSourceType;
import im.zego.zegoexpress.constants.ZegoPlayerState;
import im.zego.zegoexpress.constants.ZegoPublishChannel;
import im.zego.zegoexpress.constants.ZegoRoomStateChangedReason;
import im.zego.zegoexpress.constants.ZegoScenario;
import im.zego.zegoexpress.constants.ZegoScreenCaptureExceptionType;
import im.zego.zegoexpress.constants.ZegoVideoSourceType;
import im.zego.zegoexpress.entity.ZegoAudioFrameParam;
import im.zego.zegoexpress.entity.ZegoCanvas;
import im.zego.zegoexpress.entity.ZegoEngineProfile;
import im.zego.zegoexpress.entity.ZegoScreenCaptureConfig;
import im.zego.zegoexpress.entity.ZegoUser;
import im.zego.zegoexpress.entity.ZegoVideoConfig;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.cashgate.chobi.addon.livestream.external.utils.ApiClient;
import com.cashgate.chobi.utils.TransparentProgressDialog;
import com.google.gson.Gson;

public class ScreenSharingStartFragment extends Fragment {

    View view;

    TextView userIDText;
    EditText roomIDEdit;
    EditText publishStreamIDEdit;
    TextView startScreenCaptureButton;
    EditText playStreamIDEdit;
    Button playButton;
    TextureView playView;
    TextView roomState;
    EditText encodeResolutionWidth;
    EditText encodeResolutionHeight;
    EditText frameRateEdit;
    EditText bitrateEdit;
    Switch captureAudioSwitch;
    Switch captureVideoSwitch;

    Spinner sampleRateSpinner;
    Spinner audioChannelSpinner;

    LinearLayout micLayImg, voicelay, liveCenterLay, TipsLay;
    ImageView micIcon;
    boolean isMicEnabled = true;

    String userID;
    String publishStreamID;
    String playStreamID;
    String roomID;
    ZegoExpressEngine engine;
    Long appID;
    String appSign;
    ZegoUser user;
    ImageView btnClose;

    ImageView userImagePo;

    ZegoScreenCaptureConfig screenCaptureConfig = new ZegoScreenCaptureConfig();

    Boolean isPlay = false;
    Boolean isPublish = false;

    private static final int SCREEN_CAPTURE_REQUEST_CODE = 1001;

    private ApiInterface apiInterface = null;

    private ArrayList<String> selectedMutualId = new ArrayList<>();

    private StartLiveViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_screen_sharing_start, container, false);

        // RESTORE FROM PREF
        // isPublish = SharedPref.isPublishing(requireContext());

        bindView();
        requestPermission();
        getAppIDAndUserIDAndAppSign();
        setDefaultValue();
        initEngineAndUser();
        prepareScreenCapture();
        setPlayButtonEvent();
      //  setEventHandler();
        setStartScreenCaptureButtonEvent();
        setApiCalledResult();
        setCaptureParamEvent();

        updateUI();

        return view;
    }

    public void bindView() {
        userIDText = view.findViewById(R.id.userID);
        roomIDEdit = view.findViewById(R.id.roomIDEdit);
        publishStreamIDEdit = view.findViewById(R.id.publishIDEdit);
        startScreenCaptureButton = view.findViewById(R.id.screenCaptureButton);
        playStreamIDEdit = view.findViewById(R.id.editPlayStreamID);
        playButton = view.findViewById(R.id.playButton);
        playView = view.findViewById(R.id.playView);
        roomState = view.findViewById(R.id.roomState);
        encodeResolutionWidth = view.findViewById(R.id.encodeResolutionWidth);
        encodeResolutionHeight = view.findViewById(R.id.encodeResolutionHeight);
        frameRateEdit = view.findViewById(R.id.frameRateEdit);
        bitrateEdit = view.findViewById(R.id.bitrateEdit);
        captureAudioSwitch = view.findViewById(R.id.captureAudio);
        captureVideoSwitch = view.findViewById(R.id.captureVideo);
        sampleRateSpinner = view.findViewById(R.id.sampleRateSpinner);
        audioChannelSpinner = view.findViewById(R.id.audioChannelSpinner);
        btnClose = view.findViewById(R.id.btnCancel);
        userImagePo = view.findViewById(R.id.user_image_po);
        micLayImg = view.findViewById(R.id.micLayImg);
        voicelay = view.findViewById(R.id.voicelay);
        liveCenterLay = view.findViewById(R.id.liveCenterLay);
        TipsLay = view.findViewById(R.id.TipsLay);
        micIcon = view.findViewById(R.id.micIcon);

        btnClose.setOnClickListener(v -> {
            requireActivity().finish();
        });
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        viewModel = new ViewModelProvider(this, new StartLiveViewModelFactory(apiInterface))
                .get(StartLiveViewModel.class);

        // pauseExternalAudio(requireContext());

        Log.e("TAG", "onCreate: " + GetSet.getAuthToken());

        viewModel.getStreamState().observe(this, new Observer<StreamUiState>() {
            @Override
            public void onChanged(StreamUiState state) {

                if (state instanceof StreamUiState.Loading) {

                    TransparentProgressDialog.Companion.showProgressDialog(requireActivity());

                } else if (state instanceof StreamUiState.Success) {
                    StreamUiState.Success successState = (StreamUiState.Success) state;
                    TransparentProgressDialog.Companion.hideProgress();

                    startStreamAPI(
                            successState.getTitle(),
                            successState.getStreamName(),
                            successState.getInviteLink(),
                            successState.getStreamToken(),
                            taskId -> {
                                if (isAdded()) {
                                    Intent intent = new Intent(requireContext(), LiveScreenShareActivity.class);
                                    intent.putExtra("host", true);
                                    intent.putExtra("liveID", successState.getStreamName());
                                    intent.putExtra("enableMic", captureAudioSwitch.isChecked());
                                    intent.putExtra(StreamConstants.TAG_INVITE_LINK, successState.getInviteLink());
                                    startActivity(intent);
                                    requireActivity().finish();
                                }
                            });

                } else if (state instanceof StreamUiState.Error) {
                    StreamUiState.Error errorState = (StreamUiState.Error) state;
                    TransparentProgressDialog.Companion.hideProgress();
                    Toast.makeText(requireContext(), errorState.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void setDefaultValue() {
        roomID = "0033";
        publishStreamID = "0033";
        playStreamID = "0033";
        userIDText.setText(userID);

        captureVideoSwitch.setChecked(true);
        captureAudioSwitch.setChecked(true);
        sampleRateSpinner.setSelection(2);
        audioChannelSpinner.setSelection(1);

        Glide.with(requireContext())
                .load(com.cashgate.chobi.model.GetSet.getUserImage())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(userImagePo);

        userImagePo.setAlpha(0.1f);
        setMicLayView(isMicEnabled);
    }

    public void getAppIDAndUserIDAndAppSign() {
        appID = KeyCenter.getInstance().getAppID();
        userID = UserIDHelper.getInstance().getUserID();
        appSign = KeyCenter.getInstance().getAppSign();
    }

    public void initEngineAndUser() {
        ZegoEngineProfile profile = new ZegoEngineProfile();
        profile.appID = appID;
        profile.appSign = appSign;
        profile.scenario = ZegoScenario.BROADCAST;
        profile.application = requireActivity().getApplication();

        engine = ZegoExpressEngine.createEngine(profile, null);
        user = new ZegoUser(userID);
    }

    public void prepareScreenCapture() {
        engine.enableHardwareEncoder(true);
        engine.setVideoSource(ZegoVideoSourceType.SCREEN_CAPTURE, ZegoPublishChannel.AUX);
        engine.setAudioSource(ZegoAudioSourceType.SCREEN_CAPTURE, ZegoPublishChannel.AUX);
    }

    public void setStartScreenCaptureButtonEvent() {
        startScreenCaptureButton.setOnClickListener(v -> {
            if (isPublish) {
                engine.stopScreenCapture();
                engine.stopPublishingStream(ZegoPublishChannel.AUX);
                engine.logoutRoom(roomID);
                isPublish = false;
                SharedPref.setPublishing(requireContext(), false);
            } else {
                isPublish = true;
                SharedPref.setPublishing(requireContext(), true);
                viewModel.getStreamName(GetSet.getUserId(), "public", "games");
            }

            updateUI();
        });
    }

    public void setPlayButtonEvent() {
        playButton.setOnClickListener(v -> {
            if (isPlay) {
                engine.stopPlayingStream(playStreamID);
                isPlay = false;
            } else {
                playStreamID = playStreamIDEdit.getText().toString();
                engine.startPlayingStream(playStreamID, new ZegoCanvas(playView));
                isPlay = true;
            }
            updateUI();
        });
    }

    public void updateUI() {
        /*
         * if (isPublish) {
         * startScreenCaptureButton.setText(getString(R.string.stop_screen_capture));
         * } else {
         * startScreenCaptureButton.setText(getString(R.string.start_screen_capture));
         * }
         */

        if (isPlay) {
            playButton.setText(getString(R.string.stop_playing));
        } else {
            playButton.setText(getString(R.string.start_playing));
        }
    }

    public void loginRoom() {
        roomID = roomIDEdit.getText().toString();
        engine.loginRoom(roomID, user);
    }

    public void setVideoConfig() {
        ZegoVideoConfig videoConfig = engine.getVideoConfig(ZegoPublishChannel.AUX);
        videoConfig.encodeHeight = Integer.parseInt(encodeResolutionHeight.getText().toString());
        videoConfig.encodeWidth = Integer.parseInt(encodeResolutionWidth.getText().toString());
        videoConfig.fps = Integer.parseInt(frameRateEdit.getText().toString());
        videoConfig.bitrate = Integer.parseInt(bitrateEdit.getText().toString());
        engine.setVideoConfig(videoConfig, ZegoPublishChannel.AUX);
    }

    public void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[] {
                    "android.permission.RECORD_AUDIO",
                    "android.permission.FOREGROUND_SERVICE"
            }, 101);
        }
    }

    public void setEventHandler() {
        engine.setEventHandler(new IZegoEventHandler() {
            @Override
            public void onRoomStateChanged(String roomID, ZegoRoomStateChangedReason reason, int errorCode,
                    JSONObject extendedData) {
                ZegoViewUtil.UpdateRoomState(roomState, reason);
            }
        });

    }

    public void setCaptureParamEvent() {
        captureVideoSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            screenCaptureConfig.captureVideo = isChecked;
            engine.updateScreenCaptureConfig(screenCaptureConfig);
        });

        captureAudioSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            screenCaptureConfig.captureAudio = isChecked;
            engine.updateScreenCaptureConfig(screenCaptureConfig);
            isMicEnabled = isChecked;
            setMicLayView(isChecked);
        });

        if (micLayImg != null) {
            micLayImg.setOnClickListener(v -> {
                isMicEnabled = !isMicEnabled;
                captureAudioSwitch.setChecked(isMicEnabled);
                setMicLayView(isMicEnabled);
            });
        }

        voicelay.setOnClickListener(v -> {
            VoiceEffectDialogUtil.showVoiceEffectBottomSheet(requireContext());
        });

        liveCenterLay.setOnClickListener(v -> {
            requireActivity().finish();
        });

        TipsLay.setOnClickListener(v -> {
            TipsBottomSheetScreenShare sheet = new TipsBottomSheetScreenShare();
            sheet.show(getParentFragmentManager(), "TipsBottomSheet");
        });
    }

    private void setMicLayView(boolean microphoneOpen) {
        if (getContext() == null)
            return;
        int color = microphoneOpen ? androidx.core.content.ContextCompat.getColor(getContext(), R.color.white)
                : androidx.core.content.ContextCompat.getColor(getContext(), R.color.colorPrimary);
        if (micIcon != null) {
            micIcon.setColorFilter(color);
        }
    }

    public void setApiCalledResult() {
        ZegoExpressEngine.setApiCalledCallback(new IZegoApiCalledEventHandler() {
            @Override
            public void onApiCalledResult(int errorCode, String funcName, String info) {
                // optional logging
            }
        });
    }

    // Api
    private void startStreamAPI(String title,
            String streamName,
            String inviteLink,
            String streamToken,
            OnTaskCreatedListener onTaskCreated) {

        HashMap<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put(StreamConstants.TAG_TITLE, "title");
        map.put(StreamConstants.TAG_NAME, streamName);
        map.put(com.cashgate.chobi.utils.Constants.TAG_TYPE, "games");
        map.put(StreamConstants.TAG_STREAM_TOKEN, streamToken);
        map.put(StreamConstants.TAG_INVITE_LINK, inviteLink);
        map.put(StreamConstants.TAG_RECORDING, String.valueOf(false));
        map.put(StreamConstants.TAG_GROUP_MEMBERS, TextUtils.join(",", selectedMutualId));
        map.put("mode", "public");
        map.put("stream_type", "games");

        Log.e("TAG", "startStreamAPI: " + new Gson().toJson(map));

        if (apiInterface != null) {
            apiInterface.startStream(map).enqueue(new Callback<StartStreamResponse>() {
                @Override
                public void onResponse(Call<StartStreamResponse> call,
                        Response<StartStreamResponse> response) {

                    Log.e("TAG", "startStream: response-> " + map + " " + new Gson().toJson(response.body()));

                    if (response.isSuccessful()
                            && response.body() != null
                            && com.cashgate.chobi.utils.Constants.TAG_TRUE.equals(response.body().getStatus())) {

                        com.cashgate.chobi.utils.Constants.TAG_STREAM_HOST = true;

                        onTaskCreated.onTaskCreated(response.body().getTaskId());

                        if (isAdded()) {
                            Context ctx = getContext();
                            if (ctx != null) {
                                MyFirebaseMessagingService.clearAllNotifications(ctx);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<com.cashgate.chobi.model.StartStreamResponse> call, Throwable t) {
                    Log.e("TAG", "startStream: Params-> " + map, t);
                }
            });
        }
    }
}