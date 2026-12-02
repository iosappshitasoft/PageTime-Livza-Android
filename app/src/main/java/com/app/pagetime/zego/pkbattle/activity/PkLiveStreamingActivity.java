package com.app.pagetime.zego.pkbattle.activity;

import android.animation.Animator;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.app.pagetime.R;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.CohostListRequest;
import com.app.pagetime.model.CohostListResponse;
import com.app.pagetime.model.CommonResponse;
import com.app.pagetime.model.RemoveAllCohostRequestsRequest;
import com.app.pagetime.model.RemoveCohostRequest;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.PublisherSingleLiveRequest;
import com.app.pagetime.model.StartStreamResponse;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.model.StreamersListResponse;
import com.app.pagetime.model.UpdateStreamRequest;
import com.app.pagetime.zego.pkbattle.adapter.PkInstantStreamersAdapter;
import com.app.pagetime.zego.pkbattle.internal.sdk.zim.IZIMEventHandler;
import im.zego.zim.entity.ZIMCallAcceptConfig;
import im.zego.zim.entity.ZIMCallInvitationReceivedInfo;
import im.zego.zim.entity.ZIMCallRejectConfig;
import org.json.JSONObject;
import java.util.Locale;
import com.app.pagetime.pagetime.ZegoLivestream.StreamEndedActivty;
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
import com.app.pagetime.zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.app.pagetime.zego.pkbattle.internal.business.cohost.CoHostService;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.app.pagetime.zego.pkbattle.internal.sdk.components.express.ZEGOVideoView;
import com.app.pagetime.zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler;
import com.app.pagetime.zego.pkbattle.effects.PkLiveEffectModel;
import com.app.pagetime.zego.pkbattle.effects.PkLiveEffectsAdapter;
import com.app.pagetime.zego.pkbattle.effects.PkLiveEffectsHelper;
import com.app.pagetime.zego.pkbattle.gifts.PkLiveGiftAnimationHelper;
import com.app.pagetime.zego.pkbattle.gifts.PkLiveGiftUrls;
import com.app.pagetime.zego.pkbattle.gifts.PkLiveSendGiftsDialog;
import com.app.pagetime.model.Gift;
import com.app.pagetime.zego.pkbattle.guests.PkGuestCurrentAdapter;
import com.app.pagetime.zego.pkbattle.guests.PkGuestRequestsAdapter;
import com.app.pagetime.zego.pkbattle.guests.PkGuestUserModel;
import com.app.pagetime.zego.pkbattle.leaderboard.PkLeaderboardAdapter;
import com.app.pagetime.zego.pkbattle.leaderboard.PkLeaderboardModel;
import com.app.pagetime.zego.pkbattle.messages.PkFadingMessagesRecyclerView;
import com.app.pagetime.zego.pkbattle.messages.PkLiveMessageModel;
import com.app.pagetime.zego.pkbattle.messages.PkLiveMessagesAdapter;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.constants.ZegoPublishChannel;
import im.zego.zegoexpress.constants.ZegoScenario;
import im.zego.zegoexpress.constants.ZegoVideoMirrorMode;
import jp.wasabeef.blurry.Blurry;


public class PkLiveStreamingActivity extends AppCompatActivity {

    public static final String TAG_ZEGO = "TAG_ZEGO";
    private static final String TAG = "PkLiveStreamingAct";

    public static boolean isInLiveHost = false;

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
    private ImageView imgMoreAction;
    private View layoutMoreMenu;
    private View layoutEffectsPopup;
    private View viewEffectsOverlay;
    private FrameLayout giftPlayerLay;
    private ImageView imgGiftAnimFallback;
    private PkLiveGiftAnimationHelper giftAnimationHelper;
    private PkLiveEffectsHelper liveEffectsHelper;
    private PkLiveEffectsAdapter effectsAdapter;
    private boolean effectsPopupOpen;
    private TextView txtMoreMute;
    private Dialog endStreamDialog;
    private Dialog sendBlastDialog;
    private Dialog editDescriptionDialog;
    private BottomSheetDialog streamerSettingsDialog;
    private BottomSheetDialog leaderboardDialog;
    private BottomSheetDialog pkBattleDialog;
    private BottomSheetDialog pkInstantBattleDialog;
    private BottomSheetDialog pkGuestsDialog;
    private BottomSheetDialog pkGuestOptionsDialog;
    private BottomSheetDialog pkCohostProfileDialog;
    private final List<PkGuestUserModel> currentGuests = new ArrayList<>();
    private final List<PkGuestUserModel> guestRequests = new ArrayList<>();
    private PkGuestCurrentAdapter pkGuestCurrentAdapter;
    private PkGuestRequestsAdapter pkGuestRequestsAdapter;
    /** Next GuestN for {@code cohost_streamId} (1-based). */
    private int nextCohostGuestSeat = 1;
    private FrameLayout multiLiveContainer;
    private PkMultiLiveGridHelper multiLiveGridHelper;
    private IExpressEngineEventHandler expressEventHandler;
    private TextView selectedInstantTag;
    private PkFadingMessagesRecyclerView layoutMessages;
    private PkLiveMessagesAdapter messagesAdapter;
    private View layoutGuestJoinTip;
    private View viewGuestBadge;
    private String streamDescription = "";

    private static final String PREF_GIFT_AUDIO = "pk_settings_gift_audio";
    private static final String PREF_HEARTS = "pk_settings_hearts";
    private static final String PREF_MIRROR = "pk_settings_mirror_stream";
    private static final String PREF_MERGE_CHAT = "pk_settings_merge_battle_chat";
    private static final String PREF_STREAK_SAVER = "pk_battle_streak_saver";
    private static final String PREF_ALLOW_BATTLE = "pk_battle_allow_requests";

    private ApiInterface apiInterface;

    private String liveID = "";
    private String streamName = "";
    private String title = "";
    private String mode = StreamConstants.TAG_PUBLIC;
    private String inviteApiLink = "";
    private String type = Constants.TAG_LIVE;
    /** Publisher / host user id — always used as {@code gift_to} in {@code _sendGift}. */
    private String publisherId = "";

    private boolean isHost = true;
    private boolean enableCamera = true;
    private boolean enableMic = true;
    private boolean frontFacing = true;
    private boolean streamStarted;
    private boolean stopInProgress;
    private boolean leaving;
    private boolean moreMenuOpen;
    private long liveStartMs;
    private int likeCount;
    private boolean likeAnimating;
    private long lastLikeTapMs;
    /** Likes blocked when streamdetails {@code _toggleLike} is "false" or socket {@code like_disable} is true. */
    private boolean likeDisable = true;
    /** Mirror off when streamdetails {@code _toggleMirror} is "false" or socket {@code mirror_disable} is true. */
    private boolean mirrorDisable = true;

    private View likeLay;
    private LottieAnimationView likeLottie;
    private HeartLayout heartLay;
    private String userLikeColor = StreamConstants.LIKE_COLOR[0];
    private PkLiveChatSocketHelper chatSocketHelper;
    private final AtomicBoolean hostPublishStarted = new AtomicBoolean(false);
    private String incomingZegoRequestId = "";

    private ConstraintLayout pkVideoLayout;
    private ZEGOVideoView pkSelfVideo;
    private ZEGOVideoView pkOtherVideo;
    private TextView txtSelfName;
    private TextView txtOtherName;
    private ImageView imgSelfMic;
    private ImageView imgOtherMic;
    private ImageView btnRemoveOtherHost;
    private String oppHostId = "";
    private String oppHostStreamId = "";
    private String currentPkId = "";
    private String currentBattleId = "";

    private FrameLayout layoutPkBattleOverlay;
    private TextView txtSelfPkScore;
    private TextView txtOtherPkScore;
    private TextView txtPkTimer;
    private TextView txtPkHashtag;
    private ProgressBar pkProgressBar;
    private ImageView imgPkVsLogo;
    private CountDownTimer pkCountDownTimer;
    private long selfPkScore = 0;
    private long otherPkScore = 0;

    private TextView txtSelfTopName;
    private TextView txtSelfTopWins;
    private TextView txtSelfTopGems;
    private ImageView imgSelfTopAvatar;
    private TextView txtOtherTopName;
    private TextView txtOtherTopWins;
    private TextView txtOtherTopGems;
    private ImageView imgOtherTopAvatar;

    private LinearLayout layoutPkResultBanner;
    private LottieAnimationView lottiePkResult;
    private TextView txtPkResultTitle;
    private TextView txtPkResultSubtitle;

    private ImageView imgSelfWinnerBadge;
    private ImageView imgOtherWinnerBadge;
    private ImageView imgSelfGiftBox;
    private ImageView imgOtherGiftBox;
    private TextView txtPkCoolDown;

    private final IZIMEventHandler zimEventHandler = new IZIMEventHandler() {
        @Override
        public void onInComingUserRequestReceived(String requestID, ZIMCallInvitationReceivedInfo info) {
            Log.e(TAG, "Zego onInComingUserRequestReceived requestID=" + requestID + ", inviter=" + (info != null ? info.inviter : "null") + ", extendedData=" + (info != null ? info.extendedData : "null"));
            incomingZegoRequestId = requestID;

            String fromUserId = info != null ? info.inviter : "";
            String senderName = "";
            String senderImage = "";
            String fromStreamName = "";

            if (info != null && !TextUtils.isEmpty(info.extendedData)) {
                try {
                    JSONObject data = new JSONObject(info.extendedData);
                    String parsedId = data.optString("from_user_id");
                    if (!TextUtils.isEmpty(parsedId)) {
                        fromUserId = parsedId;
                    }
                    senderName = data.optString("sender_name");
                    senderImage = data.optString("sender_image");
                    fromStreamName = data.optString("from_stream_name");
                } catch (Exception e) {
                    Log.e(TAG, "parse extendedData exception", e);
                }
            }

            final String fUserId = fromUserId;
            final String fName = senderName;
            final String fImg = senderImage;
            final String fStream = fromStreamName;

            runOnUiThread(() -> showMatchInviteDialog(fUserId, fName, fImg, fStream));
        }

        @Override
        public void onOutgoingUserRequestAccepted(String requestID, String invitee, String extendedData) {
            Log.e(TAG, "Zego onOutgoingUserRequestAccepted requestID=" + requestID + ", invitee=" + invitee + ", extendedData=" + extendedData);
            String oppUserId = invitee;
            String oppName = "Opponent";
            String oppStream = invitee;

            if (!TextUtils.isEmpty(extendedData)) {
                try {
                    JSONObject data = new JSONObject(extendedData);
                    String parsedId = data.optString("acceptor_user_id");
                    if (!TextUtils.isEmpty(parsedId)) {
                        oppUserId = parsedId;
                    }
                    String parsedName = data.optString("acceptor_user_name");
                    if (!TextUtils.isEmpty(parsedName)) {
                        oppName = parsedName;
                    }
                    String parsedStream = data.optString("acceptor_stream_name");
                    if (!TextUtils.isEmpty(parsedStream)) {
                        oppStream = parsedStream;
                    }
                } catch (Exception e) {
                    Log.e(TAG, "parse acceptor extendedData exception", e);
                }
            }

            final String fOppId = oppUserId;
            final String fOppName = oppName;
            final String fOppStream = oppStream;

            runOnUiThread(() -> {
                Toast.makeText(PkLiveStreamingActivity.this, "Battle Accepted via Zego", Toast.LENGTH_SHORT).show();
                enter1v1PkMode(fOppId, fOppName, fOppStream, "onOutgoingUserRequestAccepted");
                updateStreamDynamic(fOppId, fOppName, fOppStream);
            });
        }

        @Override
        public void onOutgoingUserRequestRejected(String requestID, String invitee, String extendedData) {
            Log.e(TAG, "Zego onOutgoingUserRequestRejected requestID=" + requestID + " invitee=" + invitee);
            runOnUiThread(() -> Toast.makeText(PkLiveStreamingActivity.this, "Match Declined", Toast.LENGTH_SHORT).show());
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_pk_live_streaming);
        EdgeToEdgeHelper.keepLiveContentClearOfSystemBars(this);

        try {
            ZEGOSDKManager.getInstance().zimService.addEventHandler(zimEventHandler);
        } catch (Exception ignored) {
        }

        bindViews();
        readIntent();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);

        bindHostHeader();
        setupLiveMessages();
        wireBottomActionsPlaceholders();
        wireLikeDoubleTap();
        btnClose.setOnClickListener(v -> confirmEndLive());

        isInLiveHost = isHost;
        Constants.isInStream = true;
        liveStartMs = System.currentTimeMillis();

