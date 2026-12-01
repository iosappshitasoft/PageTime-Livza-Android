package com.app.pagetime.pagetime.antmedia;


import android.animation.Animator;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieDrawable;
import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.CustomLayoutManager;
import com.app.pagetime.external.avloading.AVLoadingIndicatorView;
import com.app.pagetime.external.avloading.BallBeatIndicator;
import com.app.pagetime.external.avloading.BallBeatIndicatorView;
import com.app.pagetime.external.hashtagview.HashtagView;
import com.app.pagetime.external.heartlayout.HeartLayout;
import com.app.pagetime.external.keyboard.HeightProvider;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.BaseFragmentActivity;
import com.app.pagetime.pagetime.CallControlsFragment;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.MutualListActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.pagetime.antmedia.player.RtmpDataSource;
import com.app.pagetime.pagetime.socket.SocketIO;
import com.app.pagetime.model.FollowRequest;
import com.app.pagetime.model.FollowResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.Gift;
import com.app.pagetime.model.Report;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.StreamConfigHelper;
import com.app.pagetime.zego.ZegoLiveManager;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.facebook.network.connectionclass.ConnectionClassManager;
import com.facebook.network.connectionclass.ConnectionQuality;
import com.github.nkzawa.emitter.Emitter;
import com.github.nkzawa.socketio.client.Socket;
import com.google.android.exoplayer2.ExoPlaybackException;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.source.BehindLiveWindowException;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter;
import com.google.android.exoplayer2.util.Util;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.DataChannel;
import org.webrtc.RendererCommon;
import org.webrtc.SurfaceViewRenderer;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import de.tavendo.autobahn.WebSocket;
import io.antmedia.webrtcandroidframework.IDataChannelObserver;
import io.antmedia.webrtcandroidframework.IWebRTCClient;
import io.antmedia.webrtcandroidframework.IWebRTCListener;
import io.antmedia.webrtcandroidframework.StreamInfo;
import io.antmedia.webrtcandroidframework.WebRTCClient;
import io.antmedia.webrtcandroidframework.apprtc.CallActivity;
import me.relex.circleindicator.CircleIndicator;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.MODIFY_AUDIO_SETTINGS;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.telephony.TelephonyManager.*;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

