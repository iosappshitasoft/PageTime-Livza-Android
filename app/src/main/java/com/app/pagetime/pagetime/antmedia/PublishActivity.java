package com.app.pagetime.pagetime.antmedia;


import android.Manifest;
import android.animation.Animator;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Camera;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.opengl.GLException;
import android.opengl.GLSurfaceView;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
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
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.GestureDetectorCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.airbnb.lottie.LottieAnimationView;
import com.app.pagetime.R;
import com.app.pagetime.apprtc.util.AppRTCUtils;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.CustomLayoutManager;
import com.app.pagetime.external.hashtagview.HashtagView;
import com.app.pagetime.external.heartlayout.HeartLayout;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.BaseFragmentActivity;
import com.app.pagetime.pagetime.VideoCallActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.pagetime.socket.SocketIO;
import com.app.pagetime.model.ChatResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.ProfileResponse;
import com.app.pagetime.model.StartStreamResponse;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.model.event.RecentStreamEvent;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.SharedPref;
import com.app.pagetime.utils.StreamConfigHelper;
import com.app.pagetime.zego.ZegoLiveManager;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.github.nkzawa.emitter.Emitter;
import com.github.nkzawa.socketio.client.Socket;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.DataChannel;
import org.webrtc.EglRenderer;
import org.webrtc.NetworkMonitor;
import org.webrtc.NetworkMonitorAutoDetect;
import org.webrtc.PeerConnection;
import org.webrtc.RendererCommon;
import org.webrtc.SurfaceViewRenderer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.opengles.GL10;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import de.tavendo.autobahn.WebSocket;
import io.antmedia.webrtcandroidframework.IDataChannelObserver;
import io.antmedia.webrtcandroidframework.IWebRTCClient;
import io.antmedia.webrtcandroidframework.IWebRTCListener;
import io.antmedia.webrtcandroidframework.StreamInfo;
import io.antmedia.webrtcandroidframework.WebRTCClient;
import io.antmedia.webrtcandroidframework.apprtc.AppRTCAudioManager;
import io.antmedia.webrtcandroidframework.apprtc.CallActivity;
import io.antmedia.webrtcandroidframework.apprtc.CallFragment;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.os.Build.VERSION.SDK_INT;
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


