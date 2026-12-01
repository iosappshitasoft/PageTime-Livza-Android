package com.app.pagetime.pagetime.antmedia;


import android.animation.Animator;
import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.app.pagetime.R;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.CustomLayoutManager;
import com.app.pagetime.external.avloading.BallBeatIndicatorView;
import com.app.pagetime.external.hashtagview.HashtagView;
import com.app.pagetime.external.heartlayout.HeartLayout;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.StorageUtils;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.BaseFragmentActivity;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.MutualListActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.pagetime.profile.MyProfileActivity;
import com.app.pagetime.pagetime.profile.OthersProfileActivity;
import com.app.pagetime.model.FollowRequest;
import com.app.pagetime.model.FollowResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.Report;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.danikula.videocache.CacheListener;
import com.danikula.videocache.HttpProxyCacheServer;
//import com.giphy.sdk.core.network.api.Constants;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.DefaultLoadControl;
import com.google.android.exoplayer2.ExoPlaybackException;
import com.google.android.exoplayer2.PlaybackPreparer;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory;
import com.google.android.exoplayer2.mediacodec.MediaCodecRenderer;
import com.google.android.exoplayer2.mediacodec.MediaCodecUtil;
import com.google.android.exoplayer2.source.BehindLiveWindowException;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.source.dash.DashMediaSource;
import com.google.android.exoplayer2.source.dash.DefaultDashChunkSource;
import com.google.android.exoplayer2.source.hls.DefaultHlsDataSourceFactory;
import com.google.android.exoplayer2.source.hls.HlsDataSourceFactory;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.source.smoothstreaming.DefaultSsChunkSource;
import com.google.android.exoplayer2.source.smoothstreaming.SsMediaSource;
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.TrackSelection;
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout;
import com.google.android.exoplayer2.ui.PlayerControlView;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter;
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSourceFactory;
import com.google.android.exoplayer2.upstream.HttpDataSource;
import com.google.android.exoplayer2.util.Util;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import java.io.File;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import jp.wasabeef.glide.transformations.BlurTransformation;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.telephony.TelephonyManager.NETWORK_TYPE_1xRTT;
import static android.telephony.TelephonyManager.NETWORK_TYPE_CDMA;
import static android.telephony.TelephonyManager.NETWORK_TYPE_EDGE;
import static android.telephony.TelephonyManager.NETWORK_TYPE_EHRPD;
import static android.telephony.TelephonyManager.NETWORK_TYPE_EVDO_0;
import static android.telephony.TelephonyManager.NETWORK_TYPE_EVDO_A;
import static android.telephony.TelephonyManager.NETWORK_TYPE_EVDO_B;
import static android.telephony.TelephonyManager.NETWORK_TYPE_GPRS;
import static android.telephony.TelephonyManager.NETWORK_TYPE_HSDPA;
import static android.telephony.TelephonyManager.NETWORK_TYPE_HSPA;
import static android.telephony.TelephonyManager.NETWORK_TYPE_HSPAP;
import static android.telephony.TelephonyManager.NETWORK_TYPE_HSUPA;
import static android.telephony.TelephonyManager.NETWORK_TYPE_IDEN;
import static android.telephony.TelephonyManager.NETWORK_TYPE_LTE;
import static android.telephony.TelephonyManager.NETWORK_TYPE_UMTS;
import static android.telephony.TelephonyManager.NETWORK_TYPE_UNKNOWN;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import org.webrtc.Logging;

public class PlayerActivity extends BaseFragmentActivity implements PlayerControlView.VisibilityListener, PlaybackPreparer, CacheListener {
    final private static String TAG = PlayerActivity.class.getSimpleName();
    @BindView(R.id.playerView)
    PlayerView playerView;
    @BindView(R.id.txtTime)
    AppCompatTextView txtTime;
    @BindView(R.id.loadingTitle)
    AppCompatTextView loadingTitle;
    @BindView(R.id.loadingPublisherName)
    AppCompatTextView loadingPublisherName;
    @BindView(R.id.loadingImage)
    ImageView loadingImage;
    @BindView(R.id.loadingPublisherColor)
    ImageView loadingPublisherColor;
    @BindView(R.id.loadingPublisherImage)
    ImageView loadingPublisherImage;
    @BindView(R.id.stickerImageBig)
    LottieAnimationView stickerImageBig;
    @BindView(R.id.loadingLay)
    RelativeLayout loadingLay;
    @BindView(R.id.btnComments)
    ImageView btnComments;
    @BindView(R.id.btnDetail)
    ImageView btnDetail;
    @BindView(R.id.btnClose)
    ImageView btnClose;
    @BindView(R.id.btnRefresh)
    ImageView btnRefresh;
    @BindView(R.id.btnPlay)
    CheckBox btnPlay;
    @BindView(R.id.playLay)
    RelativeLayout playLay;
    @BindView(R.id.avBallIndicator)
    BallBeatIndicatorView avBallIndicator;
    @BindView(R.id.rv_comments)
    RecyclerView rvComments;
    @BindView(R.id.heartLay)
    HeartLayout heartLay;
    AppCompatTextView txtLiveCount, txtBottomDuration;
    @BindView(R.id.parentLay)
    FrameLayout parentLay;
    private RelativeLayout liveCountLay;
    private RelativeLayout liveStatusLay;
    private FrameLayout liveTxtLay;
    AppCompatTextView bottomStreamTitle;
    RoundedImageView publisherImage;
    RoundedImageView publisherColorImage;
    AppCompatTextView txtPublisherName;
    LinearLayout btnFollow;
    RoundedImageView btnUnFollow;
    LinearLayout bottomFirstLay, bottomDeleteLay, bottomReportLay, chatHideLay, bottomDetailsLay,
            bottomUserLay, bottomViewersLay, bottomGiftDetailsLay, bottomInternalShareLay,
            bottomExternalShareLay, bottomGiftsLay;
    AppCompatTextView bottomViewerCount, txtTotalLikes, txtReport, bottomGiftCount;
    RecyclerView bottomRecyclerView, bottomCommentsView, bottomGiftView;
    RelativeLayout bottomDurationLay, bottomLikesLay;
    HorizontalScrollView hashTagsLay;
    private BottomSheetDialog bottomDialog, bottomViewersDialog, bottomCommentsDialog,
            bottomGiftsDialog, bottomHashTagsDialog;
    private Button btnMoreHashTag;
    private HashtagView hashtagView, bottomHashTagView;
    private String streamName, streamUrl, publisherId, totalTime = "00:00", from = null;
    Handler handler = new Handler();
    ApiInterface apiInterface;
    private SimpleExoPlayer player;
    private boolean shouldAutoPlay = true, durationSet = false;
    public static boolean isStreamDeleted = false;
    private CommentsAdapter commentsAdapter;
    private GiftsAdapter giftsAdapter;
    ArrayList<StreamDetails.Comments> commentList = new ArrayList<>();
    List<StreamDetails.Comments> tempCommentList = new ArrayList<>();
    ArrayList<StreamDetails.Gifts> giftsList = new ArrayList<>();
    private LiveCommentsAdapter liveCommentsAdapter;
    ArrayList<HashMap<String, String>> liveCommentList = new ArrayList<HashMap<String, String>>();
    ArrayList<String> timeList = new ArrayList<>();
    private BottomSheetDialog reportDialog;
    private RecyclerView reportsView;
    private ReportAdapter reportAdapter;
    AppUtils appUtils;
    private static DefaultBandwidthMeter BANDWIDTH_METER;
    private static String USER_AGENT;
    private boolean USE_BANDWIDTH_METER = false, needRetrySource;
    private static final CookieManager DEFAULT_COOKIE_MANAGER;
    private PlayerActivity context;
    Timer netWorktimer = new Timer();