public class SubscribeActivity extends BaseFragmentActivity implements SocketIO.SocketEvents,
        GestureDetector.OnGestureListener, GestureDetector.OnDoubleTapListener, IWebRTCListener, IDataChannelObserver, ConnectionClassManager.ConnectionClassStateChangeListener,CallControlsFragment.OnCallEvents {
    final private static String TAG = SubscribeActivity.class.getSimpleName();

    @BindView(R.id.btnClose)
    ImageView btnClose;
    @BindView(R.id.btnInfo)
    ImageView btnInfo;
    @BindView(R.id.txtViewCount)
    AppCompatTextView txtViewCount;
    @BindView(R.id.rv_viewers)
    RecyclerView rvViewers;
    @BindView(R.id.viewersLay)
    LinearLayout viewersLay;
    @BindView(R.id.rv_comments)
    RecyclerView rvComments;
    @BindView(R.id.heartLay)
    HeartLayout heartLay;
    @BindView(R.id.commentsLay)
    RelativeLayout commentsLay;
    @BindView(R.id.btnGift)
    ImageView btnGift;
    @BindView(R.id.attachLay)
    LinearLayout attachLay;
    @BindView(R.id.edtMessage)
    EditText edtMessage;
    @BindView(R.id.btnSend)
    ImageView btnSend;
    @BindView(R.id.messageLay)
    RelativeLayout messageLay;
    @BindView(R.id.chatLay)
    RelativeLayout chatLay;
    @BindView(R.id.bottomLay)
    RelativeLayout bottomLay;
    @BindView(R.id.viewLay)
    RelativeLayout viewLay;
    @BindView(R.id.progress)
    AVLoadingIndicatorView loadingProgress;
    @BindView(R.id.loadingImage)
    ImageView loadingImage;
    @BindView(R.id.txtLiveCount)
    AppCompatTextView loadingViewCount;
    @BindView(R.id.txtLoadingTitle)
    AppCompatTextView txtLoadingTitle;
    @BindView(R.id.loadingUserImage)
    RoundedImageView loadingUserImage;
    @BindView(R.id.loadingUserName)
    AppCompatTextView loadingUserName;
    @BindView(R.id.loadingLay)
    FrameLayout loadingLay;
    @BindView(R.id.parentLay)
    CoordinatorLayout parentLay;
    @BindView(R.id.initializeLay)
    LinearLayout initializeLay;
    @BindView(R.id.avBallIndicator)
    BallBeatIndicatorView avBallIndicator;
    @BindView(R.id.contentLay)
    FrameLayout contentLay;

    AppCompatTextView bottomTxtLiveCount, txtBottomDuration;
    RelativeLayout bottomDurationLay;
    HorizontalScrollView hashTagsLay;
    AppCompatTextView bottomStreamTitle;
    RoundedImageView publisherImage;
    RoundedImageView publisherColorImage;
    AppCompatTextView txtPublisherName;
    public CallControlsFragment.OnCallEvents callEvents;
    //private LottieAnimationView stickerImageBig;
    LinearLayout btnFollow;
    RoundedImageView btnUnFollow;
    @BindView(R.id.liveCountLay)
    RelativeLayout liveCountLay;
    @BindView(R.id.liveTxtLay)
    FrameLayout liveTxtLay;
    @BindView(R.id.initialIndicator)
    AVLoadingIndicatorView initialIndicator;
    @BindView(R.id.stickerImageBig)
    LottieAnimationView stickerImageBig;
    private RelativeLayout bottomLiveCountLay;
    private FrameLayout bottomLiveTxtLay;
    LinearLayout bottomFirstLay, bottomDeleteLay, bottomReportLay, chatHideLay, bottomDetailsLay,
            bottomUserLay, bottomTopLay, bottomViewersLay, bottomGiftDetailsLay, bottomGiftsLay,
            bottomInternalShareLay, bottomExternalShareLay;
    AppCompatTextView bottomViewerCount, txtReport, bottomGiftCount;
    RecyclerView bottomRecyclerView, bottomGiftView;
    private BottomSheetDialog bottomDialog, bottomCommentsDialog, bottomGiftsDialog,
            giftDialog, bottomHashTagsDialog, reportDialog;
    private Button btnMoreHashTag;
    private HashtagView hashtagView, bottomHashTagView;
    private RecyclerView giftsView, stickersView, recyclerView, reportsView;
    private ViewPager viewPager;
    private CircleIndicator pagerIndicator;
    private Button btnGifts, btnStickers;
    private LinearLayout sendLay;
    private TextView txtAttachmentName, txtSend;
    Timer netWorktimer = new Timer();

    private ApiInterface apiInterface;
    private Animation slideIn;
    private Animation slideOut;
    private boolean isAnimated = false, isUnsubscribed = false, isKeyPadVisible = false, mPermissionsGranted = false;
    StickersAdapter stickersAdapter;
    GiftAdapter giftAdapter;
    private LinearLayoutManager stickerLayoutManager;
    private int giftPosition = 0, finalGiftPosition;
    private int ITEM_LIMIT = 8;
    List<String> tempSmileyList = new ArrayList<>();
    List<Gift> tempGiftList = new ArrayList<>();
    int displayHeight, displayWidth;
    private String from, streamName, streamImage;
    private boolean pendingSubscribeStream = false;
    private SocketIO socketIO;
    private Socket mSocket;
    private Intent intent;
    ArrayList<StreamDetails.LiveViewers> viewersList = new ArrayList<>();
    ArrayList<HashMap<String, String>> commentList = new ArrayList<HashMap<String, String>>();
    ArrayList<StreamDetails.Gifts> giftsList = new ArrayList<>();
    private int publisherColor;
    private ViewerListViewAdapter viewerListAdapter;
    private BottomListAdapter bottomListAdapter;
    private CommentsAdapter commentsAdapter;
    private CustomLayoutManager commentLayoutManager;
    private String userLikeColor, publisherId;
    private ReportAdapter reportAdapter;
    private String currentDuration = null;
    private GiftsAdapter giftsAdapter;
    private StreamDetails streamInfo;
    private StreamDetails streamData;
    private GestureDetector gestureScanner;
    AppUtils appUtils;
    private String[] mRequiredPermissions = new String[]{
            CAMERA,
            RECORD_AUDIO,
            MODIFY_AUDIO_SETTINGS
    };
    private static final int PERMISSIONS_REQUEST_CODE = 0x1;
    private ArrayList<String> hashTagList = new ArrayList<>();
    private boolean isUserJoined = false;
    public static final String PREFER_EXTENSION_DECODERS = "prefer_extension_decoders";

    private static DefaultBandwidthMeter BANDWIDTH_METER;
    private static String USER_AGENT;
    private boolean USE_BANDWIDTH_METER = false, needRetrySource;
    private static final CookieManager DEFAULT_COOKIE_MANAGER;
    private SimpleExoPlayer player;
    private DefaultTrackSelector trackSelector;
    private boolean shouldAutoPlay = true;
    private int resumeWindow;
    private long resumePosition;
    private RtmpDataSource.RtmpDataSourceFactory rtmpDataSourceFactory;
    private CountDownTimer publishTimer;
    private SubscribeActivity activity;

    /**
     * Mode can Publish, Play or P2P
     */
    private String webRTCMode = IWebRTCClient.MODE_PLAY;
    private WebRTCClient webRTCClient;
    private ZegoLiveManager zegoLiveManager;
    private TextureView zegoPlayView;

    private boolean enableDataChannel = true;
    private SurfaceViewRenderer cameraViewRenderer;
    private SurfaceViewRenderer pipViewRenderer;
    final int RECONNECTION_PERIOD_MLS = 2000;
    Handler reconnectionHandler = new Handler();
    Runnable reconnectionRunnable = new Runnable() {
        @Override
        public void run() {
            if (zegoLiveManager == null || !zegoLiveManager.isPlaying()) {
                attempt2Reconnect();
                reconnectionHandler.postDelayed(this, RECONNECTION_PERIOD_MLS);
            }
        }
    };


    static {
        DEFAULT_COOKIE_MANAGER = new CookieManager();
        DEFAULT_COOKIE_MANAGER.setCookiePolicy(CookiePolicy.ACCEPT_ORIGINAL_SERVER);
    }

    private Emitter.Listener onConnect = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (pendingSubscribeStream) {
                        subscribeStream();
                    }
                    getStreamInfo(streamName);
                }
            });
        }
    };

    private Emitter.Listener _msgReceived = new Emitter.Listener() {
        @Override
        public void call(final Object... args) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    JSONObject data = (JSONObject) args[0];
                    Log.e(TAG, "_msgReceived: " + data);
                    String type = data.optString(Constants.TAG_TYPE);
                    Log.d(TAG, "run: "+type);
                    switch (type) {
                        case StreamConstants.TAG_STREAM_JOINED:
                            if (data.optString(StreamConstants.TAG_STREAM_NAME).equals(streamName)) {
                                getStreamInfo(streamName);
                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                addComment(map);
                            }
                            break;
                        case Constants.TAG_TEXT: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
                            map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                            addComment(map);
                            break;
                        }
                        case Constants.TAG_SEND_STICKER:{
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        //Log.e("checkStick"," - "+GetSet.getUserId()+" "+data.get(Constants.TAG_PARTNER_ID)+" "+callFragment);
                                        // if (!data.get(Constants.TAG_PARTNER_ID).equals(GetSet.getUserId())) {
                                        final Animation myAnim = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anim_sticker_receive);
                                        displaySticker(data.getString(Constants.TAG_STICKER_ID), myAnim, true);
                                        HashMap<String, String> map = new HashMap<>();
                                        map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                        map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                        map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                        map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                                        map.put(Constants.TAG_TYPE, Constants.TAG_STICKER);
                                        addComment(map);

                                        /// }
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                        case StreamConstants.TAG_LIKED: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                            map.put(Constants.TAG_TYPE, Constants.TAG_MESSAGE);
                            try {
                                String userId = data.optString(Constants.TAG_USER_ID);
                                String likeColor = data.optString(StreamConstants.TAG_LIKE_COLOR);
                                heartLay.addHeart(Color.parseColor(likeColor));
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                            break;
                        }
                        case Constants.TAG_GIFT: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            map.put(StreamConstants.TAG_STREAM_NAME, streamName);
                            map.put(Constants.TAG_GIFT_TITLE, data.optString(Constants.TAG_GIFT_TITLE));
                            map.put(Constants.TAG_GIFT_ICON, data.optString(Constants.TAG_GIFT_ICON));
                            map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                            addComment(map);
                            getStreamInfo(streamName);
                            break;
                        }
                        /*case Constants.TAG_STICKER: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            //map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(Constants.TAG_MESSAGE, "Sent a sticker");
                            map.put(Constants.TAG_GIFT_TITLE,"sticker");
                            map.put(Constants.TAG_TYPE, Constants.TAG_SEND_STICKER);
                            map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                            addComment(map);
                            break;
                        }*/

                        case StreamConstants.TAG_DURATION:
                            currentDuration = data.optString(StreamConstants.TAG_TIME);
                            if (!isUserJoined) {
                                isUserJoined = true;
                                sendUserJoined();
                            }
                            break;
                    }
                }
            });
        }
    };

    private Emitter.Listener _giftStatus = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            JSONObject data = (JSONObject) args[0];
            Log.i(TAG, "_giftStatus: " + data);
            HashMap<String, String> map = new HashMap<>();
            String status = data.optString(Constants.TAG_STATUS);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (status.equals(Constants.TAG_TRUE)) {
                        GetSet.setGems(Long.valueOf(data.optString(Constants.TAG_TOTAL_GEMS)));
                        Gift gift = AdminData.giftList.get(finalGiftPosition);
                        map.put(Constants.TAG_GIFT_ID, gift.getGiftId());
                        map.put(Constants.TAG_USER_ID, GetSet.getUserId());
                        map.put(Constants.TAG_USER_NAME, GetSet.getName());
                        map.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                        map.put(Constants.TAG_GIFT_TITLE, gift.getGiftTitle());
                        map.put(Constants.TAG_GIFT_ICON, gift.getGiftIcon());
                        map.put(Constants.TAG_TYPE, Constants.TAG_GIFT);
                        map.put(StreamConstants.TAG_STREAM_NAME, streamName);
                        sendGiftMessage(map);
                        if (giftDialog != null && giftDialog.isShowing()) {
                            giftDialog.dismiss();
                        }
                        addComment(map);
                        getStreamInfo(streamName);
                    } else if (status.equals(Constants.TAG_FALSE)) {
                        App.makeToast(getString(R.string.not_enough_gems));
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                }
            });
        }
    };

    private Emitter.Listener _subscriberLeft = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    JSONObject data = (JSONObject) args[0];
                    Log.i(TAG, "_subscriberLeft: " + data);
                    getStreamInfo(data.optString(StreamConstants.TAG_STREAM_NAME));
                }
            });
        }
    };

    private Emitter.Listener _streamInfo = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            JSONObject data = (JSONObject) args[0];
            Log.i(TAG, "_streamInfo: " + data);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Gson gson = new Gson();
                    StreamDetails tempDetails = gson.fromJson("" + data, StreamDetails.class);
                    streamInfo = tempDetails;
                    txtViewCount.setText(tempDetails.getWatchCount() != null ? tempDetails.getWatchCount() : "");
                    publisherId = tempDetails.getPublisherId();
                    viewersList.clear();
                    viewersList.addAll(tempDetails.getLiveViewers());
                    viewerListAdapter.notifyDataSetChanged();
                    loadingViewCount.setText(tempDetails.getWatchCount() != null ? tempDetails.getWatchCount() : "");
                    giftsList.clear();
                    giftsList.addAll(tempDetails.getGiftList());
                    bottomGiftCount.setText("" + giftsList.size());
                    giftsAdapter.notifyDataSetChanged();
                    setBottomDialogUI(tempDetails);
                }
            });
        }
    };

    private Emitter.Listener _streamBlocked = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            JSONObject data = (JSONObject) args[0];
            Log.i(TAG, "_streamBlocked: " + data);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    App.makeToast(getString(R.string.broadcast_deactivated_by_admin));
                    unSubscribeStream();
                }
            });
        }
    };
    private void initView(ViewGroup rootView) {
        stickerImageBig = rootView.findViewById(R.id.stickerImageBig);
    }
    private SubscribeActivity context;
    private boolean isStarted = false;
    private boolean updateCount = false;

    private void setBottomDialogUI(StreamDetails details) {
        bottomListAdapter.notifyDataSetChanged();
        bottomStreamTitle.setText(details.getTitle());
        bottomViewerCount.setText(details.getWatchCount());
        bottomTxtLiveCount.setText(details.getWatchCount());
        txtPublisherName.setText(details.getPostedBy());
        Glide.with(getApplicationContext())
                .load(details.getPublisherImage())
                .error(R.drawable.avatar)
                .into(publisherImage);

        Glide.with(getApplicationContext())
                .load(details.getPublisherImage())
                .error(R.drawable.avatar)
                .into(loadingUserImage);
        publisherColorImage.setBackgroundColor(publisherColor);
        txtReport.setText(details.getReported().equals(Constants.TAG_FALSE) ? getString(R.string.report_broadcast) :
                getString(R.string.undo_report_broadcast));
        setFollowButton(details.getFollow().equals(Constants.TAG_TRUE));
    }

    private void addComment(HashMap<String, String> map) {
        commentList.add(map);
        commentsAdapter.notifyItemInserted(commentList.size() - 1);
        rvComments.scrollToPosition(commentList.size() - 1);
    }

    private void subscribeStream() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (mSocket != null && mSocket.connected()) {
                Logging.i(TAG, "subscribeStream: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SUBSCRIBE_STREAM, jsonObject);
                pendingSubscribeStream = false;
            } else {
                pendingSubscribeStream = true;
            }
        } catch (JSONException e) {
            Log.e(TAG, "subscribeStream: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendUserJoined() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_STREAM_JOINED);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration);
            if (mSocket.connected()) {
                Logging.i(TAG, "sendUserJoined: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            Log.e(TAG, "sendUserJoined: " + e.getMessage());
            e.printStackTrace();
        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                getStreamInfo(streamName);
            }
        }, 1000);
    }

    private void unSubscribeStream() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (mSocket != null && mSocket.connected() && !isUnsubscribed) {
                isUnsubscribed = true;
                Logging.i(TAG, "unSubscribeStream: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_UNSUBSCRIBE_STREAM, jsonObject);
            }
        } catch (JSONException e) {
            Logging.e(TAG, "unSubscribeStream: " + e.getMessage());
            e.printStackTrace();
        }
        if (webRTCClient != null) webRTCClient.stopStream();
        if (zegoLiveManager != null) {
            zegoLiveManager.stop();
            zegoLiveManager = null;
        }
        finish();
    }

    private void sendChat() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(Constants.TAG_MESSAGE, "" + edtMessage.getText());
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration);
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            HashMap<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_USER_NAME, GetSet.getName());
            map.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            map.put(StreamConstants.TAG_STREAM_NAME, streamName);
            map.put(Constants.TAG_MESSAGE, "" + edtMessage.getText());
            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
            addComment(map);
            edtMessage.getText().clear();
            if (mSocket.connected()) {
                Logging.i(TAG, "sendChat: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            Logging.e(TAG, "sendChat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendLike() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_LIKED);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_USER_NAME, GetSet.getName());
            jsonObject.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            jsonObject.put(StreamConstants.TAG_LIKE_COLOR, userLikeColor);
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration);
            heartLay.addHeart(Color.parseColor(userLikeColor));
            if (mSocket.connected()) {
                Logging.i(TAG, "sendLike: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            Logging.e(TAG, "sendChat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendGift(int giftPosition) {
        final Gift gift = AdminData.giftList.get(giftPosition);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(StreamConstants.TAG_GIFT_FROM, GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_GIFT_TO, publisherId);
            jsonObject.put(Constants.TAG_GIFT_ID, gift.getGiftId());
            jsonObject.put(Constants.TAG_GIFT_TITLE, gift.getGiftTitle());
            jsonObject.put(Constants.TAG_GIFT_ICON, gift.getGiftIcon());
            jsonObject.put(Constants.TAG_GEMS_EARNINGS, gift.getGiftGems());
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration);
            if (GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) {
                jsonObject.put(Constants.TAG_GEMS_COUNT, gift.getGiftGemsPrime());
            } else {
                jsonObject.put(Constants.TAG_GEMS_COUNT, gift.getGiftGems());
            }
            if (mSocket.connected()) {
                Logging.i(TAG, "sendGift: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_GIFT, jsonObject);
            }
        } catch (JSONException e) {
            Logging.e(TAG, "sendGift: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void sendSticker(String publisherId, String sticker) {
        try {
            JSONObject json = new JSONObject();
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_PARTNER_ID, publisherId);
            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_STICKER);
            json.put(Constants.TAG_STICKER_ID, sticker);
            Log.d(TAG, "sendSticker: "+sticker);
            json.put(Constants.TAG_MESSAGE, getResources().getString(R.string.send_stiker) );
            json.put(Constants.TAG_USER_NAME, GetSet.getName());
            json.put(StreamConstants.TAG_TIME, currentDuration);
            json.put(StreamConstants.TAG_STREAM_NAME, streamName);

            Log.d(TAG, "sendSticker: "+json.toString());
            Logging.i(TAG, "sendSticker: " + json);
            //mSocket.send(json.toString());

            mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, json);
        } catch (JSONException e) {
            Logging.e(TAG, "sendSticker: " + e.getMessage());
        }

    }

    private void sendGiftMessage(HashMap<String, String> map) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_TYPE, map.get(Constants.TAG_TYPE));
            jsonObject.put(Constants.TAG_USER_ID, map.get(Constants.TAG_USER_ID));
            jsonObject.put(Constants.TAG_USER_NAME, map.get(Constants.TAG_USER_NAME));
            jsonObject.put(Constants.TAG_USER_IMAGE, map.get(Constants.TAG_USER_IMAGE));
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, map.get(StreamConstants.TAG_STREAM_NAME));
            jsonObject.put(Constants.TAG_GIFT_ID, map.get(Constants.TAG_GIFT_ID));
            jsonObject.put(Constants.TAG_GIFT_TITLE, map.get(Constants.TAG_GIFT_TITLE));
            jsonObject.put(Constants.TAG_GIFT_ICON, map.get(Constants.TAG_GIFT_ICON));
            jsonObject.put(StreamConstants.TAG_TIME, currentDuration);
            if (mSocket.connected()) {
                Logging.i(TAG, "sendGiftMessage: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
            }
        } catch (JSONException e) {
            Logging.e(TAG, "sendGiftMessage: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void getStreamInfo(String streamName) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (mSocket.connected()) {
                Logging.i(TAG, "getStreamInfo: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_GET_STREAM_INFO, jsonObject);
            }
        } catch (JSONException e) {
            Logging.e(TAG, "getStreamInfo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
        setContentView(R.layout.activity_subscribe);
        ButterKnife.bind(this);
        cameraViewRenderer = findViewById(R.id.camera_view_renderer);
        pipViewRenderer = findViewById(R.id.pip_view_renderer);
        zegoPlayView = findViewById(R.id.zego_play_view);



        context = this;
        activity = this;
        callEvents = this;
        USER_AGENT = Util.getUserAgent(this, getString(R.string.app_name));
        BANDWIDTH_METER = new DefaultBandwidthMeter.Builder(this).build();
        if (CookieHandler.getDefault() != DEFAULT_COOKIE_MANAGER) {
            CookieHandler.setDefault(DEFAULT_COOKIE_MANAGER);
        }

        rtmpDataSourceFactory = new RtmpDataSource.RtmpDataSourceFactory();
        Constants.isInStream = true;
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.cancelAll();
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(this);
        slideIn = AnimationUtils.loadAnimation(this, R.anim.anim_slide_left_in);
        slideOut = AnimationUtils.loadAnimation(this, R.anim.anim_slide_right_out);
        intent = getIntent();
        Bundle bundle = intent.getExtras();
        streamData = (StreamDetails) bundle.getSerializable(StreamConstants.TAG_STREAM_DATA);
        from = intent.getStringExtra(Constants.TAG_FROM);
        AppUtils.normalizeStreamDetails(streamData);
        streamName = !TextUtils.isEmpty(streamData.getName())
                ? streamData.getName() : streamData.getStreamName();
        streamImage = streamData.getStreamThumbnail();
        intent.putExtra(CallActivity.EXTRA_CAPTURETOTEXTURE_ENABLED, true);
        intent.putExtra(CallActivity.EXTRA_VIDEO_FPS, 30);
        intent.putExtra(CallActivity.EXTRA_VIDEO_BITRATE, 1500);
        intent.putExtra(CallActivity.EXTRA_CAPTURETOTEXTURE_ENABLED, true);
        intent.putExtra(CallActivity.EXTRA_DATA_CHANNEL_ENABLED, enableDataChannel);

        if (LocaleManager.isRTL()) {
            viewLay.setBackground(getResources().getDrawable(R.drawable.rounded_curve_rtl_bg));
            liveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg_rtl));
            liveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg_rtl));
        } else {
            viewLay.setBackground(getResources().getDrawable(R.drawable.rounded_curve_bg));
            liveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg));
            liveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg));
        }
        setInitializingLay();
        checkUserIsActive();
        // If running on Android 6 (Marshmallow) and later, check to see if the necessary permissions
        // have been granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mPermissionsGranted = hasPermissions(this, mRequiredPermissions);
            if (!mPermissionsGranted)
                ActivityCompat.requestPermissions(this, mRequiredPermissions, PERMISSIONS_REQUEST_CODE);
        } else
            mPermissionsGranted = true;

        // return if the user hasn't granted the app the necessary permissions
        if (!mPermissionsGranted) return;

        initView();
        initSocket();
        initWebRTCClient(streamName);

        backgroundInNetWorkSpeed();


    }

    public void backgroundInNetWorkSpeed(){

        netWorktimer.schedule(new TimerTask() {
            @Override
            public void run() {
                // this code will be executed after 2 seconds
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        backgroundInNetWorkSpeed();
                        checkNetworkType();
                    }
                });

            }
        }, 10000);

    }


    private boolean isConnectedFast(Context context){
        NetworkInfo info = getNetworkInfo(context);
        return (info != null && info.isConnected() && isConnectionFast(info.getType(),info.getSubtype(), context));
    }

    private boolean isConnectionFast(int type, int subType, Context context){
        if(type == ConnectivityManager.TYPE_WIFI){
            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);

            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            int speedMbps = wifiInfo.getLinkSpeed();

            Log.e("NetSpeed","-"+speedMbps);
            switch(speedMbps){
                case NETWORK_TYPE_1xRTT:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 50-100 kbps
                case NETWORK_TYPE_CDMA:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 14-64 kbps
                case NETWORK_TYPE_EDGE:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 50-100 kbps
                case NETWORK_TYPE_EVDO_0:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return true; // ~ 400-1000 kbps
                case NETWORK_TYPE_EVDO_A:
                    //Toast.makeText(getApplicationContext(),"High Network connection",Toast.LENGTH_SHORT).show();
                    return true; // ~ 600-1400 kbps
                case NETWORK_TYPE_GPRS:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 100 kbps
                case NETWORK_TYPE_HSDPA:
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 2-14 Mbps
                case NETWORK_TYPE_HSPA:
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 700-1700 kbps
                case NETWORK_TYPE_HSUPA:
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 1-23 Mbps
                case NETWORK_TYPE_UMTS:
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 400-7000 kbps

                // Above API level 7, make sure to set android:targetSdkVersion to appropriate level to use these

                case NETWORK_TYPE_EHRPD: // API level 11
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 1-2 Mbps
                case NETWORK_TYPE_EVDO_B: // API level 9
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 5 Mbps
                case NETWORK_TYPE_HSPAP: // API level 13
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 10-20 Mbps
                case NETWORK_TYPE_IDEN: // API level 8
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return false; // ~25 kbps
                case NETWORK_TYPE_LTE: // API level 11
                    //Toast.makeText(getApplicationContext(),"High Network connection"+speedMbps,Toast.LENGTH_SHORT).show();
                    return true; // ~ 10+ Mbps
                // Unknown
                case NETWORK_TYPE_UNKNOWN:
                default:
                    return false;
            }
            //return true;
        } else if(type == ConnectivityManager.TYPE_MOBILE){

            switch(subType){
                case NETWORK_TYPE_1xRTT:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 50-100 kbps
                case NETWORK_TYPE_CDMA:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 14-64 kbps
                case NETWORK_TYPE_EDGE:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 50-100 kbps
                case NETWORK_TYPE_EVDO_0:
                    return true; // ~ 400-1000 kbps
                case NETWORK_TYPE_EVDO_A:
                    return true; // ~ 600-1400 kbps
                case NETWORK_TYPE_GPRS:
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~ 100 kbps
                case NETWORK_TYPE_HSDPA:
                    return true; // ~ 2-14 Mbps
                case NETWORK_TYPE_HSPA:
                    return true; // ~ 700-1700 kbps
                case NETWORK_TYPE_HSUPA:
                    return true; // ~ 1-23 Mbps
                case NETWORK_TYPE_UMTS:
                    return true; // ~ 400-7000 kbps

                // Above API level 7, make sure to set android:targetSdkVersion to appropriate level to use these

                case NETWORK_TYPE_EHRPD: // API level 11
                    return true; // ~ 1-2 Mbps
                case NETWORK_TYPE_EVDO_B: // API level 9
                    return true; // ~ 5 Mbps
                case NETWORK_TYPE_HSPAP: // API level 13
                    return true; // ~ 10-20 Mbps
                case NETWORK_TYPE_IDEN: // API level 8
                    Toast.makeText(getApplicationContext(),"Poor Network connection",Toast.LENGTH_SHORT).show();
                    return false; // ~25 kbps
                case NETWORK_TYPE_LTE: // API level 11
                    return true; // ~ 10+ Mbps
                // Unknown
                case NETWORK_TYPE_UNKNOWN:
                default:
                    return false;
            }
        } else {
            return false;
        }

    }



    private boolean connectionStatus;

    private void checkNetworkType(){

        connectionStatus = isConnectedFast(getApplicationContext());
        if(!connectionStatus){

            // connection is slow
            //   Toast.makeText(getApplicationContext(),"poorband",Toast.LENGTH_LONG).show();

        } else {
            // connection is fast


        }

    }

    private NetworkInfo getNetworkInfo(Context context){
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo();
    }


    private void initView() {
        gestureScanner = new GestureDetector(this, this);
        Random random = new Random();
        int i1 = random.nextInt(StreamConstants.LIKE_COLOR.length);
        publisherColor = Color.argb(60, random.nextInt(255), random.nextInt(255), random.nextInt(255));
        userLikeColor = StreamConstants.LIKE_COLOR[i1].trim();

        new HeightProvider(this).init().setHeightListener(new HeightProvider.HeightListener() {
            @Override
            public void onHeightChanged(int height) {
                if (height > 0) {
                    findViewById(R.id.bottomLay).setTranslationY(-height);
                } else {
                    findViewById(R.id.bottomLay).setTranslationY(0);
                }
            }
        });

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayHeight = displayMetrics.heightPixels;
        displayWidth = displayMetrics.widthPixels;

        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.ABOVE, R.id.viewersLay);
        params.height = (int) (displayHeight * 0.4);
        commentsLay.setLayoutParams(params);

        edtMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (!isAnimated) {
                    isAnimated = true;
                    slideOutAnim();
                } else if (charSequence.length() == 0) {
                    slideInAnim();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        View view = findViewById(R.id.parentLay);
        findViewById(R.id.parentLay).getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                int heightDiff = view.getRootView().getHeight() - view.getHeight();
                isKeyPadVisible = heightDiff > appUtils.dpToPx(getApplicationContext(), 200);
            }
        });

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        rvViewers.setLayoutManager(linearLayoutManager);
        viewerListAdapter = new ViewerListViewAdapter(this, viewersList);
        rvViewers.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        rvViewers.setAdapter(viewerListAdapter);
        rvViewers.setHasFixedSize(true);
        viewerListAdapter.notifyDataSetChanged();

        commentsAdapter = new CommentsAdapter(this, commentList);
        commentLayoutManager = new CustomLayoutManager(this);
        commentLayoutManager.setScrollEnabled(false);
        rvComments.setLayoutManager(commentLayoutManager);
        rvComments.setAdapter(commentsAdapter);
        commentsAdapter.notifyDataSetChanged();
        setContentLayTouchListener();

        initBottomDetailsDialog();
        initBottomViewersDialog();
        initBottomGiftDialog();
        initBottomHashTagDialog();
        getStreamDetails();
    }

    private void initSocket() {
        socketIO = new SocketIO(SubscribeActivity.this);
        mSocket = socketIO.getInstance();
        socketIO.setSocketEvents(SubscribeActivity.this);

        mSocket.on(Socket.EVENT_CONNECT, onConnect);
        mSocket.on(Constants.TAG_GIFT_STATUS, _giftStatus);
        mSocket.on(StreamConstants.TAG_MESSAGE_RECEIVED, _msgReceived);
        mSocket.on(StreamConstants.TAG_STREAM_INFO, _streamInfo);
        mSocket.on(StreamConstants.TAG_SUBSCRIBER_LEFT, _subscriberLeft);
        mSocket.on(StreamConstants.TAG_STREAM_BLOCKED, _streamBlocked);
        mSocket.connect();

    }

    private void initWebRTCClient(String streamName) {
        if (zegoLiveManager != null && zegoLiveManager.isPlaying()) {
            return;
        }
        if (TextUtils.isEmpty(streamName)) {
            Log.e(TAG, "initWebRTCClient: stream name is missing");
            App.makeToast(getString(R.string.something_went_wrong));
            finish();
            return;
        }
        if (!Constants.isZegoLiveEnabled()) {
            Log.e(TAG, "initWebRTCClient: ZEGOCLOUD credentials are missing");
            App.makeToast(getString(R.string.something_went_wrong));
            finish();
            return;
        }
        if (zegoPlayView == null) {
            zegoPlayView = findViewById(R.id.zego_play_view);
        }
        zegoLiveManager = ZegoLiveManager.getInstance();
        zegoLiveManager.startPlaying(getApplication(), zegoPlayView, streamName,
                new ZegoLiveManager.LiveCallback() {
                    @Override
                    public void onPublishStarted(String streamId) {
                    }

                    @Override
                    public void onPublishStopped(String streamId) {
                    }

                    @Override
                    public void onPlayStarted(String streamId) {
                        SubscribeActivity.this.onPlayStarted(streamId);
                    }

                    @Override
                    public void onPlayEnded(String streamId) {
                        SubscribeActivity.this.onPlayFinished(streamId);
                    }

                    @Override
                    public void onError(int errorCode, String message) {
                        Log.e(TAG, "ZEGOCLOUD play error " + errorCode + ": " + message);
                        if (!isStarted) {
                            showToastAlert(getString(R.string.something_went_wrong_try_again));
                        }
                    }
                });
    }

    @Override
    public void onPlayStarted(String streamId) {
        Log.w(getClass().getSimpleName(), "onPlayStarted");
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                setBuffering(GONE);
                loadingLay.setVisibility(GONE);
                initialIndicator.hide();
                initializeLay.setVisibility(GONE);
                isStarted = true;
                subscribeStream();
                updateWatchCount(streamData.getStreamId());
            }
        });
    }

    @Override
    public void onPublishStarted(String streamId) {

    }

    @Override
    public void onDisconnected(String streamId) {
        Log.e(TAG, "onDisconnected: " + streamId);
    }

    @Override
    public void onPublishFinished(String streamId) {

    }

    @Override
    public void onPlayFinished(String streamId) {
        unSubscribeStream();
        showToastAlert(getString(R.string.stream_end_description));
    }

    @Override
    public void noStreamExistsToPlay(String streamId) {
        Log.w(getClass().getSimpleName(), "noStreamExistsToPlay");
        unSubscribeStream();
        showToastAlert(getString(R.string.stream_end_description));
    }

    @Override
    public void streamIdInUse(String streamId) {
        Log.w(getClass().getSimpleName(), "streamIdInUse");
    }

    @Override
    public void onIceConnected(String streamId) {
        // remove scheduled reconnection attempts
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (reconnectionHandler.hasCallbacks(reconnectionRunnable)) {
                reconnectionHandler.removeCallbacks(reconnectionRunnable, null);
            }
        } else {
            reconnectionHandler.removeCallbacks(reconnectionRunnable, null);
        }
    }

    @Override
    public void onIceDisconnected(String streamId) {

    }

    @Override
    public void onPeerConnectionClosed(String streamId) {
        showToastAlert(getString(R.string.stream_end_description));
        unSubscribeStream();
    }

    @Override
    public void onTrackList(String[] tracks) {

    }

    @Override
    public void onBitrateMeasurement(String streamId, int targetBitrate, int videoBitrate, int audioBitrate) {

    }

    @Override
    public void onStreamInfoList(String streamId, ArrayList<StreamInfo> streamInfoList) {

    }

    @Override
    public void onError(String description, String streamId) {
        Log.e(TAG, "onError: " + description);
    }

    @Override
    public void onSignalChannelClosed(WebSocket.WebSocketConnectionObserver.WebSocketCloseNotification code, String streamId) {

    }

    @Override
    public void onBufferedAmountChange(long previousAmount, String dataChannelLabel) {

    }

    @Override
    public void onStateChange(DataChannel.State state, String dataChannelLabel) {

    }

    @Override
    public void onMessage(DataChannel.Buffer buffer, String dataChannelLabel) {

    }

    @Override
    public void onMessageSent(DataChannel.Buffer buffer, boolean successful) {

    }

    private void attempt2Reconnect() {
        Log.w(getClass().getSimpleName(), "Attempt2Reconnect called");
        if (zegoLiveManager != null && zegoLiveManager.isPlaying()) {
            return;
        }
        if (!TextUtils.isEmpty(streamName)) {
            initWebRTCClient(streamName);
        }
    }

    private void showToastAlert(String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                App.makeToast(message);
            }
        });
    }

    private static boolean isBehindLiveWindow(ExoPlaybackException e) {
        if (e.type != ExoPlaybackException.TYPE_SOURCE) {
            return false;
        }
        Throwable cause = e.getSourceException();
        while (cause != null) {
            if (cause instanceof BehindLiveWindowException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private void updateWatchCount(String streamId) {
        HashMap<String, String> requestMap = new HashMap<>();
        requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
        requestMap.put(StreamConstants.TAG_STREAM_ID, streamId);

        Log.e("requestMap","-"+requestMap+" auth "+GetSet.getAuthToken());
        Call<HashMap<String, String>> call = apiInterface.updateWatchCount(requestMap);
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                HashMap<String, String> Response = response.body();
                if (response.isSuccessful()) {
                    Log.e("responseok","Success");
                    updateCount = true;
                }
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

            }
        });
    }

    private void setInitializingLay() {
        loadingLay.setVisibility(VISIBLE);
        Glide.with(this)
                .load(Constants.IMAGE_URL + streamData.getStreamThumbnail())
                .placeholder(R.drawable.avatar)
                .error(R.drawable.avatar)
                .into(loadingImage);

        Glide.with(this)
                .load(Constants.IMAGE_URL + streamData.getPublisherImage())
                .error(R.drawable.avatar)
                .placeholder(R.drawable.avatar)
                .into(loadingUserImage);
        setBuffering(GONE);
        txtLoadingTitle.setText(streamData.getTitle());
        loadingUserName.setText(streamData.getPostedBy());
        initialIndicator.setIndicator(new BallBeatIndicator());
        initialIndicator.show();
        initializeLay.setVisibility(VISIBLE);
    }

    private void slideInAnim() {
        isAnimated = false;
        TranslateAnimation animate = new TranslateAnimation(
                0,
                -50,
                0,
                0);
        animate.setDuration(200);
        animate.setFillAfter(false);
        animate.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                btnSend.setVisibility(GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        btnSend.startAnimation(animate);
    }

    private void slideOutAnim() {
        btnSend.setVisibility(VISIBLE);
        if (LocaleManager.isRTL()) {
            btnSend.setRotation(180);
            TranslateAnimation animate = new TranslateAnimation(
                    -50,
                    0,
                    0,
                    0);
            animate.setDuration(500);
            animate.setFillAfter(true);
            btnSend.startAnimation(animate);
        } else {
            btnSend.setRotation(0);
            btnSend.setVisibility(VISIBLE);
            TranslateAnimation animate = new TranslateAnimation(
                    -50,
                    0,
                    0,
                    0);
            animate.setDuration(500);
            animate.setFillAfter(true);
            btnSend.startAnimation(animate);

        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        if (!isConnected) {
            if (isStarted) {
                unSubscribeStream();
                showToastAlert(getString(R.string.stream_end_description));
            } else {
                showToastAlert(getString(R.string.no_internet_connection));
            }
            finish();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[], int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case PERMISSIONS_REQUEST_CODE: {
                mPermissionsGranted = true;
                // Check the result of each permission granted
                for (int grantResult : grantResults) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        mPermissionsGranted = false;
                        break;
                    }
                }
                if (mPermissionsGranted) {
                    initView();
                    initSocket();
                    initWebRTCClient(streamName);
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (shouldShowRequestPermissionRationale(CAMERA) &&
                                shouldShowRequestPermissionRationale(RECORD_AUDIO) &&
                                shouldShowRequestPermissionRationale(MODIFY_AUDIO_SETTINGS)) {
                            requestPermissions(permissions, PERMISSIONS_REQUEST_CODE);
                        } else {
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.parse("package:" + getApplication().getPackageName()));
                            intent.addCategory(Intent.CATEGORY_DEFAULT);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            App.makeToast(getString(R.string.camera_microphone_permission_error));
                            finish();
                        }
                    }
                }
                break;
            }
        }
    }

    /**
     * Android Activity class methods
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (socketIO != null)
            socketIO.setSocketEvents(SubscribeActivity.this);
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onStop() {
        unSubscribeStream();
        if (socketIO != null)
            socketIO.setSocketEvents(null);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(netWorktimer!=null){
            netWorktimer.cancel();
            netWorktimer=null;
        }
        unSubscribeStream();
        if (mSocket != null && mSocket.connected()) {
            mSocket.disconnect();
            mSocket.off(Socket.EVENT_CONNECT, onConnect);
            mSocket.off(StreamConstants.TAG_MESSAGE_RECEIVED, _msgReceived);
            mSocket.off(Constants.TAG_GIFT_STATUS, _giftStatus);
            mSocket.off(StreamConstants.TAG_STREAM_INFO, _streamInfo);
            mSocket.off(StreamConstants.TAG_SUBSCRIBER_LEFT, _subscriberLeft);
            mSocket.off(StreamConstants.TAG_STREAM_BLOCKED, _streamBlocked);
        }
        Constants.isInStream = false;
    }

    private void setBuffering(int visibility) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (visibility == VISIBLE) {
                    if (loadingLay.getVisibility() != VISIBLE) {
                        avBallIndicator.setVisibility(visibility);
                        contentLay.setOnTouchListener(null);
                        btnGift.setEnabled(false);
                        edtMessage.setEnabled(false);
                    }
                } else {
                    avBallIndicator.setVisibility(visibility);
                    setContentLayTouchListener();
                }
            }
        });
    }

    private void setContentLayTouchListener() {
        contentLay.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureScanner.onTouchEvent(event);
            }
        });
        btnGift.setEnabled(true);
        edtMessage.setEnabled(true);
    }

    @OnClick({R.id.btnGift, R.id.btnSend, R.id.btnClose, R.id.btnInfo, R.id.viewLay})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnClose:
                closeConfirmDialog(getString(R.string.really_want_exit));
                break;
            case R.id.btnGift:

                openGiftDialog(Constants.TYPE_STICKERS);
                break;
            case R.id.btnSend:
                if (TextUtils.isEmpty(edtMessage.getText())) {
                    App.makeToast(getString(R.string.enter_comments));
                } else {
                    sendChat();
                }
                break;
            case R.id.btnInfo:
                if (bottomDialog != null && !bottomDialog.isShowing())
                    bottomDialog.show();
                break;
            case R.id.viewLay:
                if (bottomCommentsDialog != null && !bottomCommentsDialog.isShowing())
                    bottomCommentsDialog.show();
                break;
        }
    }

    private void initBottomDetailsDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_details, null);
        bottomDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomDialog.setContentView(bottomSheet);

        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
        bottomFirstLay = bottomSheet.findViewById(R.id.bottomFirstLay);
        bottomDeleteLay = bottomSheet.findViewById(R.id.bottomDeleteLay);
        bottomTxtLiveCount = bottomSheet.findViewById(R.id.txtLiveCount);
        bottomLiveTxtLay = bottomSheet.findViewById(R.id.liveTxtLay);
        bottomLiveCountLay = bottomSheet.findViewById(R.id.liveCountLay);
        bottomStreamTitle = bottomSheet.findViewById(R.id.bottomStreamTitle);
        hashTagsLay = bottomSheet.findViewById(R.id.hashTagsLay);
        hashtagView = bottomSheet.findViewById(R.id.hashtagView);
        btnMoreHashTag = bottomSheet.findViewById(R.id.btnMoreHashTag);
        bottomUserLay = bottomSheet.findViewById(R.id.bottomUserLay);
        publisherImage = bottomSheet.findViewById(R.id.publisherImage);
        publisherColorImage = bottomSheet.findViewById(R.id.publisherColorImage);
        txtPublisherName = bottomSheet.findViewById(R.id.txtPublisherName);
        btnFollow = bottomSheet.findViewById(R.id.btnFollow);
        btnUnFollow = bottomSheet.findViewById(R.id.btnUnFollow);
        bottomDetailsLay = bottomSheet.findViewById(R.id.bottomDetailsLay);
        chatHideLay = bottomSheet.findViewById(R.id.chatHideLay);
        bottomReportLay = bottomSheet.findViewById(R.id.bottomReportLay);
        txtReport = bottomSheet.findViewById(R.id.txtReport);
        bottomGiftDetailsLay = bottomSheet.findViewById(R.id.bottomGiftDetailsLay);
        bottomInternalShareLay = bottomSheet.findViewById(R.id.bottomInternalShareLay);
        bottomExternalShareLay = bottomSheet.findViewById(R.id.bottomExternalShareLay);

        if (LocaleManager.isRTL()) {
            bottomLiveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg_rtl));
            bottomLiveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg_rtl));
        } else {
            bottomLiveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg));
            bottomLiveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg));
        }

        bottomStreamTitle.setText(streamData.getTitle());
        bottomReportLay.setVisibility(VISIBLE);
        bottomUserLay.setVisibility(VISIBLE);
        bottomDeleteLay.setVisibility(GONE);
        chatHideLay.setVisibility(VISIBLE);

        bottomDetailsLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                if (bottomCommentsDialog != null && !bottomCommentsDialog.isShowing()) {
                    bottomCommentsDialog.show();
                }
            }
        });

        appUtils.setHashTagItemPadding(hashtagView);
        hashtagView.setEllipsize(HashtagView.ELLIPSIZE_END);
        hashtagView.setRowCount(1);
        btnMoreHashTag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (bottomHashTagsDialog != null && !bottomHashTagsDialog.isShowing()) {
                    bottomHashTagsDialog.show();
                }
            }
        });

        bottomReportLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                if (streamInfo == null) {
                    openReportDialog();
                } else if (streamInfo.getReported().equals(Constants.TAG_FALSE)) {
                    openReportDialog();
                } else {
                    sendReport("", false);
                }
            }
        });

        btnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String blockStatus = DBHelper.getInstance(SubscribeActivity.this).getBlockStatus(GetSet.getUserId() + publisherId);
                if (blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_follow_description));
                } else {
                    followUnfollowUser(publisherId, true);
                }
            }
        });

        btnUnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                followUnfollowUser(publisherId, false);
            }
        });

        chatHideLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                if (bottomLay.getVisibility() == VISIBLE)
                    slideDownAnim();
            }
        });

        bottomDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        bottomDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        bottomGiftDetailsLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                if (bottomGiftsDialog != null && !bottomGiftsDialog.isShowing()) {
                    bottomGiftsDialog.show();
                }
            }
        });

        bottomInternalShareLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(bottomInternalShareLay);
                Task<ShortDynamicLink> shortLinkTask = appUtils.getStreamShareLink(streamData.playBackUrl);
                shortLinkTask.addOnCompleteListener(SubscribeActivity.this, new OnCompleteListener<ShortDynamicLink>() {
                    @Override
                    public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                        if (task.isSuccessful()) {
                            App.preventMultipleClick(bottomInternalShareLay);
                            Intent intent = new Intent(SubscribeActivity.this, MutualListActivity.class);
                            intent.putExtra(Constants.TAG_TEXT, streamData.getInviteLink());
                            intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                            intent.putExtra(Constants.TAG_TITLE, streamData.getTitle());
                            intent.putExtra(Constants.TAG_USER_NAME, streamData.getPublisherName());
                            intent.putExtra(Constants.TAG_USER_IMAGE, streamData.getPublisherImage());
                            intent.putExtra(Constants.TAG_FROM, Constants.TAG_SHARE);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            startActivityForResult(intent, Constants.MUTUAL_REQUEST_CODE);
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
        });

        bottomExternalShareLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(bottomExternalShareLay);
                Log.i(TAG, "onClick: " + streamData.getInviteLink());
//                String msg = GetSet.getName() + " " + getString(R.string.stream_share_description) + " " + streamData.getInviteLink();
                String msg = streamData.getInviteLink();
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.join) + " " + getString(R.string.app_name));
                intent.putExtra(Intent.EXTRA_TEXT, msg);
                startActivity(Intent.createChooser(intent, getString(R.string.share_link)));
            }
        });
    }

    private void followUnfollowUser(String publisherId, boolean follow) {
        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(publisherId);
            followRequest.setFollowerId(GetSet.getUserId());
            if (follow) {
                followRequest.setType(Constants.TAG_FOLLOW_USER);
            } else {
                followRequest.setType(Constants.TAG_UNFOLLOW_USER);
            }
            Call<FollowResponse> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<FollowResponse>() {
                @Override
                public void onResponse(Call<FollowResponse> call, Response<FollowResponse> response) {
                    FollowResponse followResponse = response.body();
                    if (followResponse.getStatus().equals(Constants.TAG_TRUE)) {
                        if (followRequest.getType().equals(Constants.TAG_FOLLOW_USER)) {
//                            App.makeToast(getString(R.string.followed_successfully));
                            setFollowButton(true);
                        } else {
                            setFollowButton(false);
                        }
                    }
                }

                @Override
                public void onFailure(Call<FollowResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    private void setFollowButton(boolean status) {
        if (status) {
            btnUnFollow.setVisibility(VISIBLE);
            btnFollow.setVisibility(GONE);
        } else {
            btnUnFollow.setVisibility(GONE);
            btnFollow.setVisibility(VISIBLE);
        }
    }

    private void initBottomViewersDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_viewers, null);
        bottomCommentsDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomCommentsDialog.setContentView(bottomSheet);

        bottomViewersLay = bottomSheet.findViewById(R.id.bottomViewersLay);
        bottomViewerCount = bottomSheet.findViewById(R.id.bottomViewerCount);
        bottomRecyclerView = bottomSheet.findViewById(R.id.bottomRecyclerView);
        bottomTopLay = bottomSheet.findViewById(R.id.bottomTopLay);
        txtBottomDuration = bottomSheet.findViewById(R.id.txtBottomDuration);
        bottomDurationLay = bottomSheet.findViewById(R.id.bottomDurationLay);

        bottomDurationLay.setVisibility(GONE);

        bottomListAdapter = new BottomListAdapter(this, viewersList);
        bottomRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bottomRecyclerView.setAdapter(bottomListAdapter);
        bottomRecyclerView.setHasFixedSize(true);
        bottomListAdapter.notifyDataSetChanged();

        bottomCommentsDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        bottomCommentsDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });
    }

    private void initBottomGiftDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_gifts, null);
        bottomGiftsDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomGiftsDialog.setContentView(bottomSheet);

        bottomGiftsLay = bottomSheet.findViewById(R.id.bottomGiftsLay);
        bottomGiftCount = bottomSheet.findViewById(R.id.bottomGiftCount);
        bottomGiftView = bottomSheet.findViewById(R.id.bottomGiftView);

        giftsAdapter = new GiftsAdapter(this, giftsList);
        bottomGiftView.setLayoutManager(new LinearLayoutManager(this));
        bottomGiftView.setAdapter(giftsAdapter);
        bottomGiftView.setHasFixedSize(true);
        giftsAdapter.notifyDataSetChanged();

        bottomGiftsDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        bottomGiftsDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });
    }

    private void initBottomHashTagDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_hashtags, null);
        bottomHashTagsDialog = new BottomSheetDialog(this, R.style.Bottom_HashTagDialog); // Style here
        bottomHashTagsDialog.setContentView(bottomSheet);

        bottomHashTagView = bottomSheet.findViewById(R.id.bottomHashTagView);
        appUtils.setHashTagItemPadding(bottomHashTagView);

        bottomHashTagsDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        bottomHashTagsDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });
    }

    private void setHashTagUI(List<String> hashTags) {
        if (hashTags.size() > 0) {
            hashTagsLay.setVisibility(VISIBLE);
            if (hashTags.size() >= 2) {
                btnMoreHashTag.setVisibility(GONE);
                List<String> temp = new ArrayList<>();
                temp.add(hashTags.get(0));
                temp.add(hashTags.get(1));
                if (hashTags.size() > 2) {
                    btnMoreHashTag.setVisibility(VISIBLE);
                }

                hashtagView.setData(temp, new HashtagView.DataTransform<String>() {
                    @Override
                    public CharSequence prepare(String item) {
                        return getString(R.string.hash_symbol) + item;
                    }
                });
            } else {
                hashtagView.setData(hashTags, new HashtagView.DataTransform<String>() {
                    @Override
                    public CharSequence prepare(String item) {
                        return getString(R.string.hash_symbol) + item;
                    }
                });
                btnMoreHashTag.setVisibility(GONE);
            }
            bottomHashTagView.setData(hashTags, new HashtagView.DataTransform<String>() {
                @Override
                public CharSequence prepare(String item) {
                    return getString(R.string.hash_symbol) + item;
                }
            });
        } else {
            hashTagsLay.setVisibility(GONE);
        }
    }

    private void openReportDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.bottom_sheet_report, null);
        reportDialog = new BottomSheetDialog(SubscribeActivity.this, R.style.Bottom_StreamDialog); // Style here
        reportDialog.setContentView(bottomSheet);
        ((View) bottomSheet.getParent()).setBackgroundColor(ContextCompat.getColor(this, R.color.colorBlack));
        bottomSheet.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
        WindowManager.LayoutParams params = reportDialog.getWindow().getAttributes();
        params.x = 0;
        reportDialog.getWindow().setAttributes(params);
        bottomSheet.requestLayout();
        reportsView = bottomSheet.findViewById(R.id.reportView);

        reportDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        reportDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });
        loadReports();
    }

    private void loadReports() {
        reportAdapter = new ReportAdapter(this, AdminData.reportList);
        reportsView.setLayoutManager(new LinearLayoutManager(this));
        reportsView.setAdapter(reportAdapter);
        reportAdapter.notifyDataSetChanged();
        reportDialog.show();
    }

    private void checkUserIsActive() {
        Call<HashMap<String, String>> call = apiInterface.isActive(GetSet.getUserId());
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                HashMap<String, String> Response = response.body();
                if (response.isSuccessful()) {
                    if (Response.get(Constants.TAG_STATUS).equals(Constants.TAG_FALSE)) {
                        App.makeToast(getString(R.string.account_deactivated_by_admin));
                        GetSet.reset();
                        SharedPref.clearAll();
                        DBHelper.getInstance(SubscribeActivity.this).clearDB();
                        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

            }
        });
    }

    public void getStreamDetails() {
        if (NetworkReceiver.isConnected()) {
            Call<StreamDetails> call3 = apiInterface.getStreamDetails(GetSet.getUserId(), streamName);
            call3.enqueue(new Callback<StreamDetails>() {
                @Override
                public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                    if (response.isSuccessful()) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            streamData = response.body();
                            hashTagList = streamData.getHashTags();
                            if (bottomHashTagView != null && hashtagView != null) {
                                setHashTagUI(hashTagList);
                            }
                            if (!streamData.getType().equals(Constants.TAG_LIVE)) {
                                finish();
                            } else {
                                publishTimer = new CountDownTimer(20000, 1000) {
                                    @Override
                                    public void onTick(long l) {

                                    }

                                    @Override
                                    public void onFinish() {
                                        if (!isStarted) {
                                            showToastAlert(getString(R.string.something_went_wrong_try_again));
                                            finish();
                                        }
                                    }
                                }.start();
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<StreamDetails> call, Throwable t) {
                    call.cancel();
                    Log.e(TAG, "onFailure: " + t.getMessage());
                }
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.MUTUAL_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                if (bottomDialog != null && bottomDialog.isShowing()) {
                    bottomDialog.dismiss();
                }
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (bottomDialog != null && bottomDialog.isShowing()) {
            if (bottomViewersLay.getVisibility() == VISIBLE) {
                bottomViewersLay.setVisibility(GONE);
                bottomFirstLay.setVisibility(VISIBLE);
            } else {
                bottomDialog.dismiss();
            }
        } else {
            closeConfirmDialog(getString(R.string.really_want_exit));
        }
    }

    private void closeConfirmDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(SubscribeActivity.this);
        builder.setMessage(message);
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                unSubscribeStream();
                showToastAlert(getString(R.string.stream_end_description));
                dialog.cancel();
            }
        });
        builder.setNegativeButton(getString(R.string.no), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }

    @Override
    public boolean onDown(MotionEvent motionEvent) {
        return true;
    }

    @Override
    public void onShowPress(MotionEvent motionEvent) {

    }

    @Override
    public boolean onSingleTapUp(MotionEvent motionEvent) {
        return false;
    }

    @Override
    public boolean onScroll(MotionEvent motionEvent, MotionEvent motionEvent1, float v, float v1) {
        return false;
    }

    @Override
    public void onLongPress(MotionEvent motionEvent) {

    }

    @Override
    public boolean onFling(MotionEvent e1, MotionEvent e2, float v, float v1) {
        // TODO Auto-generated method stub
        float sensitivity = 50;
        // Get swipe delta value in x axis.
        float deltaX = e1.getX() - e2.getX();

        // Get swipe delta value in y axis.
        float deltaY = e1.getY() - e2.getY();
        // Get absolute value.
        float deltaXAbs = Math.abs(deltaX);
        float deltaYAbs = Math.abs(deltaY);
        // Minimal x and y axis swipe distance.
        int MIN_SWIPE_DISTANCE_X = 100;
        int MIN_SWIPE_DISTANCE_Y = 100;

        // Maximal x and y axis swipe distance.
        int MAX_SWIPE_DISTANCE_X = 1000;
        int MAX_SWIPE_DISTANCE_Y = 1000;

        Log.i(TAG, "onFling: ");
        if ((deltaYAbs >= MIN_SWIPE_DISTANCE_Y) && (deltaYAbs <= MAX_SWIPE_DISTANCE_Y)) {
            if (deltaY > 0) {
                if (bottomLay.getVisibility() != VISIBLE)
                    slideUpAnim();
            } else {
                if (bottomLay.getVisibility() == VISIBLE)
                    slideDownAnim();
            }
        }

        return true;
    }

    @Override
    public boolean onSingleTapConfirmed(MotionEvent motionEvent) {
        if (isKeyPadVisible) {
            appUtils.hideKeyboard(SubscribeActivity.this);
        } else {
            sendLike();
        }
        return false;
    }

    @Override
    public boolean onDoubleTap(MotionEvent motionEvent) {
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN && bottomLay.getVisibility() == VISIBLE) {
            sendLike();
        }
        return false;
    }

    @Override
    public boolean onDoubleTapEvent(MotionEvent motionEvent) {
        return false;
    }

    private void slideUpAnim() {
        bottomLay.setVisibility(VISIBLE);
        TranslateAnimation animate = new TranslateAnimation(
                0,
                0,
                bottomLay.getHeight(),
                0);
        animate.setDuration(500);
        animate.setFillAfter(true);
        bottomLay.startAnimation(animate);
    }

    private void slideDownAnim() {
        TranslateAnimation animate = new TranslateAnimation(
                0,
                0,
                0,
                bottomLay.getHeight());
        animate.setDuration(500);
        animate.setFillAfter(false);
        animate.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                bottomLay.setVisibility(GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        bottomLay.startAnimation(animate);
    }

    @Override
    public void onBandwidthStateChange(ConnectionQuality bandwidthState) {
        // Toast.makeText(getApplicationContext(),bandwidthState.toString(),Toast.LENGTH_LONG).show();
    }

    @Override
    public void onCallHangUp() {

    }

    @Override
    public void onCameraSwitch() {

    }

    @Override
    public boolean onToggleMic(boolean isMute) {
        return false;
    }

    @Override
    public void onStickerSend(String sticker) {
        if (activity != null) {
            //activity.sendSticker(sticker, publisherId);
            Log.d(TAG, "onStickerSend: "+sticker+"_"+publisherId);
            final Animation myAnim = AnimationUtils.loadAnimation(this, R.anim.anim_sticker_send);
            displaySticker(sticker, myAnim, false);
        }
    }

    @Override
    public void onGiftSend(Gift gift) {

    }

    @Override
    public void onReportSend(String report) {

    }

    @Override
    public void onBlurClicked(boolean isBlured) {

    }
    public void displaySticker(String sticker, Animation myAnim, boolean showDialog) {

        if (stickerImageBig.isAnimating()) {
            stickerImageBig.pauseAnimation();
        }
        stickerImageBig.setVisibility(View.VISIBLE);

        stickerImageBig.startAnimation(myAnim);
        stickerImageBig.setAnimation(sticker + ".json");
        stickerImageBig.setImageAssetsFolder(AppUtils.SMILEY_PATH + sticker);
        stickerImageBig.setRepeatCount(1);
        stickerImageBig.playAnimation();
        stickerImageBig.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animator) {

            }

            @Override
            public void onAnimationEnd(Animator animator) {
                AppUtils.startAlphaAnimation(stickerImageBig, View.GONE);
            }

            @Override
            public void onAnimationCancel(Animator animator) {

            }

            @Override
            public void onAnimationRepeat(Animator animator) {

            }
        });
    }

    public class GiftsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        ArrayList<StreamDetails.Gifts> giftsList = new ArrayList<>();
        Context context;
        Random rnd;

        public GiftsAdapter(Context context, ArrayList<StreamDetails.Gifts> giftsList) {
            this.giftsList = giftsList;
            this.context = context;
            rnd = new Random();
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_gifts_received, parent, false);
            return new GiftViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, final int position) {
            if (viewHolder instanceof GiftViewHolder) {
                final GiftViewHolder holder = (GiftViewHolder) viewHolder;
                StreamDetails.Gifts gift = giftsList.get(position);
                Glide.with(context)
                        .load(Constants.IMAGE_URL + gift.getGiftIcon())
                        .error(R.drawable.gift)
                        .placeholder(R.drawable.gift)
                        .into(holder.giftImage);

                Glide.with(context)
                        .load(Constants.IMAGE_URL + gift.getUserImage())
                        .error(R.drawable.avatar)
                        .placeholder(R.drawable.avatar)
                        .into(holder.userImage);
                int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
                holder.colorImage.setBackgroundColor(color);
                String userName = "@" + gift.getUserName() + " " + getString(R.string.sent) + "\n";
                String giftTitle = "\"" + gift.getGiftTitle() + "\"";
                String strGift = " " + getString(R.string.gift);
                Spannable spannable = new SpannableString(userName + giftTitle + strGift);
                spannable.setSpan(new ForegroundColorSpan(Color.YELLOW), userName.length(), (userName + giftTitle).length() - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                holder.txtGiftName.setText(spannable, TextView.BufferType.SPANNABLE);
            }
        }

        @Override
        public int getItemCount() {
            return giftsList.size();
        }

        public class GiftViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.colorImage)
            RoundedImageView colorImage;
            @BindView(R.id.profileLay)
            FrameLayout profileLay;
            @BindView(R.id.txtGiftName)
            AppCompatTextView txtGiftName;
            @BindView(R.id.giftImage)
            ImageView giftImage;
            @BindView(R.id.itemLay)
            ConstraintLayout itemLay;

            public GiftViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }
    }

    public class ReportAdapter extends RecyclerView.Adapter {
        private final Context context;
        private List<Report> reportList = new ArrayList<>();
        private RecyclerView.ViewHolder viewHolder;

        public ReportAdapter(Context context, List<Report> reportList) {
            this.context = context;
            this.reportList = reportList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.item_report, parent, false);
            viewHolder = new MyViewHolder(itemView);

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            ((MyViewHolder) holder).txtReport.setText(reportList.get(position).getTitle());
        }

        @Override
        public int getItemCount() {
            return reportList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtReport)
            TextView txtReport;
            @BindView(R.id.itemReportLay)
            LinearLayout itemReportLay;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            @OnClick(R.id.itemReportLay)
            public void onViewClicked() {
                App.preventMultipleClick(itemReportLay);
                reportDialog.dismiss();
                if (bottomDialog != null && !bottomDialog.isShowing()) {
                    bottomDialog.dismiss();
                }
                sendReport(reportList.get(getAdapterPosition()).getTitle(), true);
            }
        }
    }


    private void sendReport(String title, boolean report) {
        HashMap<String, String> map = new HashMap<>();
        map.put(Constants.TAG_USER_ID, GetSet.getUserId());
        map.put(Constants.TAG_NAME, streamName);
        if (report) {
            map.put(Constants.TAG_REPORT, title);
        }

        Call<Map<String, String>> call = apiInterface.reportStream(map);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Map<String, String> reportResponse = response.body();
                    if (reportResponse.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                        if (report) {
                            App.makeToast(getString(R.string.reported_successfully));
                            if (streamInfo != null) {
                                streamInfo.setReported(Constants.TAG_TRUE);
                            }
                            txtReport.setText(getString(R.string.undo_report_broadcast));
                        } else {
                            App.makeToast(getString(R.string.undo_report_successfully));
                            if (streamInfo != null) {
                                streamInfo.setReported(Constants.TAG_FALSE);
                            }
                            txtReport.setText(getString(R.string.report_broadcast));
                        }
                        if (bottomDialog != null && bottomDialog.isShowing()) {
                            bottomDialog.dismiss();
                        }
                    } else
                        App.makeToast(getString(R.string.something_went_wrong));
                } else {
                    App.makeToast(getString(R.string.something_went_wrong));
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
                App.makeToast(getString(R.string.something_went_wrong));
            }
        });
    }

    public class ViewerListViewAdapter extends RecyclerView.Adapter<ViewerListViewAdapter.MyViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewersList;
        Context context;
        Random rnd;

        public ViewerListViewAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewersList) {
            this.viewersList = viewersList;
            this.context = context;
            rnd = new Random();
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_viewers, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final StreamDetails.LiveViewers viewer = viewersList.get(position);
            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            Log.d(TAG, "onBindViewHolder: " + Constants.IMAGE_URL + viewer.getUserImage());
            Glide.with(context).load(Constants.IMAGE_URL + viewer.getUserImage())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.drawable.avatar)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(holder.userImage);
            holder.colorImage.setBackgroundColor(color);

            holder.itemLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                }
            });
        }

        @Override
        public int getItemCount() {
            return viewersList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            ImageView userImage;
            @BindView(R.id.colorImage)
            ImageView colorImage;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }
    }

    public class BottomListAdapter extends RecyclerView.Adapter<BottomListAdapter.MyViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewerList;
        Context context;
        Random rnd;

        public BottomListAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewerList) {
            this.viewerList = viewerList;
            this.context = context;
            rnd = new Random();
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_viewer, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final StreamDetails.LiveViewers viewer = viewerList.get(position);

            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            Log.d(TAG, "onBindViewHolder: " + viewer.getUserImage());
            Glide.with(context).load(Constants.IMAGE_URL + viewer.getUserImage())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.drawable.avatar)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(holder.userImage);
            holder.colorImage.setBackgroundColor(color);
            holder.txtUserName.setText(viewer.getUserName());
            holder.mainLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                }
            });
        }

        @Override
        public int getItemCount() {
            return viewerList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.colorImage)
            RoundedImageView colorImage;
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.mainLay)
            RelativeLayout mainLay;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }
    }

    public class CommentsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public final int VIEW_TYPE_JOIN = 0;
        public final int VIEW_TYPE_TEXT = 1;
        public final int VIEW_TYPE_GIFT = 2;
        ArrayList<HashMap<String, String>> commentList;
        Context context;

        public CommentsAdapter(Context context, ArrayList<HashMap<String, String>> commentList) {
            this.commentList = commentList;
            this.context = context;
        }

        @Override
        public int getItemCount() {
            return commentList.size();
        }

        @Override
        public int getItemViewType(int position) {
            if (commentList.get(position) != null) {
                String type = "" + commentList.get(position).get(Constants.TAG_TYPE);
                switch (type) {
                    case Constants.TAG_TEXT:
                        return VIEW_TYPE_TEXT;
                    case StreamConstants.TAG_STREAM_JOINED:
                        return VIEW_TYPE_JOIN;
                    case Constants.TAG_GIFT:
                        return VIEW_TYPE_GIFT;
                }
            }
            return VIEW_TYPE_TEXT;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_JOIN) {
                View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_join, parent, false);
                return new JoiningViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_TEXT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false);
                return new MyViewHolder(view);
            } else if (viewType == VIEW_TYPE_GIFT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_live_gift, parent, false);
                return new GiftViewHolder(view);
            }
            return null;
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, int position) {

            if (viewHolder instanceof MyViewHolder) {
                final MyViewHolder holder = (MyViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE));
                holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME));
                new CountDownTimer(5000, 1000) { //(timer_duration, timer_interval)
                    @Override
                    public void onTick(long millisUntilFinished) {
                        holder.itemLay.setVisibility(VISIBLE);
                        //runs every second (1000 ms)
                    }

                    @Override
                    public void onFinish() {
                        //Do your operations when timer is finised
                        setFadeAnimation(holder.itemLay, holder.getAdapterPosition());
                        holder.itemLay.setVisibility(GONE);

                    }
                }.start();

            } else if (viewHolder instanceof JoiningViewHolder) {
                final JoiningViewHolder joinViewHolder = (JoiningViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);

                joinViewHolder.txtJoined.setText("@" + map.get(Constants.TAG_USER_NAME) + " Joined");
                new CountDownTimer(5000, 1000) { //(timer_duration, timer_interval)
                    @Override
                    public void onTick(long millisUntilFinished) {
                        joinViewHolder.itemLay.setVisibility(VISIBLE);
                        //runs every second (1000 ms)
                    }

                    @Override
                    public void onFinish() {
                        //Do your operations when timer is finised
                        setFadeAnimation(joinViewHolder.itemLay, joinViewHolder.getAdapterPosition());
                        joinViewHolder.itemLay.setVisibility(GONE);

                    }
                }.start();
            } else if (viewHolder instanceof GiftViewHolder) {
                final GiftViewHolder holder = (GiftViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                Glide.with(context)
                        .load(Constants.IMAGE_URL + map.get(Constants.TAG_GIFT_ICON))
                        .error(R.drawable.gift)
                        .placeholder(R.drawable.gift)
                        .into(holder.giftImage);
                if (LocaleManager.isRTL()) {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, 20));
                } else {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, -20));
                }

                String userName = "@" + map.get(Constants.TAG_USER_NAME) + " " + getString(R.string.sent) + "\n";
                String giftTitle = "\"" + map.get(Constants.TAG_GIFT_TITLE) + "\"";
                String gift = " " + getString(R.string.gift);
                Spannable spannable = new SpannableString(userName + giftTitle + gift);
                spannable.setSpan(new ForegroundColorSpan(Color.YELLOW), userName.length(), (userName + giftTitle).length() - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                holder.txtGiftName.setText(spannable, TextView.BufferType.SPANNABLE);

                new CountDownTimer(5000, 1000) { //(timer_duration, timer_interval)
                    @Override
                    public void onTick(long millisUntilFinished) {
                        holder.giftLay.setVisibility(VISIBLE);
                        //runs every second (1000 ms)
                    }

                    @Override
                    public void onFinish() {
                        //Do your operations when timer is finised
                        setFadeAnimation(holder.giftLay, holder.getAdapterPosition());
                        holder.giftLay.setVisibility(GONE);

                    }
                }.start();
            }
        }

        public class JoiningViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtJoined)
            TextView txtJoined;
            @BindView(R.id.itemLay)
            FrameLayout itemLay;

            public JoiningViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }

        public class GiftViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtGiftName)
            TextView txtGiftName;
            @BindView(R.id.giftImage)
            ImageView giftImage;
            @BindView(R.id.giftLay)
            RelativeLayout giftLay;

            public GiftViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }
        }
    }


    private void setFadeAnimation(final View view, final int position) {
        /*sets animation from complete opaque state(1.0f) to complete transparent state(0.0f)*/
        AlphaAnimation anim = new AlphaAnimation(1.0f, 0.0f);
        anim.setDuration(StreamConstants.FADE_DURATION);
        view.startAnimation(anim);
    }

    public class StickersAdapter extends RecyclerView.Adapter {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;
        private List<String> stickersList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public StickersAdapter(Context context, List<String> smileyList) {
            this.context = context;
            this.stickersList = smileyList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_stickers, parent, false);
                viewHolder = new MyViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                ((MyViewHolder) holder).stickerImage.setAnimation(stickersList.get(position) + ".json");
                ((MyViewHolder) holder).stickerImage.setImageAssetsFolder(appUtils.SMILEY_PATH + stickersList.get(position));
                ((MyViewHolder) holder).stickerImage.setRepeatCount(LottieDrawable.INFINITE);
                ((MyViewHolder) holder).stickerImage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismissGiftDialog();
                        Log.d(TAG, "onViewClicked: "+callEvents);
                        if (callEvents != null) {
                            callEvents.onStickerSend(tempSmileyList.get(position));
                        }
                        sendSticker(publisherId,tempSmileyList.get(position));
                    }
                });
                ((MyViewHolder) holder).stickerImage.addAnimatorListener(new Animator.AnimatorListener() {
                    @Override
                    public void onAnimationStart(Animator animation) {
                        Log.d(TAG, "onAnimationStart: "+stickersAdapter);
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {

                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {

                    }

                    @Override
                    public void onAnimationRepeat(Animator animation) {

                    }
                });
            } else if (holder instanceof FooterViewHolder) {
                FooterViewHolder footerHolder = (FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = stickersList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.stickerImage)
            LottieAnimationView stickerImage;


            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }


            @OnClick(R.id.itemLay)
            public void onViewClicked() {
                App.preventMultipleClick(itemView);
//                onStickerSend(tempSmileyList.get(getAdapterPosition()));
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {

            @BindView(R.id.progressBar)
            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                ButterKnife.bind(this, parent);
            }
        }
    }

    private void openGiftDialog(String type) {
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_stickers, null);
        giftDialog = new BottomSheetDialog(this, R.style.Bottom_StickerDialog); // Style here
        giftDialog.setContentView(sheetView);
        giftDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {

            }
        });

        viewPager = sheetView.findViewById(R.id.viewPager);
        giftsView = sheetView.findViewById(R.id.giftsView);
        stickersView = sheetView.findViewById(R.id.stickersView);
        btnGifts = sheetView.findViewById(R.id.btnGifts);
        btnStickers = sheetView.findViewById(R.id.btnStickers);
        sendLay = sheetView.findViewById(R.id.sendLay);
        txtAttachmentName = sheetView.findViewById(R.id.txtAttachmentName);
        txtSend = sheetView.findViewById(R.id.txtSend);
        txtSend.setTextColor(ContextCompat.getColor(getApplicationContext(), R.color.colorPrimary));
        pagerIndicator = sheetView.findViewById(R.id.pagerIndicator);
        btnStickers.setVisibility(VISIBLE);

        btnStickers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setViewPager(Constants.TYPE_STICKERS);

                btnGifts.setTextColor(getResources().getColor(R.color.colorSecondaryText));
                btnStickers.setTextColor(getResources().getColor(R.color.color1));
                sendLay.setVisibility(GONE);
                stickersView.animate();
                giftsView.setVisibility(View.INVISIBLE);
                stickersView.setVisibility(VISIBLE);
                Log.d(TAG, "onClick: "+type);
                //sendSticker("","");

