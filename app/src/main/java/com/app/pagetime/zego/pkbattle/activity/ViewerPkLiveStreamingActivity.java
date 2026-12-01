package com.app.pagetime.zego.pkbattle.activity;

import android.Manifest;
import android.animation.Animator;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.app.pagetime.R;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.CommonResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.Gift;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.model.UpdateStreamRequest;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.EdgeToEdgeHelper;
import com.app.pagetime.utils.ImageUtils;
import com.app.pagetime.utils.SharedPref;
import com.airbnb.lottie.LottieAnimationView;
import com.app.pagetime.external.heartlayout.HeartLayout;
import com.app.pagetime.zego.pkbattle.chat.PkLiveChatSocketHelper;
import com.app.pagetime.zego.pkbattle.chat.PkLiveViewerAvatar;
import com.app.pagetime.zego.pkbattle.cohost.PkMultiLiveGridHelper;
import com.app.pagetime.zego.pkbattle.gifts.PkLiveGiftAnimationHelper;
import com.app.pagetime.zego.pkbattle.gifts.PkLiveGiftUrls;
import com.app.pagetime.zego.pkbattle.gifts.PkLiveSendGiftsDialog;
import com.app.pagetime.zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.app.pagetime.zego.pkbattle.internal.sdk.components.express.ZEGOVideoView;
import com.app.pagetime.zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler;
import com.app.pagetime.zego.pkbattle.messages.PkFadingMessagesRecyclerView;
import com.app.pagetime.zego.pkbattle.messages.PkLiveMessageModel;
import com.app.pagetime.zego.pkbattle.messages.PkLiveMessagesAdapter;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import im.zego.zegoexpress.constants.ZegoScenario;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ViewerPkLiveStreamingActivity extends AppCompatActivity {

    public static final String TAG_ZEGO = "TAG_ZEGO";
    private static final String TAG = "ViewerPkLive";

    private ZEGOVideoView hostView;
    private RoundedImageView imgHostAvatar;
    private TextView txtHostName;
    private TextView txtViewerCount;
    private RoundedImageView imgViewerAvatar1;
    private RoundedImageView imgViewerAvatar2;
    private TextView txtDiamondCount;
    private TextView txtHeartCount;
    private ProgressBar progressBar;
    private ImageButton btnClose;
    private EditText edtSendBlastMessage;
    private ImageView btnSendBlast;
    private View btnMore;
    private ImageView imgMoreAction;
    private View layoutMoreMenu;
    private boolean moreMenuOpen;
    private PkFadingMessagesRecyclerView layoutMessages;
    private PkLiveMessagesAdapter messagesAdapter;

    private String liveID = "";
    private String streamName = "";
    private String title = "";
    private String hostId = "";
    private String hostName = "";
    private String hostImage = "";
    private String type = Constants.TAG_LIVE;
    private String inviteApiLink = "";
    private String followSts = "";

    private boolean leaving;
    private boolean playingHostStream;
    private boolean stopInProgress;
    private boolean cohostConnecting;
    private boolean isLocalCohost;
    private boolean cohostMicEnabled = true;
    private long liveStartMs;
    private int likeCount;
    private boolean likeAnimating;
    private long lastLikeTapMs;
    /** Likes blocked when {@code _toggleLike} is "false" or {@code like_disable} is true. */
    private boolean likeDisable = true;
    private boolean mirrorDisable = true;

    private static final int REQ_COHOST_PERMISSIONS = 2401;

    private View likeLay;
    private LottieAnimationView likeLottie;
    private HeartLayout heartLay;
    private String userLikeColor = StreamConstants.LIKE_COLOR[0];
    private ApiInterface apiInterface;
    private PkLiveChatSocketHelper chatSocketHelper;
    private IExpressEngineEventHandler expressEventHandler;
    private FrameLayout multiLiveContainer;
    private PkMultiLiveGridHelper multiLiveGridHelper;
    private BottomSheetDialog pkCohostProfileDialog;
    /** userId → avatar from stream_cohost_list (for profile dialog). */
    private final Map<String, String> cohostAvatarById = new HashMap<>();
    private FrameLayout giftPlayerLay;
    private ImageView imgGiftAnimFallback;
    private PkLiveGiftAnimationHelper giftAnimationHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_viewer_pk_live_streaming);
        EdgeToEdgeHelper.keepLiveContentClearOfSystemBars(this);

        bindViews();
        readIntent();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        bindHostHeader();
        setupLiveMessages();
        wireBottomChat();
        wireViewerMoreMenu();
        wireLikeDoubleTap();

        btnClose.setOnClickListener(v -> {
            setMoreMenuOpen(false);
            if (isLocalCohost) {
                showCohostExitOptionsDialog();
            } else {
                leaveAndFinish();
            }
        });

        PkLiveStreamingActivity.isInLiveHost = false;
        Constants.isInStream = true;
        liveStartMs = System.currentTimeMillis();

        showProgress(true);
        listenSDKEvent();
        ensureSignedInThenLoginRoom();
    }

    private void initLiveChatSocket() {
        if (chatSocketHelper != null) {
            return;
        }
        // Prefer API stream_name for socket room so join/gift match host broadcasts.
        String name = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (TextUtils.isEmpty(name)) {
            return;
        }
        // Defer _userJoined until after streamdetails chat history so setItems cannot wipe it.
        chatSocketHelper = new PkLiveChatSocketHelper(this, name, false, true,
                new PkLiveChatSocketHelper.Listener() {
            @Override
            public void onCommentReceived(String userId, String username, String message, String userImage) {
                runOnUiThread(() -> {
                    // Skip echo of own optimistic comment
                    if (TextUtils.equals(userId, GetSet.getUserId())) {
                        return;
                    }
                    appendLiveComment(username, message);
                });
            }

            @Override
            public void onLikeReceived(String userId, String likeColor) {
                runOnUiThread(() -> {
                    if (TextUtils.equals(userId, GetSet.getUserId())) {
                        return;
                    }
                    playHeartAnimation(likeColor);
                    bumpLikeCount();
                });
            }

            @Override
            public void onUserJoined(String userName, String viewCount, List<PkLiveViewerAvatar> viewers) {
                runOnUiThread(() -> applyUserJoined(userName, viewCount, viewers));
            }

            @Override
            public void onToggleLike(boolean toggleOn) {
                runOnUiThread(() -> likeDisable = !toggleOn);
            }

            @Override
            public void onToggleMirror(boolean toggleOn) {
                // Host applies Zego publish mirror; viewer keeps flag in sync.
                runOnUiThread(() -> mirrorDisable = !toggleOn);
            }

            @Override
            public void onGiftReceived(Gift gift, String fromUserId,
                                       String senderName, String receiverName,
                                       long earnedGem) {
                runOnUiThread(() -> {
                    // Always refresh stream diamonds from server earned_gem.
                    applyEarnedGemCount(earnedGem);
                    if (multiLiveGridHelper != null) {
                        String targetUserId = !TextUtils.isEmpty(hostId) ? hostId : "";
                        if (earnedGem >= 0 && !TextUtils.isEmpty(targetUserId)) {
                            multiLiveGridHelper.setGiftCount(targetUserId, earnedGem);
                        } else if (!TextUtils.isEmpty(targetUserId)) {
                            multiLiveGridHelper.incrementGiftCount(targetUserId, 1);
                        }
                    }
                    if (TextUtils.equals(fromUserId, GetSet.getUserId())) {
                        return;
                    }
                    if (gift == null) {
                        return;
                    }
                    appendGiftChatMessage(senderName, receiverName, gift);
                    if (giftAnimationHelper != null) {
                        giftAnimationHelper.enqueueGift(gift);
                    }
                });
            }

            @Override
            public void onGiftSendSucceeded(long totalGems) {
                runOnUiThread(() -> {
                    if (totalGems >= 0) {
                        GetSet.setGems(totalGems);
                        SharedPref.putLong(SharedPref.GEMS, totalGems);
                    }
                });
            }

            @Override
            public void onGiftSendFailed(String message) {
                runOnUiThread(() -> Toast.makeText(ViewerPkLiveStreamingActivity.this,
                        TextUtils.isEmpty(message)
                                ? getString(R.string.something_went_wrong_try_again)
                                : message,
                        Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onCohostAccepted(String fromUserId, String toUserId, String cohostStreamId) {
                runOnUiThread(() -> handleCohostAccepted(fromUserId, toUserId, cohostStreamId));
            }

            @Override
            public void onMicStatusReceived(String userId, boolean open) {
                runOnUiThread(() -> {
                    if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.setMicStatus(userId, open);
                    }
                    if (isLocalCohost && TextUtils.equals(userId, GetSet.getUserId())) {
                        cohostMicEnabled = open;
                        try {
                            ZEGOSDKManager.getInstance().expressService.openMicrophone(open);
                        } catch (Exception e) {
                            Log.w(TAG, "onMicStatusReceived openMicrophone: " + e.getMessage());
                        }
                    }
                });
            }

            @Override
            public void onCohostRemoved(String fromUserId, String toUserId) {
                runOnUiThread(() -> {
                    if (isLocalCohost && TextUtils.equals(toUserId, GetSet.getUserId())) {
                        switchToViewerMode();
                    } else if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.removeUser(toUserId);
                    }
                });
            }

            @Override
            public void onCohostLeftReceived(String userId) {
                runOnUiThread(() -> {
                    if (isLocalCohost && TextUtils.equals(userId, GetSet.getUserId())) {
                        switchToViewerMode();
                    } else if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.removeUser(userId);
                    }
                });
            }

            @Override
            public void onLiveEndedReceived() {
                runOnUiThread(() -> {
                    Toast.makeText(ViewerPkLiveStreamingActivity.this,
                            R.string.pk_live_ended, Toast.LENGTH_SHORT).show();
                    leaveAndFinish();
                });
            }
        });
    }

    /**
     * Host accepted this viewer — {@code _subscribeStream} as cohost then publish multi-live.
     */
    private void handleCohostAccepted(String fromUserId, String toUserId, String cohostStreamId) {
        Log.e(TAG, "cohost_accepted from=" + fromUserId + " to=" + toUserId
                + " streamId=" + cohostStreamId);
        if (leaving || TextUtils.isEmpty(toUserId)) {
            return;
        }
        if (!TextUtils.equals(toUserId, GetSet.getUserId())) {
            // Another guest was accepted — multi grid will pick up their stream via SDK.
            return;
        }
        if (isLocalCohost || cohostConnecting) {
            return;
        }
        requestCohostPermissionsThenConnect();
    }

    private void requestCohostPermissionsThenConnect() {
        String[] needed = {Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO};
        List<String> missing = new ArrayList<>();
        for (String p : needed) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                missing.add(p);
            }
        }
        if (!missing.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    missing.toArray(new String[0]), REQ_COHOST_PERMISSIONS);
            return;
        }
        connectAsMultiLiveCohost();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_COHOST_PERMISSIONS) {
            return;
        }
        boolean allGranted = grantResults.length > 0;
        for (int r : grantResults) {
            if (r != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                break;
            }
        }
        if (allGranted) {
            connectAsMultiLiveCohost();
        } else {
            Toast.makeText(this, R.string.pk_cohost_permission_needed, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * After accept: subscribe as cohost + startCoHost publish + switch to multi grid.
     * Single-live play path stays intact until multi seats &gt; 1.
     */
    private void connectAsMultiLiveCohost() {
        if (leaving || isLocalCohost || cohostConnecting) {
            return;
        }
        cohostConnecting = true;
        try {
            initLiveChatSocket();
            if (chatSocketHelper != null) {
                chatSocketHelper.subscribeAsCohost();
            }
            // Stop full-screen host play; multi grid will rebind host + local preview.
            try {
                if (hostView != null && playingHostStream) {
                    hostView.stopPlayRemoteAudioVideo();
                }
            } catch (Exception ignored) {
            }
            playingHostStream = false;

            if (multiLiveGridHelper != null) {
                multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());
                if (!TextUtils.isEmpty(hostId)) {
                    String name = TextUtils.isEmpty(hostName) ? hostId : hostName;
                    ZEGOSDKUser host = new ZEGOSDKUser(hostId, name);
                    ZEGOLiveStreamingManager.getInstance().setHostUser(host);
                    multiLiveGridHelper.upsertUser(host);
                }
                String meName = GetSet.getName();
                if (TextUtils.isEmpty(meName)) {
                    meName = GetSet.getUserName();
                }
                multiLiveGridHelper.upsertUser(new ZEGOSDKUser(GetSet.getUserId(),
                        !TextUtils.isEmpty(meName) ? meName : GetSet.getUserId()));
            }

            ZEGOLiveStreamingManager.getInstance().startCoHost();
            isLocalCohost = true;
            cohostMicEnabled = true;
            if (multiLiveGridHelper != null) {
                multiLiveGridHelper.setMicStatus(GetSet.getUserId(), true);
            }
            Toast.makeText(this, R.string.pk_cohost_accepted, Toast.LENGTH_SHORT).show();
            Log.e(TAG_ZEGO, "viewer connected as multi-live cohost");

            // Multi-live only: updatestream → streamdetails (does not touch single-live join).
            updateMultiLiveStreamThenDetails();
        } catch (Exception e) {
            Log.e(TAG, "connectAsMultiLiveCohost: " + e.getMessage());
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        } finally {
            cohostConnecting = false;
        }
    }

    /**
     * After cohost accept: POST /livestreams/updatestream then POST /livestreams/streamdetails.
     * Additive — does not change single-live viewer join.
     */
    private void updateMultiLiveStreamThenDetails() {
        if (!NetworkReceiver.isConnected() || apiInterface == null) {
            Log.w(TAG, "updateMultiLiveStreamThenDetails skipped — offline");
            return;
        }
        String streamId = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (TextUtils.isEmpty(streamId)) {
            Log.w(TAG, "updateMultiLiveStreamThenDetails skipped — empty stream_id");
            return;
        }
        String userName = GetSet.getName();
        if (TextUtils.isEmpty(userName)) {
            userName = GetSet.getUserName();
        }
        if (TextUtils.isEmpty(userName)) {
            userName = "User";
        }
        UpdateStreamRequest body = new UpdateStreamRequest(
                streamId,
                StreamConstants.TAG_TYPE_MULTIPLE,
                GetSet.getUserId(),
                userName,
                StreamConstants.TAG_USER_TYPE_COHOST);

        Log.e(TAG, "multi updatestream: " + new Gson().toJson(body));
        apiInterface.updateStream(body).enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommonResponse> call,
                                   @NonNull Response<CommonResponse> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Log.e(TAG, "multi updatestream response: " + new Gson().toJson(response.body()));
                fetchMultiLiveStreamDetails();
            }

            @Override
            public void onFailure(@NonNull Call<CommonResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "multi updatestream failure", t);
                if (!isFinishing() && !isDestroyed()) {
                    fetchMultiLiveStreamDetails();
                }
            }
        });
    }

    private void toggleCohostMute() {
        if (!isLocalCohost) {
            return;
        }
        cohostMicEnabled = !cohostMicEnabled;
        try {
            ZEGOSDKManager.getInstance().expressService.openMicrophone(cohostMicEnabled);
        } catch (Exception e) {
            Log.w(TAG, "toggleCohostMute: " + e.getMessage());
        }
        if (multiLiveGridHelper != null) {
            multiLiveGridHelper.setMicStatus(GetSet.getUserId(), cohostMicEnabled);
        }
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendMicStatus(cohostMicEnabled);
        }
    }

    private void showCohostExitOptionsDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.pk_cohost_leave_stage);
        builder.setItems(new CharSequence[]{
                getString(R.string.pk_cohost_switch_to_viewer),
                getString(R.string.pk_leave_live_stream),
                getString(R.string.cancel)
        }, (dialog, which) -> {
            if (which == 0) {
                switchToViewerMode();
            } else if (which == 1) {
                leaveAndFinish();
            } else {
                dialog.dismiss();
            }
        });
        builder.show();
    }

    private void switchToViewerMode() {
        if (!isLocalCohost) {
            return;
        }
        Log.e(TAG, "cohost switching to viewer mode");
        try {
            ZEGOLiveStreamingManager.getInstance().endCoHost();
        } catch (Exception e) {
            Log.w(TAG, "endCoHost failed: " + e.getMessage());
        }
        isLocalCohost = false;
        cohostMicEnabled = true;

        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendCohostLeft();
            chatSocketHelper.subscribeAsViewer();
        }

        updateStreamToViewerMode();

        if (multiLiveGridHelper != null) {
            multiLiveGridHelper.setLocalPreviewUserId(null);
            multiLiveGridHelper.removeUser(GetSet.getUserId());
            if (!multiLiveGridHelper.isMultiActive()) {
                if (hostView != null) {
                    hostView.setVisibility(View.VISIBLE);
                }
                playHostStream(hostId, hostName);
            }
        } else {
            if (hostView != null) {
                hostView.setVisibility(View.VISIBLE);
            }
            playHostStream(hostId, hostName);
        }

        Toast.makeText(this, R.string.pk_cohost_switched_to_viewer, Toast.LENGTH_SHORT).show();
    }

    private void updateStreamToViewerMode() {
        if (!NetworkReceiver.isConnected() || apiInterface == null) {
            return;
        }
        String streamId = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (TextUtils.isEmpty(streamId)) {
            return;
        }
        String userName = GetSet.getName();
        if (TextUtils.isEmpty(userName)) {
            userName = GetSet.getUserName();
        }
        if (TextUtils.isEmpty(userName)) {
            userName = "User";
        }
        UpdateStreamRequest body = new UpdateStreamRequest(
                streamId,
                StreamConstants.TAG_TYPE_SINGLE,
                GetSet.getUserId(),
                userName,
                StreamConstants.TAG_USER_TYPE_VIEWER);

        Log.e(TAG, "viewer updatestream (switch from cohost): " + new Gson().toJson(body));
        apiInterface.updateStream(body).enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(@NonNull Call<CommonResponse> call,
                                   @NonNull Response<CommonResponse> response) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Log.e(TAG, "viewer updatestream response: " + new Gson().toJson(response.body()));
                fetchMultiLiveStreamDetails();
            }

            @Override
            public void onFailure(@NonNull Call<CommonResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "viewer updatestream failure", t);
                if (!isFinishing() && !isDestroyed()) {
                    fetchMultiLiveStreamDetails();
                }
            }
        });
    }

    private void fetchMultiLiveStreamDetails() {
        String name = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (!NetworkReceiver.isConnected() || apiInterface == null || TextUtils.isEmpty(name)) {
            return;
        }
        Log.e(TAG, "multi streamdetails user_id=" + GetSet.getUserId() + " name=" + name);
        apiInterface.getStreamDetails(GetSet.getUserId(), name)
                .enqueue(new Callback<StreamDetails>() {
                    @Override
                    public void onResponse(@NonNull Call<StreamDetails> call,
                                           @NonNull Response<StreamDetails> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (!response.isSuccessful() || response.body() == null
                                || !Constants.TAG_TRUE.equals(response.body().getStatus())) {
                            Log.w(TAG, "multi streamdetails unsuccessful");
                            return;
                        }
                        StreamDetails details = response.body();
                        applyStreamDetailsToHeader(details);
                        applyToggleFlagsFromStreamDetails(details);
                        applyStreamCohostListFromDetails(details);
                        Log.e(TAG, "multi streamdetails ok cohosts="
                                + (details.getStreamCohostList() == null
                                ? 0 : details.getStreamCohostList().size()));
                    }

                    @Override
                    public void onFailure(@NonNull Call<StreamDetails> call, @NonNull Throwable t) {
                        Log.e(TAG, "multi streamdetails failed", t);
                    }
                });
    }

    private void applyStreamCohostListFromDetails(@Nullable StreamDetails details) {
        if (details == null || details.getStreamCohostList() == null
                || multiLiveGridHelper == null) {
            return;
        }
        if (isLocalCohost) {
            multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());
        }
        for (StreamDetails.StreamCohost item : details.getStreamCohostList()) {
            if (item == null || TextUtils.isEmpty(item.getUserId())) {
                continue;
            }
            String uname = !TextUtils.isEmpty(item.getUserName())
                    ? item.getUserName() : item.getUserId();
            if (!TextUtils.isEmpty(item.getUserImage())) {
                cohostAvatarById.put(item.getUserId(), item.getUserImage());
            }
            multiLiveGridHelper.upsertUser(new ZEGOSDKUser(item.getUserId(), uname));
        }
    }

    /** Multi-live seat tap → cohost profile bottom sheet. */
    private void showCohostProfileDialog(@Nullable String userId, @Nullable String userName) {
        if (isFinishing() || isDestroyed() || TextUtils.isEmpty(userId)) {
            return;
        }
        if (pkCohostProfileDialog != null && pkCohostProfileDialog.isShowing()) {
            return;
        }

        String name = !TextUtils.isEmpty(userName) ? userName : "Guest";
        if (TextUtils.equals(userId, hostId) && !TextUtils.isEmpty(hostName)) {
            name = hostName;
        }
        String avatarUrl = cohostAvatarById.containsKey(userId)
                ? cohostAvatarById.get(userId) : "";
        if (TextUtils.isEmpty(avatarUrl) && TextUtils.equals(userId, hostId)) {
            avatarUrl = hostImage;
        }

        try {
            pkCohostProfileDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_cohost_profile, null);
            pkCohostProfileDialog.setContentView(sheet);
            pkCohostProfileDialog.setCancelable(true);
            pkCohostProfileDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }
            if (pkCohostProfileDialog.getWindow() != null) {
                pkCohostProfileDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            TextView txtName = sheet.findViewById(R.id.txtCohostProfileName);
            TextView txtMeta = sheet.findViewById(R.id.txtCohostMeta);
            TextView txtBio = sheet.findViewById(R.id.txtCohostBio);
            RoundedImageView imgPhoto = sheet.findViewById(R.id.imgCohostProfilePhoto);
            EditText edtMessage = sheet.findViewById(R.id.edtCohostMessage);
            View btnSend = sheet.findViewById(R.id.btnCohostSend);
            View btnGift = sheet.findViewById(R.id.btnCohostGift);
            View btnBlock = sheet.findViewById(R.id.btnBlockUser);
            View btnMore = sheet.findViewById(R.id.btnCohostMore);

            if (txtName != null) {
                txtName.setText(name);
            }
            if (txtMeta != null) {
                txtMeta.setText(R.string.pk_cohost_profile_meta_placeholder);
            }
            if (txtBio != null) {
                txtBio.setText(getString(R.string.pk_cohost_profile_bio_empty, name));
            }
            if (imgPhoto != null) {
                RequestOptions options = new RequestOptions()
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .diskCacheStrategy(DiskCacheStrategy.ALL);
                if (!TextUtils.isEmpty(avatarUrl)) {
                   // Glide.with(this).load(ImageUtils.getImageUrl(avatarUrl)).apply(options).into(imgPhoto);
                } else {
                    imgPhoto.setImageResource(R.mipmap.ic_launcher);
                }
            }

            View.OnClickListener dismiss = v -> {
                if (pkCohostProfileDialog != null && pkCohostProfileDialog.isShowing()) {
                    pkCohostProfileDialog.dismiss();
                }
            };
            if (btnBlock != null) {
                btnBlock.setOnClickListener(dismiss);
            }
            if (btnMore != null) {
                btnMore.setOnClickListener(dismiss);
            }
            if (btnGift != null) {
                btnGift.setOnClickListener(v -> {
                    dismiss.onClick(v);
                    showSendGiftsDialog();
                });
            }
            if (btnSend != null) {
                btnSend.setOnClickListener(v -> {
                    String msg = edtMessage != null && edtMessage.getText() != null
                            ? edtMessage.getText().toString().trim() : "";
                    if (TextUtils.isEmpty(msg)) {
                        return;
                    }
                    if (edtMessage != null) {
                        edtMessage.setText("");
                    }
                    dismiss.onClick(v);
                });
            }

            pkCohostProfileDialog.setOnShowListener(dialogInterface -> {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                if (bottomSheet == null) {
                    return;
                }
                bottomSheet.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setSkipCollapsed(true);
                behavior.setHideable(true);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            });

            pkCohostProfileDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "showCohostProfileDialog failed", e);
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    @Nullable
    private String lastJoinUserName;
    private long lastJoinAtMs;

    private void applyUserJoined(String userName, String viewCount, List<PkLiveViewerAvatar> viewers) {
        if (!TextUtils.isEmpty(viewCount) && txtViewerCount != null) {
            txtViewerCount.setText(viewCount);
        }
        if (!TextUtils.isEmpty(userName) && messagesAdapter != null) {
            // Drop duplicate join (local emit + server echo, or history race).
            long now = System.currentTimeMillis();
            if (TextUtils.equals(userName, lastJoinUserName) && (now - lastJoinAtMs) < 3000L) {
                Log.w(TAG, "join duplicate ignored: " + userName);
            } else {
                lastJoinUserName = userName;
                lastJoinAtMs = now;
                messagesAdapter.addMessage(PkLiveMessageModel.join(
                        "",
                        userName,
                        Color.WHITE,
                        " joined"));
                if (layoutMessages != null) {
                    layoutMessages.post(() -> layoutMessages.scrollToPosition(
                            Math.max(0, messagesAdapter.getItemCount() - 1)));
                }
            }
        }
        bindViewerAvatars(viewers);
    }

    private void bindViewerAvatars(List<PkLiveViewerAvatar> viewers) {
        String image1 = null;
        String image2 = null;
        if (viewers != null) {
            if (viewers.size() > 0) {
                image1 = viewers.get(0).getImage();
            }
            if (viewers.size() > 1) {
                image2 = viewers.get(1).getImage();
            }
        }
        loadViewerAvatar(imgViewerAvatar1, image1);
        loadViewerAvatar(imgViewerAvatar2, image2);
    }

    private void loadViewerAvatar(RoundedImageView imageView, String image) {
        if (imageView == null || isFinishing() || isDestroyed()) {
            return;
        }
        String url = image;
        if (!TextUtils.isEmpty(image) && !image.startsWith("http")) {
            url = Constants.IMAGE_URL + image;
        }
        if (TextUtils.isEmpty(url)) {
            imageView.setImageResource(R.drawable.user_white);
            return;
        }
        Glide.with(this)
                .load(url)
                .apply(RequestOptions.circleCropTransform())
                .placeholder(R.drawable.user_white)
                .error(R.drawable.user_white)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView);
    }

    private void wireLikeDoubleTap() {
        if (hostView == null) {
            return;
        }
        // Same idea as Chobi likeTouchListener — tap video area to like + play Lottie
        hostView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                onScreenLikeTap();
            }
            return false;
        });
    }

    private void onScreenLikeTap() {
        if (likeDisable) {
            Toast.makeText(this, R.string.pk_hearts_disabled_by_host, Toast.LENGTH_SHORT).show();
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastLikeTapMs < 250L) {
            return;
        }
        lastLikeTapMs = now;
        playHeartAnimation(userLikeColor);
        playLikeLottie();
        sendLiveLike();
    }

    /** Same floating heart animation as PublishActivity / SubscribeActivity {@code heartLay.addHeart}. */
    private void playHeartAnimation(String likeColor) {
        if (heartLay == null) {
            return;
        }
        try {
            String color = !TextUtils.isEmpty(likeColor) ? likeColor : userLikeColor;
            heartLay.addHeart(Color.parseColor(color));
        } catch (Exception e) {
            try {
                heartLay.addHeart(Color.parseColor(userLikeColor));
            } catch (Exception ignored) {
            }
        }
    }

    /** Same as Chobi {@code playLikeLottie()}. */
    private void playLikeLottie() {
        likeLottie.setProgress(0f);
        if (likeAnimating) {
            likeLottie.cancelAnimation();
        }
        likeLottie.loop(false);
        likeLottie.removeAllAnimatorListeners();
        likeLottie.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                likeAnimating = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                likeAnimating = false;
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                likeAnimating = false;
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
            }
        });
        likeLottie.playAnimation();
    }

    private void sendLiveLike() {
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendLike(userLikeColor);
        }
        bumpLikeCount();
    }

    private void appendLiveComment(String username, String message) {
        if (messagesAdapter == null || TextUtils.isEmpty(message)) {
            return;
        }
        messagesAdapter.addMessage(PkLiveMessageModel.comment(
                TextUtils.isEmpty(username) ? "User" : username, message));
        scrollLiveMessagesToEnd();
    }

    /** Chat bubble like screenshot: {@code Awin: Sent Rose to Awin} + gift icon. */
    private void appendGiftChatMessage(@Nullable String senderName,
                                       @Nullable String receiverName,
                                       @NonNull Gift gift) {
        if (messagesAdapter == null) {
            return;
        }
        String sender = !TextUtils.isEmpty(senderName) ? senderName.trim() : "";
        if (TextUtils.isEmpty(sender)) {
            sender = GetSet.getUserName();
            if (TextUtils.isEmpty(sender)) {
                sender = GetSet.getName();
            }
        }
        if (TextUtils.isEmpty(sender)) {
            sender = "User";
        }
        String receiver = !TextUtils.isEmpty(receiverName) ? receiverName.trim() : "";
        if (TextUtils.isEmpty(receiver)) {
            receiver = hostName;
        }
        if (TextUtils.isEmpty(receiver) && txtHostName != null && txtHostName.getText() != null) {
            receiver = txtHostName.getText().toString().trim();
        }
        if (TextUtils.isEmpty(receiver)) {
            receiver = "Host";
        }
        String giftTitle = !TextUtils.isEmpty(gift.getGiftTitle()) ? gift.getGiftTitle() : "Gift";
        String body = getString(R.string.pk_sent_gift_to, giftTitle, receiver);
        String iconUrl = PkLiveGiftUrls.iconUrl(gift);
        messagesAdapter.addMessage(PkLiveMessageModel.gift(sender, body, iconUrl));
        scrollLiveMessagesToEnd();
    }

    private void scrollLiveMessagesToEnd() {
        if (layoutMessages != null && messagesAdapter != null) {
            layoutMessages.post(() -> layoutMessages.scrollToPosition(
                    Math.max(0, messagesAdapter.getItemCount() - 1)));
        }
    }

    private void bumpLikeCount() {
        likeCount++;
        if (txtHeartCount != null) {
            txtHeartCount.setText(String.valueOf(likeCount));
        }
    }

    /** Update header diamond count from {@code _sendGift.earned_gem}. */
    private void applyEarnedGemCount(long earnedGem) {
        if (earnedGem < 0 || txtDiamondCount == null) {
            return;
        }
        txtDiamondCount.setText(String.valueOf(earnedGem));
    }

    private void bindViews() {
        hostView = findViewById(R.id.hostView);
        multiLiveContainer = findViewById(R.id.multiLiveContainer);
        if (multiLiveContainer != null) {
            multiLiveGridHelper = new PkMultiLiveGridHelper(this, multiLiveContainer, hostView);
            // Viewer: name + mic chrome; remove (X) only shown for local cohost on their own tile
            multiLiveGridHelper.setShowRemoveControls(false);
            multiLiveGridHelper.setSeatActionListener(new PkMultiLiveGridHelper.SeatActionListener() {
                @Override
                public void onRemoveCohost(@NonNull String userId, @Nullable String userName) {
                    if (isLocalCohost && TextUtils.equals(userId, GetSet.getUserId())) {
                        showCohostExitOptionsDialog();
                    }
                }

                @Override
                public void onMicClick(@NonNull String userId, boolean mutedNow) {
                    if (isLocalCohost && TextUtils.equals(userId, GetSet.getUserId())) {
                        toggleCohostMute();
                    }
                }

                @Override
                public void onSeatClick(@NonNull String userId, @Nullable String userName) {
                    if (TextUtils.equals(userId, GetSet.getUserId())) {
                        return;
                    }
                    showCohostProfileDialog(userId, userName);
                }
            });
        }
        imgHostAvatar = findViewById(R.id.imgHostAvatar);
        txtHostName = findViewById(R.id.txtHostName);
        txtViewerCount = findViewById(R.id.txtViewerCount);
        imgViewerAvatar1 = findViewById(R.id.imgViewerAvatar1);
        imgViewerAvatar2 = findViewById(R.id.imgViewerAvatar2);
        txtDiamondCount = findViewById(R.id.txtDiamondCount);
        txtHeartCount = findViewById(R.id.txtHeartCount);
        progressBar = findViewById(R.id.progressBar);
        btnClose = findViewById(R.id.btnClose);
        edtSendBlastMessage = findViewById(R.id.edtSendBlastMessage);
        btnSendBlast = findViewById(R.id.btnSendBlast);
        btnMore = findViewById(R.id.btnMore);
        imgMoreAction = findViewById(R.id.imgMoreAction);
        layoutMoreMenu = findViewById(R.id.layoutMoreMenu);
        layoutMessages = findViewById(R.id.layoutMessages);
        likeLay = findViewById(R.id.likeLay);
        likeLottie = findViewById(R.id.likeLottie);
        heartLay = findViewById(R.id.heartLay);
        giftPlayerLay = findViewById(R.id.giftPlayerLay);
        imgGiftAnimFallback = findViewById(R.id.imgGiftAnimFallback);
        if (giftPlayerLay != null) {
            giftAnimationHelper = new PkLiveGiftAnimationHelper(this, giftPlayerLay, imgGiftAnimFallback);
        }
        int colorIndex = new Random().nextInt(StreamConstants.LIKE_COLOR.length);
        userLikeColor = StreamConstants.LIKE_COLOR[colorIndex].trim();
    }

    private void readIntent() {
        liveID = getIntent().getStringExtra("liveID");
        streamName = getIntent().getStringExtra(StreamConstants.TAG_STREAM_NAME);
        if (TextUtils.isEmpty(streamName)) {
            streamName = getIntent().getStringExtra("stream_name");
        }
        title = getIntent().getStringExtra(StreamConstants.TAG_TITLE);
        if (TextUtils.isEmpty(title)) {
            title = getIntent().getStringExtra("title");
        }
        hostId = getIntent().getStringExtra("hostId");
        hostName = getIntent().getStringExtra("hostName");
        if (TextUtils.isEmpty(hostName)) {
            hostName = getIntent().getStringExtra("publisher_name");
        }
        hostImage = getIntent().getStringExtra("hostImage");
        type = getIntent().getStringExtra("type");
        inviteApiLink = getIntent().getStringExtra(StreamConstants.TAG_INVITE_LINK);
        if (TextUtils.isEmpty(inviteApiLink)) {
            inviteApiLink = getIntent().getStringExtra("invite_link");
        }
        followSts = getIntent().getStringExtra("follow_sts");

        if (TextUtils.isEmpty(liveID)) {
            liveID = streamName;
        }
        if (TextUtils.isEmpty(streamName)) {
            streamName = liveID;
        }
        if (TextUtils.isEmpty(type)) {
            type = Constants.TAG_LIVE;
        }
        if (TextUtils.isEmpty(title)) {
            title = getString(R.string.go_live_default_title);
        }
        if (inviteApiLink == null) {
            inviteApiLink = "";
        }
        if (hostId == null) {
            hostId = "";
        }
        if (hostName == null) {
            hostName = "";
        }
        if (hostImage == null) {
            hostImage = "";
        }
    }

    private void bindHostHeader() {
        txtHostName.setText(TextUtils.isEmpty(hostName) ? "Host" : hostName);
        if (txtViewerCount != null) {
            txtViewerCount.setText("0");
        }
        if (txtDiamondCount != null) {
            txtDiamondCount.setText("0");
        }
        if (txtHeartCount != null) {
            txtHeartCount.setText("0");
        }

        String url = hostImage;
        if (!TextUtils.isEmpty(hostImage) && !hostImage.startsWith("http")) {
            url = Constants.IMAGE_URL + hostImage;
        }
        Glide.with(this)
                .load(url)
                .apply(RequestOptions.circleCropTransform())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .transition(DrawableTransitionOptions.withCrossFade())
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imgHostAvatar);
    }

    /** POST /livestreams/streamdetails — update host header from API. */
    private void fetchStreamDetails() {
        String name = !TextUtils.isEmpty(liveID) ? liveID : streamName;
        if (!NetworkReceiver.isConnected() || apiInterface == null || TextUtils.isEmpty(name)) {
            emitPendingUserJoinedSafe();
            return;
        }
        apiInterface.getStreamDetails(GetSet.getUserId(), name)
                .enqueue(new Callback<StreamDetails>() {
                    @Override
                    public void onResponse(@NonNull Call<StreamDetails> call,
                                           @NonNull Response<StreamDetails> response) {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (!response.isSuccessful() || response.body() == null) {
                            emitPendingUserJoinedSafe();
                            return;
                        }
                        StreamDetails details = response.body();
                        if (!Constants.TAG_TRUE.equals(details.getStatus())) {
                            emitPendingUserJoinedSafe();
                            return;
                        }
                        applyStreamDetailsToHeader(details);
                        applyToggleFlagsFromStreamDetails(details);
                        applyPreviousChatHistory(details);
                    }

                    @Override
                    public void onFailure(@NonNull Call<StreamDetails> call, @NonNull Throwable t) {
                        Log.e(TAG, "getStreamDetails failed", t);
                        if (!isFinishing() && !isDestroyed()) {
                            emitPendingUserJoinedSafe();
                        }
                    }
                });
    }

    private void emitPendingUserJoinedSafe() {
        if (chatSocketHelper != null) {
            chatSocketHelper.emitPendingUserJoined();
        }
    }

    private void applyToggleFlagsFromStreamDetails(StreamDetails details) {
        if (details == null) {
            return;
        }
        if (!TextUtils.isEmpty(details.getToggleLike())) {
            likeDisable = !isApiTrue(details.getToggleLike());
        }
        if (!TextUtils.isEmpty(details.getToggleMirror())) {
            mirrorDisable = !isApiTrue(details.getToggleMirror());
        }
        Log.e(TAG, "streamdetails toggles heartsOn=" + !likeDisable
                + " mirrorOn=" + !mirrorDisable);
    }

    private static boolean isApiTrue(String value) {
        if (TextUtils.isEmpty(value)) {
            return false;
        }
        String v = value.trim();
        return Constants.TAG_TRUE.equalsIgnoreCase(v) || "1".equals(v);
    }

    /**
     * Restore prior chat from streamdetails {@code comments} only.
     * Split by {@code type}:
     * - {@code comment} → text bubble
     * - {@code gift} → gift bubble (same as {@code _sendGift} socket)
     * - {@code liked} / others → ignored
     * Do not use {@code live_gifts}.
     */
    private void applyPreviousChatHistory(StreamDetails details) {
        if (details == null || messagesAdapter == null) {
            return;
        }
        // Keep live "X joined" rows that arrived before this history reload.
        ArrayList<PkLiveMessageModel> preservedJoins = new ArrayList<>();
        for (PkLiveMessageModel existing : messagesAdapter.snapshot()) {
            if (existing != null && existing.getType() == PkLiveMessageModel.TYPE_JOIN) {
                preservedJoins.add(existing);
            }
        }

        ArrayList<PkLiveMessageModel> items = new ArrayList<>(buildSampleLiveMessages());

        ArrayList<StreamDetails.Comments> comments = details.getCommentsList();
        if (comments != null) {
            for (StreamDetails.Comments comment : comments) {
                if (comment == null || TextUtils.isEmpty(comment.getType())) {
                    continue;
                }
                String type = comment.getType().trim();
                if (Constants.TAG_GIFT.equalsIgnoreCase(type) || "gift".equalsIgnoreCase(type)) {
                    PkLiveMessageModel giftMsg = buildGiftMessageFromComment(comment);
                    if (giftMsg != null) {
                        items.add(giftMsg);
                    }
                } else if ("comment".equalsIgnoreCase(type)
                        || Constants.TAG_TEXT.equalsIgnoreCase(type)) {
                    String message = comment.getMessage();
                    if (TextUtils.isEmpty(message)) {
                        message = comment.getCommentText();
                    }
                    if (TextUtils.isEmpty(message)) {
                        continue;
                    }
                    String username = comment.getUserName();
                    if (TextUtils.isEmpty(username)) {
                        username = "User";
                    }
                    items.add(PkLiveMessageModel.comment(username, message));
                }
                // type=liked and other types are ignored in chat history
            }
        }

        items.addAll(preservedJoins);
        messagesAdapter.setItems(items);
        if (layoutMessages != null) {
            layoutMessages.post(() -> layoutMessages.scrollToPosition(
                    Math.max(0, messagesAdapter.getItemCount() - 1)));
        }
        // Emit join after history so the local join row is not wiped by setItems.
        emitPendingUserJoinedSafe();
    }

    /**
     * Gift bubble from comments {@code type=gift}:
     * {@code Sender: Sent Rose to Receiver} + gift icon.
     */
    @Nullable
    private PkLiveMessageModel buildGiftMessageFromComment(@Nullable StreamDetails.Comments comment) {
        if (comment == null) {
            return null;
        }
        String giftTitle = comment.getGiftTitle();
        if (TextUtils.isEmpty(giftTitle)) {
            // Fallback: "Sent Rose" / "Sent Rose to X" in message/comment fields.
            String raw = comment.getMessage();
            if (TextUtils.isEmpty(raw)) {
                raw = comment.getCommentText();
            }
            if (!TextUtils.isEmpty(raw) && raw.toLowerCase().startsWith("sent ")) {
                giftTitle = raw.substring(5).trim();
                int toIdx = giftTitle.toLowerCase().indexOf(" to ");
                if (toIdx > 0) {
                    giftTitle = giftTitle.substring(0, toIdx).trim();
                }
            }
        }
        if (TextUtils.isEmpty(giftTitle)) {
            return null;
        }
        String sender = comment.getSenderName();
        if (TextUtils.isEmpty(sender)) {
            sender = comment.getUserName();
        }
        if (TextUtils.isEmpty(sender)) {
            sender = "User";
        }
        String receiver = comment.getReceiverName();
        if (TextUtils.isEmpty(receiver)) {
            receiver = hostName;
        }
        if (TextUtils.isEmpty(receiver)) {
            receiver = "Host";
        }
        String body = getString(R.string.pk_sent_gift_to, giftTitle, receiver);
        String iconUrl = PkLiveGiftUrls.absolute(comment.getGiftIcon(), Constants.GIFT_IMAGE_URL);
        return PkLiveMessageModel.gift(sender, body, iconUrl);
    }

    private void applyStreamDetailsToHeader(StreamDetails details) {
        if (details == null) {
            return;
        }
        String displayName = details.getPostedBy();
        if (TextUtils.isEmpty(displayName)) {
            displayName = details.getPublisherName();
        }
        if (!TextUtils.isEmpty(displayName)) {
            hostName = displayName;
            if (txtHostName != null) {
                txtHostName.setText(displayName);
            }
        }
        txtDiamondCount.setText(String.valueOf(details.getTotal_gems_count()));
        if (details.getGiftList() != null && multiLiveGridHelper != null) {
            String targetUserId = !TextUtils.isEmpty(hostId) ? hostId : "";
            if (!TextUtils.isEmpty(targetUserId)) {
                multiLiveGridHelper.setGiftCount(targetUserId, details.getGiftList().size());
            }
        }
        String image = details.getPublisherImage();
        if (!TextUtils.isEmpty(image) && imgHostAvatar != null) {
            hostImage = image;
            String url = image;
            if (!image.startsWith("http")) {
                url = Constants.IMAGE_URL + image;
            }
            Glide.with(this)
                    .load(url)
                    .apply(RequestOptions.circleCropTransform())
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .into(imgHostAvatar);
        }

        if (!TextUtils.isEmpty(details.getPublisherId())) {
            hostId = details.getPublisherId();
        }
        if (!TextUtils.isEmpty(details.getWatchCount()) && txtViewerCount != null) {
            txtViewerCount.setText(details.getWatchCount());
        }
        if (!TextUtils.isEmpty(details.getLikes()) && txtHeartCount != null) {
            try {
                likeCount = Integer.parseInt(details.getLikes().trim());
            } catch (Exception ignored) {
            }
            txtHeartCount.setText(details.getLikes());
        }
        if (!TextUtils.isEmpty(details.getTitle())) {
            title = details.getTitle();
        }
        if (!TextUtils.isEmpty(details.getFollow())) {
            followSts = details.getFollow();
        }
    }

    private void setupLiveMessages() {
        if (layoutMessages == null) {
            return;
        }
        messagesAdapter = new PkLiveMessagesAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(false);
        layoutMessages.setLayoutManager(layoutManager);
        layoutMessages.setAdapter(messagesAdapter);
        layoutMessages.setItemAnimator(null);
        messagesAdapter.setItems(buildSampleLiveMessages());
        layoutMessages.post(() -> layoutMessages.scrollToPosition(
                Math.max(0, messagesAdapter.getItemCount() - 1)));
    }

    private ArrayList<PkLiveMessageModel> buildSampleLiveMessages() {
        ArrayList<PkLiveMessageModel> list = new ArrayList<>();
        list.add(PkLiveMessageModel.tip(
                R.drawable.ic_pk_live_ai,
                getString(R.string.pk_live_tip_ai_title),
                Color.WHITE,
                getString(R.string.pk_live_tip_ai_body)));
        list.add(PkLiveMessageModel.tip(
                R.drawable.ic_pk_live_shield,
                getString(R.string.pk_live_tip_community_title),
                Color.parseColor("#FFC107"),
                getString(R.string.pk_live_tip_community_body)));
        list.add(PkLiveMessageModel.tip(
                R.drawable.ic_pk_live_gift,
                getString(R.string.pk_live_tip_supporters_title),
                Color.parseColor("#14E1E4"),
                getString(R.string.pk_live_tip_supporters_body)));
        return list;
    }

    private void wireBottomChat() {
        if (btnSendBlast != null) {
            btnSendBlast.setOnClickListener(v -> sendLiveCommentFromInput());
        }
        if (edtSendBlastMessage != null) {
            edtSendBlastMessage.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_SEND) {
                    sendLiveCommentFromInput();
                    return true;
                }
                return false;
            });
            edtSendBlastMessage.setOnClickListener(v -> setMoreMenuOpen(false));
        }
    }

    private void wireViewerMoreMenu() {
        if (btnMore != null) {
            btnMore.setOnClickListener(v -> toggleMoreMenu());
        }
        View menuRoot = layoutMoreMenu != null ? layoutMoreMenu : findViewById(R.id.layoutMoreMenu);
        if (menuRoot == null) {
            return;
        }
        View rowGift = menuRoot.findViewById(R.id.rowMoreSendGift);
        if (rowGift != null) {
            rowGift.setOnClickListener(v -> {
                setMoreMenuOpen(false);
                v.post(this::showSendGiftsDialog);
            });
        }
        View rowRequest = menuRoot.findViewById(R.id.rowMoreSendRequest);
        if (rowRequest != null) {
            rowRequest.setOnClickListener(v -> {
                setMoreMenuOpen(false);
                sendCohostJoinRequest();
            });
        }
    }

    /** Emit {@code _sendMsg} type {@code cohost_request} to the publisher. */
    private void sendCohostJoinRequest() {
        initLiveChatSocket();
        if (chatSocketHelper == null) {
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
            return;
        }
        chatSocketHelper.sendCohostRequest(getString(R.string.pk_cohost_request_message));
        Toast.makeText(this, R.string.pk_cohost_request_sent, Toast.LENGTH_SHORT).show();
    }

    private void showSendGiftsDialog() {
        PkLiveSendGiftsDialog.show(this, this::sendLiveGift, gift -> {
            if (giftAnimationHelper != null) {
                giftAnimationHelper.preloadGift(gift);
            }
        });
    }

    /** Emit {@code _sendGift} — {@code gift_to} is always publisher (host) id. */
    private void sendLiveGift(@NonNull Gift gift) {
        long gemsBalance = GetSet.getGems() != null ? GetSet.getGems() : 0L;
        if (!PkLiveSendGiftsDialog.canAfford(gift, gemsBalance)) {
            Toast.makeText(this, getString(R.string.pk_not_enough_diamonds_detail,
                            PkLiveSendGiftsDialog.giftCost(gift), (int) gemsBalance),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        String sender = GetSet.getUserName();
        if (TextUtils.isEmpty(sender)) {
            sender = GetSet.getName();
        }
        appendGiftChatMessage(sender, hostName, gift);
        // Play first so Send feels instant; socket emit follows.
        if (giftAnimationHelper != null) {
            giftAnimationHelper.enqueueGift(gift);
        }
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            String publisherId = !TextUtils.isEmpty(hostId) ? hostId : "";
            if (TextUtils.isEmpty(publisherId)) {
                Log.w(TAG, "sendLiveGift: publisher/hostId empty");
            }
            chatSocketHelper.sendGift(gift, publisherId);
        }
        int cost = Constants.TAG_TRUE.equals(GetSet.getPremiumMember())
                ? gift.getGiftGemsPrime()
                : gift.getGiftGems();
        Long gems = GetSet.getGems();
        if (gems != null && gems >= cost) {
            long left = gems - cost;
            GetSet.setGems(left);
            SharedPref.putLong(SharedPref.GEMS, left);
        }
    }

    private void toggleMoreMenu() {
        setMoreMenuOpen(!moreMenuOpen);
    }

    private void setMoreMenuOpen(boolean open) {
        moreMenuOpen = open;
        if (layoutMoreMenu != null) {
            if (open) {
                hideSoftKeyboard();
                stripViewerMoreOverlayChildren();
                ViewGroup.LayoutParams lp = layoutMoreMenu.getLayoutParams();
                if (lp != null) {
                    lp.width = (int) (200f * getResources().getDisplayMetrics().density);
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    layoutMoreMenu.setLayoutParams(lp);
                }
                layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
                layoutMoreMenu.setVisibility(View.VISIBLE);
                layoutMoreMenu.setElevation(16f * getResources().getDisplayMetrics().density);
                layoutMoreMenu.post(this::applyViewerMoreMenuFrostBackground);
            } else {
                stripViewerMoreOverlayChildren();
                layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
                ViewGroup.LayoutParams lp = layoutMoreMenu.getLayoutParams();
                if (lp != null) {
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    layoutMoreMenu.setLayoutParams(lp);
                }
                layoutMoreMenu.setVisibility(View.GONE);
            }
        }
        if (imgMoreAction != null) {
            imgMoreAction.setImageResource(open
                    ? R.drawable.ic_pk_live_close_more
                    : R.drawable.ic_pk_live_more);
        }
    }

    private void stripViewerMoreOverlayChildren() {
        if (!(layoutMoreMenu instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) layoutMoreMenu;
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null) {
                continue;
            }
            int id = child.getId();
            if (id != R.id.rowMoreSendGift && id != R.id.rowMoreSendRequest) {
                group.removeViewAt(i);
            }
        }
    }

    /** Same frost approach as host {@code applyMoreMenuFrostBackground}. */
    private void applyViewerMoreMenuFrostBackground() {
        if (layoutMoreMenu == null || !moreMenuOpen || isFinishing() || isDestroyed()) {
            return;
        }
        stripViewerMoreOverlayChildren();

        int menuW = layoutMoreMenu.getWidth();
        int menuH = layoutMoreMenu.getHeight();
        if (menuW <= 0 || menuH <= 0) {
            layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
            return;
        }

        ViewGroup.LayoutParams lp = layoutMoreMenu.getLayoutParams();
        if (lp != null) {
            lp.height = menuH;
            lp.width = menuW;
            layoutMoreMenu.setLayoutParams(lp);
        }

        Bitmap source = null;
        try {
            if (hostView != null && hostView.isAvailable()) {
                source = hostView.getBitmap();
            }
        } catch (Exception e) {
            Log.w(TAG, "hostView.getBitmap: " + e.getMessage());
        }
        if (source == null || source.isRecycled()) {
            layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
            return;
        }

        try {
            int[] hostLoc = new int[2];
            int[] menuLoc = new int[2];
            hostView.getLocationOnScreen(hostLoc);
            layoutMoreMenu.getLocationOnScreen(menuLoc);

            float scaleX = (float) source.getWidth() / Math.max(1, hostView.getWidth());
            float scaleY = (float) source.getHeight() / Math.max(1, hostView.getHeight());

            int left = Math.round((menuLoc[0] - hostLoc[0]) * scaleX);
            int top = Math.round((menuLoc[1] - hostLoc[1]) * scaleY);
            int right = Math.round((menuLoc[0] - hostLoc[0] + menuW) * scaleX);
            int bottom = Math.round((menuLoc[1] - hostLoc[1] + menuH) * scaleY);

            left = Math.max(0, Math.min(left, source.getWidth() - 1));
            top = Math.max(0, Math.min(top, source.getHeight() - 1));
            right = Math.max(left + 1, Math.min(right, source.getWidth()));
            bottom = Math.max(top + 1, Math.min(bottom, source.getHeight()));

            Bitmap cropped = Bitmap.createBitmap(source, left, top, right - left, bottom - top);
            if (source != cropped && !source.isRecycled()) {
                source.recycle();
                source = null;
            }

            Bitmap frosted = createViewerFrostedBitmap(cropped, menuW, menuH);
            if (cropped != null && cropped != frosted && !cropped.isRecycled()) {
                cropped.recycle();
            }
            if (frosted == null) {
                layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
                return;
            }

            float radius = 22f * getResources().getDisplayMetrics().density;
            RoundedBitmapDrawable rounded =
                    RoundedBitmapDrawableFactory.create(getResources(), frosted);
            rounded.setCornerRadius(radius);
            rounded.setAntiAlias(true);
            android.graphics.drawable.Drawable stroke =
                    getResources().getDrawable(R.drawable.bg_pk_more_menu_stroke);
            android.graphics.drawable.LayerDrawable layer =
                    new android.graphics.drawable.LayerDrawable(
                            new android.graphics.drawable.Drawable[]{rounded, stroke});
            layoutMoreMenu.setBackground(layer);
            layoutMoreMenu.setClipToOutline(true);
        } catch (Exception e) {
            Log.w(TAG, "viewer more menu frost: " + e.getMessage());
            layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
            if (source != null && !source.isRecycled()) {
                try {
                    source.recycle();
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Nullable
    private Bitmap createViewerFrostedBitmap(@NonNull Bitmap source, int outW, int outH) {
        try {
            Bitmap blurred = ImageUtils.getInstance(this).fastBlur(source, 0.25f, 16);
            if (blurred == null) {
                blurred = Bitmap.createScaledBitmap(source, Math.max(2, outW / 4), Math.max(2, outH / 4), true);
            }
            android.graphics.Canvas canvas = new android.graphics.Canvas(blurred);
            canvas.drawColor(Color.argb(90, 0x14, 0x18, 0x24), PorterDuff.Mode.SRC_ATOP);
            if (blurred.getWidth() != outW || blurred.getHeight() != outH) {
                Bitmap sized = Bitmap.createScaledBitmap(blurred, outW, outH, true);
                if (sized != blurred && !blurred.isRecycled()) {
                    blurred.recycle();
                }
                return sized;
            }
            return blurred;
        } catch (Throwable t) {
            Log.w(TAG, "createViewerFrostedBitmap: " + t.getMessage());
            return null;
        }
    }

    private void sendLiveCommentFromInput() {
        if (edtSendBlastMessage == null) {
            return;
        }
        String text = edtSendBlastMessage.getText() != null
                ? edtSendBlastMessage.getText().toString().trim()
                : "";
        if (TextUtils.isEmpty(text)) {
            return;
        }
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendComment(text);
        }
        String name = GetSet.getUserName();
        if (TextUtils.isEmpty(name)) {
            name = GetSet.getName();
        }
        appendLiveComment(name, text);
        edtSendBlastMessage.setText("");
        hideSoftKeyboard();
    }

    private void hideSoftKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            View focus = getCurrentFocus();
            if (imm != null && focus != null) {
                imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Same as Chobi fragment {@code listenSDKEvent} — play host stream when added.
     */
    private void listenSDKEvent() {
        if (expressEventHandler != null) {
            return;
        }
        expressEventHandler = new IExpressEngineEventHandler() {
            @Override
            public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {
                Log.e(TAG, "onReceiveStreamAdd size=" + (userList == null ? 0 : userList.size()));
                if (userList == null || userList.isEmpty() || leaving) {
                    return;
                }
                ZEGOLiveStreamingManager.getInstance().onReceiveStreamAdd(userList);
                runOnUiThread(() -> {
                    boolean sawCohost = false;
                    for (ZEGOSDKUser user : userList) {
                        if (user == null || TextUtils.isEmpty(user.userID)) {
                            continue;
                        }
                        String streamId = user.getMainStreamID();
                        boolean isOtherHostOrCohost = !TextUtils.equals(user.userID, GetSet.getUserId())
                                && !TextUtils.equals(user.userID, hostId);
                        if (!TextUtils.isEmpty(streamId) && (streamId.endsWith("_cohost") || isOtherHostOrCohost)) {
                            sawCohost = true;
                            if (multiLiveGridHelper != null) {
                                // Leave single hostView play when multi starts (audience or local cohost).
                                if (playingHostStream && hostView != null) {
                                    try {
                                        hostView.stopPlayRemoteAudioVideo();
                                    } catch (Exception ignored) {
                                    }
                                    playingHostStream = false;
                                }
                                if (!TextUtils.isEmpty(hostId)) {
                                    multiLiveGridHelper.upsertUser(new ZEGOSDKUser(hostId,
                                            TextUtils.isEmpty(hostName) ? hostId : hostName));
                                }
                                if (isLocalCohost) {
                                    multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());
                                    String meName = GetSet.getName();
                                    if (TextUtils.isEmpty(meName)) {
                                        meName = GetSet.getUserName();
                                    }
                                    multiLiveGridHelper.upsertUser(new ZEGOSDKUser(
                                            GetSet.getUserId(),
                                            !TextUtils.isEmpty(meName) ? meName : GetSet.getUserId()));
                                } else {
                                    multiLiveGridHelper.setLocalPreviewUserId(null);
                                }
                                multiLiveGridHelper.upsertUser(user);
                            }
                            continue;
                        }
                        if (!isLocalCohost
                                && (TextUtils.equals(user.userID, hostId) || isLikelyHostStream(user))) {
                            playHostStream(user.userID, user.userName);
                        }
                    }
                    // Pure audience single-live: if hostId unknown, play first remote as host.
                    if (!isLocalCohost && !sawCohost && !playingHostStream
                            && !TextUtils.isEmpty(userList.get(0).userID)
                            && !TextUtils.equals(userList.get(0).userID, GetSet.getUserId())) {
                        playHostStream(userList.get(0).userID, userList.get(0).userName);
                    }
                });
            }

            @Override
            public void onMicrophoneOpen(String userID, boolean open) {
                runOnUiThread(() -> {
                    if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.setMicStatus(userID, open);
                    }
                });
            }

            @Override
            public void onReceiveStreamRemove(List<ZEGOSDKUser> userList) {
                Log.e(TAG, "onReceiveStreamRemove size=" + (userList == null ? 0 : userList.size()));
                if (userList == null || leaving) {
                    return;
                }
                ZEGOLiveStreamingManager.getInstance().onReceiveStreamRemove(userList);
                runOnUiThread(() -> {
                    for (ZEGOSDKUser user : userList) {
                        if (user == null) {
                            continue;
                        }
                        boolean isHost = TextUtils.equals(user.userID, hostId)
                                || ZEGOLiveStreamingManager.getInstance().isHost(user.userID)
                                || isLikelyHostStream(user)
                                || (user.getMainStreamID() != null && user.getMainStreamID().endsWith("_host"));
                        if (isHost) {
                            Toast.makeText(ViewerPkLiveStreamingActivity.this,
                                    R.string.pk_live_ended, Toast.LENGTH_SHORT).show();
                            leaveAndFinish();
                            return;
                        }
                        if (multiLiveGridHelper != null) {
                            multiLiveGridHelper.removeUser(user.userID);
                        }
                    }
                });
            }
        };
        ZEGOSDKManager.getInstance().expressService.addEventHandler(expressEventHandler, false);
    }

    private boolean isLikelyHostStream(ZEGOSDKUser user) {
        if (user == null || TextUtils.isEmpty(user.userID)) {
            return false;
        }
        String streamId = user.getMainStreamID();
        return !TextUtils.isEmpty(streamId) && streamId.contains("_main_host");
    }

    private void ensureSignedInThenLoginRoom() {
        if (TextUtils.isEmpty(liveID)) {
            showProgress(false);
            Toast.makeText(this, R.string.pk_live_join_failed, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ZEGOSDKUser current = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        if (current != null) {
            loginRoom("onCreate");
            return;
        }

        String userName = GetSet.getName();
        if (TextUtils.isEmpty(userName)) {
            userName = GetSet.getUserName();
        }
        signInZEGOSDK(GetSet.getUserId(), userName, (errorCode, message) -> {
            if (errorCode == 0 || errorCode == ZEGOSDKManager.ZIM_ALREADY_LOGGED_IN) {
                loginRoom("onCreate");
            } else {
                showProgress(false);
                Toast.makeText(ViewerPkLiveStreamingActivity.this,
                        TextUtils.isEmpty(message) ? getString(R.string.pk_live_join_failed) : message,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        if (!TextUtils.isEmpty(userID)) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        } else if (callback != null) {
            callback.onResult(-1, "empty userId");
        }
    }

    private void loginRoom(String from) {
        Log.e(TAG_ZEGO, "viewer loginRoom from=" + from + " liveID=" + liveID);
        ZEGOSDKManager.getInstance().loginRoom(liveID, ZegoScenario.BROADCAST, new ZEGOSDKCallBack() {
            @Override
            public void onResult(int errorCode, String message) {
                Log.e(TAG_ZEGO, "viewer onRoomLoginResult: " + errorCode + " :: " + message);
                if (errorCode == 0 || errorCode == ZEGOSDKManager.ZIM_ALREADY_LOGGED_IN) {
                    onJoinRoomSuccess(from);
                } else if (errorCode == 6000323 || errorCode == 6000320) {
                    ZEGOSDKManager.getInstance().logoutRoom(null);
                    onJoinRoomFailed();
                } else {
                    ZEGOSDKManager.getInstance().logoutRoom(null);
                    ZEGOLiveStreamingManager.getInstance().removeRoomData();
                    ZEGOLiveStreamingManager.getInstance().removeRoomListeners();
                    showProgress(false);
                    Toast.makeText(ViewerPkLiveStreamingActivity.this,
                            R.string.pk_live_join_failed, Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
    }

    private void onJoinRoomFailed() {
        String userName = GetSet.getName();
        if (TextUtils.isEmpty(userName)) {
            userName = GetSet.getUserName();
        }
        signInZEGOSDK(GetSet.getUserId(), userName, (errorCode, message) -> {
            if (errorCode == 0 || errorCode == ZEGOSDKManager.ZIM_ALREADY_LOGGED_IN) {
                loginRoom("failed");
            } else {
                showProgress(false);
                Toast.makeText(ViewerPkLiveStreamingActivity.this,
                        R.string.pk_live_join_failed, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void onJoinRoomSuccess(String from) {
        Log.e(TAG_ZEGO, "viewer onJoinRoomSuccess from=" + from);
        showProgress(false);
        initLiveChatSocket();
        fetchStreamDetails();

        // Mark host for stream-id generation (same format as Chobi main_host)
        if (!TextUtils.isEmpty(hostId)) {
            String name = TextUtils.isEmpty(hostName) ? hostId : hostName;
            ZEGOLiveStreamingManager.getInstance().setHostUser(new ZEGOSDKUser(hostId, name));
            playHostStream(hostId, name);
        }
    }

    /**
     * Play remote host stream on full-screen {@code hostView}
     * (stream id: {room}_{hostId}_main_host).
     */
    private void playHostStream(String userId, String userName) {
        if (leaving || hostView == null || TextUtils.isEmpty(userId) || TextUtils.isEmpty(liveID)) {
            return;
        }
        // Multi-live uses grid seats — do not fight single hostView.
        if (isLocalCohost || (multiLiveGridHelper != null && multiLiveGridHelper.isMultiActive())) {
            return;
        }
        if (TextUtils.equals(userId, GetSet.getUserId())) {
            return;
        }

        if (TextUtils.isEmpty(hostId)) {
            hostId = userId;
        }
        if (!TextUtils.isEmpty(userName) && TextUtils.isEmpty(hostName)) {
            hostName = userName;
            if (txtHostName != null) {
                txtHostName.setText(hostName);
            }
        }

        ZEGOLiveStreamingManager.getInstance().setHostUser(
                new ZEGOSDKUser(userId, TextUtils.isEmpty(userName) ? userId : userName));

        String roomId = ZEGOSDKManager.getInstance().expressService.getCurrentRoomID();
        if (TextUtils.isEmpty(roomId)) {
            roomId = liveID;
        }
        String streamId = ZEGOLiveStreamingManager.getInstance().generateUserStreamID(userId, roomId);
        Log.e(TAG_ZEGO, "viewer play streamId=" + streamId);

        try {
            if (playingHostStream
                    && TextUtils.equals(hostView.getStreamID(), streamId)) {
                return;
            }
            if (playingHostStream) {
                hostView.stopPlayRemoteAudioVideo();
            }
            hostView.setUserID(userId);
            hostView.setStreamID(streamId);
            hostView.startPlayRemoteAudioVideo();
            playingHostStream = true;
            showProgress(false);
        } catch (Exception e) {
            Log.e(TAG, "playHostStream failed: " + e.getMessage());
        }
    }

    private void leaveAndFinish() {
        if (leaving) {
            return;
        }
        leaving = true;
        showProgress(true);
        stopPlayingLocal();
        stopStreamApiThenFinish();
    }

    private void stopPlayingLocal() {
        if (multiLiveGridHelper != null) {
            try {
                multiLiveGridHelper.clearAndExit();
            } catch (Exception ignored) {
            }
        }
        try {
            if (isLocalCohost) {
                ZEGOLiveStreamingManager.getInstance().endCoHost();
            }
        } catch (Exception ignored) {
        }
        isLocalCohost = false;
        try {
            if (hostView != null) {
                hostView.stopPlayRemoteAudioVideo();
            }
        } catch (Exception ignored) {
        }
        playingHostStream = false;
        try {
            ZEGOLiveStreamingManager.getInstance().leave();
        } catch (Exception ignored) {
        }
    }

    /**
     *  {@code stopStream} → {@code apiInterface.stopStreamNew(map)}.
     */
    private void stopStreamApiThenFinish() {
        String name = !TextUtils.isEmpty(liveID) ? liveID : streamName;
        if (!NetworkReceiver.isConnected() || TextUtils.isEmpty(name) || apiInterface == null) {
            try {
                ZEGOSDKManager.getInstance().logoutRoom(null);
            } catch (Exception ignored) {
            }
            closeActivity();
            return;
        }
        if (stopInProgress) {
            return;
        }
        stopInProgress = true;

        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put("TaskId", "");
        map.put(StreamConstants.TAG_NAME, name);
        map.put(StreamConstants.TAG_DURATION, getLiveDurationParam());
        Log.e(TAG, "stopStreamNew: " + new Gson().toJson(map));

        Call<Map<String, String>> call3 = apiInterface.stopStreamNew(map);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call, @NonNull Response<Map<String, String>> response) {
                Log.e(TAG, "stopStreamNew response: " + new Gson().toJson(response.body()));
                try {
                    Log.d(TAG, "onResponse_checkLogout: ");
                    ZEGOSDKManager.getInstance().logoutRoom(null);
                } catch (Exception ignored) {
                }
                closeActivity();
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                Log.e(TAG, "stopStreamNew failure", t);
                try {
                    ZEGOSDKManager.getInstance().logoutRoom(null);
                } catch (Exception ignored) {
                }
                closeActivity();
            }
        });
    }

    private String getLiveDurationParam() {
        long elapsedSec = 0L;
        if (liveStartMs > 0L) {
            elapsedSec = Math.max(0L, (System.currentTimeMillis() - liveStartMs) / 1000L);
        }
        return elapsedSec + "s";
    }

    private void closeActivity() {
        PkLiveStreamingActivity.isInLiveHost = false;
        Constants.isInStream = false;
        showProgress(false);
        finish();
    }

    private void showProgress(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            EdgeToEdgeHelper.showSystemBars(this);
        }
    }

    @Override
    public void onBackPressed() {
        if (moreMenuOpen) {
            setMoreMenuOpen(false);
            return;
        }
        if (isLocalCohost) {
            showCohostExitOptionsDialog();
            return;
        }
        leaveAndFinish();
    }

    @Override
    protected void onDestroy() {
        if (pkCohostProfileDialog != null && pkCohostProfileDialog.isShowing()) {
            pkCohostProfileDialog.dismiss();
        }
        if (chatSocketHelper != null) {
            chatSocketHelper.release();
            chatSocketHelper = null;
        }
        if (giftAnimationHelper != null) {
            giftAnimationHelper.release();
            giftAnimationHelper = null;
        }
        if (expressEventHandler != null) {
            try {
                ZEGOSDKManager.getInstance().expressService.removeEventHandler(expressEventHandler);
            } catch (Exception ignored) {
            }
            expressEventHandler = null;
        }
        if (!leaving) {
            try {
                stopPlayingLocal();
            } catch (Exception ignored) {
            }
            try {
                ZEGOSDKManager.getInstance().logoutRoom(null);
            } catch (Exception ignored) {
            }
            PkLiveStreamingActivity.isInLiveHost = false;
            Constants.isInStream = false;
        }
        super.onDestroy();
    }
}