    static {
        DEFAULT_COOKIE_MANAGER = new CookieManager();
        DEFAULT_COOKIE_MANAGER.setCookiePolicy(CookiePolicy.ACCEPT_ORIGINAL_SERVER);
    }

    private Runnable timerUpdate = new Runnable() {
        @Override
        public void run() {
            if (player != null) {
                long currentMilliSeconds = player.getCurrentPosition();
                String duration, commentDuration;
                duration = appUtils.getFormattedDuration(currentMilliSeconds);
                commentDuration = appUtils.getCommentsDuration(currentMilliSeconds);
                if (tempCommentList.size() > 0) {
                    if (timeList.contains(commentDuration.trim())) {
                        int firstIndex = timeList.indexOf(commentDuration.trim());
                        int lastIndex = timeList.lastIndexOf(commentDuration.trim());
                        List<StreamDetails.Comments> subList;
                        if (firstIndex == lastIndex) {
                            subList = Collections.singletonList(tempCommentList.get(firstIndex));
                        } else {
                            subList = tempCommentList.subList(firstIndex, lastIndex);
                        }
                        for (StreamDetails.Comments comments : subList) {
                            if (comments.getTime() != null && comments.getTime().equals(commentDuration)) {
                                setCommentUI(comments);
                            }
                        }
                    }
                }
                txtTime.setText(duration + " / " + totalTime);
                handler.postDelayed(timerUpdate, 1000);
            }
        }
    };
    private StreamDetails streamDetails;
    private StreamDetails apiStreamData;
    private DefaultTrackSelector trackSelector;
    DefaultLoadControl loadControl;
    private long resumePosition;
    private boolean isPlayerInitialized = false;
    private int resumeWindow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);
        ButterKnife.bind(this);
        context = PlayerActivity.this;
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(this);
        USER_AGENT = Util.getUserAgent(this, getString(R.string.app_name));
        BANDWIDTH_METER = new DefaultBandwidthMeter.Builder(this).build();
        if (CookieHandler.getDefault() != DEFAULT_COOKIE_MANAGER) {
            CookieHandler.setDefault(DEFAULT_COOKIE_MANAGER);
        }

        getFromIntent();
        checkUserIsActive();
        initView();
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


    private boolean connectionStatus;

    private void checkNetworkType(){

        connectionStatus = isConnectedFast(getApplicationContext());
        if(!connectionStatus){
            // connection is slow
            //Toast.makeText(getApplicationContext(),"Network is poor",Toast.LENGTH_LONG).show();
        } else {
            // connection is fast
            //Toast.makeText(getApplicationContext(),"goodabnd",Toast.LENGTH_LONG).show();

        }

    }

    private boolean isConnectedFast(Context context){
        NetworkInfo info = getNetworkInfo(context);
        return (info != null && info.isConnected() && isConnectionFast(info.getType(),info.getSubtype(), context));
    }

    private NetworkInfo getNetworkInfo(Context context){
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo();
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

    private void getFromIntent() {
        Intent intent = getIntent();
        from = intent.getStringExtra(Constants.TAG_FROM);
        streamDetails = (StreamDetails) intent.getSerializableExtra(StreamConstants.TAG_STREAM_DATA);
        streamName = streamDetails.getName();
//        streamUrl = SharedPref.getString(SharedPref.STREAM_VOD_URL, "") + streamName + "_480p.mp4";
        streamUrl = streamDetails.getPlayBackUrl();
        Log.d(TAG, "getFromIntent: "+streamUrl);
        publisherId = streamDetails.getPublisherId();
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection));
        }
        Log.e("StreamUrl","-"+streamUrl);
    }

    private void initView() {
        initBottomDetailsDialog();
        initBottomViewersDialog();
        initBottomCommentsDialog();
        initBottomGiftDialog();
        initBottomHashTagDialog();
        avBallIndicator.setVisibility(VISIBLE);
        loadingTitle.setText(streamDetails.getTitle());
        loadingPublisherName.setText(streamDetails.postedBy);

        liveCommentsAdapter = new LiveCommentsAdapter(this, liveCommentList);
        CustomLayoutManager commentLayoutManager = new CustomLayoutManager(this);
        commentLayoutManager.setScrollEnabled(false);
        rvComments.setLayoutManager(commentLayoutManager);
        rvComments.setAdapter(liveCommentsAdapter);
        liveCommentsAdapter.notifyDataSetChanged();
        Log.i(TAG, "initView: " + streamDetails.getPostedBy());
        if (streamDetails.getPublisherName() != null) {
            txtPublisherName.setText(streamDetails.getPublisherName());
        } else if (streamDetails.getPostedBy() != null) {
            txtPublisherName.setText(streamDetails.getPostedBy());
        } else {
            txtPublisherName.setText("");
        }

        Glide.with(this)
                .load(streamDetails.getStreamThumbnail())
                .apply(new RequestOptions().error(R.drawable.rounded_square_semi_transparent)
                        .dontAnimate()
                        .transform(new BlurTransformation(25, 3)))
                .placeholder(R.drawable.avatar)
                .into(loadingImage);

        Glide.with(this)
                .load(streamDetails.getPublisherImage())
                .placeholder(R.drawable.avatar)
                .into(loadingPublisherImage);
        Random rnd = new Random();
        int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
        loadingPublisherColor.setBackgroundColor(color);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);

        btnPlay.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    if (needRetrySource) {
                        setUpExoPlayer(streamUrl);
                    } else {
                        startPlayer();
                    }
                } else {
                    pausePlayer();
                }
            }
        });
        if (streamUrl != null) {
            setUpExoPlayer(streamUrl);
        }
        getStreamDetails(streamName);
    }

    private void setUpExoPlayer(String streamUrl) {
        HttpProxyCacheServer proxy = App.getProxy(this);
        proxy.registerCacheListener(this, streamUrl);
        String proxyUrl = proxy.getProxyUrl(streamUrl);
        Uri uri = Uri.parse("" + proxyUrl);
        boolean needNewPlayer = player == null;
        if (needNewPlayer) {
            isPlayerInitialized = true;
            playerView.setControllerVisibilityListener(null);
            playerView.setControllerAutoShow(false);
            playerView.requestFocus();
            playerView.setKeepContentOnPlayerReset(true);
            if (uri.toString().startsWith("file://")) {
                player = new SimpleExoPlayer.Builder(context).build();
            } else {
                final int loadControlStartBufferMs = 1500;
                /* Instantiate a DefaultLoadControl.Builder. */
                DefaultLoadControl.Builder builder = new DefaultLoadControl.Builder();
                builder.setBufferDurationsMs(
                        DefaultLoadControl.DEFAULT_MIN_BUFFER_MS,
                        DefaultLoadControl.DEFAULT_MAX_BUFFER_MS,
                        loadControlStartBufferMs,
                        DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS);
                /* Build the actual DefaultLoadControl instance */
                loadControl = builder.createDefaultLoadControl();
                trackSelector = new DefaultTrackSelector(context, new AdaptiveTrackSelection.Factory());
                player = new SimpleExoPlayer.Builder(context)
                        .setBandwidthMeter(BANDWIDTH_METER)
                        .setLoadControl(loadControl)
                        .setTrackSelector(trackSelector)
                        .build();
            }
            /* Milliseconds of media data buffered before playback starts or resumes. */
            player.addListener(playerListener);
            playerView.setPlayer(player);
            playerView.setPlaybackPreparer(this);
            //playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_FILL);
            //player.setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT);

            playerView.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM);
            player.setVideoScalingMode(C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);

        }
        if (needNewPlayer || needRetrySource) {
            // Prepare the player with the source.
            MediaSource mediaSource = buildMediaSource(uri, StorageUtils.getMimeType("" + uri));
            boolean haveResumePosition = resumeWindow != C.INDEX_UNSET;
            if (haveResumePosition) {
                player.seekTo(resumeWindow, resumePosition);
            }
            player.setPlayWhenReady(shouldAutoPlay);
            player.prepare(mediaSource, !haveResumePosition, false);
            needRetrySource = false;
        }
    }

    private boolean checkCachedState(String streamUrl) {
        HttpProxyCacheServer proxy = App.getProxy(this);
        return proxy.isCached(streamUrl);
    }

    private MediaSource buildMediaSource(Uri uri, String overrideExtension) {
        int type = TextUtils.isEmpty(overrideExtension) ? Util.inferContentType(uri)
                : Util.inferContentType("." + overrideExtension);
        DataSource.Factory mediaDataSourceFactory = buildDataSourceFactory(USE_BANDWIDTH_METER);
        Log.i(TAG, "buildMediaSource: " + type);
        switch (type) {
            case C.TYPE_SS: {
                SsMediaSource.Factory ssMediaSourceFactory = new SsMediaSource.Factory(new DefaultSsChunkSource.Factory(mediaDataSourceFactory),
                        buildDataSourceFactory(false));
                return ssMediaSourceFactory.createMediaSource(uri);
            }
            case C.TYPE_DASH: {
                DashMediaSource.Factory dashMediaFactory = new DashMediaSource.Factory(new DefaultDashChunkSource.Factory(mediaDataSourceFactory),
                        buildDataSourceFactory(false));
                return dashMediaFactory.createMediaSource(uri);
            }
            case C.TYPE_HLS: {
                HlsDataSourceFactory hlsDataSourceFactory = new DefaultHlsDataSourceFactory(buildDataSourceFactory(USE_BANDWIDTH_METER));
                return new HlsMediaSource.Factory(hlsDataSourceFactory)
                        .setAllowChunklessPreparation(true).createMediaSource(uri);
            }
            case C.TYPE_OTHER: {
                if (!uri.getScheme().equals("rtmp")) {
                    if (uri.toString().startsWith("file://")) {
                        DefaultExtractorsFactory extractorsFactory =
                                new DefaultExtractorsFactory().setConstantBitrateSeekingEnabled(true);
                        DataSource.Factory dataSourceFactory =
                                new DefaultDataSourceFactory(this, USER_AGENT);
                        ProgressiveMediaSource.Factory factory = new ProgressiveMediaSource.Factory(dataSourceFactory, extractorsFactory);
                        return factory.createMediaSource(uri);
                    } else {
                        return new ProgressiveMediaSource.Factory(buildDataSourceFactory(USE_BANDWIDTH_METER))
                                .createMediaSource(uri);
                    }
                }
            }
            default: {
                throw new IllegalStateException("Unsupported type: " + type);
            }
        }
    }

    @Override
    public void onCacheAvailable(File cacheFile, String url, int percentsAvailable) {

    }

    private Player.EventListener playerListener = new Player.EventListener() {
        @Override
        public void onPlayerStateChanged(boolean playWhenReady, int playbackState) {
            Log.i(TAG, "onPlayerStateChanged: " + playbackState);
            Log.i(TAG, "onPlayerStateChanged: " + playWhenReady);
            if (playbackState == Player.STATE_ENDED) {
                btnRefresh.setVisibility(VISIBLE);
                btnPlay.setVisibility(GONE);
                handler.removeCallbacks(timerUpdate);
                durationSet = false;
            } else if (playWhenReady && playbackState == Player.STATE_READY) {
                btnPlay.setChecked(true);
                handler.post(timerUpdate);
                if (!durationSet) {
                    if (from != null && !from.equals(Constants.TAG_HISTORY)) {
                        updateWatchCount();
                    }
                    durationSet = true;
                    long duration = player.getDuration();
                    if (TimeUnit.MILLISECONDS.toHours(player.getDuration()) != 0)
                        totalTime = String.format(Locale.ENGLISH, "%02d:%02d:%02d", TimeUnit.MILLISECONDS.toHours(duration),
                                TimeUnit.MILLISECONDS.toMinutes(duration) % TimeUnit.HOURS.toMinutes(1),
                                TimeUnit.MILLISECONDS.toSeconds(duration) % TimeUnit.MINUTES.toSeconds(1));
                    else
                        totalTime = String.format(Locale.ENGLISH, "%02d:%02d",
                                TimeUnit.MILLISECONDS.toMinutes(duration) % TimeUnit.HOURS.toMinutes(1),
                                TimeUnit.MILLISECONDS.toSeconds(duration) % TimeUnit.MINUTES.toSeconds(1));
                    txtBottomDuration.setText(totalTime);
                }
                loadingLay.setVisibility(GONE);
                avBallIndicator.setVisibility(GONE);
            } else if (playbackState == Player.STATE_BUFFERING) {
                avBallIndicator.setVisibility(VISIBLE);
                handler.removeCallbacks(timerUpdate);
            }
        }

        @Override
        public void onIsPlayingChanged(boolean isPlaying) {
            Log.i(TAG, "onIsPlayingChanged: " + isPlaying);
            if (!isPlaying) {
                handler.removeCallbacks(timerUpdate);
            }
        }

        @Override
        public void onPositionDiscontinuity(int reason) {
            Log.i(TAG, "onPositionDiscontinuity: " + reason);
            if (needRetrySource) {
                // This will only occur if the user has performed a seek whilst in the error state. Update the
                // resume position so that if the user then retries, playback will resume from the position to
                // which they seeked.
                updateResumePosition();
            }
        }

        @Override
        public void onPlayerError(ExoPlaybackException e) {
            try {
                String errorString = null;
                Log.i(TAG, "onPlayerError: " + e.type);
                if (e.type == ExoPlaybackException.TYPE_RENDERER) {
                    Exception cause = e.getRendererException();
                    if (cause instanceof MediaCodecRenderer.DecoderInitializationException) {
                        // Special case for decoder initialization failures.
                        MediaCodecRenderer.DecoderInitializationException decoderInitializationException =
                                (MediaCodecRenderer.DecoderInitializationException) cause;
                        if (decoderInitializationException.diagnosticInfo == null) {
                            if (decoderInitializationException.getCause() instanceof MediaCodecUtil.DecoderQueryException) {
                                errorString = getString(R.string.error_querying_decoders);
                            } else if (decoderInitializationException.secureDecoderRequired) {
                                errorString = getString(R.string.error_no_secure_decoder,
                                        decoderInitializationException.mimeType);
                            } else {
                                errorString = getString(R.string.error_no_decoder,
                                        decoderInitializationException.mimeType);
                            }
                        } else {
                            errorString = getString(R.string.error_instantiating_decoder,
                                    decoderInitializationException.diagnosticInfo);
                        }
                    }
                } else if (e.type == ExoPlaybackException.TYPE_SOURCE) {
                    if (!NetworkReceiver.isConnected()) {
                        App.makeToast(getString(R.string.no_internet_connection));
                    } else {
                        //App.makeToast("Source error");
                        App.makeToast("Please wait, Video progressing");
                    }
                    finish();
                } else {
                    Log.e(TAG, "onPlayerError: " + e.getUnexpectedException().getMessage());
                }
                if (errorString != null) {
                    App.makeToast(errorString);
                }
                needRetrySource = true;
                if (isBehindLiveWindow(e)) {
                    shouldAutoPlay = false;
                    clearResumePosition();
                    play(null);
                } else {
                    updateResumePosition();
                }
            } catch (Exception exception) {
                Log.e(TAG, "onPlayerError: " + exception.getMessage());
            }
        }
    };

    public void play(View view) {
        setUpExoPlayer(streamUrl);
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

    private void setCommentUI(StreamDetails.Comments comments) {
        Logging.d(TAG, "setCommentUI: " + new Gson().toJson(comments));
        String type = comments.getType();
        switch (type) {
            case StreamConstants.TAG_STREAM_JOINED: {
                HashMap<String, String> map = new HashMap<>();
                map.put(Constants.TAG_USER_ID, comments.getUserId());
                map.put(Constants.TAG_USER_NAME, comments.getUserName());
                map.put(Constants.TAG_USER_IMAGE, comments.getUserImage());
                map.put(Constants.TAG_MESSAGE, comments.getMessage());
                map.put(Constants.TAG_TYPE, comments.getType());
                addComment(map);
            }
            break;
            case Constants.TAG_TEXT: {
                HashMap<String, String> map = new HashMap<>();
                map.put(Constants.TAG_USER_ID, comments.getUserId());
                map.put(Constants.TAG_USER_NAME, comments.getUserName());
                map.put(Constants.TAG_USER_IMAGE, comments.getUserImage());
                map.put(Constants.TAG_MESSAGE, comments.getMessage());
                map.put(Constants.TAG_TYPE, comments.getType());
                map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                addComment(map);
            }
            break;
            case StreamConstants.TAG_LIKED: {
                HashMap<String, String> map = new HashMap<>();
                map.put(Constants.TAG_USER_ID, comments.getUserId());
                map.put(Constants.TAG_USER_NAME, comments.getUserName());
                map.put(Constants.TAG_USER_IMAGE, comments.getUserImage());
                map.put(Constants.TAG_MESSAGE, comments.getMessage());
                map.put(Constants.TAG_TYPE, Constants.TAG_MESSAGE);
                try {
                    String userId = comments.getUserId();
                    String likeColor = comments.getLikeColor();
                    Log.i(TAG, "setCommentUI: " + likeColor);
                    heartLay.addHeart(Color.parseColor(likeColor));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            break;
            case Constants.TAG_GIFT: {
                HashMap<String, String> map = new HashMap<>();
                map.put(Constants.TAG_USER_ID, comments.getUserId());
                map.put(Constants.TAG_USER_NAME, comments.getUserName());
                map.put(Constants.TAG_USER_IMAGE, comments.getUserImage());
                map.put(StreamConstants.TAG_STREAM_NAME, streamName);
                map.put(Constants.TAG_GIFT_TITLE, comments.getGiftTitle());
                map.put(Constants.TAG_GIFT_ICON, comments.getGiftIcon());
                map.put(Constants.TAG_TYPE, comments.getType());
                addComment(map);
            }
            break;
            case Constants.TAG_SEND_STICKER: {

                HashMap<String, String> map = new HashMap<>();
                map.put(Constants.TAG_USER_ID, comments.getUserId());
                map.put(Constants.TAG_USER_NAME, comments.getUserName());
                map.put(StreamConstants.TAG_STREAM_NAME, streamName);
                map.put(Constants.TAG_USER_IMAGE, comments.getUserImage());
                map.put(Constants.TAG_STICKER_ID, comments.getstickerID());
                map.put(Constants.TAG_MESSAGE, comments.getMessage());
                map.put(Constants.TAG_TYPE, comments.getType());
                map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                addComment(map);
                final Animation myAnim = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anim_sticker_receive);
                displaySticker(comments.getstickerID(), myAnim, true);
                Log.d(TAG, "setCommentUI: "+comments.getstickerID());

                Log.d(TAG, "sticker: "+map);

            }
            break;
            default:
                break;
        }
    }

    private void addComment(HashMap<String, String> map) {
        liveCommentList.add(map);
        liveCommentsAdapter.notifyItemInserted(liveCommentList.size() - 1);
        rvComments.scrollToPosition(liveCommentList.size() - 1);
    }

    /**
     * Returns a new DataSource factory.
     *
     * @param useBandwidthMeter Whether to set {@link #BANDWIDTH_METER} as a listener to the new
     *                          DataSource factory.
     * @return A new DataSource factory.
     */
    private DataSource.Factory buildDataSourceFactory(boolean useBandwidthMeter) {
        return buildDataSourceFactory(useBandwidthMeter ? BANDWIDTH_METER : null);
    }

    public DataSource.Factory buildDataSourceFactory(DefaultBandwidthMeter bandwidthMeter) {
        return new DefaultDataSourceFactory(context, null, buildHttpDataSourceFactory(bandwidthMeter));
    }

    public HttpDataSource.Factory buildHttpDataSourceFactory(DefaultBandwidthMeter bandwidthMeter) {
        return new DefaultHttpDataSourceFactory(USER_AGENT, bandwidthMeter);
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
                        DBHelper.getInstance(PlayerActivity.this).clearDB();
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

    private void updateWatchCount() {
        HashMap<String, String> requestMap = new HashMap<>();
        requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
        requestMap.put(StreamConstants.TAG_STREAM_ID, streamDetails.getStreamId());

        Call<HashMap<String, String>> call = apiInterface.updateWatchCount(requestMap);
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                HashMap<String, String> Response = response.body();
                if (response.isSuccessful()) {

                }
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {

            }
        });
    }
    public void displaySticker(String sticker, Animation myAnim, boolean showDialog) {

        Log.i(TAG, "displaySticker: "+sticker);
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
    private void initBottomDetailsDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_details, null);
        bottomDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomDialog.setContentView(bottomSheet);

        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;
        bottomFirstLay = bottomSheet.findViewById(R.id.bottomFirstLay);
        bottomDeleteLay = bottomSheet.findViewById(R.id.bottomDeleteLay);
        liveTxtLay = bottomSheet.findViewById(R.id.liveTxtLay);
        txtLiveCount = bottomSheet.findViewById(R.id.txtLiveCount);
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
        liveStatusLay = bottomSheet.findViewById(R.id.liveStatusLay);
        liveCountLay = bottomSheet.findViewById(R.id.liveCountLay);
        bottomGiftDetailsLay = bottomSheet.findViewById(R.id.bottomGiftDetailsLay);
        bottomInternalShareLay = bottomSheet.findViewById(R.id.bottomInternalShareLay);
        bottomExternalShareLay = bottomSheet.findViewById(R.id.bottomExternalShareLay);
        bottomStreamTitle.setText(streamDetails.getTitle() != null ? streamDetails.getTitle() : "");
        bottomUserLay.setVisibility(VISIBLE);
        liveStatusLay.setVisibility(GONE);
        chatHideLay.setVisibility(GONE);
        btnFollow.setVisibility(GONE);

        if (LocaleManager.isRTL()) {
            liveTxtLay.setBackground(context.getResources().getDrawable(R.drawable.live_status_bg_rtl));
            liveCountLay.setBackground(context.getResources().getDrawable(R.drawable.live_count_bg_rtl));
        } else {
            liveTxtLay.setBackground(context.getResources().getDrawable(R.drawable.live_status_bg));
            liveCountLay.setBackground(context.getResources().getDrawable(R.drawable.live_count_bg));
        }

        if (("" + streamDetails.getPublisherId()).equals(GetSet.getUserId())) {
            bottomDeleteLay.setVisibility(VISIBLE);
            bottomReportLay.setVisibility(GONE);
        } else {
            bottomReportLay.setVisibility(VISIBLE);
            bottomDeleteLay.setVisibility(GONE);
        }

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

        bottomDetailsLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                if (bottomViewersDialog != null && !bottomViewersDialog.isShowing()) {
                    bottomViewersDialog.show();
                }
            }
        });

        btnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NetworkReceiver.isConnected()) {
                    String blockStatus = DBHelper.getInstance(PlayerActivity.this).getBlockStatus(GetSet.getUserId() + publisherId);
                    if (blockStatus.equals(Constants.TAG_TRUE)) {
                        App.makeToast(getString(R.string.unblock_follow_description));
                    } else {
                        followUnfollowUser(publisherId, true);
                    }
                } else {
                    App.makeToast(getString(R.string.no_internet_connection));
                }
            }
        });

        btnUnFollow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (NetworkReceiver.isConnected()) {
                    followUnfollowUser(publisherId, false);
                } else {
                    App.makeToast(getString(R.string.no_internet_connection));
                }
            }
        });

        bottomDeleteLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openDeleteDialog(getString(R.string.really_delete_video));
            }
        });

        bottomReportLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (streamDetails == null) {
                    openReportDialog();
                } else if (streamDetails.getReported() != null && streamDetails.getReported().equals(Constants.TAG_FALSE)) {
                    openReportDialog();
                } else {
                    if (bottomDialog != null && bottomDialog.isShowing()) {
                        bottomDialog.dismiss();
                    }
                    sendReport("", false);
                }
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
                if (apiStreamData != null) {
                    App.preventMultipleClick(bottomInternalShareLay);
                    isPlayerInitialized = false;
                    btnPlay.setChecked(false);
                    pausePlayer();
                    Intent intent = new Intent(PlayerActivity.this, MutualListActivity.class);
                    intent.putExtra(Constants.TAG_TEXT, apiStreamData.getInviteLink());
                    intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                    intent.putExtra(Constants.TAG_TITLE, apiStreamData.getTitle());
                    intent.putExtra(Constants.TAG_USER_NAME, apiStreamData.getPublisherName());
                    intent.putExtra(Constants.TAG_USER_IMAGE, apiStreamData.getPublisherImage());
                    intent.putExtra(Constants.TAG_FROM, Constants.TAG_SHARE);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivityForResult(intent, Constants.MUTUAL_REQUEST_CODE);
                } else {
                    if (!NetworkReceiver.isConnected())
                        App.makeToast(getString(R.string.no_internet_connection));
                    else App.makeToast(getString(R.string.something_went_wrong));
                }
            }
        });

        bottomExternalShareLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (apiStreamData != null) {
                    App.preventMultipleClick(bottomExternalShareLay);
//                String msg = GetSet.getName() + " " + getString(R.string.stream_share_description) + " " + apiStreamData.getInviteLink();
                    String msg = apiStreamData.getInviteLink();
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.setType("text/plain");
                    intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.join) + " " + getString(R.string.app_name));
                    intent.putExtra(Intent.EXTRA_TEXT, msg);
                    startActivity(Intent.createChooser(intent, getString(R.string.share_link)));
                } else {
                    if (!NetworkReceiver.isConnected())
                        App.makeToast(getString(R.string.no_internet_connection));
                    else App.makeToast(getString(R.string.something_went_wrong));
                }
            }
        });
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

    private void initBottomViewersDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_viewers, null);
        bottomViewersDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomViewersDialog.setContentView(bottomSheet);

        bottomViewersLay = bottomSheet.findViewById(R.id.bottomViewersLay);
        bottomViewerCount = bottomSheet.findViewById(R.id.bottomViewerCount);
        bottomRecyclerView = bottomSheet.findViewById(R.id.bottomRecyclerView);
        txtBottomDuration = bottomSheet.findViewById(R.id.txtBottomDuration);
        bottomDurationLay = bottomSheet.findViewById(R.id.bottomDurationLay);
        bottomLikesLay = bottomSheet.findViewById(R.id.bottomLikesLay);
        txtTotalLikes = bottomSheet.findViewById(R.id.txtTotalLikes);

        bottomLikesLay.setVisibility(VISIBLE);
        bottomViewersLay.setVisibility(GONE);

        txtTotalLikes.setText(streamDetails.getLikes() != null ? streamDetails.getLikes() : "0");
        bottomViewersDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        bottomViewersDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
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

    private void initBottomCommentsDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_comments, null);
        bottomCommentsDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomCommentsDialog.setContentView(bottomSheet);

        bottomCommentsView = bottomSheet.findViewById(R.id.bottomCommentsView);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.MATCH_PARENT;

        commentsAdapter = new CommentsAdapter(this, commentList);
        bottomCommentsView.setLayoutManager(new LinearLayoutManager(this));
        bottomCommentsView.setAdapter(commentsAdapter);
        bottomCommentsView.setHasFixedSize(true);
        commentsAdapter.notifyDataSetChanged();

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

    private void openReportDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.bottom_sheet_report, null);
        reportDialog = new BottomSheetDialog(PlayerActivity.this, R.style.Bottom_StreamDialog); // Style here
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

    public void getStreamDetails(String streamName) {
        if (NetworkReceiver.isConnected()) {
            Call<StreamDetails> call3 = apiInterface.getStreamDetails(GetSet.getUserId(), streamName);
            call3.enqueue(new Callback<StreamDetails>() {
                @Override
                public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                    if (response.isSuccessful()) {
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                            apiStreamData = response.body();
                            Log.d(TAG, "onResponse: "+apiStreamData);
                            if (apiStreamData.getStreamBlocked() == 1) {
                                App.makeToast(getString(R.string.broadcast_deactivated_by_admin));
                                Intent intent = new Intent();
                                setResult(RESULT_OK, intent);
                                finish();
                            }

                            txtTotalLikes.setText(apiStreamData.getLikes());
                            bottomStreamTitle.setText(apiStreamData.getTitle());
                            bottomViewerCount.setText(apiStreamData.getWatchCount());
                            if (!("" + apiStreamData.getPublisherId()).equals(GetSet.getUserId())) {
                                bottomUserLay.setVisibility(VISIBLE);
                                txtPublisherName.setText(apiStreamData.getPostedBy());
                                Glide.with(getApplicationContext())
                                        .load(apiStreamData.getPublisherImage())
                                        .error(R.drawable.avatar)
                                        .into(publisherImage);
                                setFollowButton(apiStreamData.getFollow().equals(Constants.TAG_TRUE));
                                txtReport.setText(apiStreamData.getReported().equals(Constants.TAG_FALSE) ? getString(R.string.report_broadcast) :
                                        getString(R.string.undo_report_broadcast));
                            }
                            setHashTagUI(apiStreamData.getHashTags());
                            commentList.clear();
                            tempCommentList.addAll(apiStreamData.getCommentsList());
                            timeList = new ArrayList<>();
                            for (StreamDetails.Comments comment : apiStreamData.getCommentsList()) {
                                if (!comment.getType().equals(StreamConstants.TAG_LIKED) &&
                                        !comment.getType().equals(StreamConstants.TAG_STREAM_JOINED)) {
                                    commentList.add(comment);
                                    Log.i(TAG, "commentListonResponse: "+comment.type);
                                }
                                timeList.add(comment.getTime());

                            }
                            commentsAdapter.notifyDataSetChanged();
                            giftsList.clear();
                            giftsList.addAll(apiStreamData.getGiftList());
                            bottomGiftCount.setText("" + giftsList.size());
                            giftsAdapter.notifyDataSetChanged();
                        } else {
                            if (response.body().getMessage() != null && response.body().getMessage().equals("No Stream found")) {
                                App.makeToast(getString(R.string.no_stream_found));
                                finish();
                            } else {
                                App.makeToast(getString(R.string.something_went_wrong));
                                finish();
                            }
                        }
                    } else {
                        finish();
                        App.makeToast(getString(R.string.something_went_wrong));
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

    private void setHashTagUI(ArrayList<String> hashTags) {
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
                        return context.getString(R.string.hash_symbol) + item;
                    }
                });
            } else {
                hashtagView.setData(hashTags, new HashtagView.DataTransform<String>() {
                    @Override
                    public CharSequence prepare(String item) {
                        return context.getString(R.string.hash_symbol) + item;
                    }
                });
                btnMoreHashTag.setVisibility(GONE);
            }
            bottomHashTagView.setData(hashTags, new HashtagView.DataTransform<String>() {
                @Override
                public CharSequence prepare(String item) {
                    return context.getString(R.string.hash_symbol) + item;
                }
            });
        } else {
            hashTagsLay.setVisibility(GONE);
        }
    }

    public void deleteVideo() {
        if (NetworkReceiver.isConnected()) {
            Call<Map<String, String>> call = apiInterface.deleteVideo(GetSet.getUserId(), streamDetails.getName());
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                            if (from != null && from.equals(Constants.TAG_TRENDING)) {
                                isStreamDeleted = true;
                                finish();
                            } else {
                                Intent intent = new Intent();
                                setResult(RESULT_OK, intent);
                                App.makeToast(getString(R.string.video_deleted_successfully));
                                finish();
                            }
                        } else {
                            App.makeToast(getString(R.string.something_went_wrong));
                        }
                    } else {
                        App.makeToast(getString(R.string.something_went_wrong));
                    }
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    call.cancel();
                }
            });
        } else {
            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
//        AppUtils.showSnack(this, findViewById(R.id.parentLay), isConnected);
//        App.makeToast(getString(R.string.no_internet_connection));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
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
            if (btnPlay.isChecked()) {
                startPlayer();
            } else {
                pausePlayer();
            }
        }
    }

    @OnClick({R.id.btnDetail, R.id.playLay, R.id.btnRefresh, R.id.btnComments,
            R.id.btnClose})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnDetail:
                if (bottomDialog != null && !bottomDialog.isShowing())
                    bottomDialog.show();
                break;
            case R.id.playLay:
                btnPlay.setChecked(!btnPlay.isChecked());
                break;
            case R.id.btnRefresh:
                btnRefresh.setVisibility(GONE);
                btnPlay.setVisibility(VISIBLE);
                if (player != null) {
                    player.seekTo(0);
                }
                btnPlay.setChecked(true);
                break;
            case R.id.btnComments:
                if (bottomCommentsDialog != null && !bottomCommentsDialog.isShowing()) {
                    bottomCommentsDialog.show();
                }
                break;
            case R.id.btnClose:
                onBackPressed();
                break;
            default:
                break;
        }
    }

    private void openDeleteDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(PlayerActivity.this,R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(message);
        builder.setPositiveButton(getString(R.string.yes), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                deleteVideo();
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
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.colorPrimary));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.colorPrimary));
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
    public void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        releasePlayer();
        shouldAutoPlay = true;
        clearResumePosition();
        setIntent(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        appUtils.pauseExternalAudio();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(timerUpdate);
        if (Util.SDK_INT <= 23) {
            releasePlayer();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(timerUpdate);
        releasePlayer();
        btnPlay.setChecked(false);
        appUtils.resumeExternalAudio();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if(netWorktimer!=null){
            netWorktimer.cancel();
            netWorktimer=null;
        }
        App.getProxy(this).unregisterCacheListener(this);
    }

    private void releasePlayer() {
        if (Util.SDK_INT <= 23) {
            if (playerView != null) {
                playerView.onPause();
            }
            if (player != null) {
                shouldAutoPlay = player.getPlayWhenReady();
                updateResumePosition();
                player.release();
                player = null;
                trackSelector = null;
            }
        }
    }

    private void updateResumePosition() {
        resumeWindow = player.getCurrentWindowIndex();
        resumePosition = player.isCurrentWindowSeekable() ? Math.max(0, player.getContentPosition())
                : C.TIME_UNSET;
    }

    private void clearResumePosition() {
        resumeWindow = C.INDEX_UNSET;
        resumePosition = C.TIME_UNSET;
    }

    private void pausePlayer() {
        if (player != null) {
            player.setPlayWhenReady(false);
            player.getPlaybackState();
        }
    }

    private void startPlayer() {
        if (player != null) {
            player.setPlayWhenReady(true);
            player.getPlaybackState();
        }
    }

    @Override
    public void onVisibilityChange(int visibility) {

    }

    @Override
    public void preparePlayback() {
        Log.i(TAG, "preparePlayback: ");
        player.retry();
    }

    public class CommentsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        ArrayList<StreamDetails.Comments> commentList;
        Context context;
        Random rnd;
        public final int VIEW_TYPE_JOIN = 0;
        public final int VIEW_TYPE_TEXT = 1;
        public final int VIEW_TYPE_GIFT = 2;
        public final int VIEW_TYPE_STICKER = 3;


        public CommentsAdapter(Context context, ArrayList<StreamDetails.Comments> commentList) {
            this.commentList = commentList;
            this.context = context;
            rnd = new Random();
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
            else if (viewType == VIEW_TYPE_STICKER) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stickers, parent, false);
                return new MystickerHolder(view);
            }


            return null;
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, final int position) {
            Log.i(TAG, "commentListonBindViewHolder: "+commentList.get(position).type);
            if (viewHolder instanceof MyViewHolder) {
                final MyViewHolder holder = (MyViewHolder) viewHolder;
                StreamDetails.Comments comments = commentList.get(position);
                holder.txtMessage.setText(comments.getMessage());
                holder.txtUserName.setText("@" + comments.getUserName());

            } else if (viewHolder instanceof JoiningViewHolder) {
                final JoiningViewHolder joinViewHolder = (JoiningViewHolder) viewHolder;
                joinViewHolder.itemLay.setVisibility(GONE);
                StreamDetails.Comments comments = commentList.get(position);
                joinViewHolder.txtJoined.setText("@" + comments.getUserName() + " Joined");
            }
            else if (viewHolder instanceof MystickerHolder) {
                final MystickerHolder holder = (MystickerHolder) viewHolder;
                StreamDetails.Comments comments = commentList.get(position);
                holder.txtMessage.setText(comments.getMessage());
                holder.txtUserName.setText("@" + comments.getUserName());

            } else if (viewHolder instanceof GiftViewHolder) {
                final GiftViewHolder holder = (GiftViewHolder) viewHolder;
                StreamDetails.Comments comments = commentList.get(position);
                Glide.with(context)
                        .load(Constants.IMAGE_URL + comments.getGiftIcon())
                        .error(R.drawable.gift)
                        .placeholder(R.drawable.gift)
                        .into(holder.giftImage);
                if (LocaleManager.isRTL()) {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, 20));
                } else {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, -20));
                }
                String userName = "@" + comments.getUserName() + " " + getString(R.string.sent) + "\n";
                String giftTitle = "\"" + comments.getGiftTitle() + "\"";
                String gift = " " + getString(R.string.gift);
                Spannable spannable = new SpannableString(userName + giftTitle + gift);
                spannable.setSpan(new ForegroundColorSpan(Color.YELLOW), userName.length(), (userName + giftTitle).length() - 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                holder.txtGiftName.setText(spannable, TextView.BufferType.SPANNABLE);
            }
        }

        @Override
        public int getItemCount() {
            return commentList.size();
        }

        @Override
        public int getItemViewType(int position) {
            if (commentList.get(position) != null) {
                String type = "" + commentList.get(position).getType();
                switch (type) {
                    case Constants.TAG_TEXT:
                        return VIEW_TYPE_TEXT;
                    case StreamConstants.TAG_STREAM_JOINED:
                        return VIEW_TYPE_JOIN;
                    case Constants.TAG_GIFT:
                        return VIEW_TYPE_GIFT;
                    case Constants.TAG_STICKER:
                        return VIEW_TYPE_STICKER;
                }
            }
            return VIEW_TYPE_TEXT;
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
        public class MystickerHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            public MystickerHolder(View view) {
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
                if (LocaleManager.isRTL()) {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, 20));
                } else {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, -20));
                }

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

                itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        isPlayerInitialized = false;
                        btnPlay.setChecked(false);
                        pausePlayer();
                        if (giftsList.get(getAdapterPosition()).userId.equals(GetSet.getUserId())) {
                            Intent profile = new Intent(context, MyProfileActivity.class);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            profile.putExtra(Constants.TAG_PARTNER_ID, giftsList.get(getAdapterPosition()).getUserId());
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_SEARCH);
                            startActivity(profile);
                        } else {
                            Intent profile = new Intent(context, OthersProfileActivity.class);
                            profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            profile.putExtra(Constants.TAG_PARTNER_ID, giftsList.get(getAdapterPosition()).getUserId());
                            profile.putExtra(Constants.TAG_PARTNER_NAME, giftsList.get(getAdapterPosition()).getUserName());
                            profile.putExtra(Constants.TAG_PARTNER_IMAGE, giftsList.get(getAdapterPosition()).getUserImage());
                            profile.putExtra(Constants.TAG_FROM, Constants.TAG_SEARCH);
                            startActivity(profile);
                        }
                    }
                });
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
                if (bottomDialog != null && bottomDialog.isShowing()) {
                    bottomDialog.dismiss();
                }
                sendReport(reportList.get(getAdapterPosition()).getTitle(), true);
            }
        }
    }

    private void sendReport(String title, boolean report) {
        if (NetworkReceiver.isConnected()) {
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
                                if (streamDetails != null) {
                                    streamDetails.setReported(Constants.TAG_TRUE);
                                }
                                txtReport.setText(getString(R.string.undo_report_broadcast));
                            } else {
                                App.makeToast(getString(R.string.undo_report_successfully));
                                if (streamDetails != null) {
                                    streamDetails.setReported(Constants.TAG_FALSE);
                                }
                                txtReport.setText(getString(R.string.report_broadcast));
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
        } else {
            App.makeToast(getString(R.string.no_internet_connection));
        }
    }

    public class LiveCommentsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public final int VIEW_TYPE_JOIN = 0;
        public final int VIEW_TYPE_TEXT = 1;
        public final int VIEW_TYPE_GIFT = 2;
        public final int VIEW_TYPE_STICKER = 3;

        ArrayList<HashMap<String, String>> commentList;
        Context context;

        public LiveCommentsAdapter(Context context, ArrayList<HashMap<String, String>> commentList) {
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
                    case Constants.TAG_STICKER:
                        return VIEW_TYPE_STICKER;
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
            else if (viewType == VIEW_TYPE_STICKER) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_live_sticker, parent, false);
                return new MystickerHolder(view);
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
            }
            else if (viewHolder instanceof MystickerHolder) {

                final MystickerHolder holder = (MystickerHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE));
                holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME));
                final Animation myAnim = AnimationUtils.loadAnimation(context.getApplicationContext(), R.anim.anim_sticker_receive);
                // displaySticker((Constants.TAG_STICKER_ID), myAnim, true);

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
        public class MystickerHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            public MystickerHolder(View view) {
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

        private void setFadeAnimation(final View view, final int position) {
            /*sets animation from complete opaque state(1.0f) to complete transparent state(0.0f)*/
            AlphaAnimation anim = new AlphaAnimation(1.0f, 0.0f);
            anim.setDuration(StreamConstants.FADE_DURATION);
            view.startAnimation(anim);
        }
    }
}