        showProgress(true);
        ensureSignedInThenLoginRoom();
    }

    private void initLiveChatSocket() {
        if (chatSocketHelper != null) {
            return;
        }
        String name = !TextUtils.isEmpty(liveID) ? liveID : streamName;
        if (TextUtils.isEmpty(name)) {
            return;
        }
        chatSocketHelper = new PkLiveChatSocketHelper(this, name, true, new PkLiveChatSocketHelper.Listener() {
            @Override
            public void onCommentReceived(String userId, String username, String message, String userImage) {
                runOnUiThread(() -> {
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
                runOnUiThread(() -> {
                    mirrorDisable = !toggleOn;
                    applyMirrorStream(toggleOn);
                });
            }

            @Override
            public void onGiftReceived(Gift gift, String fromUserId,
                                       String senderName, String receiverName,
                                       long earnedGem) {
                runOnUiThread(() -> {
                    // Always refresh stream diamonds from server earned_gem.
                    applyEarnedGemCount(earnedGem);
                    if (multiLiveGridHelper != null) {
                        if (earnedGem >= 0) {
                            multiLiveGridHelper.setGiftCount(GetSet.getUserId(), earnedGem);
                        } else {
                            multiLiveGridHelper.incrementGiftCount(GetSet.getUserId(), 1);
                        }
                    }
                    // Sender already plays + updates score locally; skip duplicate for self.
                    if (TextUtils.equals(fromUserId, GetSet.getUserId())) {
                        return;
                    }
                    long gemsVal = (gift != null && gift.getGiftGems() > 0) ? gift.getGiftGems() : 1L;
                    updatePkBattleScoreAndBar(fromUserId, gemsVal);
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
            public void onCohostRequestReceived(String userId, String username,
                                                String userImage, String message) {
                runOnUiThread(() -> {
                    Log.e(TAG, "cohost_request from=" + username + " id=" + userId
                            + " msg=" + message);
                    showGuestJoinRequestUi(userId, username, userImage);
                });
            }

            @Override
            public void onBattleInviteReceived(String fromUserId, String senderName, String senderImage, String fromStreamName) {
                runOnUiThread(() -> {
                    if (TextUtils.equals(fromUserId, GetSet.getUserId())) {
                        return;
                    }
                    Log.e(TAG, "onBattleInviteReceived from=" + senderName + " id=" + fromUserId + " stream=" + fromStreamName);
                    showMatchInviteDialog(fromUserId, senderName, senderImage, fromStreamName);
                });
            }

            @Override
            public void onStartBattleReceived(JSONObject data) {
                runOnUiThread(() -> {
                    if (data == null) return;
                    Log.e(TAG, "onStartBattleReceived: " + data);

                    String fromUserId = data.optString("hostId");
                    if (TextUtils.isEmpty(fromUserId)) {
                        fromUserId = data.optString(Constants.TAG_USER_ID);
                    }
                    if (TextUtils.equals(fromUserId, GetSet.getUserId())) {
                        return;
                    }

                    String senderName = data.optString("user_name");
                    if (TextUtils.isEmpty(senderName)) {
                        senderName = data.optString("sender_name");
                    }
                    if (TextUtils.isEmpty(senderName)) {
                        senderName = data.optString(Constants.TAG_USER_NAME);
                    }
                    if (TextUtils.isEmpty(senderName)) {
                        senderName = !TextUtils.isEmpty(txtOtherName != null ? txtOtherName.getText().toString() : "") ? txtOtherName.getText().toString() : "Opponent";
                    }

                    String senderImage = data.optString("user_image");
                    if (TextUtils.isEmpty(senderImage)) {
                        senderImage = data.optString(Constants.TAG_USER_IMAGE);
                    }

                    String fromStreamName = data.optString("stream_name");
                    if (TextUtils.isEmpty(fromStreamName)) {
                        fromStreamName = data.optString(StreamConstants.TAG_STREAM_NAME);
                    }

                    if (!TextUtils.isEmpty(data.optString("battle_id"))) {
                        currentBattleId = data.optString("battle_id");
                    }
                    if (!TextUtils.isEmpty(data.optString("pk_id"))) {
                        currentPkId = data.optString("pk_id");
                    }

                    showMatchInviteDialog(fromUserId, senderName, senderImage, fromStreamName);
                });
            }

            @Override
            public void onAcceptBattleReceived(JSONObject data) {
                runOnUiThread(() -> {
                    if (data == null) return;
                    Log.e(TAG, "onAcceptBattleReceived: " + data);

                    if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                        pkStartBattleDialog.dismiss();
                    }
                    if (matchInviteDialog != null && matchInviteDialog.isShowing()) {
                        matchInviteDialog.dismiss();
                    }

                    if (!TextUtils.isEmpty(data.optString("battle_id"))) {
                        currentBattleId = data.optString("battle_id");
                    }
                    if (!TextUtils.isEmpty(data.optString("pk_id"))) {
                        currentPkId = data.optString("pk_id");
                    }

                    long duration = data.optLong("battle_choosed_duration", 60L);
                    startPkBattleTimerAndUi(duration);
                });
            }

            @Override
            public void onDeclineBattleReceived(JSONObject data) {
                runOnUiThread(() -> {
                    Log.e(TAG, "onDeclineBattleReceived: " + (data != null ? data : "null"));
                    if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                        pkStartBattleDialog.dismiss();
                    }
                    if (matchInviteDialog != null && matchInviteDialog.isShowing()) {
                        matchInviteDialog.dismiss();
                    }
                    Toast.makeText(PkLiveStreamingActivity.this, "Match Declined", Toast.LENGTH_SHORT).show();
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
                runOnUiThread(() -> Toast.makeText(PkLiveStreamingActivity.this,
                        TextUtils.isEmpty(message)
                                ? getString(R.string.something_went_wrong_try_again)
                                : message,
                        Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onMicStatusReceived(String userId, boolean open) {
                runOnUiThread(() -> {
                    if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.setMicStatus(userId, open);
                    }
                    update1v1MicStatus(userId, open);
                    for (int i = 0; i < currentGuests.size(); i++) {
                        PkGuestUserModel guest = currentGuests.get(i);
                        if (guest != null && TextUtils.equals(guest.getUserId(), userId)) {
                            guest.setMuted(!open);
                            if (pkGuestCurrentAdapter != null) {
                                pkGuestCurrentAdapter.notifyItemChanged(i);
                            }
                            break;
                        }
                    }
                });
            }

            @Override
            public void onCohostLeftReceived(String userId) {
                Log.e(TAG, "onCohostLeftReceived: " + userId);
                runOnUiThread(() -> {
                    if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.removeUser(userId);
                    }
                    removeCohostFromLists(userId);
                    updateStreamDynamicSingle();
                });
            }

            @Override
            public void onAllCohostRequestsRemoved() {
                runOnUiThread(() -> {
                    guestRequests.clear();
                    hideGuestJoinRequestUi();
                    if (pkGuestRequestsAdapter != null) {
                        pkGuestRequestsAdapter.clearAll();
                    }
                    updatePkGuestsDialogState();
                });
            }
        });
    }

    private void applyUserJoined(String userName, String viewCount, List<PkLiveViewerAvatar> viewers) {
        if (!TextUtils.isEmpty(viewCount) && txtViewerCount != null) {
            txtViewerCount.setText(viewCount);
        }
        if (!TextUtils.isEmpty(userName) && messagesAdapter != null) {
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
    private void playHeartAnimation(@Nullable String likeColor) {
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

    private void sendLiveComment(String message) {
        if (TextUtils.isEmpty(message)) {
            return;
        }
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendComment(message); //Emit Socket
        }
        String username = GetSet.getUserName();
        if (TextUtils.isEmpty(username)) {
            username = GetSet.getName();
        }
        appendLiveComment(username, message);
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
        if (TextUtils.isEmpty(receiver) && txtHostName != null) {
            CharSequence host = txtHostName.getText();
            if (host != null) {
                receiver = host.toString().trim();
            }
        }
        if (TextUtils.isEmpty(receiver)) {
            receiver = GetSet.getName();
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
        pkVideoLayout = findViewById(R.id.pk_video_layout);
        pkSelfVideo = findViewById(R.id.pk_self_video);
        pkOtherVideo = findViewById(R.id.pk_other_video);
        txtSelfName = findViewById(R.id.txtSelfName);
        txtOtherName = findViewById(R.id.txtOtherName);
        imgSelfMic = findViewById(R.id.imgSelfMic);
        imgOtherMic = findViewById(R.id.imgOtherMic);
        if (imgSelfMic != null) {
            imgSelfMic.setOnClickListener(v -> toggleMute());
        }
        layoutPkBattleOverlay = findViewById(R.id.layoutPkBattleOverlay);
        txtSelfPkScore = findViewById(R.id.txtSelfPkScore);
        txtOtherPkScore = findViewById(R.id.txtOtherPkScore);
        txtPkTimer = findViewById(R.id.txtPkTimer);
        txtPkHashtag = findViewById(R.id.txtPkHashtag);
        pkProgressBar = findViewById(R.id.pkProgressBar);
        imgPkVsLogo = findViewById(R.id.imgPkVsLogo);

        txtSelfTopName = findViewById(R.id.txtSelfTopName);
        txtSelfTopWins = findViewById(R.id.txtSelfTopWins);
        txtSelfTopGems = findViewById(R.id.txtSelfTopGems);
        imgSelfTopAvatar = findViewById(R.id.imgSelfTopAvatar);

        txtOtherTopName = findViewById(R.id.txtOtherTopName);
        txtOtherTopWins = findViewById(R.id.txtOtherTopWins);
        txtOtherTopGems = findViewById(R.id.txtOtherTopGems);
        imgOtherTopAvatar = findViewById(R.id.imgOtherTopAvatar);

        layoutPkResultBanner = findViewById(R.id.layoutPkResultBanner);
        lottiePkResult = findViewById(R.id.lottiePkResult);
        txtPkResultTitle = findViewById(R.id.txtPkResultTitle);
        txtPkResultSubtitle = findViewById(R.id.txtPkResultSubtitle);

        imgSelfWinnerBadge = findViewById(R.id.imgSelfWinnerBadge);
        imgOtherWinnerBadge = findViewById(R.id.imgOtherWinnerBadge);
        imgSelfGiftBox = findViewById(R.id.imgSelfGiftBox);
        imgOtherGiftBox = findViewById(R.id.imgOtherGiftBox);
        txtPkCoolDown = findViewById(R.id.txtPkCoolDown);
        btnRemoveOtherHost = findViewById(R.id.btnRemoveOtherHost);
        if (multiLiveContainer != null) {
            multiLiveGridHelper = new PkMultiLiveGridHelper(this, multiLiveContainer, hostView);
            multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());
            multiLiveGridHelper.setShowRemoveControls(true);
            multiLiveGridHelper.setSeatActionListener(new PkMultiLiveGridHelper.SeatActionListener() {
                @Override
                public void onRemoveCohost(@NonNull String userId, @Nullable String userName) {
                    removeMultiLiveCohost(userId);
                }

                @Override
                public void onMicClick(@NonNull String userId, boolean mutedNow) {
                    if (TextUtils.equals(userId, GetSet.getUserId())) {
                        toggleMute();
                    }
                }

                @Override
                public void onSeatClick(@NonNull String userId, @Nullable String userName) {
                    // Open profile for cohosts (skip self / host tile).
                    if (TextUtils.equals(userId, GetSet.getUserId())
                            || ZEGOLiveStreamingManager.getInstance().isHost(userId)) {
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
        imgMoreAction = findViewById(R.id.imgMoreAction);
        layoutMoreMenu = findViewById(R.id.layoutMoreMenu);
        layoutEffectsPopup = findViewById(R.id.layoutEffectsPopup);
        viewEffectsOverlay = findViewById(R.id.viewEffectsOverlay);
        giftPlayerLay = findViewById(R.id.giftPlayerLay);
        imgGiftAnimFallback = findViewById(R.id.imgGiftAnimFallback);
        if (giftPlayerLay != null) {
            giftAnimationHelper = new PkLiveGiftAnimationHelper(this, giftPlayerLay, imgGiftAnimFallback);
        }
        txtMoreMute = findViewById(R.id.txtMoreMute);
        layoutMessages = findViewById(R.id.layoutMessages);
        layoutGuestJoinTip = findViewById(R.id.layoutGuestJoinTip);
        viewGuestBadge = findViewById(R.id.viewGuestBadge);
        likeLay = findViewById(R.id.likeLay);
        likeLottie = findViewById(R.id.likeLottie);
        heartLay = findViewById(R.id.heartLay);
        int colorIndex = new Random().nextInt(StreamConstants.LIKE_COLOR.length);
        userLikeColor = StreamConstants.LIKE_COLOR[colorIndex].trim();
        setupEffectsPopup();
    }

    private void setupEffectsPopup() {
        if (layoutEffectsPopup == null) {
            return;
        }
        ensureEffectsHelper();
        if (effectsAdapter == null) {
            effectsAdapter = new PkLiveEffectsAdapter();
            effectsAdapter.setItems(PkLiveEffectsHelper.buildDefaultEffects());
            effectsAdapter.setSelectedId(PkLiveEffectModel.ID_NONE);
            effectsAdapter.setListener((model, position) -> {
                ensureEffectsHelper();
                if (liveEffectsHelper != null) {
                    // Only update filter params — never restart camera (that froze the preview).
                    liveEffectsHelper.apply(model);
                }
                effectsAdapter.setSelectedId(model.getId());
            });
            RecyclerView recyclerEffects = layoutEffectsPopup.findViewById(R.id.recyclerEffects);
            if (recyclerEffects != null) {
                recyclerEffects.setLayoutManager(
                        new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                recyclerEffects.setAdapter(effectsAdapter);
                recyclerEffects.setItemAnimator(null);
            }
        }
    }

    private void ensureEffectsHelper() {
        if (liveEffectsHelper != null) {
            liveEffectsHelper.bindViews(hostView, viewEffectsOverlay);
            return;
        }
        liveEffectsHelper = new PkLiveEffectsHelper();
        liveEffectsHelper.bindViews(hostView, viewEffectsOverlay);
    }

    private void toggleEffectsPopup() {
        setEffectsPopupOpen(!effectsPopupOpen);
    }

    private void setEffectsPopupOpen(boolean open) {
        effectsPopupOpen = open;
        if (open) {
            setMoreMenuOpen(false);
            if (liveEffectsHelper != null) {
                liveEffectsHelper.ensureEffectsEnv();
            }
        }
        if (layoutEffectsPopup != null) {
            layoutEffectsPopup.setVisibility(open ? View.VISIBLE : View.GONE);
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

    private void readIntent() {
        Intent intent = getIntent();
        isHost = intent.getBooleanExtra("host", true);
        liveID = intent.getStringExtra("liveID");
        streamName = intent.getStringExtra(StreamConstants.TAG_STREAM_NAME);
        title = intent.getStringExtra(StreamConstants.TAG_TITLE);
        mode = intent.getStringExtra(StreamConstants.TAG_MODE);
        inviteApiLink = intent.getStringExtra(StreamConstants.TAG_INVITE_LINK);
        type = intent.getStringExtra("type");
        enableCamera = intent.getBooleanExtra("enableCamera", true);
        enableMic = intent.getBooleanExtra("enableMic", true);
        frontFacing = intent.getBooleanExtra("cameraStatus", true);
        publisherId = intent.getStringExtra("hostId");
        if (TextUtils.isEmpty(publisherId)) {
            publisherId = intent.getStringExtra(StreamConstants.TAG_PUBLISHER_ID);
        }
        if (TextUtils.isEmpty(publisherId)) {
            publisherId = GetSet.getUserId();
        }

        if (TextUtils.isEmpty(liveID)) {
            liveID = streamName;
        }
        if (TextUtils.isEmpty(streamName)) {
            streamName = liveID;
        }
        if (TextUtils.isEmpty(mode)) {
            mode = StreamConstants.TAG_PUBLIC;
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
    }

    private void bindHostHeader() {
        String displayName = GetSet.getName();
        if (TextUtils.isEmpty(displayName)) {
            displayName = GetSet.getUserName();
        }
        txtHostName.setText(TextUtils.isEmpty(displayName) ? "Host" : displayName);
        txtViewerCount.setText("0");
        txtDiamondCount.setText("0");
        txtHeartCount.setText("0");

        String image = GetSet.getUserImage();
        String url = image;
        if (!TextUtils.isEmpty(image) && !image.startsWith("http")) {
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

    /** Stream name sent as {@code name} to POST /livestreams/streamdetails. */
    private String resolveStreamDetailsQueryName() {
        if (!TextUtils.isEmpty(streamName)) {
            return streamName;
        }
        return liveID;
    }

    /** POST /livestreams/streamdetails — update host header from API. */
    private void fetchStreamDetails() {
        String name = resolveStreamDetailsQueryName();
        if (!NetworkReceiver.isConnected() || apiInterface == null || TextUtils.isEmpty(name)) {
            Log.w(TAG, "fetchStreamDetails skipped name=" + name);
            return;
        }
        Log.e(TAG, "streamdetails request user_id=" + GetSet.getUserId() + " name=" + name);
        apiInterface.getStreamDetails(GetSet.getUserId(), name)
                .enqueue(new Callback<StreamDetails>() {
                    @Override
                    public void onResponse(@NonNull Call<StreamDetails> call,
                                           @NonNull Response<StreamDetails> response) {
                        Log.d("API_FULL_RESPONSE",
                                "streamdetails HTTP " + response.code()
                                        + " name=" + name
                                        + " body=" + new Gson().toJson(response.body()));

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (!response.isSuccessful() || response.body() == null) {
                            Log.w(TAG, "streamdetails unsuccessful code=" + response.code());
                            return;
                        }
                        StreamDetails details = response.body();
                        if (!Constants.TAG_TRUE.equals(details.getStatus())) {
                            Log.w(TAG, "streamdetails status=false message="
                                    + details.getMessage());
                            return;
                        }
                        applyStreamDetailsToHeader(details);
                        applyToggleFlagsFromStreamDetails(details);
                    }

                    @Override
                    public void onFailure(@NonNull Call<StreamDetails> call, @NonNull Throwable t) {
                        Log.e(TAG, "getStreamDetails failed name=" + name, t);
                    }
                });
    }

    /**
     * streamdetails: {@code _toggleLike}/{@code _toggleMirror} "true" = switch ON,
     * "false" = switch OFF (hearts/mirror disabled).
     */
    private void applyToggleFlagsFromStreamDetails(StreamDetails details) {
        if (details == null) {
            return;
        }
        if (!TextUtils.isEmpty(details.getToggleLike())) {
            boolean heartsOn = isApiTrue(details.getToggleLike());
            likeDisable = !heartsOn;
            try {
                SharedPref.putBoolean(PREF_HEARTS, heartsOn);
            } catch (Exception ignored) {
            }
        }
        if (!TextUtils.isEmpty(details.getToggleMirror())) {
            boolean mirrorOn = isApiTrue(details.getToggleMirror());
            mirrorDisable = !mirrorOn;
            try {
                SharedPref.putBoolean(PREF_MIRROR, mirrorOn);
            } catch (Exception ignored) {
            }
            applyMirrorStream(mirrorOn);
        }
        Log.e(TAG, "streamdetails toggles heartsOn=" + !likeDisable
                + " mirrorOn=" + !mirrorDisable);
    }

    private static boolean isApiTrue(@Nullable String value) {
        if (TextUtils.isEmpty(value)) {
            return false;
        }
        String v = value.trim();
        return Constants.TAG_TRUE.equalsIgnoreCase(v) || "1".equals(v);
    }

    private void applyStreamDetailsToHeader(StreamDetails details) {
        if (details == null) {
            return;
        }
        if (!TextUtils.isEmpty(details.getPublisherId())) {
            publisherId = details.getPublisherId();
        }
        String displayName = details.getPostedBy();
        if (TextUtils.isEmpty(displayName)) {
            displayName = details.getPublisherName();
        }
        if (!TextUtils.isEmpty(displayName) && txtHostName != null) {
            txtHostName.setText(displayName);
        }

        txtDiamondCount.setText(String.valueOf(details.getTotal_gems_count()));
        if (details.getGiftList() != null && multiLiveGridHelper != null) {
            multiLiveGridHelper.setGiftCount(GetSet.getUserId(), details.getGiftList().size());
        }

        String image = details.getPublisherImage();
        if (!TextUtils.isEmpty(image) && imgHostAvatar != null) {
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
    }

    /**
     * Bottom actions — More opens attached menu; others later.
     */
    private void wireBottomActionsPlaceholders() {
        findViewById(R.id.btnStream).setOnClickListener(v -> {
            setMoreMenuOpen(false);
            setEffectsPopupOpen(false);
            boolean is1v1Active = (pkVideoLayout != null && pkVideoLayout.getVisibility() == View.VISIBLE)
                    || (!TextUtils.isEmpty(oppHostId));
            boolean isMultiLiveActive = (multiLiveGridHelper != null && multiLiveGridHelper.getSeatCount() > 1);

            if (is1v1Active || isMultiLiveActive) {
                showPkStartBattleDialog();
            } else {
                showPkBattleDialog();
            }
        });
        findViewById(R.id.btnGuests).setOnClickListener(v -> {
            setEffectsPopupOpen(false);
            // Guests dialog is host-only (cohost / audience cannot open).
            if (!isHost || !ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
                Toast.makeText(this, R.string.pk_guests_host_only, Toast.LENGTH_SHORT).show();
                return;
            }
            hideGuestJoinRequestUi();
            showPkGuestsDialog();
        });
        findViewById(R.id.btnEffects).setOnClickListener(v -> toggleEffectsPopup());
        findViewById(R.id.btnMore).setOnClickListener(v -> toggleMoreMenu());

        View menuRoot = layoutMoreMenu != null ? layoutMoreMenu : findViewById(R.id.layoutMoreMenu);
        if (menuRoot == null) {
            Log.e(TAG, "layoutMoreMenu missing");
            return;
        }

        View.OnClickListener closeMore = v -> setMoreMenuOpen(false);
        View rowSettings = menuRoot.findViewById(R.id.rowMoreSettings);
        if (rowSettings != null) {
            rowSettings.setOnClickListener(v -> {
                Log.e(TAG, "rowMoreSettings clicked");
                setMoreMenuOpen(false);
                // Post so menu hide completes before sheet opens
                v.post(this::showStreamerSettingsDialog);
            });
        } else {
            Log.e(TAG, "rowMoreSettings missing");
        }

        setClickIfPresent(menuRoot, R.id.rowMoreStreamerRank, closeMore);
        setClickIfPresent(menuRoot, R.id.rowMoreLeaderboards, v -> {
            setMoreMenuOpen(false);
            v.post(this::showLeaderboardDialog);
        });
        setClickIfPresent(menuRoot, R.id.rowMoreSendBlast, v -> {
            setMoreMenuOpen(false);
            v.post(this::showSendBlastDialog);
        });
        setClickIfPresent(menuRoot, R.id.rowMoreSendGift, v -> {
            setMoreMenuOpen(false);
            v.post(this::showSendGiftsDialog);
        });
        setClickIfPresent(menuRoot, R.id.rowMoreEditDescription, v -> {
            setMoreMenuOpen(false);
            v.post(this::showEditDescriptionDialog);
        });
        setClickIfPresent(menuRoot, R.id.rowMoreFlipCamera, v -> {
            flipCamera();
            setMoreMenuOpen(false);
        });
        setClickIfPresent(menuRoot, R.id.rowMoreMute, v -> {
            toggleMute();
            setMoreMenuOpen(false);
        });
    }

    private void setClickIfPresent(View root, int id, View.OnClickListener listener) {
        View view = root.findViewById(id);
        if (view != null) {
            view.setClickable(true);
            view.setFocusable(true);
            view.setOnClickListener(listener);
        }
    }

    private void toggleMoreMenu() {
        setMoreMenuOpen(!moreMenuOpen);
    }

    private void setMoreMenuOpen(boolean open) {
        moreMenuOpen = open;
        if (open) {
            setEffectsPopupOpen(false);
        }
        if (layoutMoreMenu != null) {
            if (open) {
                stripBlurryOverlayChildren();
                ViewGroup.LayoutParams lp = layoutMoreMenu.getLayoutParams();
                if (lp != null) {
                    lp.width = (int) (200f * getResources().getDisplayMetrics().density);
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    layoutMoreMenu.setLayoutParams(lp);
                }
                layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
                layoutMoreMenu.setVisibility(View.VISIBLE);
                layoutMoreMenu.setElevation(16f * getResources().getDisplayMetrics().density);
                // Measure wrap_content first, then frost as background only (never Blurry.onto)
                layoutMoreMenu.post(this::applyMoreMenuFrostBackground);
            } else {
                stripBlurryOverlayChildren();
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

    /**
     * Blurry.onto() adds an extra child View and stretches wrap_content to full screen.
     */
    private void stripBlurryOverlayChildren() {
        if (!(layoutMoreMenu instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) layoutMoreMenu;
        try {
            Blurry.delete(group);
        } catch (Exception ignored) {
        }
        for (int i = group.getChildCount() - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child == null) {
                continue;
            }
            int id = child.getId();
            if (id != R.id.rowMoreSettings
                    && id != R.id.rowMoreStreamerRank
                    && id != R.id.rowMoreLeaderboards
                    && id != R.id.rowMoreSendBlast
                    && id != R.id.rowMoreSendGift
                    && id != R.id.rowMoreEditDescription
                    && id != R.id.rowMoreFlipCamera
                    && id != R.id.rowMoreMute) {
                group.removeViewAt(i);
            }
        }
    }

    /**
     * Frosted glass without changing height: blur camera crop → set as BACKGROUND.
     */
    private void applyMoreMenuFrostBackground() {
        if (layoutMoreMenu == null || !moreMenuOpen || isFinishing() || isDestroyed()) {
            return;
        }
        stripBlurryOverlayChildren();

        int menuW = layoutMoreMenu.getWidth();
        int menuH = layoutMoreMenu.getHeight();
        if (menuW <= 0 || menuH <= 0) {
            layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
            return;
        }

        // Freeze measured wrap_content size so nothing can stretch it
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

            Bitmap frosted = createFrostedBitmap(cropped, menuW, menuH);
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
            // Keep white 15% stroke on top of frost (iOS)
            android.graphics.drawable.Drawable stroke =
                    getResources().getDrawable(R.drawable.bg_pk_more_menu_stroke);
            android.graphics.drawable.LayerDrawable layer =
                    new android.graphics.drawable.LayerDrawable(
                            new android.graphics.drawable.Drawable[]{rounded, stroke});
            layoutMoreMenu.setBackground(layer);
            layoutMoreMenu.setClipToOutline(true);
        } catch (Exception e) {
            Log.w(TAG, "more menu frost: " + e.getMessage());
            layoutMoreMenu.setBackgroundResource(R.drawable.bg_pk_more_menu);
            if (source != null && !source.isRecycled()) {
                try {
                    source.recycle();
                } catch (Exception ignored) {
                }
            }
        }
    }

    /**
     * Downscale + tint + blur via ImageUtils. No Blurry.onto() / no extra views.
     */
    @Nullable
    private Bitmap createFrostedBitmap(@NonNull Bitmap source, int outW, int outH) {
        try {
            Bitmap blurred = ImageUtils.getInstance(this).fastBlur(source, 0.25f, 16);
            if (blurred == null) {
                blurred = Bitmap.createScaledBitmap(source, Math.max(2, outW / 4), Math.max(2, outH / 4), true);
            }
            // Dark tint like iOS Color(#141824).opacity(~0.35) over frost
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
            Log.w(TAG, "createFrostedBitmap: " + t.getMessage());
            return null;
        }
    }

    private void flipCamera() {
        frontFacing = !frontFacing;
        try {
            ZEGOSDKManager.getInstance().expressService.useFrontCamera(frontFacing);
            // Camera switch restarts custom process GL — keep selected effect on.
            if (liveEffectsHelper != null) {
                liveEffectsHelper.reapplySelected();
            }
            // Back camera mirror is inverted vs front — re-apply so toggle matches.
            applyMirrorStream(!mirrorDisable);
            if (hostView != null) {
                hostView.postDelayed(() -> applyMirrorStream(!mirrorDisable), 80L);
            }
        } catch (Exception e) {
            Log.w(TAG, "flipCamera: " + e.getMessage());
        }
    }

    private void update1v1MicStatus(String userId, boolean open) {
        runOnUiThread(() -> {
            if (TextUtils.isEmpty(userId)) return;
            if (userId.equals(GetSet.getUserId())) {
                if (imgSelfMic != null) {
                    imgSelfMic.setImageResource(open ? R.drawable.ic_pk_multi_live_mic : R.drawable.ic_pk_guest_mic_off);
                }
            } else {
                if (imgOtherMic != null) {
                    imgOtherMic.setImageResource(open ? R.drawable.ic_pk_multi_live_mic : R.drawable.ic_pk_guest_mic_off);
                }
            }
        });
    }

    private void toggleMute() {
        enableMic = !enableMic;
        try {
            ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic);
        } catch (Exception e) {
            Log.w(TAG, "toggleMute: " + e.getMessage());
        }
        if (multiLiveGridHelper != null) {
            multiLiveGridHelper.setMicStatus(GetSet.getUserId(), enableMic);
        }
        update1v1MicStatus(GetSet.getUserId(), enableMic);
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendMicStatus(enableMic);
        }
        if (txtMoreMute != null) {
            txtMoreMute.setText(enableMic ? R.string.pk_more_mute_off : R.string.pk_more_mute_on);
        }
        Toast.makeText(this, enableMic ? R.string.pk_more_mute_off : R.string.pk_more_mute_on, Toast.LENGTH_SHORT).show();
    }

    private void showStreamerSettingsDialog() {
        if (isFinishing()) {
            return;
        }
        if (streamerSettingsDialog != null && streamerSettingsDialog.isShowing()) {
            return;
        }

        try {
            streamerSettingsDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_streamer_settings, null);
            streamerSettingsDialog.setContentView(sheet);
            streamerSettingsDialog.setCancelable(true);
            streamerSettingsDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (streamerSettingsDialog.getWindow() != null) {
                streamerSettingsDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            Switch switchGiftAudio = sheet.findViewById(R.id.switchGiftAudio);
            Switch switchHearts = sheet.findViewById(R.id.switchHearts);
            Switch switchMirror = sheet.findViewById(R.id.switchMirrorStream);
            Switch switchMergeChat = sheet.findViewById(R.id.switchMergeBattleChat);

            boolean giftAudio = true;
            boolean hearts = !likeDisable;
            boolean mirror = !mirrorDisable;
            boolean mergeChat = false;
            try {
                if (SharedPref.mPref != null) {
                    giftAudio = SharedPref.getBoolean(PREF_GIFT_AUDIO, true);
                    hearts = SharedPref.getBoolean(PREF_HEARTS, !likeDisable);
                    mirror = SharedPref.getBoolean(PREF_MIRROR, !mirrorDisable);
                    mergeChat = SharedPref.getBoolean(PREF_MERGE_CHAT, false);
                }
            } catch (Exception e) {
                Log.w(TAG, "settings prefs: " + e.getMessage());
            }
            // Prefer live session flags from streamdetails / sockets over stale prefs.
            hearts = !likeDisable;
            mirror = !mirrorDisable;

            if (switchGiftAudio != null) {
                switchGiftAudio.setChecked(giftAudio);
                switchGiftAudio.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    try {
                        SharedPref.putBoolean(PREF_GIFT_AUDIO, isChecked);
                    } catch (Exception ignored) {
                    }
                });
            }
            if (switchHearts != null) {
                switchHearts.setChecked(hearts);
                switchHearts.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    likeDisable = !isChecked;
                    try {
                        SharedPref.putBoolean(PREF_HEARTS, isChecked);
                    } catch (Exception ignored) {
                    }
                    initLiveChatSocket();
                    if (chatSocketHelper != null) {
                        // ON → "true", OFF → "false"
                        chatSocketHelper.emitToggleLike(isChecked);
                    }
                });
            }
            if (switchMirror != null) {
                switchMirror.setChecked(mirror);
                switchMirror.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    mirrorDisable = !isChecked;
                    try {
                        SharedPref.putBoolean(PREF_MIRROR, isChecked);
                    } catch (Exception ignored) {
                    }
                    applyMirrorStream(isChecked);
                    initLiveChatSocket();
                    if (chatSocketHelper != null) {
                        // ON → "true", OFF → "false"
                        chatSocketHelper.emitToggleMirror(isChecked);
                    }
                });
            }
            if (switchMergeChat != null) {
                switchMergeChat.setChecked(mergeChat);
                switchMergeChat.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    try {
                        SharedPref.putBoolean(PREF_MERGE_CHAT, isChecked);
                    } catch (Exception ignored) {
                    }
                });
            }

            streamerSettingsDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface dialogInterface) {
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
                }
            });

            streamerSettingsDialog.show();
            Log.e(TAG, "streamer settings dialog shown");
        } catch (Exception e) {
            Log.e(TAG, "showStreamerSettingsDialog failed", e);
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    private void showPkBattleDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (pkBattleDialog != null && pkBattleDialog.isShowing()) {
            return;
        }

        try {
            pkBattleDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_battle, null);
            pkBattleDialog.setContentView(sheet);
            pkBattleDialog.setCancelable(true);
            pkBattleDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (pkBattleDialog.getWindow() != null) {
                pkBattleDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            ImageView txtVs = sheet.findViewById(R.id.txtPkBattleVs);

            Switch switchStreak = sheet.findViewById(R.id.switchStreakSaver);
            Switch switchAllow = sheet.findViewById(R.id.switchAllowBattleRequests);
            boolean streakSaver = false;
            boolean allowRequests = true;
            try {
                if (SharedPref.mPref != null) {
                    streakSaver = SharedPref.getBoolean(PREF_STREAK_SAVER, false);
                    allowRequests = SharedPref.getBoolean(PREF_ALLOW_BATTLE, true);
                }
            } catch (Exception ignored) {
            }
            if (switchStreak != null) {
                switchStreak.setChecked(streakSaver);
                switchStreak.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    try {
                        SharedPref.putBoolean(PREF_STREAK_SAVER, isChecked);
                    } catch (Exception ignored) {
                    }
                });
            }
            if (switchAllow != null) {
                switchAllow.setChecked(allowRequests);
                switchAllow.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    try {
                        SharedPref.putBoolean(PREF_ALLOW_BATTLE, isChecked);
                    } catch (Exception ignored) {
                    }
                });
            }

            View btnInfo = sheet.findViewById(R.id.btnPkBattleInfo);
            if (btnInfo != null) {
                btnInfo.setOnClickListener(v ->
                        Toast.makeText(this, R.string.pk_battle_info, Toast.LENGTH_SHORT).show());
            }
            View btnInstant = sheet.findViewById(R.id.btnInstantBattle);
            if (btnInstant != null) {
                btnInstant.setOnClickListener(v -> {
                    if (pkBattleDialog != null && pkBattleDialog.isShowing()) {
                        pkBattleDialog.dismiss();
                    }
                    showPkInstantBattleDialog();
                });
            }

            pkBattleDialog.setOnShowListener(dialogInterface -> {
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

            pkBattleDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "showPkBattleDialog failed", e);
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    private BottomSheetDialog pkStartBattleDialog;

    private void showPkStartBattleDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
            return;
        }

        try {
            pkStartBattleDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_start_battle, null);
            pkStartBattleDialog.setContentView(sheet);
            pkStartBattleDialog.setCancelable(true);
            pkStartBattleDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (pkStartBattleDialog.getWindow() != null) {
                pkStartBattleDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            TextView txtPkTitle = sheet.findViewById(R.id.txtPkTitle);
            TextView txtHost1Name = sheet.findViewById(R.id.txtHost1Name);
            ImageView imgHost1Avatar = sheet.findViewById(R.id.imgHost1Avatar);
            TextView txtHost2Name = sheet.findViewById(R.id.txtHost2Name);
            ImageView imgHost2Avatar = sheet.findViewById(R.id.imgHost2Avatar);
            TextView btnStartPk = sheet.findViewById(R.id.btnStartPk);
            TextView btnCancelPk = sheet.findViewById(R.id.btnCancelPk);

            String myName = !TextUtils.isEmpty(GetSet.getName()) ? GetSet.getName() : GetSet.getUserName();
            if (txtHost1Name != null) {
                txtHost1Name.setText(!TextUtils.isEmpty(myName) ? myName : "Host");
            }
            if (imgHost1Avatar != null) {
                String img1 = GetSet.getUserImage() != null ? GetSet.getUserImage() : "";
                if (!TextUtils.isEmpty(img1) && !img1.startsWith("http")) {
                    img1 = Constants.IMAGE_URL + img1;
                }
                Glide.with(this)
                        .load(!TextUtils.isEmpty(img1) ? img1 : R.drawable.avatar)
                        .placeholder(R.drawable.avatar)
                        .error(R.drawable.avatar)
                        .into(imgHost1Avatar);
            }

            ZEGOSDKUser oppUser = multiLiveGridHelper != null ? multiLiveGridHelper.getOpponentUser() : null;
            String oppName = oppUser != null && !TextUtils.isEmpty(oppUser.userName) ? oppUser.userName : (!TextUtils.isEmpty(txtOtherName != null ? txtOtherName.getText().toString() : "") ? txtOtherName.getText().toString() : "Opponent");
            String oppId = oppUser != null ? oppUser.userID : (!TextUtils.isEmpty(oppHostId) ? oppHostId : "");
            if (txtHost2Name != null) {
                txtHost2Name.setText(oppName);
            }
            if (imgHost2Avatar != null) {
                Glide.with(this)
                        .load(R.drawable.avatar)
                        .placeholder(R.drawable.avatar)
                        .error(R.drawable.avatar)
                        .into(imgHost2Avatar);
            }

            if (btnStartPk != null) {
                btnStartPk.setOnClickListener(v -> {
                    if (txtPkTitle != null) {
                        txtPkTitle.setText("Waiting for Accept...");
                    }
                    btnStartPk.setVisibility(View.GONE);
                    if (btnCancelPk != null) {
                        btnCancelPk.setVisibility(View.VISIBLE);
                    }

                    String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
                    String targetId = !TextUtils.isEmpty(oppId) ? oppId : oppHostId;
                    String targetStream = !TextUtils.isEmpty(oppHostStreamId) ? oppHostStreamId : (!TextUtils.isEmpty(oppId) ? oppId : targetId);

                    if (apiInterface != null && !TextUtils.isEmpty(targetId)) {
                        Map<String, String> params = new HashMap<>();
                        params.put("current_stream_id", myStream);
                        params.put("current_user_id", GetSet.getUserId());
                        params.put("selected_battle_user_id", targetId);
                        params.put("selected_stream_id", targetStream);
                        params.put("type", "1on1");
                        params.put("zone", "line");
                        params.put("zone_duration", "60");
                        if (!TextUtils.isEmpty(currentPkId)) {
                            params.put("pk_id", currentPkId);
                        }

                        apiInterface.initiateBattle(params).enqueue(new Callback<com.app.pagetime.model.InitiateBattleResponse>() {
                            @Override
                            public void onResponse(@NonNull Call<com.app.pagetime.model.InitiateBattleResponse> call,
                                                   @NonNull Response<com.app.pagetime.model.InitiateBattleResponse> response) {
                                if (response.isSuccessful() && response.body() != null) {
                                    com.app.pagetime.model.InitiateBattleResponse res = response.body();

                                    if (res.isSuccessful()) {
                                        Log.e(TAG, "initiatebattle response pk_id=" + res.getPkId() + " battle_id=" + res.getBattleId());
                                        if (!TextUtils.isEmpty(res.getPkId())) {
                                            currentPkId = res.getPkId();
                                        }
                                        if (!TextUtils.isEmpty(res.getBattleId())) {
                                            currentBattleId = res.getBattleId();
                                        }
                                        if (chatSocketHelper != null && !TextUtils.isEmpty(targetId)) {
                                            chatSocketHelper.startBattle(targetId, targetStream, currentBattleId, currentPkId);
                                        }
                                    } else {
                                        String msg = !TextUtils.isEmpty(res.getMessage()) ? res.getMessage() : "Failed to initiate battle";
                                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
                                        if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                                            pkStartBattleDialog.dismiss();
                                        }
                                    }
                                } else {
                                    if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                                        pkStartBattleDialog.dismiss();
                                    }
                                }
                            }

                            @Override
                            public void onFailure(@NonNull Call<com.app.pagetime.model.InitiateBattleResponse> call, @NonNull Throwable t) {
                                Log.e(TAG, "initiatebattle failure", t);
                                if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                                    pkStartBattleDialog.dismiss();
                                }
                            }
                        });
                    }
                });
            }

            if (btnCancelPk != null) {
                btnCancelPk.setOnClickListener(v -> {
                    if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                        pkStartBattleDialog.dismiss();
                    }
                });
            }

            pkStartBattleDialog.setOnShowListener(dialogInterface -> {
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

            pkStartBattleDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "showPkStartBattleDialog failed", e);
        }
    }

    /** Show tip + badge when a viewer sends {@code cohost_request}. */
    private void showGuestJoinRequestUi(@Nullable String userId,
                                        @Nullable String username,
                                        @Nullable String userImage) {
        if (layoutGuestJoinTip != null) {
            layoutGuestJoinTip.setVisibility(View.VISIBLE);
            // Keep tip above comments RecyclerView.
            layoutGuestJoinTip.bringToFront();
            layoutGuestJoinTip.setElevation(15f * getResources().getDisplayMetrics().density);
        }
        if (viewGuestBadge != null) {
            viewGuestBadge.setVisibility(View.VISIBLE);
        }
        // Keep request in guests list (avoid duplicate ids).
        if (!TextUtils.isEmpty(userId)) {
            boolean exists = false;
            for (PkGuestUserModel existing : guestRequests) {
                if (existing != null && TextUtils.equals(existing.getUserId(), userId)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                String name = !TextUtils.isEmpty(username) ? username : "Viewer";
                guestRequests.add(0, new PkGuestUserModel(userId, name, "", userImage));
                if (pkGuestRequestsAdapter != null) {
                    pkGuestRequestsAdapter.setItems(new ArrayList<>(guestRequests));
                }
                updatePkGuestsDialogState();
            }
        }
    }

    private void hideGuestJoinRequestUi() {
        if (layoutGuestJoinTip != null) {
            layoutGuestJoinTip.setVisibility(View.GONE);
        }
        if (viewGuestBadge != null) {
            viewGuestBadge.setVisibility(View.GONE);
        }
    }

    private void showPkGuestsDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (pkGuestsDialog != null && pkGuestsDialog.isShowing()) {
            return;
        }

        try {
            pkGuestsDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_guests, null);
            pkGuestsDialog.setContentView(sheet);
            pkGuestsDialog.setCancelable(true);
            pkGuestsDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (pkGuestsDialog.getWindow() != null) {
                pkGuestsDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            final RecyclerView recyclerCurrentGuests = sheet.findViewById(R.id.recyclerCurrentGuests);
            final RecyclerView recyclerGuestRequests = sheet.findViewById(R.id.recyclerGuestRequests);
            TextView btnRemoveAllRequests = sheet.findViewById(R.id.btnRemoveAllRequests);
            View btnRefreshGuests = sheet.findViewById(R.id.btnRefreshGuests);

            pkGuestCurrentAdapter = new PkGuestCurrentAdapter();
            pkGuestCurrentAdapter.setItems(new ArrayList<>(currentGuests));
            pkGuestCurrentAdapter.setListener(new PkGuestCurrentAdapter.Listener() {
                @Override
                public void onAvatarClick(PkGuestUserModel model, int position) {
                    pkGuestsDialog.dismiss();
                    showPkGuestOptionsDialog(model);
                }

                @Override
                public void onMute(PkGuestUserModel model, int position) {
                    if (model == null) {
                        return;
                    }
                    int index = currentGuests.indexOf(model);
                    if (index < 0) {
                        return;
                    }
                    PkGuestUserModel guest = currentGuests.get(index);
                    boolean newMuted = !guest.isMuted();
                    guest.setMuted(newMuted);
                    if (pkGuestCurrentAdapter != null) {
                        pkGuestCurrentAdapter.notifyItemChanged(index);
                    }

                    // Mute remote audio playback in Zego Express
                    String roomId = ZEGOSDKManager.getInstance().expressService.getCurrentRoomID();
                    if (TextUtils.isEmpty(roomId)) {
                        roomId = !TextUtils.isEmpty(streamName) ? streamName : liveID;
                    }
                    String streamId = ZEGOLiveStreamingManager.getInstance().generateUserStreamID(guest.getUserId(), roomId);
                    ZEGOSDKManager.getInstance().expressService.mutePlayStreamAudio(streamId, newMuted);

                    // Update mic status on stage cell
                    if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.setMicStatus(guest.getUserId(), !newMuted);
                    }

                    // Synchronize mic status across all participants via socket
                    initLiveChatSocket();
                    if (chatSocketHelper != null) {
                        chatSocketHelper.sendCohostMicStatus(guest.getUserId(), !newMuted);
                    }
                }

                @Override
                public void onRemove(PkGuestUserModel model, int position) {
                    if (model == null || TextUtils.isEmpty(model.getUserId())) {
                        return;
                    }
                    removeMultiLiveCohost(model.getUserId());
                    updatePkGuestsDialogState();
                }
            });
            if (recyclerCurrentGuests != null) {
                recyclerCurrentGuests.setLayoutManager(new LinearLayoutManager(this));
                recyclerCurrentGuests.setAdapter(pkGuestCurrentAdapter);
            }

            pkGuestRequestsAdapter = new PkGuestRequestsAdapter();
            pkGuestRequestsAdapter.setItems(new ArrayList<>(guestRequests));
            pkGuestRequestsAdapter.setListener((model, position) -> {
                acceptCohostRequest(model);
                updatePkGuestsDialogState();
            });
            if (recyclerGuestRequests != null) {
                recyclerGuestRequests.setLayoutManager(new LinearLayoutManager(this));
                recyclerGuestRequests.setAdapter(pkGuestRequestsAdapter);
            }

            if (btnRemoveAllRequests != null) {
                btnRemoveAllRequests.setOnClickListener(v -> {
                    guestRequests.clear();
                    if (pkGuestRequestsAdapter != null) {
                        pkGuestRequestsAdapter.clearAll();
                    }
                    hideGuestJoinRequestUi();
                    initLiveChatSocket();
                    if (chatSocketHelper != null) {
                        chatSocketHelper.sendRemoveAllCohostRequests();
                    }
                    String sName = !TextUtils.isEmpty(streamName) ? streamName : liveID;
                    if (apiInterface != null && !TextUtils.isEmpty(sName)) {
                        apiInterface.removeAllCohostRequests(
                                new RemoveAllCohostRequestsRequest(sName, GetSet.getUserId()))
                                .enqueue(new Callback<CommonResponse>() {
                                    @Override
                                    public void onResponse(@NonNull Call<CommonResponse> call,
                                                           @NonNull Response<CommonResponse> response) {
                                        Log.e(TAG, "removeAllCohostRequests api success");
                                    }

                                    @Override
                                    public void onFailure(@NonNull Call<CommonResponse> call, @NonNull Throwable t) {
                                        Log.w(TAG, "removeAllCohostRequests api failure", t);
                                    }
                                });
                    }
                    updatePkGuestsDialogState();
                });
            }

            if (btnRefreshGuests != null) {
                btnRefreshGuests.setOnClickListener(v -> triggerCohostListRefresh());
            }

            pkGuestsDialog.setOnShowListener(dialogInterface -> {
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

            updatePkGuestsDialogState();
            pkGuestsDialog.show();

            // Load latest from server on open
            fetchCohostList();
        } catch (Exception e) {
            Log.e(TAG, "showPkGuestsDialog failed", e);
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    private void updatePkGuestsDialogState() {
        if (pkGuestsDialog == null || !pkGuestsDialog.isShowing()) {
            return;
        }
        View layoutGuestsSection = pkGuestsDialog.findViewById(R.id.layoutGuestsSection);
        TextView txtGuestsCount = pkGuestsDialog.findViewById(R.id.txtGuestsCount);
        View layoutRequestsSection = pkGuestsDialog.findViewById(R.id.layoutRequestsSection);
        View layoutEmptyGuestsState = pkGuestsDialog.findViewById(R.id.layoutEmptyGuestsState);

        int guestsCount = currentGuests.size();
        int requestsCount = guestRequests.size();

        if (guestsCount == 0 && requestsCount == 0) {
            // Scenario 4: Both Empty → Show Refresh button
            if (layoutGuestsSection != null) layoutGuestsSection.setVisibility(View.GONE);
            if (layoutRequestsSection != null) layoutRequestsSection.setVisibility(View.GONE);
            if (layoutEmptyGuestsState != null) layoutEmptyGuestsState.setVisibility(View.VISIBLE);
        } else if (guestsCount > 0 && requestsCount == 0) {
            // Scenario 2: Only Connected Guests Available
            if (layoutGuestsSection != null) layoutGuestsSection.setVisibility(View.VISIBLE);
            if (layoutRequestsSection != null) layoutRequestsSection.setVisibility(View.GONE);
            if (layoutEmptyGuestsState != null) layoutEmptyGuestsState.setVisibility(View.GONE);
            if (txtGuestsCount != null) {
                txtGuestsCount.setText(String.valueOf(guestsCount));
            }
        } else if (guestsCount == 0 && requestsCount > 0) {
            // Scenario 1: Only Pending Requests Available
            if (layoutGuestsSection != null) layoutGuestsSection.setVisibility(View.GONE);
            if (layoutRequestsSection != null) layoutRequestsSection.setVisibility(View.VISIBLE);
            if (layoutEmptyGuestsState != null) layoutEmptyGuestsState.setVisibility(View.GONE);
        } else {
            // Scenario 3: Both Guests and Pending Requests Available
            if (layoutGuestsSection != null) layoutGuestsSection.setVisibility(View.VISIBLE);
            if (layoutRequestsSection != null) layoutRequestsSection.setVisibility(View.VISIBLE);
            if (layoutEmptyGuestsState != null) layoutEmptyGuestsState.setVisibility(View.GONE);
            if (txtGuestsCount != null) {
                txtGuestsCount.setText(String.valueOf(guestsCount));
            }
        }
    }

    private void triggerCohostListRefresh() {
        if (pkGuestsDialog != null && pkGuestsDialog.isShowing()) {
            ImageView imgRefresh = pkGuestsDialog.findViewById(R.id.imgRefreshIcon);
            if (imgRefresh != null) {
                RotateAnimation rotate = new RotateAnimation(0, 360,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f);
                rotate.setDuration(700);
                rotate.setRepeatCount(Animation.INFINITE);
                imgRefresh.startAnimation(rotate);
            }
        }
        fetchCohostList();
    }

    private void stopRefreshAnimation() {
        if (pkGuestsDialog != null) {
            ImageView imgRefresh = pkGuestsDialog.findViewById(R.id.imgRefreshIcon);
            if (imgRefresh != null) {
                imgRefresh.clearAnimation();
            }
        }
    }

    /** Remove cohost from multi grid + current guests list (X on tile). */
    private void removeMultiLiveCohost(@Nullable String userId) {
        if (TextUtils.isEmpty(userId)) {
            return;
        }
        exit1v1PkMode();
        if (multiLiveGridHelper != null) {
            multiLiveGridHelper.removeUser(userId);
        }
        removeCohostFromLists(userId);
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendCohostRemoved(userId);
            chatSocketHelper.endBattle("battle_" + System.currentTimeMillis(), !TextUtils.isEmpty(streamName) ? streamName : liveID, userId);
        }
        String sName = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (apiInterface != null && !TextUtils.isEmpty(sName)) {
            apiInterface.removeCohost(new RemoveCohostRequest(sName, GetSet.getUserId(), userId))
                    .enqueue(new Callback<CommonResponse>() {
                        @Override
                        public void onResponse(@NonNull Call<CommonResponse> call,
                                               @NonNull Response<CommonResponse> response) {
                            Log.e(TAG, "removeCohost api success");
                        }

                        @Override
                        public void onFailure(@NonNull Call<CommonResponse> call, @NonNull Throwable t) {
                            Log.w(TAG, "removeCohost api failure", t);
                        }
                    });
        }
        updateMultiLiveStreamThenDetails();
        updateStreamDynamicSingle();
        Log.e(TAG, "removeMultiLiveCohost userId=" + userId);
    }

    private void removeCohostFromLists(@Nullable String userId) {
        if (TextUtils.isEmpty(userId)) {
            return;
        }
        for (int i = currentGuests.size() - 1; i >= 0; i--) {
            PkGuestUserModel g = currentGuests.get(i);
            if (g != null && TextUtils.equals(g.getUserId(), userId)) {
                currentGuests.remove(i);
            }
        }
        if (pkGuestCurrentAdapter != null) {
            pkGuestCurrentAdapter.setItems(new ArrayList<>(currentGuests));
        }
        updatePkGuestsDialogState();
    }

    /**
     * Host Accept ({@code btnInviteGuest}): emit {@code cohost_accepted} + seat guest for multi-live.
     * Does not change single-live publish — grid activates when cohost stream arrives.
     */
    private void acceptCohostRequest(@Nullable PkGuestUserModel model) {
        if (model == null || TextUtils.isEmpty(model.getUserId())) {
            return;
        }
        if (currentGuests.size() >= CoHostService.MAX_MULTI_LIVE_USERS - 1
                || !ZEGOLiveStreamingManager.getInstance().canAcceptMoreGuests()) {
            Toast.makeText(this, R.string.pk_cohost_full, Toast.LENGTH_SHORT).show();
            return;
        }
        for (PkGuestUserModel g : currentGuests) {
            if (g != null && TextUtils.equals(g.getUserId(), model.getUserId())) {
                // Already accepted — still remove from requests.
                break;
            }
        }

        String name = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        int seat = Math.max(1, nextCohostGuestSeat);
        String cohostStreamId = PkLiveChatSocketHelper.buildCohostStreamId(name, seat);
        nextCohostGuestSeat = seat + 1;

        initLiveChatSocket();
        if (chatSocketHelper != null) {
            chatSocketHelper.sendCohostAccepted(model.getUserId(), cohostStreamId);
        }

        int reqIndex = guestRequests.indexOf(model);
        if (reqIndex < 0) {
            for (int i = 0; i < guestRequests.size(); i++) {
                PkGuestUserModel r = guestRequests.get(i);
                if (r != null && TextUtils.equals(r.getUserId(), model.getUserId())) {
                    reqIndex = i;
                    break;
                }
            }
        }
        if (reqIndex >= 0) {
            guestRequests.remove(reqIndex);
            if (pkGuestRequestsAdapter != null) {
                pkGuestRequestsAdapter.removeAt(reqIndex);
            }
        }

        boolean alreadyGuest = false;
        for (PkGuestUserModel g : currentGuests) {
            if (g != null && TextUtils.equals(g.getUserId(), model.getUserId())) {
                alreadyGuest = true;
                break;
            }
        }
        if (!alreadyGuest) {
            currentGuests.add(0, model);
            if (pkGuestCurrentAdapter != null) {
                pkGuestCurrentAdapter.setItems(new ArrayList<>(currentGuests));
            }
        }
        if (guestRequests.isEmpty()) {
            hideGuestJoinRequestUi();
        }

        // Seed multi grid with host; guest cell appears on onReceiveStreamAdd.
        if (multiLiveGridHelper != null) {
            multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());
            ZEGOSDKUser host = ZEGOLiveStreamingManager.getInstance().getHostUser();
            if (host == null) {
                host = new ZEGOSDKUser(GetSet.getUserId(),
                        !TextUtils.isEmpty(GetSet.getName()) ? GetSet.getName() : GetSet.getUserName());
                ZEGOLiveStreamingManager.getInstance().setHostUser(host);
            }
            multiLiveGridHelper.upsertUser(host);
            multiLiveGridHelper.upsertUser(new ZEGOSDKUser(model.getUserId(),
                    !TextUtils.isEmpty(model.getName()) ? model.getName() : model.getUserId()));
        }

        Toast.makeText(this, R.string.pk_cohost_accept_sent, Toast.LENGTH_SHORT).show();
        Log.e(TAG, "cohost_accepted to=" + model.getUserId() + " streamId=" + cohostStreamId);

        // Multi-live only: updatestream → streamdetails (does not touch single-live startStreamApi).
        updateMultiLiveStreamThenDetails();
        updatePkGuestsDialogState();
    }

    /**
     * After cohost accept: POST /livestreams/updatestream then POST /livestreams/streamdetails.
     * Additive — does not change single-live {@link #startStreamApi()}.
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
            userName = "Host";
        }
        UpdateStreamRequest body = new UpdateStreamRequest(
                streamId,
                StreamConstants.TAG_TYPE_MULTIPLE,
                GetSet.getUserId(),
                userName,
                StreamConstants.TAG_USER_TYPE_HOST);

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

    /** Multi-live streamdetails — applies header + {@code stream_cohost_list} seats. */
    private void fetchMultiLiveStreamDetails() {
        String name = resolveStreamDetailsQueryName();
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

    /** Sync multi grid names from {@code stream_cohost_list} (additive). */
    private void applyStreamCohostListFromDetails(@Nullable StreamDetails details) {
        if (details == null || details.getStreamCohostList() == null
                || multiLiveGridHelper == null) {
            return;
        }
        multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());
        for (StreamDetails.StreamCohost item : details.getStreamCohostList()) {
            if (item == null || TextUtils.isEmpty(item.getUserId())) {
                continue;
            }
            String uname = !TextUtils.isEmpty(item.getUserName())
                    ? item.getUserName() : item.getUserId();
            multiLiveGridHelper.upsertUser(new ZEGOSDKUser(item.getUserId(), uname));
        }
    }

    /** Play remote cohost streams on multi grid (single-live hostView unchanged until 2+ seats). */
    private void listenSDKEvent() {
        if (expressEventHandler != null) {
            return;
        }
        expressEventHandler = new IExpressEngineEventHandler() {
            @Override
            public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {
                if (userList == null || userList.isEmpty() || leaving) {
                    return;
                }
                ZEGOLiveStreamingManager.getInstance().onReceiveStreamAdd(userList);
                runOnUiThread(() -> {
                    for (ZEGOSDKUser user : userList) {
                        if (user == null || TextUtils.isEmpty(user.userID)) {
                            continue;
                        }
                        if (TextUtils.equals(user.userID, GetSet.getUserId())) {
                            continue;
                        }
                        Log.e(TAG, "onReceiveStreamAdd remote stream detected: userID=" + user.userID + " mainStreamID=" + user.getMainStreamID());
                        if (pkOtherVideo != null && !TextUtils.isEmpty(user.getMainStreamID())) {
                            pkOtherVideo.setUserID(user.userID);
                            pkOtherVideo.setStreamID(user.getMainStreamID());
                            pkOtherVideo.startPlayRemoteAudioVideo();
                        }
                        if (multiLiveGridHelper != null) {
                            multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());
                            multiLiveGridHelper.upsertUser(user);
                        }
                    }
                });
            }

            @Override
            public void onMicrophoneOpen(String userID, boolean open) {
                runOnUiThread(() -> {
                    if (multiLiveGridHelper != null) {
                        multiLiveGridHelper.setMicStatus(userID, open);
                    }
                    update1v1MicStatus(userID, open);
                });
            }

            @Override
            public void onReceiveStreamRemove(List<ZEGOSDKUser> userList) {
                if (userList == null || leaving) {
                    return;
                }
                ZEGOLiveStreamingManager.getInstance().onReceiveStreamRemove(userList);
                runOnUiThread(() -> {
                    if (multiLiveGridHelper == null) {
                        return;
                    }
                    for (ZEGOSDKUser user : userList) {
                        if (user != null) {
                            multiLiveGridHelper.removeUser(user.userID);
                            removeCohostFromLists(user.userID);
                        }
                    }
                });
            }
        };
        ZEGOSDKManager.getInstance().expressService.addEventHandler(expressEventHandler, false);
    }

    /**
     * POST /livestreams/cohostlist with {@code stream_name} + {@code user_id}.
     * Refreshes current guests and pending request lists in the open dialog.
     */
    private void fetchCohostList() {
        String name = resolveStreamDetailsQueryName();
        if (TextUtils.isEmpty(name)) {
            name = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        }
        if (!NetworkReceiver.isConnected() || apiInterface == null || TextUtils.isEmpty(name)) {
            Log.w(TAG, "fetchCohostList skipped name=" + name);
            stopRefreshAnimation();
            return;
        }
        CohostListRequest body = new CohostListRequest(name, GetSet.getUserId());
        Log.e(TAG, "cohostlist request stream_name=" + name + " user_id=" + GetSet.getUserId());
        apiInterface.getCohostList(body).enqueue(new Callback<CohostListResponse>() {
            @Override
            public void onResponse(@NonNull Call<CohostListResponse> call,
                                   @NonNull Response<CohostListResponse> response) {
                stopRefreshAnimation();
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (pkGuestsDialog == null || !pkGuestsDialog.isShowing()) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Log.w(TAG, "cohostlist HTTP " + response.code());
                    return;
                }
                CohostListResponse body = response.body();
                if (!TextUtils.isEmpty(body.getStatus())
                        && !Constants.TAG_TRUE.equalsIgnoreCase(body.getStatus())) {
                    Log.w(TAG, "cohostlist status=" + body.getStatus()
                            + " message=" + body.getMessage());
                    return;
                }
                applyCohostListResponse(body);
            }

            @Override
            public void onFailure(@NonNull Call<CohostListResponse> call, @NonNull Throwable t) {
                stopRefreshAnimation();
                Log.e(TAG, "cohostlist failed", t);
            }
        });
    }

    private void applyCohostListResponse(@NonNull CohostListResponse body) {
        currentGuests.clear();
        guestRequests.clear();

        // accepted_user_list → current guests; request_user_list → pending requests
        List<PkGuestUserModel> mappedCurrent = mapCohostItems(body.getAcceptedUserList());
        List<PkGuestUserModel> mappedRequests = mapCohostItems(body.getRequestUserList());
        currentGuests.addAll(mappedCurrent);
        guestRequests.addAll(mappedRequests);

        if (pkGuestCurrentAdapter != null) {
            pkGuestCurrentAdapter.setItems(new ArrayList<>(currentGuests));
        }
        if (pkGuestRequestsAdapter != null) {
            pkGuestRequestsAdapter.setItems(new ArrayList<>(guestRequests));
        }
        updatePkGuestsDialogState();

        // Keep tip/badge in sync with pending requests from API.
        if (guestRequests.isEmpty()) {
            hideGuestJoinRequestUi();
        } else {
            if (layoutGuestJoinTip != null) {
                layoutGuestJoinTip.setVisibility(View.VISIBLE);
                layoutGuestJoinTip.bringToFront();
                layoutGuestJoinTip.setElevation(15f * getResources().getDisplayMetrics().density);
            }
            if (viewGuestBadge != null) {
                viewGuestBadge.setVisibility(View.VISIBLE);
            }
        }
        // Keep GuestN counter ahead of already-accepted guests.
        nextCohostGuestSeat = Math.max(nextCohostGuestSeat, currentGuests.size() + 1);
        Log.e(TAG, "cohostlist applied current=" + currentGuests.size()
                + " requests=" + guestRequests.size());
    }

    @NonNull
    private static List<PkGuestUserModel> mapCohostItems(
            @Nullable List<CohostListResponse.CohostItem> items) {
        List<PkGuestUserModel> out = new ArrayList<>();
        if (items == null) {
            return out;
        }
        for (CohostListResponse.CohostItem item : items) {
            if (item == null) {
                continue;
            }
            String id = item.getUserId();
            if (TextUtils.isEmpty(id)) {
                continue;
            }
            String name = item.getUserName();
            if (TextUtils.isEmpty(name)) {
                name = "Guest";
            }
            String location = item.getLocation();
            if (location == null) {
                location = "";
            }
            out.add(new PkGuestUserModel(id, name, location, item.getUserImage()));
        }
        return out;
    }

    /**
     * Multi-live cohost seat tap → profile bottom sheet (design: dialog_pk_cohost_profile).
     */
    private void showCohostProfileDialog(@Nullable String userId, @Nullable String userName) {
        if (isFinishing() || isDestroyed() || TextUtils.isEmpty(userId)) {
            return;
        }
        if (pkCohostProfileDialog != null && pkCohostProfileDialog.isShowing()) {
            return;
        }

        String name = !TextUtils.isEmpty(userName) ? userName : "Guest";
        String avatarUrl = "";
        String location = "";
        for (PkGuestUserModel g : currentGuests) {
            if (g != null && TextUtils.equals(g.getUserId(), userId)) {
                if (!TextUtils.isEmpty(g.getName())) {
                    name = g.getName();
                }
                avatarUrl = g.getAvatarUrl() != null ? g.getAvatarUrl() : "";
                location = g.getLocation() != null ? g.getLocation() : "";
                break;
            }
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
                txtMeta.setText(!TextUtils.isEmpty(location)
                        ? location
                        : getString(R.string.pk_cohost_profile_meta_placeholder));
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
                  //  Glide.with(this).load(ImageUtils.getImageUrl(avatarUrl)).apply(options).into(imgPhoto);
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

    private void showPkGuestOptionsDialog(@Nullable PkGuestUserModel guest) {
        if (guest == null || isFinishing() || isDestroyed()) {
            return;
        }
        if (pkGuestOptionsDialog != null && pkGuestOptionsDialog.isShowing()) {
            return;
        }

        try {
            pkGuestOptionsDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_guest_options, null);
            pkGuestOptionsDialog.setContentView(sheet);
            pkGuestOptionsDialog.setCancelable(true);
            pkGuestOptionsDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (pkGuestOptionsDialog.getWindow() != null) {
                pkGuestOptionsDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            TextView txtTitle = sheet.findViewById(R.id.txtGuestOptionsTitle);
            if (txtTitle != null) {
                txtTitle.setText(!TextUtils.isEmpty(guest.getName()) ? guest.getName() : "Guest");
            }

            View.OnClickListener dismissClick = v -> {
                if (pkGuestOptionsDialog != null && pkGuestOptionsDialog.isShowing()) {
                    pkGuestOptionsDialog.dismiss();
                }
            };
            View rowViewProfile = sheet.findViewById(R.id.rowViewProfile);
            View rowSendGift = sheet.findViewById(R.id.rowSendGift);
            View rowGuestMediumView = sheet.findViewById(R.id.rowGuestMediumView);
            View rowGuestLargeView = sheet.findViewById(R.id.rowGuestLargeView);
            if (rowViewProfile != null) {
                rowViewProfile.setOnClickListener(dismissClick);
            }
            if (rowSendGift != null) {
                rowSendGift.setOnClickListener(dismissClick);
            }
            if (rowGuestMediumView != null) {
                rowGuestMediumView.setOnClickListener(dismissClick);
            }
            if (rowGuestLargeView != null) {
                rowGuestLargeView.setOnClickListener(dismissClick);
            }

            pkGuestOptionsDialog.setOnShowListener(dialogInterface -> {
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

            pkGuestOptionsDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "showPkGuestOptionsDialog failed", e);
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    private void showPkInstantBattleDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (pkInstantBattleDialog != null && pkInstantBattleDialog.isShowing()) {
            return;
        }

        try {
            pkInstantBattleDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_instant_battle, null);
            pkInstantBattleDialog.setContentView(sheet);
            pkInstantBattleDialog.setCancelable(true);
            pkInstantBattleDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (pkInstantBattleDialog.getWindow() != null) {
                pkInstantBattleDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            View btnBack = sheet.findViewById(R.id.btnInstantBattleBack);
            if (btnBack != null) {
                btnBack.setOnClickListener(v -> {
                    if (pkInstantBattleDialog != null && pkInstantBattleDialog.isShowing()) {
                        pkInstantBattleDialog.dismiss();
                    }
                });
            }

            ProgressBar progressBar = sheet.findViewById(R.id.progressInstantStreamers);
            TextView txtEmpty = sheet.findViewById(R.id.txtEmptyStreamers);
            RecyclerView recycler = sheet.findViewById(R.id.recyclerInstantStreamers);

            if (recycler != null) {
                recycler.setLayoutManager(new LinearLayoutManager(this));
                PkInstantStreamersAdapter adapter = new PkInstantStreamersAdapter(this, streamer -> {
                    if (pkInstantBattleDialog != null && pkInstantBattleDialog.isShowing()) {
                        pkInstantBattleDialog.dismiss();
                    }
                    sendPkInvite(streamer);
                });
                recycler.setAdapter(adapter);

                if (apiInterface != null) {
                    if (progressBar != null) {
                        progressBar.setVisibility(View.VISIBLE);
                    }
                    recycler.setVisibility(View.GONE);
                    if (txtEmpty != null) {
                        txtEmpty.setVisibility(View.GONE);
                    }

                    apiInterface.getPublisherSingleLiveList(new PublisherSingleLiveRequest(GetSet.getUserId())).enqueue(new Callback<StreamersListResponse>() {
                        @Override
                        public void onResponse(Call<StreamersListResponse> call, Response<StreamersListResponse> response) {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                            if (response.isSuccessful() && response.body() != null && response.body().getResult() != null && !response.body().getResult().isEmpty()) {
                                adapter.setItems(response.body().getResult());
                                recycler.setVisibility(View.VISIBLE);
                                if (txtEmpty != null) {
                                    txtEmpty.setVisibility(View.GONE);
                                }
                            } else {
                                recycler.setVisibility(View.GONE);
                                if (txtEmpty != null) {
                                    txtEmpty.setVisibility(View.VISIBLE);
                                }
                            }
                        }

                        @Override
                        public void onFailure(Call<StreamersListResponse> call, Throwable t) {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (progressBar != null) {
                                progressBar.setVisibility(View.GONE);
                            }
                            recycler.setVisibility(View.GONE);
                            if (txtEmpty != null) {
                                txtEmpty.setVisibility(View.VISIBLE);
                            }
                        }
                    });
                }
            }

            pkInstantBattleDialog.setOnShowListener(dialogInterface -> {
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

            pkInstantBattleDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "showPkInstantBattleDialog failed", e);
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    private void sendPkInvite(StreamersListResponse.Streamer streamer) {
        if (streamer == null || TextUtils.isEmpty(streamer.getHostId())) {
            Log.e(TAG, "sendPkInvite invalid streamer or hostId");
            return;
        }

        Log.e(TAG, "sendPkInvite: " + new Gson().toJson(streamer));
        String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        String myUserId = GetSet.getUserId();
        String myUserName = !TextUtils.isEmpty(GetSet.getName()) ? GetSet.getName() : GetSet.getUserName();
        String myUserImage = GetSet.getUserImage() != null ? GetSet.getUserImage() : "";

        Log.e(TAG, "sendPkInvite via ZIM sendUserRequest: targetHostId=" + streamer.getHostId() + ", targetStream=" + streamer.getStreamname() + ", myStream=" + myStream);

        try {
            JSONObject extendedJson = new JSONObject();
            extendedJson.put("from_user_id", myUserId);
            extendedJson.put("sender_name", myUserName);
            extendedJson.put("sender_image", myUserImage);
            extendedJson.put("from_stream_name", myStream);
            extendedJson.put("type", "battle");

            im.zego.zim.entity.ZIMCallInviteConfig config = new im.zego.zim.entity.ZIMCallInviteConfig();
            config.timeout = 30;
            config.extendedData = extendedJson.toString();

            List<String> invitees = java.util.Collections.singletonList(streamer.getHostId());
            ZEGOSDKManager.getInstance().zimService.sendUserRequest(invitees, config, (callID, info, errorInfo) -> {
                int code = errorInfo != null ? errorInfo.code.value() : -1;
                Log.e(TAG, "ZIM sendUserRequest callID=" + callID + ", code=" + code);
            });
        } catch (Exception e) {
            Log.e(TAG, "sendPkInvite zim exception", e);
        }
        Toast.makeText(this, R.string.request_sent_successfully, Toast.LENGTH_SHORT).show();
    }

    private BottomSheetDialog matchInviteDialog;

    private void showMatchInviteDialog(String fromUserId, String senderName, String senderImage, String fromStreamName) {
        Log.e(TAG, "showMatchInviteDialog: fromUserId=" + fromUserId + ", senderName=" + senderName + ", senderImage=" + senderImage + ", fromStreamName=" + fromStreamName);
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (matchInviteDialog != null && matchInviteDialog.isShowing()) {
            Log.w(TAG, "showMatchInviteDialog already showing");
            return;
        }

        try {
            if (pkBattleDialog != null && pkBattleDialog.isShowing()) {
                pkBattleDialog.dismiss();
            }
            if (pkInstantBattleDialog != null && pkInstantBattleDialog.isShowing()) {
                pkInstantBattleDialog.dismiss();
            }
            if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                pkStartBattleDialog.dismiss();
            }

            matchInviteDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.bottomsheet_pk_invite, null);
            matchInviteDialog.setContentView(sheet);
            matchInviteDialog.setCancelable(true);
            matchInviteDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (matchInviteDialog.getWindow() != null) {
                matchInviteDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            ImageView host1Img = sheet.findViewById(R.id.host1Img);
            TextView host1Name = sheet.findViewById(R.id.host1Name);
            ImageView host2Img = sheet.findViewById(R.id.host2Img);
            TextView host2Name = sheet.findViewById(R.id.host2Name);
            View btnDecline = sheet.findViewById(R.id.btnDecline);
            View btnAccept = sheet.findViewById(R.id.btnAccept);

            String displayName = !TextUtils.isEmpty(senderName) && !senderName.equals(fromUserId)
                    ? senderName
                    : "Host";
            if (host1Name != null) {
                host1Name.setText(displayName);
            }
            if (host1Img != null) {
                String img1 = !TextUtils.isEmpty(senderImage) ? senderImage : "";
                if (!TextUtils.isEmpty(img1) && !img1.startsWith("http")) {
                    img1 = Constants.IMAGE_URL + img1;
                }
                Glide.with(this)
                        .load(!TextUtils.isEmpty(img1) ? img1 : R.drawable.avatar)
                        .placeholder(R.drawable.avatar)
                        .error(R.drawable.avatar)
                        .into(host1Img);
            }

            String myName = !TextUtils.isEmpty(txtHostName.getText().toString()) ? txtHostName.getText().toString() :txtHostName.getText().toString();
            if (host2Name != null) {
                host2Name.setText(!TextUtils.isEmpty(myName) ? myName : "Me");
            }
            if (host2Img != null) {
                String img2 = GetSet.getUserImage() != null ? GetSet.getUserImage() : "";
                if (!TextUtils.isEmpty(img2) && !img2.startsWith("http")) {
                    img2 = Constants.IMAGE_URL + img2;
                }
                Glide.with(this)
                        .load(!TextUtils.isEmpty(img2) ? img2 : R.drawable.avatar)
                        .placeholder(R.drawable.avatar)
                        .error(R.drawable.avatar)
                        .into(host2Img);
            }

            if (btnDecline != null) {
                btnDecline.setOnClickListener(v -> {
                    if (matchInviteDialog != null && matchInviteDialog.isShowing()) {
                        matchInviteDialog.dismiss();
                    }
                    declineBattleMatch(fromStreamName);
                });
            }

            if (btnAccept != null) {
                btnAccept.setOnClickListener(v -> {
                    if (matchInviteDialog != null && matchInviteDialog.isShowing()) {
                        matchInviteDialog.dismiss();
                    }
                    acceptBattleMatch(fromUserId, displayName, fromStreamName);
                });
            }

            matchInviteDialog.setOnShowListener(dialogInterface -> {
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

            matchInviteDialog.show();
        } catch (Exception e) {
            Log.e(TAG, "showMatchInviteDialog failed", e);
        }
    }

    private void declineBattleMatch(String fromStreamName) {
        if (chatSocketHelper != null) {
            chatSocketHelper.declineBattle(currentBattleId);
        }
        if (!TextUtils.isEmpty(incomingZegoRequestId)) {
            try {
                ZIMCallRejectConfig config = new ZIMCallRejectConfig();
                ZEGOSDKManager.getInstance().zimService.rejectUserRequest(incomingZegoRequestId, config, (callID, errorInfo) -> {
                    Log.e(TAG, "Zego rejectUserRequest code: " + (errorInfo != null ? errorInfo.code : "null"));
                });
            } catch (Exception e) {
                Log.e(TAG, "Zego rejectUserRequest exception", e);
            }
        }
        Toast.makeText(this, "Match Declined", Toast.LENGTH_SHORT).show();
    }

    private void acceptBattleMatch(String oppHostId, String oppHostName, String oppHostStreamId) {
        Log.e(TAG, "acceptBattleMatch: oppHostId=" + oppHostId + ", oppHostName=" + oppHostName + ", oppHostStreamId=" + oppHostStreamId);
        String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;

        if (chatSocketHelper != null) {
            String targetStream = !TextUtils.isEmpty(oppHostStreamId) ? oppHostStreamId : oppHostId;
            chatSocketHelper.acceptBattle(currentBattleId, currentPkId, targetStream);
        }

        if (!TextUtils.isEmpty(incomingZegoRequestId)) {
            try {
                ZIMCallAcceptConfig config = new ZIMCallAcceptConfig();
                JSONObject extendedJson = new JSONObject();
                extendedJson.put("acceptor_user_id", GetSet.getUserId());
                extendedJson.put("acceptor_user_name", !TextUtils.isEmpty(GetSet.getName()) ? GetSet.getName() : GetSet.getUserName());
                extendedJson.put("acceptor_user_image", GetSet.getUserImage() != null ? GetSet.getUserImage() : "");
                extendedJson.put("acceptor_stream_name", myStream);
                config.extendedData = extendedJson.toString();

                ZEGOSDKManager.getInstance().zimService.acceptUserRequest(incomingZegoRequestId, config, (callID, errorInfo) -> {
                    Log.e(TAG, "Zego acceptUserRequest code: " + (errorInfo != null ? errorInfo.code : "null"));
                });
            } catch (Exception e) {
                Log.e(TAG, "Zego acceptUserRequest exception", e);
            }
        }

        if (!TextUtils.isEmpty(oppHostStreamId) && !TextUtils.equals(oppHostStreamId, myStream)) {
            Log.e(TAG, "acceptBattleMatch: Host B switching to Host A Zego room " + oppHostStreamId + " from " + myStream);
            ZEGOSDKManager.getInstance().switchRoom(myStream, oppHostStreamId, (errorCode, message) -> {
                Log.e(TAG, "Host B switchRoom result: code=" + errorCode + " msg=" + message);
                ZEGOLiveStreamingManager.getInstance().startCoHost();
                if (isHost && pkSelfVideo != null) {
                    try {
                        ZEGOSDKManager.getInstance().expressService.stopPreview();
                    } catch (Exception ignored) {
                    }
                    pkSelfVideo.startPreviewOnly();
                }
            });
        } else {
            ZEGOLiveStreamingManager.getInstance().startCoHost();
            if (isHost && pkSelfVideo != null) {
                try {
                    ZEGOSDKManager.getInstance().expressService.stopPreview();
                } catch (Exception ignored) {
                }
                pkSelfVideo.startPreviewOnly();
            }
        }
        if (multiLiveGridHelper != null) {
            multiLiveGridHelper.setLocalPreviewUserId(GetSet.getUserId());

            ZEGOSDKUser localUser = new ZEGOSDKUser(GetSet.getUserId(), !TextUtils.isEmpty(GetSet.getName()) ? GetSet.getName() : GetSet.getUserName());
            localUser.setStreamID(!TextUtils.isEmpty(myStream) ? myStream : GetSet.getUserId());

            String displayName = (!TextUtils.isEmpty(oppHostName) && !oppHostName.equals(oppHostId)) ? oppHostName : "Opponent";
            ZEGOSDKUser oppUser = new ZEGOSDKUser(oppHostId, displayName);
            oppUser.setStreamID(!TextUtils.isEmpty(oppHostStreamId) ? oppHostStreamId : oppHostId);

            multiLiveGridHelper.upsertUser(localUser);
            multiLiveGridHelper.upsertUser(oppUser);
        }
        enter1v1PkMode(oppHostId, oppHostName, oppHostStreamId,"acceptBattleMatch");
        Toast.makeText(this, "Match Accepted", Toast.LENGTH_SHORT).show();
    }

    private void enter1v1PkMode(String oppHostId, String oppHostName, String oppHostStreamId, String s) {
        Log.e(TAG, "enter1v1PkMode oppHostId=" + s + "@" + oppHostId + " oppHostName=" + oppHostName + " oppHostStreamId=" + oppHostStreamId);
        this.oppHostId = oppHostId != null ? oppHostId : "";
        this.oppHostStreamId = oppHostStreamId != null ? oppHostStreamId : "";

        try {
            if (pkBattleDialog != null && pkBattleDialog.isShowing()) {
                pkBattleDialog.dismiss();
            }
            if (pkInstantBattleDialog != null && pkInstantBattleDialog.isShowing()) {
                pkInstantBattleDialog.dismiss();
            }
            if (matchInviteDialog != null && matchInviteDialog.isShowing()) {
                matchInviteDialog.dismiss();
            }
            if (pkStartBattleDialog != null && pkStartBattleDialog.isShowing()) {
                pkStartBattleDialog.dismiss();
            }
        } catch (Exception ignored) {
        }

        View cover = findViewById(R.id.viewHostPreviewCover);
        if (cover != null) {
            cover.setVisibility(View.GONE);
        }

        View mainHostLayout = findViewById(R.id.main_host_video_layout);
        if (mainHostLayout != null) {
            mainHostLayout.setVisibility(View.GONE);
        }

        if (hostView != null) {
            try {
                hostView.stopPlayRemoteAudioVideo();
            } catch (Exception ignored) {
            }
            hostView.setVisibility(View.GONE);
        }

        if (isHost) {
            try {
                ZEGOSDKManager.getInstance().expressService.stopPreview();
            } catch (Exception ignored) {
            }
        }
        if (multiLiveContainer != null) {
            multiLiveContainer.setVisibility(View.GONE);
        }

        if (pkVideoLayout != null) {
            pkVideoLayout.setVisibility(View.VISIBLE);
        }

        if (layoutMessages != null && layoutMessages.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams msgLp = (ConstraintLayout.LayoutParams) layoutMessages.getLayoutParams();
            msgLp.height = 0;
            msgLp.topToBottom = R.id.pk_video_layout;
            msgLp.bottomToTop = R.id.layoutBottomActions;
            layoutMessages.setLayoutParams(msgLp);
        }

        String myName = !TextUtils.isEmpty(txtHostName.getText().toString()) ? txtHostName.getText().toString() : (!TextUtils.isEmpty(GetSet.getName()) ? GetSet.getName() : GetSet.getUserName());
        if (txtSelfName != null) {
            txtSelfName.setText(!TextUtils.isEmpty(myName) ? myName : "Me");
        }
        if (txtSelfTopName != null) {
            txtSelfTopName.setText(!TextUtils.isEmpty(myName) ? myName : "Me");
        }
        if (txtOtherName != null) {
            txtOtherName.setText(!TextUtils.isEmpty(oppHostName) ? oppHostName : "Opponent");
        }
        if (txtOtherTopName != null) {
            txtOtherTopName.setText(!TextUtils.isEmpty(oppHostName) ? oppHostName : "Opponent");
        }
        if (imgSelfTopAvatar != null) {
            String img1 = GetSet.getUserImage() != null ? GetSet.getUserImage() : "";
            if (!TextUtils.isEmpty(img1) && !img1.startsWith("http")) {
                img1 = Constants.IMAGE_URL + img1;
            }
            Glide.with(this)
                    .load(!TextUtils.isEmpty(img1) ? img1 : R.drawable.avatar)
                    .placeholder(R.drawable.avatar)
                    .error(R.drawable.avatar)
                    .into(imgSelfTopAvatar);
        }
        if (imgOtherTopAvatar != null) {
            Glide.with(this)
                    .load(R.drawable.avatar)
                    .placeholder(R.drawable.avatar)
                    .error(R.drawable.avatar)
                    .into(imgOtherTopAvatar);
        }
        update1v1MicStatus(GetSet.getUserId(), enableMic);

        String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        String localStreamId = myStream + "_" + GetSet.getUserId() + "_main_host";

        if (pkSelfVideo != null) {
            pkSelfVideo.setUserID(GetSet.getUserId());
            pkSelfVideo.setStreamID(localStreamId);
            pkSelfVideo.startPlayRemoteAudioVideo();
//            if (isHost) {
//                pkSelfVideo.startPreviewOnly();
//            } else {
//                pkSelfVideo.startPlayRemoteAudioVideo();
//            }
        }

        if (pkOtherVideo != null && !TextUtils.isEmpty(oppHostId)) {
            String remoteStreamId = oppHostStreamId;
            if (!TextUtils.isEmpty(remoteStreamId) && !remoteStreamId.contains("_main_")) {
                remoteStreamId = oppHostStreamId + "_" + oppHostId + "_main_host";
            }
            pkOtherVideo.setUserID(oppHostId);
            pkOtherVideo.setStreamID(remoteStreamId);
            pkOtherVideo.startPlayRemoteAudioVideo();
        }

        if (btnRemoveOtherHost != null) {
            btnRemoveOtherHost.setVisibility(isHost ? View.VISIBLE : View.GONE);
            btnRemoveOtherHost.setOnClickListener(v -> removeMultiLiveCohost(oppHostId));
        }
    }

    private void exit1v1PkMode() {
        Log.e(TAG, "exit1v1PkMode");
        this.oppHostId = "";
        this.oppHostStreamId = "";
        stopPkBattleTimerAndUi();
        if (pkOtherVideo != null) {
            try {
                pkOtherVideo.stopPlayRemoteAudioVideo();
            } catch (Exception ignored) {
            }
        }
        if (pkSelfVideo != null) {
            try {
                pkSelfVideo.stopPreviewOnly();
                pkSelfVideo.stopPlayRemoteAudioVideo();
            } catch (Exception ignored) {
            }
        }
        if (pkVideoLayout != null) {
            pkVideoLayout.setVisibility(View.GONE);
        }

        if (layoutMessages != null && layoutMessages.getLayoutParams() instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams msgLp = (ConstraintLayout.LayoutParams) layoutMessages.getLayoutParams();
            msgLp.height = (int) (220f * getResources().getDisplayMetrics().density);
            msgLp.topToBottom = ConstraintLayout.LayoutParams.UNSET;
            msgLp.bottomToTop = R.id.layoutBottomActions;
            layoutMessages.setLayoutParams(msgLp);
        }

        View mainHostLayout = findViewById(R.id.main_host_video_layout);
        if (mainHostLayout != null) {
            mainHostLayout.setVisibility(View.VISIBLE);
        }

        if (hostView != null) {
            hostView.setVisibility(View.VISIBLE);
            if (isHost) {
                hostView.setUserID(GetSet.getUserId());
                hostView.startPreviewOnly();
            } else {
                String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
                hostView.setUserID(publisherId);
                hostView.setStreamID(myStream + "_" + publisherId + "_main_host");
                hostView.startPlayRemoteAudioVideo();
            }
        }
    }

    private void updatePkBattleScoreAndBar(@Nullable String recipientId, long gemsValue) {
        runOnUiThread(() -> {
            if (layoutPkBattleOverlay == null || layoutPkBattleOverlay.getVisibility() != View.VISIBLE) {
                return;
            }
            long pts = gemsValue > 0 ? gemsValue : 1L;
            if (!TextUtils.isEmpty(recipientId) && TextUtils.equals(recipientId, oppHostId)) {
                otherPkScore += pts;
            } else {
                selfPkScore += pts;
            }

            if (txtSelfPkScore != null) {
                txtSelfPkScore.setText(String.valueOf(selfPkScore));
            }
            if (txtSelfTopGems != null) {
                txtSelfTopGems.setText(String.valueOf(selfPkScore));
            }
            if (txtOtherPkScore != null) {
                txtOtherPkScore.setText(String.valueOf(otherPkScore));
            }
            if (txtOtherTopGems != null) {
                txtOtherTopGems.setText(String.valueOf(otherPkScore));
            }

            long total = selfPkScore + otherPkScore;
            int progress = 50;
            if (total > 0) {
                progress = (int) ((selfPkScore * 100L) / total);
                progress = Math.max(5, Math.min(95, progress));
            }
            if (pkProgressBar != null) {
                pkProgressBar.setProgress(progress);
            }
        });
    }

    private void startPkBattleTimerAndUi(long durationSeconds) {
        runOnUiThread(() -> {
            selfPkScore = 0;
            otherPkScore = 0;
            if (layoutPkBattleOverlay != null) {
                layoutPkBattleOverlay.setVisibility(View.VISIBLE);
            }
            if (imgPkVsLogo != null) {
                imgPkVsLogo.setVisibility(View.VISIBLE);
            }
            if (txtSelfPkScore != null) {
                txtSelfPkScore.setText("0");
            }
            if (txtOtherPkScore != null) {
                txtOtherPkScore.setText("0");
            }
            if (pkProgressBar != null) {
                pkProgressBar.setProgress(50);
            }
            if (imgSelfWinnerBadge != null) {
                imgSelfWinnerBadge.setVisibility(View.GONE);
            }
            if (imgOtherWinnerBadge != null) {
                imgOtherWinnerBadge.setVisibility(View.GONE);
            }
            if (imgSelfGiftBox != null) {
                imgSelfGiftBox.setVisibility(View.GONE);
            }
            if (imgOtherGiftBox != null) {
                imgOtherGiftBox.setVisibility(View.GONE);
            }
            if (txtPkCoolDown != null) {
                txtPkCoolDown.setVisibility(View.GONE);
            }

            if (pkCountDownTimer != null) {
                pkCountDownTimer.cancel();
            }

            long totalMs = (durationSeconds > 0 ? durationSeconds : 60L) * 1000L;
            pkCountDownTimer = new CountDownTimer(totalMs, 1000L) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long sec = millisUntilFinished / 1000L;
                    long m = sec / 60L;
                    long s = sec % 60L;
                    String formatted = String.format(Locale.US, "%02d:%02d", m, s);
                    if (txtPkTimer != null) {
                        txtPkTimer.setText(formatted);
                    }
                }

                @Override
                public void onFinish() {
                    if (txtPkTimer != null) {
                        txtPkTimer.setText("00:00");
                    }
                    showPkBattleTimeOverCoolDown();
                }
            }.start();
        });
    }

    private void showPkBattleTimeOverCoolDown() {
        runOnUiThread(() -> {
            if (imgPkVsLogo != null) {
                imgPkVsLogo.setVisibility(View.GONE);
            }
            if (txtPkCoolDown != null) {
                txtPkCoolDown.setVisibility(View.VISIBLE);
            }
            if (imgSelfGiftBox != null) {
                imgSelfGiftBox.setVisibility(View.VISIBLE);
            }
            if (imgOtherGiftBox != null) {
                imgOtherGiftBox.setVisibility(View.VISIBLE);
            }

            if (selfPkScore > otherPkScore) {
                if (imgSelfWinnerBadge != null) {
                    imgSelfWinnerBadge.setVisibility(View.VISIBLE);
                }
                if (imgOtherWinnerBadge != null) {
                    imgOtherWinnerBadge.setVisibility(View.GONE);
                }
            } else if (selfPkScore < otherPkScore) {
                if (imgOtherWinnerBadge != null) {
                    imgOtherWinnerBadge.setVisibility(View.VISIBLE);
                }
                if (imgSelfWinnerBadge != null) {
                    imgSelfWinnerBadge.setVisibility(View.GONE);
                }
            } else {
                if (imgSelfWinnerBadge != null) {
                    imgSelfWinnerBadge.setVisibility(View.GONE);
                }
                if (imgOtherWinnerBadge != null) {
                    imgOtherWinnerBadge.setVisibility(View.GONE);
                }
            }

            showPkResultBannerAnimation();

            if (pkVideoLayout != null) {
                pkVideoLayout.postDelayed(this::stopPkBattleTimerAndUi, 6000L);
            }
        });
    }

    private void showPkResultBannerAnimation() {
        runOnUiThread(() -> {
            if (layoutPkResultBanner == null) {
                return;
            }

            layoutPkResultBanner.setVisibility(View.VISIBLE);
            layoutPkResultBanner.setAlpha(0f);
            layoutPkResultBanner.animate().alpha(1f).setDuration(300L).start();

            String scoreText = selfPkScore + " vs " + otherPkScore;
            if (txtPkResultSubtitle != null) {
                txtPkResultSubtitle.setText(scoreText);
            }

            if (selfPkScore > otherPkScore) {
                if (txtPkResultTitle != null) {
                    txtPkResultTitle.setText("VICTORY! 🏆");
                    txtPkResultTitle.setTextColor(Color.parseColor("#FFD700"));
                }
                if (lottiePkResult != null) {
                    try {
                        lottiePkResult.setImageAssetsFolder("images/");
                        lottiePkResult.setAnimation("hearts.json");
                        lottiePkResult.playAnimation();
                    } catch (Exception e) {
                        Log.w(TAG, "lottie victory anim error", e);
                    }
                }
            } else if (selfPkScore < otherPkScore) {
                if (txtPkResultTitle != null) {
                    txtPkResultTitle.setText("DEFEAT 💔");
                    txtPkResultTitle.setTextColor(Color.parseColor("#FF4B4B"));
                }
                if (lottiePkResult != null) {
                    try {
                        lottiePkResult.setImageAssetsFolder("images/lottie/smileys/cry/");
                        lottiePkResult.setAnimation("cry.json");
                        lottiePkResult.playAnimation();
                    } catch (Exception e) {
                        Log.w(TAG, "lottie defeat anim error", e);
                    }
                }
            } else {
                if (txtPkResultTitle != null) {
                    txtPkResultTitle.setText("DRAW 🤝");
                    txtPkResultTitle.setTextColor(Color.WHITE);
                }
                if (lottiePkResult != null) {
                    try {
                        lottiePkResult.setImageAssetsFolder("images/");
                        lottiePkResult.setAnimation("likelottie.json");
                        lottiePkResult.playAnimation();
                    } catch (Exception e) {
                        Log.w(TAG, "lottie draw anim error", e);
                    }
                }
            }

            layoutPkResultBanner.postDelayed(() -> {
                if (layoutPkResultBanner != null) {
                    layoutPkResultBanner.animate()
                            .alpha(0f)
                            .setDuration(300L)
                            .withEndAction(() -> {
                                if (layoutPkResultBanner != null) {
                                    layoutPkResultBanner.setVisibility(View.GONE);
                                }
                            })
                            .start();
                }
            }, 4000L);
        });
    }

    private void stopPkBattleTimerAndUi() {
        runOnUiThread(() -> {
            if (pkCountDownTimer != null) {
                pkCountDownTimer.cancel();
                pkCountDownTimer = null;
            }
            if (layoutPkBattleOverlay != null) {
                layoutPkBattleOverlay.setVisibility(View.GONE);
            }
            if (imgPkVsLogo != null) {
                imgPkVsLogo.setVisibility(View.GONE);
            }
            if (imgSelfWinnerBadge != null) {
                imgSelfWinnerBadge.setVisibility(View.GONE);
            }
            if (imgOtherWinnerBadge != null) {
                imgOtherWinnerBadge.setVisibility(View.GONE);
            }
            if (imgSelfGiftBox != null) {
                imgSelfGiftBox.setVisibility(View.GONE);
            }
            if (imgOtherGiftBox != null) {
                imgOtherGiftBox.setVisibility(View.GONE);
            }
            if (txtPkCoolDown != null) {
                txtPkCoolDown.setVisibility(View.GONE);
            }
        });
    }

    private void updateStreamDynamic(String oppHostId, String oppHostName, String oppHostStreamId) {
        String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (apiInterface == null || TextUtils.isEmpty(myStream)) {
            return;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("type", "1on1");
        body.put("stream_id", myStream);
        body.put("userid", GetSet.getUserId());
        body.put("user_name", GetSet.getUserName() != null ? GetSet.getUserName() : "A");
        body.put("main_stream_name", myStream);

        List<Map<String, String>> oppList = new ArrayList<>();
        Map<String, String> opp = new HashMap<>();
        opp.put("opp_host_id", oppHostId != null ? oppHostId : "");
        opp.put("opp_host_name", oppHostName != null ? oppHostName : "");
        opp.put("opp_host_streamId", oppHostStreamId != null ? oppHostStreamId : "");
        oppList.add(opp);

        body.put("list_opp_host", new Gson().toJson(oppList));

        Log.e(TAG, "updateStreamDynamic body: " + new Gson().toJson(body));
        apiInterface.updateStreamDynamic(body).enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                Log.e(TAG, "updateStreamDynamic onResponse: " + (response.body() != null ? response.body().getStatus() : "null"));
            }

            @Override
            public void onFailure(Call<CommonResponse> call, Throwable t) {
                Log.e(TAG, "updateStreamDynamic onFailure", t);
            }
        });
    }

    private void callStreamLeftApi(Runnable onComplete) {
        String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (apiInterface == null || TextUtils.isEmpty(myStream)) {
            if (onComplete != null) onComplete.run();
            return;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("user_id", GetSet.getUserId());
        body.put("stream_name", myStream);
        apiInterface.streamleft(body).enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                Log.e(TAG, "streamleft onResponse: " + (response.body() != null ? response.body().getStatus() : "null"));
                if (onComplete != null) onComplete.run();
            }

            @Override
            public void onFailure(Call<CommonResponse> call, Throwable t) {
                Log.e(TAG, "streamleft onFailure", t);
                if (onComplete != null) onComplete.run();
            }
        });
    }

    private void checkAndTriggerBlastLike() {
        if (apiInterface != null) {
            String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
            Map<String, Object> body = new HashMap<>();
            body.put("user_id", GetSet.getUserId());
            body.put("stream_name", myStream);
            body.put("likes_count", 100);
            apiInterface.sendBlastlike(body).enqueue(new Callback<CommonResponse>() {
                @Override
                public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                    Log.e(TAG, "sendBlastlike onResponse: " + (response.body() != null ? response.body().getStatus() : "null"));
                }

                @Override
                public void onFailure(Call<CommonResponse> call, Throwable t) {
                    Log.e(TAG, "sendBlastlike onFailure", t);
                }
            });
        }
        playHeartAnimation(userLikeColor);
    }

    private void updateStreamDynamicSingle() {
        String myStream = !TextUtils.isEmpty(streamName) ? streamName : liveID;
        if (apiInterface == null || TextUtils.isEmpty(myStream)) {
            return;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("type", "single");
        body.put("stream_id", myStream);
        body.put("userid", GetSet.getUserId());
        body.put("user_name", GetSet.getUserName() != null ? GetSet.getUserName() : "A");
        body.put("main_stream_name", myStream);
        body.put("list_opp_host", new Gson().toJson(new ArrayList<>()));

        Log.e(TAG, "updateStreamDynamicSingle body: " + new Gson().toJson(body));
        apiInterface.updateStreamDynamic(body).enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                Log.e(TAG, "updateStreamDynamicSingle onResponse: " + (response.body() != null ? response.body().getStatus() : "null"));
            }

            @Override
            public void onFailure(Call<CommonResponse> call, Throwable t) {
                Log.e(TAG, "updateStreamDynamicSingle onFailure", t);
            }
        });
    }

    private void applyInstantTagSelection(TextView[] tags, TextView selected) {
        selectedInstantTag = selected;
        for (TextView tag : tags) {
            if (tag == null) {
                continue;
            }
            boolean isSelected = tag == selected;
            tag.setBackgroundResource(isSelected
                    ? R.drawable.bg_pk_instant_tag_selected
                    : R.drawable.bg_pk_instant_tag_unselected);
            tag.setTextColor(Color.WHITE);
        }
    }

    private void showLeaderboardDialog() {
        if (isFinishing()) {
            return;
        }
        if (leaderboardDialog != null && leaderboardDialog.isShowing()) {
            return;
        }

        try {
            leaderboardDialog = new BottomSheetDialog(this, R.style.Bottom_PkStreamerSettings);
            View sheet = getLayoutInflater().inflate(R.layout.dialog_pk_leaderboard, null);
            leaderboardDialog.setContentView(sheet);
            leaderboardDialog.setCancelable(true);
            leaderboardDialog.setCanceledOnTouchOutside(true);

            ViewGroup.LayoutParams lp = sheet.getLayoutParams();
            if (lp != null) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                sheet.setLayoutParams(lp);
            }

            if (leaderboardDialog.getWindow() != null) {
                leaderboardDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }

            RecyclerView rvLeaderboard = sheet.findViewById(R.id.rvLeaderboard);
            PkLeaderboardAdapter adapter = new PkLeaderboardAdapter();
            rvLeaderboard.setLayoutManager(new LinearLayoutManager(this));
            rvLeaderboard.setAdapter(adapter);
            adapter.setItems(buildSampleLeaderboard());

            leaderboardDialog.setOnShowListener(dialogInterface -> {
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

            leaderboardDialog.show();
            Log.e(TAG, "leaderboard dialog shown");
        } catch (Exception e) {
            Log.e(TAG, "showLeaderboardDialog failed", e);
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Sample leaderboard rows matching attached design (replace with API later).
     */
    private List<PkLeaderboardModel> buildSampleLeaderboard() {
        List<PkLeaderboardModel> list = new ArrayList<>();
        list.add(new PkLeaderboardModel(1, "Linda•Linds-", "Manhattan, NY", 187898, null, true, true));
        list.add(new PkLeaderboardModel(2, "Paula•Pau", "Brooklyn, NY", 154320, null, true, true));
        list.add(new PkLeaderboardModel(3, "Mike•Stars", "Queens, NY", 128440, null, false, false));
        list.add(new PkLeaderboardModel(4, "Sara•Bloom", "Jersey City, NJ", 98210, null, true, false));
        list.add(new PkLeaderboardModel(5, "Alex•Night", "Boston, MA", 76450, null, false, false));
        list.add(new PkLeaderboardModel(6, "Maya•Glow", "Austin, TX", 54320, null, false, false));
        return list;
    }

    /**
     * Apply mirror toggle. Front uses {@code enabled} as-is.
     * Back camera defaults opposite in Zego — invert so the same toggle matches front.
     */
    private void applyMirrorStream(boolean enabled) {
        try {
            ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
            if (engine != null) {
                boolean useMirror = frontFacing ? enabled : !enabled;
                ZegoVideoMirrorMode mode = useMirror
                        ? ZegoVideoMirrorMode.BOTH_MIRROR
                        : ZegoVideoMirrorMode.NO_MIRROR;
                engine.setVideoMirrorMode(mode);
                engine.setVideoMirrorMode(mode, ZegoPublishChannel.MAIN);
            }
        } catch (Exception e) {
            Log.w(TAG, "applyMirrorStream: " + e.getMessage());
        }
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
            prepareHostDevices(current);
            loginRoom("onCreate");
            return;
        }

        signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
            if (errorCode == 0 || errorCode == ZEGOSDKManager.ZIM_ALREADY_LOGGED_IN) {
                ZEGOSDKUser user = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                prepareHostDevices(user);
                loginRoom("onCreate");
            } else {
                showProgress(false);
                Toast.makeText(PkLiveStreamingActivity.this,
                        TextUtils.isEmpty(message) ? getString(R.string.pk_live_join_failed) : message,
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void prepareHostDevices(@Nullable ZEGOSDKUser user) {
        if (!isHost) {
            return;
        }
        if (user != null) {
            user.setCameraOpen(enableCamera);
            user.setMicrophoneOpen(enableMic);
        }
        ensureEffectsHelper();
        if (liveEffectsHelper != null) {
            liveEffectsHelper.armForNewSession();
        }
        try {
            ZEGOSDKManager.getInstance().expressService.useFrontCamera(frontFacing);
            ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera);
            ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic);
        } catch (Exception e) {
            Log.w(TAG, "prepareHostDevices: " + e.getMessage());
        }
        if (hostView != null && enableCamera) {
            hostView.setUserID(GetSet.getUserId());
            hostView.startPreviewOnly();
        }
        ZEGOLiveStreamingManager.getInstance().setHostUser(
                ZEGOSDKManager.getInstance().expressService.getCurrentUser());
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        if (!TextUtils.isEmpty(userID)) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        } else if (callback != null) {
            callback.onResult(-1, "empty userId");
        }
    }

    private void loginRoom(String from) {
        Log.e(TAG_ZEGO, "loginRoom from=" + from + " liveID=" + liveID);
        ZEGOSDKManager.getInstance().loginRoom(liveID, ZegoScenario.BROADCAST, new ZEGOSDKCallBack() {
            @Override
            public void onResult(int errorCode, String message) {
                Log.e(TAG_ZEGO, "onRoomLoginResult: " + errorCode + " :: " + message);
                if (errorCode == 0 || errorCode == ZEGOSDKManager.ZIM_ALREADY_LOGGED_IN) {
                    if (isHost) {
                        ZEGOSDKUser currentUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                        ZEGOLiveStreamingManager.getInstance().setHostUser(currentUser);
                    }
                    onJoinRoomSuccess(from);
                } else if (errorCode == 6000323 || errorCode == 6000320) {
                    ZEGOSDKManager.getInstance().logoutRoom(null);
                    onJoinRoomFailed();
                } else {
                    ZEGOSDKManager.getInstance().logoutRoom(null);
                    ZEGOLiveStreamingManager.getInstance().removeRoomData();
                    ZEGOLiveStreamingManager.getInstance().removeRoomListeners();
                    showProgress(false);
                    Toast.makeText(PkLiveStreamingActivity.this, R.string.pk_live_join_failed, Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });
    }

    private void onJoinRoomFailed() {
        signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
            if (errorCode == 0 || errorCode == ZEGOSDKManager.ZIM_ALREADY_LOGGED_IN) {
                loginRoom("failed");
            } else {
                showProgress(false);
                Toast.makeText(PkLiveStreamingActivity.this, R.string.pk_live_join_failed, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void onJoinRoomSuccess(String from) {
      //  showProgress(false);
        initLiveChatSocket();
        listenSDKEvent();
        if (isHost) {
            // streamdetails before startStream → "No Stream found"; fetch after startStream ok.
            startHostPublishPipeline();
            startStreamApi();
        } else {
            fetchStreamDetails();
        }
    }

    /**
     * Same as Chobi {@code startHostPublishPipelineAndPendingMeisheIfNeeded} without Meishe.
     */
    private void startHostPublishPipeline() {
        if (!isHost || !ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
            return;
        }
        if (!hostPublishStarted.compareAndSet(false, true)) {
            return;
        }
        try {
            ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera);
            ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic);
            try {
                if (hostView != null) {
                    hostView.stopPreviewOnly();
                }
            } catch (Exception ignored) {
            }
            ensureEffectsHelper();
            if (liveEffectsHelper != null) {
                liveEffectsHelper.armForNewSession();
            }
            if (hostView != null && enableCamera) {
                hostView.startPreviewOnly();
            }
            ZEGOLiveStreamingManager.getInstance().startPublishingStream();
            applyMirrorStream(!mirrorDisable);
            if (liveEffectsHelper != null) {
                liveEffectsHelper.reapplySelected();
            }
            Log.e(TAG_ZEGO, "host publish pipeline started filter="
                    + (liveEffectsHelper != null && liveEffectsHelper.isPublishFilterEnabled()));
        } catch (Exception e) {
            Log.w(TAG, "startHostPublishPipeline: " + e.getMessage());
            hostPublishStarted.set(false);
        }
    }

    private void startStreamApi() {
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put(StreamConstants.TAG_TITLE, title);
        map.put(StreamConstants.TAG_NAME, streamName);
        map.put(StreamConstants.TAG_MODE, mode);
        map.put(StreamConstants.TAG_INVITE_LINK, inviteApiLink);
        map.put(Constants.TAG_TYPE, Constants.TAG_LIVE);
        map.put(StreamConstants.TAG_RECORDING, "" + true);

        Log.e(TAG, "startStream: " + new Gson().toJson(map));
        apiInterface.startStream(map).enqueue(new Callback<StartStreamResponse>() {
            @Override
            public void onResponse(@NonNull Call<StartStreamResponse> call,
                                   @NonNull Response<StartStreamResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && Constants.TAG_TRUE.equals(response.body().getStatus())) {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        showProgress(false);
                    }, 500); //stop progressbar
                    streamStarted = true;
                    Log.e(TAG, "startStream ok");
                    fetchStreamDetails();
                } else {
                    Log.e(TAG, "startStream rejected: " + new Gson().toJson(response.body()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<StartStreamResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "startStream failure", t);
            }
        });
    }

    private void showSendGiftsDialog() {
        PkLiveSendGiftsDialog.show(this, this::sendLiveGift, gift -> {
            if (giftAnimationHelper != null) {
                giftAnimationHelper.preloadGift(gift);
            }
        });
    }

    /** Emit {@code _sendGift} and play Chobi-style animation (mp4 / icon). */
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
        String receiver = "";
        if (txtHostName != null && txtHostName.getText() != null) {
            receiver = txtHostName.getText().toString().trim();
        }
        if (TextUtils.isEmpty(receiver)) {
            receiver = GetSet.getName();
        }
        appendGiftChatMessage(sender, receiver, gift);
        // Play first so Send feels instant; socket emit follows.
        if (giftAnimationHelper != null) {
            giftAnimationHelper.enqueueGift(gift);
        }
        initLiveChatSocket();
        if (chatSocketHelper != null) {
            // gift_to must be publisher id (host) for both host and viewer.
            String to = !TextUtils.isEmpty(publisherId) ? publisherId : GetSet.getUserId();
            chatSocketHelper.sendGift(gift, to, currentBattleId, oppHostStreamId);
        }
        int cost = Constants.TAG_TRUE.equals(GetSet.getPremiumMember())
                ? gift.getGiftGemsPrime()
                : gift.getGiftGems();
        updatePkBattleScoreAndBar(GetSet.getUserId(), cost);
        Long gems = GetSet.getGems();
        if (gems != null && gems >= cost) {
            long left = gems - cost;
            GetSet.setGems(left);
            SharedPref.putLong(SharedPref.GEMS, left);
        }
    }

    private void showSendBlastDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (sendBlastDialog != null && sendBlastDialog.isShowing()) {
            return;
        }

        sendBlastDialog = new Dialog(this);
        sendBlastDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        sendBlastDialog.setContentView(R.layout.dialog_pk_send_blast);
        sendBlastDialog.setCancelable(true);

        Window window = sendBlastDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setDimAmount(0.55f);
        }

        EditText edtMessage = sendBlastDialog.findViewById(R.id.edtSendBlastMessage);
        ImageView btnSend = sendBlastDialog.findViewById(R.id.btnSendBlast);
        View.OnClickListener sendClick = v -> {
            String message = edtMessage != null && edtMessage.getText() != null
                    ? edtMessage.getText().toString().trim()
                    : "";
            if (TextUtils.isEmpty(message)) {
                Toast.makeText(this, R.string.pk_send_blast_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            sendLiveComment(message);
            sendBlastDialog.dismiss();
        };
        if (btnSend != null) {
            btnSend.setOnClickListener(sendClick);
        }
        if (edtMessage != null) {
            edtMessage.setOnEditorActionListener((textView, actionId, event) -> {
                sendClick.onClick(textView);
                return true;
            });
        }
        sendBlastDialog.show();
    }

    private void showEditDescriptionDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (editDescriptionDialog != null && editDescriptionDialog.isShowing()) {
            return;
        }

        editDescriptionDialog = new Dialog(this);
        editDescriptionDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editDescriptionDialog.setContentView(R.layout.dialog_pk_edit_description);
        editDescriptionDialog.setCancelable(true);

        Window window = editDescriptionDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setDimAmount(0.55f);
        }

        EditText edtDescription = editDescriptionDialog.findViewById(R.id.edtStreamDescription);
        TextView btnSave = editDescriptionDialog.findViewById(R.id.btnSaveDescription);
        if (edtDescription != null && !TextUtils.isEmpty(streamDescription)) {
            edtDescription.setText(streamDescription);
            edtDescription.setSelection(streamDescription.length());
        }
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String text = edtDescription != null && edtDescription.getText() != null
                        ? edtDescription.getText().toString().trim()
                        : "";
                streamDescription = text;
                // API hook later — UI only for now
                Toast.makeText(this, R.string.pk_edit_description_saved, Toast.LENGTH_SHORT).show();
                editDescriptionDialog.dismiss();
            });
        }
        editDescriptionDialog.show();
    }

    private boolean hasConnectedGuests() {
        if (!currentGuests.isEmpty()) {
            return true;
        }
        if (multiLiveGridHelper != null && !multiLiveGridHelper.getConnectedCohostUserIds().isEmpty()) {
            return true;
        }
        List<ZEGOSDKUser> coHostList = ZEGOLiveStreamingManager.getInstance().getCoHostUserList();
        return coHostList != null && !coHostList.isEmpty();
    }

    private void removeAllConnectedGuests() {
        Set<String> uids = new LinkedHashSet<>();
        for (PkGuestUserModel g : currentGuests) {
            if (g != null && !TextUtils.isEmpty(g.getUserId())) {
                uids.add(g.getUserId());
            }
        }
        if (multiLiveGridHelper != null) {
            uids.addAll(multiLiveGridHelper.getConnectedCohostUserIds());
        }
        List<ZEGOSDKUser> coHostList = ZEGOLiveStreamingManager.getInstance().getCoHostUserList();
        if (coHostList != null) {
            for (ZEGOSDKUser user : coHostList) {
                if (user != null && !TextUtils.isEmpty(user.userID)) {
                    uids.add(user.userID);
                }
            }
        }
        for (String uid : uids) {
            removeMultiLiveCohost(uid);
        }
        if (multiLiveGridHelper != null) {
            multiLiveGridHelper.clearAndExit();
        }
        currentGuests.clear();
        if (pkGuestCurrentAdapter != null) {
            pkGuestCurrentAdapter.setItems(new ArrayList<>());
        }
        updatePkGuestsDialogState();
    }

    private void confirmEndLive() {
        if (leaving) {
            return;
        }
        if (endStreamDialog != null && endStreamDialog.isShowing()) {
            return;
        }

        endStreamDialog = new Dialog(this);
        endStreamDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        endStreamDialog.setContentView(R.layout.dialog_pk_end_stream);
        endStreamDialog.setCancelable(true);

        Window window = endStreamDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setDimAmount(0.55f);
        }

        ImageView btnCloseEndDialog = endStreamDialog.findViewById(R.id.btnCloseEndDialog);
        TextView txtEndTitle = endStreamDialog.findViewById(R.id.txtEndTitle);
        TextView txtEndMessage = endStreamDialog.findViewById(R.id.txtEndMessage);
        TextView btnPrimaryAction = endStreamDialog.findViewById(R.id.btnPrimaryAction);
        TextView btnSecondaryAction = endStreamDialog.findViewById(R.id.btnSecondaryAction);

        boolean hasGuests = hasConnectedGuests();

        if (hasGuests) {
            // Scenario A: Connected co-hosts present
            if (btnCloseEndDialog != null) {
                btnCloseEndDialog.setVisibility(View.VISIBLE);
                btnCloseEndDialog.setOnClickListener(v -> endStreamDialog.dismiss());
            }
            if (txtEndTitle != null) {
                txtEndTitle.setText(R.string.pk_end_stream_with_guests_title);
            }
            if (txtEndMessage != null) {
                txtEndMessage.setText(R.string.pk_end_stream_with_guests_message);
            }
            if (btnPrimaryAction != null) {
                btnPrimaryAction.setText(R.string.pk_end_stream_remove_all_guests);
                btnPrimaryAction.setBackgroundResource(R.drawable.bg_pk_gradient_btn);
                btnPrimaryAction.setOnClickListener(v -> {
                    endStreamDialog.dismiss();
                    removeAllConnectedGuests();
                });
            }
            if (btnSecondaryAction != null) {
                btnSecondaryAction.setText(R.string.pk_live_end_confirm);
                btnSecondaryAction.setBackgroundResource(R.drawable.bg_pk_end_stream_btn);
                btnSecondaryAction.setOnClickListener(v -> {
                    endStreamDialog.dismiss();
                    removeAllConnectedGuests();
                    endLiveAndFinish();
                });
            }
        } else {
            // Scenario B: No connected co-hosts present
            if (btnCloseEndDialog != null) {
                btnCloseEndDialog.setVisibility(View.GONE);
            }
            if (txtEndTitle != null) {
                txtEndTitle.setText(R.string.pk_live_end_title);
            }
            if (txtEndMessage != null) {
                txtEndMessage.setText(R.string.pk_live_end_message);
            }
            if (btnPrimaryAction != null) {
                btnPrimaryAction.setText(R.string.pk_live_end_confirm);
                btnPrimaryAction.setBackgroundResource(R.drawable.bg_pk_end_stream_btn);
                btnPrimaryAction.setOnClickListener(v -> {
                    endStreamDialog.dismiss();
                    endLiveAndFinish();
                });
            }
            if (btnSecondaryAction != null) {
                btnSecondaryAction.setText(R.string.pk_live_end_cancel);
                btnSecondaryAction.setBackgroundResource(R.drawable.bg_pk_end_stream_cancel);
                btnSecondaryAction.setOnClickListener(v -> endStreamDialog.dismiss());
            }
        }

        endStreamDialog.show();
    }

    private void endLiveAndFinish() {
        if (leaving) {
            return;
        }
        leaving = true;
        try {
            initLiveChatSocket();
            if (chatSocketHelper != null) {
                chatSocketHelper.sendLiveEnded();
            }
        } catch (Exception ignored) {
        }
        showProgress(true);
        stopPublishingLocal();
        stopStreamApiThenFinish();
    }

    private void stopPublishingLocal() {
        if (chatSocketHelper != null) {
            try {
                chatSocketHelper.sendCohostLeft();
                chatSocketHelper.sendCohostRemoved(GetSet.getUserId());
            } catch (Exception ignored) {
            }
        }
        // Tear down effects pipeline while engine still valid (so next live can re-arm cleanly).
        if (liveEffectsHelper != null) {
            try {
                liveEffectsHelper.release();
            } catch (Exception ignored) {
            }
            liveEffectsHelper = null;
        }
        if (multiLiveGridHelper != null) {
            try {
                multiLiveGridHelper.clearAndExit();
            } catch (Exception ignored) {
            }
        }
        try {
            if (hostView != null) {
                hostView.stopPublishAudioVideo();
                hostView.stopPreviewOnly();
            }
        } catch (Exception ignored) {
        }
        ZEGOLiveStreamingManager.getInstance().leave();
        ZEGOSDKManager.getInstance().logoutRoom(null);
    }

    private void stopStreamApiThenFinish() {
        if (!streamStarted || !NetworkReceiver.isConnected() || TextUtils.isEmpty(streamName)) {
            closeActivity();
            return;
        }
        if (stopInProgress) {
            return;
        }
        stopInProgress = true;
        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put(Constants.TAG_NAME, streamName);
        map.put(StreamConstants.TAG_DURATION, getLiveDurationParam());
        apiInterface.stopStream(map).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call,
                                   @NonNull Response<Map<String, String>> response) {
                // closeActivity();
                Intent intent = new Intent(PkLiveStreamingActivity.this, StreamEndedActivty.class);
                intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                intent.putExtra(StreamConstants.TAG_NAME, streamName);
                intent.putExtra(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
                intent.putExtra("duration", getLiveDurationParam());
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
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
        isInLiveHost = false;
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
        confirmEndLive();
    }

    @Override
    protected void onDestroy() {
        if (expressEventHandler != null) {
            try {
                ZEGOSDKManager.getInstance().expressService.removeEventHandler(expressEventHandler);
            } catch (Exception ignored) {
            }
            expressEventHandler = null;
        }
        if (chatSocketHelper != null) {
            chatSocketHelper.release();
            chatSocketHelper = null;
        }
        if (endStreamDialog != null && endStreamDialog.isShowing()) {
            endStreamDialog.dismiss();
        }
        if (sendBlastDialog != null && sendBlastDialog.isShowing()) {
            sendBlastDialog.dismiss();
        }
        if (editDescriptionDialog != null && editDescriptionDialog.isShowing()) {
            editDescriptionDialog.dismiss();
        }
        if (streamerSettingsDialog != null && streamerSettingsDialog.isShowing()) {
            streamerSettingsDialog.dismiss();
        }
        if (leaderboardDialog != null && leaderboardDialog.isShowing()) {
            leaderboardDialog.dismiss();
        }
        if (pkBattleDialog != null && pkBattleDialog.isShowing()) {
            pkBattleDialog.dismiss();
        }
        if (pkInstantBattleDialog != null && pkInstantBattleDialog.isShowing()) {
            pkInstantBattleDialog.dismiss();
        }
        if (pkGuestsDialog != null && pkGuestsDialog.isShowing()) {
            pkGuestsDialog.dismiss();
        }
        if (pkGuestOptionsDialog != null && pkGuestOptionsDialog.isShowing()) {
            pkGuestOptionsDialog.dismiss();
        }
        if (pkCohostProfileDialog != null && pkCohostProfileDialog.isShowing()) {
            pkCohostProfileDialog.dismiss();
        }
        if (liveEffectsHelper != null) {
            liveEffectsHelper.release();
            liveEffectsHelper = null;
        }
        if (giftAnimationHelper != null) {
            giftAnimationHelper.release();
            giftAnimationHelper = null;
        }
        if (!leaving) {
            try {
                stopPublishingLocal();
            } catch (Exception ignored) {
            }
            isInLiveHost = false;
            Constants.isInStream = false;
        }
        super.onDestroy();
    }
}