//                pagerIndicator.attachToRecyclerView(stickersView);
            }
        });
        setViewPager(type);


        btnGifts.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setViewPager(Constants.TYPE_GIFTS);
                Log.d(TAG, "onClick: "+type);
                btnGifts.setTextColor(getResources().getColor(R.color.color1));
                btnStickers.setTextColor(getResources().getColor(R.color.colorSecondaryText));
                sendLay.setVisibility(GONE);
                giftsView.setVisibility(VISIBLE);
                stickersView.setVisibility(View.INVISIBLE);
            }
        });
        setViewPager(type);
        giftDialog.show();
    }

    private void setViewPager(String type) {
        int count;
        if (type.equals(Constants.TYPE_STICKERS)) {
            if (appUtils.smileyList.size() <= ITEM_LIMIT) {
                count = 1;
            } else {
                count = appUtils.smileyList.size() % ITEM_LIMIT == 0 ? appUtils.smileyList.size() / ITEM_LIMIT : (appUtils.smileyList.size() / ITEM_LIMIT) + 1;
            }
        } else {
            if (AdminData.giftList.size() <= ITEM_LIMIT) {
                count = 1;
            } else {
                count = AdminData.giftList.size() % ITEM_LIMIT == 0 ? AdminData.giftList.size() / ITEM_LIMIT : (AdminData.giftList.size() / ITEM_LIMIT) + 1;
            }
        }

        ViewPagerAdapter pagerAdapter = new ViewPagerAdapter(this, count, type);
        viewPager.setAdapter(pagerAdapter);
        pagerIndicator.setViewPager(viewPager);
        viewPager.setCurrentItem(0);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                loadItems(type);
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
    }

    public class ViewPagerAdapter extends PagerAdapter {
        private final Context context;
        private int count = 0;
        private String type = "";

        public ViewPagerAdapter(Context context, int count, String type) {
            this.context = context;
            this.type = type;
            this.count = count;
        }

        @NonNull
        @Override
        public Object instantiateItem(@NonNull ViewGroup container, int position) {
            View itemView = LayoutInflater.from(context)
                    .inflate(R.layout.layout_stickers, container, false);
            recyclerView = itemView.findViewById(R.id.recyclerView);
            loadItems(type);
            container.addView(itemView, 0);
            return itemView;
        }

        @Override
        public int getCount() {
            return count;
        }

        @Override
        public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
            return view == object;
        }

        @Override
        public void destroyItem(@NonNull ViewGroup view, int position, @NonNull Object object) {
            view.removeView((View) object);
        }
    }

    private void loadItems(String type) {
        /*Set Array list by 8*/
        int start = viewPager.getCurrentItem() * ITEM_LIMIT;
        int end = start + (ITEM_LIMIT - 1);
        /* Set last index */
        if (type.equals(Constants.TYPE_STICKERS)) {
            if (end > appUtils.smileyList.size()) {
                end = appUtils.smileyList.size() - 1;
            } else if (appUtils.smileyList.size() <= end) {
                end = appUtils.smileyList.size() - 1;
            }
            loadStickers(start, end);
        } else if (type.equals(Constants.TYPE_GIFTS)) {
            if (end > AdminData.giftList.size()) {
                end = AdminData.giftList.size() - 1;
            } else if (AdminData.giftList.size() <= end) {
                end = AdminData.giftList.size() - 1;
            }
            loadGifts(start, end);
        }
    }

    private void loadStickers(int start, int end) {
        tempSmileyList = new ArrayList<>();

        for (int i = start; i <= end; i++) {
            tempSmileyList.add(appUtils.smileyList.get(i));
            Log.d(TAG, "loadStickers: "+tempSmileyList);
        }
        stickersAdapter = new StickersAdapter(this, tempSmileyList);
        stickerLayoutManager = new GridLayoutManager(this, 2, GridLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(stickerLayoutManager);
        recyclerView.setAdapter(stickersAdapter);
        stickersAdapter.notifyDataSetChanged();

    }






    private void loadGifts(int start, int end) {
        tempGiftList = new ArrayList<>();
        /*tempGiftList used only for display, For send AdminData.giftList used*/
        for (int i = start; i <= end; i++) {
            tempGiftList.add(AdminData.giftList.get(i));
        }
        Log.d(TAG, "loadGifts: "+tempGiftList.size());
        giftAdapter = new GiftAdapter(this, tempGiftList);
        stickerLayoutManager = new GridLayoutManager(this, 2, GridLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(stickerLayoutManager);
        recyclerView.setAdapter(giftAdapter);
        giftAdapter.notifyDataSetChanged();


        txtSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*Fetch selected position from AdminData.giftList*/
                int position = (viewPager.getCurrentItem() * ITEM_LIMIT) + giftPosition;
                sendLay.setVisibility(GONE);
                txtAttachmentName.setText("");
                finalGiftPosition = position;
                sendGift(finalGiftPosition);
                //sendSticker("","");

            }
        });

    }

    public void dismissGiftDialog() {
        if (giftDialog != null && giftDialog.isShowing()) {
            giftDialog.cancel();
        }
    }

    public class GiftAdapter extends RecyclerView.Adapter {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;
        private List<Gift> giftList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;

        public GiftAdapter(Context context, List<Gift> giftList) {
            this.context = context;
            this.giftList = giftList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_gifts, parent, false);
                viewHolder = new MyViewHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                final Gift gift = giftList.get(position);
                ((MyViewHolder) holder).progressBar.setVisibility(VISIBLE);
                ((MyViewHolder) holder).giftImage.setVisibility(View.INVISIBLE);
                Glide.with(context)
                        .load(Constants.GIFT_IMAGE_URL + gift.getGiftIcon())
                        .apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.ALL))
                        .listener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                ((MyViewHolder) holder).progressBar.setVisibility(GONE);
                                ((MyViewHolder) holder).giftImage.setImageDrawable(context.getDrawable(R.drawable.gift));
                                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                                ((MyViewHolder) holder).progressBar.setVisibility(GONE);
                                ((MyViewHolder) holder).giftImage.setImageDrawable(resource);
                                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);
                                return false;
                            }
                        }).apply(new RequestOptions().error(R.drawable.gift))
                        .into(((MyViewHolder) holder).giftImage);
                ((MyViewHolder) holder).txtGiftPrice.setText((GetSet.getPremiumMember().equals(Constants.TAG_TRUE)) ? "" + gift.getGiftGemsPrime() : "" + gift.getGiftGems());
            } else if (holder instanceof FooterViewHolder) {
                FooterViewHolder footerHolder = (FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = giftList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.giftImage)
            ImageView giftImage;
            @BindView(R.id.txtGiftPrice)
            TextView txtGiftPrice;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;
            @BindView(R.id.progressBar)
            ProgressBar progressBar;

            public MyViewHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
                ViewGroup.LayoutParams params = itemLay.getLayoutParams();
                // Changes the height and width to the specified *pixels*
                params.width = displayWidth / 4;
                itemLay.setLayoutParams(params);
            }


            @OnClick(R.id.itemLay)
            public void onViewClicked() {
                if ((GetSet.getPremiumMember().equals(Constants.TAG_TRUE) &&
                        GetSet.getGems() >= giftList.get(getAdapterPosition()).getGiftGemsPrime()) ||
                        (!GetSet.getPremiumMember().equals(Constants.TAG_TRUE) &&
                                GetSet.getGems() >= giftList.get(getAdapterPosition()).getGiftGems())) {
                    giftPosition = getAdapterPosition();
                    sendLay.setVisibility(VISIBLE);
                    txtSend.setVisibility(VISIBLE);
                    txtAttachmentName.setText(giftList.get(getAdapterPosition()).getGiftTitle());
                } else {
                    App.makeToast(getString(R.string.not_enough_gems));
                }
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {

            @BindView(R.id.progressBar)
            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                ButterKnife.bind(this, parent);
            }
        }
    }

    //    Utility method to check the status of a permissions request for an array of permission identifiers
    private static boolean hasPermissions(Context context, String[] permissions) {
        for (String permission : permissions)
            if (context.checkCallingOrSelfPermission(permission) != PackageManager.PERMISSION_GRANTED)
                return false;

        return true;
    }
}