public class PublishActivity extends BaseFragmentActivity implements SocketIO.SocketEvents,
        GestureDetector.OnGestureListener, GestureDetector.OnDoubleTapListener, IWebRTCListener, IDataChannelObserver {

    private static final String TAG = PublishActivity.class.getSimpleName();
    private static final long FADE_DURATION = 1000;

    @Override
    protected boolean shouldApplyEdgeToEdgeInsets() {
        return false;
    }

    @BindView(R.id.txtInfo)
    AppCompatTextView txtInfo;
    @BindView(R.id.infoLay)
    RelativeLayout infoLay;
    @BindView(R.id.rv_comments)
    RecyclerView rvComments;
    @BindView(R.id.heartLay)
    HeartLayout heartLay;
    @BindView(R.id.commentsLay)
    RelativeLayout commentsLay;
    @BindView(R.id.viewLay)
    RelativeLayout viewLay;
    @BindView(R.id.iconView)
    ImageView iconView;
    @BindView(R.id.txtViewCount)
    AppCompatTextView txtViewCount;
    @BindView(R.id.rv_viewers)
    RecyclerView rvViewers;
    @BindView(R.id.viewersLay)
    LinearLayout viewersLay;
    @BindView(R.id.btnStopBroadCast)
    Button btnStopBroadCast;
    @BindView(R.id.btnDetail)
    RoundedImageView btnDetail;
    @BindView(R.id.stopLay)
    LinearLayout stopLay;
    @BindView(R.id.stopConfirmLay)
    FrameLayout stopConfirmLay;
    private Dialog inlineMenuDialog;
    private AppCompatTextView inlineMenuDialogTitle;
    private boolean inlineMenuPrepared = false;
    @BindView(R.id.btnStopConfirmYes)
    Button btnStopConfirmYes;
    @BindView(R.id.btnStopConfirmNo)
    Button btnStopConfirmNo;
    @BindView(R.id.bottomLay)
    RelativeLayout bottomLay;
    @BindView(R.id.loadingImage)
    ImageView loadingImage;
    @BindView(R.id.loadingLay)
    RelativeLayout loadingLay;
    @BindView(R.id.initializeLay)
    LinearLayout initializeLay;
    @BindView(R.id.cameraPreview_surfaceView)
    GLSurfaceView mGLView;
    @BindView(R.id.transparent_cover)
    View transparentCover;
    @BindView(R.id.stickerImageBig)
    LottieAnimationView stickerImageBig;
    public PublishActivity callFragment;
    private AppCompatTextView txtLiveCount;
    private RelativeLayout liveCountLay;
    private FrameLayout liveTxtLay;
    RelativeLayout bottomDurationLay;
    HorizontalScrollView hashTagsLay;
    AppCompatTextView bottomStreamTitle;
    RoundedImageView publisherImage;
    RoundedImageView publisherColorImage;
    AppCompatTextView txtPublisherName;
    LinearLayout btnFollow;
    RoundedImageView btnUnFollow;
    LinearLayout bottomFirstLay, bottomDeleteLay, bottomReportLay, chatHideLay, bottomDetailsLay,
            bottomUserLay, bottomTopLay, bottomViewersLay, bottomGiftsLay, bottomGiftDetailsLay,
            bottomInternalShareLay, bottomExternalShareLay;
    AppCompatTextView bottomViewerCount, txtBottomDuration, bottomGiftCount;
    RecyclerView bottomRecyclerView, bottomGiftView;
    private BottomSheetDialog bottomDialog, bottomCommentsDialog, bottomGiftsDialog, bottomHashTagsDialog;
    private Button btnMoreHashTag;
    private boolean stopInProgress = false;
    private boolean webRtcReleased = false;
    private final Runnable initViewHeavyRunnable = this::initViewHeavy;
    private HashtagView hashtagView, bottomHashTagView;
    private View bottomSheet;
    private final Handler networkHandler = new Handler(Looper.getMainLooper());
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    int i = 0;
    // Gestures are used to toggle the focus modes
    protected GestureDetectorCompat mAutoFocusDetector = null;
    private ApiInterface apiInterface;
    private String title, streamName, from, streamMode = null, streamLink = null,
            inviteSocketLink = null, inviteApiLink = null, streamToken = null;
    private List<ProfileResponse> selectedMutual = new ArrayList<>();
    private List<String> selectedIds = new ArrayList<>(), selectedHashTags = new ArrayList<>();
    private Handler handler = new Handler();
    private int resultCode = RESULT_CANCELED;

    ArrayList<StreamDetails.LiveViewers> viewersList = new ArrayList<>();
    ArrayList<HashMap<String, String>> commentList = new ArrayList<HashMap<String, String>>();
    ArrayList<StreamDetails.Gifts> giftsList = new ArrayList<>();
    private ViewerListViewAdapter viewerListAdapter;
    private BottomListAdapter bottomListAdapter;
    private CommentsAdapter commentsAdapter;
    private GiftsAdapter giftsAdapter;
    List<PeerConnection.IceServer> iceServers = new ArrayList<>();
    private String[] getRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return new String[]{
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO,
                    Manifest.permission.MODIFY_AUDIO_SETTINGS,
                    Manifest.permission.BLUETOOTH_CONNECT
            };
        }
        return new String[]{
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.MODIFY_AUDIO_SETTINGS
        };
    }

    private static final int PERMISSIONS_REQUEST_CODE = 0x1;
    private SocketIO socketIO;
    private Socket mSocket;
    private boolean pendingPublishStream = false;
    private int displayHeight, displayWidth;
    private boolean isStreamStarted = false, isBroadCastStopped = false, mPermissionsGranted = false;
    private int startStreamAttempts = 0;
    private static final int MAX_START_STREAM_ATTEMPTS = 3;
    private GestureDetector gestureScanner;
    AppUtils appUtils;
    private DBHelper dbHelper;
    private static final long SECONDS_INTERVAL = 1000;
    private static final long SCREEN_UPLOAD_INTERVAL = 10000;
    private static final long CONNECTION_SPEED_INTERVAL = 1000;
    private boolean isCameraOpened = false;
    private int lensFacing = Camera.CameraInfo.CAMERA_FACING_BACK;
    private CallFragment.OnCallEvents callEvents;

    private Runnable connectionRunnable = new Runnable() {
        @Override
        public void run() {
            try {

                handler.postDelayed(connectionRunnable, CONNECTION_SPEED_INTERVAL);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    private long startTime;
    private Timer timer = new Timer();
    private TimerTask timerTask = new TimerTask() {
        @Override
        public void run() {
            if (isFinishing() || stopInProgress) {
                return;
            }
            startTime += SECONDS_INTERVAL;
            executor.execute(() -> {
                if (isFinishing() || stopInProgress) {
                    return;
                }
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put(Constants.TAG_TYPE, StreamConstants.TAG_DURATION);
                    jsonObject.put(StreamConstants.TAG_TIME, appUtils.getCommentsDuration(startTime));
                    jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
                    if (mSocket != null && mSocket.connected()) {
                        mSocket.emit(StreamConstants.TAG_SEND_MESSAGE, jsonObject);
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "timerTask: " + e.getMessage());
                }
            });
        }
    };


    /**
     * Mode can Publish, Play or P2P
     */
    ExecutorService executor = Executors.newSingleThreadExecutor();
    private String webRTCMode = IWebRTCClient.MODE_PUBLISH;
    private WebRTCClient webRTCClient;
    private ZegoLiveManager zegoLiveManager;
    @Nullable
    private boolean enableDataChannel = true;
    private SurfaceViewRenderer cameraViewRenderer;
    private SurfaceViewRenderer pipViewRenderer;
    private TextureView zegoPreviewView;
    final int RECONNECTION_PERIOD_MLS = 2000;
    private boolean stoppedStream = false;
    private boolean publishSignalled = false;
    Handler reconnectionHandler = new Handler();
    Runnable reconnectionRunnable = new Runnable() {
        @Override
        public void run() {
            if (stoppedStream) {
                return;
            }
            if (publishSignalled || isLivePublishing()) {
                stopPublishConnection();
                return;
            }
            attempt2Reconnect();
            reconnectionHandler.postDelayed(this, RECONNECTION_PERIOD_MLS);
        }
    };
    private Runnable imageUpload = new Runnable() {
        @Override
        public void run() {
            try {
                if (zegoLiveManager != null) {
                    zegoLiveManager.takePublishSnapshot(bitmap -> {
                        if (bitmap == null) {
                            return;
                        }
                        executor.execute(() -> {
                            try {
                                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 70, bos);
                                uploadImage(bos.toByteArray());
                            } finally {
                                bitmap.recycle();
                            }
                        });
                    });
                }
                handler.postDelayed(imageUpload, SCREEN_UPLOAD_INTERVAL);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };

    private Emitter.Listener onConnect = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            Log.i(TAG, "onConnect: " + "EVENT_CONNECTED");
            if (pendingPublishStream) {
                publishStream();
            }
        }
    };

    private Emitter.Listener _msgReceived = new Emitter.Listener() {
        @Override
        public void call(final Object... args) {
            if (args == null || args.length == 0 || !(args[0] instanceof JSONObject)) {
                return;
            }
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (isFinishing() || stopInProgress) {
                        return;
                    }
                    JSONObject data = (JSONObject) args[0];
                    Logging.e(TAG, "_msgReceived: " + data);
                    String type = data.optString(Constants.TAG_TYPE);
                    Log.d(TAG, "run: "+type);
                    switch (type) {
                        case StreamConstants.TAG_STREAM_JOINED:
                            if (data.optString(StreamConstants.TAG_STREAM_NAME).equals(streamName)) {
                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                addComment(map);
                                getStreamInfo(streamName);
                            }
                            break;
                        case Constants.TAG_TEXT: {
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
                            addComment(map);
                            break;
                        }
                        case Constants.TAG_SEND_STICKER: {
                            try {
                                final String stickerId = data.getString(Constants.TAG_STICKER_ID);
                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                                map.put(Constants.TAG_TYPE, Constants.TAG_STICKER);
                                addComment(map);
                                executor.execute(() -> {
                                    final Animation myAnim = AnimationUtils.loadAnimation(
                                            getApplicationContext(), R.anim.anim_sticker_receive);
                                    runOnUiThread(() -> {
                                        if (!isFinishing() && !stopInProgress) {
                                            displaySticker(stickerId, myAnim, true);
                                        }
                                    });
                                });
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            break;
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
                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                            map.put(StreamConstants.TAG_STREAM_NAME, data.optString(StreamConstants.TAG_STREAM_NAME));
                            map.put(Constants.TAG_GIFT_TITLE, data.optString(Constants.TAG_GIFT_TITLE));
                            map.put(Constants.TAG_GIFT_ICON, data.optString(Constants.TAG_GIFT_ICON));
                            map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                            addComment(map);
                            getStreamInfo(streamName);
                            break;
                        }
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
            if (args == null || args.length == 0 || !(args[0] instanceof JSONObject)) {
                return;
            }
            final JSONObject data = (JSONObject) args[0];
            Log.i(TAG, "_streamInfo: " + data);
            executor.execute(() -> {
                Gson gson = new Gson();
                final StreamDetails tempDetails = gson.fromJson("" + data, StreamDetails.class);
                runOnUiThread(() -> {
                    if (isFinishing() || tempDetails == null) {
                        return;
                    }
                    applyStreamInfo(tempDetails);
                });
            });
        }
    };

    private void applyStreamInfo(StreamDetails tempDetails) {
        if (isInlineMenuShowing()) {
            return;
        }
        if (txtViewCount != null) {
            txtViewCount.setText(tempDetails.getWatchCount() != null ? tempDetails.getWatchCount() : "");
        }
        if (viewerListAdapter != null) {
            viewersList.clear();
            if (tempDetails.getLiveViewers() != null) {
                viewersList.addAll(tempDetails.getLiveViewers());
            }
            viewerListAdapter.notifyDataSetChanged();
        }
        if (giftsAdapter != null && bottomGiftCount != null) {
            giftsList.clear();
            if (tempDetails.getGiftList() != null) {
                giftsList.addAll(tempDetails.getGiftList());
            }
            bottomGiftCount.setText("" + giftsList.size());
            giftsAdapter.notifyDataSetChanged();
        }
        setBottomDialogUI(tempDetails);
    }

    private Emitter.Listener stickerReceived = new Emitter.Listener() {
        @Override
        public void call(Object... args) {

            JSONObject data = (JSONObject) args[0];
            Log.i(TAG, "stickerReceived: " + data);
            Log.d(TAG, "call: "+data);
            runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    try {
                        if (data.get(Constants.TAG_PARTNER_ID).equals(GetSet.getUserId())) {
                            final Animation myAnim = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.anim_sticker_receive);
                            displaySticker(data.getString(Constants.TAG_STICKER_ID), myAnim, true);
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }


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
                    if (isFinishing() || stopInProgress) {
                        return;
                    }
                    App.makeToast(getString(R.string.your_broadcast_deactivated_by_admin));
                    stopBroadcastImmediately();
                }
            });
        }
    };
    private NetworkMonitor networkMonitor;

    private void setBottomDialogUI(StreamDetails details) {
        if (details == null || bottomListAdapter == null || bottomStreamTitle == null
                || bottomViewerCount == null || txtLiveCount == null) {
            return;
        }
        bottomListAdapter.notifyDataSetChanged();
        bottomStreamTitle.setText(details.getTitle() != null ? details.getTitle() : "");
        String watchCount = details.getWatchCount() != null ? details.getWatchCount() : "";
        bottomViewerCount.setText(watchCount);
        txtLiveCount.setText(watchCount);
    }

    private void addComment(HashMap<String, String> map) {
        if (commentsAdapter == null || rvComments == null) {
            return;
        }
        commentList.add(map);
        commentsAdapter.notifyItemInserted(commentList.size() - 1);
        rvComments.scrollToPosition(commentList.size() - 1);
    }

    private void publishStream() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (mSocket != null && mSocket.connected()) {
                Logging.i(TAG, "publishStream: " + jsonObject);
                mSocket.emit(StreamConstants.TAG_PUBLISH_STREAM, jsonObject);
                pendingPublishStream = false;
            } else {
                pendingPublishStream = true;
            }
        } catch (JSONException e) {
            Log.e(TAG, "publishStream: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void getStreamInfo(String streamName) {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(StreamConstants.TAG_STREAM_NAME, streamName);
            if (mSocket != null && mSocket.connected()) {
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
//        requestWindowFeature(Window.FEATURE_NO_TITLE);
//        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);

        overridePendingTransition(0, 0);
        //binding on resume not to having leaked service connection
        /*mLiveVideoBroadcasterServiceIntent = new Intent(this, LiveVideoBroadcaster.class);
        //this makes service do its job until done
        startService(mLiveVideoBroadcasterServiceIntent);*/
        setContentView(R.layout.activity_publish);
        ButterKnife.bind(this);
//        initNetworkMonitor();
        cameraViewRenderer = findViewById(R.id.camera_view_renderer);
        pipViewRenderer = findViewById(R.id.pip_view_renderer);
        zegoPreviewView = findViewById(R.id.zego_preview_view);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        Constants.isInStream = true;
        appUtils = new AppUtils(this);
        dbHelper = DBHelper.getInstance(this);
        gestureScanner = new GestureDetector(this, this);
        Intent intent = getIntent();
        if (intent.hasExtra(Constants.TAG_FROM)) {
            from = intent.getStringExtra(Constants.TAG_FROM);
        }
        title = intent.getStringExtra(StreamConstants.TAG_TITLE);
        streamName = intent.getStringExtra(StreamConstants.TAG_STREAM_NAME);
        streamLink = intent.getStringExtra(StreamConstants.TAG_INVITE_LINK);
        streamMode = intent.getStringExtra(StreamConstants.TAG_MODE);
        streamToken = intent.getStringExtra(StreamConstants.TAG_STREAM_TOKEN);
        lensFacing = intent.getIntExtra(StreamConstants.TAG_LENS_FACING, lensFacing);
        ArrayList<String> hashTags = intent.getStringArrayListExtra(StreamConstants.TAG_HASHTAGS);
        if (hashTags != null) {
            selectedHashTags = hashTags;
        }

        if (intent.hasExtra(StreamConstants.TAG_GROUP_MEMBERS)) {
            List<ProfileResponse> members = (List<ProfileResponse>) intent.getSerializableExtra(StreamConstants.TAG_GROUP_MEMBERS);
            if (members != null) {
                selectedMutual = members;
            }
            ArrayList<String> memberIds = intent.getStringArrayListExtra(StreamConstants.TAG_GROUP_MEMBERS_ID);
            if (memberIds != null) {
                selectedIds = new ArrayList<>();
                for (String memberId : memberIds) {
                    if (!TextUtils.isEmpty(memberId) && !",".equals(memberId.trim())) {
                        selectedIds.add(memberId.trim());
                    }
                }
            }
        }
        if (TextUtils.isEmpty(streamMode)) {
            streamMode = StreamConstants.TAG_PUBLIC;
        }
        intent.putExtra(CallActivity.EXTRA_CAPTURETOTEXTURE_ENABLED, true);
        intent.putExtra(CallActivity.EXTRA_VIDEO_FPS, 30);
        intent.putExtra(CallActivity.EXTRA_VIDEO_BITRATE, 1500);
        intent.putExtra(CallActivity.EXTRA_CAPTURETOTEXTURE_ENABLED, true);
        intent.putExtra(CallActivity.EXTRA_DATA_CHANNEL_ENABLED, enableDataChannel);

        if (TextUtils.isEmpty(streamName)) {
            Log.e(TAG, "onCreate: stream name is missing");
            App.makeToast(getString(R.string.something_went_wrong_try_again));
            Constants.isInStream = false;
            finish();
            return;
        }

        // If running on Android 6 (Marshmallow) and later, check to see if the necessary permissions
        // have been granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!hasPermissions(this, getRequiredPermissions())) {
                ActivityCompat.requestPermissions(this, getRequiredPermissions(), PERMISSIONS_REQUEST_CODE);
                return;
            }
        }
        mPermissionsGranted = true;
        startPublishSession(intent);
    }

    private boolean publishSessionStarted = false;

    private void startPublishSession(Intent intent) {
        if (publishSessionStarted) {
            return;
        }
        publishSessionStarted = true;
        final Intent sessionIntent = intent;
        mainHandler.post(() -> {
            if (isFinishing()) {
                return;
            }
            initView();
            initSocket();
            mainHandler.postDelayed(() -> {
                if (isFinishing()) {
                    return;
                }
                initializeWebRtc(sessionIntent);
                initDeferredStreamUi();
            }, 150);
        });
    }

    private void initializeWebRtc(Intent intent) {
        if (zegoLiveManager != null && isLivePublishing()) {
            return;
        }
        if (TextUtils.isEmpty(streamName)) {
            Log.e(TAG, "initializeWebRtc: stream name is missing");
            App.makeToast(getString(R.string.something_went_wrong_try_again));
            Constants.isInStream = false;
            finish();
            return;
        }
        if (!Constants.isZegoLiveEnabled()) {
            Log.e(TAG, "initializeWebRtc: ZEGOCLOUD credentials are missing");
            App.makeToast(getString(R.string.something_went_wrong));
            Constants.isInStream = false;
            finish();
            return;
        }
        if (zegoPreviewView == null) {
            zegoPreviewView = findViewById(R.id.zego_preview_view);
        }
        setLoadingLay(GONE);
        zegoLiveManager = ZegoLiveManager.getInstance();
        boolean useFrontCamera = lensFacing == Camera.CameraInfo.CAMERA_FACING_FRONT;
        mainHandler.post(() -> {
            if (isFinishing() || zegoLiveManager == null) {
                return;
            }
            zegoLiveManager.startPublishing(getApplication(), zegoPreviewView, streamName,
                    useFrontCamera, new ZegoLiveManager.LiveCallback() {
                        @Override
                        public void onPublishStarted(String streamId) {
                            PublishActivity.this.onPublishStarted(streamId);
                        }

                        @Override
                        public void onPublishStopped(String streamId) {
                            PublishActivity.this.onPublishFinished(streamId);
                        }

                        @Override
                        public void onPlayStarted(String streamId) {
                        }

                        @Override
                        public void onPlayEnded(String streamId) {
                        }

                        @Override
                        public void onError(int errorCode, String message) {
                            Log.e(TAG, "ZEGOCLOUD publish error " + errorCode + ": " + message);
                            if (!publishSignalled && !isFinishing()) {
                                App.makeToast(getString(R.string.something_went_wrong_try_again));
                            }
                        }
                    });
            setLoadingLay(GONE);
            if (transparentCover != null) {
                transparentCover.setVisibility(GONE);
            }
            hideProgress();
            ensureControlsAboveCamera();
            startPublishConnection();
        });
    }

    private boolean isLivePublishing() {
        return zegoLiveManager != null && zegoLiveManager.isPublishing();
    }

    private void startPublishConnection() {
        reconnectionHandler.removeCallbacks(reconnectionRunnable);
        reconnectionHandler.postDelayed(reconnectionRunnable, RECONNECTION_PERIOD_MLS);
    }

    private void stopPublishConnection() {
        reconnectionHandler.removeCallbacks(reconnectionRunnable);
    }


    public void initView() {
        setupStreamControls();
        setupStopConfirmOverlay();
        setupInlineMenu();
        ensureControlsAboveCamera();
        hideProgress();
        mainHandler.postDelayed(initViewHeavyRunnable, 400);
    }

    private void initViewHeavy() {
        if (isFinishing()) {
            return;
        }
        // Initialize the UI controls
        if (LocaleManager.isRTL()) {
            viewLay.setBackground(getResources().getDrawable(R.drawable.rounded_curve_rtl_bg));
        } else {
            viewLay.setBackground(getResources().getDrawable(R.drawable.rounded_curve_bg));
        }

        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayHeight = displayMetrics.heightPixels;
        displayWidth = displayMetrics.widthPixels;

        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.ABOVE, R.id.viewersLay);
        params.height = (int) (displayHeight * 0.4);
        commentsLay.setLayoutParams(params);

        setLoadingLay(VISIBLE);
        String userImage = GetSet.getUserImage();
        if (!TextUtils.isEmpty(userImage) && !TextUtils.isEmpty(userImage.trim())) {
            Glide.with(this)
                    .load(Constants.IMAGE_URL + userImage.trim())
                    .placeholder(R.drawable.avatar)
                    .error(R.drawable.avatar)
                    .thumbnail(0.1f)
                    .into(loadingImage);
        } else {
            loadingImage.setImageResource(R.drawable.avatar);
        }

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        rvViewers.setLayoutManager(linearLayoutManager);
        viewerListAdapter = new ViewerListViewAdapter(this, viewersList);
        rvViewers.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        rvViewers.setAdapter(viewerListAdapter);
        rvViewers.setHasFixedSize(true);
        viewerListAdapter.notifyDataSetChanged();

        commentsAdapter = new CommentsAdapter(this, commentList);
        CustomLayoutManager commentLayoutManager = new CustomLayoutManager(this);
        commentLayoutManager.setScrollEnabled(false);
        rvComments.setLayoutManager(commentLayoutManager);
        rvComments.setAdapter(commentsAdapter);
        commentsAdapter.notifyDataSetChanged();

        transparentCover.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return gestureScanner.onTouchEvent(event);
            }
        });
        ensureControlsAboveCamera();
    }

    private void setupInlineMenu() {
        mainHandler.postDelayed(this::prepareInlineMenuDialog, 600);
    }

    private void prepareInlineMenuDialog() {
        if (inlineMenuPrepared || isFinishing()) {
            return;
        }
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_inline_broadcast_menu, null, false);
        inlineMenuDialog = new Dialog(this, R.style.OverlayDialog);
        inlineMenuDialog.setContentView(content);
        inlineMenuDialog.setCancelable(true);
        if (inlineMenuDialog.getWindow() != null) {
            inlineMenuDialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            inlineMenuDialog.getWindow().setGravity(Gravity.BOTTOM);
        }

        inlineMenuDialogTitle = content.findViewById(R.id.inlineMenuTitle);
        AppCompatTextView hideChat = content.findViewById(R.id.inlineMenuHideChat);
        AppCompatTextView close = content.findViewById(R.id.inlineMenuClose);
        View root = content.findViewById(R.id.inlineMenuRoot);

        if (root != null) {
            root.setOnClickListener(v -> hideInlineMenu());
        }
        if (hideChat != null) {
            hideChat.setOnClickListener(v -> {
                hideInlineMenu();
                if (bottomLay != null && bottomLay.getVisibility() == VISIBLE) {
                    slideDownAnim();
                }
            });
        }
        if (close != null) {
            close.setOnClickListener(v -> hideInlineMenu());
        }
        inlineMenuPrepared = true;
        updateInlineMenuTitle();
    }

    private void updateInlineMenuTitle() {
        if (inlineMenuDialogTitle != null) {
            inlineMenuDialogTitle.setText(!TextUtils.isEmpty(title) ? title : getString(R.string.broadcast_details));
        }
    }

    private boolean isInlineMenuShowing() {
        return inlineMenuDialog != null && inlineMenuDialog.isShowing();
    }

    private void showInlineMenu() {
        if (isFinishing() || stopInProgress) {
            return;
        }
        if (!inlineMenuPrepared) {
            prepareInlineMenuDialog();
        }
        updateInlineMenuTitle();
        if (inlineMenuDialog != null && !inlineMenuDialog.isShowing()) {
            inlineMenuDialog.show();
        }
    }

    private void hideInlineMenu() {
        if (inlineMenuDialog != null && inlineMenuDialog.isShowing()) {
            inlineMenuDialog.dismiss();
        }
    }

    private void setupStreamControls() {
        if (btnStopBroadCast == null) {
            return;
        }
        btnStopBroadCast.setOnTouchListener(null);
        btnStopBroadCast.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            mainHandler.postAtFrontOfQueue(this::stopBroadcastImmediately);
        });
        btnDetail.setOnClickListener(v -> mainHandler.postAtFrontOfQueue(this::showInlineMenu));
        viewLay.setOnClickListener(v -> {
            hideProgress();
            ensureViewersDialogInitialized();
            if (bottomCommentsDialog != null && !bottomCommentsDialog.isShowing()) {
                bottomCommentsDialog.show();
            }
        });
    }

    private void fireStopStreamApiAsync() {
        if (isBroadCastStopped || streamName == null) {
            return;
        }
        isBroadCastStopped = true;
        final Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put(Constants.TAG_NAME, streamName);
        executor.execute(() -> {
            try {
                apiInterface.stopStream(map).execute();
            } catch (Exception e) {
                Log.e(TAG, "fireStopStreamApiAsync: " + e.getMessage());
            }
        });
    }

    private void stopBroadcastImmediately() {
        if (stopInProgress || isFinishing()) {
            return;
        }
        stopInProgress = true;
        stoppedStream = true;
        Constants.isInStream = false;

        stopPublishConnection();
        stopTimer();
        stopNetworkMonitoring();
        handler.removeCallbacks(imageUpload);
        handler.removeCallbacks(connectionRunnable);
        reconnectionHandler.removeCallbacks(reconnectionRunnable);
        mainHandler.removeCallbacks(initViewHeavyRunnable);
        hideStopConfirmOverlay();
        hideInlineMenu();
        if (inlineMenuDialog != null) {
            inlineMenuDialog.dismiss();
            inlineMenuDialog = null;
            inlineMenuPrepared = false;
        }
        if (bottomDialog != null && bottomDialog.isShowing()) {
            bottomDialog.dismiss();
        }
        hideProgress();

        if (isStreamStarted) {
            resultCode = RESULT_OK;
        }
        fireStopStreamApiAsync();
        detachStreamSocketAsync();
        releaseWebRtcResources();
        setResult(resultCode);
        finish();
        overridePendingTransition(0, 0);
    }

    private void releaseWebRtcResources() {
        if (webRtcReleased) {
            return;
        }
        webRtcReleased = true;
        if (zegoLiveManager != null) {
            try {
                zegoLiveManager.stop();
            } catch (Exception e) {
                Log.e(TAG, "releaseWebRtcResources: " + e.getMessage());
            }
            zegoLiveManager = null;
        }
        if (webRTCClient != null) {
            try {
                webRTCClient.stopStream();
            } catch (Exception e) {
                Log.e(TAG, "releaseWebRtcResources: " + e.getMessage());
            }
            webRTCClient = null;
        }
    }

    private void detachStreamSocketAsync() {
        final Socket socket = mSocket;
        mSocket = null;
        if (socketIO != null) {
            socketIO.setSocketEvents(null);
            socketIO = null;
        }
        if (socket == null) {
            return;
        }
        executor.execute(() -> {
            try {
                socket.off(Socket.EVENT_CONNECT, onConnect);
                socket.off(StreamConstants.TAG_MESSAGE_RECEIVED, _msgReceived);
                socket.off(StreamConstants.TAG_MESSAGE_RECEIVED, _subscriberLeft);
                socket.off(StreamConstants.TAG_STREAM_INFO, _streamInfo);
                socket.off(StreamConstants.TAG_STREAM_BLOCKED, _streamBlocked);
                socket.off(StreamConstants.TAG_RECEIVER_STICKERS, stickerReceived);
                socket.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "detachStreamSocketAsync: " + e.getMessage());
            }
        });
    }

    private void setupStopConfirmOverlay() {
        if (stopConfirmLay == null) {
            return;
        }
        stopConfirmLay.setVisibility(GONE);
        if (btnStopConfirmNo != null) {
            btnStopConfirmNo.setOnClickListener(v -> hideStopConfirmOverlay());
        }
        if (btnStopConfirmYes != null) {
            btnStopConfirmYes.setOnClickListener(v -> {
                hideStopConfirmOverlay();
                mainHandler.postAtFrontOfQueue(this::stopBroadcastImmediately);
            });
        }
    }

    private void showStopConfirmOverlay() {
        if (isFinishing() || stopInProgress || stopConfirmLay == null) {
            return;
        }
        hideProgress();
        mainHandler.postAtFrontOfQueue(() -> {
            if (isFinishing() || stopInProgress || stopConfirmLay == null) {
                return;
            }
            stopConfirmLay.setVisibility(VISIBLE);
            stopConfirmLay.bringToFront();
        });
    }

    private void hideStopConfirmOverlay() {
        if (stopConfirmLay != null) {
            stopConfirmLay.setVisibility(GONE);
        }
    }

    private void ensureViewersDialogInitialized() {
        if (bottomCommentsDialog != null || isFinishing()) {
            return;
        }
        initBottomViewersDialog();
    }

    private void ensureGiftsDialogInitialized() {
        if (bottomGiftsDialog != null || isFinishing()) {
            return;
        }
        initBottomGiftDialog();
    }

    private void ensureHashTagsDialogInitialized() {
        if (bottomHashTagsDialog != null || isFinishing()) {
            return;
        }
        initBottomHashTagDialog();
    }

    private void ensureControlsAboveCamera() {
        if (cameraViewRenderer != null) {
            cameraViewRenderer.setClickable(false);
            cameraViewRenderer.setFocusable(false);
        }
        if (pipViewRenderer != null) {
            pipViewRenderer.setClickable(false);
            pipViewRenderer.setFocusable(false);
        }
        if (btnStopBroadCast != null) {
            btnStopBroadCast.setClickable(true);
            btnStopBroadCast.setEnabled(true);
        }
        if (btnDetail != null) {
            btnDetail.setClickable(true);
            btnDetail.setEnabled(true);
        }
        if (bottomLay != null) {
            bottomLay.bringToFront();
        }
        if (loadingLay != null) {
            loadingLay.bringToFront();
        }
        if (initializeLay != null) {
            initializeLay.bringToFront();
        }
        if (stopConfirmLay != null) {
            stopConfirmLay.bringToFront();
        }
    }

    private void initDeferredStreamUi() {
        if (isFinishing()) {
            return;
        }
        startNetworkMonitoring();
    }

    private final Runnable networkCheckRunnable = new Runnable() {
        @Override
        public void run() {
            if (isFinishing()) {
                return;
            }
            executor.execute(() -> {
                final boolean isFast = isConnectedFast(getApplicationContext());
                runOnUiThread(() -> connectionStatus = isFast);
            });
            networkHandler.postDelayed(this, 10000);
        }
    };

    private void startNetworkMonitoring() {
        networkHandler.removeCallbacks(networkCheckRunnable);
        networkHandler.postDelayed(networkCheckRunnable, 10000);
    }

    private void stopNetworkMonitoring() {
        networkHandler.removeCallbacks(networkCheckRunnable);
    }

    private boolean connectionStatus;

    @Deprecated
    public void backgroundInNetWorkSpeed() {
        startNetworkMonitoring();
    }

    private NetworkInfo getNetworkInfo(Context context){
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        return cm.getActiveNetworkInfo();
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
                    return false; // ~ 50-100 kbps
                case NETWORK_TYPE_CDMA:
                    return false; // ~ 14-64 kbps
                case NETWORK_TYPE_EDGE:
                    return false; // ~ 50-100 kbps
                case NETWORK_TYPE_EVDO_0:
                    return true; // ~ 400-1000 kbps
                case NETWORK_TYPE_EVDO_A:
                    return true; // ~ 600-1400 kbps
                case NETWORK_TYPE_GPRS:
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



    private void initNetworkMonitor() {
        networkMonitor = NetworkMonitor.getInstance();
        networkMonitor.startMonitoring(this);
        networkMonitor.addObserver(new NetworkMonitor.NetworkObserver() {
            @Override
            public void onConnectionTypeChanged(NetworkMonitorAutoDetect.ConnectionType connectionType) {
                Log.d(TAG, "onConnectionTypeChanged: " + connectionType.name());
//                App.makeToast(connectionType.name());
            }
        });
    }

    private void initBottomDetailsDialog() {
        if (bottomDialog != null || isFinishing()) {
            return;
        }
        bindBottomDetailsDialog(getLayoutInflater().inflate(R.layout.dialog_bottom_details, null));
    }

    private void bindBottomDetailsDialog(View inflatedSheet) {
        bottomSheet = inflatedSheet;
        bottomDialog = new BottomSheetDialog(this, R.style.Bottom_StreamDialog); // Style here
        bottomDialog.setContentView(bottomSheet);
        bottomDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {

            }
        });

        bottomFirstLay = bottomSheet.findViewById(R.id.bottomFirstLay);
        bottomDeleteLay = bottomSheet.findViewById(R.id.bottomDeleteLay);
        liveCountLay = bottomSheet.findViewById(R.id.liveCountLay);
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
        bottomGiftDetailsLay = bottomSheet.findViewById(R.id.bottomGiftDetailsLay);
        bottomInternalShareLay = bottomSheet.findViewById(R.id.bottomInternalShareLay);
        bottomExternalShareLay = bottomSheet.findViewById(R.id.bottomExternalShareLay);

        if (LocaleManager.isRTL()) {
            liveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg_rtl));
            liveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg_rtl));
        } else {
            liveTxtLay.setBackground(getResources().getDrawable(R.drawable.live_status_bg));
            liveCountLay.setBackground(getResources().getDrawable(R.drawable.live_count_bg));
        }

        bottomStreamTitle.setText(title);
        bottomDeleteLay.setVisibility(GONE);
        bottomReportLay.setVisibility(GONE);
        chatHideLay.setVisibility(VISIBLE);
        bottomUserLay.setVisibility(GONE);
        bottomInternalShareLay.setVisibility(GONE);
        bottomExternalShareLay.setVisibility(GONE);

        bottomDetailsLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                ensureViewersDialogInitialized();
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
                ensureHashTagsDialogInitialized();
                if (bottomHashTagsDialog != null && !bottomHashTagsDialog.isShowing()) {
                    bottomHashTagsDialog.show();
                }
            }
        });

        bottomGiftDetailsLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                ensureGiftsDialogInitialized();
                if (bottomGiftsDialog != null && !bottomGiftsDialog.isShowing()) {
                    bottomGiftsDialog.show();
                }
            }
        });

        chatHideLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                bottomDialog.dismiss();
                /* stickerImageBig.setVisibility(GONE);*/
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

        setHashTagUI(selectedHashTags);
    }

    private void setHashTagUI(List<String> hashTags) {
        if (hashTags == null || hashTagsLay == null || hashtagView == null || btnMoreHashTag == null) {
            return;
        }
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
            if (bottomHashTagView != null) {
                bottomHashTagView.setData(hashTags, new HashtagView.DataTransform<String>() {
                    @Override
                    public CharSequence prepare(String item) {
                        return getString(R.string.hash_symbol) + item;
                    }
                });
            }
        } else {
            hashTagsLay.setVisibility(GONE);
        }
    }

    private void initSocket() {
        socketIO = new SocketIO(PublishActivity.this);
        mSocket = socketIO.getInstance();
        if (mSocket == null) {
            Log.e(TAG, "initSocket: socket instance is null");
            return;
        }
        socketIO.setSocketEvents(PublishActivity.this);
        mSocket.off(Socket.EVENT_CONNECT, onConnect);
        mSocket.on(Socket.EVENT_CONNECT, onConnect);
        mSocket.on(StreamConstants.TAG_STREAM_BLOCKED, _streamBlocked);
        mSocket.on(StreamConstants.TAG_MESSAGE_RECEIVED, _msgReceived);
        //  mSocket.on(StreamConstants.TAG_RECEIVER_STICKERS, stickerReceived);
        mSocket.on(StreamConstants.TAG_SUBSCRIBER_LEFT, _subscriberLeft);
        mSocket.on(StreamConstants.TAG_STREAM_INFO, _streamInfo);
        mSocket.on(StreamConstants.TAG_STREAM_BLOCKED, _streamBlocked);
        if (!mSocket.connected()) {
            mSocket.connect();
        }

    }

    @Override
    public void onPlayStarted(String streamId) {
        Log.w(getClass().getSimpleName(), "onPlayStarted");
    }

    @Override
    public void onPublishStarted(String streamId) {
        Log.v(TAG, "onPublishStarted: " + streamId);
        publishSignalled = true;
        stopPublishConnection();
        AppRTCAudioManager streamAudioManager = webRTCClient != null ? webRTCClient.getAudioManager() : null;
        if (streamAudioManager != null) {
            if (streamAudioManager.hasWiredHeadset()) {
                streamAudioManager.setDefaultAudioDevice(AppRTCAudioManager.AudioDevice.WIRED_HEADSET);
            } else {
                streamAudioManager.setDefaultAudioDevice(AppRTCAudioManager.AudioDevice.SPEAKER_PHONE);
            }
        }
        beginLiveStream(streamLink != null ? streamLink : "");
        Task<ShortDynamicLink> shortLinkTask = appUtils.getStreamShareLink(streamLink);
        shortLinkTask.addOnCompleteListener(PublishActivity.this, new OnCompleteListener<ShortDynamicLink>() {
            @Override
            public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                Log.v(TAG, "onPublishStarted: " + task.isSuccessful() + ", streamlink " + streamLink);
                if (task.isSuccessful() && task.getResult() != null && task.getResult().getShortLink() != null) {
                    inviteApiLink = "" + task.getResult().getShortLink();
                    inviteSocketLink = GetSet.getName() + " " + getString(R.string.stream_share_description) + " " + inviteApiLink;
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Log.w(TAG, "onPublishStarted: dynamic link error, using original stream link: " + e.getMessage());
            }
        });

    }

    private boolean liveStreamInitialized = false;

    private void beginLiveStream(String shareLink) {
        if (isFinishing()) {
            return;
        }
        if (TextUtils.isEmpty(shareLink)) {
            shareLink = streamLink != null ? streamLink : "";
        }
        if (liveStreamInitialized) {
            inviteApiLink = shareLink;
            inviteSocketLink = GetSet.getName() + " " + getString(R.string.stream_share_description) + " " + shareLink;
            return;
        }
        liveStreamInitialized = true;
        inviteApiLink = shareLink;
        inviteSocketLink = GetSet.getName() + " " + getString(R.string.stream_share_description) + " " + shareLink;
        setLoadingLay(GONE);
        transparentCover.setVisibility(GONE);
        hideProgress();
        stopPublishConnection();
        reconnectionHandler.removeCallbacks(reconnectionRunnable);
        ensureControlsAboveCamera();
        updateInlineMenuTitle();
        resultCode = RESULT_OK;
        initStream();
    }

    @Override
    public void onDisconnected(String streamId) {
        Log.e(TAG, "onDisconnected: " + streamId);
    }

    @Override
    public void onPublishFinished(String streamId) {
        Log.w(TAG, "onPublishFinished: " + streamId);
        if (stoppedStream || stopInProgress || isFinishing()) {
            return;
        }
        startPublishConnection();
    }

    @Override
    public void onPlayFinished(String streamId) {
        Log.w(getClass().getSimpleName(), "onPlayFinished");
    }

    @Override
    public void noStreamExistsToPlay(String streamId) {
        Log.w(getClass().getSimpleName(), "noStreamExistsToPlay");
        finish();
    }

    @Override
    public void streamIdInUse(String streamId) {
        Log.w(getClass().getSimpleName(), "streamIdInUse");
    }

    @Override
    public void onIceConnected(String streamId) {
        stopPublishConnection();
    }

    @Override
    public void onIceDisconnected(String streamId) {

    }

    @Override
    public void onPeerConnectionClosed(String streamId) {

    }

    @Override
    public void onTrackList(String[] tracks) {

    }

    @Override
    public void onBitrateMeasurement(String streamId, int targetBitrate, int videoBitrate, int audioBitrate) {
        Log.d(TAG, "onBitrateMeasurement: " + streamId + ", " + targetBitrate + ", " + videoBitrate + ", " + audioBitrate);
    }

    @Override
    public void onStreamInfoList(String streamId, ArrayList<StreamInfo> streamInfoList) {

    }

    @Override
    public void onError(String description, String streamId) {
        Log.e(TAG, "onError: " + description);
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!isFinishing() && !stoppedStream) {
                    App.makeToast(getString(R.string.something_went_wrong_try_again));
                }
            }
        });
    }

    @Override
    public void onSignalChannelClosed(WebSocket.WebSocketConnectionObserver.WebSocketCloseNotification code, String streamId) {

    }

    @Override
    public void onBufferedAmountChange(long previousAmount, String dataChannelLabel) {

    }

    @Override
    public void onStateChange(DataChannel.State state, String dataChannelLabel) {
        Log.d(TAG, "onStateChange: " + state + ", " + dataChannelLabel);
    }

    @Override
    public void onMessage(DataChannel.Buffer buffer, String dataChannelLabel) {

    }

    @Override
    public void onMessageSent(DataChannel.Buffer buffer, boolean successful) {

    }

    private void attempt2Reconnect() {
        Log.w(getClass().getSimpleName(), "Attempt2Reconnect called");
        if (isLivePublishing() || publishSignalled || stoppedStream || isFinishing()) {
            return;
        }
        initializeWebRtc(getIntent());
    }

    // This method is called when the audio manager reports audio device change,
    // e.g. from wired headset to speakerphone.
    private void onAudioManagerDevicesChanged(
            final AppRTCAudioManager.AudioDevice device, final Set<AppRTCAudioManager.AudioDevice> availableDevices) {
        Log.d(TAG, "onAudioManagerDevicesChanged: " + availableDevices + ", "
                + "selected: " + device);
        // TODO(henrika): add callback handler.
    }

    public void stopAudioManager() {
        // WebRTCClient owns and stops the audio manager when the stream is released.
    }

    public void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        stopNetworkMonitoring();
    }

    public void triggerStopRecording() {
        mainHandler.postAtFrontOfQueue(this::stopBroadcastImmediately);
    }

    private void setLoadingLay(int visiblity) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                loadingLay.setVisibility(visiblity);
                initializeLay.setVisibility(visiblity);
            }
        });
    }

    private void initVideoFrameListener() {

    }

    @Override
    protected void onStart() {
        super.onStart();
        //this lets activity bind
//        bindService(mLiveVideoBroadcasterServiceIntent, mConnection, 0);
    }

    private void refreshGallery(File file) {
        Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
        mediaScanIntent.setData(Uri.fromFile(file));
        sendBroadcast(mediaScanIntent);
    }

    public static String convertBitmapToString(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOS = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, byteArrayOS);
        return Base64.encodeToString(byteArrayOS.toByteArray(), Base64.DEFAULT);

    }

    private void initStream() {
        startTime = 0;
        timer = new Timer();
        timer.scheduleAtFixedRate(timerTask, 0, SECONDS_INTERVAL);
        registerStreamWithServer();
        if (selectedMutual == null || selectedMutual.isEmpty()) {
            return;
        }
        final String shareMessage = inviteSocketLink;
        executor.execute(() -> {
            for (ProfileResponse profileResponse : selectedMutual) {
                if (profileResponse != null && !stopInProgress) {
                    sendChat(shareMessage, Constants.TAG_LIVE, profileResponse);
                }
            }
        });
    }

    private void registerStreamWithServer() {
        startStream();
    }

    private void onStreamRegistered() {
        publishStream();
        handler.postDelayed(() -> {
            if (pendingPublishStream) {
                publishStream();
            }
        }, 2000);
        handler.post(imageUpload);
        RecentStreamEvent streamEvent = new RecentStreamEvent();
        streamEvent.setUserId(GetSet.getUserId());
        EventBus.getDefault().post(streamEvent);
    }

    private void retryStartStreamRegistration() {
        if (startStreamAttempts >= MAX_START_STREAM_ATTEMPTS || isFinishing() || stopInProgress) {
            return;
        }
        startStreamAttempts++;
        handler.postDelayed(this::startStream, 3000);
    }

    private void sendChat(String shareMessage, String streamType, ProfileResponse profileResponse) {
        try {
            long unixStamp = System.currentTimeMillis() / 1000L;
            String utcTime = AppUtils.getCurrentUTCTime(this);
            String messageId = GetSet.getUserId() + unixStamp;
            String msg = "";
            msg = shareMessage;
            String chatId = GetSet.getUserId() + profileResponse.getUserId();

            ChatResponse chatResponse = new ChatResponse();
            chatResponse.setChatId(chatId);
            chatResponse.setType(Constants.TAG_SEND_CHAT);
            chatResponse.setUserId(GetSet.getUserId());
            chatResponse.setUserName(GetSet.getName());
            chatResponse.setUserImage(GetSet.getUserImage());
            chatResponse.setReceiverId(profileResponse.getUserId());
            chatResponse.setMessageType(streamType);
            chatResponse.setMessageEnd(Constants.TAG_SEND);
            chatResponse.setMessage(msg);
            chatResponse.setMessageId(messageId);
            chatResponse.setChatTime(utcTime);
            chatResponse.setReceivedTime(AppUtils.getCurrentUTCTime(App.getInstance()));
            chatResponse.setChatType(Constants.TAG_USER_CHAT);
            chatResponse.setDeliveryStatus(Constants.TAG_SEND);
            chatResponse.setThumbnail("");
            chatResponse.setProgress("");

            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, chatResponse.getType());
            json.put(Constants.TAG_RECEIVER_ID, chatResponse.getReceiverId());
            json.put(Constants.TAG_USER_ID, chatResponse.getUserId());
            json.put(Constants.TAG_USER_NAME, chatResponse.getUserName());
            json.put(Constants.TAG_USER_IMAGE, chatResponse.getUserImage());
            json.put(Constants.TAG_CHAT_ID, chatResponse.getChatId());
            json.put(Constants.TAG_CHAT_TYPE, chatResponse.getChatType());
            json.put(Constants.TAG_MSG_TYPE, chatResponse.getMessageType());
            json.put(Constants.TAG_MESSAGE_END, chatResponse.getMessageEnd());
            json.put(Constants.TAG_MESSAGE, AppUtils.encryptMessage(chatResponse.getMessage()));
            json.put(Constants.TAG_MSG_ID, chatResponse.getMessageId());
            json.put(Constants.TAG_CHAT_TIME, chatResponse.getChatTime());
            json.put(Constants.TAG_THUMBNAIL, chatResponse.getThumbnail());
            Logging.i(TAG, "sendChat: " + json);
            AppWebSocket.getInstance(this).send(json.toString());

            /*Add receiver info in DB*/
            chatResponse.setUserId(profileResponse.getUserId());
            chatResponse.setUserName(profileResponse.getName());
            chatResponse.setUserImage(profileResponse.getUserImage());
            dbHelper.addMessage(chatResponse);
            dbHelper.addRecentMessage(chatResponse);
        } catch (JSONException e) {
            Logging.e(TAG, "sendChat: " + e.getMessage());
        }


    }

    @Override
    public void onBackPressed() {
        showStopConfirmOverlay();
    }

    /**
     * Android Activity lifecycle methods
     */
    @Override
    protected void onResume() {
        super.onResume();
        hideProgress();
        ensureControlsAboveCamera();
        // If running on Android 6 (Marshmallow) or above, check to see if the necessary permissions
        // have been granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            mPermissionsGranted = hasPermissions(this, getRequiredPermissions());
        } else
            mPermissionsGranted = true;

        if (socketIO != null) {
            socketIO.setSocketEvents(PublishActivity.this);
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        if (!isConnected) {
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (socketIO != null) {
            socketIO.setSocketEvents(null);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);

        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE || newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
//            mLiveVideoBroadcaster.setDisplayOrientation();
        }

    }

    @Override
    protected void onDestroy() {
        stopPublishConnection();
        stopTimer();
        stopNetworkMonitoring();
        handler.removeCallbacks(imageUpload);
        handler.removeCallbacks(connectionRunnable);
        reconnectionHandler.removeCallbacks(reconnectionRunnable);
        mainHandler.removeCallbacks(initViewHeavyRunnable);
        hideStopConfirmOverlay();
        hideInlineMenu();
        if (inlineMenuDialog != null) {
            inlineMenuDialog.dismiss();
            inlineMenuDialog = null;
            inlineMenuPrepared = false;
        }
        detachStreamSocketAsync();
        releaseWebRtcResources();
        Constants.isInStream = false;
        super.onDestroy();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mAutoFocusDetector != null)
            mAutoFocusDetector.onTouchEvent(event);

        return super.onTouchEvent(event);
    }

    public void startStream() {
        if (!NetworkReceiver.isConnected()) {
            handler.postDelayed(() -> {
                if (!isStreamStarted && !isFinishing() && !stopInProgress) {
                    startStream();
                }
            }, 3000);
            return;
        }
        if (NetworkReceiver.isConnected()) {
            Map<String, String> map = new HashMap<>();
            map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
            map.put(StreamConstants.TAG_TITLE, title);
            map.put(StreamConstants.TAG_NAME, streamName);
            map.put(StreamConstants.TAG_MODE, streamMode);
            map.put(StreamConstants.TAG_INVITE_LINK, inviteApiLink != null ? inviteApiLink : "");
            map.put(Constants.TAG_TYPE, Constants.TAG_LIVE);
            if (selectedHashTags != null && selectedHashTags.size() > 0)
                map.put(StreamConstants.TAG_HASHTAGS, TextUtils.join(",", selectedHashTags));
            if (selectedIds != null && selectedIds.size() > 0)
                map.put(StreamConstants.TAG_GROUP_MEMBERS, TextUtils.join(",", selectedIds));
            map.put(StreamConstants.TAG_RECORDING, "" + true);

            Log.e(TAG, "startStream: " + new Gson().toJson(map));
            Call<StartStreamResponse> call3 = apiInterface.startStream(map);
            call3.enqueue(new Callback<StartStreamResponse>() {
                @Override
                public void onResponse(Call<StartStreamResponse> call, Response<StartStreamResponse> response) {
                    Log.e("publishTask", " startstream api response " + response.isSuccessful());
                    if (response.isSuccessful() && response.body() != null) {
                        StartStreamResponse streamResponse = response.body();
                        if (Constants.TAG_TRUE.equals(streamResponse.getStatus())) {
                            hideProgress();
                            isStreamStarted = true;
                            startStreamAttempts = 0;
                            onStreamRegistered();
                            if (StreamConstants.TAG_PRIVATE.equals(streamMode)
                                    && selectedIds != null && !selectedIds.isEmpty()) {
                                shareStream();
                            }
                        } else {
                            Log.e(TAG, "startStream rejected: " + new Gson().toJson(streamResponse));
                            retryStartStreamRegistration();
                            if (startStreamAttempts >= MAX_START_STREAM_ATTEMPTS) {
                                App.makeToast(getString(R.string.something_went_wrong));
                                if (!publishSignalled && !isLivePublishing()) {
                                    stopBroadcastImmediately();
                                }
                            }
                        }
                    } else {
                        retryStartStreamRegistration();
                        if (startStreamAttempts >= MAX_START_STREAM_ATTEMPTS) {
                            App.makeToast(getString(R.string.something_went_wrong_try_again));
                            if (!publishSignalled && !isLivePublishing()) {
                                stopBroadcastImmediately();
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<StartStreamResponse> call, Throwable t) {
                    Log.e("publishTask", " failure " + t.getMessage());
                    Log.e(TAG, "onFailure: " + t.getMessage());
                    retryStartStreamRegistration();
                    if (startStreamAttempts >= MAX_START_STREAM_ATTEMPTS) {
                        App.makeToast(getString(R.string.something_went_wrong_try_again));
                        call.cancel();
                        if (!publishSignalled && !isLivePublishing()) {
                            stopBroadcastImmediately();
                        }
                    }
                }
            });
        }
    }

    public void stopStream() {
        if (NetworkReceiver.isConnected() && streamName != null) {
            if (!isBroadCastStopped) {
                isBroadCastStopped = true;
                Map<String, String> map = new HashMap<>();
                map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
                map.put(Constants.TAG_NAME, streamName);
                Log.d(TAG, "stopStream: "+map);
                Call<Map<String, String>> call3 = apiInterface.stopStream(map);
                call3.enqueue(new Callback<Map<String, String>>() {
                    @Override
                    public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                        hideProgress();
                        closeActivity();
                    }

                    @Override
                    public void onFailure(Call<Map<String, String>> call, Throwable t) {
                        hideProgress();
                        closeActivity();
                    }
                });
            }
        } else {
            closeActivity();
        }
    }

    private void closeActivity() {
        setResult(resultCode);
        finish();
    }

    public void shareStream() {
        if (NetworkReceiver.isConnected() && streamName != null) {
            Map<String, String> map = new HashMap<>();
            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
            map.put(Constants.TAG_NAME, streamName);
            map.put(Constants.TAG_USERS_LIST, TextUtils.join(",", selectedIds));
            map.put(Constants.TAG_TYPE, Constants.TAG_LIVE);
            Log.i(TAG, "shareStream: " + new Gson().toJson(map));
            Call<Map<String, String>> call = apiInterface.shareStreams(map);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {

                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {

                }
            });
        }
    }

    public void takeScreenShot() {
        mGLView.queueEvent(new Runnable() {
            @Override
            public void run() {
                EGL10 egl = (EGL10) EGLContext.getEGL();
                GL10 gl = (GL10) egl.eglGetCurrentContext().getGL();
                Bitmap bitmap = createBitmapFromGLSurface(0, 0, mGLView.getWidth(), mGLView.getHeight(), gl);
                /*StorageUtils.getInstance(PublishActivity.this).
                        saveToCacheDir(bitmap, "Temp_".concat("" + System.currentTimeMillis()).concat(".jpg"));*/
                if (bitmap != null) {
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                    byte[] imageBytes = stream.toByteArray();
                    uploadImage(imageBytes);
                }
            }
        });
    }

    // from other answer in this question
    private Bitmap createBitmapFromGLSurface(int x, int y, int w, int h, GL10 gl) {

        int bitmapBuffer[] = new int[w * h];
        int bitmapSource[] = new int[w * h];
        IntBuffer intBuffer = IntBuffer.wrap(bitmapBuffer);
        intBuffer.position(0);

        try {
            gl.glReadPixels(x, y, w, h, GL10.GL_RGBA, GL10.GL_UNSIGNED_BYTE, intBuffer);
            int offset1, offset2;
            for (int i = 0; i < h; i++) {
                offset1 = i * w;
                offset2 = (h - i - 1) * w;
                for (int j = 0; j < w; j++) {
                    int texturePixel = bitmapBuffer[offset1 + j];
                    int blue = (texturePixel >> 16) & 0xff;
                    int red = (texturePixel << 16) & 0x00ff0000;
                    int pixel = (texturePixel & 0xff00ff00) | red | blue;
                    bitmapSource[offset2 + j] = pixel;
                }
            }
        } catch (GLException e) {
            Log.e(TAG, "createBitmapFromGLSurface: " + e.getMessage(), e);
            return null;
        }

        return Bitmap.createBitmap(bitmapSource, w, h, Bitmap.Config.ARGB_8888);
    }

    public void uploadImage(byte[] imageBytes) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                /*Background Thread*/
                RequestBody requestFile = RequestBody.create(imageBytes, MediaType.parse("image/*"));
                MultipartBody.Part body = MultipartBody.Part.createFormData(StreamConstants.TAG_STREAM_IMAGE, streamName + ".jpeg", requestFile);
                RequestBody publisherId = RequestBody.create(GetSet.getUserId(), MediaType.parse("multipart/form-data"));
                RequestBody streamNameBody = RequestBody.create(streamName, MediaType.parse("multipart/form-data"));

                Call<Map<String, String>> call3 = apiInterface.uploadStreamImage(body, publisherId, streamNameBody);
                call3.enqueue(new Callback<Map<String, String>>() {
                    @Override
                    public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                        /*User Handler for UI Thread*/
                    }

                    @Override
                    public void onFailure(Call<Map<String, String>> call, Throwable t) {
                        call.cancel();
                        /*User Handler for UI Thread*/
                    }
                });
            }
        });
    }

    public void displaySticker(String sticker, Animation myAnim, boolean showDialog) {
        if (bottomLay.getVisibility() == VISIBLE) {

            if (stickerImageBig.isAnimating()) {
                stickerImageBig.pauseAnimation();
            }
            stickerImageBig.setVisibility(View.VISIBLE);

            stickerImageBig.startAnimation(myAnim);
            stickerImageBig.setAnimation(sticker + ".json");
            stickerImageBig.setImageAssetsFolder(AppUtils.SMILEY_PATH + sticker);
            stickerImageBig.setRepeatCount(1);
            stickerImageBig.playAnimation();
        }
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


    public void showProgress() {
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }


    public void hideProgress() {
        /*Enable touch options*/
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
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
        return false;
    }

    @Override
    public boolean onDoubleTap(MotionEvent motionEvent) {
        return false;
    }

    @Override
    public boolean onDoubleTapEvent(MotionEvent motionEvent) {
        Log.i(TAG, "onDoubleTapEvent: " + motionEvent.getAction());
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
//            onSwitchCamera();
            Log.e("onTouchEvent","-"+motionEvent.getAction());
            if (zegoLiveManager != null) {
                zegoLiveManager.switchCamera();
            }
            if (lensFacing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                lensFacing = Camera.CameraInfo.CAMERA_FACING_BACK;
            } else {
                lensFacing = Camera.CameraInfo.CAMERA_FACING_FRONT;
            }

        }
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
        animate.setFillAfter(true);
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

    public class CommentsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public final int VIEW_TYPE_JOIN = 0;
        public final int VIEW_TYPE_TEXT = 1;
        public final int VIEW_TYPE_GIFT = 2;
        public final int VIEW_TYPE_STICKER = 3;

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
                return new MyStickerHolder(view);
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
                new CountDownTimer(12000, 1000) { //(timer_duration, timer_interval)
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
            else if (viewHolder instanceof MyStickerHolder) {

                final MyStickerHolder holder = (MyStickerHolder) viewHolder;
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
                        .placeholder(R.drawable.gift)
                        .error(R.drawable.gift)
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

        public class MyStickerHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtUserName)
            TextView txtUserName;
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            public MyStickerHolder(View view) {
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
        anim.setDuration(FADE_DURATION);
        view.startAnimation(anim);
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
            Glide.with(context).load("" + viewer.getUserImage())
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

    private void closeConfirmDialog(String message) {
        showStopConfirmOverlay();
    }

    //
// Callback invoked in response to a call to ActivityCompat.requestPermissions() to interpret
// the results of the permissions request
//
    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[],
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != PERMISSIONS_REQUEST_CODE) {
            return;
        }
        if (hasPermissions(this, getRequiredPermissions())) {
            mPermissionsGranted = true;
            if (zegoLiveManager == null) {
                startPublishSession(getIntent());
            }
            return;
        }
        mPermissionsGranted = false;
        Constants.isInStream = false;
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.CAMERA)
                || ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.MODIFY_AUDIO_SETTINGS)
                || ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.RECORD_AUDIO)
                || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.BLUETOOTH_CONNECT))) {
            ActivityCompat.requestPermissions(this, getRequiredPermissions(), PERMISSIONS_REQUEST_CODE);
        } else {
            new AlertDialog.Builder(PublishActivity.this)
                    .setTitle(R.string.permission)
                    .setMessage(getString(R.string.app_doesnot_work_without_permissions))
                    .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            try {
                                Intent settingsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                settingsIntent.setData(Uri.parse("package:" + getApplicationContext().getPackageName()));
                                startActivity(settingsIntent);
                            } catch (ActivityNotFoundException e) {
                                Intent settingsIntent = new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
                                startActivity(settingsIntent);
                            }
                        }
                    })
                    .setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            finish();
                        }
                    })
                    .show();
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

    //    Utility method to check the status of a permissions request for an array of permission identifiers
    private static boolean hasPermissions(Context context, String[] permissions) {
        for (String permission : permissions)
            if (context.checkCallingOrSelfPermission(permission) != PackageManager.PERMISSION_GRANTED)
                return false;
        return true;
    }
}