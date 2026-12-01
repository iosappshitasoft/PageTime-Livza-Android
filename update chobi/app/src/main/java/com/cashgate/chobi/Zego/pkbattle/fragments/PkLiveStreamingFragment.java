package com.cashgate.chobi.Zego.pkbattle.fragments;


import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_MEDIA_AUDIO;
import static android.Manifest.permission.READ_MEDIA_IMAGES;
import static android.Manifest.permission.READ_MEDIA_VIDEO;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.content.Context.POWER_SERVICE;
import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;
import static com.cashgate.chobi.addon.livestream.external.utils.Constants.OneXOne;
import static com.cashgate.chobi.addon.livestream.external.utils.Constants.SITE_URL_NEW;
import static com.cashgate.chobi.addon.livestream.external.utils.Constants.TwoXTwo;
import static com.cashgate.chobi.utils.Constants.TAG_STREAM_HOST;
import android.Manifest.permission;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnClickListener;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.webkit.URLUtil;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AlertDialog.Builder;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.airbnb.lottie.LottieAnimationView;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.ConsumeResponseListener;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.ProductDetailsResponseListener;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchaseHistoryRecord;
import com.android.billingclient.api.PurchaseHistoryResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchaseHistoryParams;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.CommonFun;
import com.cashgate.chobi.LabeledCountTextView;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.Model.GiftList;
import com.cashgate.chobi.Zego.Model.LeaderBoardUser;
import com.cashgate.chobi.Zego.Model.PKUserObject;
import com.cashgate.chobi.Zego.Model.UserList;
import com.cashgate.chobi.Zego.StrokeTextView;
import com.cashgate.chobi.Zego.pkbattle.Adapter.ColorsAdapter;
import com.cashgate.chobi.Zego.pkbattle.Adapter.LeaderBoardAdapter;
import com.cashgate.chobi.Zego.pkbattle.Adapter.RoomRequestAdapter;
import com.cashgate.chobi.Zego.pkbattle.Adapter.SimpleRecyclerViewAdapter;
import com.cashgate.chobi.Zego.pkbattle.activity.LeaderBoardActivity;
//import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.PiPListener;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.SwipeLiveActivity;
import com.cashgate.chobi.Zego.pkbattle.activity.onCoHostClicked;
import com.cashgate.chobi.Zego.pkbattle.callbacks.JoinCoHost;
import com.cashgate.chobi.Zego.pkbattle.callbacks.RemoveEndList;
import com.cashgate.chobi.Zego.pkbattle.components.cohost.CoHostButton;
import com.cashgate.chobi.Zego.pkbattle.components.cohost.CoHostView;
import com.cashgate.chobi.Zego.pkbattle.components.cohost.StreamersList;
import com.cashgate.chobi.Zego.pkbattle.dialogs.BtmsheetPkContributors;
import com.cashgate.chobi.Zego.pkbattle.dialogs.GiftBottomSheetDialogForMulti;
import com.cashgate.chobi.Zego.pkbattle.dialogs.LiveViewersListBtmsheet;
import com.cashgate.chobi.Zego.pkbattle.dialogs.PkHostInviteBottomSheet;
import com.cashgate.chobi.Zego.pkbattle.dialogs.PkInviteAcceptDeclineBtmsheet;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestExtendedData;
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestType;
import com.cashgate.chobi.Zego.pkbattle.internal.business.UserRequestCallback;
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.MessageRequestListener;
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.PKExtendedData;
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.PKService;
import com.cashgate.chobi.Zego.pkbattle.internal.business.pk.PKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.effect.BeautyDialog;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.express.ZEGOVideoView;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.effect.bean.BeautyType;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.ExpressService;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.IZIMEventHandler;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequest;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.RoomRequestCallback;
import com.cashgate.chobi.Zego.pkbattle.internal.utils.BeautyButton;
import com.cashgate.chobi.Zego.pkbattle.util.SafeDialogUtil;
import com.cashgate.chobi.Zego.soundlevelandspectrum.SpeechWaveView;
import com.cashgate.chobi.addon.livestream.external.heartlayout.HeartLayout;
import com.cashgate.chobi.addon.livestream.external.helper.CustomLayoutManager;
import com.cashgate.chobi.addon.livestream.external.helper.LocaleManager;
import com.cashgate.chobi.addon.livestream.external.helper.SocketIO;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails2;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.addon.livestream.external.utils.Constants;
import com.cashgate.chobi.addon.livestream.external.utils.GetSet;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.addon.livestream.external.utils.UserAgentInterceptor;
import com.cashgate.chobi.chobi.App;
import com.cashgate.chobi.chobi.BlockedUser;
import com.cashgate.chobi.chobi.ChatActivity;
import com.cashgate.chobi.chobi.EditProfileActivity;
import com.cashgate.chobi.chobi.LiveEndActivity;
import com.cashgate.chobi.chobi.MainActivity;
import com.cashgate.chobi.chobi.PrimeActivity;
import com.cashgate.chobi.chobi.profile.OthersProfileActivity;
import com.cashgate.chobi.chobi.purchase.WalletActivity;
import com.cashgate.chobi.databinding.BottomSheetPkMenuBinding;
import com.cashgate.chobi.databinding.BottomSheetPkResultBinding;
import com.cashgate.chobi.databinding.BottomsheetPkInviteBinding;
import com.cashgate.chobi.databinding.ItemGemsStoreBinding;
import com.cashgate.chobi.databinding.ItemGiftsBinding;
import com.cashgate.chobi.databinding.ItemLoadingBinding;
import com.cashgate.chobi.databinding.LayoutPrimeBannerBinding;
import com.cashgate.chobi.databinding.LayoutRenewalBannerBinding;
import com.cashgate.chobi.databinding.MlsItemCommentMultihostBinding;
import com.cashgate.chobi.databinding.MlsItemLiveGiftMultiguestBinding;
import com.cashgate.chobi.databinding.MlsItemUserJoinBinding;
import com.cashgate.chobi.databinding.MlsLayoutCohostMessageRequestBinding;
import com.cashgate.chobi.databinding.MlsLayoutSendGiftToselectorBinding;
import com.cashgate.chobi.databinding.PkLayoutHostListItemBinding;
import com.cashgate.chobi.databinding.PkTestFragmentLiveStreamingBinding;
import com.cashgate.chobi.db.DBHelper;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.MyFirebaseMessagingService;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.ChatResponse;
import com.cashgate.chobi.model.ColorData;
import com.cashgate.chobi.model.CommonResponse;
import com.cashgate.chobi.model.FollowRequest;
import com.cashgate.chobi.model.FollowResponse;
import com.cashgate.chobi.model.GemsPurchaseRequest;
import com.cashgate.chobi.model.GemsPurchaseResponse;
import com.cashgate.chobi.model.GemsStoreResponse;
import com.cashgate.chobi.model.Gift;
import com.cashgate.chobi.model.PostviedoRefresh;
import com.cashgate.chobi.model.ProfileRequest;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.model.QuitePKUserRequest;
import com.cashgate.chobi.model.QuitePKUserResponse;
import com.cashgate.chobi.model.StartStreamResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.DevicePref;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.Util;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.CommonApi;
import com.cashgate.chobi.utils.api.TokenAuthendicatior;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.common.collect.ImmutableList;
import com.google.firebase.dynamiclinks.DynamicLink;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.ShortDynamicLink;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.hendraanggrian.appcompat.socialview.widget.SocialAutoCompleteTextView;
import com.makeramen.roundedimageview.RoundedImageView;
import com.opensource.svgaplayer.SVGACallback;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;
import com.pusher.client.Pusher;
import com.pusher.client.PusherOptions;
import com.pusher.client.channel.PrivateChannel;
import com.pusher.client.channel.PrivateChannelEventListener;
import com.pusher.client.channel.PusherEvent;
import com.pusher.client.connection.ConnectionEventListener;
import com.pusher.client.connection.ConnectionState;
import com.pusher.client.connection.ConnectionStateChange;
import com.pusher.client.util.HttpChannelAuthorizer;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.ConcurrentModificationException;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.ZegoMediaPlayer;
import im.zego.zegoexpress.callback.IZegoMediaPlayerEventHandler;
import im.zego.zegoexpress.callback.IZegoMediaPlayerLoadResourceCallback;
import im.zego.zegoexpress.callback.IZegoMixerStartCallback;
import im.zego.zegoexpress.callback.IZegoRoomLoginCallback;
import im.zego.zegoexpress.constants.ZegoAlphaLayoutType;
import im.zego.zegoexpress.constants.ZegoMediaPlayerState;
import im.zego.zegoexpress.constants.ZegoMultimediaLoadType;
import im.zego.zegoexpress.constants.ZegoPublisherState;
import im.zego.zegoexpress.constants.ZegoRoomState;
import im.zego.zegoexpress.constants.ZegoRoomStateChangedReason;
import im.zego.zegoexpress.constants.ZegoScenario;
import im.zego.zegoexpress.constants.ZegoUpdateType;
import im.zego.zegoexpress.constants.ZegoVideoConfigPreset;
import im.zego.zegoexpress.constants.ZegoVideoMirrorMode;
import im.zego.zegoexpress.entity.ZegoCanvas;
import im.zego.zegoexpress.entity.ZegoMediaPlayerResource;
import im.zego.zegoexpress.entity.ZegoPublishStreamQuality;
import im.zego.zegoexpress.entity.ZegoStream;
import im.zego.zegoexpress.entity.ZegoUser;
import im.zego.zegoexpress.entity.ZegoVideoConfig;
import im.zego.zim.ZIM;
import im.zego.zim.callback.ZIMLoggedInCallback;
import im.zego.zim.callback.ZIMRoomEnteredCallback;
import im.zego.zim.entity.ZIMCallInvitationCancelledInfo;
import im.zego.zim.entity.ZIMCallInvitationReceivedInfo;
import im.zego.zim.entity.ZIMError;
import im.zego.zim.entity.ZIMRoomFullInfo;
import im.zego.zim.enums.ZIMConnectionEvent;
import im.zego.zim.enums.ZIMConnectionState;
import im.zego.zim.enums.ZIMErrorCode;
import jp.wasabeef.glide.transformations.BlurTransformation;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import okhttp3.CertificatePinner;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;
import timber.log.Timber;


public class PkLiveStreamingFragment extends Fragment implements App.AppBackgroundListener, SensorEventListener, onCoHostClicked, SocketIO.SocketEvents, View.OnClickListener, PurchasesUpdatedListener, RoomRequestAdapter.RoomRequestClick, PiPListener {

    //Aug6
    TextView txtJoinedJoined;
    LinearLayout itemLayJoined, levelLayJoined;
    ImageView levelIVJoined;
    TextView txt_joined_textJoined, textlevelJoined;

    Boolean isViewTapped = false;
    BtmsheetPkContributors pkContributorsDialog;
    String newMainStreamName = "";
    String userleft_finaltype = "";
    int max_cohost_allowed = 16;
    private PkTestFragmentLiveStreamingBinding binding;
    private ProgressDialog pd;
    //private HashMap<String, Float> last_stream_to_progress_value = new HashMap();
    String pk_id = "";
    boolean isEnableMultiLive = false, isEnablePk = false, isEnableChat = false, isEnableCamera = true, isEnableMic = true, isGoneForRecharge = false;
    boolean isHostChatDisabled = false;
    boolean isWelcomeMessageAdded = false;
    boolean isUserJoined = false;
    boolean ifApiAlreadyCalled = false;
    TextView live_menu;
    TextView textLevel_Host;
    View hourlyRankDummy;
    private List<FloatingActionButton> fabs = new ArrayList<>();
    private PKService.PKBattleInfo pkBattleInfoGlobal;
    ArrayList<StreamDetails> pkViewList = new ArrayList<>();
    ArrayList<StreamDetails> pkViewOpponentsList = new ArrayList<>();
    private JSONArray gift_to_array = new JSONArray();
    String host_level, last_gifted_date;

    Boolean isAllFabsVisible, fab1_color_click = false, fab2_color_click = false, fab3_color_click = false,
            fab4_color_click = false, fab5_color_click = false, fab6_color_click = false;
    LinearLayout colors_lay;
    BottomSheetDialog bottomSheetMenuDialog;
    LinearLayout colorFabs;
    String selected_text_color;
    boolean PlayAnimation = true;
    private StreamReceiver streamReceiver;
    int level_limit = 0;
    public static boolean isInLive = false;
    boolean isBattleGet = true;
    private boolean doubleBackToExitPressedOnce = false;
    private boolean isCommentsScrolled = false;

    private View rootView;
    String profile_verified, follow_sts,crown_url;
    private ViewTreeObserver.OnGlobalLayoutListener layoutListener;
    Handler deleteHandler = new Handler();
    Runnable deleteRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isHost) {
//                deleteVideo();
            }
        }
    };
    String watchCount;
    AppCompatTextView end_browse, end_txt_name, end_txtViewCountTwo;
    ImageView end_img_close;
    RoundedImageView end_userProfileImageNew;

    String BattleID = "", pk_gift = "0";

    boolean micStatus = true;
    boolean startBattle = false;

    String host1Image = "", host2Image = "", host3Image = "", host4Image = "";
    boolean lensFacing = true;
    Set<ZEGOSDKUser> cohostUniqueSet = new HashSet<>();
    List<ZEGOSDKUser> cohostList = new ArrayList<>();
    StreamersList.Result opponentUser;
    CoordinatorLayout roomRequestLay;
    TextView gemBalTV, roomRequestTV;
    String oppUserId, oppStreamName;
    LinearLayout linear_seat_host_bottom_diamond, full_chatlay;
    String isTimereached = "false";
    ProgressBar likepBar;
    LottieAnimationView pBarLottie;
    //   BeautyButton call_beauty_btn;
    TextView hostButton, guestButton, share;
    ZIMConnectionState zimstate = ZIMConnectionState.CONNECTED;
    private PowerManager powerManager;
    private PowerManager.WakeLock wakeLock;
    List<String> hostList_updated = new ArrayList<>();
    private static final String TAG_Updatestream = "PkLivestreamingFragment";
    private static final String TAG = "PkLivestreamingFragment";
    public static final String TAG_ZEGO = "PkLivestreamingFragment";
    public static final String TAG_ZEGO_PUSHER = "PkLivestreamingFragment";
    public static ArrayList<StreamDetails.StreamCohost> gemList = new ArrayList<>();
    private String userLikeColor, liveID, otherLiveID = "", otherUserName = "", otherUserID = "", taskID, user_id = "", streamId, user_type, selected_userId_forGift = "", selected_userName_forGift = "" , selected_userId_streamName = "", selected_userId_channelName ="";
    String typeforgift = "";
    private String mainStreamName = "";
    private String mainPKBattleTeam = "";
    private AlertDialog zimReconnectDialog;
    boolean multiliveApiCalled = false;
    private PkInviteAcceptDeclineBtmsheet startPKDialog;
    ImageView verified;
    BottomSheetPkMenuBinding menuBinding;
    AlertDialog liveEndDialog;
    String hostId, seehostId, publisherName, title, streamName, type, inviteApiLink, streamNameNew;
    private ApiInterface apiInterface;
    boolean isHost, giftEmpty = false, giftShow = true;
    private SocketIO socketIO;
    LottieAnimationView vsLottie;
    TextView hostName1, hostName2;
    RoundedImageView hostImg2, hostImg1;
    RoundedImageView hostImg3, hostImg4;
    ConstraintLayout pk_viewer_heartLay;
    ImageView closeBtn;
    HostAdapter hostAdapter;
    LinearLayoutManager linearLayoutManager;
    List<StreamersList.Result> hostList = new ArrayList<>();
    MessageRequestListener itemClickListener;
    private EditText edtMessage;
    TextView txtcom;
    HeartLayout pk_viewer_heart2, pk_viewer_heart1, pk_viewer_heart3, pk_viewer_heart4;
    TextureView textureHeartLay, texturePk1;
    private ImageView btnHeart, btnSend, t_ImageFilterView;
    TextView host1, host2;

    TextView btnGift;
    // ImageView btnGift;
    LinearLayout BattleLay , btnGiftLay;
    CoHostButton handView;
    TextView mlsTxt;
    ImageButton handViewIB;
    private ImageButton requestPkButton;
    TextView startPk;
    MaterialButton pkButton;
    private WebView webView;
    //    RoomRequestButton roomRequestButton;
    private BottomSheetDialog roomRequestListDialog;
    private SVGAImageView svgaImageView;
    SVGAParser parser;
    ZEGOSDKUser userInfo = null;
    BottomSheetDialog bottomDialogForHost;
    int publisherColor, clickCount = 1, new_count = 0, giftPosition = 0, finalGiftPosition = -1, touch_count = 0, new_touch_count = 0, total_price = 0, gift_price = 0;
    private static final int PERMISSIONS_REQUEST_CODE_STORAGE = 0x2;
    RelativeLayout relative_lottie_view;
    LottieAnimationView lottieCountDown;
    RecyclerView recycler_streamers, rv_comments, recycler_gifts;
    PKService.PKBattleInfo pkRequest;
    ArrayList<HashMap<String, String>> commentList = new ArrayList<HashMap<String, String>>();
    //private MessageAdapter commentsAdapter;
    private CommentsAdapter commentsAdapter;
    private CustomLayoutManager commentLayoutManager, roomRequestLayoutManager;
    private com.cashgate.chobi.utils.api.ApiInterface apiInterfaceforProfile;
    private HeartLayout heartLay, pkHeartLay, pkHeartLay2, pkHeartLay3, pkHeartLay4;
    private ViewerListViewAdapter viewerListAdapter;
    private ViewerListViewAdapter viewerListAAdapter;
    private ViewerListViewAdapter viewerListAAdapter1on1;
    private ViewerListBViewAdapter viewerListBViewAdapter;
    private ViewerListBViewAdapter viewerListBViewAdapter1on1;
    ArrayList<StreamDetails.LiveViewers> tempViewList = new ArrayList<>();
    ArrayList<StreamDetails.LiveViewers> a_viewer_list = new ArrayList<>();
    ArrayList<StreamDetails.LiveViewers> b_viewer_list = new ArrayList<>();
    private final HashMap<String, String> crownUrlByUserId = new HashMap<>();
    List<String> guestRequestedUsers = new ArrayList<>();
    LinearLayout linear_gift_layout, lay_gift_slection, rechargeLay, walletlay;
    TextView tv_lottie_count, tv_gift_name, tv_send_gift, tv_gift_count, txtsendall;


    //Aug8 added
    RecyclerView recyclerViewColor;
    ColorsAdapter colorAdapter;
    List<ColorData> colorList = new ArrayList<>();
    String selectedColorCode = "";
    LinearLayout premiumLay;

    private int ITEM_LIMIT = 8;
    int selected_gift_id = 0;
    int total_like_count;
    boolean enableCamera = true, enableMic = true;
    List<Map<String, String>> roomRequestList = new ArrayList<>();
    RoomRequestAdapter roomRequestAdapter;
    List<Gift> tempGiftList = new ArrayList<>();
    List<Integer> gemsUpdatearray = new ArrayList();
    GiftAdapter giftAdapter;
    private GridLayoutManager giftsLayoutManager;
    BottomSheetDialog bottomDialogAccept, bottomDialogForGift;
    private GiftBottomSheetDialogForMulti giftDialogForMulti;
    private Runnable removeLayoutRunnable;
    ArrayList<GiftList> giftLists = new ArrayList<>();
    ArrayList<UserList> userLists = new ArrayList<>();
    String icon_type, svga_file, likes_count = "0", html_video_file, html_audio_file;
    boolean[] isWebViewFinishedLoading = {false};
    boolean[] isMediaPlayerPrepared = {false};
    private int tapCount = 0;
    private long lastTapTime = 0;
    private static final long MAX_TAP_DURATION = 500; // Maximum time between consecutive taps in milliseconds
    LinearLayout host2Anim, host1Anim;
    String BlockUserId, commentBlock, streamBlock;
    Handler handler = new Handler();
    private CoHostView coHostView;

    private Handler handlerLike = new Handler();
    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
//            playLikeLottie();
        }
    };
    MediaPlayer mediaPlayer;
    Runnable runnableLike = new Runnable() {
        @Override
        public void run() {
            if (tapCount >= 10) {
                playLikeLottie();
            }
        }
    };
    int count = 0;
    int loopcount = 0;
    String htmlContent = "";
    int touchCount = 0;
    private boolean isAnimating = false;

    String live_type, GiftProfileId;

    private BottomSheetDialog bottomZoneSelectionDialog, bottomZoneTimeSelectionDialog;
    LinearLayout layout_pk_zone_time_slection, layout_pk_zone_slection;

    RecyclerView zoneTimeRV;
    TextView txtLine, txtBattle, txtZoneSelect, txt3mins, txt5mins, txt15mins, txttimeselection, txtViewer_A_count, txtViewer_B_count, txtViewer_B_count1on1, tv_diamond;
    SVGAImageView hadersvgaImage,svgaCommenterend;
    String txtZoneSelection, txtTimeSelection;
    RecyclerView recycler_a_viewers, recycler_a_viewers1on1, recycler_b_viewers, recycler_b_viewers1on1;
    RoundedImageView userProfileImageNew;
    TextView txtView_Heading_new, textView_Viewerscount;

    int vote1 = 0, vote2 = 0, screenWidth = 0;
    RecyclerView rv_viewers;
    String hostImage;
    private BottomSheetDialog bottomDialogForFollowerProfile, bottomDialogViewers, bottomRecharge;
    RoundedImageView otherProfileImage;
    TextView tv_header_text, rechargeHeader;

    RecyclerView gems_recycler;
    /* LottieAnimationView pkWinner1, pkWinner2;*/
    ImageView pkWinner1, pkWinner2, pkDraw;
    TextView txt_wincount_pk1, txt_wincount_pk2;
    ViewersTestAdapter viewersTestAdapter;
    LeaderBoardAdapter leaderBoardAdapter;
    AppCompatButton btn_follow_status;
    TextView txtName, txtId, txtFollowersCount, txtFollowingsCount;
    RelativeLayout pk_self_viewer_layout, pk_other_viewer_layout;
    LinearLayout host_hide, pk_self_viewer_layout1on1, pk_other_viewer_layout1on1;
    RelativeLayout pkProfileLay3, pkProfileLay4;
    ConstraintLayout pkProfileLay1, pkProfileLay2;
    private double animation_duration = 5;
    private boolean isScreenOn;
    private boolean isTouched = false;
    private ConstraintLayout likeLay;
    private LottieAnimationView lottieAnimationView;
    RelativeLayout likeTouch;
    View endingLayout;

    View overlayView;

    PusherService pusherService;
    private Pusher pusher;
    PrivateChannel channel, userChannel;
    BeautyButton preview_beauty;
    private BeautyDialog beautyDialog;

    private int limit_block = 10;
    private int offset_block = 0;
    private boolean isLoading = false;
    private boolean isLastPage = false;
    private List<BlockedUser> blockedUsers = new ArrayList<>();
    private BlockedUsersAdapter blockedUsersAdapter;

    boolean pkCameraSetup = false;

    JSONArray galaxyArray = new JSONArray();

    View.OnTouchListener likeTouchListener = new View.OnTouchListener() {

        @Override
        public boolean onTouch(View v, MotionEvent event) {
            Log.e(TAG, "onTouch: :::::::::::::::" + (v.getId() == R.id.texturePk1));
            likepBar.setVisibility(VISIBLE);
            pBarLottie.setVisibility(VISIBLE);
            linear_seat_host_bottom_diamond.setVisibility(GONE);
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    likepBar.setVisibility(VISIBLE);
                    pBarLottie.setVisibility(VISIBLE);
                    linear_seat_host_bottom_diamond.setVisibility(GONE);
                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                        pkHeartLay.addHeart(Color.parseColor(userLikeColor));
                    } else {
                        heartLay.addHeart(Color.parseColor(userLikeColor));
                    }
                    touchY = event.getY();
                    touchX = event.getX();
                    startProgressUpdates(v);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    break;

            }
            return false;
        }
    };
    private CountDownTimer counter;
    private String boost_type = "";
    private int tapnewcount = 0;
    private String mode;
    private List<String> selectedIds = new ArrayList<>();
    private List<ProfileResponse> selectedMutual = new ArrayList<>();
    private String inviteSocketLink;
    private DBHelper dbHelper;
    private int screenHeight;
    private BottomSheetDialog commentEditDialog;

    private ZegoMediaPlayer giftMediaPlayer;
    private SurfaceView giftSurfaceView;
    private FrameLayout giftPlayerLay;
    private ConnectivityManager.NetworkCallback networkCallback;

    public JoinCoHost joinCoHost;
    public RemoveEndList removeEndList;

    private void initNetworkCallback() {
        ConnectivityManager connectivityManager = (ConnectivityManager) requireContext().getSystemService(Context.CONNECTIVITY_SERVICE);

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                super.onAvailable(network);
                Log.d("NetworkCallback", "Network available");


            }

            @Override
            public void onLost(@NonNull Network network) {
                super.onLost(network);
                Log.d("NetworkCallback", "Network lost");
                Toast.makeText(context, "Network Disconnected", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities networkCapabilities) {
                super.onCapabilitiesChanged(network, networkCapabilities);
                if (networkCapabilities != null) {
                    if (!networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ||
                            !networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                        Log.d("NetworkCallback", "Low network signal strength detected");
                        Toast.makeText(context, "" + getResources().getString(R.string.poor_network), Toast.LENGTH_SHORT).show();
                    } else if (networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_RESTRICTED) &&
                            networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) &&
                            networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_FOREGROUND)) {
                        Log.d("NetworkCallback", "High-speed network connection detected");
                    }
                }
            }
        };

        NetworkRequest.Builder requestBuilder = new NetworkRequest.Builder();
        connectivityManager.registerNetworkCallback(requestBuilder.build(), networkCallback);
    }

    private void sendChat(String shareMessage, String streamType, ProfileResponse profileResponse) {
        try {
            String utcTime = AppUtils.getCurrentUTCTime(getContext());
            Object obj = "";
            ChatResponse chatResponse = new ChatResponse();
            chatResponse.setChatId(GetSet.getUserId() + profileResponse.getUserId());
            chatResponse.setType(Constants.TAG_SEND_CHAT);
            chatResponse.setUserId(GetSet.getUserId());
            chatResponse.setUserName(GetSet.getUserName());
            chatResponse.setUserImage(com.cashgate.chobi.model.GetSet.getUserImage());
            chatResponse.setReceiverId(profileResponse.getUserId());
            chatResponse.setMessageType(streamType);
            chatResponse.setMessageEnd(Constants.TAG_SEND);
            chatResponse.setMessage(shareMessage);
            chatResponse.setMessageId(GetSet.getUserId() + (System.currentTimeMillis() / 1000));
            chatResponse.setChatTime(utcTime);
            chatResponse.setReceivedTime(AppUtils.getCurrentUTCTime(App.getInstance()));
            chatResponse.setChatType(Constants.TAG_USER_CHAT);
            chatResponse.setDeliveryStatus(Constants.TAG_SEND);
            chatResponse.setThumbnail("");
            chatResponse.setProgress("");
            chatResponse.setUserId(profileResponse.getUserId());
            chatResponse.setUserName(profileResponse.getName());
            chatResponse.setUserImage(profileResponse.getUserImage());
            chatResponse.setMessage(shareMessage);
            dbHelper.addMessage(chatResponse);
            dbHelper.addRecentMessage(chatResponse);

            JSONObject json = new JSONObject();
            json.put("type", (Object) chatResponse.getType());
            json.put(Constants.TAG_RECEIVER_ID, (Object) chatResponse.getReceiverId());
            json.put("user_id", (Object) chatResponse.getUserId());
            json.put(Constants.TAG_USER_NAME, (Object) chatResponse.getUserName());
            json.put(Constants.TAG_USER_IMAGE, (Object) chatResponse.getUserImage());
            json.put(Constants.TAG_CHAT_ID, (Object) chatResponse.getChatId());
            json.put(Constants.TAG_CHAT_TYPE, (Object) chatResponse.getChatType());
            json.put(Constants.TAG_MSG_TYPE, (Object) chatResponse.getMessageType());
            json.put(Constants.TAG_MESSAGE_END, (Object) chatResponse.getMessageEnd());
            json.put("message", (Object) AppUtils.encryptMessage(chatResponse.getMessage()));
            json.put(Constants.TAG_MSG_ID, (Object) chatResponse.getMessageId());
            json.put(Constants.TAG_CHAT_TIME, (Object) chatResponse.getChatTime());
            json.put(Constants.TAG_THUMBNAIL, (Object) chatResponse.getThumbnail());
            Logging.e(TAG, "sendChat:  " + shareMessage + "   " + json);
            AppWebSocket.getInstance(getContext()).send(json.toString());

        } catch (JSONException e) {
            Logging.e(TAG, "sendChat: " + e.getMessage());
        }
    }

    private void slideInAnimation(LinearLayout hostAnim) {

        int width = hostAnim.getId() == R.id.host1Anim ? -hostAnim.getWidth() : hostAnim.getWidth();
        //  int width = hostAnim.getWidth();
        Animation slideInAnimation = new TranslateAnimation(width, 0, 0, 0);
        slideInAnimation.setDuration(1000);
        slideInAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {

                if (LocaleManager.isRTL()) {
                    hostAnim.setVisibility(GONE);
                    fadeInAnimation(hostAnim);
                } else {
                    slideOutAnimation(hostAnim);
                }
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }
        });

        hostAnim.startAnimation(slideInAnimation);
    }

    private void fadeInAnimation(LinearLayout hostAnim) {
        for (int i = 0; i < hostAnim.getChildCount(); i++) {
            View child = hostAnim.getChildAt(i);
            Animation fadeIn = hostAnim.getId() == R.id.host1Anim ? new AlphaAnimation(0, 1) : new AlphaAnimation(1, 0);
            fadeIn.setDuration(1000);
            child.startAnimation(fadeIn);
            child.setVisibility(VISIBLE);
        }
        vsLottie.setVisibility(GONE);
        hostAnim.setVisibility(GONE);
    }

    private void slideOutAnimation(LinearLayout hostAnim) {
        int width = hostAnim.getId() == R.id.host1Anim ? -hostAnim.getWidth() : hostAnim.getWidth();
        // int width = hostAnim.getWidth();
        Animation slideOutAnimation = new TranslateAnimation(0, width, 0, 0);
        slideOutAnimation.setDuration(1000);
        slideOutAnimation.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                if (LocaleManager.isRTL()) {
                    slideInAnimation(hostAnim);
                } else {
                    hostAnim.setVisibility(GONE);
                    fadeInAnimation(hostAnim);
                }
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }
        });

        hostAnim.startAnimation(slideOutAnimation);
    }

    public static PkLiveStreamingFragment newInstance(Bundle bundle) {
        PkLiveStreamingFragment fragment = new PkLiveStreamingFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.e(TAG, "onDetach");
        // unSubscribeStream(GetSet.getUserId()); //prevously working fine, but when
        //app goes to background , unsubscribe is called...again enters to app means viewers count is 0
        if (requireActivity().isFinishing() || isRemoving()) {
            // unSubscribeStream(GetSet.getUserId());
            if (App.onAppForegrounded) {
                Log.e(TAG, "App not in background, safe to unsubscribe");
                unSubscribeStream(GetSet.getUserId());
            } else {
                Log.e(TAG, "App is in background — skipping unsubscribe");
            }
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = PkTestFragmentLiveStreamingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof JoinCoHost) {
            joinCoHost = (JoinCoHost) context;
        } else {
            Log.e("JoinCoHost", "Host activity does not implement JoinCoHost");
            // Optional: assign null or fallback
            joinCoHost = null;
        }

        if (context instanceof JoinCoHost) {
            removeEndList = (RemoveEndList) context;
        } else {
            Log.e("JoinCoHost", "Host activity does not implement JoinCoHost");
            // Optional: assign null or fallback
            removeEndList = null;
        }
    }


    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d("ACTIVITY_LOG", "onViewCreated");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // Tell the system not to fit system windows automatically
            requireActivity().getWindow().setDecorFitsSystemWindows(false);

            // Set status bar to transparent
            requireActivity().getWindow().setStatusBarColor(Color.TRANSPARENT);

            // Allow system bars to be shown with swipe (gesture navigation)
            WindowInsetsController controller = requireActivity().getWindow().getInsetsController();
            if (controller != null) {
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }

            ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()).toPlatformInsets();
                v.setPadding(0, 0, 0, systemBars.bottom); // Apply bottom padding only
                return insets;
            });


            // Handle bottom gesture bar insets
//            View rootView = view.findViewById(android.R.id.content);
//            rootView.setOnApplyWindowInsetsListener((v, insets) -> {
//                Insets systemBars = insets.getInsets(WindowInsets.Type.systemBars());
//
//                // Apply only bottom padding to avoid gesture pill overlap
//                v.setPadding(0, 0, 0, systemBars.bottom);
//                return WindowInsets.CONSUMED;
//            });

        } else {
            // For older devices: fallback to your original code
            requireActivity().getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
            requireActivity().getWindow().setStatusBarColor(Color.TRANSPARENT);
        }


        context = requireContext();
        Rect rectgle = new Rect();
        Window window = requireActivity().getWindow();
        window.getDecorView().getWindowVisibleDisplayFrame(rectgle);
        int StatusBarHeight = rectgle.top;
        int contentViewTop = window.findViewById(Window.ID_ANDROID_CONTENT).getTop();
        int TitleBarHeight = contentViewTop - StatusBarHeight;

        // Set lifecycle listener
        App.AppLifecycleObserver.setAppBackgroundListener(this);

        Log.i("*** Jorgesys :: ", "StatusBar Height= " + StatusBarHeight + " , TitleBar Height = " + TitleBarHeight);

        initNetworkCallback();

        com.cashgate.chobi.helper.LocaleManager.updateResources(requireContext(), com.cashgate.chobi.helper.LocaleManager.getLanguageCode(requireContext()));
        initPowerOptions();
        turnOnScreen();
        streamReceiver = new StreamReceiver();
        IntentFilter intentFilter = new IntentFilter("streamBlocked");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requireActivity().registerReceiver(streamReceiver, intentFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            requireActivity().registerReceiver(streamReceiver, intentFilter);
        }


        apiInterface = ApiClient.INSTANCE.getClient(getContext()).create(ApiInterface.class);
        apiInterfaceforProfile = ApiClient.INSTANCE.getClient(getContext()).create(com.cashgate.chobi.utils.api.ApiInterface.class);
        dbHelper = DBHelper.getInstance(getContext());

    /*  if (getArguments() != null) {
          isHost = getArguments().getBoolean("host", true);
          liveID = getArguments().getString("liveID");
          hostId = getArguments().getString("hostId");
          publisherName = getArguments().getString("publisher_name");
          hostImage = getArguments().getString("hostImage");
          follow_sts = getArguments().getString("follow_sts");

          Log.e(TAG,"isHost : " + isHost);
          Log.e(TAG,"liveID : " + liveID);
          Log.e(TAG,"hostId : " + hostId);
          Log.e(TAG,"publisherName : " + publisherName);
          Log.e(TAG,"hostImage : " + hostImage);
          Log.e(TAG,"follow_sts : " + follow_sts);

          if(isHost){
              enableMic = getArguments().getBoolean("enableMic",true);
              enableCamera = getArguments().getBoolean("enableCamera",true);
              isEnableCamera = enableCamera;
              isEnableMic = enableMic;
              menuBinding.switchVideo.setChecked(isEnableCamera);
              menuBinding.switchAudio.setChecked(isEnableCamera);
          }
          if (getArguments() != null && getArguments().containsKey("main_stream_name")) {
              String name = getArguments().getString("main_stream_name");
              if (name != null && !name.isEmpty()) {
                  mainStreamName = name;
              }
          }
          title = getArguments().getString(StreamConstants.TAG_TITLE);
          live_type = getArguments().getString("type");
          Log.d(TAG, "onCreate_live_type: " + live_type);
          profile_verified = getArguments().getString("profile_verified");
          last_gifted_date = getArguments().getString("last_gifted_date");

          Log.e(TAG, "initProfileDialog: ::::::switchLive::::3:::" + liveID + ":::" + getArguments().getString("type"));
          if (isHost) {
              lensFacing = getArguments().getBoolean("cameraStatus",true);
              mode = getArguments().getString("mode");
              if (getArguments().getBoolean(StreamConstants.TAG_GROUP_MEMBERS)) {
                  selectedMutual = (List<ProfileResponse>) getArguments().getSerializable(StreamConstants.TAG_GROUP_MEMBERS);
                  selectedIds = getArguments().getStringArrayList(StreamConstants.TAG_GROUP_MEMBERS_ID);
                  Log.e(TAG, "selectedMutual" + selectedMutual + " 0 back is back");
                  Log.e(TAG, "selectedIds" + selectedIds + " 0 back is back");
              }
          }
      }*/

        menuBinding = BottomSheetPkMenuBinding.inflate(getLayoutInflater());

        bottomSheetMenuDialog = new BottomSheetDialog(getContext(), R.style.Bottom_WhiteDialogNew); // Style here
        bottomSheetMenuDialog.setContentView(menuBinding.getRoot());

        // Set initial visibility
        showMainMenuOnly();

        // Click on Additional Settings
        menuBinding.additionalSettingsLay.setOnClickListener(v -> {
            showAdditionalSettings();
        });

        // Click on Back Arrow
        menuBinding.backIcon.setOnClickListener(v -> {
            showMainMenuOnly();
        });

        //Adding Game View CallBack
        binding.customGameView.setCallBack(() -> {
            MainActivity.openGameWebView(getContext());
            return null;
        });
        binding.customGameView.setVisibility(MainActivity.setGameViewVisibility(true));

        menuBinding.switchHideRank.setChecked(com.cashgate.chobi.model.GetSet.isHide_my_rank());
        menuBinding.switchHideMyLevel.setChecked(com.cashgate.chobi.model.GetSet.isHide_my_level());
        menuBinding.switchHideMyHour.setChecked(com.cashgate.chobi.model.GetSet.isHide_my_rank_hourly());
        menuBinding.switchHideMyRankDaily.setChecked(com.cashgate.chobi.model.GetSet.isHide_my_rank_daily());
        menuBinding.switchhideMyRankWeek.setChecked(com.cashgate.chobi.model.GetSet.isHide_my_rank_weekly());

        menuBinding.zegoViocelay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                VoiceEffectDialogUtil.INSTANCE.showVoiceEffectBottomSheet(requireContext());
            }
        });

        menuBinding.blockUserLay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBlockedUsersBottomSheet();
            }
        });


        boolean isHideDaily = com.cashgate.chobi.model.GetSet.isHide_my_rank_daily();
        boolean isHideHourly = com.cashgate.chobi.model.GetSet.isHide_my_rank_hourly();
        boolean isHideWeekly = com.cashgate.chobi.model.GetSet.isHide_my_rank_weekly();

        // If all three are true, check the new switch; otherwise, uncheck it
        boolean isAllHidden = isHideDaily && isHideHourly && isHideWeekly;
        menuBinding.switchHideMyRankHourDailyWeekly.setChecked(isAllHidden);


        menuBinding.zegofilterlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (bottomSheetMenuDialog.isShowing()) {
                    bottomSheetMenuDialog.dismiss();
                }
                if (beautyDialog == null) {
                    beautyDialog = new BeautyDialog(context);
                }
                beautyDialog.show();
            }
        });
        binding.header.callBeautyBtn.setOnClickListener(v -> {
            if (beautyDialog == null) {
                beautyDialog = new BeautyDialog(getContext());
            }
            beautyDialog.show();
        });


        menuBinding.switchVideo.setOnCheckedChangeListener((buttonView, isChecked) -> {
            showSwitchProgressBar(menuBinding.switchVideo, menuBinding.progressVideo);
            boolean cameraOn = !isChecked;
            ZEGOSDKManager.getInstance().expressService.openCamera(cameraOn);
            menuBinding.bottomCamera.setImageResource(isChecked ? R.drawable.pkimg_videooff : R.drawable.pkimg_cameraon);
            isEnableCamera = !isChecked;
            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                if (isChecked) {
                    binding.pkSelfImageVideo.setVisibility(VISIBLE);
                    binding.pkBlurDP1.setVisibility(VISIBLE);
                } else {
                    binding.pkSelfImageVideo.setVisibility(GONE);
                    binding.pkBlurDP1.setVisibility(GONE);
                }
            }
        });

        menuBinding.switchAudio.setOnCheckedChangeListener((buttonView, isChecked) -> {
            showSwitchProgressBar(menuBinding.switchAudio, menuBinding.progressAudio);
            ZEGOSDKManager.getInstance().expressService.openMicrophone(!isChecked);
            ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(true);
            menuBinding.bottomMic.setImageResource(!isChecked ? R.drawable.pkimg_mic_on : R.drawable.pkimg_micoff);
            isEnableMic = !isChecked;
            micStatus = !isChecked;
        });

       /* menuBinding.switchFlipCamera.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchFlipCamera, menuBinding.progressFlipCamera);

            ZEGOSDKManager.getInstance().expressService.useFrontCamera(menuBinding.switchFlipCamera.isChecked());
        });*/

        menuBinding.switchFlipCamera.setOnClickListener(onview -> {
            //Aug4
        /*    showSwitchProgressBar(menuBinding.switchFlipCamera, menuBinding.progressFlipCamera);
            ZEGOSDKManager.getInstance().expressService.useFrontCamera(menuBinding.switchFlipCamera.isChecked());
     */
            showSwitchProgressBar(menuBinding.switchFlipCamera, menuBinding.progressFlipCamera);

            boolean useFrontCamera = menuBinding.switchFlipCamera.isChecked();
            ZEGOSDKManager.getInstance().expressService.useFrontCamera(useFrontCamera);

            if (useFrontCamera) {
                //  FRONT camera - mirror both preview and publish
                ZegoExpressEngine.getEngine().setVideoMirrorMode(ZegoVideoMirrorMode.BOTH_MIRROR);
            } else {
                //  BACK camera - no mirror
                ZegoExpressEngine.getEngine().setVideoMirrorMode(ZegoVideoMirrorMode.NO_MIRROR);
            }});


        menuBinding.switchMulti.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                showSwitchProgressBar(menuBinding.switchMulti, menuBinding.progressMulti);
                isEnableMultiLive = b;
                if (b) {
                    guestButton.setVisibility(GONE);
                } else {
                    guestButton.setVisibility(VISIBLE);
                }
                liveUserSetting(isEnableMultiLive, "multi");
            }
        });

        menuBinding.switchPK.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                showSwitchProgressBar(menuBinding.switchPK, menuBinding.progressPK);
                isEnablePk = b;
                if (b) {
                    hostButton.setVisibility(GONE);
                } else {
                    //  hostButton.setVisibility(VISIBLE);
                    if (mode.equals("private")) {
                        hostButton.setVisibility(GONE);
                    } else {
                        hostButton.setVisibility(VISIBLE);
                    }
                }
                liveUserSetting(isEnablePk, "pk");
            }
        });

        menuBinding.switchChat.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchChat, menuBinding.progressChat);
            isEnableChat = menuBinding.switchChat.isChecked();
            liveUserSetting(isEnableChat, "chat");
        });

        menuBinding.switchHideRank.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchHideRank, menuBinding.progressHideRank);
            isEnableChat = menuBinding.switchHideRank.isChecked();
            saveProfile(isEnableChat, "rank");
        });


        menuBinding.switchHideMyLevel.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchHideMyLevel, menuBinding.progressHideMyLevel);
            isEnableChat = menuBinding.switchHideMyLevel.isChecked();
            saveProfile(isEnableChat, "level");
        });


        menuBinding.switchHideMyHour.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchHideMyHour, menuBinding.progressHideMyHour);
            isEnableChat = menuBinding.switchHideMyHour.isChecked();
            saveProfile(isEnableChat, "hour");
        });


        menuBinding.switchHideMyRankDaily.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchHideMyRankDaily, menuBinding.progressHideMyRankDaily);
            isEnableChat = menuBinding.switchHideMyRankDaily.isChecked();
            saveProfile(isEnableChat, "daily");
        });


        menuBinding.switchhideMyRankWeek.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchhideMyRankWeek, menuBinding.progresshideMyRankWeek);
            isEnableChat = menuBinding.switchhideMyRankWeek.isChecked();
            saveProfile(isEnableChat, "week");
        });

        menuBinding.switchHideMyRankHourDailyWeekly.setOnClickListener(onview -> {
            showSwitchProgressBar(menuBinding.switchHideMyRankHourDailyWeekly, menuBinding.progressHideMyHourDailyWeekly);
            isEnableChat = menuBinding.switchHideMyRankHourDailyWeekly.isChecked();
            saveProfile(isEnableChat, "dailyhourlyweekly");
        });


        menuBinding.switchMulti.setChecked(false);
        menuBinding.switchPK.setChecked(false);

        requestPkButton = view.findViewById(R.id.requestPkButton);
        rootView = view.findViewById(R.id.livestreaming_container);
        // Prevent touch/click events from passing through to underlying fragments/activities.
        rootView.setClickable(true);
        rootView.setFocusable(true);
        rootView.setFocusableInTouchMode(true);
        rootView.setOnClickListener(v -> {
            // Intentionally consume blank-area taps.
        });
        // filterLay = view.findViewById(R.id.filterLay);
        verified = view.findViewById(R.id.verified);
        likeLay = view.findViewById(R.id.likeLay);
        likepBar = view.findViewById(R.id.likepBar);
        pBarLottie = view.findViewById(R.id.pBarLottie);
        linear_seat_host_bottom_diamond = view.findViewById(R.id.linear_seat_host_bottom_diamond);
        lottieAnimationView = view.findViewById(R.id.likeLottie);
        likeTouch = view.findViewById(R.id.likeVTouch);
        host1Anim = view.findViewById(R.id.host1Anim);
        host2Anim = view.findViewById(R.id.host2Anim);
        hostName1 = view.findViewById(R.id.hostName1);
        hostName2 = view.findViewById(R.id.hostName2);
        vsLottie = view.findViewById(R.id.vsLottie);
        hostImg1 = view.findViewById(R.id.hostImg1);
        hostImg2 = view.findViewById(R.id.hostImg2);
        hostImg3 = view.findViewById(R.id.hostImg3);
        hostImg4 = view.findViewById(R.id.hostImg4);
        pkButton = view.findViewById(R.id.pkButton);
        pkWinner1 = view.findViewById(R.id.winnerIVpk1);
        pkWinner2 = view.findViewById(R.id.winnerIVpk2);
        pkDraw = view.findViewById(R.id.winnerIVpkDraw);
        pkProfileLay2 = view.findViewById(R.id.pkProfileLay2);
        pkProfileLay1 = view.findViewById(R.id.pkProfileLay1);
        pkProfileLay3 = view.findViewById(R.id.pkProfileLay3);
        pkProfileLay4 = view.findViewById(R.id.pkProfileLay4);
        pk_viewer_heartLay = view.findViewById(R.id.pk_viewer_heartLay);
        startPk = view.findViewById(R.id.startPkButton);
        edtMessage = view.findViewById(R.id.edtMessage);
        txtcom = view.findViewById(R.id.txtcom);
        handView = view.findViewById(R.id.handView);
        mlsTxt = view.findViewById(R.id.mlsTxt);
        handViewIB = view.findViewById(R.id.handViewIB);
        btnHeart = view.findViewById(R.id.btnHeart);
        textureHeartLay = view.findViewById(R.id.texture_heartLay);
        texturePk1 = view.findViewById(R.id.texturePk1);
        closeBtn = view.findViewById(R.id.img_close_);
        btnGift = view.findViewById(R.id.btnGift);
        btnGiftLay = view.findViewById(R.id.btnGiftLay);
        btnSend = view.findViewById(R.id.btnSend);
        endingLayout = view.findViewById(R.id.endingLayout);
        rv_comments = view.findViewById(R.id.live_message_view);
        webView = view.findViewById(R.id.webView);
        svgaImageView = view.findViewById(R.id.svgaImage);
        tv_lottie_count = view.findViewById(R.id.tv_lottie_count);
        relative_lottie_view = view.findViewById(R.id.relative_lottie_view);
        lottieCountDown = view.findViewById(R.id.lottieCountDown);
        heartLay = view.findViewById(R.id.heartLay);
        roomRequestTV = view.findViewById(R.id.roomRequestTV);
        pkHeartLay = view.findViewById(R.id.pk_heartLay);
        pkHeartLay2 = view.findViewById(R.id.pk_heartLay2);
        pkHeartLay3 = view.findViewById(R.id.pk_heartLay3);
        pkHeartLay4 = view.findViewById(R.id.pk_heartLay4);
        pk_viewer_heart2 = view.findViewById(R.id.pk_viewer_heart2);
        pk_viewer_heart1 = view.findViewById(R.id.pk_viewer_heart1);
        pk_viewer_heart4 = view.findViewById(R.id.pk_viewer_heart4);
        pk_viewer_heart3 = view.findViewById(R.id.pk_viewer_heart3);
        rv_viewers = view.findViewById(R.id.rv_viewers);
        t_ImageFilterView = view.findViewById(R.id.t_ImageFilterView);
        host1 = view.findViewById(R.id.host1);
        host2 = view.findViewById(R.id.host2);
        BattleLay = view.findViewById(R.id.BattleLay);
        txtViewer_A_count = view.findViewById(R.id.txtViewer_A_count);
        txtViewer_B_count = view.findViewById(R.id.txtViewer_B_count);
        txtViewer_B_count1on1 = view.findViewById(R.id.txtViewer_B_count1on1);
        recycler_a_viewers = view.findViewById(R.id.recycler_a_viewers);
        recycler_b_viewers = view.findViewById(R.id.recycler_b_viewers);
        recycler_a_viewers1on1 = view.findViewById(R.id.recycler_a_viewers1on1);
        recycler_b_viewers1on1 = view.findViewById(R.id.recycler_b_viewers1on1);
        roomRequestLay = view.findViewById(R.id.roomRequestLay);
        full_chatlay = view.findViewById(R.id.full_chatlay);
        pk_self_viewer_layout = view.findViewById(R.id.pk_self_viewer_layout);
        pk_other_viewer_layout = view.findViewById(R.id.pk_other_viewer_layout);
        pk_self_viewer_layout1on1 = view.findViewById(R.id.pk_self_viewer_layout1on1);
        pk_other_viewer_layout1on1 = view.findViewById(R.id.pk_other_viewer_layout1on1);
        userProfileImageNew = view.findViewById(R.id.userProfileImageNew);
        txtView_Heading_new = view.findViewById(R.id.txtView_Heading_new);
        textView_Viewerscount = view.findViewById(R.id.textView_Viewerscount);
        hostButton = view.findViewById(R.id.host);
        guestButton = view.findViewById(R.id.guest);
        share = view.findViewById(R.id.share);

        live_menu = view.findViewById(R.id.live_menu);
        txt_wincount_pk1 = view.findViewById(R.id.txt_wincount_pk1);
        txt_wincount_pk2 = view.findViewById(R.id.txt_wincount_pk2);
        textLevel_Host = view.findViewById(R.id.textLevell);
        hourlyRankDummy = view.findViewById(R.id.hourlyRankDummy);
        host_hide = view.findViewById(R.id.host_hide);
        giftPlayerLay = view.findViewById(R.id.giftPlayerLay);
        // call_beauty_btn = view.findViewById(R.id.call_beauty_btn);

        //Aug6
        txtJoinedJoined = view.findViewById(R.id.txtJoined);
        itemLayJoined = view.findViewById(R.id.itemLay);
        txt_joined_textJoined = view.findViewById(R.id.txt_joined_text);
        levelLayJoined = view.findViewById(R.id.levelLay);
        textlevelJoined = view.findViewById(R.id.textLevel);
        levelIVJoined = view.findViewById(R.id.levelIV);

        isInLive = true;

        tv_diamond = view.findViewById(R.id.tv_diamond);
        hadersvgaImage = view.findViewById(R.id.hadersvgaImage);
        svgaCommenterend = view.findViewById(R.id.svgaCommenterend);
        //9 instead of max_cohsot_allowed
        for (int i = 0; i < max_cohost_allowed; i++) {
            gemsUpdatearray.add(0);
        }

        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
            btnGift.setText("  هدية  ");
        } else {
            btnGift.setText("  Gift  ");
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(requireContext(), CAMERA) != PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(requireContext(), RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(requireContext(), READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(requireContext(), READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(requireContext(), READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(requireActivity(), new String[]{
                                CAMERA, READ_MEDIA_AUDIO, READ_MEDIA_IMAGES, RECORD_AUDIO, READ_MEDIA_VIDEO},
                        PERMISSIONS_REQUEST_CODE_STORAGE);
            }
        } else if (ContextCompat.checkSelfPermission(requireContext(), permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(requireContext(), permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            // Permissions have not been granted, so request them
            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{permission.READ_EXTERNAL_STORAGE, permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQUEST_CODE_STORAGE);
        } else {
            // Permissions have already been granted, proceed with file operations
        }


        parser = new SVGAParser(requireContext());
//      ZEGOSDKManager.getInstance().logoutRoom(null);
        ZEGOLiveStreamingManager.getInstance().leave();
        //newly added july7
        ZEGOLiveStreamingManager.getInstance().init();
//      ZEGOLiveStreamingManager.getInstance().addListenersForUserJoinRoom();

        ZEGOLiveStreamingManager.getInstance().addListenersForUserJoinRoom();
        ZegoExpressEngine.getEngine().setVideoMirrorMode(ZegoVideoMirrorMode.BOTH_MIRROR);

        listenSDKEvent();
        //loginRoom("onCreate");
        Bundle args = getArguments();
        if (args != null) {
            isHost = getArguments().getBoolean("host", true);
            liveID = getArguments().getString("liveID");
            hostId = getArguments().getString("hostId");
            seehostId = getArguments().getString("hostId");
            publisherName = getArguments().getString("publisher_name");
            hostImage = getArguments().getString("hostImage");
            follow_sts = getArguments().getString("follow_sts");
            crown_url = getArguments().getString("crown_url");

            Log.e("ggggggg", "ggggggggggggggg : " + getArguments().getBoolean("is_live", false));
            Log.e(TAG, "isHost : " + isHost);
            Log.e(TAG, "liveID : " + liveID);
            Log.e(TAG, "hostId : " + hostId);
            Log.e(TAG, "publisherName : " + publisherName);
            Log.e(TAG, "hostImage : " + hostImage);
            Log.e(TAG, "follow_sts : " + follow_sts);

            if (isHost) {
                enableMic = getArguments().getBoolean("enableMic", true);
                enableCamera = getArguments().getBoolean("enableCamera", true);
                isEnableCamera = enableCamera;
                isEnableMic = enableMic;
                menuBinding.switchVideo.setChecked(isEnableCamera);
                menuBinding.switchAudio.setChecked(isEnableCamera);
            }
            if (getArguments() != null && getArguments().containsKey("main_stream_name")) {
                String name = getArguments().getString("main_stream_name");
                if (name != null && !name.isEmpty()) {
                    mainStreamName = name;
                }
            }
            title = getArguments().getString(StreamConstants.TAG_TITLE);
            live_type = getArguments().getString("type");
            Log.d(TAG, "onCreate_live_type: " + live_type);
            profile_verified = getArguments().getString("profile_verified");
            last_gifted_date = getArguments().getString("last_gifted_date");

            Log.e(TAG, "initProfileDialog: ::::::switchLive::::3:::" + liveID + ":::" + getArguments().getString("type"));
            if (isHost) {
                lensFacing = getArguments().getBoolean("cameraStatus", true);
                mode = getArguments().getString("mode");
                if (getArguments().getBoolean(StreamConstants.TAG_GROUP_MEMBERS)) {
                    selectedMutual = (List<ProfileResponse>) getArguments().getSerializable(StreamConstants.TAG_GROUP_MEMBERS);
                    selectedIds = getArguments().getStringArrayList(StreamConstants.TAG_GROUP_MEMBERS_ID);
                    Log.e(TAG, "selectedMutual" + selectedMutual + " 0 back is back");
                    Log.e(TAG, "selectedIds" + selectedIds + " 0 back is back");
                }
            }
//            if(liveID !=null) {
//                getStreamDetails(liveID, new StreamDetailsCallback() {
//                    @Override
//                    public void onResult(boolean success, StreamDetails data) {
//                        if (success) {
//                            // use data
//                            if (data.getType() == "live") {
//                                showLiveEndDialog();
//                            }
//                        } else {
//                            // handle error
//                        }
//                    }
//                });
//            }

            loginRoom("onCreate");
        }
       /* coHostView = new CoHostView(getContext());
        binding.liveCohostView.addView(coHostView);*/

        initPusher();

        txtView_Heading_new.setText(publisherName + "");
/*
        call_beauty_btn.setOnClickListener(v -> {
            if (beautyDialog == null) {
                beautyDialog = new BeautyDialog(getContext());
            }
            beautyDialog.show();

        });*/

        DisplayMetrics displayMetrics = new DisplayMetrics();
        requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        screenWidth = displayMetrics.widthPixels;

        try {
            verified.setVisibility(profile_verified.equals("1") ? VISIBLE : GONE);
        } catch (Exception e) {
            e.printStackTrace();
        }


        if (com.cashgate.chobi.utils.Constants.ADDON_ZEGO_LIVE_FILTERS) {

        }

        if (getArguments() != null) {
            inviteApiLink = getArguments().getString(StreamConstants.TAG_INVITE_LINK);
        }

        userInfo = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        if (userInfo == null) {
            signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (errorCode, message) -> {
                if (errorCode == 0 || errorCode == 6000111) {
                    userInfo = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                    Log.e(TAG, "current userinfo : " + new Gson().toJson(userInfo));
                }
            });
        }

        if (isHost) {
            if (getArguments() != null) {
                streamNameNew = getArguments().getString(StreamConstants.TAG_STREAM_NAME);
                Log.e(TAG, "streamNameNew : HOST : " + streamNameNew + "test");

                type = getArguments().getString(Constants.TAG_TYPE);
                title = getArguments().getString(StreamConstants.TAG_TITLE);
                streamName = getArguments().getString(StreamConstants.TAG_STREAM_NAME);
                SharedPref.putString("lastStreamId", liveID);
                user_type = "host";
                if (userInfo != null) {
                    userInfo.setCameraOpen(enableCamera);
                    userInfo.setMicrophoneOpen(enableMic);
                } else {
                    userInfo = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
             /*   ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera);
                ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic);*/
                    if (userInfo != null) {
                        ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera);
                        ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic);
                    } else {
                        Log.e("PkLiveStreamingActivity", "Error: Current user info is null");
                        // Optionally handle the error (e.g., show a message or retry)
                    }
                }
                ZEGOLiveStreamingManager.getInstance().setHostUser(userInfo);
                binding.liveCohostView.setVisibility(VISIBLE);
                // binding.header.callBeautyBtn.setVisibility(VISIBLE); //top header
                // call_beauty_btn.setVisibility(VISIBLE); - bottom
                Glide.with(requireContext()).load(com.cashgate.chobi.model.GetSet.getUserImage())
                        .apply(RequestOptions.circleCropTransform())
                        .thumbnail(0.5f)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .transition(new DrawableTransitionOptions().crossFade())
                        .into(userProfileImageNew);
                showBeauty();
            }
        } else {
            if (getArguments() != null) {
                streamNameNew = getArguments().getString(StreamConstants.TAG_STREAM_NAME);
                Log.e(TAG, "streamNameNew : VIEWER : " + streamNameNew + "test");
                btnGiftLay.setVisibility(VISIBLE);
                if (follow_sts != null && follow_sts.equalsIgnoreCase("false")) {
                    binding.header.hostFollow.setVisibility(GONE); //todo follow visible
                }
                binding.liveCohostView.setVisibility(VISIBLE);

                Glide.with(getContext()).load(hostImage)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(userProfileImageNew);
            }

        }

        webView.getSettings().setJavaScriptEnabled(true);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webView.clearCache(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setSupportZoom(false);
        webView.setBackgroundColor(Color.TRANSPARENT);
        if (isHost) {
            user_type = "host";
            menuBinding.switchVideo.setChecked(!enableCamera);
            menuBinding.switchAudio.setChecked(!enableMic);

            if (lensFacing) {
                menuBinding.switchFlipCamera.setChecked(true);
            } else {
                menuBinding.switchFlipCamera.setChecked(false);
            }
            ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera);
            micStatus = enableMic;
            ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic);
            binding.liveCohostView.setVisibility(VISIBLE);
            binding.liveCohostView.addUser(ZEGOSDKManager.getInstance().expressService.getCurrentUser(), gemList);

            if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                bottomDialogForGift.dismiss();
            }

            if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                giftDialogForMulti.dismiss();
            }

            binding.liveCohostView.updateList();
            handView.setVisibility(GONE);
            mlsTxt.setVisibility(GONE);
            handViewIB.setVisibility(GONE);
            guestButton.setVisibility(GONE);
            //  hostButton.setVisibility(VISIBLE);
            if (mode.equals("private")) {
                hostButton.setVisibility(GONE);
            } else {
                hostButton.setVisibility(VISIBLE);
            }
        } else {
            micStatus = false;
            user_type = "viewer";
            // img_host_profile.setVisibility(VISIBLE);
            binding.liveCohostView.setVisibility(VISIBLE);
//            loginRoom();
            handView.setVisibility(VISIBLE);
            mlsTxt.setVisibility(VISIBLE);
            handViewIB.setVisibility(GONE);
            guestButton.setVisibility(GONE);
            hostButton.setVisibility(GONE);
            checkPk("getvalues");
        }

//        ZEGOLiveStreamingManager.getInstance().addListenersForUserJoinRoom();
//        loginRoom("onCreate");
        binding.liveBottomMenuBar.setVisibility(GONE);

        //com.cashgate.chobi.chobi.profile.LevelsModel
        GestureDetector gestureDetector = new GestureDetector(requireContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {


                return super.onDoubleTap(e);
            }

            @Override
            public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                likepBar.setVisibility(VISIBLE);
                pBarLottie.setVisibility(VISIBLE);
                linear_seat_host_bottom_diamond.setVisibility(GONE);
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                    pkHeartLay.addHeart(Color.parseColor(userLikeColor));
                } else {
                    heartLay.addHeart(Color.parseColor(userLikeColor));
                }
                return super.onSingleTapConfirmed(e);
            }
        });


        closeBtn.setOnClickListener(this);
        handViewIB.setOnClickListener(this);

        btnHeart.setOnClickListener(this);
        texturePk1.setOnTouchListener(likeTouchListener);
        webView.setOnTouchListener(likeTouchListener);
        btnGift.setOnClickListener(this);
        btnGiftLay.setOnClickListener(this);
        btnSend.setOnClickListener(this);
        requestPkButton.setOnClickListener(this);
        pkButton.setOnClickListener(this);
        //newly added - july4
        binding.liveCohostView.setOnCoHostClickListener(this);
        //binding.liveCohostView.setOnClickListener(this);
        mlsTxt.setOnClickListener(this);
        share.setOnClickListener(this);
        live_menu.setOnClickListener(this);
//      img_host_profile.setOnClickListener(getContext());
        binding.header.hostFollow.setOnClickListener(this);

        //newly added
        //binding.pkSelfVideoLayout.setOnClickListener(this);
        binding.pkOtherVideoLayout.setOnClickListener(this);
        binding.pkOtherThirdVideoLayout.setOnClickListener(this);
        binding.pkOtherFourthVideoLayout.setOnClickListener(this);

        //getProfile(com.cashgate.chobi.model.GetSet.getUserId(), "getlimit");
        playGiftAnimation(crown_url, hadersvgaImage);
        playGiftAnimation(crown_url, svgaCommenterend);

        userProfileImageNew.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(view);
                getProfile(hostId, "profile");
            }
        });

        binding.header.ranking.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            App.preventMultipleClick(binding.header.rankingHour);
            String from = "mls";
            LeaderBoardActivity dialog = LeaderBoardActivity.getInstance(getParentFragmentManager(),
                    from,
                    BattleID,
                    liveID,
                    mainStreamName,
                    requireContext(), this, getPKLiveType());
            // dialog.show(getParentFragmentManager(), "leader_board");

        });

        binding.header.rankingHour.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            App.preventMultipleClick(binding.header.ranking);
            String from = "hour";
            LeaderBoardActivity dialog = LeaderBoardActivity.getInstance(getParentFragmentManager(),
                    from,
                    BattleID,
                    liveID,
                    mainStreamName,
                    requireContext(),
                    this, getPKLiveType());

            // dialog.show(getParentFragmentManager(), "leader_board");


        });

        textLevel_Host.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            String from = "hour";
            LeaderBoardActivity dialog = LeaderBoardActivity.getInstance(getParentFragmentManager(),
                    from,
                    BattleID,
                    liveID,
                    mainStreamName,
                    requireContext(),
                    this, getPKLiveType());
            // dialog.show(getParentFragmentManager(), "leader_board");

        });

        Random random = new Random();
        int i1 = random.nextInt(StreamConstants.LIKE_COLOR.length);
        publisherColor = Color.argb(60, random.nextInt(255), random.nextInt(255), random.nextInt(255));
        userLikeColor = StreamConstants.LIKE_COLOR[i1].trim();


        String text = getString(R.string.win_x, "3"); // Replace 42 with your desired value

// Create a SpannableString to apply styles to specific parts of the text
        SpannableString spannableString = new SpannableString(text);

// Define the color for "Win" using ForegroundColorSpan
        // Define the color for "Win" as the color defined in your resources
        int winColor = ContextCompat.getColor(getContext(), R.color.colorPrimary);
        spannableString.setSpan(new ForegroundColorSpan(winColor), 0, 3, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

// Define the color for the rest of the text
        int whiteColor = ContextCompat.getColor(getContext(), R.color.colorWhite);
        spannableString.setSpan(new ForegroundColorSpan(whiteColor), 3, text.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

// Set the styled text in the TextView
//        binding.host1WinCount.setText(spannableString);
//        binding.host2WinCount.setText(spannableString);

        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        rv_viewers.setLayoutManager(linearLayoutManager);
        linearLayoutManager.setStackFromEnd(true);
        viewerListAdapter = new ViewerListViewAdapter(getContext(), tempViewList, "mls");
        rv_viewers.setLayoutManager(new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, true));
//        rv_viewers.addItemDecoration(new OverlapDecoration());
        rv_viewers.setAdapter(viewerListAdapter);
        viewerListAdapter.notifyDataSetChanged();


        commentsAdapter = new CommentsAdapter(getContext(), commentList);
        commentLayoutManager = new CustomLayoutManager(getContext());
        commentLayoutManager.setScrollEnabled(true);
        rv_comments.setLayoutManager(commentLayoutManager);
        rv_comments.setAdapter(commentsAdapter);
        commentsAdapter.notifyDataSetChanged();

        LinearLayoutManager layoutManager1 = new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, true);
        viewerListAAdapter = new ViewerListViewAdapter(getContext(), a_viewer_list, "pk");
        layoutManager1.setStackFromEnd(true);
        recycler_a_viewers.setLayoutManager(layoutManager1);
//        recycler_a_viewers.addItemDecoration(new OverlapDecoration());
        recycler_a_viewers.setHasFixedSize(true);
        recycler_a_viewers.setAdapter(viewerListAAdapter);
        viewerListAAdapter.notifyDataSetChanged();

        LinearLayoutManager layoutManager2 = new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, true);
        viewerListAAdapter1on1 = new ViewerListViewAdapter(getContext(), a_viewer_list, "pk");
        recycler_a_viewers1on1.setLayoutManager(layoutManager2);
        layoutManager2.setStackFromEnd(true);
//        recycler_a_viewers.addItemDecoration(new OverlapDecoration());
        recycler_a_viewers1on1.setHasFixedSize(true);
        recycler_a_viewers1on1.setAdapter(viewerListAAdapter1on1);
        viewerListAAdapter1on1.notifyDataSetChanged();

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false);
        layoutManager.setStackFromEnd(true);
        recycler_b_viewers.setLayoutManager(layoutManager);
        viewerListBViewAdapter = new ViewerListBViewAdapter(getContext(), b_viewer_list);
//        recycler_b_viewers.addItemDecoration(new OverlapDecoration());
        recycler_b_viewers.setHasFixedSize(true);
        recycler_b_viewers.setAdapter(viewerListBViewAdapter);
        viewerListBViewAdapter.notifyDataSetChanged();

        LinearLayoutManager layoutManager1on1 = new LinearLayoutManager(getContext(), RecyclerView.HORIZONTAL, false);
        layoutManager1on1.setStackFromEnd(true);
        recycler_b_viewers1on1.setLayoutManager(layoutManager1on1);
        viewerListBViewAdapter1on1 = new ViewerListBViewAdapter(getContext(), b_viewer_list);
        recycler_b_viewers1on1.setHasFixedSize(true);
        recycler_b_viewers1on1.setAdapter(viewerListBViewAdapter1on1);
        viewerListBViewAdapter1on1.notifyDataSetChanged();

      /*  recycler_b_viewers.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            showPkContributorsViewersList("otherHost", otherLiveID);
        });
        recycler_b_viewers1on1.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            showPkContributorsViewersList("otherHost", otherLiveID);
        });*/
        binding.host2ViewersLay.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Timber.d("ViewerLayoutClickOther");
            showPkContributorsViewersList("otherHost", otherLiveID);
        });
        binding.host2ViewersLay1on1.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Timber.d("ViewerLayoutClickOther");
            showPkContributorsViewersList("otherHost", otherLiveID);
        });
        binding.host1ViewersLay.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Timber.d("ViewerLayoutClickselfHost");
            showPkContributorsViewersList("selfHost", liveID);
        });
        binding.host1ViewersLay1on1.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Timber.d("ViewerLayoutClickselfHost");
            showPkContributorsViewersList("selfHost", liveID);
        });


        mlsTxt.setOnClickListener(v -> {
            try {
                App.preventMultipleClick(v);
                if (gemList != null && gemList.size() < max_cohost_allowed) {
                    if (!checkUserInRequestList(GetSet.getUserId())) {
                        if (!ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                            handView.performClick();
                            sendRequestAsCohost("viewer", GetSet.getUserName(), GetSet.getUserId(), "");
                        } else if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId())) {
                        } else {
                            mlsTxt.setText(getString(R.string.txt_multilive));
                        }
                    } else {
                        Toast.makeText(getContext(), getString(R.string.already_request_received_from_this_host), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(getContext(), "Room is already full!", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        textView_Viewerscount.setOnClickListener(v -> {
            App.preventMultipleClick(v);
//            if (tempViewList != null && !tempViewList.isEmpty()) {
            //nov29
            getStreamViewersInfo("viewers");
            // showPkViewersList(tempViewList, "viewers");

             /*   showpkviewerlistFrom = "viewers";
                initRoomRequestDialog("viewers");*/
//            } else {
//                Toast.makeText(getContext()) R.string.no_guest_found, Toast.LENGTH_SHORT).show();
//            }
        });

        hostButton.setOnClickListener(v -> {
            App.preventMultipleClick(v);
//            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null && isHost) {
            if (isHost) {
                requestPkButton.performClick();
            }
        });

        txtcom.setOnClickListener(onview -> {
            if (isHostChatDisabled) {
                if (isHost) {
                    topBottomSheet();
                } else {
                    Toast.makeText(requireContext(), "Host disabled chat", Toast.LENGTH_SHORT).show();
                }
            } else {
                topBottomSheet();
            }
        });

        guestButton.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            if (gemList != null && gemList.size() < max_cohost_allowed) {
                if (isHost) {
//                showPkViewersList(tempViewList,"request");  //todo uncommand for host request to viewers as cohost
                    if (tempViewList != null && !tempViewList.isEmpty()) {
                        getStreamViewersInfo("request");
                     /*   showpkviewerlistFrom = "request";
                        initRoomRequestDialog("request");*/
                    } else {
                        Toast.makeText(getContext(), R.string.no_guest_found, Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(getContext(), "Room is already full!", Toast.LENGTH_SHORT).show();
            }
        });


        relative_lottie_view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                clickCount++;
                new_count = clickCount;
                touch_count++;
                int totalPrice = gift_price * touch_count;
                Log.e(TAG, "TotalPrice : " + totalPrice + ", touch_count : " + touch_count);
                Log.e(TAG, "TotalPrice : " + com.cashgate.chobi.model.GetSet.getGems());
                if (com.cashgate.chobi.model.GetSet.getGems() >= totalPrice) {
                    tv_lottie_count.setText(clickCount + "");
                    handler.removeCallbacks(removeLayoutRunnable);
                    startTimer();
                } else {
                    clickCount = clickCount - 1;
                    new_count = clickCount;
                    touch_count = (touch_count - 1);
                    sendGiftPusher();
                    tv_lottie_count.setText(/*clickCount + */"1");
                    handler.removeCallbacks(removeLayoutRunnable);
                    relative_lottie_view.setVisibility(GONE);
                    lottieCountDown.setVisibility(GONE);
                    openRechargeDialog();
                }
            }
        });


        lottieCountDown.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {

            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                tv_lottie_count.setText(1 + "");
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
                tv_lottie_count.setText(1 + "");
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {

            }
        });


        overlayView = view.findViewById(R.id.overlayView);

        GestureDetector overLayGesture = new GestureDetector(requireContext(), new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                likepBar.setVisibility(VISIBLE);
                pBarLottie.setVisibility(VISIBLE);
                linear_seat_host_bottom_diamond.setVisibility(GONE);
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                    pkHeartLay.addHeart(Color.parseColor(userLikeColor));
                } else {
                    heartLay.addHeart(Color.parseColor(userLikeColor));

                }
                return super.onDoubleTap(e);
            }

            @Override
            public boolean onSingleTapConfirmed(@NonNull MotionEvent event) {
                int[] location = new int[2];
                rv_comments.getLocationOnScreen(location);
                float x = event.getRawX() - location[0];
                float y = event.getRawY() - location[1];
                View childView = rv_comments.findChildViewUnder(x, y);
                Log.e(TAG, "onTouch: :::::1  " + event.getAction());
                if (childView != null) {
                    App.preventMultipleClick(overlayView);
                    Log.e(TAG, "onTouch: :::::2");
                    int position = rv_comments.getChildAdapterPosition(childView);
                    if (position >= 0 && position < commentList.size()) {
                        Log.e(TAG, "onTouch: :::::3");
                        HashMap<String, String> comment = commentList.get(position);
                        String user_id = comment.get(Constants.TAG_USER_ID);
                        String type = comment.get("type");
                        if (type.equals("handraise")) {

                        } else {
                            Log.e(TAG, "onTouch: :::::4");
                            getProfile(user_id, "profile");
                        }
                    } else {
                    }

                }
                return super.onSingleTapConfirmed(event);
            }
        });
/*
        overlayView.setOnTouchListener((v, event) -> {
            overLayGesture.onTouchEvent(event);
            return true;
        });*/
        overlayView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {


                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    touchX = event.getX();
                    touchY = event.getY();
                    int[] location = new int[2];
                    rv_comments.getLocationOnScreen(location);
                    float x = event.getRawX() - location[0];
                    float y = event.getRawY() - location[1];
                    View childView = rv_comments.findChildViewUnder(x, y);
                    Log.e(TAG, "onTouch: :::::1  " + event.getAction());
                    if (childView != null) {
                        App.preventMultipleClick(v);
                        Log.e(TAG, "onTouch: :::::2");
                        int position = rv_comments.getChildAdapterPosition(childView);
                        if (position >= 0 && position < commentList.size()) {
                            Log.e(TAG, "onTouch: :::::3");
                            HashMap<String, String> comment = commentList.get(position);
                            String user_id = comment.get(Constants.TAG_USER_ID);
                            String type = comment.get("type");
                            if (type.equals("handraise")) {

                            } else {
                                Log.e(TAG, "onTouch: :::::4");
                                getProfile(user_id, "profile");
                            }
                        } else {
                            Toast.makeText(requireContext(), "", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        likepBar.setVisibility(VISIBLE);
                        pBarLottie.setVisibility(VISIBLE);
                        linear_seat_host_bottom_diamond.setVisibility(GONE);
                        handleTouchEvent(true);
                        handlerForLike.postDelayed(showBlastRunnable, TOUCH_PAUSE_DELAY);

                        startProgressUpdates(v);
                    }

                }
                return true;
            }
        });
        roomRequestTV.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            initRoomRequestDialog(roomRequestList);
            // initRoomRequestDialog("roomrequest");
        });


        binding.liveMessageView.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                hideKeyboard(); // Hide the keyboard when the parent layout is touched
                return false;
            }
        });


        initLiveEndDialog();

        if (!isHost) {
//            deleteHandler.postDelayed(deleteRunnable, 10000);
        }


        rv_comments.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                int lastVisibleItem = layoutManager.findLastVisibleItemPosition();
                int totalItemCount = layoutManager.getItemCount();
                if (dy < 0) {
                    // Scrolling up
                    if (previousItemCount == 0) {
                        previousItemCount = totalItemCount;
                    }
                    isCommentsScrolled = true;
                } else if (lastVisibleItem == totalItemCount - 1) {
                    isCommentsScrolled = false;
                    binding.bubbleView.setVisibility(GONE);
                    previousItemCount = 0;
                }
            }
        });

//        requireActivity().getOnBackPressedDispatcher().addCallback(requireActivity(), new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                handleBackPress();
//            }
//        });

    }

    @Override
    public void onPiPModeChanged(boolean isInPiPMode) {

        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) binding.mainHostVideoLayout.getLayoutParams();

        if(isInPiPMode) {
            App.removeFloatingIcon();
            binding.layoutViewers.setVisibility(GONE);
            binding.linearLayout2.setVisibility(GONE);
            binding.liveBottomMenuBar.setVisibility(GONE);
            binding.comment.setVisibility(GONE);
            params.height = ViewGroup.LayoutParams.MATCH_PARENT;

        }else{
            App.showFloatingIcon(requireContext());
            binding.layoutViewers.setVisibility(VISIBLE);
            binding.linearLayout2.setVisibility(VISIBLE);
            binding.liveBottomMenuBar.setVisibility(VISIBLE);
            binding.comment.setVisibility(VISIBLE);
            params.height = 0;
        }
        binding.mainHostVideoLayout.setLayoutParams(params);

    }


    public class BlockedUsersAdapter extends RecyclerView.Adapter<BlockedUsersAdapter.ViewHolder> {

        public interface OnUnblockListener {
            void onUnblockClick(BlockedUser.Result user);
        }

        private List<BlockedUser.Result> userList;
        private OnUnblockListener listener;

        public BlockedUsersAdapter(List<BlockedUser.Result> userList, OnUnblockListener listener) {
            this.userList = userList;
            this.listener = listener;
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvUserName;
            Button btnUnblock;
            RoundedImageView profileImage;
            SVGAImageView svgaImageView;

            public ViewHolder(View itemView) {
                super(itemView);
                tvUserName = itemView.findViewById(R.id.tvUserName);
                btnUnblock = itemView.findViewById(R.id.btnUnblock);
                profileImage = itemView.findViewById(R.id.profileImage);
                svgaImageView = itemView.findViewById(R.id.svgaCommenter);
            }
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_blocked_user_new, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            BlockedUser.Result user = userList.get(position);
            holder.tvUserName.setText(user.getName());
            holder.btnUnblock.setOnClickListener(v -> listener.onUnblockClick(user));
            Glide.with(context)
                    .load(userList.get(position).getUserImage())
                    .placeholder(R.drawable.default_profile_image)
                    .into(holder.profileImage);

            playGiftAnimation(user.getCrown_url(),holder.svgaImageView);
        }

        @Override
        public int getItemCount() {
            return userList.size();
        }
    }

    private void showBlockedUsersBottomSheet() {
        View view = LayoutInflater.from(getContext()).inflate(R.layout.bottomsheet_blocked_users, null);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerBlockedUsers);
        SwipeRefreshLayout swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        LinearLayout noBlockUser = view.findViewById(R.id.no_block_user);

        BottomSheetDialog dialog = new BottomSheetDialog(getContext(), R.style.Bottom_WhiteDialogNew);
        dialog.setContentView(view);

        List<BlockedUser.Result> blockedList = new ArrayList<>();
        blockedUsersAdapter = new BlockedUsersAdapter(blockedList, user -> {
            //Toast.makeText(getContext()) "Unblocked: " + user.getUserName(), Toast.LENGTH_SHORT).show();
            //need to call api

            blockedList.remove(user);
            blockedUsersAdapter.notifyDataSetChanged();

            AlertDialog alertDialog = new Builder(getContext())
                    .setTitle(getString(R.string.user_unblc))
                    .setMessage(getString(R.string.are_you_sure_wantto_unblock))
                    .setNegativeButton(getString(R.string.cancel), null)
                    .setPositiveButton(getString(R.string.yes), null) // set listener later
                    .create();

            alertDialog.setOnShowListener(dialogInterface -> {
                Button yesButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE);
                yesButton.setOnClickListener(v -> {
                    try {
                        BlockUserId = user.getUserId();
                        sendBlockComment("block", "1");
                        dialog.dismiss();
                        alertDialog.dismiss(); // now safely dismiss(getContext())specific dialog
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                });
            });

            alertDialog.show();
        });

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(blockedUsersAdapter);

        offset_block = 0;
        isLastPage = false;
        isLoading = false;
        blockedList.clear();
        blockedUsersAdapter.notifyDataSetChanged();

        // Load first page
        loadBlockedUsersPaginated(offset_block, limit_block, blockedList, blockedUsersAdapter, swipeRefreshLayout, recyclerView, noBlockUser);
        // Pull-to-refresh logic
        swipeRefreshLayout.setOnRefreshListener(() -> {
            offset_block = 0;
            isLastPage = false;
            blockedList.clear();
            blockedUsersAdapter.notifyDataSetChanged();
            loadBlockedUsersPaginated(offset_block, limit_block, blockedList, blockedUsersAdapter, swipeRefreshLayout, recyclerView, noBlockUser);
        });

        // Load more when scroll reaches bottom
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                super.onScrolled(rv, dx, dy);
                if (!rv.canScrollVertically(1) && !isLoading && !isLastPage) {
                    offset_block++;
                    loadBlockedUsersPaginated(offset_block, limit_block, blockedList, blockedUsersAdapter, swipeRefreshLayout, recyclerView, noBlockUser);
                }
            }
        });

        dialog.show();
    }

    private void loadBlockedUsersPaginated(int offset, int limit, List<BlockedUser.Result> list,
                                           BlockedUsersAdapter adapter, SwipeRefreshLayout swipeRefreshLayout, RecyclerView recyclerView, LinearLayout noBlockUser) {
        isLoading = true;

        apiInterface.getBlockedUsers(GetSet.getUserId(), offset, limit)
                .enqueue(new Callback<BlockedUser>() {
                    @Override
                    public void onResponse(Call<BlockedUser> call, Response<BlockedUser> response) {

                        Log.e(TAG, "bLOCKEDUSERRESPONSE : " + new Gson().toJson(response.body()));
                        isLoading = false;
                        swipeRefreshLayout.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null && response.body().getResult() != null) {
                            recyclerView.setVisibility(VISIBLE);
                            System.out.println("print one -->");
                            List<BlockedUser.Result> results = response.body().getResult();
                            if (results.size() < limit) isLastPage = true;
                            list.addAll(results);
                            adapter.notifyDataSetChanged();
                        } else {
                            System.out.println("print two -->");
                            noBlockUser.setVisibility(VISIBLE);

                        }
                    }

                    @Override
                    public void onFailure(Call<BlockedUser> call, Throwable t) {
                        isLoading = false;
                        swipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(requireContext(), "Failed to load users", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void handleBackPress() {
        if (isHost) {
            closeConfirmDialog(getString(R.string.stop_publish_description));
        } else {
            if (ZEGOLiveStreamingManager.getInstance().isAudience(GetSet.getUserId())) {
                closeConfirmDialog();
            } else {
                closeConfirmDialog(getString(R.string.really_want_exit));
            }
        }
    }


    private int previousItemCount = 0;

    private void showNewItemsCount() {
        int currentItemCount = commentList.size();
        int newItemsCount = currentItemCount - previousItemCount;

        if (newItemsCount > 0) {
            binding.bubbleView.setText(String.format(getString(R.string.d_new_comments), Util.formatArToNumber(String.valueOf(newItemsCount))));
            binding.bubbleView.setVisibility(VISIBLE);
        } else {
            binding.bubbleView.setVisibility(GONE);
        }
        commentsAdapter.notifyItemInserted(commentList.size() - 1);

        binding.bubbleView.setOnClickListener(v -> {
            rv_comments.smoothScrollToPosition(commentList.size() - 1);
            isCommentsScrolled = false;
            previousItemCount = 0;
            binding.bubbleView.setVisibility(GONE);
        });
    }


    public void initPusher() {
        //                .setCluster("mt1")
        HttpChannelAuthorizer channelAuthorizer = new HttpChannelAuthorizer(Constants.PUSHER_AUTH_URL);
        PusherOptions options = new PusherOptions()
                .setCluster("ap2")
                .setChannelAuthorizer(channelAuthorizer);

        pusher = new Pusher(Constants.PUSHER_KEY, options);
        Log.e("Pusher authorization:", new Gson().toJson(channelAuthorizer));
        CertificatePinner certifyPinner = new CertificatePinner.Builder()
                .add(Constants.DOMAIN, Constants.DOMAIN_CERTIFICATE)
                .build();

        OkHttpClient httpClient = new OkHttpClient.Builder()
                // .certificatePinner(certifyPinner) // Uncomment if using certificate pinning
                .addNetworkInterceptor(new HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .callTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(new UserAgentInterceptor())
                .authenticator(new TokenAuthendicatior(requireContext())) // ✅ Fixed the missing closing parenthesis
                .addNetworkInterceptor(new Interceptor() {
                    @Override
                    public okhttp3.Response intercept(@NotNull Chain chain) throws IOException {
                        Request original = chain.request();
                        Request.Builder requestBuilder = original.newBuilder()
                                .addHeader(com.cashgate.chobi.utils.Constants.TAG_AUTHORIZATION,
                                        com.cashgate.chobi.model.GetSet.getAuthToken() != null ? com.cashgate.chobi.model.GetSet.getAuthToken() : "")
                                .addHeader("Connection", "close")
                                .addHeader(com.cashgate.chobi.utils.Constants.TAG_USER_ID,
                                        com.cashgate.chobi.model.GetSet.getUserId() != null ? com.cashgate.chobi.model.GetSet.getUserId() : "");

                        Timber.tag(TAG).i("getClient: %s", "-" + com.cashgate.chobi.model.GetSet.getAuthToken());
                        Log.d(TAG, "intercept_userId: " + com.cashgate.chobi.model.GetSet.getUserId());

                        Request request = requestBuilder.build();
                        return chain.proceed(request);
                    }
                })
                .build();

//          .addInterceptor(new UserAgentInterceptor(INTERCEPTOR_VALUE))

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Constants.PUSHER_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(httpClient)
                .build();

        pusherService = retrofit.create(PusherService.class);
        pusher.connect(new ConnectionEventListener() {
            @Override
            public void onConnectionStateChange(ConnectionStateChange change) {
                Log.e(TAG, "State changed to " + change.getCurrentState() +
                        " from " + change.getPreviousState());
            }

            @Override
            public void onError(String message, String code, Exception e) {
//                pusher.disconnect();
//                initPusher();
                Log.e(TAG, "Pusher There was a problem connecting! " + code + ":::" + message + ":::::" + e);
            }
        }, ConnectionState.ALL);

        //common private channel
        channel = pusher.subscribePrivate("private-" + liveID, new PrivateChannelEventListener() {
            @Override
            public void onEvent(PusherEvent event) {
                Log.i("Pusher", "Received event: " + event.getData());
            }

            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher", "Authentication failure: " + message + "::::" + e);
                e.printStackTrace();

            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.i(TAG_ZEGO_PUSHER, "Subscribed to private channel: " + channelName);
                getStreamDetails(liveID, "", "", "", "", "");

                if (!isHost) {
                    subscribeStream("single", "pusheronConnect");
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        sendUserJoined();
                    }, 5000); // 5 seconds
                }
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (!isAdded() || isWelcomeMessageAdded) return;
                        if (isWelcomeMessageAdded) return;
                        HashMap<String, String> map = new HashMap<>();
                        map.put(Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId());
                        map.put(Constants.TAG_USER_NAME, "Chobi");
                        map.put(Constants.TAG_USER_IMAGE, "");
                        map.put(Constants.TAG_MESSAGE, getString(R.string.live_welcome_msg));
                        map.put(Constants.TAG_TYPE, "welcome");
                        map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                        addComment(map);
                    }
                });
            }
        });

        //Own user bind chaneel
        userChannel = pusher.subscribePrivate("private-" + GetSet.getUserId(), new PrivateChannelEventListener() {
            @Override
            public void onEvent(PusherEvent event) {
                Log.i("Pusher", "Received event: " + event.getData());
            }

            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher", "Authentication failure: " + message);
                e.printStackTrace();
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.i(TAG_ZEGO_PUSHER, "Subscribed to private channel: " + channelName);
            }
        });


        channel.bind("viewersinfo", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher viewersinfo", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher viewersinfo", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher viewersinfo: onEvent" + event.getData());
                if (isAdded() && getActivity() != null) {
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            JSONObject data = null;
                            try {
                                data = new JSONObject(event.getData());
                                //String status = data.getString("status");
                                Gson gson = new Gson();
                                StreamDetails tempDetails = gson.fromJson("" + data, StreamDetails.class);
                                targetStreamId = tempDetails.getStreamName();
                                rememberCrownsFromStreamDetails(tempDetails);
                                //  refreshPkTopGifterCrownsFromCache();

                                if (targetStreamId != null && targetStreamId.equals(liveID)) {
                                    textView_Viewerscount.setText(tempDetails.getWatchCount() != null ? Util.formatNumberToAbbreviation(Long.parseLong(tempDetails.getWatchCount())) : "0");
                                }

                                try {
                                    long watchCount = Long.parseLong(tempDetails.getWatchCount());
                                    binding.itemLayJoined.setVisibility(watchCount > 0 ? View.VISIBLE : View.GONE);
                                } catch (Exception e) {
                                    binding.itemLayJoined.setVisibility(View.GONE);
                                }

                                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                                    watchCount = tempViewList.size() + "";
                                    // Remove items not present in the new data
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                        // crash log fixes
                                        try {
                                            tempViewList.removeIf(existingViewer ->
                                                    tempDetails.getLiveViewers().stream()
                                                            .noneMatch(newViewer -> existingViewer.getUserId().equals(newViewer.getUserId()))
                                            );

                                            tempDetails.getLiveViewers().stream()
                                                    .filter(newViewer -> tempViewList.stream()
                                                            .noneMatch(existingViewer -> existingViewer.getUserId().equals(newViewer.getUserId())))
                                                    .forEach(newViewer -> {
                                                        int insertedIndex = tempViewList.size();
                                                        tempViewList.add(newViewer);
                                                    });
                                            // Create a custom ItemAnimator
                                            RecyclerView.ItemAnimator itemAnimator = new DefaultItemAnimator() {
                                                @Override
                                                public long getChangeDuration() {
                                                    return 0;  // Set the duration to 0 to disable change animations
                                                }
                                            };
                                            // Set the custom ItemAnimator
                                            rv_viewers.setItemAnimator(itemAnimator);

                                            viewerListAdapter.notifyDataSetChanged();
                                        } catch (Exception error1) {
                                            Log.e(TAG, "excepition_error" + error1.getMessage());
                                        }
                                    }

                                    if (isHost && tempViewList != null && tempViewList.size() > 0) {
                                        if (isEnableMultiLive) {
                                            guestButton.setVisibility(GONE);
                                        } else {
                                            guestButton.setVisibility(VISIBLE);
                                        }
                                    } else {
                                        guestButton.setVisibility(GONE);
                                    }

                                    if (isHost && tempViewList.isEmpty() && roomRequestLay.getVisibility() == VISIBLE) {
                                        roomRequestLay.setVisibility(GONE);
                                        roomRequestList.clear();
                                    }

                                    if (tempViewList != null && !tempViewList.isEmpty()) {
                                        rv_viewers.setVisibility(GONE);
                                        binding.header.hostFollow.setVisibility(GONE);
                                    } else {
                                        rv_viewers.setVisibility(GONE);
                                    }
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    });
                }

            }
        });

        channel.bind("streamInfo", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher streamInfo", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher streamInfo", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher streamInfo: onEvent" + event.getData());
                if (!isAdded()) return;
                try {
                    JSONObject data = new JSONObject(event.getData());
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (data.optString("status").equals("false")) {
                                // TODO: stop the stream.
                                return;
                            }
                            Gson gson = new Gson();
                            StreamDetails tempDetails = gson.fromJson("" + data, StreamDetails.class);
                            if (tempDetails.getName().equals(liveID)) {

                                targetStreamId = tempDetails.getName();

                                gemList.clear();
                                gemList.addAll(tempDetails.getStreamCohostList());

                                updateView(cohostList);
                                binding.liveCohostView.updateGemList(gemList);
                                if (isHost) {
                                    if (gemList.size() > 1) {
                                        Log.e(TAG, "run: hostbtn 1");
                                        hostButton.setVisibility(GONE);
                                    } else {
                                        /*    hostButton.setVisibility(VISIBLE);*/
                                        if (isEnablePk) {
                                            Log.e(TAG, "run: hostbtn 2");
                                            hostButton.setVisibility(GONE);
                                        } else {
                                            Log.e(TAG, "run: hostbtn 3");
                                            // hostButton.setVisibility(VISIBLE);
                                            if (mode.equals("private")) {
                                                hostButton.setVisibility(GONE);
                                            } else {
                                                hostButton.setVisibility(VISIBLE);
                                            }
                                        }
                                    }
                                }

                                updateGemView();
                                /*if (tempDetails.getHourly_ranking() !=null) {
                                    host_hide.setVisibility(VISIBLE);
                                    textLevel_Host.setText("Hourly Ranking : " + tempDetails.getHourly_ranking());
                                      *//*  Glide.with(requireContext())
                                                .load(Util.calculateTier(requireContext(), Integer.parseInt(tempDetails.getUser_level()), last_gifted_date))
                                                .into(levelIVV);*//*

                                }*/
                            }
                        }
                    });

                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        });


        channel.bind("live_announcement", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG, "pusher live_announcement onAuthenticationFailure: " + message + ":::" + e.getMessage());
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG, "pusher live_announcement onSubscriptionSucceeded: " + channelName);

            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "pusher live_announcement onEvent: " + event.getData());
                if (!isAdded()) return;
                try {
                    JSONObject data = new JSONObject(event.getData());
                    String type = data.optString("type");
                    switch (type) {
                        case "galaxy_gift":
                            int giftCount = data.optInt("gift_count"); //todo galaxy count need to change
                            for (int i = 0; i < giftCount; i++) {
                                galaxyArray.put(data);
                            }
                            break;
                        default:
                            galaxyArray.put(data);
                    }

                    galaxyGiftAnimation();
                } catch (JSONException e) {
                    Log.e(TAG, "pusher galaxyGift onEvent: ");
                    e.printStackTrace();
                }


            }
        });


        channel.bind("pkstreamInfo", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher pkstreamInfo", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher pkstreamInfo", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onError(String message, Exception e) {
                PrivateChannelEventListener.super.onError(message, e);
                Log.e(TAG, "onError: ::::::::" + message + ":::" + e);
            }

            @Override
            public void onEvent(PusherEvent event) {
                if (!isAdded()) return;
                try {
                    JSONObject data = new JSONObject(event.getData());
                    Log.e("AnuPrakash", "1"+data.toString() );
                    Log.e(TAG_ZEGO_PUSHER, "Pusher pkstreamInfo: onEvent: called forUserId::" + data.optString("for_user_id"));
                    if (data.optString("for_user_id").equalsIgnoreCase(GetSet.getUserId())) {
                        Log.e("AnuPrakash", "Pusher pkstreamInfo: onEvent:1" + new Gson().toJson(event.getData()));
                        JSONArray datas = data.getJSONArray("result");
                        requireActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Log.e(TAG, "run: :::::::::1 gone");
                                binding.pkOtherThirdVideoLayout.setVisibility(GONE);
                                binding.pkOtherFourthVideoLayout.setVisibility(GONE);
                                PKService.PKBattleInfo pkBattleInfo = pkBattleInfoGlobal;
                                if (pkViewList != null) {
                                    pkViewList.clear();
                                }
                                pkViewOpponentsList.clear();
                                pkViewList = new ArrayList<>();
                                Gson gson = new Gson();
                                Type listType = new TypeToken<ArrayList<StreamDetails>>() {
                                }.getType();
                                List<StreamDetails> streams = gson.fromJson(datas.toString(), listType);

                                StreamDetails currentUserStream = null;
                                String currentUserTeam = null;
                                StreamDetails teamMember = null;
                                List<StreamDetails> opponents = new ArrayList<>();

                                if (!isHost) {
                                    // Get the 0th position's HOST userID from pkUserList
                                    if (pkBattleInfo != null && pkBattleInfo.pkUserList != null) {
                                        String hostUserId = pkBattleInfo.pkUserList.get(0).userID;

                                        // Find the host user in the stream list
                                        for (StreamDetails stream : streams) {
                                            if (stream.getPublisherId().equals(hostUserId)) {
                                                currentUserStream = stream;
                                                currentUserTeam = stream.team;
                                                break;
                                            }
                                        }
                                    }
                                } else {
                                    // Identify current user and their team
                                    for (StreamDetails stream : streams) {
                                        if (stream.getPublisherId().equals(GetSet.getUserId())) {
                                            currentUserStream = stream;
                                            currentUserTeam = stream.team;
                                            break;
                                        }
                                    }
                                }


                                // Separate team member and opponents --- in future add && !stream.getPublisherId().equals(currentUserStream.getPublisherId())(getContext())to avoid duplicate user
                                for (StreamDetails stream : streams) {
                                    if (currentUserStream != null && currentUserStream.getPublisherId() != null) {
                                        if (!stream.getPublisherId().equals(GetSet.getUserId()) && !Objects.equals(stream.getPublisherId(), currentUserStream.getPublisherId())) {
                                            if (stream.getTeam() != null && stream.getTeam().equals(currentUserTeam)) {
                                                teamMember = stream;
                                            } else {
                                                opponents.add(stream);
                                            }
                                        }
                                    }
                                }

                                // Arrange the streams
                                if (currentUserStream != null) {
                                    pkViewList.add(currentUserStream);
                                }
                                // 1st position
                                Log.d(TAG_ZEGO, "pkstreaminfoCurrentUser" + new Gson().toJson(currentUserStream));
                                Log.d(TAG_ZEGO, "LiveTypeInPKStrea" + getPKLiveType());
                                if (getPKLiveType().equals(OneXOne)) {
                                    if (!isHost) {
                                        pkViewList.clear();
                                        pkViewList.addAll(streams);

                                    } else {
                                        if (currentUserStream != null) {
                                            pkViewList.clear();
                                            pkViewList.add(currentUserStream);

                                            for (StreamDetails stream : streams) {
                                                if (!Objects.equals(stream.getPublisherId(), currentUserStream.getPublisherId())) {
                                                    pkViewList.add(stream);
                                                    break;
                                                }
                                            }
                                        } else {
                                            pkViewList.addAll(opponents);
                                        }
                                    }

                                    binding.pkProfileLay3.setVisibility(GONE);
                                    binding.pkProfileLay4.setVisibility(GONE);
                                } else {
                                    if (!opponents.isEmpty()) {
                                        pkViewOpponentsList.add(opponents.get(0));
                                        pkViewList.add(opponents.get(0)); // 2nd position
                                    }
                                    if (teamMember != null) {
                                        pkViewList.add(teamMember); // 3rd position
                                    }
                                    if (opponents.size() > 1) {
                                        pkViewOpponentsList.add(opponents.get(1));
                                        pkViewList.add(opponents.get(1)); // 4th position
                                    }

                                }


                                List<StreamDetails> dummyPkViewList = new ArrayList<>(pkViewList);
                                Log.e(TAG_ZEGO, "PkViewListDummy" + new Gson().toJson(dummyPkViewList));
                                Log.e(TAG_ZEGO, "PkViewList+" + pkViewList.size());


                                if (isHost) {
                                    for (StreamDetails details : pkViewList) {
                                        if (Objects.equals(details.getPublisherId(), GetSet.getUserId())) {
                                            mainPKBattleTeam = details.getTeam();
                                            Log.e(TAG, "run: 1 mainPKBattleTeam " + mainPKBattleTeam);
                                        }
                                    }
                                }


                                for (int i = 0; i < pkViewList.size(); i++) {
                                    Log.e("TAG_SCORE_COUNT", "run: ::::pkviewList " + i + "::::" + new Gson().toJson(pkViewList.get(i)));
                                    if(isAdded()) {
                                        try {
                                            tempViewList.clear();
                                            gemList.clear();
                                            if (i == 0) {
                                                StreamDetails tempDetails = pkViewList.get(0);
                                                pk_stream_details_host_one = pkViewList.get(0);

                                                if (tempDetails.getStatus().equals("false")) {
                                                    // TODO: stop the stream.
                                                    return;
                                                }

                                                updateTopGifters4PK(tempDetails);

                                                if (!liveID.equals(tempDetails.getName())) {
                                                    other_userName1 = tempDetails.getPostedBy();
                                                    other_userId = tempDetails.getPublisherId();
                                                    other_userImage = tempDetails.getPublisherImage();
                                                    other_liveId = tempDetails.getName();
                                                } else {
                                                    totalLikeCount = Integer.parseInt(tempDetails.getTotal_like_count() + "");
//                                                textView_likecount.setText(Util.formatNumberToAbbreviation(totalLikeCount) + "");
                                                }
                                                other_userName1 = tempDetails.getPostedBy();
                                                if (pk_stream_details_host_one.getBattleStreamerList().size() > 0) {
                                                    gem_earned_host1 = pk_stream_details_host_one.getBattleStreamerList().get(0).getGemEarned();
                                                    blast_like_gems_host1 = pk_stream_details_host_one.getBattleStreamerList().get(0).getBlastLikeGems();
                                                    twox_gems_host1 = pk_stream_details_host_one.getBattleStreamerList().get(0).getTwoxGems();
                                                    threex_gems_host1 = pk_stream_details_host_one.getBattleStreamerList().get(0).getThreexGems();
                                                    total_pk_gems_host1 = gem_earned_host1 + blast_like_gems_host1 + twox_gems_host1 + threex_gems_host1;
                                                    Log.e("TAG_SCORE_COUNT", total_pk_gems_host1 + ", " + gem_earned_host1 + ", " + blast_like_gems_host1 + ", " + twox_gems_host1 + ", " + threex_gems_host1);
                                                    total_without_blast_host1 = tempDetails.getBattleStreamerList().get(0).getGemEarned();

                                                } else {
                                                    if (!isBattleStarted) {
                                                        total_without_blast_host1 = tempDetails.getStreamCohostList().get(0).getGemEarned();
                                                    }
                                                }


                                                Log.e("PrakashMani", "Gem Earned3:::" + userId);
                                                Log.e("PrakashMani", "Gem Earned3:::" + pk_stream_details_host_one.getPublisherId());

                                                if (hostId.equals(pk_stream_details_host_one.getPublisherId())) {
                                                    tv_diamond.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
                                                }

                                                targetStreamId = tempDetails.getName();
                                                gemList.addAll(tempDetails.getStreamCohostList());
                                                binding.txtViewHeadingNewPk1.setText(tempDetails.getPostedBy() + "");
                                                Glide.with(requireContext())
                                                        .load(AdminData.mediaURL + tempDetails.getPublisherImage())
                                                        .placeholder(R.mipmap.ic_launcher)
                                                        .error(R.mipmap.ic_launcher)
                                                        .into(binding.userProfileImageNewPk1);

                                                Log.e(TAG, "run: :::::diamond:::1" + total_without_blast_host1);

                                                host1Image = AdminData.mediaURL + tempDetails.getPublisherImage();
                                                binding.tvDiamondPk1.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
                                                vote1 = Integer.parseInt(tempDetails.getTotalGemEarning());

                                                Log.e(TAG, "other_userId : " + other_userId + ", otherUserID" + otherUserID);

                                                JSONObject jsonObject = datas.getJSONObject(0);
                                                if (jsonObject.has("team_a_winning_count")) {
                                                    binding.winningcountPk1.setVisibility(VISIBLE);
                                                    binding.winningcountPk2.setVisibility(VISIBLE);
                                                    String teamAWinningCountValue = tempDetails.getTeamAWinningCount().getWinningCount();
                                                    String teamBWinningCountValue = tempDetails.getTeamBWinningCount().getWinningCount();
                                                    if (!is2on2PK())
                                                        binding.txtWincountPk1.setText(tempDetails.getTeamAWinningCount().getUserId().equalsIgnoreCase(tempDetails.getPublisherId()) ? teamAWinningCountValue : teamBWinningCountValue);
                                                    //  binding.txtWincountPk2.setText(tempDetails.getTeamBWinningCount().getUserId().equalsIgnoreCase(otherUserID) ? teamBWinningCountValue : teamAWinningCountValue);
                                                } else {
                                                    binding.winningcountPk1.setVisibility(GONE);
                                                    binding.winningcountPk2.setVisibility(GONE);
                                                }
                                                if (!isHost) {
                                                    if (tempDetails.getChat_disable().equals("true")) {
                                                        isHostChatDisabled = true;
                                                    } else {
                                                        isHostChatDisabled = false;
                                                    }
                                                    if (tempDetails.getFollow().equals("true")) {
                                                        binding.followBtnPK1.setVisibility(GONE);
                                                    } else {
                                                        binding.followBtnPK1.setVisibility(VISIBLE);
                                                    }
                                                } else {
                                                    binding.followBtnPK1.setVisibility(GONE);
                                                }

                                                binding.followBtnPK1.setOnClickListener(v -> {
                                                    App.preventMultipleClick(v);
                                                    followUser("false", tempDetails.publisherId, tempDetails.postedBy, false);
                                                    tempDetails.setFollow("true");
                                                    binding.followBtnPK1.setVisibility(GONE);
                                                });
                                            }
                                            else if (i == 1) {
                                                StreamDetails tempDetails = pkViewList.get(1);
                                                pk_stream_details_host_two = pkViewList.get(1);
                                                if (pkBattleInfo != null && pkBattleInfo.pkUserList != null) {
                                                    for (int j = 0; j < pkBattleInfo.pkUserList.size(); j++) {
                                                        PKUser pkUser = pkBattleInfo.pkUserList.get(j);
                                                        if (pkUser.userID.equals(tempDetails.getPublisherId())) {
                                                            setPk2ndStreamAndView(pkUser, tempDetails);
                                                            openSpeechViewAndCamera(pkUser.userID, pkUser.isCameraOpen());
                                                            break;
                                                        }
                                                    }

                                                }
                                                if (tempDetails.getStatus().equals("false")) {
                                                    // TODO: stop the stream.
                                                    return;
                                                }

                                                updateTopGifters4PK(tempDetails);

                                                if (!liveID.equals(tempDetails.getName())) {
                                                    other_userName2 = tempDetails.getPostedBy();
                                                    other_userId = tempDetails.getPublisherId();
                                                    other_userImage = tempDetails.getPublisherImage();

                                                    other_liveId = tempDetails.getName();
                                                } else {
                                                    totalLikeCount = Integer.parseInt(tempDetails.getTotal_like_count() + "");
//                                                textView_likecount.setText(Util.formatNumberToAbbreviation(totalLikeCount) + "");
                                                }

                                                other_userName2 = tempDetails.getPostedBy();

                                                if (pk_stream_details_host_two.getBattleStreamerList().size() > 0) {
                                                    gem_earned_host2 = pk_stream_details_host_two.getBattleStreamerList().get(0).getGemEarned();
                                                    blast_like_gems_host2 = pk_stream_details_host_two.getBattleStreamerList().get(0).getBlastLikeGems();
                                                    twox_gems_host2 = pk_stream_details_host_two.getBattleStreamerList().get(0).getTwoxGems();
                                                    threex_gems_host2 = pk_stream_details_host_two.getBattleStreamerList().get(0).getThreexGems();
                                                    total_without_blast_host2 = gem_earned_host2 /*+ twox_gems_host2 + threex_gems_host2*/;
                                                    total_pk_gems_host2 = gem_earned_host2 + blast_like_gems_host2 + twox_gems_host2 + threex_gems_host2;
                                                    Log.e("TAG_SCORE_COUNT", total_pk_gems_host2 + ", " + gem_earned_host2 + ", " + blast_like_gems_host2 + ", " + twox_gems_host2 + ", " + threex_gems_host2);
                                                } else {
                                                    total_without_blast_host2 = tempDetails.getStreamCohostList().get(0).getGemEarned();
                                                }
                                                targetStreamId = tempDetails.getName();
                                                gemList.addAll(tempDetails.getStreamCohostList());

                                                Log.e(TAG, "run: :::::diamond:::2" + total_without_blast_host2);
                                                binding.tvDiamondPk2.setText(Util.formatNumberToAbbreviation(total_without_blast_host2) + "");
                                                vote2 = Integer.parseInt(tempDetails.getTotalGemEarning());

                                                Log.e(TAG, "other_userId : " + other_userId + ", otherUserID" + otherUserID);
                                                //  if (isBattleStarted) {
                                                JSONObject jsonObject = datas.getJSONObject(1);
                                                if (jsonObject.has("team_a_winning_count")) {
                                                    binding.winningcountPk1.setVisibility(VISIBLE);
                                                    binding.winningcountPk2.setVisibility(VISIBLE);
                                                    String teamAWinningCountValue = tempDetails.getTeamAWinningCount().getWinningCount();
                                                    String teamBWinningCountValue = tempDetails.getTeamBWinningCount().getWinningCount();
                                                    if (!is2on2PK())
                                                        binding.txtWincountPk2.setText(tempDetails.getTeamBWinningCount().getUserId().equalsIgnoreCase(tempDetails.getPublisherId()) ? teamBWinningCountValue : teamAWinningCountValue);
                                                    // binding.txtWincountPk1.setText(tempDetails.getTeamAWinningCount().getUserId().equalsIgnoreCase(hostId) ? teamAWinningCountValue : teamBWinningCountValue);
                                                } else {
                                                    binding.winningcountPk1.setVisibility(GONE);
                                                    binding.winningcountPk2.setVisibility(GONE);
                                                }


                                                // chnages By Prakash
                                            }
                                            else if (i == 2) {
                                                StreamDetails tempDetails = pkViewList.get(2);
                                                pk_stream_details_host_three = pkViewList.get(2);
                                                if (pkBattleInfo != null && pkBattleInfo.getAcceptedPkUserList() != null) {
                                                    for (PKUser pkUser : pkBattleInfo.getAcceptedPkUserList()) {
                                                        if (pkUser != null && tempDetails != null && pkUser.userID.equals(tempDetails.getPublisherId())) {
                                                            if (pkViewList != null && pkViewList.size() <= 3) {
                                                                Log.e(TAG, "run: :::::::check::1");
                                                                setPk4thStreamAndView(pkUser, tempDetails);
                                                            } else {
                                                                Log.e(TAG, "run: :::::::check::2 third: " + (binding.pkOtherThirdVideoLayout.getVisibility() == VISIBLE) + ", fourth: " + (binding.pkOtherFourthVideoLayout.getVisibility() == VISIBLE));
                                                                setPk3rdStreamAndView(pkUser, tempDetails);
                                                            }

                                                            openSpeechViewAndCamera(pkUser.userID, pkUser.isCameraOpen());
                                                            break;
                                                        }
                                                    }
                                                }

                                                if (tempDetails.getStatus().equals("false")) {
                                                    // TODO: stop the stream.
                                                    return;
                                                }

                                                updateTopGifters4PK(tempDetails);

                                                if (!liveID.equals(tempDetails.getName())) {
                                                    other_userName3 = tempDetails.getPostedBy();
                                                    other_userId = tempDetails.getPublisherId();
                                                    other_userImage = tempDetails.getPublisherImage();

                                                    other_liveId = tempDetails.getName();
                                                } else {
                                                    totalLikeCount = Integer.parseInt(tempDetails.getTotal_like_count() + "");
//                                                textView_likecount.setText(Util.formatNumberToAbbreviation(totalLikeCount) + "");
                                                }
                                                other_userName3 = tempDetails.getPostedBy();
                                                if (pk_stream_details_host_three.getBattleStreamerList().size() > 0) {
                                                    gem_earned_host2 = pk_stream_details_host_three.getBattleStreamerList().get(0).getGemEarned();
                                                    blast_like_gems_host2 = pk_stream_details_host_three.getBattleStreamerList().get(0).getBlastLikeGems();
                                                    twox_gems_host2 = pk_stream_details_host_three.getBattleStreamerList().get(0).getTwoxGems();
                                                    threex_gems_host2 = pk_stream_details_host_three.getBattleStreamerList().get(0).getThreexGems();
                                                    total_without_blast_host2 = gem_earned_host2 /*+ twox_gems_host2 + threex_gems_host2*/;
                                                    total_pk_gems_host2 = gem_earned_host2 + blast_like_gems_host2 + twox_gems_host2 + threex_gems_host2;
                                                    Log.e(TAG, total_pk_gems_host2 + ", " + gem_earned_host2 + ", " + blast_like_gems_host2 + ", " + twox_gems_host2 + ", " + threex_gems_host2);
                                                } else {
                                                    total_without_blast_host2 = tempDetails.getStreamCohostList().get(0).getGemEarned();
                                                }
                                                targetStreamId = tempDetails.getName();
                                                gemList.addAll(tempDetails.getStreamCohostList());

                                                vote2 = Integer.parseInt(tempDetails.getTotalGemEarning());

                                                Log.e(TAG, "other_userId : " + other_userId + ", otherUserID" + otherUserID);
                                                //  if (isBattleStarted) {
                                                JSONObject jsonObject = datas.getJSONObject(1);
                                                if (jsonObject.has("team_a_winning_count")) {

                                                    binding.winningcountPk1.setVisibility(VISIBLE);
                                                    binding.winningcountPk2.setVisibility(VISIBLE);

                                                    String teamAWinningCountValue = tempDetails.getTeamAWinningCount().getWinningCount();
                                                    String teamBWinningCountValue = tempDetails.getTeamBWinningCount().getWinningCount();
                                                    if (!is2on2PK())
                                                        binding.txtWincountPk2.setText(tempDetails.getTeamBWinningCount().getUserId().equalsIgnoreCase(tempDetails.getPublisherId()) ? teamBWinningCountValue : teamAWinningCountValue);
                                                } else {
                                                    binding.winningcountPk1.setVisibility(GONE);
                                                    binding.winningcountPk2.setVisibility(GONE);
                                                }

                                            }
                                            else if (i == 3) {
                                                StreamDetails tempDetails = pkViewList.get(3);
                                                pk_stream_details_host_four = pkViewList.get(3);
//                                            Log.e(TAG_ZEGO, "i==3" + tempDetails.getTeam() + ":::::" + tempDetails.getPostedBy());
                                                if (pkBattleInfo != null && pkBattleInfo.getAcceptedPkUserList() != null) {
                                                    for (int j = 0; j < pkBattleInfo.getAcceptedPkUserList().size(); j++) {
                                                        PKUser pkUser = pkBattleInfo.getAcceptedPkUserList().get(j);
                                                        if (pkUser.userID.equals(tempDetails.getPublisherId())) {
                                                            setPk4thStreamAndView(pkUser, tempDetails);
                                                            Log.e(TAG, "run: :::::::cehck::2a " + (binding.pkOtherThirdVideoLayout.getVisibility() == VISIBLE) + " fourth " + (binding.pkOtherFourthVideoLayout.getVisibility() == VISIBLE));
                                                            openSpeechViewAndCamera(pkUser.userID, pkUser.isCameraOpen());
                                                            break;
                                                        }
                                                    }
                                                }
                                                if (tempDetails.getStatus().equals("false")) {
                                                    // TODO: stop the stream.
                                                    return;
                                                }

                                                updateTopGifters4PK(tempDetails);

                                                if (!liveID.equals(tempDetails.getName())) {
                                                    other_userName4 = tempDetails.getPostedBy();
                                                    other_userId = tempDetails.getPublisherId();
                                                    other_userImage = tempDetails.getPublisherImage();

                                                    other_liveId = tempDetails.getName();
                                                } else {
                                                    totalLikeCount = Integer.parseInt(tempDetails.getTotal_like_count() + "");
//                                                textView_likecount.setText(Util.formatNumberToAbbreviation(totalLikeCount) + "");
                                                }

                                                other_userName4 = tempDetails.getPostedBy();

                                                if (pk_stream_details_host_four.getBattleStreamerList().size() > 0) {
                                                    gem_earned_host2 = pk_stream_details_host_four.getBattleStreamerList().get(0).getGemEarned();
                                                    blast_like_gems_host2 = pk_stream_details_host_four.getBattleStreamerList().get(0).getBlastLikeGems();
                                                    twox_gems_host2 = pk_stream_details_host_four.getBattleStreamerList().get(0).getTwoxGems();
                                                    threex_gems_host2 = pk_stream_details_host_four.getBattleStreamerList().get(0).getThreexGems();
                                                    total_without_blast_host2 = gem_earned_host2 /*+ twox_gems_host2 + threex_gems_host2*/;
                                                    total_pk_gems_host2 = gem_earned_host2 + blast_like_gems_host2 + twox_gems_host2 + threex_gems_host2;
                                                    Log.e(TAG, total_pk_gems_host2 + ", " + gem_earned_host2 + ", " + blast_like_gems_host2 + ", " + twox_gems_host2 + ", " + threex_gems_host2);
                                                } else {
                                                    total_without_blast_host2 = tempDetails.getStreamCohostList().get(0).getGemEarned();
                                                }
                                                targetStreamId = tempDetails.getName();
                                                gemList.addAll(tempDetails.getStreamCohostList());

                                                vote2 = Integer.parseInt(tempDetails.getTotalGemEarning());

                                                Log.e(TAG, "other_userId : " + other_userId + ", otherUserID" + otherUserID);
                                                //  if (isBattleStarted) {
                                                JSONObject jsonObject = datas.getJSONObject(1);
                                                if (jsonObject.has("team_a_winning_count")) {

                                                    binding.winningcountPk1.setVisibility(VISIBLE);
                                                    binding.winningcountPk2.setVisibility(VISIBLE);

                                                    String teamAWinningCountValue = tempDetails.getTeamAWinningCount().getWinningCount();
                                                    String teamBWinningCountValue = tempDetails.getTeamBWinningCount().getWinningCount();
                                                    if (!is2on2PK())
                                                        binding.txtWincountPk2.setText(tempDetails.getTeamBWinningCount().getUserId().equalsIgnoreCase(tempDetails.getPublisherId()) ? teamBWinningCountValue : teamAWinningCountValue);
                                                    // binding.txtWincountPk1.setText(tempDetails.getTeamAWinningCount().getUserId().equalsIgnoreCase(hostId) ? teamAWinningCountValue : teamBWinningCountValue);
                                                } else {
                                                    binding.winningcountPk1.setVisibility(GONE);
                                                    binding.winningcountPk2.setVisibility(GONE);
                                                }

                                            }
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    }

                                }


                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        setBgBlurImageview(host1Image, binding.pkSelfImageVideo);
                                        setBgBlurImageview(host2Image, binding.pkOtherImageVideo);
                                        setBgBlurImageview(host3Image, binding.pkOtherThirdImageVideo);
                                        setBgBlurImageview(host4Image, binding.pkOtherFourthImageVideo);
                                        setDpImageview(host1Image, binding.pkBlurDP1);
                                        setDpImageview(host2Image, binding.pkBlurDP2);
                                        setDpImageview(host3Image, binding.pkBlurDP3);
                                        setDpImageview(host4Image, binding.pkBlurDP4);

                                        pkCameraSetup = false;
                                    }
                                }, 200);




                                if (!isHost && is2on2PK()) {
                                    Log.e(TAG_ZEGO, "MAIN_STREAM_NAME : " + mainStreamName + "MAIN_STREAM_TEAM : " + getMainHostTeam());
                                    mainPKBattleTeam = getMainHostTeam();
                                    Log.e(TAG, "run: 2 mainPKBattleTeam " + mainPKBattleTeam);
                                    if (BattleLay.getVisibility() == VISIBLE) {
                                        streamDetailsApi(liveID);
                                    }
                                }
                            }
                        });
                    }


                } catch (JSONException e) {
                    Log.d(TAG_ZEGO, "pkstreaminfo: Error" + e.getMessage());
                    e.printStackTrace();
                }

            }
        });

        channel.bind("updaterank", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("pusher updaterank", "onAuthenticationFailure: " + message, e);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("pusher updaterank", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG, "Pusher updaterank onEvent: ::::::" + event.getData());

                if (isAdded() && requireActivity() != null) {
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            try {
                                JSONObject data = new JSONObject(event.getData());
                                if (!data.optString("hourly_ranking").equals("") && data.optString("hourly_ranking") != null) {
                                    textLevel_Host.setText(getResources().getString(R.string.hourly_ranking) + ":" + data.optString("hourly_ranking"));
                                }
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                    });
                }
            }
        });


        channel.bind("streamBlocked", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher streamBlocked", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher streamBlocked", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher streamBlocked: onEvent:" + event.getData());
                if (!isAdded()) return;
                try {
                    JSONObject data = new JSONObject(event.getData());
                    try {
                        Thread.sleep(3000);
                    } catch (Exception e) {
                        e.getLocalizedMessage();
                    }
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                            Toast.makeText(requireContext(), getString(R.string.your_broadcast_deactivated_by_admin), Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        });

        channel.bind("receiveBlastlike", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher receiveBlastlike", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher receiveBlastlike", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher receiveBlastlike onEvent: " + event.getData());
            }
        });

        channel.bind("declinematchlistener", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG_Updatestream, " declinematchlistener Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG_Updatestream, "declinematchlistener onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_Updatestream, "Pusher declinematchlistener onEvent: " + event.getData());

                if (!isAdded()) return;
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        try {
                            JSONObject data = new JSONObject(event.getData());

                            handlerWin.removeCallbacks(winRunnable);
                            handlerDraw.removeCallbacks(drawRunnable);
                            pkWinner1.setVisibility(GONE);
                            pkWinner2.setVisibility(GONE);
                            pkDraw.setVisibility(GONE);
                            if (isHost && !data.optString("requested_stream_id").equalsIgnoreCase(liveID)) {

                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString("requested_user_id"));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_USER_NAME, data.optString("requested_user_name"));
                                map.put(Constants.TAG_MESSAGE, data.optString("requested_user_name") + " " + getString(R.string.txt_rejected_message));
                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                map.put("started_time", data.optString("started_time"));
                                Toast.makeText(requireContext(), "" + map.get(Constants.TAG_MESSAGE), Toast.LENGTH_SHORT).show();

                            }
                            if (isHost) {
                                startPk.setVisibility(VISIBLE);
                                startPk.setEnabled(true);
                            } else {
                                startPk.setVisibility(GONE);
                                // startPk.setEnabled(false);
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                });

            }
        });

        channel.bind("endBattleListener", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher endBattleListener", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher endBattleListener", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher endBattleListener  onEvent: " + event.getData());
                if (!isAdded()) return;
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        JSONObject data = null;
                        try {
                            data = new JSONObject(event.getData());
                            if (!data.optString("user_id").equalsIgnoreCase(com.cashgate.chobi.model.GetSet.getUserId())) {
                                if (data.optString("type").equals("battleEnded")) {
                                    stopPkRoom("false",/* GetSet.getUserId()*/data.optString("user_id", ""), AppUtils.getCurrentUTCTime(requireContext()), "endBattle");
                                    winner_annoucement = false;
                                    isBattleStarted = false;
                                    total_pk_gems_host1 = 0;
                                    total_pk_gems_host2 = 0;

                                    if (counter != null) {
                                        counter.cancel();
                                        binding.txtRemainingTime.setVisibility(GONE);
                                        binding.linearTimerLayout.setVisibility(GONE);
                                    }
                                }
                                // updateGemFromPkChannel(event.getData());
                                try {
                                    updateGemFromPkChannel(event.getData());
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }


                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });

            }
        });

        channel.bind("acceptListener", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG, "onAuthenticationFailure: ::::::::::" + message);
                e.printStackTrace();
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG, "onSubscriptionSucceeded: ::::::::::" + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_Updatestream, "Pusher onEvent::::::::::acceptListener:::" + new Gson().toJson(event));
                if (!isAdded()) return;
                String eventData = event.getData();
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        try {
                            JSONObject data = new JSONObject(eventData);
                            String status = data.getString("status");
                            isBattleStarted = data.getString("battle_started").equals("true");
                            battleStartTime = data.getString("battle_start_time");
                            String battle_choosed_duration = data.getString("battle_choosed_duration");
                            pk_id = data.optString("pk_id");
                            BattleID = data.optString("battle_id");
                            handlerWin.removeCallbacks(winRunnable);
                            handlerDraw.removeCallbacks(drawRunnable);
                            pkWinner1.setVisibility(GONE);
                            pkWinner2.setVisibility(GONE);
                            pkDraw.setVisibility(GONE);
//                            showVsAnimation();
                            PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();


                            // Handle null, empty, or whitespace-only strings
                            streamName = (mainStreamName == null || mainStreamName.trim().isEmpty()) ? liveID : mainStreamName;
                            Log.e(TAG_Updatestream, "mainstreamname : " + mainStreamName + ", liveid : " + liveID + " ,livetype : " + getPKLiveType());

                            //  streamName = (mainStreamName==null || mainStreamName.isEmpty()) ? liveID : mainStreamName;
                            if (isHost && streamName.equals(liveID)) {
                                if (pkBattleInfo != null) {
                                    Log.e(TAG_Updatestream, "type : " + getPKLiveType());
                                    updateStreamDynamic("onSubscriptionSucceeded", GetSet.getUserId(), getPKLiveType(), otherUserID, otherLiveID, BattleID, (ArrayList<PKUser>) pkBattleInfo.getAcceptedPkUserList());
                                } else {
                                    // Handle the case where pkBattleInfo is null.  Log an error, show a user message, or take another appropriate action.
                                    Log.e("PkLiveStreamingActivity", "PKBattleInfo is null!");
                                   /* new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                        PKService.PKBattleInfo retryPkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                                        if (retryPkBattleInfo != null && retryPkBattleInfo.getAcceptedPkUserList() != null) {
                                            updateStream("onSubscriptionSucceeded", GetSet.getUserId(), getPKLiveType(), otherUserID, otherLiveID, BattleID,
                                                    new ArrayList<>(retryPkBattleInfo.getAcceptedPkUserList()));
                                        } else {
                                            Log.e("PkLiveStreamingActivity", "Retry failed: PKBattleInfo is still null or has no list.");
                                            updateStream("onSubscriptionSucceeded", GetSet.getUserId(), getPKLiveType(), otherUserID, otherLiveID, BattleID, null);
                                        }
                                    }, 2000);*/
                                }
                            }
                            if (isBattleStarted) {

                                binding.winningcountPk1.setVisibility(VISIBLE);
                                binding.winningcountPk2.setVisibility(VISIBLE);
                                hostButton.setVisibility(GONE);

                                startTimerForViewer(battleStartTime, Integer.parseInt(battle_choosed_duration), battleStartTime);
                            }

                            if (isHost && !data.optString("requested_stream_id").equalsIgnoreCase(liveID)) {
                                HashMap<String, String> map = new HashMap<>();
                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                map.put(Constants.TAG_USER_NAME, data.optString("accepted_user_name"));
                                map.put(Constants.TAG_MESSAGE, data.optString("accepted_user_name") + " " + getString(R.string.txt_accepted_message));
                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                map.put("started_time", data.optString("started_time"));

                                Toast.makeText(requireContext(), "" + map.get(Constants.TAG_MESSAGE), Toast.LENGTH_SHORT).show();
                               /* if (uniqueSet.add(map)) {
                                    addComment(map);
                                }*/
                            }
                            startPk.setVisibility(GONE);
                            startPk.setEnabled(true);
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    getStreamInfo(liveID, "_acceptBattle");
                                }
                            }, 200);

                            //Assuming(getContext())event triggered when all the user accept Battle Invites and Host itslef
//                            updateTeamStreamViewAndData();

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                });

            }
        });

        //event for blast likes and gifts
        channel.bind("updated_gem", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG, "onAuthenticationFailure: ::::::::::" + message);
                e.printStackTrace();
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG, "onSubscriptionSucceeded: ::::::::::" + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e("PrakashMani", "Pusher::onEvent::updated_gem:::" + event.getData());
                if (!isAdded()) return;
                String eventData = event.getData();
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        try {
                            updateGemFromPkChannel(eventData);
                            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                //String status = data.getString("status");
                                Gson gson= new Gson();
                                StreamDetails tempDetails = gson.fromJson("" + eventData, StreamDetails.class);
                                updateTopGifters4PK(tempDetails);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, e.getMessage());
                        }

                    }
                });
            }
        });

        userChannel.bind("kickout", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                System.out.println("print eventListener 1-->");
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                System.out.println("print eventListener 2-->");
            }

            @Override
            public void onEvent(PusherEvent event) {
                System.out.println("print kick" +
                        "eventListener 3-->" + event.getData());
                if (!isAdded()) return;
                String eventData = event.getData();

                try {
                    JSONObject data = new JSONObject(eventData);
                    String Status = data.getString("status");
                    System.out.println("print streamValue -->" + Status);

                    if (Status.equals("true")) {
                        closeConfirmDialog();
                    } else {
                        System.out.println("else called");
                    }

                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        //event for handle unexpected ended live in PK
        channel.bind("streamer_left", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG, "onAuthenticationFailure: ::::::::::" + message);
                e.printStackTrace();
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG, "onSubscriptionSucceeded: ::::::::::" + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher::onEvent::streamer_left:::" + event.getData());
                if (!isAdded()) return;
                String eventData = event.getData();

                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        JSONObject data = null;
                        try {
                            data = new JSONObject(eventData);
                            String user_id = data.getString("user_id");
                            String stream_id = data.getString("stream_name");
                            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                Log.e(TAG, "SDK TEST : " + new Gson().toJson(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo()));
                                /*if (!Objects.equals(hostId, user_id)) {
                                    ZEGOLiveStreamingManager.getInstance().removeUserFromPKBattle(user_id);
                                } else {
                                    ZEGOLiveStreamingManager.getInstance().quitPKBattle();
                                }*/
                                callQuitePKUserNew();
                                ZEGOLiveStreamingManager.getInstance().quitPKBattle();

                                if (BattleID != null && !BattleID.isEmpty()) {
                                    if (isBattleStarted) {
                                        startCountDown(0, 0, 0, "onPk", "onPKUserConnecting", 0, "");
                                        isBattleStarted = false;
                                    }
                                }

                                if (isHost) {
                                    unSubscribeStreamGuest();
                                }

                                if (stream_id.equals(liveID)) {
                                    Log.e(TAG, "onReceiveStreamRemove: " + 5);
                                    showLiveEndDialog();
                                }

                            } else {
                                if (!user_id.equals(GetSet.getUserId())) {
                                    Log.e(TAG, "onReceiveStreamRemove: " + 4);
                                    showLiveEndDialog();
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e(TAG, "onReceiveStreamRemove: " + 3);
                            showLiveEndDialog();
                        }


                    }
                });


            }
        });


        channel.bind("likeReceived", new PrivateChannelEventListener() {
            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG, "pusher like received: onSubscriptionSuc: " + channelName);
            }

            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG, "pusher like received: onAuthenticationF: " + message);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "pusher likeReceived:" + event.getData() + "test");
                if (isAdded()) {
                    String eventData = event.getData();
                    try {
                        JSONObject jsonData = new JSONObject(eventData);
                        String user_id = jsonData.optString("user_id");
                        String socketId = jsonData.optString("socket_id");
                        String streamName = jsonData.optString("stream_name");

                        if (streamName.equalsIgnoreCase(liveID)) {
                            String total_LikeCount = jsonData.optString("total_like_count");

                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {

                                    if (likeUpdate) {
                                        totalLikeCount = Integer.parseInt(total_LikeCount);
//                                    textView_likecount.setText(Util.formatNumberToAbbreviation(totalLikeCount) + "");
                                    }
                                    if (!user_id.equalsIgnoreCase(GetSet.getUserId())) {
                                        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                            try {
                                                if (jsonData.getString(StreamConstants.TAG_STREAM_NAME).equals(liveID)) {
                                                    pkHeartLay.addHeart(Color.parseColor("#05AC90"));
                                                } else {
                                                    pkHeartLay2.addHeart(Color.parseColor("#05AC90"));
                                                }
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                        } else {
                                            try {
                                                if (jsonData.getString(StreamConstants.TAG_STREAM_NAME).equals(liveID)) {

                                                    try {
                                                        heartLay.addHeart(Color.parseColor("#05AC90"));
                                                    } catch (RuntimeException e) {

                                                    }

                                                }
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                        }
                                    }

                                }
                            });

                        }

                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing JSON: " + e.getMessage());
                    }
                }

            }
        });

        //streamupdated(getContext())event for repla
        // cing the update stream
        channel.bind("streamupdated", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG_Updatestream, "onAuthenticationFailure:" + e.getMessage());
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG_Updatestream, "Pusher streamupdated onEvent:" + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_Updatestream, "Pusher streamupdated onEvent:" + event.getData());
            }
        });

        userChannel.bind("blockuser", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                System.out.println("print eventListener 1-->");
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                System.out.println("print eventListener 2-->");
            }

            @Override
            public void onEvent(PusherEvent event) {
                System.out.println("print eventListener 3-->" + event.getData());
                if (!isAdded()) return;
                String eventData = event.getData();

                try {
                    JSONObject data = new JSONObject(eventData);
                    String streamStatus = data.getString("streamblock");
                    String commentStatus = data.getString("commentblock");
                    String type = data.getString("type");
                    System.out.println("print streamValue -->" + streamStatus);

                    if (streamStatus.equals("true") && type.equals("stream")) {
                        closeConfirmDialog();
                    } else if (commentStatus.equals("true") && type.equals("comment")) {
                        requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Host off your comments", Toast.LENGTH_SHORT).show());
                    } else if (commentStatus.equals("false") && type.equals("comment")) {
                        requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Host on your comments", Toast.LENGTH_SHORT).show());
                    } else {
                        System.out.println("else called");
                    }

                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }
        });

        userChannel.bind("moderator", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                System.out.println("print eventListener 1-->");
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                System.out.println("print eventListener 2-->");
            }

            @Override
            public void onEvent(PusherEvent event) {
                System.out.println("print eventListener 3-->" + event.getData());
                if (!isAdded()) return;
                try {
                    JSONObject jsonData = new JSONObject(event.getData());
                    String status = jsonData.optString("status");

                    if ("true".equals(status)) {
                        // Run on main thread
                        new Handler(Looper.getMainLooper()).post(() -> {
                            App.makeToast(jsonData.optString("message"));

                            HashMap<String, String> map = new HashMap<>();
                            map.put("socket_id", pusher.getConnection().getSocketId());
                            map.put("channel_name", "private-" + liveID);
                            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
                            map.put(Constants.TAG_USER_NAME, GetSet.getUserName());
                            map.put(Constants.TAG_USER_IMAGE, GetSet.getImageUrl());
                            map.put(StreamConstants.TAG_STREAM_NAME, liveID);
                            map.put("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
                            map.put("host_id", hostId);
                            map.put("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
                            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
                            map.put(Constants.TAG_MESSAGE, jsonData.optString("message"));

                            if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
                                map.put("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
                            } else {
                                map.put("user_level", "-1");
                            }

                            addComment(map);
                        });
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    Log.e(TAG, "JSON parsing error in moderator event: " + e.getMessage());
                }
            }

        });
        //userleft(getContext())event for replacing the update stream and quit pk
        channel.bind("userleft", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG_Updatestream, "onAuthenticationFailure:" + e.getMessage());
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG_Updatestream, "Pusher userleft onEvent:" + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_Updatestream, "Pusher userleft:" + event.getData());
                if (!isAdded()) return;
                String eventData = event.getData();
                try {
                    JSONObject data = new JSONObject(eventData);
                    String status = data.getString("status");
                    if (status.equals("true")) {
                        String stream_type = data.getString("stream_type");
                        if (stream_type.equals("single")) {
                           /* if (startPKDialog != null && startPKDialog.isVisible()) {
                                startPKDialog.dismiss();
                            }*/

                            if (MatchInviteDialog != null && MatchInviteDialog.isShowing()) {
                                MatchInviteDialog.dismiss();
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });


        userChannel.bind("msgReceived", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {

            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {

            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher msgReceived onEvent:" + event.getData());
                if (!isAdded()) return;
                String eventData = event.getData();
                try {
                    JSONObject data = new JSONObject(eventData);
                    String user_id = data.getString("user_id");
                    String type = data.getString("type");
                    String streamName = data.optString(Constants.TAG_STREAM_NAME);
                    if (isAdded() && getActivity() != null) {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (streamName.equalsIgnoreCase(liveID)) {
                                    switch (type) {

                                        case "to_get_battleid_for_viewers":
                                            if (isBattleGet && data.optString("to_user_id").equalsIgnoreCase(GetSet.getUserId())) {
                                                isBattleGet = false;
                                                opponentUser = new StreamersList.Result(
                                                        data.optString(StreamConstants.TAG_STREAM_NAME),
                                                        "",
                                                        data.optString("user_id"),
                                                        data.optString(StreamConstants.TAG_STREAM_NAME),
                                                        data.optString(Constants.TAG_USER_NAME),
                                                        "");
                                                BattleID = data.optString("battle_id");
                                                pk_id = data.optString("pk_id");

                                                txtTimeSelection = data.optString("battle_choosed_duration");
                                                battleStartTime = data.optString("battle_start_time");
                                                String battleTime = data.optString("current_time");
                                                if (!BattleID.equalsIgnoreCase("")) {
                                                    isBattleStarted = true;
                                                    startTimerForViewer(battleStartTime, Integer.parseInt(txtTimeSelection.equalsIgnoreCase("") ? "0" : txtTimeSelection), battleTime);
                                                }

                                                if(!live_type.equals("1on1")) {
                                                    getStreamInfo(liveID, "to_get_battleid_for_viewers");
                                                }

                                            }

                                            break;

                                        case "pk_id":
                                            if (!isHost && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null && data.optString("to_user_id").equalsIgnoreCase(GetSet.getUserId())) {
                                                pk_id = data.optString("pk_id");
                                                getStreamInfo(liveID, "pk_id");
                                            }
                                            break;

                                    }

                                }
                            }
                        });
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        channel.bind("msgReceived", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e(TAG, "Pusher : onauth fail : msgre" + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e(TAG, "Pusher : onsub scc : " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher MsgReceived: onEvent : " + event.getData());
                if (!isAdded()) return;
                String eventData = event.getData();
                try {
                    if (isAdded()) {
                        JSONObject data = new JSONObject(eventData);
                        // String user_id = data.getString("user_id");
                        // String host_id = data.getString("host_id");
                        String type = data.getString("type");
                        Log.e("weee", "onEvent: "+type );
                        String streamName = data.optString(Constants.TAG_STREAM_NAME);
                        requireActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (streamName.equalsIgnoreCase(liveID)) {
                                    switch (type) {
                                        case "nomsg":
//                                getStreamInfo(liveID, "nomsg");
                                            break;
                                        case "updateGunView":
                                            if (!GetSet.getUserId().equals(data.optString(Constants.TAG_USER_ID))) {
                                                getStreamInfo(liveID, "updateGunView");
                                                getStreamInfo(otherLiveID, "updateGunView");
                                            }
                                            break;

                                        case "remainingGifts":
                                            if (GetSet.getUserId().equals(data.optString(Constants.TAG_USER_ID))) {
                                                String gift = data.optString("gifts");
                                                try {
                                                    JSONArray jsonArrayGift = new JSONArray(gift);
                                                    for (int i = 0; i < jsonArrayGift.length(); i++) {
                                                        JSONObject jsonObject = jsonArrayGift.getJSONObject(i);
                                                        GiftList giftList = new GiftList(jsonObject.getString("type"), jsonObject.getString("video_path") + "", jsonObject.getString("audio_path") + "", jsonObject.getString("svga_file"), jsonObject.getString("loop_count") + "", jsonObject.getDouble("animation_duration"));
                                                        giftListItems.add(giftList);
                                                        if (giftListItems.size() == 1) {
                                                            showGiftTest();
                                                        }
                                                    }
                                                } catch (JSONException e) {
                                                    e.printStackTrace();
                                                }

                                            }
                                            break;

                                        case "cohostblocked":
                                            if (ZEGOLiveStreamingManager.getInstance().isCoHost(com.cashgate.chobi.model.GetSet.getUserId())) {
                                                if (data.optString(Constants.TAG_USER_ID).equals(GetSet.getUserId())) {
                                                    unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                                                    micStatus = false;
                                                    ZEGOSDKManager.getInstance().expressService.stopPreview();
                                                    ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
                                                    user_type = "viewer";

                                                    if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                                                        bottomDialogForGift.dismiss();
                                                    }

                                                    if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                                                        giftDialogForMulti.dismiss();
                                                    }

                                                    new Handler().postDelayed(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            subscribeStream("single", "cohostblocked");
                                                        }
                                                    }, 300);

                                                    menuBinding.filterLay.setVisibility(GONE);
                                                    streamDetailsApi();
                                                    getStreamInfo(liveID, "cohostblocked");
                                                    joinCoHost.onDataReceived(false);
                                                    Toast.makeText(requireContext(), getString(R.string.you_re_kicked_out_from_stream_by_stream_owner), Toast.LENGTH_SHORT).show();
                                                    Intent intent = new Intent(requireContext(),MainActivity.class);
                                                    requireActivity().startActivity(intent);
                                                    requireActivity().finish();
                                                }
                                            }

                                            break;
                                        case "winner":
                                            break;
                                        case StreamConstants.TAG_LIVE_STOP_STREAM:
                                            String host_id = null;
                                            try {
                                                host_id = data.getString("host_id");
                                                Log.e(TAG, "onReceiveStreamRemove: " + host_id);
                                                Log.e(TAG, "onReceiveStreamRemove: " + seehostId);

                                                if (SwipeLiveActivity.Companion.getHostId().equals(host_id)) {
                                                    Log.e(TAG, "onReceiveStreamRemove: " + host_id);
                                                    Log.e(TAG, "onReceiveStreamRemove: " + seehostId);
                                                    showLiveEndDialog();
                                                }
                                            } catch (JSONException e) {
                                                throw new RuntimeException(e);
                                            }
                                            break;
                                        case StreamConstants.TAG_CAMERA_UPDATE:
                                            //camera front/back
                                            break;
                                        case StreamConstants.TAG_CAMERA:
                                            //camera off/on
                                            break;
                                        case StreamConstants.TAG_REQUEST_DATA:
                                            break;
                                        case StreamConstants.TAG_GEM_DATA:
                                            break;
                                        case StreamConstants.TAG_MIC_UPDATE:
                                            String userID = (data.optString("user_id"));
                                            break;

                                        case StreamConstants.TAG_STREAM_JOINED:
                                            Log.e("SOCKET_RAW", new Gson().toJson(data));
                                            try {

                                                // convert event JSON
                                                JSONObject root = new JSONObject(eventData);

                                                // unwrap nameValuePairs root
//                                                JSONObject rootObj = root.getJSONObject("nameValuePairs");

                                                // ---------------------------
                                                // 1) msg_data (user joined)
                                                // ---------------------------
                                                JSONObject msgWrapper = root.getJSONObject("msg_data");
                                                Log.e("SOCKET_RAW", "run:2 "+msgWrapper );
                                                Log.e("SOCKET_RAW", "run: "+liveID);


                                                if (msgWrapper.optString("stream_name").equals(liveID)) {

                                                    Log.e("SOCKET_msg_data", msgWrapper.toString());

                                                    HashMap<String, String> map = new HashMap<>();
                                                    map.put("user_id", msgWrapper.optString("user_id"));
                                                    map.put("user_name", msgWrapper.optString("user_name"));
                                                    map.put("user_image", msgWrapper.optString("user_image"));
                                                    map.put("type", msgWrapper.optString("type"));         // joined
                                                    map.put("message", "joined");                       // joined label
                                                    map.put("verified_user", msgWrapper.optString("verified_user"));
                                                    map.put("user_level", msgWrapper.optString("user_level"));
                                                    map.put("last_gifted_date", msgWrapper.optString("last_gifted_date"));
                                                    map.put("text_color", msgWrapper.optString("text_color"));
                                                    map.put("crown_url", msgWrapper.optString("crown_url"));
                                                    Log.e("SOCKET_JOIN_MAP", map.toString());

                                                    rememberCrownForUser(map.get("user_id"), map.get("crown_url"));
                                                    //   refreshPkTopGifterCrownsFromCache();
                                                    userJoinCommon(map);

                                                    // PK / battle
                                                    if (isHost && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {

                                                        if (!BattleID.equals("") && isBattleStarted) {
                                                            sendBattle(BattleID, liveID, msgWrapper.optString("user_id"));
                                                        }

                                                        if (isHost && pk_id != null && !pk_id.equals("") && BattleID.equals("")) {
                                                            sendPkId(pk_id, msgWrapper.optString("user_id"));
                                                        }
                                                    }
                                                }

                                                // ---------------------------
                                                // 2) viewers_info (count + list)
                                                // ---------------------------
                                                if (root.has("viewers_info")) {

//                                                    JSONObject viewersWrapper = root.getJSONObject("viewers_info");
//                                                    Log.e("SOCKET_viewers_info", viewersWrapper.toString());
//                                                    String watchCount = viewersWrapper.optString("watch_count", "0");
//
//                                                    Gson gson = new Gson();
//                                                    StreamDetails tempDetails = gson.fromJson("" + viewersWrapper, StreamDetails.class);
//                                                    targetStreamId = tempDetails.getStreamName();
//
//                                                    try {
//                                                        long watchCount2 = Long.parseLong(watchCount);
//                                                        binding.itemLayJoined.setVisibility(watchCount2 > 0 ? View.VISIBLE : View.GONE);
//                                                    } catch (Exception e) {
//                                                        binding.itemLayJoined.setVisibility(View.GONE);
//                                                    }
//
//                                                    textView_Viewerscount.setText(Util.formatNumberToAbbreviation(Long.parseLong(watchCount)));

                                                    if (isAdded() && getActivity() != null) {
                                                        requireActivity().runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                JSONObject data = null;
                                                                try {
                                                                    data =  root.getJSONObject("viewers_info");
                                                                    //String status = data.getString("status");
                                                                    Gson gson = new Gson();
                                                                    StreamDetails tempDetails = gson.fromJson("" + data, StreamDetails.class);
                                                                    targetStreamId = tempDetails.getStreamName();
                                                                    rememberCrownsFromStreamDetails(tempDetails);
                                                                    //  refreshPkTopGifterCrownsFromCache();

                                                                    if (targetStreamId != null && targetStreamId.equals(liveID)) {
                                                                        textView_Viewerscount.setText(tempDetails.getWatchCount() != null ? Util.formatNumberToAbbreviation(Long.parseLong(tempDetails.getWatchCount())) : "0");
                                                                    }

                                                                    try {
                                                                        long watchCount = Long.parseLong(tempDetails.getWatchCount());
                                                                        binding.itemLayJoined.setVisibility(watchCount > 0 ? View.VISIBLE : View.GONE);
                                                                    } catch (Exception e) {
                                                                        binding.itemLayJoined.setVisibility(View.GONE);
                                                                    }

                                                                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                                                                        watchCount = tempViewList.size() + "";
                                                                        // Remove items not present in the new data
                                                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                                                            // crash log fixes
                                                                            try {
                                                                                tempViewList.removeIf(existingViewer ->
                                                                                        tempDetails.getLiveViewers().stream()
                                                                                                .noneMatch(newViewer -> existingViewer.getUserId().equals(newViewer.getUserId()))
                                                                                );

                                                                                tempDetails.getLiveViewers().stream()
                                                                                        .filter(newViewer -> tempViewList.stream()
                                                                                                .noneMatch(existingViewer -> existingViewer.getUserId().equals(newViewer.getUserId())))
                                                                                        .forEach(newViewer -> {
                                                                                            int insertedIndex = tempViewList.size();
                                                                                            tempViewList.add(newViewer);
                                                                                        });
                                                                                // Create a custom ItemAnimator
                                                                                RecyclerView.ItemAnimator itemAnimator = new DefaultItemAnimator() {
                                                                                    @Override
                                                                                    public long getChangeDuration() {
                                                                                        return 0;  // Set the duration to 0 to disable change animations
                                                                                    }
                                                                                };
                                                                                // Set the custom ItemAnimator
                                                                                rv_viewers.setItemAnimator(itemAnimator);

                                                                                viewerListAdapter.notifyDataSetChanged();
                                                                            } catch (Exception error1) {
                                                                                Log.e(TAG, "excepition_error" + error1.getMessage());
                                                                            }
                                                                        }

                                                                        if (isHost && tempViewList != null && tempViewList.size() > 0) {
                                                                            if (isEnableMultiLive) {
                                                                                guestButton.setVisibility(GONE);
                                                                            } else {
                                                                                guestButton.setVisibility(VISIBLE);
                                                                            }
                                                                        } else {
                                                                            guestButton.setVisibility(GONE);
                                                                        }

                                                                        if (isHost && tempViewList.isEmpty() && roomRequestLay.getVisibility() == VISIBLE) {
                                                                            roomRequestLay.setVisibility(GONE);
                                                                            roomRequestList.clear();
                                                                        }

                                                                        if (tempViewList != null && !tempViewList.isEmpty()) {
                                                                            rv_viewers.setVisibility(GONE);
                                                                            binding.header.hostFollow.setVisibility(GONE);
                                                                        } else {
                                                                            rv_viewers.setVisibility(GONE);
                                                                        }
                                                                    }
                                                                } catch (JSONException e) {
                                                                    e.printStackTrace();
                                                                }
                                                            }
                                                        });
                                                    }

                                                }

                                                // ---------------------------
                                                // 3) entrance effect
                                                // ---------------------------
                                                if (root.has("entrance_effect")) {

                                                    JSONObject effectWrapper = root.getJSONObject("entrance_effect");

                                                    Log.e("SOCKET_ENTRANCE_EFFECT", effectWrapper.toString());

                                                    String effectUrl = effectWrapper.optString("entrance_effect_id");

                                                    GiftList giftList = new GiftList("mp4", effectUrl + "", "" + "", effectUrl, 0 + "",animation_duration);
                                                    entranceEffect(giftList);

                                                    Log.e("effectUrl", "run: "+effectUrl );
                                                    // play your animation/video here
                                                }

                                            } catch (Exception e) {
                                                Log.e("SOCKET_ERROR", "STREAM_JOINED parse failed", e);
                                            }


                                            new Handler().postDelayed(new Runnable() {
                                                @Override
                                                public void run() {
                                                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                                        if (getPKLiveType().equals(OneXOne)) {
                                                            getStreamInfo2();
                                                        }
                                                    }
                                                }
                                            }, 1500);

                                            break;

                                        case Constants.TAG_TEXT: {
                                            HashMap<String, String> map = new HashMap<>();
                                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                            map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                                            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
                                            map.put("user_level", data.optString("user_level"));
                                            map.put("text_color", data.optString("text_color"));
                                            Log.d(TAG, "runnnn: " + data.optString("text_color"));
                                            map.put("last_gifted_date", data.optString("last_gifted_date"));
                                            map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                                            map.put("verified_user", data.optString("verified_user"));
                                            map.put("crown_url",data.optString("crown_url"));
                                            rememberCrownForUser(data.optString(Constants.TAG_USER_ID),
                                                    data.optString("crown_url"));
                                            // refreshPkTopGifterCrownsFromCache();
                                            if (!data.optString(Constants.TAG_USER_ID).equalsIgnoreCase(GetSet.getUserId())) {
                                                addComment(map);
                                            }
                                            break;
                                        }

                                        case "follow": {
                                            HashMap<String, String> map = new HashMap<>();
                                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                            map.put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE));
                                            map.put(Constants.TAG_TYPE, "follow");
                                            map.put("user_level", data.optString("user_level"));
                                            map.put("last_gifted_date", data.optString("last_gifted_date"));
                                            map.put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE);
                                            map.put("verified_user", data.optString("verified_user"));
                                            map.put("crown_url",data.optString("crown_url"));
                                            rememberCrownForUser(data.optString(Constants.TAG_USER_ID),
                                                    data.optString("crown_url"));
                                            //  refreshPkTopGifterCrownsFromCache();
                                            if (!data.optString(Constants.TAG_USER_ID).equalsIgnoreCase(GetSet.getUserId())) {
                                                addComment(map);
                                            }
                                            break;
                                        }

                                        case StreamConstants.TAG_STREAM_END: {
                                            break;
                                        }

                                        case Constants.TAG_GIFT: {
                                            boolean isPkGift = false;
                                            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                                if (publisherName.equalsIgnoreCase(data.optString("receiver_name")) || data.optString("gift_to_user_type").equalsIgnoreCase("viewer")) {
                                                    isPkGift = true;
                                                } else {
                                                    isPkGift = false;  //new changes false
                                                }
                                            } else {
                                                isPkGift = true;
                                            }
                                            if (!data.optString("hourly_ranking").equals("") && data.optString("hourly_ranking") != null) {
                                                textLevel_Host.setText(getResources().getString(R.string.hourly_ranking) + ":" + data.optString("hourly_ranking"));
                                            }
                                            if (isPkGift) {
                                                HashMap<String, String> map = new HashMap<>();
                                                map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                                map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                                map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                                map.put(StreamConstants.TAG_STREAM_NAME, streamName);
                                                map.put(Constants.TAG_GIFT_TITLE, data.optString(Constants.TAG_GIFT_TITLE));
                                                map.put(Constants.TAG_GIFT_ICON, data.optString(Constants.TAG_GIFT_ICON));
                                                map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                                map.put("selected_user_name", data.optString("receiver_name"));
                                                map.put(Constants.TAG_GIFT_TO, data.optString(Constants.TAG_GIFT_TO));
                                                map.put("gift_totalearning", data.optString("gift_totalearning") + "");
                                                map.put("gift_count", data.optString("gift_count").toString());
                                                map.put("verified_user", data.optString("verified_user"));
                                                map.put("user_level", data.optString("user_level"));
                                                map.put("text_color", data.optString("text_color"));
                                                Log.d(TAG, "run_textColor: " + data.optString("text_color"));
                                                map.put("last_gifted_date", data.optString("last_gifted_date"));
                                                map.put("crown_url",data.optString("crown_url"));
                                                rememberCrownForUser(data.optString(Constants.TAG_USER_ID),
                                                        data.optString("crown_url"));
                                                //  refreshPkTopGifterCrownsFromCache();
                                                addComment(map);
                                                String icon_typee = data.optString("icon_type");
                                                int tcount = Integer.parseInt(data.optString("gift_count").toString());
                                                if (icon_typee.equals("svga")) {
                                                    App.hideKeyboardActivity(requireActivity());
                                                    String svga_filee = data.optString("svgatype_url");
                                                    giftLists.add(new GiftList(icon_typee, " ", " ", svga_filee, tcount + "", animation_duration));

                                                    // Create a new GiftList object with the extracted values
                                                    GiftList giftList = new GiftList(icon_typee, " ", " ", svga_file, tcount + "", animation_duration);
                                                    giftListItems.add(giftList);
                                                    if (giftListItems.size() == 1) {
                                                        showGiftTest();
                                                    }

                                                } else if (icon_typee.equals("html")) {
                                                    App.hideKeyboardActivity(requireActivity());
                                                    html_audio_file = AdminData.mediaURL + data.optString("gft_html_wav");
                                                    html_video_file = AdminData.mediaURL + data.optString("gft_html_icon");
                                                    loopcount = tcount;
                                                    html_audio_file = html_audio_file.replace("\"", "");
                                                    html_video_file = html_video_file.replace("\"", "");
                                                    giftLists.add(new GiftList(icon_typee, html_video_file, html_audio_file, " ", tcount + "", animation_duration));

                                                    // Create a new GiftList object with the extracted values
                                                    GiftList giftList = new GiftList(icon_typee, html_video_file, html_audio_file, svga_file, tcount + "", animation_duration);
                                                    giftListItems.add(giftList);
                                                    if (giftListItems.size() == 1) {
                                                        showGiftTest();
                                                    }
                                                } else if (icon_typee.equals("mp4")) {
                                                    App.hideKeyboardActivity(requireActivity());
                                                    // Create a new GiftList object with the extracted values
                                                    for (int i = 0; i < tcount; i++) {
                                                        GiftList giftList = new GiftList(icon_typee,
                                                                AdminData.mediaURL + data.optString("gft_mp4_url").replace("\"", ""),
                                                                data.optString("giftdirection"),
                                                                "",
                                                                tcount + "",
                                                                animation_duration);
                                                        giftListItems.add(giftList);
                                                    }
                                                    if (!giftListItems.isEmpty()) {
                                                        showGiftTest();
                                                    }
                                                }
                                            }

                                            JSONObject jsonObject = null;
                                            JSONObject updatedGem = null;
                                            try {
                                                jsonObject = new JSONObject(eventData);
                                                if (jsonObject.has("updated_gem") && !jsonObject.isNull("updated_gem")) {
                                                    updatedGem = jsonObject.getJSONObject("updated_gem");
                                                    String finalUpdatedGem = updatedGem.toString();
                                                    requireActivity().runOnUiThread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            try {
                                                                updateGemFromPkChannel(finalUpdatedGem.toString());
                                                                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                                                    //String status = data.getString("status");
                                                                    Gson gson= new Gson();
                                                                    StreamDetails tempDetails = gson.fromJson("" + finalUpdatedGem.toString(), StreamDetails.class);
                                                                    updateTopGifters4PK(tempDetails);
                                                                }
                                                            } catch (Exception e) {
                                                                Log.e(TAG, e.getMessage());
                                                            }
                                                        }
                                                    });
                                                }
                                            } catch (JSONException e) {
                                                throw new RuntimeException(e);
                                            }

                                            break;
                                        }
                                        case StreamConstants.TAG_DURATION:
                                            break;
                                        case StreamConstants.TAG_HAND_RAISE:
                                            if (data.optString(Constants.USER_TYPE).equals("host")) {
                                                if (data.optString(Constants.TAG_USER_ID).equals(GetSet.getUserId())) {
                                                    HashMap<String, String> map = new HashMap<>();
                                                    map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                                    map.put(Constants.TAG_USER_NAME, data.optString("user_name"));
                                                    map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                                    map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                                    map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                                    addRoomRequestComment(map);
                                                }
                                            } else {
                                                for (int i = 0; i < roomRequestList.size(); i++) {
                                                    if (roomRequestList.get(i).get("type").equals("handraise")
                                                            || roomRequestList.get(i).get("type").equals("handraise_cancel")
                                                            || roomRequestList.get(i).get("type").equals("handraise_accepted")) {
                                                        Map<String, String> checkMap = roomRequestList.get(i);

                                                        if (checkMap.get("user_id").equals(data.optString(Constants.TAG_USER_ID))) {
                                                            roomRequestList.remove(checkMap);
                                                            break;
                                                        }

                                                    }
                                                }

                                                if (hostId.equals(GetSet.getUserId())) {
                                                    Log.e(TAG, "run: ::::::::4");
                                                    HashMap<String, String> map = new HashMap<>();
                                                    map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                                    map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));

                                                    map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                                    map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                                    map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
//                                        getStreamInfo(liveID, "TAG_HAND_RAISE2");

                                                    addRoomRequestComment(map);
                                                } else {

                                                }
                                            }
                                            break;
                                        case StreamConstants.TAG_HAND_RAISE_REJECT:
                                            if (isHost && guestRequestedUsers.size() > 0) {
                                                guestRequestedUsers.remove(data.optString(Constants.TAG_USER_ID));
                                            }

                                            if (data.optString(Constants.TAG_USER_ID).equals(GetSet.getUserId())) {
                                                handView.setVisibility(VISIBLE);
                                                mlsTxt.setVisibility(VISIBLE);
                                            }
                                            Toast.makeText(requireContext(), "Host Rejected your request", Toast.LENGTH_SHORT).show();
                                        /*if (data.optString(Constants.TAG_USER_ID).equals(GetSet.getUserId())) {

                                            HashMap<String, String> map = new HashMap<>();
                                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.USER_TYPE).equalsIgnoreCase("viewer") ? publisherName : data.optString(Constants.TAG_USER_NAME));
                                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                            map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                            map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                            addComment(map);
                                            if (!isHost) {
                                                handView.setVisibility(VISIBLE);
                                                mlsTxt.setVisibility(VISIBLE);
                                            }
                                        } else if (data.optString("host_id").equals(GetSet.getUserId())) {
                                            HashMap<String, String> map = new HashMap<>();
                                            map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                            map.put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME));
                                            map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE));
                                            map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                            map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                            addComment(map);
                                            if (!isHost) {
                                                handView.setVisibility(VISIBLE);
                                                mlsTxt.setVisibility(VISIBLE);
                                            }
                                        }*/
                                            getStreamInfo(liveID, "TAG_HAND_RAISE_REJECT1");
                                            break;
                                        case StreamConstants.TAG_HAND_RAISE_ACCEPT:

                                            String user_id = null;
                                            try {
                                                user_id = data.getString("user_id");
                                            } catch (JSONException e) {
                                                throw new RuntimeException(e);
                                            }

                                            if (isHost && guestRequestedUsers.size() > 0) {
                                                guestRequestedUsers.remove(data.optString(Constants.TAG_USER_ID));
                                            }

                                            if (checkUserOnline(user_id)) {
                                                if (user_id.equals(GetSet.getUserId())) {
                                                    user_type = "cohost";
                                                    //  binding.header.callBeautyBtn.setVisibility(VISIBLE);
                                                    // call_beauty_btn.setVisibility(VISIBLE);
                                                    unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                                                    new Handler().postDelayed(() -> subscribeStream("cohost", "TAG_HAND_RAISE_ACCEPT"), 1000);
                                                    HashMap<String, String> map = new HashMap<>();
                                                    map.put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID));
                                                    map.put(Constants.TAG_USER_NAME, data.optString(Constants.USER_TYPE).equalsIgnoreCase("viewer") ? publisherName : data.optString(Constants.TAG_USER_NAME));
                                                    map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.USER_TYPE).equalsIgnoreCase("viewer") ? data.optString("to_user_image") : data.optString(Constants.TAG_USER_IMAGE));
                                                    map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                                    map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                                    map.put("user_level", data.optString("user_level"));
                                                    map.put("crown_url",data.optString("crown_url"));
                                                    addComment(map);

                                                    ExpressService expressService = ZEGOSDKManager.getInstance().expressService;
                                                    ZEGOSDKUser currentUser = expressService.getCurrentUser();
                                                    if (ZEGOLiveStreamingManager.getInstance().isAudience(com.cashgate.chobi.model.GetSet.getUserId())) {
                                                        List<String> permissions = Arrays.asList(CAMERA, RECORD_AUDIO);
                                                        requestPermissionIfNeeded(permissions, (allGranted, grantedList, deniedList) -> {
                                                            expressService.openCamera(true);
                                                            expressService.openMicrophone(true);
                                                            menuBinding.switchVideo.setChecked(true);
                                                            menuBinding.switchAudio.setChecked(true);
                                                            menuBinding.switchFlipCamera.setChecked(false);
                                                            new Handler().postDelayed(new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    try {
                                                                        ZEGOLiveStreamingManager.getInstance().startPublishingStream();
                                                                        showBeauty();
                                                                    } catch (Exception e) {
                                                                        Log.e(TAG, "run: "+e.getMessage());
                                                                    }

                                                                }
                                                            }, 500);

                                                        });
                                                    }
                                                    sendNewCohostJoin();

                                                } else if (data.optString("host_id").equals(GetSet.getUserId())) {
                                                    HashMap<String, String> map = new HashMap<>();
                                                    map.put(Constants.TAG_USER_ID, data.optString(Constants.USER_TYPE).equalsIgnoreCase("viewer") ? data.optString("to_user_id") : data.optString(Constants.TAG_USER_ID));
                                                    map.put(Constants.TAG_USER_NAME, data.optString(Constants.USER_TYPE).equalsIgnoreCase("viewer") ? data.optString("to_user_name") : data.optString(Constants.TAG_USER_NAME));
                                                    map.put(Constants.TAG_USER_IMAGE, data.optString(Constants.USER_TYPE).equalsIgnoreCase("viewer") ? data.optString("to_user_image") : data.optString(Constants.TAG_USER_IMAGE));
                                                    map.put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE));
                                                    map.put(Constants.USER_TYPE, data.optString(Constants.USER_TYPE));
                                                    map.put("crown_url",data.optString("crown_url"));
//                                                addComment(map);
                                                }
                                                new Handler().postDelayed(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        getStreamInfo(liveID, "newcohostjoin");
                                                        Log.d("ON_New_User_Join", "User type : " + user_type);
                                                        Log.d("ON_New_User_Join", "Data Recieved : " + data.toString());
                                                        if (user_type.equals("cohost")) {
                                                            String userId = data.optString(Constants.TAG_USER_ID);
                                                            if (userId.equals(GetSet.getUserId())) {
                                                                disableVideoAndAudio();
                                                            }
                                                        }
                                                    }
                                                }, 2000);
                                            }

                                            break;
                                        case StreamConstants.TAG_LIKED: {

                                        }
                                        case "newcohostjoin":
//                                getStreamInfo(liveID,"newcohostjoin");
                                            break;
                                    }

                                } else {
                                    switch (type) {
                                        case "battle":
                                            opponentUser = new StreamersList.Result(data.optString(StreamConstants.TAG_STREAM_NAME),
                                                    "",
                                                    data.optString("user_id"),
                                                    data.optString(StreamConstants.TAG_STREAM_NAME),
                                                    data.optString(Constants.TAG_USER_NAME),
                                                    "");
                                            BattleID = data.optString("battle_id");
                                            break;
                                    }
                                    checkPk("MSG_RECEIVEED");
                                }
                            }
                        });
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }


            }
        });


        channel.bind("startBattleListener", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher startBattleListener", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher startBattleListener", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher startBattleListener: " + event.getData());
                if (!isAdded()) return;
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONObject data = new JSONObject(event.getData());
                            Log.e(TAG, "run: ::::::startBattle:" + data.toString());
                            if (data.optString("opponent_host_id").equals(GetSet.getUserId())) {
                                opponentUser = new StreamersList.Result();
                                opponentUser.setHostImage(data.get("hostImg").toString());
                                opponentUser.setHostName(data.get("hostName").toString());
                                opponentUser.setHostId(data.get("hostId").toString());
                                BattleID = data.getString("battle_id");
                                pk_id = data.getString("pk_id");
                                txtTimeSelection = data.getString("battle_choosed_duration");
//                                startBattle = true;
//                                getStreamInfo(liveID, "onPKStarted");
                                showMatchInviteDialog("startBattle", data);
                            }
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }
                    }
                });

            }
        });

        channel.bind("live_usersetting", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher liveusersetting", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher liveusersetting", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher live_usersetting: " + event.getData());
                if (!isAdded()) return;
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        try {
                            JSONObject data = new JSONObject(event.getData());
                            Log.e(TAG, "run: ::::::liveusersetting:" + data.has("multi_disable"));
                            if (data.has("multi_disable")) {
                                if (!data.optString("user_id").equals(GetSet.getUserId())) {
                                    if (data.optString("multi_disable").equals("true")) {
                                        mlsTxt.setVisibility(GONE);
                                    } else {
                                        if (ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                                            mlsTxt.setVisibility(GONE);
                                        } else {
                                            mlsTxt.setVisibility(VISIBLE);
                                        }
                                    }
                                }
                            }
                            if (data.has("chat_disable")) {
                                if (data.optString("chat_disable").equals("true")) {
                                    isHostChatDisabled = true;
                                } else {
                                    isHostChatDisabled = false;
                                }
                            }
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }
                    }
                });

            }
        });

        channel.bind("updated2on2streams", new PrivateChannelEventListener() {
            @Override
            public void onAuthenticationFailure(String message, Exception e) {
                Log.e("Pusher updated2on2streams", "Authentication failure: " + message);
            }

            @Override
            public void onSubscriptionSucceeded(String channelName) {
                Log.e("Pusher updated2on2streams", "onSubscriptionSucceeded: " + channelName);
            }

            @Override
            public void onEvent(PusherEvent event) {
                Log.e(TAG_ZEGO_PUSHER, "Pusher updated2on2streams: " + event.getData());
                if (!isAdded()) return;
                requireActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            JSONObject data = new JSONObject(event.getData());
                            getStreamInfo(liveID, "updated2on2streams");
                        } catch (JSONException ex) {
                            ex.printStackTrace();
                        }
                    }
                });

            }
        });

    }

    private void getStreamInfo2() {
        String streamName = "";

        if (NetworkReceiver.isConnected()) {
            Call<StreamDetails2> call = apiInterface.getStreamInfo2(
                    GetSet.getUserId(),
                    liveID,
                    user_type,
                    getPKLiveType(),
                    streamName
            );

            Log.e("getStreamInfo2", "getStreamInfo2: "+GetSet.getUserId()+""+liveID+user_type+getPkBattleInfo()+streamName );

            call.enqueue(new Callback<StreamDetails2>() {
                @Override
                public void onResponse(Call<StreamDetails2> call, Response<StreamDetails2> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        StreamDetails2 tempDetails = response.body();
                        Log.e("getStreamInfo2", "Response: " + new Gson().toJson(tempDetails));

                        try {
                            if(tempDetails.result.get(0).battleStarted == true){
                                BattleLay.setVisibility(VISIBLE);
                            }
                        } catch (Exception e) {

                            Log.e(TAG, "onResponse: " +e.getMessage() );
                        }

                        List<StreamDetails2.ResultItem> resultList = tempDetails.result;
                        if (resultList == null || resultList.isEmpty()) return;

                        // Host 1
                        StreamDetails2.ResultItem host1 = resultList.get(0);
                        if (host1.battleStreamerList != null && !host1.battleStreamerList.isEmpty()) {
                            StreamDetails2.BattleStreamer b1 = host1.battleStreamerList.get(0);
                            int gem_earned_host1 = b1.gemEarned;
                            int blast_like_gems_host1 = b1.blastLikeGems;
                            int twox_gems_host1 = b1.twoxGems;
                            int threex_gems_host1 = b1.threexGems;
                            total_pk_gems_host1 = gem_earned_host1 + blast_like_gems_host1 + twox_gems_host1 + threex_gems_host1;
                            int total_without_blast_host1 = gem_earned_host1;

                            Log.e("TAG_HOST1", "total: " + total_pk_gems_host1 + ", earned: " + gem_earned_host1);
                        }

                        // Host 2 (if exists)
                        if (resultList.size() > 1) {
                            StreamDetails2.ResultItem host2 = resultList.get(1);
                            if (host2.battleStreamerList != null && !host2.battleStreamerList.isEmpty()) {
                                StreamDetails2.BattleStreamer b2 = host2.battleStreamerList.get(0);
                                int gem_earned_host2 = b2.gemEarned;
                                int blast_like_gems_host2 = b2.blastLikeGems;
                                int twox_gems_host2 = b2.twoxGems;
                                int threex_gems_host2 = b2.threexGems;
                                total_pk_gems_host2 = gem_earned_host2 + blast_like_gems_host2 + twox_gems_host2 + threex_gems_host2;
                                int total_without_blast_host2 = gem_earned_host2;

                                Log.e("TAG_HOST2", "total: " + total_pk_gems_host2 + ", earned: " + gem_earned_host2);
                            }
                        }
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                setGunView(total_pk_gems_host1, total_pk_gems_host2, "pkinfo");
                            }
                        }, 500);
                    }
                }

                @Override
                public void onFailure(Call<StreamDetails2> call, Throwable t) {
                    Log.e("getStreamInfo2", "API failed: " + t.getMessage());
                }
            });
        }
    }


    private void showLiveEndDialog() {
        if (isAdded() && getActivity() != null) {
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (!requireActivity().isFinishing() && liveEndDialog != null) {
                        Glide.with(requireContext())
                                .load(hostImage)
                                .error(R.mipmap.ic_launcher)
                                .into(end_userProfileImageNew);
                        String count = (watchCount != null) ? watchCount : "0";
                        end_txtViewCountTwo.setText(count + "");
                        binding.endingLayout.txtViewCountTwo.setText(count + "");

                        Glide.with(requireContext())
                                .load(hostImage)
                                .error(R.mipmap.ic_launcher)
                                .into(binding.endingLayout.userProfileImageNew);
                        binding.endingLayout.txtName.setText(publisherName);
                        rootView.setVisibility(GONE);
                        endingLayout.setVisibility(VISIBLE);
                        binding.endingLayout.imgClose.setOnClickListener(v -> {
                            liveEndDialog.dismiss();
//                            requireActivity().finish();
                            Intent intent = new Intent(requireContext(),MainActivity.class);
                            requireActivity().startActivity(intent);
                        });

                        binding.endingLayout.browse.setOnClickListener(v -> {
                            liveEndDialog.dismiss();
                            removeEndList.onDataReceived("");
                        });
                    }
                }
            });
            unSubscribeStream(GetSet.getUserId());
            ZEGOSDKManager.getInstance().logoutRoom(null);
        }
    }


    private void rememberCrownForUser(@Nullable String userId, @Nullable String crownUrl) {
        if (TextUtils.isEmpty(userId) || TextUtils.isEmpty(crownUrl)) {
            return;
        }
        crownUrlByUserId.put(userId, crownUrl);
    }

    private void rememberCrownsFromLiveViewersList(@Nullable ArrayList<StreamDetails.LiveViewers> list) {
        if (list == null) {
            return;
        }
        for (StreamDetails.LiveViewers v : list) {
            if (v == null || TextUtils.isEmpty(v.getUserId())) {
                continue;
            }
            if (!TextUtils.isEmpty(v.getIs_crown_url())) {
                crownUrlByUserId.put(v.getUserId(), v.getIs_crown_url());
            }
        }
    }

    private void rememberCrownsFromStreamDetails(@Nullable StreamDetails details) {
        if (details == null) {
            return;
        }
        rememberCrownsFromLiveViewersList(details.getLiveViewers());
        rememberCrownsFromLiveViewersList(details.getTopGifters());
        rememberCrownsFromLiveViewersList(details.getTeamAviewer());
        rememberCrownsFromLiveViewersList(details.getTeamBviewer());
    }

    private void enrichTopGiftersCrowns(@Nullable ArrayList<StreamDetails.LiveViewers> topGifters) {
        if (topGifters == null) {
            return;
        }
        for (StreamDetails.LiveViewers v : topGifters) {
            if (v == null || TextUtils.isEmpty(v.getUserId()) || !TextUtils.isEmpty(v.getIs_crown_url())) {
                continue;
            }
            String cached = crownUrlByUserId.get(v.getUserId());
            if (!TextUtils.isEmpty(cached)) {
                v.setIs_crown_url(cached);
            } else if (v.getUserId().equals(com.cashgate.chobi.model.GetSet.getUserId())
                    && !TextUtils.isEmpty(com.cashgate.chobi.model.GetSet.getIs_crown_url())) {
                v.setIs_crown_url(com.cashgate.chobi.model.GetSet.getIs_crown_url());
            }
        }
    }

    private void refreshPkTopGifterCrownsFromCache() {
        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
            return;
        }
        enrichTopGiftersCrowns(a_viewer_list);
        enrichTopGiftersCrowns(b_viewer_list);
        if (viewerListAAdapter != null) {
            viewerListAAdapter.notifyDataSetChanged();
        }
        if (viewerListAAdapter1on1 != null) {
            viewerListAAdapter1on1.notifyDataSetChanged();
        }
        if (viewerListBViewAdapter != null) {
            viewerListBViewAdapter.notifyDataSetChanged();
        }
        if (viewerListBViewAdapter1on1 != null) {
            viewerListBViewAdapter1on1.notifyDataSetChanged();
        }
    }

    private void updateTopGifters4PK(StreamDetails tempDetails) {
        Log.e(TAG, "updateTopGifters4PK: :::::" + new Gson().toJson(tempDetails));
        rememberCrownsFromStreamDetails(tempDetails);
        enrichTopGiftersCrowns(tempDetails != null ? tempDetails.getTopGifters() : null);
        if (tempDetails != null && tempDetails.getTopGifters() != null /*&&!tempDetails.getTopGifters().isEmpty()*/) {
            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                targetStreamId = tempDetails.getStreamName();
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null &&
                        ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 3) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {

                        RecyclerView.ItemAnimator itemAnimator = new DefaultItemAnimator() {
                            @Override
                            public long getChangeDuration() {
                                return 0;  // Set the duration to 0 to disable change animations
                            }
                        };

                        RecyclerView.ItemAnimator itemAnimatorb = new DefaultItemAnimator() {
                            @Override
                            public long getChangeDuration() {
                                return 0;  // Set the duration to 0 to disable change animations
                            }
                        };


                        if (tempDetails.getTopGifters() != null) {
                            if (targetStreamId.equals(liveID) || isMyTeamA(targetStreamId)) {
                                a_viewer_list.clear();
                                a_viewer_list.addAll(tempDetails.getTopGifters());
                                recycler_a_viewers.setItemAnimator(itemAnimator);
                                Log.e(TAG, "run: ::::::::viewersinfo:a::" + a_viewer_list.size());
                                viewerListAAdapter.notifyDataSetChanged();
                            } else {
                                b_viewer_list.clear();
                                b_viewer_list.addAll(tempDetails.getTopGifters());
                                recycler_b_viewers.setItemAnimator(itemAnimatorb);
                                Log.e(TAG, "run: ::::::::viewersinfo:b::" + b_viewer_list.size());
                                viewerListBViewAdapter.notifyDataSetChanged();
                            }

                        }

                    }

                } else {
                    if (targetStreamId != null) {

                        if (targetStreamId.equalsIgnoreCase(liveID)) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                a_viewer_list.clear();
                                a_viewer_list.addAll(tempDetails.getTopGifters());

                                RecyclerView.ItemAnimator itemAnimator = new DefaultItemAnimator() {
                                    @Override
                                    public long getChangeDuration() {
                                        return 0;  // Set the duration to 0 to disable change animations
                                    }
                                };

                                // Set the custom ItemAnimator
                                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 2) {
                                        recycler_a_viewers.setItemAnimator(itemAnimator);
                                        viewerListAAdapter.notifyDataSetChanged();
                                    } else {
                                        recycler_a_viewers1on1.setItemAnimator(itemAnimator);
                                    }
                                    viewerListAAdapter1on1.notifyDataSetChanged();
                                }

                            }

//                                            txtViewer_A_count.setText(tempDetails.getWatchCount() != null ? Util.formatNumberToAbbreviation(Long.parseLong(tempDetails.getWatchCount())) : "0");
//                                            textView_Viewerscount.setText(tempDetails.getWatchCount() != null ? Util.formatNumberToAbbreviation(Long.parseLong(tempDetails.getWatchCount())) : "0");

                        } else/* if (targetStreamId.equalsIgnoreCase(otherLiveID))*/ {

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                                               /* b_viewer_list.removeIf(existingViewer ->
                                                        tempDetails.getTopGifters().stream()
                                                                .noneMatch(newViewer -> existingViewer.getUserId().equals(newViewer.getUserId()))
                                                );

                                                tempDetails.getTopGifters().stream()
                                                        .filter(newViewer -> b_viewer_list.stream()
                                                                .noneMatch(existingViewer -> existingViewer.getUserId().equals(newViewer.getUserId())))
                                                        .forEach(newViewer -> {
                                                            int insertedIndex = b_viewer_list.size();
                                                            b_viewer_list.add(newViewer);
                                                        });*/
                                b_viewer_list.clear();
                                b_viewer_list.addAll(tempDetails.getTopGifters());

                                RecyclerView.ItemAnimator itemAnimator = new DefaultItemAnimator() {
                                    @Override
                                    public long getChangeDuration() {
                                        return 0;  // Set the duration to 0 to disable change animations
                                    }
                                };

// Set the custom ItemAnimator

                                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 2) {
                                        recycler_b_viewers.setItemAnimator(itemAnimator);
//                                                        txtViewer_B_count.setText(tempDetails.getWatchCount() != null ? Util.formatNumberToAbbreviation(Long.parseLong(tempDetails.getWatchCount())) : "0");
                                        viewerListBViewAdapter.notifyDataSetChanged();
                                    } else {
//                                                        txtViewer_B_count1on1.setText(tempDetails.getWatchCount() != null ? Util.formatNumberToAbbreviation(Long.parseLong(tempDetails.getWatchCount())) : "0");
                                        recycler_b_viewers1on1.setItemAnimator(itemAnimator);
                                    }
                                    viewerListBViewAdapter1on1.notifyDataSetChanged();
                                }
                            }

                        }
                    }
                }

            }

        }
    }

    private void updateGemFromPkChannel(String eventData) {
        // Log.e("PrakashMani", "run: ::::Gem Earned:::" + data.toString());
        try {
            JSONObject data = new JSONObject(eventData);
            Log.e("PrakashMani", "run: ::::Gem Earned:::" + data.toString());
            if (data != null && !data.isNull("user_id")) {
                try {
                    //Log.e("PrakashMani", "run: ::::Gem Earned:::" + data.toString());
                    String userId2 = data.optString("user_id");
                    int earned_gem2 = data.optInt("earned_gem");
                    Log.e("PrakashMani", "Gem Earned8:::" + userId2);
                    Log.e("PrakashMani", "Gem Earned8:::" + hostId);
                    if (userId2.equalsIgnoreCase(hostId)) {
                        tv_diamond.setText(Util.formatNumberToAbbreviation(earned_gem2) + "");
                    }


                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                        String userId = data.optString("user_id");
                        int earned_gem = data.optInt("earned_gem");
                        for (int i = 0; i < gemList.size(); i++) {
                            if (gemList.get(i).getUserId().equalsIgnoreCase(userId)) {
                                gemList.get(i).setGemEarned(earned_gem);
                                Log.e("TAG", "updateGemValue: ::::::::" + i + ":::::" + earned_gem);
                                binding.liveCohostView.updateGemList(gemList);
                                break;
                            }
                        }

                        Log.e("PrakashMani", "Gem Earned4:::" + userId);
                        Log.e("PrakashMani", "Gem Earned4:::" + hostId);
                        if (userId.equalsIgnoreCase(hostId)) {
                            tv_diamond.setText(Util.formatNumberToAbbreviation(earned_gem) + "");
                        }

                    } else {
                        String userId = data.getString("user_id");
                        String battle_id = data.optString("battle_id");
                        Log.d(TAG, "run_battle_id: " + battle_id);
                        if (Constants.check_bottleID) {
                            if (battle_id != null && battle_id.equals("missing")) {
                                Toast.makeText(context, "Missing_True", Toast.LENGTH_SHORT).show();
                            }
                        }
                        if (getPKLiveType().equals(TwoXTwo) && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                            String team = data.optString("team", "TeamA");
                            Log.e(TAG_ZEGO, "updted_gem stream name : " + mainStreamName + " Gem Recevied User Team : " + team);
                            Log.e(TAG_ZEGO, "updted_gem stream name : " + mainStreamName + " Current User Team : " + getCurrentUserTeam());
                            if (getCurrentUserTeam().equals(team)) {
                                int earned_gem = data.optInt("earned_gem", gem_earned_host1);
                                int blast_like_gems = data.optInt("blast_like_gems", blast_like_gems_host1);
                                int twox_gems = data.optInt("twox_gems", twox_gems_host1);
                                int threex_gems = data.optInt("threex_gems", threex_gems_host1);
                                if (isBattleStarted) {
                                    gem_earned_host1 = earned_gem;
                                    blast_like_gems_host1 = blast_like_gems;
                                    twox_gems_host1 = twox_gems;
                                    threex_gems_host1 = threex_gems;
                                    total_without_blast_host1 = gem_earned_host1 /*+ twox_gems_host1 + threex_gems_host1*/;
                                    total_pk_gems_host1 = data.optInt("bar_value");
                                    Log.e(TAG, total_pk_gems_host1 + ", " + gem_earned_host1 + ", " + blast_like_gems_host1 + ", " + twox_gems_host1 + ", " + threex_gems_host1);
                                } else {
                                    total_without_blast_host1 = earned_gem;
                                }

                                Log.e("PrakashMani", "Gem Earned1:::" + userId);
                                Log.e("PrakashMani", "Gem Earned1:::" + hostId);
                                if (userId.equalsIgnoreCase(hostId)) {
                                    tv_diamond.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
                                    binding.tvDiamondPk1.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
                                }

                              /*  tv_diamond.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
                                binding.tvDiamondPk1.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
*/


                            } else /*if(otherUserID.equalsIgnoreCase(userId))*/ {
                                int earned_gem = data.optInt("earned_gem", gem_earned_host2);
                                int blast_like_gems = data.optInt("blast_like_gems", blast_like_gems_host2);
                                int twox_gems = data.optInt("twox_gems", twox_gems_host2);
                                int threex_gems = data.optInt("threex_gems", threex_gems_host2);
                                if (isBattleStarted) {
                                    gem_earned_host2 = earned_gem;
                                    blast_like_gems_host2 = blast_like_gems;
                                    twox_gems_host2 = twox_gems;
                                    threex_gems_host2 = threex_gems;
                                    total_without_blast_host2 = gem_earned_host2 /*+ twox_gems_host1 + threex_gems_host1*/;
                                    total_pk_gems_host2 = data.optInt("bar_value");
                                    Log.e(TAG, total_pk_gems_host2 + ", " + gem_earned_host2 + ", " + blast_like_gems_host2 + ", " + twox_gems_host2 + ", " + threex_gems_host2);
                                } else {
                                    total_without_blast_host2 = earned_gem;
                                }
                                binding.tvDiamondPk2.setText(Util.formatNumberToAbbreviation(total_without_blast_host2) + "");

                            }
                        } else {
                            if (hostId.equals(userId)) {
                                int earned_gem = data.optInt("earned_gem", gem_earned_host1);
                                int blast_like_gems = data.optInt("blast_like_gems", blast_like_gems_host1);
                                int twox_gems = data.optInt("twox_gems", twox_gems_host1);
                                int threex_gems = data.optInt("threex_gems", threex_gems_host1);

                                if (isBattleStarted) {
                                    gem_earned_host1 = earned_gem;
                                    blast_like_gems_host1 = blast_like_gems;
                                    twox_gems_host1 = twox_gems;
                                    threex_gems_host1 = threex_gems;
                                    total_without_blast_host1 = gem_earned_host1 /*+ twox_gems_host1 + threex_gems_host1*/;
                                    total_pk_gems_host1 = data.optInt("bar_value");
                                    Log.e(TAG, total_pk_gems_host1 + ", " + gem_earned_host1 + ", " + blast_like_gems_host1 + ", " + twox_gems_host1 + ", " + threex_gems_host1);
                                } else {
                                    total_without_blast_host1 = earned_gem;
                                }

                                Log.e("PrakashMani", "Gem Earned2:::" + userId);
                                Log.e("PrakashMani", "Gem Earned2:::" + hostId);
                                tv_diamond.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
                                binding.tvDiamondPk1.setText(Util.formatNumberToAbbreviation(total_without_blast_host1) + "");
                            } else /*if(otherUserID.equalsIgnoreCase(userId))*/ {
                                int earned_gem = data.optInt("earned_gem", gem_earned_host2);
                                int blast_like_gems = data.optInt("blast_like_gems", blast_like_gems_host2);
                                int twox_gems = data.optInt("twox_gems", twox_gems_host2);
                                int threex_gems = data.optInt("threex_gems", threex_gems_host2);
                                if (isBattleStarted) {
                                    gem_earned_host2 = earned_gem;
                                    blast_like_gems_host2 = blast_like_gems;
                                    twox_gems_host2 = twox_gems;
                                    threex_gems_host2 = threex_gems;
                                    total_without_blast_host2 = gem_earned_host2 /*+ twox_gems_host1 + threex_gems_host1*/;
                                    total_pk_gems_host2 = data.optInt("bar_value");
                                    Log.e(TAG, total_pk_gems_host2 + ", " + gem_earned_host2 + ", " + blast_like_gems_host2 + ", " + twox_gems_host2 + ", " + threex_gems_host2);
                                } else {
                                    total_without_blast_host2 = earned_gem;
                                }
                                binding.tvDiamondPk2.setText(Util.formatNumberToAbbreviation(total_without_blast_host2) + "");
                            }
                        }



                       /* new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {*/
                        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                            if (isBattleStarted) {
                                binding.winningcountPk1.setVisibility(VISIBLE);
                                binding.winningcountPk2.setVisibility(VISIBLE);
                               /* if (getPKLiveType().equals(TwoXTwo)){
                                    String team = data.optString("team", "TeamA");
                                    boolean addToRight = false;

                                    for (StreamDetails streamDetails: pkViewOpponentsList){
                                        if (Objects.equals(team,streamDetails.getTeam())){
                                            addToRight = true;
                                        }
                                    }
                                    if (addToRight){
                                        setGunView(total_pk_gems_host1, total_pk_gems_host2, "updated_gem");
                                    }

                                }else{*/

                                setGunView(total_pk_gems_host1, total_pk_gems_host2, "updated_gem");
//                                }
                            }
                        }
                                /*
                            }
                        }, 500);*/


                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

        } catch (NullPointerException e) {
            Log.e(TAG, e.getMessage());
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }



    //5000
    private void sendPkId(String pkId, String s) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + s);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_TYPE, "pk_id");
        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, streamName);
        jsonObject.addProperty("pk_id", pkId);
        jsonObject.addProperty("to_user_id", s);
        jsonObject.addProperty("host_id", hostId);
        jsonObject.addProperty("host_name", publisherName);
        jsonObject.addProperty(Constants.TAG_MESSAGE, "");
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
        Log.e(TAG_ZEGO_PUSHER, "pusher SendMsg params: " + jsonObject);

        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher sendPkId onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher sendPkId failure: " + t);
                    }
                });

    }

    @Override
    public void onAppBackgrounded() {
       /* Log.e(TAG, "onAppBackgrounded: ::::::::::" );
        stopStream("close dialog", "");
        livestopstream();
        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
        ZEGOSDKManager.getInstance().logoutRoom(null);*/
    }

    public interface PusherService {

        @POST("live_usersetting")
        Call<HashMap<String, String>> getLiveUserSetting(@Body JsonObject eventData);

        @POST("trigger")
        Call<HashMap<String, String>> triggerEvent(@Body JsonObject eventData);

        @POST("subscribeStream")
        Call<HashMap<String, String>> subscribeStream(@Body JsonObject eventData);

        @POST("unsubscribeStream")
        Call<HashMap<String, String>> unsubscribeStream(@Body JsonObject eventData);

        @POST("sendlike")
        Call<HashMap<String, String>> sendLike(@Body JsonObject eventData);

        @POST("update_likes")
        Call<HashMap<String, String>> update_likes(@Body JsonObject eventData);

        @POST("sendBlastlike")
        Call<HashMap<String, String>> sendBlastlike(@Body JsonObject eventData);

        @POST("sendGift")
        Call<JsonObject> sendGiftPusher(@Body JsonObject eventData);

        @POST("sendMsg")
        Call<HashMap<String, String>> sendMessagePusher(@Body JsonObject eventData);

        @POST("startBattle")
        Call<HashMap<String, String>> startBattlePusher(@Body JsonObject eventData);

        @POST("endBattle")
        Call<HashMap<String, String>> endBattlePusher(@Body JsonObject eventData);

        @POST("acceptBattle")
        Call<HashMap<String, String>> acceptBattlePusher(@Body JsonObject eventData);

        @POST("stopstream")
        Call<HashMap<String, String>> stopstreamPusher(@Body JsonObject eventData);

        @POST("sendTwoxgem")
        Call<HashMap<String, String>> sendTwoxgemPusher(@Body JsonObject eventData);

        @POST("sendThreexgem")
        Call<HashMap<String, String>> sendThreexgemPusher(@Body JsonObject eventData);

        @POST("declinematch")
        Call<HashMap<String, String>> declinematchPusher(@Body JsonObject eventData);

        @POST("getstreamInfo")
        Call<HashMap<String, String>> getstreamInfo(@Body JsonObject eventData);

        @POST("getpkstreamInfo")
        Call<HashMap<String, String>> getpkstreamInfo(@Body JsonObject eventData);

        @POST("blockuser")
        Call<HashMap<String, String>> sendBlockPusher(@Body JsonObject eventData);

        @POST("kickout")
        Call<HashMap<String, String>> sendKickOut(@Body JsonObject eventData);

        @POST("streammoderator")
        Call<HashMap<String, String>> makeAsModeratorNew(@Body JsonObject eventData);

        @POST("sendMultiGift")
        Call<JsonObject> sendMultiGift(@Body JsonObject eventData);

        @POST("sendMultiTwoxgem")
        Call<HashMap<String, String>> sendMultiTwoxgemPusher(@Body JsonObject eventData);

        @POST("sendMultiThreexgem")
        Call<HashMap<String, String>> sendMultiThreexgemPusher(@Body JsonObject eventData);

    }

    private void liveUserSetting(boolean isChecked, String from) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty("host_id", GetSet.getUserId());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("type", "live_usersetting");
        if (from.equals("multi")) {
            jsonObject.addProperty("multi_disable", isChecked + "");
        } else if (from.equals("chat")) {
            jsonObject.addProperty("chat_disable", isChecked + "");
        } else {
            jsonObject.addProperty("pk_disable", isChecked + "");
        }
        Log.e(TAG_ZEGO_PUSHER, "pusher live_usersettings param" + jsonObject + "");
        pusherService.getLiveUserSetting(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher setting onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher setting failure: " + t);
                    }
                });

    }

    private void rejectBattlePusher(String status) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_USER_ID, otherUserID);
        jsonObject.addProperty("requested_user_id", GetSet.getUserId());
        jsonObject.addProperty("stream_name", otherLiveID);
        jsonObject.addProperty("requested_stream_id", liveID);
        jsonObject.addProperty("started_time", AppUtils.getCurrentUTCTime(requireContext()));
        jsonObject.addProperty("requested_user_name", publisherName);
        jsonObject.addProperty("battle_id", BattleID);
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty(Constants.TAG_TYPE, Constants.TAG_HAND_RAISE_REJECT);
        Log.e(TAG_Updatestream, "pusher declineMatch params: " + jsonObject);
        pusherService.declinematchPusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG_Updatestream, "pusher declineMatch onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher declineMatch onFailure: " + t);
                    }
                });
    }

    private void endBattlePusher() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty("battle_id", BattleID);
        jsonObject.addProperty("stream_name", liveID);
        jsonObject.addProperty("type", "battleEnded");
        jsonObject.addProperty("requested_stream_id", otherLiveID);

        Log.e(TAG_ZEGO_PUSHER, "pusher endBattle params: " + jsonObject.toString());
        pusherService.endBattlePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher endBattle onResponse: " + response.body());
                        stopPkRoom("false", hostId/* GetSet.getUserId()*/, AppUtils.getCurrentUTCTime(requireContext()), "closeConfirmDialog");

                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher endBattle onFailure: " + t);
                    }
                });
    }


    private void startBattlePusher(StreamDetails partner) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty("opponent_host_id", other_userId);
        jsonObject.addProperty("current_stream_name", liveID);
        jsonObject.addProperty("battle_id", BattleID);
        jsonObject.addProperty("battle_choosed_duration", txtTimeSelection);
        jsonObject.addProperty("stream_name", otherLiveID);
        jsonObject.addProperty("type", "pk_request");
        jsonObject.addProperty("status", "request");
        jsonObject.addProperty("hostImg", com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty("hostName", GetSet.getUserName());
        jsonObject.addProperty("hostId", GetSet.getUserId());
        jsonObject.addProperty("pk_id", pk_id);

        //NEWLY ADDED 2x2
        if (is2on2PK()) {
            if (partner != null) {
                jsonObject.addProperty("partner_id", partner.getPublisherId());
//                jsonObject.addProperty("partner_stream_id",partner.getName());
            }
            /*if (mainStreamName.isEmpty())*/
            if (mainStreamName == null || mainStreamName.isEmpty()) {
                jsonObject.addProperty("main_stream_name", liveID);
            } else {
                jsonObject.addProperty("main_stream_name", mainStreamName);
            }
        }
        Log.d("TEST_2X2_PK", "Start Pusher Battle : " + jsonObject.toString());


        Log.e(TAG_ZEGO_PUSHER, "pusher startBattle params: " + jsonObject.toString());
        pusherService.startBattlePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher startBattle onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher startbattle onFailure: " + t);
                    }
                });

    }


    private void acceptBattlePusher(String status) {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty("started_time", AppUtils.getCurrentUTCTime(requireContext()));
        jsonObject.addProperty("stream_name", otherLiveID);
        if (liveID != null) {
            jsonObject.addProperty("requested_stream_id", liveID);
        }
        jsonObject.addProperty("type", "pk_request");
        jsonObject.addProperty("status", status);
        jsonObject.addProperty("battle_id", BattleID);
        jsonObject.addProperty("pk_id", pk_id);
        jsonObject.addProperty("accepted_user_name", publisherName);
        jsonObject.addProperty("type", Constants.TAG_HAND_RAISE_ACCEPT);
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());

        //NEWLY ADDED 2x2
        jsonObject.addProperty("live_type", getPKLiveType());
        jsonObject.addProperty("team", currentHostTeam);

        Log.d("TEST_2X2_PK", "Accept Pusher Battle : " + jsonObject.toString());


        Log.e(TAG_ZEGO_PUSHER, "pusher acceptBattle param: " + jsonObject.toString());

        pusherService.acceptBattlePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        try {
                            if (response.body() != null) {
                                HashMap<String, String> responseMap = response.body();
                                Log.e(TAG, "pusher accept Battle onResponse: " + response.body().toString() + "test");
                                if (responseMap.get("status").toString().equalsIgnoreCase("false")) {
                                    Toast.makeText(requireContext(), responseMap.get("message").toString(), Toast.LENGTH_SHORT).show();
                                } else if (status.equals("accept")) {
                                    binding.winningcountPk1.setVisibility(VISIBLE);
                                    binding.winningcountPk2.setVisibility(VISIBLE);
//                            showVsAnimation();
                                } else if (status.equals("")) {
                                    Log.e(TAG, "status is empty");
                                } else {
                                    bottomsheetPkInviteBinding.startMatch.setVisibility(VISIBLE);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher accept Battle onFailure: " + t);
                    }
                });
    }


    private void battleBoostGemsPusher() {
        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
            JsonObject jsonObject = new JsonObject();


           /*
            jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
            jsonObject.addProperty("channel_name", "private-" + liveID);
            jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);

            jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.addProperty(Constants.TAG_GEMS_COUNT, total_price);
            jsonObject.addProperty(Constants.TAG_BATTLE_ID, BattleID);
            jsonObject.addProperty(Constants.TAG_STREAM_NAME, liveID);
            jsonObject.addProperty(Constants.TAG_OPPONENT_STREAM_NAME, otherLiveID);
         */
            if(isViewTapped) {
                Log.e(TAG,"isViewTapped : " + isViewTapped +"5");
                jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
                jsonObject.addProperty("channel_name", "private-" + selected_userId_channelName);
                jsonObject.addProperty("opponent_channel_name", "private-" + liveID);
                jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
                jsonObject.addProperty(Constants.TAG_GEMS_COUNT, total_price);
                jsonObject.addProperty(Constants.TAG_BATTLE_ID, BattleID);
                jsonObject.addProperty(Constants.TAG_STREAM_NAME, selected_userId_streamName);
                jsonObject.addProperty(Constants.TAG_OPPONENT_STREAM_NAME, liveID);

            } else {
                Log.e(TAG,"isViewTapped : " + isViewTapped +"6");
                jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
                jsonObject.addProperty("channel_name", "private-" + liveID);
                jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
                jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
                jsonObject.addProperty(Constants.TAG_GEMS_COUNT, total_price);
                jsonObject.addProperty(Constants.TAG_BATTLE_ID, BattleID);
                jsonObject.addProperty(Constants.TAG_STREAM_NAME, liveID);
                jsonObject.addProperty(Constants.TAG_OPPONENT_STREAM_NAME, otherLiveID);
            }

            Call<HashMap<String, String>> call = null;
            if (BattleID != "") {
                if (boost_type.equals("2x")) {
                    Log.e(TAG_ZEGO_PUSHER, "pusher sendTwoxgem: onEvent:" + jsonObject.toString());
                    pusherService.sendTwoxgemPusher(jsonObject).enqueue(new Callback<HashMap<String, String>>() {
                        @Override
                        public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                            Log.e(TAG, "pusher battle boost 2x onResponse: ::::::" + response.body());
                        }

                        @Override
                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                            Log.e(TAG, "pusher battle boost 2x onFailure: ::::" + t);
                        }
                    });
                } else if (boost_type.equals("3x")) {
                    Log.e(TAG_ZEGO_PUSHER, "pusher sendThreexgem: onEvent:" + jsonObject.toString());
                    pusherService.sendThreexgemPusher(jsonObject).enqueue(new Callback<HashMap<String, String>>() {
                        @Override
                        public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                            Log.e(TAG, "pusher battle boost 3x onResponse: ::::::" + response.body());
                        }

                        @Override
                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                            Log.e(TAG, "pusher battle boost 3x onFailure: ::::" + t);
                        }
                    });
                } else {
                    //   Log.e(TAG, " 2:::::no extra boost : ");
                }

            }

        }

    }

    private void battleMultiBoostGemsPusher() {
        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
            JsonObject jsonObject = new JsonObject();


            jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
            jsonObject.addProperty("channel_name", "private-" + liveID);
            jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);

            jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.addProperty(Constants.TAG_GEMS_COUNT, total_price);
            jsonObject.addProperty(Constants.TAG_BATTLE_ID, BattleID);
            jsonObject.addProperty(Constants.TAG_STREAM_NAME, liveID);
            jsonObject.addProperty(Constants.TAG_OPPONENT_STREAM_NAME, otherLiveID);
            Call<HashMap<String, String>> call = null;
            if (BattleID != "") {
                if (boost_type.equals("2x")) {
                    Log.e(TAG_ZEGO_PUSHER, "pusher sendMultiTwoxgemPusher: onEvent:" + jsonObject.toString());
                    pusherService.sendMultiTwoxgemPusher(jsonObject).enqueue(new Callback<HashMap<String, String>>() {
                        @Override
                        public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                            Log.e(TAG, "pusher battle boost 2x onResponse: ::::::" + response.body());
                        }

                        @Override
                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                            Log.e(TAG, "pusher battle boost 2x onFailure: ::::" + t);
                        }
                    });
                } else if (boost_type.equals("3x")) {
                    Log.e(TAG_ZEGO_PUSHER, "pusher sendThreexgem: onEvent:" + jsonObject.toString());
                    pusherService.sendMultiThreexgemPusher(jsonObject).enqueue(new Callback<HashMap<String, String>>() {
                        @Override
                        public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                            Log.e(TAG, "pusher battle boost 3x onResponse: ::::::" + response.body());
                        }

                        @Override
                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                            Log.e(TAG, "pusher battle boost 3x onFailure: ::::" + t);
                        }
                    });
                } else {
                    //   Log.e(TAG, " 2:::::no extra boost : ");
                }

            }

        }

    }

//    public void sendGiftPusher() {
//        boolean isViewerGift = false;
//        final Gift gift = AdminData.live_giftList.get(giftPosition);
//        JSONObject jsonObject = new JSONObject();
//        total_price = gift_price * touch_count;
//        String channle_name = "private-" + liveID;
//        ProfileResponse profileResponse = new ProfileResponse();
//
//        JsonObject eventData = new JsonObject();
//        eventData.addProperty("socket_id", pusher.getConnection().getSocketId());
//        eventData.addProperty(Constants.TAG_GIFT_FROM, GetSet.getUserId());
//        eventData.addProperty(Constants.TAG_GIFT_TO, selected_userId_forGift); //who we are slected host/cohost
//        eventData.addProperty("host_id", hostId);
//        eventData.addProperty("stream_name", liveID);
//        eventData.addProperty(Constants.TAG_GEMS_COUNT, total_price);
//        eventData.addProperty(Constants.TAG_GIFT_ID, gift.getGiftId());
//        eventData.addProperty("gift_count", touch_count);
//        eventData.addProperty("battle_id", BattleID + "");
//        eventData.addProperty("gems_earnings", /*gift.getGiftGems()*/total_price);
//        eventData.addProperty(Constants.TAG_GIFT_TITLE, gift.getGiftTitle());
//        eventData.addProperty(Constants.TAG_GIFT_ICON, gift.getGiftIcon());
//        eventData.addProperty("pk_gift", pk_gift);
//        eventData.addProperty("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
//        //for color
//        if (selected_text_color != null && selected_text_color.equalsIgnoreCase("FFFFFF")) {
//            eventData.addProperty("text_color", "");
//        } else {
//            eventData.addProperty("text_color", selected_text_color);
//        }
//
//        /*if (fab1_color_click){
//            eventData.addProperty("text_color", "C2FD22");
//        } else if (fab2_color_click) {
//            eventData.addProperty("text_color", "EFFC5E");
//        } else if (fab3_color_click) {
//            eventData.addProperty("text_color", "FFDA0F");
//        } else if (fab4_color_click) {
//            eventData.addProperty("text_color", "2FCDE4");
//        }
//        else if (fab5_color_click) {
//            eventData.addProperty("text_color", "D2C3FF");
//        } else if (fab6_color_click) {
//            eventData.addProperty("text_color", "FF88A5");
//        }else{
//            eventData.addProperty("text_color", "");
//        }*/
//
//        if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
//            eventData.addProperty("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
//        } else {
//            eventData.addProperty("user_level", "-1");
//        }
//        eventData.addProperty("channel_name", channle_name);
//        eventData.addProperty("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
//        eventData.addProperty("live_type", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? getPKLiveType() : "multiple");
//
//        //extra data which is same as sendGiftmessagepusher
//        eventData.addProperty("icon_type", gift.getIconType());
//        eventData.addProperty(Constants.TAG_TYPE, Constants.TAG_GIFT);
//        if (getPKLiveType().equals(TwoXTwo) && pkViewOpponentsList.size() > 0) {
//            eventData.addProperty("opponent_channel_name", "private-" + pkViewOpponentsList.get(0).getName());
//        } else {
//            eventData.addProperty("opponent_channel_name", "private-" + otherLiveID);
//        }
//
//        eventData.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
//        eventData.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
//        eventData.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
//
//        if (hostId.equalsIgnoreCase(selected_userId_forGift)) {
//            eventData.addProperty("gift_to_user_type", "host");
//        } else if (ZEGOLiveStreamingManager.getInstance().isCoHost(selected_userId_forGift)) {
//            eventData.addProperty("gift_to_user_type", "cohost");
//        } else {
//            isViewerGift = true;
//            eventData.addProperty("gift_to_user_type", "viewer");
//        }
//
//        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
//            eventData.addProperty("pkhost1stream_name", hostId);
//            eventData.addProperty("pkhost2stream_name", otherUserID);
//            eventData.addProperty("battle_id", BattleID);
//        }
//        tc = touch_count;
//        tp = total_price;
//        eventData.addProperty("gift_totalearning", tc);
//        eventData.addProperty("icon_type", icon_type);
//        //below values are previously mentioned
//        // eventData.addProperty("gift_count", tc);
//        // eventData.addProperty("gems_count", (tp /*/ tc*/));
//        // eventData.addProperty("gems_earnings", (/*tp / */tp) + "");
//        // eventData.addProperty("receiver_name", selected_userName_forGift);
//        eventData.addProperty("receiver_name", selected_userName_forGift); //New
//        if (icon_type.equals("svga")) {
//            eventData.addProperty("gft_html_icon", "");
//            eventData.addProperty("gft_html_wav", "");
//            eventData.addProperty("svgatype_url", svga_file);
//        } else if (icon_type.equals("html")) {
//            eventData.addProperty("gft_html_icon", html_video_file);
//            eventData.addProperty("gft_html_wav", html_audio_file);
//            eventData.addProperty("svgatype_url", "");
//        } else {
//            eventData.addProperty("gft_mp4_url", html_video_file);
//            eventData.addProperty("giftdirection", html_audio_file);
//            eventData.addProperty("svgatype_url", "icon_type");
//        }
//
//        Log.e(TAG_ZEGO_PUSHER, "Pusher sendGift onEvent" + pusher.getConnection().getSocketId() + ":::::" + gift.getGiftIcon() + " ::::: " + eventData);
//        Call<JsonObject> call = pusherService.sendGiftPusher(eventData);
//        boolean finalIsViewerGift = isViewerGift;
//        call.enqueue(new Callback<JsonObject>() {
//            @Override
//            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
//                Log.e("Pusher success gift ", new Gson().toJson(response.body()));
//                if (response.code() == 200) {
//                    try {
//                        JSONObject jsonData = new JSONObject(String.valueOf(response.body()));
//                        String status = jsonData.optString(Constants.TAG_STATUS);
//                        String outOfBalance = jsonData.optString(Constants.TAG_OUT_OF_BALANCE_STATUS);
//                        requireActivity().runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                Log.e("Pusher success gift 1", new Gson().toJson(jsonData) + "---" + jsonData.optString(Constants.TAG_STATUS));
//
//                                if (status.equals(Constants.TAG_TRUE) && finalGiftPosition != -1) {
//                                    if (jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("0") || jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("") || jsonData.optString(Constants.TAG_TOTAL_GEMS).isEmpty()) {
//                                        com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(0));
//                                    } else {
//                                        com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(jsonData.optString(Constants.TAG_TOTAL_GEMS)));
//                                    }
//
//                                    com.cashgate.chobi.model.GetSet.level = jsonData.optInt("level");
//
//                                    level_limit = jsonData.optInt("level_limit");
//                                } else if (status.equals(Constants.TAG_FALSE)) {
//                                    if (outOfBalance.equals(Constants.TAG_TRUE)) {
//                                        int count = clickCount - 1;
//                                        relative_lottie_view.setVisibility(GONE);
//                                        lottieCountDown.setVisibility(GONE);
//                                        openRechargeDialog();
//                                    }
//                                } else {
//                                    relative_lottie_view.setVisibility(GONE);
//                                    lottieCountDown.setVisibility(GONE);
//                                    Toast.makeText(requireContext(), getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
//                                }
//
//                            }
//                        });
//
//                    } catch (JSONException e) {
//                        e.printStackTrace();
//                    }
//                }
//
//                if (!finalIsViewerGift) {
//                    battleBoostGemsPusher();
//                }
//            }
//
//            @Override
//            public void onFailure(Call<JsonObject> call, Throwable t) {
//                Log.e("Pusher onFailure gift ", t.getMessage());
//                t.printStackTrace();
//            }
//        });
//
//    }

    public void sendGiftPusher() {
        boolean isViewerGift = false;
        final Gift gift = AdminData.live_giftList.get(giftPosition);
        total_price = gift_price * touch_count;
        String channle_name = "private-" + liveID;

        JsonObject eventData = new JsonObject();
        eventData.addProperty("socket_id", pusher.getConnection().getSocketId());
        eventData.addProperty(Constants.TAG_GIFT_FROM, GetSet.getUserId());
        eventData.addProperty(Constants.TAG_GIFT_TO, selected_userId_forGift); //who we are slected host/cohost

       /* PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
        if (pkBattleInfo != null && pkBattleInfo.getAcceptedPkUserList() != null && pkBattleInfo.getAcceptedPkUserList().size() > 1) {
            eventData.addProperty("host_id", selected_userId_forGift);
            eventData.addProperty("stream_name", selected_userId_streamName);
            eventData.addProperty("channel_name", selected_userId_channelName);
            eventData.addProperty("receiver_name", selected_userName_forGift);
        }else{
            eventData.addProperty("host_id", hostId);
            eventData.addProperty("stream_name", liveID);
            eventData.addProperty("channel_name", channle_name);
            eventData.addProperty("receiver_name", selected_userName_forGift);
        }*/

        Log.e(TAG,"isViewTapped : " + isViewTapped +"1");
        if(isViewTapped) {
            Log.e(TAG,"isViewTapped : " + isViewTapped +"2");
            eventData.addProperty("host_id", selected_userId_forGift);
            eventData.addProperty("stream_name", selected_userId_streamName);
            eventData.addProperty("channel_name", "private-" + selected_userId_channelName);
            eventData.addProperty("receiver_name", selected_userName_forGift);
            eventData.addProperty("opponent_channel_name", "private-" + liveID);
            eventData.addProperty("opponent_stream_name",liveID);


            if (hostId.equalsIgnoreCase(selected_userId_forGift)) {
                eventData.addProperty("gift_to_user_type", "host");
            } else {
                //this is for multigiftconcept.....host send another host
                eventData.addProperty("gift_to_user_type", "cohost");
            }

        }else{
            Log.e(TAG,"isViewTapped : " + isViewTapped +"3");
            eventData.addProperty("host_id", hostId);
            eventData.addProperty("stream_name", liveID);
            eventData.addProperty("channel_name", channle_name);
            eventData.addProperty("receiver_name", selected_userName_forGift);
            if (getPKLiveType().equals(TwoXTwo) && pkViewOpponentsList.size() > 0) {
                eventData.addProperty("opponent_channel_name", "private-" + pkViewOpponentsList.get(0).getName());
            } else {
                eventData.addProperty("opponent_channel_name", "private-" + otherLiveID);
            }

            if (hostId.equalsIgnoreCase(selected_userId_forGift)) {
                eventData.addProperty("gift_to_user_type", "host");
            } else if (ZEGOLiveStreamingManager.getInstance().isCoHost(selected_userId_forGift)) {
                eventData.addProperty("gift_to_user_type", "cohost");
            } else {
                isViewerGift = true;
                eventData.addProperty("gift_to_user_type", "viewer");
            }
        }

        eventData.addProperty(Constants.TAG_GEMS_COUNT, total_price);
        eventData.addProperty(Constants.TAG_GIFT_ID, gift.getGiftId());
        eventData.addProperty("gift_count", touch_count);
        eventData.addProperty("battle_id", BattleID + "");
        eventData.addProperty("gems_earnings", /*gift.getGiftGems()*/total_price);
        eventData.addProperty(Constants.TAG_GIFT_TITLE, gift.getGiftTitle());
        eventData.addProperty(Constants.TAG_GIFT_ICON, gift.getGiftIcon());
        eventData.addProperty("pk_gift", pk_gift);
        eventData.addProperty("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
        eventData.addProperty("text_color", com.cashgate.chobi.model.GetSet.getTextcolor());
        eventData.addProperty("crown_url", com.cashgate.chobi.model.GetSet.getIs_crown_url());

        if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
            eventData.addProperty("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
        } else {
            eventData.addProperty("user_level", "-1");
        }

        eventData.addProperty("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
        eventData.addProperty("live_type", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? getPKLiveType() : "multiple");
        eventData.addProperty("icon_type", gift.getIconType());
        eventData.addProperty(Constants.TAG_TYPE, Constants.TAG_GIFT);
        eventData.addProperty("version_type", true);
       /* if (getPKLiveType().equals(TwoXTwo) && pkViewOpponentsList.size() > 0) {
            eventData.addProperty("opponent_channel_name", "private-" + pkViewOpponentsList.get(0).getName());
        } else {
            eventData.addProperty("opponent_channel_name", "private-" + otherLiveID);
        }*/

        eventData.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        eventData.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        eventData.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());


        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
            eventData.addProperty("pkhost1stream_name", hostId);
            eventData.addProperty("pkhost2stream_name", otherUserID);
            eventData.addProperty("battle_id", BattleID);
        }
        tc = touch_count;
        tp = total_price;
        eventData.addProperty("gift_totalearning", tc);
        eventData.addProperty("icon_type", icon_type);

        if (icon_type.equals("svga")) {
            eventData.addProperty("gft_html_icon", "");
            eventData.addProperty("gft_html_wav", "");
            eventData.addProperty("svgatype_url", svga_file);
        } else if (icon_type.equals("html")) {
            eventData.addProperty("gft_html_icon", html_video_file);
            eventData.addProperty("gft_html_wav", html_audio_file);
            eventData.addProperty("svgatype_url", "");
        } else {
            eventData.addProperty("gft_mp4_url", html_video_file);
            eventData.addProperty("giftdirection", html_audio_file);
            eventData.addProperty("svgatype_url", "icon_type");
        }

        if (gift_to_array.length() == 0) {
            Log.d(TAG, "Using old gift logic – single user");
            Log.e(TAG, "Pusher sendGift onEvent" + pusher.getConnection().getSocketId() + ":::::" + gift.getGiftIcon() + " ::::: " + eventData);
            Call<JsonObject> call = pusherService.sendGiftPusher(eventData);
            boolean finalIsViewerGift = isViewerGift;
            call.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    Log.e("Pusher success gift ", new Gson().toJson(response.body()));
                    if (response.code() == 200) {
                        try {
                            JSONObject jsonData = new JSONObject(String.valueOf(response.body()));
                            String status = jsonData.optString(Constants.TAG_STATUS);
                            String outOfBalance = jsonData.optString(Constants.TAG_OUT_OF_BALANCE_STATUS);
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Log.e("Pusher success gift 1", new Gson().toJson(jsonData) + "---" + jsonData.optString(Constants.TAG_STATUS));

                                    if (status.equals(Constants.TAG_TRUE) && finalGiftPosition != -1) {
                                        if (jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("0") || jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("") || jsonData.optString(Constants.TAG_TOTAL_GEMS).isEmpty()) {
                                            com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(0));
                                        } else {
                                            com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(jsonData.optString(Constants.TAG_TOTAL_GEMS)));
                                        }

                                        com.cashgate.chobi.model.GetSet.level = jsonData.optInt("level");

                                        level_limit = jsonData.optInt("level_limit");
                                    } else if (status.equals(Constants.TAG_FALSE)) {
                                        if (outOfBalance.equals(Constants.TAG_TRUE)) {
                                            int count = clickCount - 1;
                                            relative_lottie_view.setVisibility(GONE);
                                            lottieCountDown.setVisibility(GONE);
                                            openRechargeDialog();
                                        }
                                    } else {
                                        relative_lottie_view.setVisibility(GONE);
                                        lottieCountDown.setVisibility(GONE);
                                        Toast.makeText(requireContext(), getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                                    }

                                }
                            });

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    if (!finalIsViewerGift) {
                        battleBoostGemsPusher();
                    }
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    Log.e("Pusher onFailure gift ", t.getMessage());
                    t.printStackTrace();
                }
            });
        } else {
            eventData.addProperty("gift_to_array", gift_to_array.toString());
            eventData.addProperty("send_type", "multi");
            Log.d(TAG, "Using new gift logic – multi user or PK");
            Log.e(TAG, "Pusher sendGift onEvent" + pusher.getConnection().getSocketId() + ":::::" + gift.getGiftIcon() + " ::::: " + eventData);
            Call<JsonObject> call = pusherService.sendMultiGift(eventData);
            boolean finalIsViewerGift = isViewerGift;
            call.enqueue(new Callback<JsonObject>() {
                @Override
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    Log.e("Pusher success gift ", new Gson().toJson(response.body()));
                    gift_to_array = new JSONArray();
                    if (response.code() == 200) {
                        try {
                            JSONObject jsonData = new JSONObject(String.valueOf(response.body()));
                            String status = jsonData.optString(Constants.TAG_STATUS);
                            String outOfBalance = jsonData.optString(Constants.TAG_OUT_OF_BALANCE_STATUS);
                            requireActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Log.e("Pusher success gift 1", new Gson().toJson(jsonData) + "---" + jsonData.optString(Constants.TAG_STATUS));

                                    if (status.equals(Constants.TAG_TRUE) && finalGiftPosition != -1) {
                                        if (jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("0") || jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("") || jsonData.optString(Constants.TAG_TOTAL_GEMS).isEmpty()) {
                                            com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(0));
                                        } else {
                                            com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(jsonData.optString(Constants.TAG_TOTAL_GEMS)));
                                        }

                                        com.cashgate.chobi.model.GetSet.level = jsonData.optInt("level");

                                        level_limit = jsonData.optInt("level_limit");
                                    } else if (status.equals(Constants.TAG_FALSE)) {
                                        if (outOfBalance.equals(Constants.TAG_TRUE)) {
                                            int count = clickCount - 1;
                                            relative_lottie_view.setVisibility(GONE);
                                            lottieCountDown.setVisibility(GONE);
                                            openRechargeDialog();
                                        }
                                    } else {
                                        relative_lottie_view.setVisibility(GONE);
                                        lottieCountDown.setVisibility(GONE);
                                        Toast.makeText(requireContext(), getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                                    }

                                }
                            });

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }

                    if (!finalIsViewerGift) {
                        battleBoostGemsPusher();
                    }
                }

                @Override
                public void onFailure(Call<JsonObject> call, Throwable t) {
                    Log.e("Pusher onFailure gift ", t.getMessage());
                    t.printStackTrace();
                    gift_to_array = new JSONArray();
                }
            });
        }
      /*  Log.e(TAG_ZEGO_PUSHER, "Pusher sendGift onEvent" + pusher.getConnection().getSocketId() + ":::::" + gift.getGiftIcon() + " ::::: " + eventData);
        Call<JsonObject> call = pusherService.sendGiftPusher(eventData);
        boolean finalIsViewerGift = isViewerGift;
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                Log.e("Pusher success gift ", new Gson().toJson(response.body()));
                if (response.code() == 200) {
                    try {
                        JSONObject jsonData = new JSONObject(String.valueOf(response.body()));
                        String status = jsonData.optString(Constants.TAG_STATUS);
                        String outOfBalance = jsonData.optString(Constants.TAG_OUT_OF_BALANCE_STATUS);
                        requireActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Log.e("Pusher success gift 1", new Gson().toJson(jsonData) + "---" + jsonData.optString(Constants.TAG_STATUS));

                                if (status.equals(Constants.TAG_TRUE) && finalGiftPosition != -1) {
                                    if (jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("0") || jsonData.optString(Constants.TAG_TOTAL_GEMS).equalsIgnoreCase("") || jsonData.optString(Constants.TAG_TOTAL_GEMS).isEmpty()) {
                                        com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(0));
                                    } else {
                                        com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(jsonData.optString(Constants.TAG_TOTAL_GEMS)));
                                    }

                                    com.cashgate.chobi.model.GetSet.level = jsonData.optInt("level");

                                    level_limit = jsonData.optInt("level_limit");
                                } else if (status.equals(Constants.TAG_FALSE)) {
                                    if (outOfBalance.equals(Constants.TAG_TRUE)) {
                                        int count = clickCount - 1;
                                        relative_lottie_view.setVisibility(GONE);
                                        lottieCountDown.setVisibility(GONE);
                                        openRechargeDialog();
                                    }
                                } else {
                                    relative_lottie_view.setVisibility(GONE);
                                    lottieCountDown.setVisibility(GONE);
                                    Toast.makeText(requireContext(), getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                                }

                            }
                        });

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                }

                if (!finalIsViewerGift) {
                    battleBoostGemsPusher();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Log.e("Pusher onFailure gift ", t.getMessage());
                t.printStackTrace();
            }
        });*/

    }
    private void kickoutCoHostPusher(String userId) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_TYPE, "cohostblocked");
        jsonObject.addProperty(Constants.TAG_USER_ID, userId);
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
        Log.e(TAG_ZEGO_PUSHER, "pusher sendmsg kickout params: " + jsonObject);
        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher kickout onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher kickout onFailure: " + t);
                    }
                });

    }


    public void sendNoMsgPusher() {
        JsonObject jsonObjectt = new JsonObject();

        jsonObjectt.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObjectt.addProperty("channel_name", "private-" + liveID);
        jsonObjectt.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObjectt.addProperty(Constants.TAG_TYPE, "nomsg");
        jsonObjectt.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObjectt.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        jsonObjectt.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObjectt.addProperty(StreamConstants.TAG_STREAM_NAME, other_liveId);
        jsonObjectt.addProperty("host_id", other_userId);
        jsonObjectt.addProperty(Constants.TAG_MESSAGE, "" + "hi");
        jsonObjectt.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
        Log.e(TAG_ZEGO_PUSHER, "pusher nomsg params: " + jsonObjectt.toString());
        pusherService.sendMessagePusher(jsonObjectt)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher nomsg onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher nomsg onFailure: " + t);
                    }
                });

    }


    public void sendBlastLike() {
        JsonObject eventData = new JsonObject();

        eventData.addProperty("socket_id", pusher.getConnection().getSocketId());
        eventData.addProperty("channel_name", "private-" + liveID);
        eventData.addProperty("opponent_channel_name", "private-" + otherLiveID);
        eventData.addProperty(Constants.TAG_TYPE, "sendblastlike");
        eventData.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        eventData.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        eventData.addProperty("battle_id", BattleID);
        eventData.addProperty("hostId", GetSet.getUserId());
        eventData.addProperty("opponent_stream_name", otherLiveID);

        Log.e(TAG_ZEGO_PUSHER, "Pusher sendBlastLike onEvent:" + pusher.getConnection().getSocketId() + " test " + eventData);
        Call<HashMap<String, String>> call = pusherService.sendBlastlike(eventData);
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                Log.e("Pusher success", new Gson().toJson(response.body()));

            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                Log.e("Pusher onFailure", t.getMessage());

            }
        });
    }


    public void sendLike() {
        JsonObject eventData = new JsonObject();
        eventData.addProperty("socket_id", pusher.getConnection().getSocketId());
        eventData.addProperty(Constants.TAG_TYPE, StreamConstants.TAG_LIKE);
        eventData.addProperty("channel_name", "private-" + liveID);
        eventData.addProperty("like_to", hostId);
        eventData.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        eventData.addProperty("like_count", progress_value + "");
        eventData.addProperty("user_id", GetSet.getUserId());
        Log.e(TAG_ZEGO_PUSHER, "Pusher sendLike onEvent: " + "pusher socket id : " + pusher.getConnection().getSocketId() + " test " + eventData);
        Call<HashMap<String, String>> call = pusherService.sendLike(eventData);
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                Log.e("Pusher success", new Gson().toJson(response.body()));
                progress_value = 0;
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                Log.e("Pusher onFailure", t.getMessage());
                progress_value = 0;
            }
        });

    }

    public void showBeauty() {
        if (com.cashgate.chobi.utils.Constants.ADDON_ZEGO_LIVE_FILTERS) {
            menuBinding.filterLay.setVisibility(VISIBLE);
        }
    }

    private void topBottomSheet() {

        View commentSentDialog = getLayoutInflater().inflate(R.layout.bottom_lay, null);
        commentEditDialog = new BottomSheetDialog(context, R.style.DialogKeyBoardStyle);

        commentEditDialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        commentEditDialog.setContentView(commentSentDialog);
        commentEditDialog.getBehavior().setHideable(true);
        commentEditDialog.setCanceledOnTouchOutside(true);

        edtMessage_new = commentSentDialog.findViewById(R.id.edtMessage_new);
        btnSend_new = commentSentDialog.findViewById(R.id.btnSend_new);

        edtMessage_new.requestFocus();

        edtMessage_new.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                commentEditDialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            } else {
                safeDismissCommentEditDialog();
            }
        });

        btnSend_new.setOnClickListener(v -> {
            if (isHostChatDisabled) {
                Toast.makeText(requireContext(), "Host disabled chat", Toast.LENGTH_SHORT).show();
                safeDismissCommentEditDialog();
            } else {
                if (TextUtils.isEmpty(edtMessage_new.getText())) {
                    App.makeToast(getString(R.string.enter_your_message));
                } else {
                    sendChat("", null);
                }
            }
        });
        commentEditDialog.show();

    }

    TextView sendComment;
    private SocialAutoCompleteTextView mCommentsEditText;
    EditText edtMessage_new;
    ImageView btnSend_new;


    public void initLiveEndDialog() {
        Builder builder = new Builder(getContext(), R.style.DialogTheme);
//      LayoutInflater inflater = getLayoutInflater();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        View layout = inflater.inflate(R.layout.pklayout_liveend, null);
        builder.setView(layout);
        builder.setCancelable(false);
        liveEndDialog = builder.create();
        liveEndDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
        liveEndDialog.getWindow().setGravity(Gravity.CENTER);
        liveEndDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        end_browse = layout.findViewById(R.id.browse);
        end_img_close = layout.findViewById(R.id.img_close);
        end_userProfileImageNew = layout.findViewById(R.id.userProfileImageNew);
        end_txt_name = layout.findViewById(R.id.txt_name);
        end_txtViewCountTwo = layout.findViewById(R.id.txtViewCountTwo);

        end_txt_name.setText(publisherName);

        end_img_close.setOnClickListener(v -> {
            liveEndDialog.dismiss();
            requireActivity().finish();
        });

        end_browse.setOnClickListener(v -> {
            liveEndDialog.dismiss();
            removeEndList.onDataReceived("");
        });

    }

    private void hideKeyboard() {
        View view = requireActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    RecyclerView roomRequestRV;
    Context context;

    private void initRoomRequestDialog(List<Map<String, String>> roomRequestList) {

        if (roomRequestDialog != null) {
            roomRequestDialog = null;
        }
        View sheetView = getLayoutInflater().inflate(R.layout.btmsht_roomrequest, null);
        roomRequestDialog = new BottomSheetDialog(requireContext(), R.style.SimpleBottomDialog1); // Style here
        roomRequestDialog.setContentView(sheetView);

        BottomSheetBehavior<View> mBehavior = BottomSheetBehavior.from((View) sheetView.getParent());
        int maxHeight = (DevicePref.getInstance(requireContext()).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
        mBehavior.setPeekHeight(maxHeight);
        sheetView.requestLayout();

        roomRequestRV = sheetView.findViewById(R.id.roomRequestRV);

        roomRequestDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        roomRequestDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });


        roomRequestAdapter = new RoomRequestAdapter(requireContext(), roomRequestList, this, publisherName);
        roomRequestLayoutManager = new CustomLayoutManager(getContext());
        roomRequestLayoutManager.setScrollEnabled(true);
        roomRequestRV.setLayoutManager(roomRequestLayoutManager);
        roomRequestRV.setAdapter(roomRequestAdapter);
        roomRequestAdapter.notifyDataSetChanged();


        roomRequestDialog.show();
    }


    private void initRoomRequestDialog(String from) {

        if (roomRequestDialog != null) {
            roomRequestDialog = null;
        }
        View sheetView = getLayoutInflater().inflate(R.layout.activity_tab_layout, null);
        roomRequestDialog = new BottomSheetDialog(requireContext(), R.style.Bottom_RequestDialog); // Style here
        roomRequestDialog.setContentView(sheetView);

        ViewPager2 viewPager2 = sheetView.findViewById(R.id.viewPager);
        TabLayout tabLayout = sheetView.findViewById(R.id.tabLayout);

        int initialPosition;
        if ("viewers".equals(from) || "request".equals(from)) {
            initialPosition = 0; // Request Sent
        } else if ("roomrequest".equals(from)) {
            initialPosition = 1; // Request Received
        } else {
            initialPosition = 0; // Default to Request Sent
        }

        MyPagerAdapter pagerAdapter = new MyPagerAdapter(requireActivity().getSupportFragmentManager(), getLifecycle(), context, (onCoHostClicked) (getContext()), initialPosition);
        viewPager2.setAdapter(pagerAdapter);
        if (!from.equals("roomrequest")) {
            new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
                switch (position) {
                    case 0:
                        tab.setText(getString(R.string.txt_request_sent));
                        break;
                    default:
                        tab.setText(getString(R.string.txt_request_sent));
                }
            }).attach();
        } else {
            new TabLayoutMediator(tabLayout, viewPager2, (tab, position) -> {
                switch (position) {
                    case 0:
                        tab.setText(getString(R.string.txt_request_received));
                        break;
                    default:
                        tab.setText(getString(R.string.txt_request_received));
                }
            }).attach();
        }
        roomRequestDialog.show();
    }

    String showpkviewerlistFrom;

    public class MyPagerAdapter extends FragmentStateAdapter {

        onCoHostClicked onCoHostClick;
        Context context;
        int initialPosition;

        public MyPagerAdapter(@NonNull FragmentManager fragmentManager, @NonNull Lifecycle lifecycle, Context context, onCoHostClicked onCoHostClick, int initialPosition) {
            super(fragmentManager, lifecycle);
            this.context = context;
            this.onCoHostClick = onCoHostClick;
            this.initialPosition = initialPosition;
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            // Create and return a new instance of your custom Fragment
            //  return new BlankFragment();

            if (initialPosition == 0) {
                Log.e(TAG, "From : " + showpkviewerlistFrom + "test");
                return new RequestSentFragment(tempViewList, showpkviewerlistFrom, roomRequestList, guestRequestedUsers, onCoHostClick);
            } else if (initialPosition == 1) {
                return new RequestReceivedFragment(roomRequestList);
            }
            return null;
        }

        @Override
        public int getItemCount() {
            // Return the number of pages you want to display
            /* return 2;*/
            return 1;
        }
    }

    private void playLikeLottie() {

        likeLay.setVisibility(VISIBLE);
        lottieAnimationView.setProgress(0f);

        if (isAnimating) {
            lottieAnimationView.cancelAnimation();
        } else {
            lottieAnimationView.playAnimation();
        }
        lottieAnimationView.loop(false);
        lottieAnimationView.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {

                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null && isBattleStarted) {
                    sendBlastLike();
                }
                isAnimating = true;
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {

                isAnimating = false;
                likeLay.setVisibility(GONE);
                likepBar.setVisibility(GONE);
                pBarLottie.setVisibility(GONE);
                linear_seat_host_bottom_diamond.setVisibility(VISIBLE);
                tapCount = 0;
                likepBar.setProgress(0);
                pBarLottie.setProgress(0);
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {

            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {

            }
        });
    }

    List<LeaderBoardUser.Result> leaderBoardsResult = new ArrayList<>();


    private void showPkContributorsViewersList(String from, String streamName) {
        if (!isAdded() || requireActivity().isFinishing()) {
            return; // prevent illegal state
        }

        if (pkContributorsDialog != null && pkContributorsDialog.isVisible()) {
            pkContributorsDialog.dismiss();
            pkContributorsDialog = null;
        }

        pkContributorsDialog = (BtmsheetPkContributors) BtmsheetPkContributors.Companion.newInstance(
                BattleID,
                getMainStreamName(),
                liveID,
                getPKLiveType() == TwoXTwo,
                from,
                this
        );

        FragmentTransaction ft = requireActivity()
                .getSupportFragmentManager()
                .beginTransaction();
        ft.add(pkContributorsDialog, "BtmsheetPkContributors");
        ft.commitAllowingStateLoss();
    }


    private void buttonStateSelected(MlsLayoutSendGiftToselectorBinding bindingContributerView, TextView textView) {
        bindingContributerView.teamView.setSelected(textView == bindingContributerView.teamView);
        bindingContributerView.userA.setSelected(textView == bindingContributerView.userA);
        bindingContributerView.userB.setSelected(textView == bindingContributerView.userB);
    }

    private List<LeaderBoardUser.Result> getSortedLeaderBoardList(List<LeaderBoardUser.Result> leaderBoardsResult, Boolean isMergeResult) {
        PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
        if (pkBattleInfo.getAcceptedPkUserList() != null && pkBattleInfo.getAcceptedPkUserList().size() == 4) {
            List<LeaderBoardUser.Result> tempList = new ArrayList<>();

            if (isMergeResult) {
                if (!leaderBoardsResult.isEmpty() && leaderBoardsResult.get(0) != null) {
                    List<LeaderBoardUser.Result> contributorsList1 = leaderBoardsResult.get(0).getContibutorsList();
                    if (contributorsList1 != null) {
                        for (LeaderBoardUser.Result contributor : contributorsList1) {
                            tempList.add(contributor);
                        }
                    }
                }

                if (leaderBoardsResult.size() > 1 && leaderBoardsResult.get(1) != null) {
                    List<LeaderBoardUser.Result> contributorsList2 = leaderBoardsResult.get(1).getContibutorsList();
                    if (contributorsList2 != null) {
                        for (LeaderBoardUser.Result contributor : contributorsList2) {
                            tempList.add(contributor);
                        }
                    }
                }
            } else {
                if (leaderBoardsResult != null) {
                    tempList.addAll(leaderBoardsResult);
                } else {
                    return leaderBoardsResult;
                }
            }

            Collections.sort(tempList, new Comparator<LeaderBoardUser.Result>() {
                @Override
                public int compare(LeaderBoardUser.Result p1, LeaderBoardUser.Result p2) {
                    return Integer.compare(Integer.valueOf(p2.getContribution()), Integer.valueOf(p1.getContribution()));
                }
            });

            return tempList;
        }
        return leaderBoardsResult;
    }



    private void setGunView(int vote1, int vote2, String from) {
        Log.e("TAG_SCORE_COUNT", "setGunView: ::::::::" + vote1 + "::::::::" + vote2 + "::::" + from);
        if (!isAdded() || getActivity() == null) return;
        getActivity().runOnUiThread(() -> {
            try {
                if (binding == null) return;
                host1.setText(Util.formatNumberToAbbreviation(vote1) + "");
                host2.setText(Util.formatNumberToAbbreviation(vote2) + "");

                int v1 = vote1 == 0 ? 1 : vote1;
                int v2 = vote2 == 0 ? 1 : vote2;

                if (v1 == v2) {
                    binding.battleAnim.setAnimation("bar0.json");
                } else if (v1 < v2) {
                    binding.battleAnim.setAnimation("bar_right.json");
                } else {
                    binding.battleAnim.setAnimation("bar_left.json");
                }
                binding.battleAnim.playAnimation();

                DisplayMetrics displayMetrics = new DisplayMetrics();
                requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
                screenWidth = displayMetrics.widthPixels;

                double totalvote = (double) v1 + (double) v2;
                if (totalvote != 0d) {
                    double onegem = screenWidth / totalvote;
                    double lay1 = onegem * v1;
                    double lay2 = onegem * v2;
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(binding.host11.getLayoutParams());
                    layoutParams.width = (int) Math.round(lay1);
                    binding.host11.setLayoutParams(layoutParams);
                    binding.host11.requestLayout();

                    LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(binding.host22.getLayoutParams());
                    layoutParams1.width = (int) Math.round(lay2);
                    binding.host22.setLayoutParams(layoutParams1);
                    binding.host22.requestLayout();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void onStop() {
        super.onStop();
        isAnimating = false;
        EventBus.getDefault().unregister(getContext());
        // Stop the socket status check when the activity is stopped
    }


    private int tapnewCount = 0;
    private long lastTouchTime = 0;
    private final long TOUCH_PAUSE_DELAY = 2000; // 2 seconds
    private final Handler handlerForLike = new Handler(Looper.getMainLooper());
    private final Runnable showBlastRunnable = () -> showBlast();

    LeaderBoardUser.Stream selected_stream = null;

    @Override
    public void onLeaderBoardClick(LeaderBoardUser.Stream stream, String type, String userId) {

        Log.e(TAG, "onLeaderBoardClick: :::::::::::::::::::::::::::::" + new Gson().toJson(stream));
        switch (type) {
            case "profile":
            case "leader":
                if (!GetSet.getUserId().equals(userId)) {
                    if (stream != null) {
                        selected_stream = stream;
                        getProfile(userId, liveID.equalsIgnoreCase(stream.getName()) ? "profile" : type);
                    } else {
                        getProfile(userId, type);
                    }

                }
                break;
        }
    }

    @Override
    public void onSendRequest(String from, String name, String userId, String position) {
        sendRequestAsCohost(from, name, userId, position);
    }

    @Override
    public void onUserTapped(float x, float y) {
//        Toast.makeText(context, x+ " : "+y, Toast.LENGTH_SHORT).show();


        //get the touch coordinates
        touchX = x;
        touchY = y;
    }

    @Override
    public void onCoHostClick(String userId, String type, String userName, View v) {

        switch (type) {
            case "profile":
                // if (!GetSet.getUserId().equals(userId)) {
                getProfile(userId, type);
                //    }
                break;
            case "kickout":
                kickoutCoHostPusher(userId);
                if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                    bottomDialogForGift.dismiss();
                }
                if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                    giftDialogForMulti.dismiss();
                }
                Toast.makeText(getContext(), userName + getString(R.string.kicked_out_from_stream), Toast.LENGTH_SHORT).show();
                break;
            case "gift":
                if (!GetSet.getUserId().equals(userId)) {

                    Handler handler = new Handler(Looper.getMainLooper());
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            isViewTapped = false;
                            selected_userId_forGift = userId;
                            selected_userName_forGift = userName;
                            openGiftDialog("Multiple", "");
                        }
                    }, 500);
                }
                break;
            case "heart":
                Log.e(TAG, "Heart : ");
                likepBar.setVisibility(VISIBLE);
                pBarLottie.setVisibility(VISIBLE);
                linear_seat_host_bottom_diamond.setVisibility(GONE);
                try {
                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                        pkHeartLay.addHeart(Color.parseColor(userLikeColor));
                    } else {
                        heartLay.addHeart(Color.parseColor(userLikeColor));
                    }
                } catch (Exception e) {
                    // throw new RuntimeException(e);
                }
                startProgressUpdates(v);
                break;
        }
    }


    int progress = 0;
    private long lastClickTime = 0;
    private static final int PROGRESS_TIMEOUT = 3000;

    private Runnable progressTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            progress = 0;
            if (progress_value != 0) {
                sendLike();
            }
            likeUpdate = true;
            likes = 0;
            likepBar.setProgress(progress);
            likepBar.setVisibility(GONE);
            pBarLottie.setVisibility(GONE);
            linear_seat_host_bottom_diamond.setVisibility(VISIBLE);
        }
    };

    int progress_value = 0;
    boolean likeUpdate = true;
    int totalLikeCount = 0;
    int likes = 0;

    private float touchX = 0;
    private float touchY = 0;

    private void startProgressUpdates(View v) {
        progress++;
        progress_value++;
        likes++;
        if (likes >= 100) {
            likeUpdate = false;
        }

       /* // Create a new LottieAnimationView
        LottieAnimationView animationView = new LottieAnimationView(getContext());
        animationView.setAnimation("like_anim.json"); // Replace with your Lottie JSON file
        animationView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        // Set layout parameters for the TextView
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(
//                80,80
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        layoutParams.leftMargin = (int) touchX;
        layoutParams.topMargin = (int) touchY;

        animationView.setSpeed(3.8f);

        // Add the LottieAnimationView to the layout
        addContentView(animationView,layoutParams);

        animationView.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animator) {
                Vibrator vibrator = (Vibrator) requireContext().requireContext().requireContext().requireContext().requireContext().requireContext().getSystemService(Context.VIBRATOR_SERVICE);

                // Check if the device has a vibrator
                if (vibrator != null) {
                    // Use VibrationEffect for newer devices (API 26 and above)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        VibrationEffect effect = VibrationEffect.createOneShot(33, VibrationEffect.DEFAULT_AMPLITUDE);
                        vibrator.vibrate(effect);
                    } else {
                        // For older devices, use deprecated method
                        vibrator.vibrate(33);
                    }
                }
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animator) {
                animationView.animate()
                        .x(0)
                        .y(0)
                        .setDuration(1000)
                        .alpha(0f)
                        .start();
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animator) {

            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animator) {

            }
        });*/

//        animationView.playAnimation();

        Log.e(TAG, "Heart : " + progress + "::" + totalLikeCount + "::::" + (totalLikeCount + likes));

        if (progress == likepBar.getMax()) {
            // Reset progress to 0 and show the image
            progress = 0;
            likepBar.setProgress(progress);
            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null && isBattleStarted) {
                sendLike();
                sendBlastLike();
            } else {
                sendLike();
            }
            progress_value = 0;
            lottieAnimationView.playAnimation();
            lottieAnimationView.addAnimatorListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(@NonNull Animator animator) {
                }

                @Override
                public void onAnimationEnd(@NonNull Animator animator) {
                    likepBar.setVisibility(GONE);
                    pBarLottie.setVisibility(GONE);
                    linear_seat_host_bottom_diamond.setVisibility(VISIBLE);

                }

                @Override
                public void onAnimationCancel(@NonNull Animator animator) {

                }

                @Override
                public void onAnimationRepeat(@NonNull Animator animator) {

                }
            });

        } else {
            likepBar.setProgress(progress);
            handlerLike.removeCallbacks(progressTimeoutRunnable);
            handlerLike.postDelayed(progressTimeoutRunnable, PROGRESS_TIMEOUT);

        }
//        textView_likecount.setText((Util.formatNumberToAbbreviation(totalLikeCount + likes)) + "");
    }

    private void handleTouchEvent(boolean isTouchStart) {
        if (isTouchStart) {
            tapnewcount++;
            if (tapnewcount <= 100) {
                likepBar.setProgress(tapnewcount);
            } else {
                likepBar.setProgress(100);
            }
            lastTouchTime = System.currentTimeMillis();
            handlerForLike.removeCallbacks(showBlastRunnable);
        } else {
            long currentTime = System.currentTimeMillis();
            if (currentTime - lastTouchTime >= TOUCH_PAUSE_DELAY) {
                handlerForLike.postDelayed(showBlastRunnable, TOUCH_PAUSE_DELAY);
            }
        }
    }

    @Override
    public void onFirstItemSizeCalculated(int width, int height, int viewType) {
        Log.e(TAG, "onFirstItemSizeCalculated: :::::" + cohostList.size());
        if (cohostList != null && cohostList.size() > 1) {
            FrameLayout.LayoutParams layoutParams =
//                    heartLay.getLayoutParams();
                    new FrameLayout.LayoutParams(width, height/*FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT*/);
            layoutParams.width = width; // Set your desired width
            layoutParams.height = height; // Set your desired height
            heartLay.setLayoutParams(layoutParams);
        } else {
            ViewGroup.LayoutParams layoutParams = heartLay.getLayoutParams();
            layoutParams.width = heartLay.getWidth(); // Set your desired width
            layoutParams.height = heartLay.getHeight(); // Set your desired height
            heartLay.setLayoutParams(layoutParams);
        }
    }

    @Override
    public void onZoneTimeClicked(Map<String, String> str) {
        txtTimeSelection = str.get("match_duaration").replace(" mins", "");
        AdminData.two_x_duration = Integer.parseInt(str.get("two_x_duration"));
        AdminData.three_x_duration = Integer.parseInt(str.get("three_x_duration"));
        if (bottomZoneTimeSelectionDialog.isShowing()) {
            bottomZoneTimeSelectionDialog.dismiss();
        }
        showMatchInviteDialog("initiate", null);
    }

    private void showBlast() {
        if (tapnewcount < 10) {
            tapnewcount = 0;
            likepBar.setVisibility(GONE);
            pBarLottie.setVisibility(GONE);
            linear_seat_host_bottom_diamond.setVisibility(VISIBLE);
            tapCount = 0;
            likepBar.setProgress(0);
            pBarLottie.setProgress(0);

        } else if (tapnewcount >= 10) {

            tapnewcount = 0;
            tapCount = 0;
            likepBar.setProgress(0);
            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null && isBattleStarted) {
                sendBlastLike();
            }
            lottieAnimationView.playAnimation();
            lottieAnimationView.addAnimatorListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(@NonNull Animator animator) {
                }

                @Override
                public void onAnimationEnd(@NonNull Animator animator) {
                    likepBar.setVisibility(GONE);
                    pBarLottie.setVisibility(GONE);
                    linear_seat_host_bottom_diamond.setVisibility(VISIBLE);

                }

                @Override
                public void onAnimationCancel(@NonNull Animator animator) {

                }

                @Override
                public void onAnimationRepeat(@NonNull Animator animator) {

                }
            });
        }
    }


    int available_gems = 0;

    private void getProfile(String userId, String from) {
        if (userId != null && apiInterface != null) {
            ProfileRequest request = new ProfileRequest();
            request.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
            request.setProfileId(userId);
            request.setStream_name(streamNameNew);
            Log.e(TAG, "streamName_streamName : " + streamNameNew);

            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(@NotNull Call<ProfileResponse> call, @NotNull Response<ProfileResponse> response) {
                    try {
                        Log.e(TAG, "onResponse: "+from);
                        Log.e(TAG, "Profileresponse : " + new Gson().toJson(response.body()));



                        if (response.isSuccessful()) {
                            assert response.body() != null;
                            if (response.body().getStatus() != null && response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                                ProfileResponse profile = response.body();
                                GiftProfileId = userId;
                                if (from.equals("profile") || from.equals("profile1") || from.equals("leader")) {
                                    //newly added by vishnu
                                    BlockUserId = response.body().getUserId();
                                    commentBlock = response.body().getCommentBlock();
                                    streamBlock = response.body().getStreamBlock();
                                    initProfileDialog(profile, from);
                                } else if (from.equals("profileblock")) {
                                    // Log.e(TAG,(getContext())is for testing");
                                } else if (from.equals("gems")) {
                                    available_gems = Integer.parseInt(profile.getAvailableGems());
                                    Log.e(TAG, "available_gems : " + available_gems + "");
                                } else if (from.equals("getProfileImage1")) {
                                    Glide.with(requireContext())
                                            .load(profile.getUserImage())
                                            .error(R.mipmap.ic_launcher)
                                            .into(hostImg2);
                                } else if (from.equals("getProfileImage2")) {
                                    Glide.with(requireContext())
                                            .load(profile.getUserImage())
                                            .error(R.mipmap.ic_launcher)
                                            .into(bottomsheetPkInviteBinding.host2Img);
                                } else if (from.equals("getProfileImage3")) {
                                    Glide.with(requireContext())
                                            .load(profile.getUserImage())
                                            .error(R.mipmap.ic_launcher)
                                            .into(hostImg1);
                                } else if (from.equals("recharge")) {
                                    confirmDialog(getString(R.string.please_validate_profile), profile);
                                } else if (from.equals("getlimit")) {
                                    level_limit = (int) profile.getLevel_limit(); //may26 i changed to long bcz of big value
                                    Log.e(TAG, "initial : " + profile.getFollow() + "");
                                    Log.e(TAG, "limit : " + level_limit + "test");
                                    //   binding.header.hostFollow.setText(profile.getFollow().equals("false") ? getString(R.string.follow) : getString(R.string.unfollow));
                                } else if (from.equals("host_profile_image")) {
                                    Log.e(TAG, "initial : " + profile.getFollow() + "");
                                    followUser(profile.getFollow() + "", profile.getUserId(), profile.getName(), true);
                                } else {
                                    hostName2.setText(profile.getName() + "");
                                    Glide.with(requireContext())
                                            .load(profile.getUserImage())
                                            .error(R.mipmap.ic_launcher)
                                            .into(hostImg2);
                                }
                            }
                        }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                        App.makeToast(getString(R.string.txt_null));
                    }
                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    String text;

    private void followUser(/*String text,*/ String type, String userId, String userName, boolean isSendChat) {
        if (NetworkReceiver.isConnected()) {
            Log.e(TAG, "followUser: ::::" + userId + "::::" + userName);
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(userId);
            followRequest.setUser_name(userName);
            followRequest.setFollowerId(com.cashgate.chobi.model.GetSet.getUserId());
            // followRequest.setType(com.cashgate.chobi.utils.Constants.TAG_FOLLOW_USER);
            if (type.equals(com.cashgate.chobi.utils.Constants.TAG_FALSE))
                followRequest.setType(com.cashgate.chobi.utils.Constants.TAG_FOLLOW_USER);
            else
                followRequest.setType(com.cashgate.chobi.utils.Constants.TAG_UNFOLLOW_USER);

            Log.e(TAG, "profile follow request : " + new Gson().toJson(followRequest) + "");
            Call<Map<String, String>> call = apiInterfaceforProfile.followUser(followRequest);
            call.enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                    Map<String, String> followResponse = response.body();
                    Log.e(TAG, "profile follow response : " + new Gson().toJson(response.body()));
                    if (response.isSuccessful() && followResponse.get(com.cashgate.chobi.utils.Constants.TAG_STATUS).equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {

                        if (isSendChat) {
                            if (followResponse.get(com.cashgate.chobi.utils.Constants.TAG_MESSAGE).equals("Followed successfully")) {
                                //  binding.hostFollow.setText(getString(R.string.unfollow));
                                text = GetSet.getUserName() + " " + getString(R.string.txt_followed) + " " + publisherName;
                            } else if (followResponse.get(com.cashgate.chobi.utils.Constants.TAG_MESSAGE).equals("Unfollowed successfully")) {
                                //  binding.hostFollow.setText(getString(R.string.follow));
                                text = GetSet.getUserName() + " " + getString(R.string.txt_unfollowed) + " " + publisherName;
                            }

                            binding.header.hostFollow.setVisibility(GONE);

                            JsonObject jsonObject = new JsonObject();
                            jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
                            jsonObject.addProperty("channel_name", "private-" + liveID);
                            jsonObject.addProperty(Constants.TAG_TYPE, Constants.TAG_TEXT);
                            jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
                            jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
                            jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
                            jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
                            if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
                                jsonObject.addProperty("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
                            } else {
                                jsonObject.addProperty("user_level", "-1");
                            }
                            jsonObject.addProperty("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
                            jsonObject.addProperty("host_id", hostId);
                            jsonObject.addProperty("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
                            jsonObject.addProperty(Constants.TAG_MESSAGE, "" + text);
                            HashMap<String, String> map = new HashMap<>();
                            map.put(Constants.TAG_USER_ID, GetSet.getUserId());
                            map.put(Constants.TAG_USER_NAME, GetSet.getUserName());
                            map.put(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
                            if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
                                map.put("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
                            }
                            map.put("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
                            map.put(StreamConstants.TAG_STREAM_NAME, liveID);
                            map.put(Constants.TAG_MESSAGE, "" + text);
                            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
                            map.put("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
                            map.put("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
                            addComment(map);
                            Log.e(TAG_ZEGO_PUSHER, "pusher sendChat params: " + jsonObject);

                            pusherService.sendMessagePusher(jsonObject)
                                    .enqueue(new Callback<HashMap<String, String>>() {
                                        @Override
                                        public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                                            Log.e(TAG, "pusher sendChat onResponse: " + response.body());
                                        }

                                        @Override
                                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                                            Log.e(TAG, "pusher sendChat failure: " + t);
                                        }
                                    });

                        }

                    }
                }

                @Override
                public void onFailure
                        (@NotNull Call<Map<String, String>> call, @NotNull Throwable t) {
                    call.cancel();
                }
            });
        }
    }

    public void textviewGradient(LabeledCountTextView title) {
        Shader textShader = new LinearGradient(0, 0, userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                new int[]{
                        Color.parseColor("#D29F2C"),
                        Color.parseColor("#EBD355"),

                },
                new float[]{0, 1}, Shader.TileMode.CLAMP);
        title.getPaint().setShader(textShader);
    }

    public void textviewGradientFor60(LabeledCountTextView title) {
        Shader textShader;
        String textColor = com.cashgate.chobi.model.GetSet.getTextcolor();

        if (textColor.equals("0")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#FFD700"), Color.parseColor("#B8860B") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("1")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#E6B8A2"), Color.parseColor("#C2886A") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("2")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#D1B2E0"), Color.parseColor("#A87DC2") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("3")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#D5E8A6"), Color.parseColor("#8FCB81") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("4")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#CFE8FF"), Color.parseColor("#6FB1FC") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("5")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#F2B8A0"), Color.parseColor("#E06666") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else {
            // Default fallback
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#D29F2C"), Color.parseColor("#EBD355") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        }
        title.getPaint().setShader(textShader);
    }

    private BottomSheetDialog userProfileDialog, MatchInviteDialog, roomRequestDialog;
    ImageView userImg, levelIV, profile_crown;
    SVGAImageView svgaImageView2;

    MaterialButton followBtn, switchLiveBtn, GiftBtnnew;
    TextView userName, userId, bioLay, textlevel, bioLink;
    //before textview now changed into LabeledCountTextView
    LabeledCountTextView followersCount, followingCount, likesCount, postsCount;

    RelativeLayout giftLay;
    MaterialButton MessageBtn;
    ImageButton mentionBtn;
    CoordinatorLayout levelLay;
    ImageView moreImage;
    String kickvalue;


    private void playGiftAnimation(String isCrownUrl, SVGAImageView svgaImageView) {
        svgaImageView.setVisibility(View.VISIBLE);
        SVGAParser parser = new SVGAParser(requireContext());
        try {
            parser.decodeFromURL(
                    new URL(isCrownUrl),
                    new SVGAParser.ParseCompletion() {
                        @Override
                        public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                            SVGADrawable drawable = new SVGADrawable(videoItem);
                            svgaImageView.setImageDrawable(drawable);
                            svgaImageView.startAnimation();
                        }
                        @Override
                        public void onError() {
                            svgaImageView.setVisibility(View.INVISIBLE);
                        }
                    },
                    null   // ✅ REQUIRED third argument
            );

        } catch (MalformedURLException e) {
            e.printStackTrace();
            svgaImageView.setVisibility(View.INVISIBLE);
        }

    }

    private void  initProfileDialog(ProfileResponse profile, String from) {

        if (!isAdded() || getContext() == null) {
            Log.w(TAG, "Fragment not attached, skipping initProfileDialog");
            return;
        }

        Log.d(TAG_ZEGO, "initProfileDialog.." + new Gson().toJson(profile) + "--" + from);

        if (userProfileDialog != null) {
            userProfileDialog = null;
        }
        View sheetView = getLayoutInflater().inflate(R.layout.bottomsheet_live_profile, null);
        if (profile.getLevel() >= 40) {
            userProfileDialog = new BottomSheetDialog(requireContext(), R.style.LiveProfileBottomDialog); // Ratian color Style here
        } else {
            userProfileDialog = new BottomSheetDialog(requireContext(), R.style.SimpleBottomDialog1); // Style here
        }
        userProfileDialog.setContentView(sheetView);

        BottomSheetBehavior<View> mBehavior = BottomSheetBehavior.from((View) sheetView.getParent());
        int maxHeight = (DevicePref.getInstance(requireContext()).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
        mBehavior.setPeekHeight(maxHeight);
        sheetView.requestLayout();

        // Inflate the Options BS
        BottomSheetDialog optionsDialog = new BottomSheetDialog(getContext(), R.style.SimpleBottomDialog1);
        View optionsView = getLayoutInflater().inflate(R.layout.bottomsheet_options, null);
        optionsDialog.setContentView(optionsView);

        // Get option buttons
        TextView turnOffComments = optionsView.findViewById(R.id.turnOffCommentsBtn);
        TextView blockBtn = optionsView.findViewById(R.id.blockBtn);
        TextView cancelBtn = optionsView.findViewById(R.id.optionsCancelBtn);
        TextView kickOutBtn = optionsView.findViewById(R.id.kickOutBtn);
        TextView moderatorBtn = optionsView.findViewById(R.id.moderatorBtn);
        svgaImageView2 = optionsView.findViewById(R.id.svgaImage);

        if (isHost) {
            moderatorBtn.setVisibility(VISIBLE);
        } else {
            moderatorBtn.setVisibility(GONE);
        }

        if (profile.isprofilemoderator == "true") {
            moderatorBtn.setText(getString(R.string.remove_moderator));
        } else {
            moderatorBtn.setText(getString(R.string.make_as_moderator));
        }
        //iskickout - true - emit side need to send false - label kickin (moderator, block, turn off not shown)
        //iskickout - false - emit side need to send true - label kickout
        // Handle iskickout logic
        if ("true".equals(profile.iskickout)) {
            kickvalue = "false";
            kickOutBtn.setText(getString(R.string.string_kickin));
            moderatorBtn.setVisibility(GONE);
            blockBtn.setVisibility(GONE);
            turnOffComments.setVisibility(GONE);
        } else {
            kickvalue = "true";
            kickOutBtn.setText(getString(R.string.kickout));
            if (isHost) {
                moderatorBtn.setVisibility(VISIBLE);
            }
            blockBtn.setVisibility(VISIBLE);
            turnOffComments.setVisibility(VISIBLE);
        }

        userProfileDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        userProfileDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        textlevel = userProfileDialog.findViewById(R.id.textlevel);
        levelIV = userProfileDialog.findViewById(R.id.levelIV);
        levelLay = userProfileDialog.findViewById(R.id.levelLay);
        userImg = userProfileDialog.findViewById(R.id.userImg);
        profile_crown = userProfileDialog.findViewById(R.id.profile_crown);
        mentionBtn = userProfileDialog.findViewById(R.id.mentionBtn);
        followBtn = userProfileDialog.findViewById(R.id.followBtn);
        switchLiveBtn = userProfileDialog.findViewById(R.id.switchLiveBtn);
        GiftBtnnew = userProfileDialog.findViewById(R.id.GiftBtnnew);
        userName = userProfileDialog.findViewById(R.id.userName);
        userId = userProfileDialog.findViewById(R.id.userId);
        followersCount = userProfileDialog.findViewById(R.id.followersCount);
        followingCount = userProfileDialog.findViewById(R.id.followingCount);
        bioLay = userProfileDialog.findViewById(R.id.bioLay);
        bioLink = userProfileDialog.findViewById(R.id.bioLink);
        likesCount = userProfileDialog.findViewById(R.id.likes);
        postsCount = userProfileDialog.findViewById(R.id.postsCount);
        giftLay = userProfileDialog.findViewById(R.id.giftLay);
        MessageBtn = userProfileDialog.findViewById(R.id.MessageBtn);
        moreImage = userProfileDialog.findViewById(R.id.moreImage);
        svgaImageView2 = userProfileDialog.findViewById(R.id.svgaImage);

        //myself commented for latest release
        boolean isCurrentUser = GetSet.getUserId().equals(profile.getUserId());
        boolean isCoHost = ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId());
        boolean isProfileCoHost = ZEGOLiveStreamingManager.getInstance().isCoHost(profile.getUserId());
        boolean isProfileHost = ZEGOLiveStreamingManager.getInstance().isHost(profile.getUserId());
        boolean isCurrentViewer = "true".equals(profile.getIs_curent_viewer());


        if (isHost && (isCurrentUser || isProfileHost)) {
            // 1. Host viewing their own or another host's profile
            moreImage.setVisibility(GONE);
        } else if (isHost && isProfileCoHost) {
            // 2. Host viewing co-host profile
            moreImage.setVisibility(GONE);

        } else if (isHost && isCurrentViewer) {
            // 3. Host viewing a viewer
            moreImage.setVisibility(VISIBLE);

        } else if (isCoHost) {
            // 4. Co-host logic
          /*  if (isProfileHost || isProfileCoHost || isCurrentUser) {
                moreImage.setVisibility(View.GONE);
            } else if (isCurrentViewer) {
                moreImage.setVisibility(View.VISIBLE);
            } else {
                moreImage.setVisibility(View.GONE);
            }*/
            if (isProfileHost || isProfileCoHost || isCurrentUser) {
                moreImage.setVisibility(GONE);
                Log.e("anu", "initProfileDialog: "+3 );
            } else if( "true".equals(profile.getIsusermoderator()) && isCurrentViewer){
                moreImage.setVisibility(VISIBLE);
            } else if("true".equals(profile.getIsusermoderator()) && !isCurrentViewer && profile.iskickout.equals("false")){
                moreImage.setVisibility(VISIBLE);
                Log.e("anu", "initProfileDialog: "+4 );
            } else{
                moreImage.setVisibility(GONE);
            }

        } else {
            if ("true".equals(profile.getIsusermoderator()) && isCurrentViewer) {
                boolean isOtherViewer = !isProfileHost && !isProfileCoHost;
                Log.e("anu", "initProfileDialog: " + 5);

                if (isOtherViewer && !isCurrentUser) {
                    if (profile.getIs_curent_viewer().equals("true") && profile.iskickout.equals("false")) {
                        moreImage.setVisibility(VISIBLE);
                    } else if (profile.iskickout.equals("true")) {
                        moreImage.setVisibility(VISIBLE);
                    } else {
                        moreImage.setVisibility(GONE);
                    }
                    Log.e("anu", "initProfileDialog: " + profile.getIs_curent_viewer() + "   " + profile.iskickout);
                } else {
                    moreImage.setVisibility(GONE);
                    Log.e("anu", "initProfileDialog: " + 5);
                }
            } else if ("true".equals(profile.getIsusermoderator()) && profile.iskickout.equals("true")) {
                moreImage.setVisibility(VISIBLE);
            } else {
                Log.e("anu", "initProfileDialog: " + 6);
                moreImage.setVisibility(GONE);
                // Log.e("anu", "initProfileDialog: "+profile.getIs_curent_viewer() + "   " + profile.iskickout);
            }
        }


        if (userProfileDialog != null && !userProfileDialog.isShowing()) {
            // crash log fixes
            try {
                userProfileDialog.show();
            } catch (WindowManager.BadTokenException e) {
                //use a log message
                Log.d(TAG, "initProfileDialog_catchError: " + e.getMessage());
            }
        }

        moreImage.setOnClickListener(v -> {
            optionsDialog.show();
        });

        if (commentBlock.equals("true")) {
            System.out.println("called --> if");
            turnOffComments.setText(getString(R.string.turn_on_comments));
        } else {
            System.out.println("called --> else");
            turnOffComments.setText(getString(R.string.turn_off_comments));
        }


        if (streamBlock.equals("true")) {
            blockBtn.setText(getString(R.string.unblock));
        } else {
            blockBtn.setText(getString(R.string.block));
        }


        turnOffComments.setOnClickListener(v -> {
            optionsDialog.dismiss();
            if (commentBlock.equals("true")) {
                sendBlockComment("comment", "1" /*, turnOffComments*/);
                turnOffComments.setText(getString(R.string.turn_off_comments));
            } else {
                sendBlockComment("comment", "0"/*, turnOffComments*/);
                turnOffComments.setText(getString(R.string.turn_on_comments));
            }
        });

        moderatorBtn.setOnClickListener(v -> {
            // userProfileDialog.dismiss();
            // optionsDialog.dismiss();
            if (userProfileDialog != null && userProfileDialog.isShowing()) {
                userProfileDialog.dismiss();
            }
            if (optionsDialog != null && optionsDialog.isShowing()) {
                optionsDialog.dismiss();
            }
            boolean isProfileModerator = "true".equals(profile.getIsprofilemoderator());
            String value = isProfileModerator ? "1" : "0";
            makeAsModerator("moderator", value, profile.getUserId());
        });

        String messagedis;
        if (kickvalue.equals("true")) {
            messagedis = getString(R.string.are_you_sure_wantto_kickout);
        } else {
            messagedis = getString(R.string.are_you_sure_wantto_kickin);
        }

        kickOutBtn.setOnClickListener(v -> {
            new Builder(getContext())
                    .setTitle(getString(R.string.kickout))
                    .setMessage(messagedis)
                    .setNegativeButton(getString(R.string.cancel), null)
                    .setPositiveButton(getString(R.string.yes), (dlg, w) -> {
                        JsonObject eventData = new JsonObject();
                        eventData.addProperty("stream_name", streamNameNew);
                        eventData.addProperty("user_id", BlockUserId);
                        eventData.addProperty("kickout", kickvalue);
                        Log.e(TAG, "print Block User pusher params --> " + eventData);
                        Call<HashMap<String, String>> call = pusherService.sendKickOut(eventData);
                        call.enqueue(new Callback<HashMap<String, String>>() {
                            @Override
                            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                                Log.e("Pusher success", new Gson().toJson(response.body()));
                                //  userProfileDialog.dismiss();
                                //  optionsDialog.dismiss();
                                if (userProfileDialog != null && userProfileDialog.isShowing()) {
                                    userProfileDialog.dismiss();
                                }
                                if (optionsDialog != null && optionsDialog.isShowing()) {
                                    optionsDialog.dismiss();
                                }
                                if (kickvalue.equals("true")) {
                                    Toast.makeText(requireContext(), getString(R.string.success_turn_on_kickout), Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(requireContext(), getString(R.string.success_turn_on_kickin), Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                                Log.e("Pusher onFailure", t.getMessage());
                              /*  userProfileDialog.dismiss();
                                optionsDialog.dismiss();*/
                                if (userProfileDialog != null && userProfileDialog.isShowing()) {
                                    userProfileDialog.dismiss();
                                }
                                if (optionsDialog != null && optionsDialog.isShowing()) {
                                    optionsDialog.dismiss();
                                }
                            }
                        });
                    })
                    .show();
        });

        blockBtn.setOnClickListener(v -> {
            optionsDialog.dismiss();
            String title = "", message = "";
            if (streamBlock.equals("true")) {
                title = getString(R.string.user_unblc);
                message = getString(R.string.are_you_sure_wantto_unblock);
            } else {
                title = getString(R.string.user_blc);
                message = getString(R.string.are_you_sure_wantto_block);
            }
            new Builder(getContext())
                    .setTitle(title)
                    .setMessage(message)
                    .setNegativeButton(getString(R.string.cancel), null)
                    .setPositiveButton(getString(R.string.yes), (dlg, w) -> {
                        // TODO: perform block
                        if (streamBlock.equals("true")) {
                            sendBlockComment("block", "1"/*, blockBtn*/);
                            blockBtn.setText(getString(R.string.unblock));
                        } else {
                            sendBlockComment("block", "0"/*, blockBtn*/);
                            blockBtn.setText(getString(R.string.block));
                        }
                    })
                    .show();
        });

        cancelBtn.setOnClickListener(v -> {
            optionsDialog.dismiss();
        });



        int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(profile.getText_color());
        Paint paint1 = followersCount.getPaint();
        float width1 = paint1.measureText(followersCount.getText().toString());
        Shader textShader1 = new LinearGradient(0f, 0f, width1, followersCount.getTextSize(),
                colors, null, Shader.TileMode.REPEAT);
        followersCount.setShader(textShader1);
        followingCount.setShader(textShader1);
        userName.getPaint().setShader(textShader1);
        textlevel.getPaint().setShader(textShader1);
        likesCount.setShader(textShader1);
        userId.getPaint().setShader(textShader1);
        bioLay.getPaint().setShader(textShader1);
        bioLink.getPaint().setShader(textShader1);
        postsCount.setShader(textShader1);


        if(!profile.getIs_crown_url().isEmpty()){
            playGiftAnimation(profile.getIs_crown_url(),svgaImageView2);
            profile_crown.setVisibility(GONE);
        }else {
            if (profile.getLevel() >= 60 && profile.getText_color().isEmpty()) {
                //   userImg.setVisibility(GONE);
                profile_crown.setVisibility(VISIBLE);
                int[] colors60 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(profile.getText_color());
                Paint paint = followersCount.getPaint();
                float width = paint.measureText(followersCount.getText().toString());
                Shader textShader = new LinearGradient(0f, 0f, width, followersCount.getTextSize(),
                        colors60, null, Shader.TileMode.REPEAT);

                followersCount.setShader(textShader);
                followingCount.setShader(textShader);
                userName.getPaint().setShader(textShader);
                textlevel.getPaint().setShader(textShader);
                likesCount.setShader(textShader);
                userId.getPaint().setShader(textShader);
                bioLay.getPaint().setShader(textShader);
                bioLink.getPaint().setShader(textShader);
                postsCount.setShader(textShader);
                Glide.with(requireContext())
                        .load(R.drawable.level_60)
                        .error(R.mipmap.ic_launcher)
                        .into(profile_crown);
            }
            else if (profile.getLevel() >= 40 && profile.getText_color().isEmpty()) {
                //   userImg.setVisibility(GONE);
                profile_crown.setVisibility(VISIBLE);
                int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(profile.getText_color());
                Paint paint = followersCount.getPaint();
                float width = paint.measureText(followersCount.getText().toString());
                Shader textShader = new LinearGradient(0f, 0f, width, followersCount.getTextSize(),
                        colors40, null, Shader.TileMode.REPEAT);
                followersCount.setShader(textShader);
                followingCount.setShader(textShader);
                userName.getPaint().setShader(textShader);
                textlevel.getPaint().setShader(textShader);
                likesCount.setShader(textShader);
                userId.getPaint().setShader(textShader);
                bioLay.getPaint().setShader(textShader);
                bioLink.getPaint().setShader(textShader);
                postsCount.setShader(textShader);
                Glide.with(requireContext())
                        .load(R.drawable.level_40)
                        .error(R.mipmap.ic_launcher)
                        .into(profile_crown);
            }
        }


        Log.d(TAG, "initProfileDialog_userType: " + profile.getLive_user_type());

        if (profile.getLive_user_type() != null && profile.getLive_user_type().equals("viewer")) {
            GiftBtnnew.setVisibility(GONE);
            if (profile.getUserId().equals(GetSet.getUserId())) {
                giftLay.setVisibility(GONE);
            } else {
                giftLay.setVisibility(VISIBLE);
            }
        } else {
            GiftBtnnew.setVisibility(GONE);
            giftLay.setVisibility(GONE);
        }

        Glide.with(requireContext())
                .load(profile.getUserImage())
                .error(R.mipmap.ic_launcher)
                .into(userImg);

        Log.e(TAG_Updatestream, "LEVEL_" + String.valueOf(profile.getLevel() >= 40) + profile.getLevel());

        if(!profile.getIs_crown()) {
            if (profile.getLevel() >= 60) {
                int margin = (int) getResources().getDimension(R.dimen.Editor_Waveform_Marginleft);

                profile_crown.setVisibility(VISIBLE);

                if(profile.getText_color().isEmpty()) {
                    textviewGradientFor60(userName);
                    textviewGradientFor60(userId);
                    textviewGradientFor60(bioLay);
                    textviewGradientFor60(followingCount);
                    textviewGradientFor60(followersCount);
                    textviewGradientFor60(likesCount);
                    textviewGradientFor60(textlevel);
                    textviewGradientFor60(postsCount);
                }

                Glide.with(requireContext())
                        .load(R.drawable.level_60)
                        .error(R.mipmap.ic_launcher)
                        .into(profile_crown);
            } else if (profile.getLevel() >= 40) {
                int margin = (int) getResources().getDimension(R.dimen.Editor_Waveform_Marginleft);

                profile_crown.setVisibility(VISIBLE);
                if(profile.getText_color().isEmpty()) {
                    textviewGradient(userName);
                    textviewGradient(userId);
                    textviewGradient(bioLay);
                    textviewGradient(followingCount);
                    textviewGradient(followersCount);
                    textviewGradient(likesCount);
                    textviewGradient(textlevel);
                    textviewGradient(postsCount);
                }

                Glide.with(requireContext())
                        .load(R.drawable.level_40)
                        .error(R.mipmap.ic_launcher)
                        .into(profile_crown);
            }
        }

        userName.setText(profile.getName() + "");
        userId.setText(profile.getUserName() + "");
        followersCount.setNumber(String.valueOf(profile.getFollowers()));
        followingCount.setNumber(String.valueOf(profile.getFollowings()));
        likesCount.setNumber(String.valueOf(profile.getLikes()));
        postsCount.setNumber(String.valueOf(profile.getVideosCount()));


        if (profile.getVerified_user() != null && profile.getVerified_user().equals("1")) {
            userName.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0);
        } else {
            userName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }
//        bioLay.setText(profile.getBio() + " ");
//        bioLink.setText(profile.getBioLink() + " ");
//
//        if(profile.getBioLink()==null || profile.getBioLink().isEmpty()){
//            bioLink.setVisibility(GONE);
//        }else  bioLink.setVisibility(VISIBLE);

        bioLay.setText(profile.getBio() + " ");
        if (profile.getBioLink() == null || profile.getBioLink().isEmpty()) {
            bioLink.setVisibility(GONE);
        } else {
            bioLink.setVisibility(VISIBLE);
            bioLink.setText(profile.getBioLink() + "");
        }

        bioLink.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            if (profile.getBioLink() != null && !profile.getBioLink().isEmpty()) {
                openBioLinkInBrowser(profile.getBioLink());
            } else {
                Toast.makeText(requireContext(), "Invalid URL", Toast.LENGTH_SHORT).show();
            }
        });

        if (profile.getHide_my_level().equalsIgnoreCase("true")) {
            levelLay.setVisibility(INVISIBLE);
        } else {
            levelLay.setVisibility(VISIBLE);
            textlevel.setText("Lv." + profile.getLevel());
            if (profile.getLevel() >= 40) {
                Glide.with(requireContext())
                        .load(Util.calculateTier(requireContext(), profile.getLevel(), profile.getLast_gifted_date(), true))
                        .into(levelIV);
            } else {
                Glide.with(requireContext())
                        .load(Util.calculateTier(requireContext(), profile.getLevel(), profile.getLast_gifted_date(), false))
                        .into(levelIV);
            }
        }
/*
        //todo level fade
        if (Util.isDateReached(profile.getLast_gifted_date(),AdminData.last_gifted_date_limit)){
            levelIV.setAlpha(0.5f);
        }else{
            levelIV.setAlpha(1f);
        }*/

        if (profile.getUserId().equals(GetSet.getUserId())) {
            followBtn.setVisibility(GONE);
            mentionBtn.setVisibility(GONE);
            MessageBtn.setVisibility(GONE);
        } else {
            mentionBtn.setVisibility(VISIBLE);
            followBtn.setVisibility(VISIBLE);
            MessageBtn.setVisibility(VISIBLE);
        }

        MessageBtn.setOnClickListener(v -> {
            Intent chatIntent = new Intent(requireContext(), ChatActivity.class);
            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId());
            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName());
            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage());
            chatIntent.putExtra(com.cashgate.chobi.utils.Constants.TAG_BLOCKED_BY_ME, profile.getBlockedByMe());
            startActivity(chatIntent);
        });

        if (profile.getFollow().equals("false")) {
            followBtn.setText(getString(R.string.follow));
        } else {
            followBtn.setText(getString(R.string.unfollow));
        }

        mentionBtn.setOnClickListener(v -> {
            if (GetSet.getUserId().equalsIgnoreCase(profile.getUserId())) {

            } else {
                if (userProfileDialog != null && userProfileDialog.isShowing()) {
                    topBottomSheet();
                    String mentionTxt = String.format(getString(R.string.mention), profile.getName());
                    edtMessage_new.setText(mentionTxt);
                    edtMessage_new.setSelection(mentionTxt.length());
                    userProfileDialog.dismiss();
                }
            }
        });

        followBtn.setOnClickListener(v -> {
            if (profile.getBlockedByMe().equals(Constants.TAG_TRUE)) {
                App.makeToast(getString(R.string.unblock_follow_description));
            } else {
                App.preventMultipleClick(followBtn);
                Log.e(TAG, "FollowUnFollowResponse" + new Gson().toJson(profile));
                followUnFollowUser(profile.getUserId(), profile, userProfileDialog, from);
            }

        });
        if (isHost) {
            switchLiveBtn.setVisibility(GONE);
        } else {
            Log.d(TAG_ZEGO, "switchLiveBtn from" + from);
            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null
                    && ZEGOLiveStreamingManager.getInstance().isAudience(GetSet.getUserId())
                    && !hostId.equals(profile.getUserId())
                    && from.equals("profile")) {
                Log.d(TAG_ZEGO, "switchLiveBtn" + "1");
                if (ZEGOLiveStreamingManager.getInstance().isAudience(GetSet.getUserId())) {
                    switchLiveBtn.setVisibility(GONE);
                    Log.d(TAG_ZEGO, "switchLiveBtn" + "2");
                } else {
                    Log.d(TAG_ZEGO, "switchLiveBtn" + "3");
                    switchLiveBtn.setVisibility(VISIBLE);
                    MessageBtn.setVisibility(GONE);
                }
            } else if (from.equals("profile1")) {
                switchLiveBtn.setVisibility(VISIBLE);
                MessageBtn.setVisibility(GONE);
                Log.d(TAG_ZEGO, "switchLiveBtn" + "4");
            } else if (from.equals("leader") && selected_stream != null) {
                switchLiveBtn.setVisibility(VISIBLE);
                MessageBtn.setVisibility(GONE);
                Log.d(TAG_ZEGO, "switchLiveBtn" + "5");
            } else {
                Log.d(TAG_ZEGO, "switchLiveBtn" + "6");
                switchLiveBtn.setVisibility(GONE);
            }
        }

        giftLay.setOnClickListener(view -> {
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    isViewTapped = false;
                    selected_userId_forGift = profile.getUserId();
                    selected_userName_forGift = profile.getName();
                    openGiftDialog("", "");
                    //  userProfileDialog.dismiss();
                    if (userProfileDialog != null && userProfileDialog.isShowing()) {
                        userProfileDialog.dismiss();
                    }
                }
            }, 500);
        });
        GiftBtnnew.setOnClickListener(view -> {
            Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    isViewTapped = false;
                    selected_userId_forGift = profile.getUserId();
                    selected_userName_forGift = profile.getName();
                    openGiftDialog("", "");
                    //  userProfileDialog.dismiss();
                    if (userProfileDialog != null && userProfileDialog.isShowing()) {
                        userProfileDialog.dismiss();
                    }

                }
            }, 500);
        });

        switchLiveBtn.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            Intent intent = new Intent(requireContext(), SwipeLiveActivity.class);
            intent.putExtra("from", "viewer"); //from(getContext())page
            intent.putExtra("type", type);
            intent.putExtra(StreamConstants.TAG_TITLE, "test");
            intent.putExtra(StreamConstants.TAG_INVITE_LINK, "");
            intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
            intent.putExtra("host", false);

            if (pkViewList != null && pkViewList.size() > 1) {
                Log.e(TAG_ZEGO, "initProfileDialog: ::::::switchLive::::pkview:::if" + new Gson().toJson(pkViewList));
                for (StreamDetails streamDetails : pkViewList) {
                    if (Objects.equals(profile.getUserId(), streamDetails.getPublisherId())) {
                        Log.e(TAG_ZEGO, "initProfileDialog: ::::::switchLive::::pkview in:::" + streamDetails.getName());
                        Log.e(TAG_ZEGO, "liveID: ::::::switchLive::::pkview in:::" + streamDetails.getName());
                        intent.putExtra("publisherName", streamDetails.getPublisherName());
                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamDetails.getName());
                        intent.putExtra("hostId", streamDetails.getPublisherId());
                        intent.putExtra("hostName", streamDetails.getPublisherName());
                        intent.putExtra("hostImage", streamDetails.getPublisherImage());
                        intent.putExtra("liveID", streamDetails.getName());
                    }
                }
            } else {
                Log.e(TAG, "initProfileDialog: ::::::switchLive::::1:::" + selected_stream.getName());
                intent.putExtra("publisherName", selected_stream.getPublisher_name());
                intent.putExtra(StreamConstants.TAG_STREAM_NAME, selected_stream.getName());
                intent.putExtra("hostId", selected_stream.getPublisher_id());
                intent.putExtra("hostName", selected_stream.getPublisher_name());
                intent.putExtra("hostImage", selected_stream.getPublisher_image());
                intent.putExtra("liveID", selected_stream.getName());
            }

            if (selected_stream != null) {
                if (isHost) {
                    guestRequestedUsers.clear();
                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                        if (BattleID.equals("") || BattleID == null) {
                            // endOrQuitePkBattleStream();
                            streamersLeft();
                            unSubscribeStreamGuest();
                        } else {
                            if (isBattleStarted) {
                                endBattlePusher();
                                isBattleStarted = false;
                            } else {
                                //  endOrQuitePkBattleStream();
                                streamersLeft();
                                unSubscribeStreamGuest();
                            }
                        }
                    } else {
                        stopStream("switchLive", "");
                        livestopstream();
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                    }
                } else {
                    if (ZEGOLiveStreamingManager.getInstance().isCoHost(com.cashgate.chobi.model.GetSet.getUserId())) {
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                        micStatus = false;
                        ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
                        ZEGOSDKManager.getInstance().expressService.openCamera(false);
                        ZEGOSDKManager.getInstance().expressService.stopPreview();
                        ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
                        subscribeStream("single", "initprofile");
                        handView.setVisibility(VISIBLE);
                        mlsTxt.setVisibility(VISIBLE);
                        //feb1  mlsTxt.setText("Multilive");
                        binding.liveCohostView.updateList();
                    } else {
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                        ZEGOSDKManager.getInstance().logoutRoom(null);
                        userLists.clear();
                        a_viewer_list.clear();
                        b_viewer_list.clear();
                    }
                }
                intent.putExtra("profile_verified", profile_verified);//need to change
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        //newly added by shankari for fixing null issues
                        Log.e(TAG, "initProfileDialog : publishername" + selected_stream.getPublisher_name());
                        Log.e(TAG, "initProfileDialog : streaname" + selected_stream.getName());
                        intent.putExtra("publisherName", selected_stream.getPublisher_name());
                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, selected_stream.getName());
                        intent.putExtra("hostId", selected_stream.getPublisher_id());
                        intent.putExtra("hostName", selected_stream.getPublisher_name());
                        intent.putExtra("hostImage", selected_stream.getPublisher_image());
                        intent.putExtra("liveID", selected_stream.getName());
                        intent.putExtra("host_level", String.valueOf(profile.getLevel()));//need to change
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        selected_stream = null;
                        startActivity(intent);
                        requireActivity().getSupportFragmentManager().popBackStack();
                    }
                }, 1000);
            } else {
                if (pkViewList != null && pkViewList.size() > 1) {
                    Log.e(TAG_ZEGO, "initProfileDialog: ::::::switchLive::::pkview:::1" + new Gson().toJson(pkViewList));
                    for (StreamDetails streamDetails : pkViewList) {
                        if (Objects.equals(profile.getUserId(), streamDetails.getPublisherId())) {
                            getStreamDetails(streamDetails.getName(), "switch", "", "", "", String.valueOf(profile.getLevel()));
                            break;
                        }
                    }
                } else {
                    getStreamDetails(other_liveId, "switch", "", "", "", String.valueOf(profile.getLevel()));
                }

                Log.e(TAG, "initProfileDialog: ::::::switchLive::::2:::" + other_liveId);

            }

            if (!isAdded() && userProfileDialog != null && userProfileDialog.isShowing()) {
                userProfileDialog.dismiss();
                userProfileDialog = null;
            }

            total_pk_gems_host1 = 0;
            total_pk_gems_host2 = 0;
            isBattleStarted = false;

            if (pusher != null) {
                pusher.disconnect();
            }
        });
        userImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ZEGOLiveStreamingManager.getInstance().isAudience(GetSet.getUserId())) {
                    App.preventMultipleClick(v);
                    Intent profile1 = new Intent(requireContext(), OthersProfileActivity.class);
                    profile1.putExtra(com.cashgate.chobi.utils.Constants.TAG_USER_ID, profile.getUserId());
                    profile1.putExtra(com.cashgate.chobi.utils.Constants.TAG_USER_IMAGE, profile.getUserImage());
                    startActivity(profile1);
                }
            }
        });
    }

    private void makeAsModerator(String from, String type, String blockUserId) {
        JsonObject eventData = new JsonObject();
        eventData.addProperty("moderator_id", blockUserId);
        eventData.addProperty("user_id", GetSet.getUserId());
        eventData.addProperty("api", "false");
        eventData.addProperty("moderator", "1".equals(type) ? "false" : "true");

        Log.e(TAG, "print Block User pusher params --> " + eventData);
        pusherService.makeAsModeratorNew(eventData)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher makeasmoderator: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher makeasmoderator failuer: " + t);
                    }
                });
    }

    public void sendBlockComment(String from, String type/*, TextView textview*/) {
        JsonObject eventData = new JsonObject();
        eventData.addProperty("blocked_userid", BlockUserId);
        eventData.addProperty("socket_id", pusher.getConnection().getSocketId());
        eventData.addProperty("stream_name", streamNameNew);
        // eventData.addProperty("user_id", GetSet.getUserId());
        eventData.addProperty("user_id", hostId);
        eventData.addProperty("channel_name", "private-" + liveID);
        if (from.equals("comment")) {
            eventData.addProperty("type", "comment");
        } else {
            eventData.addProperty("type", "stream");
        }

        //1 = block = true
        //0 = unblock = false
        if (type.equals("1")) {
            eventData.addProperty("block", "false");
        } else {
            eventData.addProperty("block", "true");
        }

        Log.e(TAG, "print Block User pusher params --> " + eventData);

        Call<HashMap<String, String>> call = pusherService.sendBlockPusher(eventData);
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                Log.e("Pusher success", new Gson().toJson(response.body()));

                // userProfileDialog.dismiss();
                if (userProfileDialog != null && userProfileDialog.isShowing()) {
                    userProfileDialog.dismiss();
                }

                getProfile(BlockUserId, "profileblock");

            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                Log.e("Pusher onFailure", t.getMessage());

            }
        });

    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> purchases) {

        //Sep1
        if (!isAdded()) {
            Log.w("PkLiveStreamingFragment", "onPurchasesUpdated called but fragment not attached.");
            return;
        }

        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK
                && purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchaseSku.equals(purchase.getProducts().get(0))) {
                    //Consume Item to purchase again.
                    if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        payInApp(purchase);
                        handlePurchase(purchase.getPurchaseToken());
                    }
                    break;
                }
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            // Handle an error caused by a user cancelling the purchase flow.
            // App.makeToast(getString(R.string.purchase_cancelled));
            //sep1 newly added
            requireActivity().runOnUiThread(() -> {
                App.makeToast(getString(R.string.purchase_cancelled));
            });
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            // Handle an error caused by if item already owned.
            billingClient.queryPurchaseHistoryAsync(QueryPurchaseHistoryParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(), new PurchaseHistoryResponseListener() {
                @Override
                public void onPurchaseHistoryResponse(BillingResult billingResult, List<PurchaseHistoryRecord> purchasesList) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                        for (PurchaseHistoryRecord purchase : purchasesList) {
                            if (purchaseSku.equals(purchase.getProducts().get(0))) {
                                handlePurchase(purchase.getPurchaseToken());
                                break;
                            }
                        }
                    }
                }
            });
        } else {
        }

    }


    private void openBioLinkInBrowser(String url) {

        String finalUrl = CommonFun.INSTANCE.validateAndFormatUrl(url);
        Log.e(TAG, "openBioLinkInBrowser: :::::$finalUrl");
        if (URLUtil.isValidUrl(finalUrl)) {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl));
            startActivity(intent);
        } else {
            Toast.makeText(requireContext(), "Invalid URL", Toast.LENGTH_SHORT).show();
        }
    }

    void handlePurchase(String purchaseToken) {
        if(isAdded()) {
            ConsumeParams consumeParams = ConsumeParams.newBuilder().setPurchaseToken(purchaseToken).build();
            ConsumeResponseListener listener = new ConsumeResponseListener() {
                @Override
                public void onConsumeResponse(BillingResult billingResult, @NonNull String purchaseToken) {
                    if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {

                    }
                }
            };
            billingClient.consumeAsync(consumeParams, listener);
        }
    }

    private void payInApp(Purchase purchase) {
        if (NetworkReceiver.isConnected()) {

            GemsPurchaseRequest request = new GemsPurchaseRequest();
            request.setUserId(GetSet.getUserId());
            request.setGemId(purchaseSku);
            request.setPaidAmount(/*purchaseCurrency + */"" + purchasePrice);
            request.setTransactionId(purchase.getOrderId());
            request.setPurchase_type("inapp");
            request.setSdk_token("");
            request.setPurchaseToken(/*Base64.encodeToString(*/purchase.getPurchaseToken()/*.getBytes(), Base64.DEFAULT)*/);
            //token and in app two lines added

            try {
                request.setTime_zone(TimeZone.getDefault().getID());
            } catch (Exception e) {
                e.printStackTrace();
            }

            Call<GemsPurchaseResponse> call = apiInterfaceforProfile.androidverifyReceipt(request);
            call.enqueue(new Callback<GemsPurchaseResponse>() {
                @Override
                public void onResponse(@NonNull Call<GemsPurchaseResponse> call, @NonNull Response<GemsPurchaseResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        GemsPurchaseResponse purchaseResponse = response.body();
                        if (response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                            com.cashgate.chobi.model.GetSet.setGems(Float.valueOf(purchaseResponse.getAvailableGems()));
                            SharedPref.putFloat(SharedPref.GEMS, com.cashgate.chobi.model.GetSet.getGems());
                            gemBalTV.setText(com.cashgate.chobi.model.GetSet.getGems() + " " + getString(R.string.coins));
                            Toast.makeText(requireContext(), "Coins are updated.", Toast.LENGTH_SHORT).show();
                        }
                    }
                }

                @Override
                public void onFailure(@NonNull Call<GemsPurchaseResponse> call, @NonNull Throwable t) {

                }
            });
        }
    }

    @Override
    public void onRequestClick(Map<String, String> map, String status, int position) {
        if (status.equals("reject")) {
            if (checkUserOnline(map.get("user_id"))) {
                sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "reject", map.get(Constants.USER_TYPE), position + "");
                roomRequestList.remove(map);
            } else {
                roomRequestList.remove(map);
                Toast.makeText(requireContext(), "User went offline!", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (gemList != null && gemList.size() < max_cohost_allowed
            ) {
                if (checkUserOnline(map.get("user_id"))) {

                    sendConfirmationToCohost(map.get("user_id"), map.get(Constants.TAG_USER_NAME), "accept", map.get(Constants.USER_TYPE), position + "");
                    //updateStream("onRequestClick",hostId, "multiple", "", "", "", null);
                    Log.e(TAG_Updatestream, "multiliveApiCalled : " + multiliveApiCalled);
                     /*if(!multiliveApiCalled) {
                         updateStreamDynamic("onRequestClick", hostId, "multiple", "", "", "", null);
                     }*/
                    updateStreamDynamic("onRequestClick", hostId, "multiple", "", "", "", null);
                    roomRequestList.remove(map);
                } else {
                    roomRequestList.remove(map);

                    Toast.makeText(requireContext(), "User went offline!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(requireContext(), "Room is already full!", Toast.LENGTH_SHORT)
                        .show();
            }
        }

//        roomRequestAdapter.notifyItemRemoved(position);


        if (roomRequestDialog != null && roomRequestDialog.isShowing() && roomRequestList.isEmpty()) {
            roomRequestDialog.dismiss();
            roomRequestLay.setVisibility(GONE);
        }

    }


    public class ViewersTestAdapter extends RecyclerView.Adapter<ViewersTestAdapter.MyViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewersList;
        Context context;
        Random rnd;
        int row_index = -1;
        String from;


        public ViewersTestAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewersList, String from) {
            this.viewersList = viewersList;
            this.context = context;
            rnd = new Random();
            this.from = from;
        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.mls_item_live_user, parent, false);

            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, final int position) {
            final StreamDetails.LiveViewers viewer = viewersList.get(position);
            int color = Color.argb(60, rnd.nextInt(255), rnd.nextInt(255), rnd.nextInt(255));
            Glide.with(requireContext()).load(AdminData.mediaURL + viewer.getUserImage())
                    .apply(RequestOptions.circleCropTransform())
                    .thumbnail(0.5f)
                    .error(R.mipmap.ic_launcher)
                    .transition(new DrawableTransitionOptions().crossFade())
                    .into(holder.userImage);


            holder.txt_viewer_name.setText(viewer.getUserName());

            if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                holder.txt_invite_send.setText("يرسل");
            } else {
                holder.txt_invite_send.setText("Send");
            }

            if (from.equals("request")) {
                holder.txt_invite_send.setVisibility(VISIBLE);
                for (String str : guestRequestedUsers) {
                    if (str.equals(viewer.userId)) {
                        holder.txt_invite_send.setText(getString(R.string.text_req_send));
                        break;
                    }
                }

            } else {
                holder.txt_invite_send.setVisibility(GONE);
            }

            holder.item_lay.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                getProfile(viewer.userId, "profile");
            });
            holder.txt_invite_send.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (!checkUserInRequestList(viewer.getUserId())) {
                        if (bottomDialogViewers.isShowing()) {
                            bottomDialogViewers.dismiss();
                        }
                        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                            if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("يرسل")) {
                                row_index = position;
                                sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), position + "");
                                notifyDataSetChanged();
                            } else if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("تم ارسال الطلب")) {
                                Toast.makeText(requireContext(), "طلب إرسال وانتظار الموافقة", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            if (holder.txt_invite_send.getText().toString().equalsIgnoreCase("Send")) {
                                row_index = position;
                                String[] mRoomRequestID = {null};
                                ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                                ZEGOSDKUser hostUser = ZEGOLiveStreamingManager.getInstance().getHostUser();
                                RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(mRoomRequestID[0]);
                                if (roomRequest == null) {
                                    JSONObject jsonObject = new JSONObject();
                                    try {
                                        jsonObject.put("room_request_type", RoomRequestType.INVITE_COHOST);
                                    } catch (JSONException e) {

                                    }
                                    ZEGOSDKManager.getInstance().zimService.sendRoomRequest(hostUser.userID, jsonObject.toString(),
                                            new RoomRequestCallback() {
                                                @Override
                                                public void onRoomRequestSend(int errorCode, String requestID) {
                                                    Log.d(TAG_ZEGO, "onRoomRequestSend");
                                                    if (errorCode == 0) {
                                                        Toast.makeText(requireContext(), getString(R.string.request_send_successfully), Toast.LENGTH_SHORT).show();
                                                        mRoomRequestID[0] = requestID;
                                                        Log.e(TAG, "onRoomRequestSend: ::::::::::" + errorCode + ":::" + requestID);
                                                        sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), position + "");
                                                    }
                                                }
                                            });
                                }
                                notifyDataSetChanged();
                            } else if (holder.txt_invite_send.getText().toString().equalsIgnoreCase(getString(R.string.text_req_send))) {
                                Toast.makeText(requireContext(), getString(R.string.text_request_send), Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        Toast.makeText(requireContext(), getString(R.string.already_request_received_from_this_guest), Toast.LENGTH_SHORT).show();
                    }

                }
            });

            if (row_index == position) {
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    holder.txt_invite_send.setText("تم ارسال الطلب");
                } else {
                    holder.txt_invite_send.setText("Request Sent");
                }
            }
        }

        @Override
        public int getItemCount() {

            return viewersList.size();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            LinearLayout item_lay;
            ImageView userImage;
            TextView txt_viewer_name, txt_invite_send;

            public MyViewHolder(View view) {
                super(view);
                item_lay = view.findViewById(R.id.item_lay);
                userImage = view.findViewById(R.id.userImage);
                txt_viewer_name = view.findViewById(R.id.txt_viewer_name);
                txt_invite_send = view.findViewById(R.id.txt_invite_send);
            }
        }

    }


    public class ViewerListViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewersList;
        Context context;
        Random rnd;
        String type;

        public static int VIEW_TYPE_EMPTY_SEAT = 0;
        public static int VIEW_TYPE_HOST_SEAT = 1;

        public ViewerListViewAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewersList, String type) {
            this.viewersList = viewersList;
            this.context = context;
            this.type = type;
            rnd = new Random();
        }

        @Override
        public int getItemViewType(int position) {
            if (position < viewersList.size())
                return VIEW_TYPE_HOST_SEAT;
            else return VIEW_TYPE_EMPTY_SEAT;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_HOST_SEAT) {
                View itemView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.content_pk_top_gifter, parent, false);

                return new MyViewHolder(itemView);
            } else {
                View itemView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.content_pk_top_gifter, parent, false);

                return new EmptyViewHolder(itemView);
            }
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position) {
           /* if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo()!=null){
                if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 2)
                {
                    recycler_a_viewers.setVisibility(VISIBLE);
                    recycler_a_viewers1on1.setVisibility(GONE);
                }else{
                    recycler_a_viewers1on1.setVisibility(VISIBLE);
                    recycler_a_viewers.setVisibility(GONE);
                }
            }*/
            if (holder instanceof MyViewHolder) {
                StreamDetails.LiveViewers viewer = viewersList.get(position);
                ((MyViewHolder) holder).rankTV.setVisibility(VISIBLE);
                Glide.with(context).load(AdminData.mediaURL + viewer.getUserImage())
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(((MyViewHolder) holder).userImage);
                if (TextUtils.isEmpty(viewer.getIs_crown_url())) {
                    ((MyViewHolder) holder).svgaTopGifterCrown.setVisibility(INVISIBLE);
                } else {
                    playGiftAnimation(viewer.getIs_crown_url(), ((MyViewHolder) holder).svgaTopGifterCrown);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ((MyViewHolder) holder).userImage.setBorderColor(requireContext().getColor(R.color.colorSecondaryVariant));
                }
                ((MyViewHolder) holder).rankTV.setText((position + 1) + "");

                if (position == 0) {
                    ((MyViewHolder) holder).mvpTV.setVisibility(VISIBLE);
                } else {
                    ((MyViewHolder) holder).mvpTV.setVisibility(GONE);
                }

                holder.itemView.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    showPkContributorsViewersList("selfHost", liveID);
                });

            } else {
                ((EmptyViewHolder) holder).mvpTV.setVisibility(GONE);
                ((EmptyViewHolder) holder).rankTV.setText("");
                ((EmptyViewHolder) holder).userImage.setImageDrawable(null);
                ((EmptyViewHolder) holder).svgaTopGifterCrown.setVisibility(INVISIBLE);
            }
        }

        @Override
        public int getItemCount() {
            return /*Math.min(viewersList.size(), 3);*/3;
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            TextView mvpTV;
            StrokeTextView rankTV;
            ConstraintLayout itemLay;
            SVGAImageView svgaTopGifterCrown;

            public MyViewHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                mvpTV = view.findViewById(R.id.mvpTV);
                rankTV = view.findViewById(R.id.rankTV);
                itemLay = view.findViewById(R.id.itemLay);
                svgaTopGifterCrown = view.findViewById(R.id.svgaTopGifterCrown);
            }
        }

        public class EmptyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            TextView mvpTV;
            StrokeTextView rankTV;
            ConstraintLayout itemLay;
            SVGAImageView svgaTopGifterCrown;

            public EmptyViewHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                mvpTV = view.findViewById(R.id.mvpTV);
                rankTV = view.findViewById(R.id.rankTV);
                itemLay = view.findViewById(R.id.itemLay);
                svgaTopGifterCrown = view.findViewById(R.id.svgaTopGifterCrown);
            }
        }

    }

    public class ViewerListBViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        ArrayList<StreamDetails.LiveViewers> viewersList;
        Context context;
        Random rnd;

        public static int VIEW_TYPE_EMPTY_SEAT = 0;
        public static int VIEW_TYPE_HOST_SEAT = 1;

        public ViewerListBViewAdapter(Context context, ArrayList<StreamDetails.LiveViewers> viewersList) {
            this.viewersList = viewersList;
            this.context = context;
            rnd = new Random();
        }


        @Override
        public int getItemViewType(int position) {
            if (position < viewersList.size())
                return VIEW_TYPE_HOST_SEAT;
            else return VIEW_TYPE_EMPTY_SEAT;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_HOST_SEAT) {
                View itemView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.content_pk_top_gifter, parent, false);

                return new MyViewHolder(itemView);
            } else {
                View itemView = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.content_pk_top_gifter, parent, false);

                return new EmptyViewHolder(itemView);
            }
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder holder, final int position) {
           /* if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo()!=null){
                if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 2)
                {
                    recycler_a_viewers.setVisibility(VISIBLE);
                    recycler_a_viewers1on1.setVisibility(GONE);
                }else{
                    recycler_a_viewers1on1.setVisibility(VISIBLE);
                    recycler_a_viewers.setVisibility(GONE);
                }
            }*/
            if (holder instanceof MyViewHolder) {

                StreamDetails.LiveViewers viewer = viewersList.get(position);
                ((MyViewHolder) holder).rankTV.setVisibility(VISIBLE);
                Glide.with(context).load(AdminData.mediaURL + viewer.getUserImage())
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(((MyViewHolder) holder).userImage);

                if (TextUtils.isEmpty(viewer.getIs_crown_url())) {
                    ((MyViewHolder) holder).svgaTopGifterCrown.setVisibility(INVISIBLE);
                } else {
                    playGiftAnimation(viewer.getIs_crown_url(), ((MyViewHolder) holder).svgaTopGifterCrown);
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    ((MyViewHolder) holder).userImage.setBorderColor(requireContext().getColor(R.color.pk_bar_blue));
                }

                ((MyViewHolder) holder).rankTV.setText((position + 1) + "");

                if (position == 0) {
                    ((MyViewHolder) holder).mvpTV.setVisibility(VISIBLE);
                } else {
                    ((MyViewHolder) holder).mvpTV.setVisibility(GONE);
                }

                holder.itemView.setOnClickListener(v -> {
                    App.preventMultipleClick(v);
                    showPkContributorsViewersList("otherHost", otherLiveID);

                });

            } else {
                ((EmptyViewHolder) holder).mvpTV.setVisibility(GONE);
                ((EmptyViewHolder) holder).rankTV.setText("");
                ((EmptyViewHolder) holder).userImage.setImageDrawable(null);
                ((EmptyViewHolder) holder).svgaTopGifterCrown.setVisibility(INVISIBLE);
            }
        }

        @Override
        public int getItemCount() {
            return 3;/*Math.min(viewersList.size(), 3);*/
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            TextView mvpTV;
            StrokeTextView rankTV;
            ConstraintLayout itemLay;
            SVGAImageView svgaTopGifterCrown;

            public MyViewHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                mvpTV = view.findViewById(R.id.mvpTV);
                rankTV = view.findViewById(R.id.rankTVOppo);
                itemLay = view.findViewById(R.id.itemLay);
                svgaTopGifterCrown = view.findViewById(R.id.svgaTopGifterCrown);
            }
        }


        public class EmptyViewHolder extends RecyclerView.ViewHolder {
            RoundedImageView userImage;
            TextView mvpTV;
            StrokeTextView rankTV;
            ConstraintLayout itemLay;
            SVGAImageView svgaTopGifterCrown;

            public EmptyViewHolder(View view) {
                super(view);
                userImage = view.findViewById(R.id.userImage);
                mvpTV = view.findViewById(R.id.mvpTV);
                rankTV = view.findViewById(R.id.rankTV);
                itemLay = view.findViewById(R.id.itemLay);
                svgaTopGifterCrown = view.findViewById(R.id.svgaTopGifterCrown);
            }
        }

    }

    public class OverlapDecoration extends RecyclerView.ItemDecoration {
        private final static int vertOverlap = -30;

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
            final int itemPosition = parent.getChildAdapterPosition(view);
            outRect.set(0, 0, LocaleManager.isRTL() ? -5 : vertOverlap, 0);
        }
    }

    private void loginRoom(String from) {
        Log.e(TAG, "onRoomLoginResult initial: :::::" + liveID + "test");

        signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (errorCode, message) -> {
            if (errorCode == 0 || errorCode == 6000111) {
                Log.e(TAG, "onRoomLoginResult zegosignin: :::::" + errorCode + " messga:" + message);
                ZEGOSDKManager.getInstance().loginRoom(liveID, ZegoScenario.BROADCAST, new ZEGOSDKCallBack() {
                    @Override
                    public void onResult(int errorCode, String message) {
                        Log.e(TAG, "onRoomLoginResult: room:::::" + errorCode + "::::" + message);

                        if (errorCode == 0 || errorCode == 6000111) {
                            Log.e(TAG, "onRoomLoginResult: :::::1");

                            if (isHost) {
                                ZEGOSDKUser currentUser = ZEGOSDKManager.getInstance()
                                        .expressService.getCurrentUser();
                                ZEGOLiveStreamingManager.getInstance().setHostUser(currentUser);
                            }

                            onJoinRoomSuccess(from);

                        } else if (errorCode == 6000323 || errorCode == 6000320) {
                            ZEGOSDKManager.getInstance().logoutRoom(null);
                            // onJoinRoomFailed();

                        } else {
                            Log.e(TAG, "onRoomLoginResult: :::::2");

                            ZEGOSDKManager.getInstance().logoutRoom(null);
                            ZEGOLiveStreamingManager.getInstance().removeRoomData();
                            ZEGOLiveStreamingManager.getInstance().removeRoomListeners();
                            ZEGOSDKManager.getInstance().disconnectUser();

                            // Safe backstack pop
                  /*  runOnUiThreadSafe(() -> {
                        if (isAdded()) {
                            try {
                                getChildFragmentManager().popBackStack();
                            } catch (IllegalStateException e) {
                                Log.w(TAG, "Fragment not attached yet, skipping popBackStack safely.");
                            }
                        } else {
                            Log.w(TAG, "Fragment is not added yet, cannot popBackStack.");
                        }
                    });*/
                        }
                    }
                });

            }
        });


    }

    private void runOnUiThreadSafe(Runnable task) {
        if (getActivity() != null && isAdded()) {
            requireActivity().runOnUiThread(task);
        } else {
            Log.w(TAG, "Activity not available or fragment not added yet. Skipping UI task.");
        }
    }


    public void startStream(String inviteSocketLink) {

        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, com.cashgate.chobi.model.GetSet.getUserId());
        map.put(StreamConstants.TAG_TITLE, title);
        map.put(StreamConstants.TAG_NAME, streamName);
        map.put(Constants.TAG_TYPE, type);
        map.put(StreamConstants.TAG_STREAM_TOKEN, com.cashgate.chobi.model.GetSet.getStreamToken());
        map.put(StreamConstants.TAG_INVITE_LINK, inviteApiLink + "");
        map.put(StreamConstants.TAG_RECORDING, "" + false);
        //need pass mode
        map.put("mode", mode);

        if (selectedIds.size() > 0)
            map.put(StreamConstants.TAG_GROUP_MEMBERS, TextUtils.join(",", selectedIds));

        Log.e(TAG, "startStream: ::::::" + map);
//        Call<StartStreamResponse> call = apiInterface.startStreamNew(GetSet.getUserId(),title,streamName,type,com.cashgate.chobi.model.GetSet.getStreamToken(),inviteApiLink+"", true+"");
        Call<StartStreamResponse> call = apiInterface.startStream(map);
        call.enqueue(new Callback<StartStreamResponse>() {
            @Override
            public void onResponse(Call<StartStreamResponse> call, Response<StartStreamResponse> response) {
                Log.e(TAG, "onResponse: :::::::::startStream:" + new Gson().toJson(response.body()));
                if (response.isSuccessful() && response.body() != null && response.body().getStatus() != null) {
                    TAG_STREAM_HOST = true;
                    if (response.body().getStatus().equals("true")) {
                        taskID = response.body().getTaskId();
                        MyFirebaseMessagingService.clearAllNotifications(requireContext());

//                        publishStream();
//                        getStreamInfo(liveID, "startStream");
                    }
                }
            }

            @Override
            public void onFailure(Call<StartStreamResponse> call, Throwable t) {
                Log.e(TAG, "onFailure: :::startStream::", t);
                call.cancel();
            }
        });

    }

    private void onJoinRoomFailed() {

        signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (errorCode, message) -> {
            if (errorCode == 0 || errorCode == 6000111) {
                loginRoom("failed");
            }
        });
    }

    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        if (userID != null && !userID.trim().isEmpty()) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        }
    }

    public Task<ShortDynamicLink> getStreamShareLink(String shareLink) {

        String url = Constants.APP_SHARE_URL + "/" + shareLink;
        Task<ShortDynamicLink> shortLinkTask = FirebaseDynamicLinks.getInstance().createDynamicLink()
                .setLink(Uri.parse(url))
                .setDomainUriPrefix("https://" + getString(R.string.dynamic_link_filter) + "/")
                .setIosParameters(new DynamicLink.IosParameters.Builder(getString(R.string.ios_bundle_id))
                        .setAppStoreId(getString(R.string.ios_app_store_id))
                        .setCustomScheme(getString(R.string.ios_bundle_id))
                        .build())
                .setAndroidParameters(new DynamicLink.AndroidParameters.Builder(BuildConfig.APPLICATION_ID)
                        .build())
                .setSocialMetaTagParameters(
                        new DynamicLink.SocialMetaTagParameters.Builder()
                                .setTitle("CHOBI")
                                .setDescription("This link works whether the app is installed or not!")
                                .setImageUrl(Uri.parse("https://firebasestorage.googleapis.com/v0/b/hiddy-89381.appspot.com/o/Untitled%202.png?alt=media&token=5662a93b-1764-43ab-8aee-9e12ab64337b"))
                                .build())
                .buildShortDynamicLink();

        return shortLinkTask;
    }

    private void onJoinRoomSuccess(String from) {

// List<ZEGOSDKUser> roomUsers = ZEGOSDKManager.getInstance().expressService.getRoomUsers();
// Log.d(TAG_ZEGO, "AllRoomUsers" + new Gson().toJson(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().pkUserList));

        if (!isAdded()) return; // Fragment is not attached
        if (isHost && PlayAnimation) {
            PlayAnimation = false;
            if (!from.equalsIgnoreCase("failed")) {
                binding.startTimer.setVisibility(VISIBLE);
            }
            binding.startTimer.addAnimatorListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(@NonNull Animator animation) {

                }

                @Override
                public void onAnimationEnd(@NonNull Animator animation) {
                    if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
                        //  applySavedBeautyFilters();
                        ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera);
                        ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic);
                        ZEGOLiveStreamingManager.getInstance().startPublishingStream();

                        @SuppressWarnings("unchecked")
                        HashMap<String, Integer> selectedEffects = (HashMap<String, Integer>) getArguments().getSerializable("selected_effects");


                        if (selectedEffects != null) {
                            for (Map.Entry<String, Integer> entry : selectedEffects.entrySet()) {
                                String typeName = entry.getKey();
                                int value = entry.getValue();
                                try {
                                    BeautyType type = BeautyType.valueOf(typeName);
                                    ZEGOSDKManager.getInstance().effectsService.enableBeauty(type, true);
                                    ZEGOSDKManager.getInstance().effectsService.setBeautyValue(type, value);
                                    Log.d("EffectsSelected", new Gson().toJson(selectedEffects));
                                } catch (IllegalArgumentException e) {
                                    Log.e("PKLive", "Unknown BeautyType: " + typeName, e);
                                }
                            }
                        }


                    }
//                    ZEGOLiveStreamingManager.getInstance().startPublishingStream();
                    binding.startTimer.setVisibility(GONE);
                }

                @Override
                public void onAnimationCancel(@NonNull Animator animation) {

                }

                @Override
                public void onAnimationRepeat(@NonNull Animator animation) {

                }
            });

//            ZEGOLiveStreamingManager.getInstance().startPublishingStream();
        }
        if (isHost) {
            // TODO ->app link is now bychatt.link , need to change(getContext())            Log.e(TAG, "Invitelink : " + inviteApiLink);
            Task<ShortDynamicLink> shortLinkTask = getStreamShareLink(inviteApiLink);
            shortLinkTask.addOnCompleteListener(requireActivity(), new OnCompleteListener<ShortDynamicLink>() {
                @Override
                public void onComplete(@NonNull Task<ShortDynamicLink> task) {
                    Log.e(TAG, "publishTask" + " response " + task.isSuccessful() + "    streamlink " + inviteApiLink);
                    if (task.isSuccessful()) {
                        // Short link created
                        Uri shortLink = task.getResult().getShortLink();
                        inviteApiLink = "" + shortLink;
                        inviteSocketLink = GetSet.getUserName() + " " + getString(R.string.stream_share_description) + " " + shortLink;
                        //  ZegoExpressEngine.getEngine().setVideoMirrorMode(ZegoVideoMirrorMode.BOTH_MIRROR);
                        startStream(inviteSocketLink);
                        Log.e(TAG, "onComplete:sendChat ::::::::" + inviteApiLink + "::::" + inviteSocketLink);

                        for (ProfileResponse profileResponse : selectedMutual) {
                            Log.e(TAG, "onComplete: :::::::sendChat::::" + new Gson().toJson(profileResponse));
                            sendChat(inviteSocketLink, Constants.TAG_LIVE, profileResponse);
                        }
                    } else {
                        startStream(inviteSocketLink);
                    }
                }
            }).addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure(@NonNull Exception e) {
                    e.printStackTrace();
                }
            });
//             startStream(inviteSocketLink);
        }
        binding.liveBottomMenuBar.setVisibility(VISIBLE);
        checkBottomsButtons(liveID);
        ZEGOSDKManager.getInstance().expressService.startSoundLevelMonitor();
//        ZEGOSDKManager.getInstance().expressService.startAudioSpectrumMonitor();
        initGiftPlayer();

//        getStreamDetails(liveID,"","","","");
//        getStreamInfo(liveID, "initial");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        App.AppLifecycleObserver.removeAppBackgroundListener();
        rootView.getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
        requireContext().unregisterReceiver(streamReceiver);
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }

        if (counter != null) {
            counter.cancel();
        }

        if (pusher != null) {
            pusher.unsubscribe("private-" + liveID);
            pusher.unsubscribe("private-" + GetSet.getUserId());
            pusher.disconnect();
        }

        try {
            if (mediaPlayer != null) {
                mediaPlayer.release();
                mediaPlayer.reset();
                mediaPlayer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        handlerLike.removeCallbacks(progressTimeoutRunnable);
        handler.removeCallbacks(runnable);

        ConnectivityManager connectivityManager = (ConnectivityManager) requireContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        connectivityManager.unregisterNetworkCallback(networkCallback);
    }


    String stream_type = "";

    public void streamDetailsApi(String liveId3) {

        String streamName = "";

        if (is2on2PK() && !isHost) {
            if (mainStreamName == null || mainStreamName.isEmpty()) {
                streamName = liveId3;
            } else {
                streamName = mainStreamName;
            }
        }


        if (NetworkReceiver.isConnected()) {
            Call<StreamDetails> call = apiInterface.getStreamInfo(
                    GetSet.getUserId(),
                    liveId3,
                    user_type,
                    getPKLiveType(),
                    streamName

            );
                   /* :
                    apiInterface.getpkstreamInfo(
                            com.cashgate.chobi.model.GetSet.getUserId(),
                            otherUserID,
                            liveId,
                            otherLiveID,
                            BattleID
                    )*/
            ;

            Log.e("TAG_SCORE_COUNT", "streamDetailsApi: :::::::" + otherUserID + "::::" + liveId3 + "::::" + otherLiveID + "::::" + BattleID + ":::" + (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null));
            call.enqueue(new Callback<StreamDetails>() {
                @Override
                public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                    Log.e("TAG_SCORE_COUNT", "onResponse: ::::::::streamInfo::: --1" + new Gson().toJson(response.body()));
                    if (response.isSuccessful() && response.body() != null) {
                        StreamDetails tempDetails = response.body();
                        if (tempDetails.getName() != null) {

                            if (tempDetails.getName().equals(liveID)) {

                                if (!isHost) {
                                    if (tempDetails.getMulti_disable().equals("true")) {
                                        mlsTxt.setVisibility(GONE);
                                    } else {
                                        mlsTxt.setVisibility(VISIBLE);
                                    }

                                    if (tempDetails.getChat_disable().equals("true")) {
                                        isHostChatDisabled = true;
                                    } else {
                                        isHostChatDisabled = false;
                                    }
                                    if (tempDetails.getFollow().equalsIgnoreCase("false")) {
                                        if (rv_viewers.getVisibility() == GONE) {
                                            binding.header.hostFollow.setVisibility(GONE); //todo follow visible
                                        } else {
                                            binding.header.hostFollow.setVisibility(GONE);
                                        }
                                        binding.header.hostFollow.setVisibility(GONE);
                                    } else {
                                        binding.header.hostFollow.setVisibility(GONE);
                                    }
                                }






                          /*
                          if (tempDetails.getHourly_ranking() !=null) {
                                host_hide.setVisibility(VISIBLE);
                                textLevel_Host.setText("Hourly Ranking : " + tempDetails.getHourly_ranking());
                               *//* if (tempDetails.getUser_level() != null) {
                                    Glide.with(requireContext())
                                            .load(Util.calculateTier(requireContext(), Integer.parseInt(tempDetails.getUser_level()), last_gifted_date))
                                            .into(levelIVV);
                                }*//*
                            }*/
//                        txtViewCountTwo.setText(tempDetails.getWatchCount() != null ? tempDetails.getWatchCount() : "");
                                targetStreamId = tempDetails.getName();
                                if (tempDetails.getName().equals(liveID)) {

                                    totalLikeCount = Integer.parseInt(tempDetails.getTotal_like_count().toString());
//                                textView_likecount.setText(Util.formatNumberToAbbreviation(totalLikeCount) + "");
                                }
                                gemList.clear();
                                gemList.addAll(tempDetails.getStreamCohostList());

                                updateView(cohostList);
                                binding.liveCohostView.updateGemList(gemList);
                                if (isHost) {
                                    if (gemList.size() > 1) {
                                        Log.e(TAG, "run: hostbtn 4");
                                        hostButton.setVisibility(GONE);
                                    } else {
                                        /* hostButton.setVisibility(VISIBLE);*/
                                        if (isEnablePk) {
                                            Log.e(TAG, "run: hostbtn 5");
                                            hostButton.setVisibility(GONE);
                                        } else {
                                            Log.e(TAG, "run: hostbtn 6");
                                            // hostButton.setVisibility(VISIBLE);
                                            if (mode.equals("private")) {
                                                hostButton.setVisibility(GONE);
                                            } else {
                                                hostButton.setVisibility(VISIBLE);
                                            }
                                        }
                                    }
                                }

                                updateGemView();

                                commentList.addAll(tempDetails.getCommentsList());
                                commentsAdapter.notifyItemInserted(commentList.size() - 1);
                                rv_comments.scrollToPosition(commentList.size() - 1);
                                commentsAdapter.notifyDataSetChanged();

                            }


                            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null && !isHost) {
                                if (!isBattleStarted) {
//                                    getStreamInfo(otherLiveID);
                                }

                                if (targetStreamId.equalsIgnoreCase(liveID)) {
                                    vote1 = Integer.parseInt(tempDetails.getTotalGemEarning());

                                } else if (targetStreamId.equalsIgnoreCase(otherLiveID)) {
                                    vote2 = Integer.parseInt(tempDetails.getTotalGemEarning());
                                }

                            }
                        }

                        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                            setGunViewFromStream(tempDetails);
                        }

                    }
                }

                @Override
                public void onFailure(Call<StreamDetails> call, Throwable t) {
                    Log.e(TAG, "onResponse: ::::::::streamInfo:::");
                    t.printStackTrace();
                }
            });


        }
    }

    private void setGunViewFromStream(StreamDetails tempDetails) {
        Log.e("TAG_SCORE_COUNT", "setGunViewFromStream: "+new Gson().toJson(tempDetails));
        if (!isHost) {
            try {
                int teamATotalCount = tempDetails.teamATotalCount;
                int teamBTotalCount = tempDetails.teamBTotalCount;
                total_pk_gems_host2 = teamBTotalCount;
                setGunView(teamATotalCount, teamBTotalCount, "onResponse : StreamDetails");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    public void streamDetailsApi() {
        String streamName = "";

        if (is2on2PK() && !isHost) {
            if (mainStreamName == null || mainStreamName.isEmpty()) {
                streamName = liveID;
            } else {
                streamName = mainStreamName;
            }
        }

        if (NetworkReceiver.isConnected()) {
            Call<StreamDetails> call = apiInterface.getStreamInfo(
                    GetSet.getUserId(),
                    liveID,
                    user_type,
                    getPKLiveType(),
                    streamName
            );

            call.enqueue(new Callback<StreamDetails>() {
                @Override
                public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        StreamDetails tempDetails = response.body();
                        Log.e("TAG_SCORE_COUNT", "onResponse: ::::::::streamInfo::: -- 2" + new Gson().toJson(response.body()));

                        if (tempDetails.getName() != null && tempDetails.getName().equals(liveID)) {
                            if (!isHost) {
                                if (tempDetails.getMulti_disable().equals("true")) {
                                    mlsTxt.setVisibility(GONE);
                                    handView.setVisibility(GONE);
                                } else {
                                    mlsTxt.setVisibility(VISIBLE);
                                    handView.setVisibility(VISIBLE);
                                }
                                if (tempDetails.getChat_disable().equals("true")) {
                                    isHostChatDisabled = true;
                                } else {
                                    isHostChatDisabled = false;
                                }
                                setGunViewFromStream(tempDetails);
                            }
                        }
                    }
                }

                @Override
                public void onFailure(Call<StreamDetails> call, Throwable t) {
                    Log.e(TAG, "onResponse: ::::::::streamInfo:::");
                    t.printStackTrace();
                }
            });


        }
    }

    public void getStreamDetails(String liveID, String from, String requestID, String inviter, String inviterName, String host_name) {
        Log.e(TAG_ZEGO, "liveId" + liveID + "from" + from + "requestID" + requestID + "inviter" + inviter + "inviterName" + inviterName + "host_name" + host_name);
        Call<StreamDetails> call3 = apiInterface.getStreamDetailsNew(com.cashgate.chobi.model.GetSet.getUserId(), liveID);
        call3.enqueue(new Callback<StreamDetails>() {
            @Override
            public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                if (!isAdded()) return; // Exit early if fragment not attached
                Log.e(TAG_ZEGO, new Gson().toJson(response.body()));

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        stream_type = response.body().getStreamType();
                        StreamDetails streamDetails = response.body();
                        Log.d(TAG, "onResponse_stream_type: "+stream_type);

                        if (!from.equals("pkRequest") && !from.equals("pkRequestCheck")) {
                            mainStreamName = streamDetails.getMainStreamName();
                            Log.d(TAG_Updatestream, "MAIN STREAM NAME 1: " + mainStreamName);
                        }

                        if (streamDetails.getHourly_ranking() != null && !streamDetails.getHourly_ranking().isEmpty()) {
                            textLevel_Host.setText(getResources().getString(R.string.hourly_ranking) + ":" + streamDetails.getHourly_ranking());
                        }

                        if (from.equals("pkRequest")) {
                            try {
                                startPKDialog = PkInviteAcceptDeclineBtmsheet.Companion.getInstance(
                                        requireActivity().getSupportFragmentManager(),
                                        streamDetails,
                                        new Function0<Unit>() {
                                            @Override
                                            public Unit invoke() {
                                                if (!isAdded()) return null;
                                                PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                                                if (isHost) {
                                                    if (pkBattleInfo != null && pkBattleInfo.getAcceptedPkUserList().size() < 4) {
                                                        hostButton.setVisibility(mode.equals("private") ? GONE : VISIBLE);
                                                    } else {
                                                        hostButton.setVisibility(GONE);
                                                    }
                                                }
                                                getStreamDetails(liveID, "pkRequestCheck", requestID, inviter, inviterName, "");
                                                return null;
                                            }
                                        },
                                        new Function0<Unit>() {
                                            @Override
                                            public Unit invoke() {
                                                Log.e(TAG, "Automatically rejected the pk battle" + ", requestid : " + requestID);
                                                ZEGOLiveStreamingManager.getInstance().rejectPKBattle(requestID);
                                                return null;
                                            }
                                        }
                                );
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else if (from.equals("pkRequestCheck")) {
                            if (stream_type.equals("single")) {
                                ZEGOLiveStreamingManager.getInstance().acceptPKBattle(requestID);
                                if (counter != null) {
                                    counter.cancel();
                                    binding.txtRemainingTime.setVisibility(GONE);
                                    binding.linearTimerLayout.setVisibility(GONE);
                                }
                            } else if ("multiple".equals(streamDetails.streamType) || streamDetails.isBattle) {
                                ZEGOLiveStreamingManager.getInstance().rejectPKBattle(requestID);
                                if (isAdded() && getActivity() != null) {
                                    Toast.makeText(requireContext(), inviterName + getString(
                                            streamDetails.isBattle ? R.string.joined_in_another_battle : R.string.already_in_mls
                                    ), Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                ZEGOLiveStreamingManager.getInstance().acceptPKBattle(requestID);
                                if (counter != null) {
                                    counter.cancel();
                                    binding.txtRemainingTime.setVisibility(GONE);
                                    binding.linearTimerLayout.setVisibility(GONE);
                                }
                            }
                        } else if (from.equalsIgnoreCase("switch")) {
                            if (StreamConstants.TAG_LIVE.equals(streamDetails.type)) {
                                if ("false".equals(streamDetails.streamblock)) {
                                    if ("false".equals(streamDetails.streamkickout)) {
                                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                                        ZEGOSDKManager.getInstance().logoutRoom(null);
                                        userLists.clear();
                                        a_viewer_list.clear();
                                        b_viewer_list.clear();
                                        Log.e(TAG, "ENTERS HERE1");

                                        ZEGOLiveStreamingManager.getInstance().removeRoomData();
                                        ZEGOLiveStreamingManager.getInstance().removeRoomListeners();

                                        if (isAdded() && getActivity() != null) {
                                            Intent intent = new Intent(requireContext(), SwipeLiveActivity.class);
                                            intent.putExtra("from", "viewer");
                                            intent.putExtra("type", streamDetails.type);
                                            intent.putExtra("publisherName", streamDetails.getPostedBy());
                                            intent.putExtra(StreamConstants.TAG_TITLE, streamDetails.getTitle());
                                            intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamDetails.getName());
                                            intent.putExtra(StreamConstants.TAG_INVITE_LINK, streamDetails.getInviteLink());
                                            intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, "");
                                            intent.putExtra("hostId", streamDetails.publisherId);
                                            intent.putExtra("hostName", streamDetails.postedBy);
                                            intent.putExtra("hostImage", streamDetails.publisherImage);
                                            intent.putExtra("host", false);
                                            intent.putExtra("liveID", streamDetails.getName());
                                            intent.putExtra("profile_verified", streamDetails.getProfile_verified() + "");
                                            intent.putExtra("host_level", host_name + "");
                                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                            startActivity(intent);
                                            requireActivity().finish();
                                        }
                                    } else {
                                        if (isAdded() && getActivity() != null) {
                                            Toast.makeText(requireContext(), getString(R.string.stream_kickOut_aleart), Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                } else {
                                    if (isAdded() && getActivity() != null) {
                                        Toast.makeText(requireContext(), getString(R.string.stream_block_alert), Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        } else {
                            inviteApiLink = streamDetails.getInviteLink();
                            if (isAdded() && getActivity() != null) {
                                inviteSocketLink = GetSet.getUserName() + " " + getString(R.string.stream_share_description) + " " + inviteApiLink;
                                Log.e(TAG, "onResponse: ::::::" + inviteSocketLink);
                            }

                            if (!isHost) {
                                if (!"1on1".equalsIgnoreCase(stream_type)) {
                                    streamDetailsApi(liveID);
                                } else {
                                    getStreamInfo(liveID, "initial");
                                }
                            }
                        }

                        if (!Constants.TAG_LIVE.equals(response.body().getType())) {
                            showLiveEndDialog();
                        }
                    } else {
                        stream_type = "";
                    }
                }
            }

            @Override
            public void onFailure(Call<StreamDetails> call, Throwable t) {
                call.cancel();
                // Optional: Log or handle failure
            }
        });
    }


    private void closeConfirmDialog(String message) {
        Builder builder = new Builder(requireContext());
        builder.setMessage(message);
        builder.setPositiveButton(getString(R.string.okay), new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if (isHost) {
                    TAG_STREAM_HOST = false;
                    guestRequestedUsers.clear();
                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                        if (BattleID.equals("") || BattleID == null) {
                            //endOrQuitePkBattleStream(); - new changes
                            streamersLeft();
                            unSubscribeStreamGuest();
                        } else {
                            if (isBattleStarted) {
                                endBattlePusher();
                                isBattleStarted = false;
                            } else {
                                // endOrQuitePkBattleStream(); - new changes
                                streamersLeft();
                                unSubscribeStreamGuest();
                            }
                        }
                    } else {
                        stopStream("close dialog", "");
                        livestopstream();
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                    }
                } else {
                    if (ZEGOLiveStreamingManager.getInstance().isCoHost(com.cashgate.chobi.model.GetSet.getUserId())) {
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                        micStatus = false;
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                ZEGOSDKManager.getInstance().expressService.stopPreview();
                                ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
                                joinCoHost.onDataReceived(false);
                            }
                        }, 300);

                        user_type = "viewer";
                        subscribeStream("single", "closedialog");
                        menuBinding.filterLay.setVisibility(GONE);
                        streamDetailsApi();
                        getStreamInfo(liveID, "cohost exist");
                        binding.liveCohostView.updateList();

                        Intent newIntent = new Intent(requireActivity(), MainActivity.class);
                        requireActivity().startActivity(newIntent);
                    } else {
                        unSubscribeStream(GetSet.getUserId());
                        ZEGOSDKManager.getInstance().logoutRoom(null);
                        requireActivity().finish();
                        userLists.clear();
                        a_viewer_list.clear();
                        b_viewer_list.clear();
                    }
                }
                isInLive = false;
            }
        });
        builder.setNegativeButton(getString(R.string.no), new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
        Typeface typeface = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_regular);
        } else {
            typeface = ResourcesCompat.getFont(getContext(), R.font.font_regular);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);

    }

    private void closeConfirmDialog() {
        if (isAdded() && getActivity() != null) {
            Log.e(TAG, "closeConfirmDialog: :::::::");
            if (isHost) {
                guestRequestedUsers.clear();
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                    if (BattleID.equals("") || BattleID == null) {
                        // endOrQuitePkBattleStream(); -- new changes
                        streamersLeft();
                        unSubscribeStreamGuest();
                    } else {
                        if (isBattleStarted) {
                            endBattlePusher();
                            isBattleStarted = false;
                        } else {
                            // endOrQuitePkBattleStream(); -- new changes
                            streamersLeft();
                            unSubscribeStreamGuest();
                        }
                    }
                    SharedPref.putString("pkInfo", "");
                } else {
                    SharedPref.putString("lastStreamId", "");
                    stopStream("close dialog", "");
                    livestopstream();
                    unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                }
            } else {
                if (ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                    unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                    micStatus = false;
                    ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
                    ZEGOSDKManager.getInstance().expressService.openCamera(false);
                    Handler mainHandler = new Handler(Looper.getMainLooper());
                    mainHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            ZEGOSDKManager.getInstance().expressService.stopPreview();
                            ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
                            subscribeStream("single", "closedialog");
                        }
                    }, 300);
                    user_type = "viewer";

                    menuBinding.filterLay.setVisibility(GONE);
               /*feb1 handView.setVisibility(VISIBLE);
                mlsTxt.setVisibility(VISIBLE);*/
                    //FEb1 mlsTxt.setText("Multilive");
                    streamDetailsApi();

                    getStreamInfo(liveID, "cohost exist");
                    binding.liveCohostView.updateList();

                }
                else {
                    unSubscribeStream(GetSet.getUserId());
                    ZEGOSDKManager.getInstance().logoutRoom(null);
                    Intent newIntent = new Intent(requireActivity(), MainActivity.class);
                    requireActivity().startActivity(newIntent);
                    userLists.clear();
                    a_viewer_list.clear();
                    b_viewer_list.clear();
                }
            }
            isInLive = false;
        }

    }


    public void stopStream(String from, String live_summary) {
        Log.e(TAG, "stopStream: ::::::::" + from);
        if (live_summary.equals("live_summary")) {
            showProgressDialog();
        }
        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        map.put("TaskId", /*taskID +*/ "");
        map.put(StreamConstants.TAG_NAME, liveID);

        Call<Map<String, String>> call3 = apiInterface.stopStreamNew(map);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                ZEGOSDKManager.getInstance().logoutRoom(null);
                if (live_summary.equals("live_summary")) {
                    dismissProgressDialog();
                    Intent intent = new Intent(requireContext(), LiveEndActivity.class);
                    intent.putExtra("stream_name", streamNameNew);
                    startActivity(intent);
                    requireActivity().getSupportFragmentManager().popBackStack();
                } else {
                    requireActivity().getSupportFragmentManager().popBackStack();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                ZEGOSDKManager.getInstance().logoutRoom(null);
                requireActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }

    public void deleteVideo() {
        Call<Map<String, String>> call = apiInterface.deleteVideo(GetSet.getToken(), hostId, liveID);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    if (response.body().get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                        requireActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!requireActivity().isFinishing() && liveEndDialog != null) {
                                    Glide.with(requireContext())
                                            .load(hostImage)
                                            .error(R.mipmap.ic_launcher)
                                            .into(end_userProfileImageNew);
                                    String count = (watchCount != null) ? watchCount : "0";
                                    end_txtViewCountTwo.setText(count + "");
                                    binding.endingLayout.txtViewCountTwo.setText(count + "");
                                    liveEndDialog.show();
                                }
                            }
                        });

                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                        ZEGOSDKManager.getInstance().logoutRoom(null);

                    }
                } else {
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
            }
        });
    }


    private long lastUserJoinTime = 0;
    private long lastUserQuite = 0;
    private long lastUserUpdateTime = 0;


    private static final long DEBOUNCE_INTERVAL = 1000; // 1 second

    public void listenSDKEvent() {

        ZEGOSDKManager.getInstance().expressService.addEventHandler(new IExpressEngineEventHandler() {
            @Override
            public void onRoomStateUpdate(String roomID, ZegoRoomState state, int errorCode, JSONObject extendedData) {
                super.onRoomStateUpdate(roomID, state, errorCode, extendedData);
                Log.e(TAG_Updatestream, "onRoomStateUpdate: :::::::hostList size:::" + new Gson().toJson(state) + new Gson().toJson(extendedData));

                switch (state) {
                    case DISCONNECTED:
                        // Login failed
                        Log.d("EngineEventHandler", "DISCONNECTED..." + errorCode);
                        break;
                    case CONNECTING:
                        // Successfully logged in
                        Log.d("EngineEventHandler", "CONNECTING...");
                        break;
                    case CONNECTED:
                        // Reconnecting to the room
                        Log.d("EngineEventHandler", "CONNECTED...");
                        break;
                    default:
                        break;
                }
            }


            @Override
            public void onRoomStreamUpdate(String roomID, ZegoUpdateType updateType, ArrayList<ZegoStream> streamList, JSONObject extendedData) {
                super.onRoomStreamUpdate(roomID, updateType, streamList, extendedData);
                Log.e(TAG_Updatestream, "EngineEventHandler onRoomStreamUpdate: :::::::hostList size:::" + new Gson().toJson(streamList) + new Gson().toJson(extendedData));
                Log.e(TAG_Updatestream, "EngineEventHandler onRoomStreamUpdate: :::::::hostList size:::" + new Gson().toJson(streamList) + new Gson().toJson(extendedData));
                PKService.PKBattleInfo pkInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                // Add the rendered view dynamically after playing the stream here
            }



            @Override
            public void onRemoteSoundLevelUpdate(HashMap<String, Float> soundLevels) {
                super.onRemoteSoundLevelUpdate(soundLevels);
                if (pkViewList == null || pkViewList.isEmpty()) return;

                for (Map.Entry<String, Float> entry : soundLevels.entrySet()) {
                    String streamId = entry.getKey();
                    Float soundLevel = entry.getValue();

                    for (int i = 0; i < pkViewList.size(); i++) {
                        StreamDetails user = pkViewList.get(i);
                        String roomID = user.getName() != null ? user.getName() : "";
                        String userID = user.getPublisherId() != null ? user.getPublisherId() : "";
                        String fullStreamID = roomID + "_" + userID + "_main_host";
                        if (streamId.equals(fullStreamID)) {
                            //  Log.e("Adeel", "onRemoteSoundLevelUpdate 1");
                            updateSpeechView(i, soundLevel);
                        }
                    }
                }
            }

            @Override
            public void onCapturedSoundLevelUpdate(float soundLevel) {
                super.onCapturedSoundLevelUpdate(soundLevel);
                //Log.e("Adeel", "Audio onCapturedSoundLevelUpdate: ::::::" + soundLevel);
                if (isHost && soundLevel > 0.5 && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                    updateSpeechView(0, soundLevel); // index 0 is self-host
                }/* else {
                    updateSpeechView(0, 0); // stop animation
                }*/
            }


            /*@Override
            public void onCapturedSoundLevelUpdate(float soundLevel) {
                super.onCapturedSoundLevelUpdate(soundLevel);
                Log.e("Adeel", "Audio onCapturedSoundLevelUpdate: ::::::" + soundLevel);
                if (isHost && soundLevel > 1.0 && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                    if (soundLevel > 1.0) {
                        binding.host1Speech.playAnimation();
                    }
                }
            }*/

            @Override
            public void onMixerSoundLevelUpdate(HashMap<Integer, Float> soundLevels) {
                super.onMixerSoundLevelUpdate(soundLevels);
                //Log.e("Adeel", "onMixerSoundLevelUpdate1" + new Gson().toJson(soundLevels));
                if (!isHost) {

                    if (pkViewList == null || pkViewList.isEmpty()) return;
                    //  Log.e("Adeel", "onMixerSoundLevelUpdate2" + new Gson().toJson(pkViewList));
                    // Log.e("Adeel", "onMixerSoundLevelUpdate3" + new Gson().toJson(soundLevels));


                    for (Map.Entry<Integer, Float> entry : soundLevels.entrySet()) {
                        String streamId = String.valueOf(entry.getKey());
                        Float soundLevel = entry.getValue();
                        //  Log.e("Adeel", "onMixerSoundLevelUpdate4 streamId" + streamId);
                        //  Log.e("Adeel", "onMixerSoundLevelUpdate5 soundLevel" + soundLevel);

                        for (int i = 0; i < pkViewList.size(); i++) {
                            StreamDetails user = pkViewList.get(i);
                            String roomID = user.getName() != null ? user.getName() : "";
                            String userID = user.getPublisherId() != null ? user.getPublisherId() : "";
                            String fullStreamID = roomID + "_" + userID + "_main_host";

                            if (streamId.equals(fullStreamID)) {
                                updateSpeechView(i, soundLevel);
                            }
                        }
                    }
                }

            }

            @Override
            public void onPublisherStateUpdate(String streamID, ZegoPublisherState state, int errorCode, JSONObject extendedData) {
                Log.e(TAG_Updatestream, "onPublisherStateUpdate: EngineEventHandler ");
                //Stream_hgmRLe5s9p9k_6823557aa256cf9ec631ca04_main_cohost:
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                    if (isHost) {
                        return;
                    }
                    super.onPublisherStateUpdate(streamID, state, errorCode, extendedData);
                    ZEGOSDKUser currentUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                    Log.d(TAG, "onStreamPublished() called with: streamID = [" + streamID + "], state = [" + state
                            + "], errorCode = [" + errorCode + "]");
                    if (state == ZegoPublisherState.PUBLISHING) {
                        if (ZEGOLiveStreamingManager.getInstance().isCoHost(currentUser.userID)) {
                            //feb1  mlsTxt.setText("End Multilive");

                            mlsTxt.setVisibility(GONE);
                            multiliveApiCalled = false;
                            binding.liveCohostView.addUser(currentUser, gemList);

                            if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                                bottomDialogForGift.dismiss();
                            }

                            if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                                giftDialogForMulti.dismiss();
                            }

                            if (cohostUniqueSet.add(currentUser)) {
                                cohostList.add(currentUser);
                            }
                            updateView(cohostList);
                        } else if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {

                            binding.mainHostVideoIcon.setLetter(currentUser.userName);

                            if (cohostUniqueSet.add(currentUser)) {
                                cohostList.add(currentUser);
                            }
                            updateView(cohostList);
                        }
                    } else if (state == ZegoPublisherState.NO_PUBLISH) {
                        if (streamID.endsWith("_host")) {

                            binding.mainHostVideoIcon.setLetter("");
                        } else {
                            binding.liveCohostView.removeUser(currentUser);

                            if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                                bottomDialogForGift.dismiss();
                            }

                            if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                                giftDialogForMulti.dismiss();
                            }

                            if (cohostUniqueSet.remove(currentUser)) {
                                cohostList.remove(currentUser);
                            }

                            updateView(cohostList);
                        }
                    }
                    checkBottomsButtons(liveID);
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            checkPk("onStreamPublished");
                        }
                    }, 400);
                }
            }

            @Override
            public void onCameraOpen(String userID, boolean open) {
                Log.e(TAG_Updatestream, "onCameraOpen: :::::userID:::");
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                    onPKUserCameraUpdate(userID, open);
                } else {
                    onRoomUserCameraOpen(userID, open);
                }
            }

            @Override
            public void onMicrophoneOpen(String userID, boolean open) {
                Log.e(TAG_Updatestream, "onMicrophoneOpen");
                if (!open) {
                    if (ZEGOLiveStreamingManager.getInstance().isPKUser(userID)) {
//                        binding.pkHostSpeechView2.setEndValue(0);
                        // binding.host2Speech.setProgress(0); // myself commented
                    } else if (ZEGOLiveStreamingManager.getInstance().isHost(userID)) {
//                        binding.pkHostSpeechView1.setEndValue(0);
                        //  binding.host1Speech.setProgress(0); //myself commented
                    }
                }
            }

            @Override
            public void onReceiveStreamAdd(List<ZEGOSDKUser> userList) {
                Log.e(TAG_Updatestream, "EngineEventHandler onReceiveStreamAdd() called with: userList = [" + userList + "]:::::::::" + new Gson().toJson(gemList));
                Log.e(TAG, "onReceiveStreamAdd: :::::hostlist size:::" + userList.size());
                Log.e(TAG, "onReceiveStreamAdd: :::::pkstreaminfo:::" + ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() + " test");
                Log.e(TAG, "onReceiveStreamAdd: :::::livetype:::" + getPKLiveType() + " test");

                List<ZEGOSDKUser> coHostUserList = new ArrayList<>();

                if (cohostUniqueSet.addAll(userList)) {
                    cohostList.addAll(userList);
                }

                for (ZEGOSDKUser zegosdkUser : userList) {
                    if (ZEGOLiveStreamingManager.getInstance().isHost(zegosdkUser.userID)) {
                        binding.mainHostVideoIcon.setLetter(zegosdkUser.userName);
                        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                            startPk.setVisibility(GONE);
                        }
                    }
                }
                binding.liveCohostView.addUser(userList, gemList);

                if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                    bottomDialogForGift.dismiss();
                }

                if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                    giftDialogForMulti.dismiss();
                }

                checkPk("onReceiveStreamAdd");
                updateView(userList);
                if (!isHost) {
                    deleteHandler.removeCallbacks(deleteRunnable);
                }

            }

            @Override
            public void onReceiveStreamRemove(List<ZEGOSDKUser> userList) {
                Log.e(TAG_Updatestream, " EngineEventHandler onReceiveStreamRemove: ::::::hostList size:::" + userList.size());

                if (cohostUniqueSet.removeAll(userList)) {
                    cohostList.removeAll(userList);
                }

                updateView(userList);
                List<ZEGOSDKUser> coHostUserList = new ArrayList<>();
                for (ZEGOSDKUser ZEGOSDKUser : userList) {
                    coHostUserList.add(ZEGOSDKUser);
                }
                binding.liveCohostView.removeUser(coHostUserList);

                if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                    bottomDialogForGift.dismiss();
                }

                if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                    giftDialogForMulti.dismiss();
                }

                if (isHost && cohostList.isEmpty()) {
                    updateStreamDynamic("onReceiveStreamRemove", GetSet.getUserId(), "single", "", "", "", null);
                }

                getStreamInfo(liveID, "onReceiveStreamRemove");

                for (ZEGOSDKUser user : userList) {
                    if (user.userID.equals(hostId)) {
                        showLiveEndDialog();
                        break;
                    }
                }
            }



            @Override
            public void onPublisherQualityUpdate(final String streamID, final ZegoPublishStreamQuality quality) {
                if (quality == null) return;

                // Read level (try field first, then getter)
                Integer level = null;
                try {
                    level = (Integer) ReflectUtil.getFieldOrNull(quality, "level");
                } catch (Exception ignored) { }
                if (level == null) {
                    try {
                        level = (Integer) ReflectUtil.callMethodOrNull(quality, "getLevel");
                    } catch (Exception ignored) { }
                }

                // Read packet loss rate (double)
                double uplinkPacketLoss = -1.0;
                try {
                    Double val = (Double) ReflectUtil.getFieldOrNull(quality, "packetLossRate");
                    if (val != null) uplinkPacketLoss = val;
                } catch (Exception ignored) { }
                if (uplinkPacketLoss < 0) {
                    try {
                        Double val = (Double) ReflectUtil.callMethodOrNull(quality, "getPacketLossRate");
                        if (val != null) uplinkPacketLoss = val;
                    } catch (Exception ignored) { }
                }

                // Read RTT (int)
                int uplinkRtt = -1;
                try {
                    Integer val = (Integer) ReflectUtil.getFieldOrNull(quality, "rtt");
                    if (val != null) uplinkRtt = val;
                } catch (Exception ignored) { }
                if (uplinkRtt < 0) {
                    try {
                        Integer val = (Integer) ReflectUtil.callMethodOrNull(quality, "getRtt");
                        if (val != null) uplinkRtt = val;
                    } catch (Exception ignored) { }
                }

                // Decide if network is bad (tweak thresholds as needed)
                final boolean isBad = (level != null && level >= 3)
                        || uplinkPacketLoss >= 10.0
                        || uplinkRtt >= 800;



                if(isAdded()) {
                    // Run UI/thread changes on main thread
                    requireActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (isBad) {
                                // optionally set an ultra-low video config
                                ZegoVideoConfig ultraLow = new ZegoVideoConfig(ZegoVideoConfigPreset.PRESET_360P);
                                ultraLow.fps = 10;
                                ultraLow.bitrate = 150; // kbps
                                ZegoExpressEngine.getEngine().setVideoConfig(ultraLow);
                            } else {
                                configureLowPowerVideo();
                            }
                        }
                    });
                }
            }



            @Override
            public void onRoomUserUpdate(String roomID, ZegoUpdateType updateType, ArrayList<ZegoUser> userList) {
                super.onRoomUserUpdate(roomID, updateType, userList);
                Log.e(TAG_Updatestream, "onRoomUserUpdate: EngineEventHandler " + roomID + "::::" + updateType + ":::" + new Gson().toJson(userList));
            }

            @Override
            public void onUserEnter(List<ZEGOSDKUser> userList) {}

            @Override
            public void onUserLeft(List<ZEGOSDKUser> userList) {
                if (!ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
                    PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                    try {
                        if (pkBattleInfo != null) {
                            for (ZEGOSDKUser zegosdkUser : userList) {
                                for (PKUser pkUser : pkBattleInfo.pkUserList) {
                                    if (pkUser.userID.contains(zegosdkUser.userID)) {
                                        streamersLeft();
                                    }
                                }
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {

                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
//                        updateOtherHostViewersSide();
                    }

                    for (ZEGOSDKUser user : userList) {
                        if (isHost && guestRequestedUsers.size() > 0) {
                            guestRequestedUsers.remove(user.userID);
                            break;
                        }
                    }
                    for (int i = 0; i < commentList.size(); i++) {
                        if (commentList.get(i).get("type").equals("handraise")
                                || commentList.get(i).get("type").equals("handraise_cancel")
                                || commentList.get(i).get("type").equals("handraise_accepted")) {
                            Map<String, String> checkMap = commentList.get(i);
                            for (ZEGOSDKUser user : userList) {
                                if (checkMap.get("user_id").equals(user.userID)) {
                                    commentList.remove(checkMap);
                                    commentsAdapter.notifyItemRemoved(i);

                                    break;
                                }

                            }
                        }
                    }

                }

                Log.e(TAG, "onUserLeft: :::::::::" + new Gson().toJson(userList));
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Log.e(TAG, "run: enter");
                        checkPk("onUserLeft");
                    }
                }, 1000);
            }

            @Override
            public void onRoomStateChanged(String roomID, ZegoRoomStateChangedReason reason, int errorCode, JSONObject extendedData) {

                if (isAdded() && getActivity() != null) {
                    Log.e(TAG_Updatestream, "onRoomStateChanged: EngineEventHandler");
                    if (reason == ZegoRoomStateChangedReason.RECONNECT_FAILED) {
                        if (zimReconnectDialog != null && zimReconnectDialog.isShowing()) {
                            zimReconnectDialog.dismiss();
                        }
                        Builder builder = new Builder(requireContext());
                        builder.setTitle("Live Disconnected!");
                        builder.setMessage("Reconnected ?");
                        builder.setPositiveButton(R.string.ok, new OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                ZEGOSDKUser currentUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                                ZEGOSDKManager.getInstance().expressService.removeRoomData();
                                ZEGOSDKManager.getInstance().expressService.removeUserData();
                                ZEGOSDKManager.getInstance().zimService.removeRoomData();
                                ZEGOSDKManager.getInstance().zimService.removeUserData();
                                ZEGOLiveStreamingManager.getInstance().removeUserData();
                                ZEGOLiveStreamingManager.getInstance().removeRoomData();

                                ZEGOSDKManager.getInstance().zimService.connectUser(currentUser.userID,
                                        currentUser.userName, errorInfo -> {
                                            Log.d(TAG_ZEGO, "connectUser");
                                            if (errorInfo.code == ZIMErrorCode.SUCCESS) {
                                                ZEGOSDKManager.getInstance().zimService.loginRoom(roomID,
                                                        new ZIMRoomEnteredCallback() {
                                                            @Override
                                                            public void onRoomEntered(ZIMRoomFullInfo roomInfo,
                                                                                      ZIMError errorInfo) {
                                                                ZEGOSDKManager.getInstance().expressService.loginRoom(roomID,
                                                                        new IZegoRoomLoginCallback() {
                                                                            @Override
                                                                            public void onRoomLoginResult(int errorCode1, JSONObject extendedData1) {

                                                                            }
                                                                        });
                                                            }
                                                        });
                                            }
                                        });
                            }
                        });
                        builder.setNegativeButton(R.string.cancel, new OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                requireActivity().getSupportFragmentManager().popBackStack();
                            }
                        });
                        builder.create().show();
                    }
                }
            }
        });


        ZEGOSDKManager.getInstance().zimService.addEventHandler(new IZIMEventHandler() {


            @Override
            public void onOutgoingUserRequestTimeout(String requestID) {
                Log.d(TAG_Updatestream, "onOutgoingUserRequestTimeout");
//                super.onOutgoingUserRequestTimeout(requestID);
                RoomRequest request = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(requestID);
                if (hostList_updated != null && !hostList_updated.isEmpty()) {
                    hostList_updated.remove(0);
                }
                Log.e(TAG_ZEGO, "hello worls onOutgoingUserRequestTimeout: " + new Gson().toJson(hostList_updated) + ":::" + requestID);
            }

            @Override
            public void onOutgoingUserRequestRejected(String requestID, String invitee, String extendedData) {
                super.onOutgoingUserRequestRejected(requestID, invitee, extendedData);
                Log.e(TAG_Updatestream, "ZEGO onOutgoingUserRequestRejected: ::::::::::::::" + requestID + ":::" + invitee + "::::" + extendedData);
            }

            @Override
            public void onOutgoingRoomRequestAccepted(String requestID, String extendedData) {
                Log.e(TAG_Updatestream, "onOutgoingRoomRequestAccepted");

                RoomRequestExtendedData data = RoomRequestExtendedData.parse(extendedData);
                if (data != null && data.roomRequestType == RoomRequestType.REQUEST_COHOST) {
                    ExpressService expressService = ZEGOSDKManager.getInstance().expressService;
                    ZEGOSDKUser currentUser = expressService.getCurrentUser();
                    if (ZEGOLiveStreamingManager.getInstance().isAudience(currentUser.userID)) {
                        ZEGOLiveStreamingManager.getInstance().startCoHost();
                    }
                }
                ExpressService expressService = ZEGOSDKManager.getInstance().expressService;
                ZEGOSDKUser currentUser = expressService.getCurrentUser();
                if (ZEGOLiveStreamingManager.getInstance().isAudience(currentUser.userID)) {
                    List<String> permissions = Arrays.asList(CAMERA, RECORD_AUDIO);
                    requestPermissionIfNeeded(permissions, new RequestCallback() {

                        @Override
                        public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                             @NonNull List<String> deniedList) {
                        }
                    });
                }
            }

            @Override
            public void onInComingRoomRequestReceived(String requestID, String extendedData) {
                Log.e(TAG_Updatestream, "ZEGO onInComingRoomRequestReceived: ::::::::::::");
            }

            @Override
            public void onInComingRoomRequestCancelled(String requestID, String extendedData) {
                Log.e(TAG_Updatestream, "ZEGO onInComingRoomRequestCancelled: ::::::::::::");
            }

            @Override
            public void onAcceptIncomingRoomRequest(int errorCode, String requestID, String extendedData) {
                Log.e(TAG_Updatestream, "ZEGO onAcceptIncomingRoomRequest: ::::::::::::");
            }

            @Override
            public void onRejectIncomingRoomRequest(int errorCode, String requestID, String extendedData) {
                Log.e(TAG_ZEGO, "ZEGO onRejectIncomingRoomRequest: ::::::::::::");
            }


            @Override
            public void onConnectionStateChanged(ZIM zim, ZIMConnectionState state, ZIMConnectionEvent event,
                                                 JSONObject extendedData) {
                //Aug9 crash issue
                if (!isAdded() || getActivity() == null) {
                    return;
                }
                Log.e(TAG_Updatestream, "onConnectionStateChanged: EngineEventHandler");
                zimstate = state;
                if (state == ZIMConnectionState.DISCONNECTED) {
                    Builder builder = new Builder(requireContext());
                    builder.setTitle("Live DisConnected");
                    builder.setMessage("Reconnected ?");
                    builder.setPositiveButton(R.string.ok, new OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ZEGOSDKUser currentUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                            String roomID = ZEGOSDKManager.getInstance().expressService.getCurrentRoomID();

                            if (currentUser == null || currentUser.userID == null || currentUser.userName == null || roomID == null) {
                                if (isAdded() && getActivity() != null) {
                                    Toast.makeText(requireContext(), "User not found. Try restarting.", Toast.LENGTH_SHORT).show();
                                }
                                return;
                            }

                            ZEGOSDKManager.getInstance().zimService.removeRoomData();
                            ZEGOSDKManager.getInstance().zimService.removeUserData();
                            ZEGOLiveStreamingManager.getInstance().removeUserData();
                            ZEGOLiveStreamingManager.getInstance().removeRoomData();

                            ZEGOSDKManager.getInstance().zimService.connectUser(
                                    currentUser.userID,
                                    currentUser.userName,
                                    new ZIMLoggedInCallback() {
                                        @Override
                                        public void onLoggedIn(ZIMError errorInfo) {
                                            ZEGOSDKManager.getInstance().zimService.loginRoom(
                                                    roomID,
                                                    new ZIMRoomEnteredCallback() {
                                                        @Override
                                                        public void onRoomEntered(ZIMRoomFullInfo roomInfo, ZIMError errorInfo) {
                                                            // Success or error handling if needed
                                                        }
                                                    });
                                        }
                                    });
                        }
                    });

                    builder.setNegativeButton(R.string.cancel, new OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            //Aug 9 for crash
                            if (isAdded() && getActivity() != null) {
                                dialog.dismiss();
                                requireActivity().getSupportFragmentManager().popBackStack();
                            }
                        }
                    });
                    zimReconnectDialog = builder.create();
                    //Aug 9 for crash
                    if (isAdded() && getActivity() != null && !requireActivity().isFinishing()) {
                        zimReconnectDialog.show();
                    }
                }
            }


        });


        ZEGOLiveStreamingManager.getInstance().addLiveStreamingListener(new ZEGOLiveStreamingManager.LiveStreamingListener() {

            @Override
            public void onPKMixStreamError(int errorCode, String data) {
                Log.e(TAG_Updatestream, "EngineEventHandler onPKMixStreamError: ::::::" + errorCode + "::::" + data);
            }

            @Override
            public void onPKStarted() {
                Log.e(TAG_Updatestream, "EngineEventHandler onPKStarted: ::::::");
                PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                Log.e(TAG_Updatestream, "EngineEventHandler onPKStarted: ::::::" + new Gson().toJson(pkBattleInfo));
                Log.e(TAG_Updatestream, "EngineEventHandler onPKStarted: ::::::" + getPKLiveType() + "test");

                if (pkBattleInfo.pkAcceptedUsersList.size() >= 2) {
                    binding.pkLayout.setVisibility(VISIBLE);
                } else {
                    binding.pkLayout.setVisibility(GONE);
                }
            }

            @Override
            public void onPKUserJoin(String userID, String extendedData) {
                Log.d(TAG_Updatestream, "EngineEventHandler onPKUserJoin  " + userID + "::::" + extendedData);
                Log.d(TAG_Updatestream, "EngineEventHandler currentuserid  " + GetSet.getUserId() + "::::" + extendedData);
                PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                pkBattleInfoGlobal = pkBattleInfo;
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastUserJoinTime > DEBOUNCE_INTERVAL) {
                    lastUserJoinTime = currentTime;
                    if (isHostAcceptedBattle(hostId, "onPKUserJoin1")) {
                        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                            settingViewsOnPKUserJoin(userID, extendedData, pkBattleInfo, "onPKUserJoin");
                        }
                    }
                }

               /* if(isHost) {
                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null &&
                            ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList()!= null &&
                            pkBattleInfo.getAcceptedPkUserList().size() == 4) {
                        streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
                        Log.e(TAG,"mainstreamname : " + mainStreamName +", liveid : " + liveID);
                        if(streamName.equals(liveID)) {
                            updateStream("onPKUserJoin",GetSet.getUserId(), TwoXTwo, otherUserID, otherLiveID, "", pkBattleInfo.pkUserList);
                        }
                    } else if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() !=null &&  pkBattleInfo !=null &&
                            pkBattleInfo.pkUserList != null && pkBattleInfo.pkUserList.size() > 2) {
                        updateStream("onPKUserJoin1",GetSet.getUserId(), TwoXTwo, otherUserID, otherLiveID, "", pkBattleInfo.pkUserList);
                    } else {
                        String type = OneXOne;
                        if(pkBattleInfo != null && pkBattleInfo.pkUserList != null && pkBattleInfo.pkUserList.size() > 2){
                            type = TwoXTwo;
                        }
                        if(pkBattleInfo != null && pkBattleInfo.pkUserList != null) {
                            updateStream("onPKUserJoin2", GetSet.getUserId(), type, otherUserID, otherLiveID, "", pkBattleInfo.pkUserList);
                        }

                    }

                    if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null &&
                            ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null) {
                        SharedPref.putString("pkInfo", new Gson().toJson(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList()));
                    }
                }*/

                if (isHost) {
                    PKService.PKBattleInfo pkInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                    if (pkInfo == null || pkInfo.pkUserList == null) return;

                    try{
                        String currentUserId = GetSet.getUserId();
                        String streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;

                        for (PKUser user : pkInfo.pkAcceptedUsersList) {
                            boolean isCurrentUser = currentUserId.equals(user.userID);
                            boolean isMatchUserCount = (pkInfo.pkAcceptedUsersList.size() == 2) ? userID.equals(user.userID) : true;
                            boolean isSameStream = streamName.equals(liveID);
                            Log.d(TAG_Updatestream, "EngineEventHandler pkuserlist  " + pkInfo.pkAcceptedUsersList.size() + "," + new Gson().toJson(pkInfo.pkAcceptedUsersList));
                            Log.d(TAG_Updatestream, "EngineEventHandler pkuserlist  " + pkInfo.pkUserList.size() + "," + new Gson().toJson(pkInfo.pkUserList));

                            if (isCurrentUser && isMatchUserCount && isSameStream && isHost) {
                                //String type = pkBattleInfo.pkUserList.size() > 2 ? TwoXTwo : OneXOne;
                                //String eventName = pkBattleInfo.pkUserList.size() > 2 ? "onPKUserJoin1" : "onPKUserJoin2";
                                String type = getPKLiveType();
                                String eventName = pkBattleInfo.pkAcceptedUsersList.size() > 2 ? "onPKUserJoin1" : "onPKUserJoin2";
                                updateStreamDynamic(eventName, GetSet.getUserId(), type, otherUserID, otherLiveID, "", pkBattleInfo.pkAcceptedUsersList);
                                break; // optional: break since condition matched
                            }
                        }

                        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null &&
                                ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null) {
                            SharedPref.putString("pkInfo", new Gson().toJson(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList()));
                        }

                    }catch (Exception e){
                        e.printStackTrace();
                    }

                }
            }

       /*     @Override
            public void onPKUserJoin(String userID, String extendedData) {
                Log.d(TAG_Updatestream, "EngineEventHandler onPKUserJoin  " + userID + "::::" + extendedData);
                Log.d(TAG_Updatestream, "EngineEventHandler currentuserid  " + GetSet.getUserId() + "::::" + extendedData);
                PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                pkBattleInfoGlobal = pkBattleInfo;

                long currentTime = System.currentTimeMillis();
                if (currentTime - lastUserJoinTime > DEBOUNCE_INTERVAL) {
                    lastUserJoinTime = currentTime;
                    if(isHostAcceptedBattle(hostId,"onPKUserJoin")) {
                        if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() !=null ) {
                            settingViewsOnPKUserJoin(userID, extendedData, pkBattleInfo, "onPKUserJoin");
                        }
                    }
                }

                if(isHost){
                    PKService.PKBattleInfo pkInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                    if (pkInfo == null || pkInfo.pkUserList == null) return;

                    String currentUserId = GetSet.getUserId();
                    String streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;

                    for (PKUser user : pkInfo.pkAcceptedUsersList) {
                        boolean isCurrentUser = currentUserId.equals(user.userID);
                        boolean isMatchUserCount = (pkInfo.pkAcceptedUsersList.size() == 2) ? userID.equals(user.userID) : true;
                        boolean isSameStream = streamName.equals(liveID);
                        Log.d(TAG_Updatestream, "EngineEventHandler pkuserlist  " + pkInfo.pkAcceptedUsersList.size() +"," + new Gson().toJson(pkInfo.pkAcceptedUsersList));
                        Log.d(TAG_Updatestream, "EngineEventHandler pkuserlist  " + pkInfo.pkUserList.size() +"," +new Gson().toJson(pkInfo.pkUserList));

                        if (isCurrentUser && isMatchUserCount && isSameStream && isHost) {
                            String type = getPKLiveType();
                            String eventName = pkBattleInfo.pkAcceptedUsersList.size() > 2 ? "onPKUserJoin1" : "onPKUserJoin2";
                            updateStreamDynamic(eventName, GetSet.getUserId(), type, otherUserID, otherLiveID, "", pkBattleInfo.pkAcceptedUsersList);
                            break; // optional: break since condition matched
                        }
                    }

                    if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null &&
                            ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null) {
                        SharedPref.putString("pkInfo", new Gson().toJson(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList()));
                    }
                }
            }*/

            // Helper method to check if the user list has changed
            private boolean isUserListChanged(List<PKUser> oldList, List<PKUser> newList) {
                // Check if the sizes are different
                if (oldList.size() != newList.size()) {
                    return true;
                }

                // Create sets for comparison
                Set<PKUser> oldSet = new HashSet<>(oldList);
                Set<PKUser> newSet = new HashSet<>(newList);

                // Check if the sets are equal
                return !oldSet.equals(newSet);
            }

            @Override
            public void onPKUserUpdate(PKService.PKBattleInfo pkBattleInfo) {
                Log.e(TAG_Updatestream, "EngineEventHandler onPKUserJoin as Viewer");
                Log.d(TAG_ZEGO, "PKBattleInfo onPKUserUpdate" + new Gson().toJson(pkBattleInfo));
                pkBattleInfoGlobal = pkBattleInfo;
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastUserUpdateTime > DEBOUNCE_INTERVAL) {
                    lastUserUpdateTime = currentTime;
                    if (isHostAcceptedBattle(hostId, "onPKUserUpdate") && pkBattleInfo != null) {
                        settingViewsOnPKUserJoin(null, null, pkBattleInfo, "onPKUserUpdate");
                    }
                }

            }

            @Override
            public void onOutgoingPKBattleTimeout(String userID, String extendedData) {
                Log.e(TAG_Updatestream, "onOutgoingPKBattleTimeout: EngineEventHandler");
                ZEGOLiveStreamingManager.LiveStreamingListener.super.onOutgoingPKBattleTimeout(userID, extendedData);

            }

            @Override
            public void onPKBattleRejected(String userId, String requestID) {
                ZEGOLiveStreamingManager.LiveStreamingListener.super.onPKBattleRejected(userId, requestID);
                Log.e(TAG_Updatestream, "EngineEventHandler ZEGO onPKBattleRejected: ::::::::::::::" + userId + ":::::" + requestID);

                Toast.makeText(requireContext(), getString(R.string.cohost_request_is_declined), Toast.LENGTH_SHORT).show();
                for (String str : hostList_updated) {
                    if (str.equalsIgnoreCase(userId)) {
                        hostList_updated.remove(userId);
                        break;
                    }
                }

                if (counter != null) {
                    startCountDown(0, 0, 0, "", "", 0, "");
                }
            }

            private long lastPKRequestTime = 0;
            private static final long DEBOUNCE_INTERVAL_MS = 500; // Adjust as needed

            @Override
            public void onPKBattleReceived(String requestID, ZIMCallInvitationReceivedInfo info) {
                Log.e(TAG_Updatestream, "EngineEventHandler ZEGO onPKBattleReceived: ::::::::::::::" + requestID + ":::::" + requestID);
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastPKRequestTime < DEBOUNCE_INTERVAL_MS) {
                    Log.d(TAG_ZEGO, "Duplicate request received within debounce interval, ignoring: " + requestID);
                    return;
                }
                lastPKRequestTime = currentTime;
                if (startPKDialog != null && startPKDialog.isVisible()) {
                    return;
                }
                if (roomRequestDialog != null && roomRequestDialog.isShowing()) {
                    roomRequestDialog.dismiss();
                }

                if (bottomDialogForHost != null && bottomDialogForHost.isShowing()) {
                    bottomDialogForHost.dismiss();
                }

                PKExtendedData pkExtendedData = PKExtendedData.parse(info.extendedData);
                // mainStreamName = pkExtendedData.roomID;
                Log.d(TAG_Updatestream, "MAIN STREAM NAME : " + mainStreamName + "initial");

                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null &&
                        ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() < 4) {
                    mainStreamName = pkExtendedData.roomID;
                    Log.d(TAG_Updatestream, "EXTENDED DATA  : " + new Gson().toJson(pkExtendedData));
                    Log.d(TAG_Updatestream, "MAIN STREAM NAME : " + mainStreamName);
                    getStreamDetails(pkExtendedData.roomID, "pkRequest", requestID, info.inviter, pkExtendedData.userName, "");
                } else {
                    Toast.makeText(context, "Room is full!", Toast.LENGTH_SHORT).show();
                    ZEGOLiveStreamingManager.getInstance().rejectPKBattle(requestID);
                }
            }


            @Override
            public void onPKBattleCancelled(String requestID, ZIMCallInvitationCancelledInfo info) {
                try {
                    Log.e(TAG_Updatestream, "EngineEventHandler ZEGO onPKBattleCancelled: ::::::::::::::" + userId + ":::::" + requestID);

               /* PKService.PKRequest sendPKStartRequest = ZEGOLiveStreamingManager.getInstance().getSendPKStartRequest();
                if (sendPKStartRequest.requestID.equalsIgnoreCase(requestID)) {
                    ZEGOLiveStreamingManager.getInstance().cancelPKBattleStartRequest(sendPKStartRequest.requestID, sendPKStartRequest.targetUserID);
                }*/
                    PKExtendedData pkExtendedData = PKExtendedData.parse(info.extendedData);
                    Toast.makeText(requireContext(), getString(R.string.cohost_request_is_declined), Toast.LENGTH_SHORT).show();
                    for (String str : hostList_updated) {
                        if (str.equalsIgnoreCase(pkExtendedData.userID)) {
                            hostList_updated.remove(pkExtendedData.userID);
                            break;
                        }
                    }

                    if (counter != null) {
                        startCountDown(0, 0, 0, "", "", 0, "");
                    }
                    dismissReceivePKDialog();
                } catch (NullPointerException e) {
                    Log.e(TAG, "Nullpointer exception : " + e.getMessage());
                }

            }

            public void dismissReceivePKDialog() {
                if (startPKDialog != null && startPKDialog.isVisible()) {
                    startPKDialog.dismiss();
                }
            }

            @Override
            public void onPKBattleAccepted(String userID, String extendedData) {
                Log.e(TAG_Updatestream, " EngineEventHandler ZEGO onPKBattleAccepted: ::::::::::::::" + userID + ":::::" + extendedData);
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null &&
                        ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() == 4 && startPKDialog != null && startPKDialog.isVisible()) {
                    Toast.makeText(context, "Room is full!", Toast.LENGTH_SHORT).show();
                    dismissReceivePKDialog();
                } else {
                    if (isHost) {
                        PKService.PKBattleInfo pkInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
                        if (pkInfo == null) return;

                        String streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
                        Log.e(TAG_Updatestream, "mainstreamname : " + mainStreamName + ", liveid : " + liveID);

                    }
                }
            }

            @Override
            public void onPKUserQuit(String userID, String extendedData) {

                if (userID != null) {
                    Log.e(TAG_Updatestream, "EngineEventHandler ZEGO onPKUserQuit: ::::::::::::::" + ":::::");
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastUserQuite > DEBOUNCE_INTERVAL) {
                        lastUserQuite = currentTime;
                        userQuite = userID;
                        onPkUserQuiteSuccess(userID);
                    }
                }
            }

            @Override
            public void onPKEnded() {
                Log.e(TAG_Updatestream, "EngineEventHandler ZEGO onPKEnded: ::::::::::::::" + ":::::");
                binding.pkLayout.setVisibility(GONE);
                binding.host1Speech.setVisibility(GONE);
                binding.host2Speech.setVisibility(GONE);
                binding.host3Speech.setVisibility(GONE);
                binding.host4Speech.setVisibility(GONE);
                binding.pkHostSpeechView1.setVisibility(GONE);
                binding.pkHostSpeechView2.setVisibility(GONE);
                binding.pkHostSpeechView3.setVisibility(GONE);
                binding.pkHostSpeechView4.setVisibility(GONE);
                SharedPref.putString("pkInfo", "");
//                hourlyRankDummy.setVisibility(GONE);
                //may22
                mainStreamName = liveID;
                callQuitePKUserNew();

                if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                    bottomDialogForGift.dismiss();
                }

                if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                    giftDialogForMulti.dismiss();
                }

                onRoomPKEnded();
                pk_gift = "0";
                pk_id = "";
                pkCameraSetup = false;
                binding.liveCohostView.updateList();
                if (isHost) {
                    startPk.setVisibility(GONE);
                    if (isEnablePk) {
                        hostButton.setVisibility(GONE);
                    } else {
                        // hostButton.setVisibility(VISIBLE);
                        if (mode.equals("private")) {
                            hostButton.setVisibility(GONE);
                        } else {
                            hostButton.setVisibility(VISIBLE);
                        }
                    }
                }
                binding.textureHeartLay.setVisibility(VISIBLE);
                texturePk1.setVisibility(GONE);
                pkProfileLay1.setVisibility(GONE);
                pkProfileLay2.setVisibility(GONE);
                pkProfileLay4.setVisibility(GONE);
                pkProfileLay3.setVisibility(GONE);
                handlerWin.removeCallbacks(null);
                handlerDraw.removeCallbacks(null);
                pkWinner1.setVisibility(GONE);
                pkWinner2.setVisibility(GONE);
                BattleLay.setVisibility(GONE);
                binding.txtTimerType.setVisibility(GONE);
                binding.txtRemainingTime.setVisibility(GONE);
                binding.linearTimerLayout.setVisibility(GONE);
            }


            @Override
            public void onPKUserConnecting(String userID, long duration) {

                //todo commanded on 17 march
                // Log.e(TAG_Updatestream, "EngineEventHandler onPKUserConnecting: ::::::::" + userID + ":::" + getPkHostName(userID) + ":::" + duration);
               /* boolean timeout = duration > 25000;
                if (timeout) {
                    if (!Objects.equals(hostId, userID)) {
                        ZEGOLiveStreamingManager.getInstance().removeUserFromPKBattle(userID);
                    } else {
                        ZEGOLiveStreamingManager.getInstance().quitPKBattle();
                    }
                     if (BattleID != null && !BattleID.isEmpty()) {
                            if (isBattleStarted) {
                                startCountDown(0, 0, 0, "onPk", "onPKUserConnecting", 0, "");
                                isBattleStarted = false;
                            } else {

                            }
                        }

                    if(isHost) {
                        unSubscribeStreamGuest();
                    }
                }*/
//                if(isHostAcceptedBattle(hostId,"onPKUserConnecting")){
                   /* if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
                        if (userID.equals(binding.pkOtherVideo.getUserID())) {
                            onUserConnectViewUpdate(userID, binding.pkOtherVideoTips, binding.pkOtherVideoMute, binding.pkOtherVideo, timeout);
                        }
                        if (userID.equals(binding.pkOtherThirdVideo.getUserID())) {
                            onUserConnectViewUpdate(userID, binding.pkOtherThreeVideoTips, binding.pkOtherThreeVideoMute, binding.pkOtherThirdVideo, timeout);
                        }
                        if (userID.equals(binding.pkOtherFourthVideo.getUserID())) {
                            onUserConnectViewUpdate(userID, binding.pkOtherFourthVideoTips, binding.pkOtherFourthVideoMute, binding.pkOtherFourthVideo, timeout);
                        }
                    } else {
                        if (ZEGOLiveStreamingManager.getInstance().isHost(userID)) {
                            if (timeout) {
                                if (binding.audienceMixSelfTips.getVisibility() != View.VISIBLE) {
                                    binding.audienceMixSelfTips.setVisibility(View.VISIBLE);
                                }
                            } else {
                                if (binding.audienceMixSelfTips.getVisibility() != View.GONE) {
                                    binding.audienceMixSelfTips.setVisibility(View.GONE);
                                }
                            }
                        } else if (ZEGOLiveStreamingManager.getInstance().isPKUser(userID)) {
                            if (timeout) {
                                if (binding.audienceMixOtherTips.getVisibility() != View.VISIBLE) {
                                    binding.audienceMixOtherTips.setVisibility(View.VISIBLE);
                                }
                            } else {
                                if (binding.audienceMixOtherTips.getVisibility() != View.GONE) {
                                    binding.audienceMixOtherTips.setVisibility(View.GONE);
                                }
                            }
                        }
                    }*/
//                }
            }


            @Override
            public void onPKUserCameraOpen(String userID, boolean open) {
                Log.e(TAG_Updatestream, "EngineEventHandler ZEGO onPKUserCameraOpen: ::::::::::::::" + userID + ":::::" + open);
                openSpeechViewAndCamera(userID, open);
            }

            @Override
            public void onPKUserMicrophoneOpen(String userID, boolean open) {

                //  change By Prakash M
//                Log.e(TAG_Updatestream, "EngineEventHandler ZEGO onPKUserMicrophoneOpen: ::::::::::::::" + userID + ":::::" + open);
//                PKService.PKBattleInfo pkBattelInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
//                if (pkBattelInfo.pkUserList != null) {
//                    if (!open) {
//                        if (ZEGOLiveStreamingManager.getInstance().isPKUser(userID)) {
////                            binding.pkHostSpeechView2.setEndValue(0);
//                            // binding.host2Speech.setProgress(0); //myself commented
//                        } else if (ZEGOLiveStreamingManager.getInstance().isHost(userID)) {
////                            binding.pkHostSpeechView1.setEndValue(0);
//                            // binding.host1Speech.setProgress(0); //myself commented
//                        }
//                    }
//                }

            }
        });
    }



    //10000
    private void updateSpeechView(int index, float soundLevel) {
        LottieAnimationView speechView = null;
        MaterialCardView cardView = null;

        switch (index) {
            case 0:
                speechView = binding.host1Speech;
                cardView = binding.pkSelfVideoLayout;
                break;
            case 1:
                speechView = binding.host2Speech;
                cardView = binding.pkOtherVideoLayout;
                break;
            case 2:
                speechView = binding.host3Speech;
                cardView = binding.pkOtherThirdVideoLayout;
                break;
            case 3:
                speechView = binding.host4Speech;
                cardView = binding.pkOtherFourthVideoLayout;
                break;
        }

        //Aug9 for crash
        if (isAdded()) {
            if (speechView != null && cardView != null) {
                if (soundLevel > 0.5) {
                    if (!speechView.isAnimating()) {
                        speechView.playAnimation();
                        cardView.setStrokeWidth(4); // or use getResources().getDimension(R.dimen.card_border_width)
                        cardView.setStrokeColor(ContextCompat.getColor(requireContext(), R.color.colorRed));
                    }
                } else {
                    cardView.setStrokeWidth(0);
                }
            }
        }

    }

    private void updateHostSpeechView(String userID, String targetUserID, float value, SpeechWaveView pkHostSpeechView, LottieAnimationView hostSpeechAnimation) {
        if (Objects.equals(userID, targetUserID)) {
//            pkHostSpeechView.setEndValue(value);
            if (value > 1.0) {
                hostSpeechAnimation.playAnimation();
            } else {
                // hostSpeechAnimation.setProgress(0);
            }
        }
    }

    String userQuite = "";

    private void callQuitePKUser() {
        // String streamName = mainStreamName.isEmpty() ? liveID : mainStreamName;
        String streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
        QuitePKUserRequest request = new QuitePKUserRequest(streamName, liveID);

        Log.d(TAG_ZEGO, "Request Quite User : " + new Gson().toJson(request));
        Call<QuitePKUserResponse> call = apiInterface.quiteUserFromPK(request);
        call.enqueue(new Callback<QuitePKUserResponse>() {
            @Override
            public void onResponse(Call<QuitePKUserResponse> call, Response<QuitePKUserResponse> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        QuitePKUserResponse quitePKUserResponse = response.body();
                        Log.d(TAG_ZEGO, "QuiteUserFromPK Response : " + new Gson().toJson(quitePKUserResponse));

                    }
                }
            }

            @Override
            public void onFailure(Call<QuitePKUserResponse> call, Throwable t) {
                Log.d(TAG_ZEGO, "QuiteUserFromPK Response Fail  : " + t.getMessage());

            }
        });
    }

    private void callQuitePKUserNew() {
        // String streamName = mainStreamName.isEmpty() ? liveID : mainStreamName;
        String streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
        QuitePKUserRequest request = new QuitePKUserRequest(streamName, liveID);
        if (isHost /*&&  streamName.equals(liveID)*/) {
            Log.d(TAG_Updatestream, "Request Quite User new api: " + new Gson().toJson(request));
            Call<QuitePKUserResponse> call = apiInterface.streamLeft(request);
            call.enqueue(new Callback<QuitePKUserResponse>() {
                @Override
                public void onResponse(Call<QuitePKUserResponse> call, Response<QuitePKUserResponse> response) {
                    if (response.isSuccessful()) {
                        if (response.body() != null) {
                            QuitePKUserResponse quitePKUserResponse = response.body();
                            Log.d(TAG_Updatestream, "QuiteUserFromPK Response : " + new Gson().toJson(quitePKUserResponse));
                        }
                    }
                }

                @Override
                public void onFailure(Call<QuitePKUserResponse> call, Throwable t) {
                    Log.d(TAG_ZEGO, "QuiteUserFromPK Response Fail  : " + t.getMessage());

                }
            });
        }

    }

    private String getQuiteUserStreamName(String quiteUserID) {
        for (StreamDetails details : pkViewList) {
            if (details.publisherId.equals(quiteUserID))
                return details.name;
        }
        return "";
    }

    private void onPkUserQuiteSuccess(String quiteUserID) {
        Log.d(TAG_Updatestream, "onPkUserQuiteSuccess");
        pk_gift = "0";
        pk_id = "";
        pkCameraSetup = false;
        binding.liveCohostView.updateList();

        PKService.PKBattleInfo pkbinfor = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();

        if (pkbinfor != null && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null) {
            if (quiteUserID.equals(hostId) && (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 2
                    ||
                    ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() < 4)) {
                // mainStreamName = liveID; - new changes
            }
        }

        if (isHost) {

            if (pkbinfor != null && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null &&
                    ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() == 2) {
                startPk.setVisibility(VISIBLE);
                // startPk.setEnabled(true);
            } else {
                startPk.setVisibility(GONE);
            }

            if (isEnablePk) {
                hostButton.setVisibility(GONE);
            } else {
                // hostButton.setVisibility(VISIBLE);
                if (mode.equals("private")) {
                    hostButton.setVisibility(GONE);
                } else {
                    hostButton.setVisibility(VISIBLE);
                }
            }
        }
        handlerWin.removeCallbacks(null);
        handlerDraw.removeCallbacks(null);
        pkWinner1.setVisibility(GONE);
        pkWinner2.setVisibility(GONE);
        BattleLay.setVisibility(GONE);
        binding.txtTimerType.setVisibility(GONE);
        binding.txtRemainingTime.setVisibility(GONE);
        binding.linearTimerLayout.setVisibility(GONE);

        if (pkbinfor != null && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null &&
                ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 2) {
            Log.e(TAG, "viewissue settingViewsOnPKUserJoin: :::::::4");
            pk_other_viewer_layout1on1.setVisibility(GONE);
            pk_self_viewer_layout1on1.setVisibility(GONE);
            pk_other_viewer_layout.setVisibility(VISIBLE);
            pk_self_viewer_layout.setVisibility(VISIBLE);
        } else {
            Log.e(TAG, "viewissue settingViewsOnPKUserJoin: :::::::5");
            pk_other_viewer_layout1on1.setVisibility(VISIBLE);
            pk_self_viewer_layout1on1.setVisibility(VISIBLE);
            pk_other_viewer_layout.setVisibility(GONE);
            pk_self_viewer_layout.setVisibility(GONE);
        }

        //Update Stream after quiting USER
        PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
        if (pkBattleInfo != null && pkBattleInfo.getAcceptedPkUserList() != null) {
            Log.d(TAG_ZEGO, "Accepted PK User List : " + pkBattleInfo.getAcceptedPkUserList().size());
            for (PKUser pkUser : pkBattleInfo.getAcceptedPkUserList()) {
                if (pkUser.userID.equals(quiteUserID)) {
                    pkBattleInfo.getAcceptedPkUserList().remove(pkUser);
                    break;
                }
            }

            if (pkBattleInfo.getAcceptedPkUserList().size() == 2) {
                for (PKUser pkUser : pkBattleInfo.getAcceptedPkUserList()) {
                    if (!pkUser.userID.equals(GetSet.getUserId())) {
                        otherLiveID = pkUser.roomID;
                        otherUserName = pkUser.userName;
                        otherUserID = pkUser.userID;
                        break;
                    }
                }
            }
        }

        //new changes
      /*  Log.e(TAG,"shankari PKUSERQUITE : " +  getPKLiveType()) ;
        if(isHost && pkBattleInfo != null && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null
                &&(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size()>1)) {
            updateStream("onPkUserQuiteSuccess",GetSet.getUserId(), getPKLiveType(), otherUserID, otherLiveID, "", pkBattleInfo.pkAcceptedUsersList);
        }*/

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                getStreamInfo(liveID, "onPKStarted");
                pkCameraSetup = true;
            }
        }, 500);

        try {
            if (pkBattleInfo != null) {
                switch (pkBattleInfo.pkAcceptedUsersList.size()) {
                    case 0:
                    case 1: {
                        binding.pkOtherVideo.stopPlayRemoteAudioVideo();
                        binding.pkSelfVideo.stopPlayRemoteAudioVideo();
                        binding.pkOtherThirdVideo.stopPlayRemoteAudioVideo();
                        binding.pkOtherFourthVideo.stopPlayRemoteAudioVideo();
                    }
                    case 2: {
                        Log.e(TAG, "run: :::::::::2 gone");
                        binding.pkOtherFourthVideoLayout.setVisibility(GONE);
                        binding.pkOtherThirdVideoLayout.setVisibility(GONE);
                        binding.pkOtherThirdVideo.stopPlayRemoteAudioVideo();
                        binding.pkOtherFourthVideo.stopPlayRemoteAudioVideo();
                    }
                    case 3: {
                        binding.pkOtherFourthVideoLayout.setVisibility(GONE);
                        binding.pkOtherFourthVideo.stopPlayRemoteAudioVideo();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void onUserConnectViewUpdate(String userID, TextView pkOtherVideoTips, Button pkOtherVideoMute, ZEGOVideoView pkOtherVideo, boolean timeout) {
        if (timeout) {
//            pkOtherVideoTips.setVisibility(View.VISIBLE);
//            pkOtherVideoMute.setVisibility(View.GONE);
//            pkOtherVideo.mutePlayAudio(true);
//            boolean pkUserMuted = ZEGOLiveStreamingManager.getInstance().isPKUserMuted(userID);
//            if (!pkUserMuted) {
//                ZEGOLiveStreamingManager.getInstance().mutePKUser(Collections.singletonList(userID), true, new IZegoMixerStartCallback() {
//                    @Override
//                    public void onMixerStartResult(int errorCode, JSONObject extendedData) {
//                        if (errorCode == 0) {
//                            pkOtherVideoMute.setText("Unmute user");
//                        }
//                    }
//                });
//            }
        } else {
//            pkOtherVideoTips.setVisibility(View.GONE);
//            pkOtherVideoMute.setVisibility(View.GONE);
//            pkOtherVideo.mutePlayAudio(false);
//            boolean pkUserMuted = ZEGOLiveStreamingManager.getInstance().isPKUserMuted(userID);
//            if (pkUserMuted) {
//                ZEGOLiveStreamingManager.getInstance().mutePKUser(Collections.singletonList(userID), false, new IZegoMixerStartCallback() {
//                    @Override
//                    public void onMixerStartResult(int errorCode, JSONObject extendedData) {
//                        if (errorCode == 0) {
//                            pkOtherVideoMute.setText("Mute user");
//                        }
//                    }
//                });
//            }
        }
    }


    private void updateView(List<ZEGOSDKUser> userList) {
        Log.e(TAG_ZEGO, "updateView: ::::::::" + cohostList.size());
        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
            if (cohostList != null && (isHost ? (cohostList.size() + 1) : cohostList.size()) <= 1) {
                binding.topView.setVisibility(GONE);
                binding.bottomView.setVisibility(GONE);
            } else {
                binding.topView.setVisibility(VISIBLE);
                binding.bottomView.setVisibility(VISIBLE);
            }

        } else {
            binding.topView.setVisibility(VISIBLE);
            binding.bottomView.setVisibility(VISIBLE);
        }
    }

    private void updateStreamDynamic(String from, String user_id, String type, String opp_hostId, String opp_Stream, String battleID, ArrayList<PKUser> pkUserList) {

        //multiliveApiCalled = true;
        String listOppHost = null;
        if (pkUserList != null) {
            listOppHost = createPKTeamListForUpdateStream(pkUserList);
            Log.d("ConvertedListOfPkUsers", "asdasdad" + listOppHost);
        }
        String userType = "";
        String streamName = "";
       /* if (is2on2PK()) {
            userType = isHost ? "host" : "viewer";
            streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
        }*/

        if (!type.equals("single") && !type.equals("multiple")) {
            userType = isHost ? "host" : "viewer";
            streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
            Log.e(TAG_Updatestream, "mytype is : " + type);
            Log.e(TAG_Updatestream, "liveID is : " + liveID);
        }

        Log.e(TAG_Updatestream, "updateStream: params:::from:" + from + "\nuserid:" + user_id + "\ntype:" + type + "\nstream_id:" + liveID
                + "\nopp_host_streamId:" + opp_Stream + "\nopp_host_id:" + opp_hostId + "\nbattle_id:" + battleID +
                "\npk_id:" + pk_id + "\nlist_opp_host:" + listOppHost + "\nmain_stream_name:" + streamName + "\nuser_type:" + userType + "\nuser_name:" + com.cashgate.chobi.model.GetSet.getName());

        Call<CommonResponse> call = apiInterface.updateStreamDynamic(user_id,
                type,
                liveID,
                opp_Stream,
                opp_hostId,
                /* BattleID,*/battleID,
                pk_id,
                listOppHost,
                streamName,
                userType,
                com.cashgate.chobi.model.GetSet.getName()
        );
        call.enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                Log.e(TAG_Updatestream, "updatestreamresponse : " + new Gson().toJson(response.body()));
                if (type.equals("single")) {
                    getStreamInfo(liveID, "updatetstream");
                }
            }

            @Override
            public void onFailure(Call<CommonResponse> call, Throwable t) {

            }
        });

    }

    private void updateStream(String from, String user_id, String type, String opp_hostId, String opp_Stream, String battleID, ArrayList<PKUser> pkUserList) {

        String listOppHost = null;
        if (pkUserList != null) {
            listOppHost = createPKTeamListForUpdateStream(pkUserList);
            Log.d("ConvertedListOfPkUsers", "asdasdad" + listOppHost);
        }
        String userType = "";
        String streamName = "";
       /* if (is2on2PK()) {
            userType = isHost ? "host" : "viewer";
           *//* streamName = mainStreamName.isEmpty() ? liveID : mainStreamName;*//*
            streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
        }*/

        if (!type.equals("single") && !type.equals("multiple")) {
            userType = isHost ? "host" : "viewer";
            /* streamName = mainStreamName.isEmpty() ? liveID : mainStreamName;*/
            streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;
            Log.e(TAG_Updatestream, "mytype is : " + type);
            Log.e(TAG_Updatestream, "liveID is : " + liveID);
        }

        Log.e(TAG_Updatestream, "updateStream: params:::from:" + from + "\nuserid:" + user_id + "\ntype:" + type + "\nstream_id:" + liveID
                + "\nopp_host_streamId:" + opp_Stream + "\nopp_host_id:" + opp_hostId + "\nbattle_id:" + battleID +
                "\npk_id:" + pk_id + "\nlist_opp_host:" + listOppHost + "\nmain_stream_name:" + streamName + "\nuser_type:" + userType + "\nuser_name:" + com.cashgate.chobi.model.GetSet.getName());

        Call<CommonResponse> call = apiInterface.updateStream(user_id,
                type,
                liveID,
                opp_Stream,
                opp_hostId,
                BattleID,
                pk_id,
                listOppHost,
                streamName,
                userType,
                com.cashgate.chobi.model.GetSet.getName()
        );
        call.enqueue(new Callback<CommonResponse>() {
            @Override
            public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                Log.e(TAG_Updatestream, "updatestreamresponse : " + new Gson().toJson(response.body()));
                if (type.equals("single")) {
                    getStreamInfo(liveID, "updatetstream");
                }
            }

            @Override
            public void onFailure(Call<CommonResponse> call, Throwable t) {

            }
        });

    }

    private void onRoomUserCameraOpen(String userID, boolean open) {
        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
            binding.liveCohostView.updateCamera(userID, open);
            if (ZEGOLiveStreamingManager.getInstance().isHost(userID)) {

            } else {
                binding.liveCohostView.updateList();
            }
        } else {
            if (ZEGOLiveStreamingManager.getInstance().isHost(userID)) {
                onHostCameraUpdate(open);
            }
        }
    }


    //Change By Prakash
    private void settingViewsOnPKUserJoin(String userID, String extendedData, PKService.PKBattleInfo pkBattleInfo, String from) {
        Log.e("AnuPrakash", "settingViewsOnPKUserJoin: :::::::::" + from);

        if (isHost) {
            ZEGOSDKUser currentUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
            ZEGOLiveStreamingManager.getInstance().setHostUser(currentUser);
        }

        checkBottomsButtons(liveID);

        try {
            Log.d(TAG_ZEGO, "OnPKUserJoin PKBattleInfo: " + new Gson().toJson(pkBattleInfo));
        } catch (ConcurrentModificationException e) {
            Log.d(TAG_ZEGO, "OnPKUserJoin PKBattleInfo: (serialization skipped - concurrent modification)");
        }

        // Clear UI and internal state
        tempViewList.clear();
        tempGiftList.clear();
        roomRequestList.clear();
        guestRequestedUsers.clear();
        hostList_updated.clear();
        gemList.clear();
        total_like_count = 0;
        commentsAdapter.notifyDataSetChanged();
        touchX = 0;
        touchY = 0;

        if (counter != null) {
            counter.cancel();
            binding.txtRemainingTime.setVisibility(GONE);
            binding.linearTimerLayout.setVisibility(GONE);
        }

        pk_id = "";
        guestButton.setVisibility(GONE);
        binding.textureHeartLay.setVisibility(GONE);
        texturePk1.setVisibility(VISIBLE);
        updateView(cohostList);
        clearCoHostViews();
        List<PKUser> acceptedList = (pkBattleInfo != null) ? pkBattleInfo.getAcceptedPkUserList() : null;
        int acceptedSize = (acceptedList != null) ? acceptedList.size() : 0;

        if (acceptedSize == 4) {
            hostButton.setVisibility(GONE);
        }

        if (acceptedSize >= 2) {
            binding.pkVideoLayout.setVisibility(VISIBLE);
        }

        if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost() && acceptedSize >= 1) {
           /* setPkHostStreamAndView(acceptedList.get(0));
            if (acceptedSize > 1) setPk2ndStreamAndView(acceptedList.get(1), null);
            if (acceptedSize > 2) setPk3rdStreamAndView(acceptedList.get(2), null);
            if (acceptedSize > 3) setPk4thStreamAndView(acceptedList.get(3), null);*/
            getStreamInfo(liveID,"settingViewsOnPKUserJoin1");
        }
        else {
            ZEGOSDKUser hostUser = ZEGOLiveStreamingManager.getInstance().getHostUser();
            if (roomRequestDialog != null && roomRequestDialog.isShowing()) {
                roomRequestDialog.dismiss();
            }

            binding.pkOtherVideoLayout.setVisibility(VISIBLE);
            binding.pkSelfVideoLayout.setVisibility(VISIBLE);
            binding.audienceMixSelfIcon.setLetter(hostUser.userName);

           /* if (acceptedSize > 1) {
                binding.audienceMixOtherIcon.setLetter(acceptedList.get(1).userName);
                binding.audienceMixVideo.setStreamID(acceptedList.get(1).getPKUserStream());
            }*/

            mlsTxt.setVisibility(GONE);
            handView.setVisibility(GONE);

            // Show all speech icons
            binding.host1Speech.setVisibility(VISIBLE);
            binding.host2Speech.setVisibility(VISIBLE);
            binding.host3Speech.setVisibility(VISIBLE);
            binding.host4Speech.setVisibility(VISIBLE);

            pk_viewer_heart1.setVisibility(VISIBLE);
            pk_viewer_heart2.setVisibility(VISIBLE);
            pk_viewer_heart3.setVisibility(VISIBLE);
            pk_viewer_heart4.setVisibility(VISIBLE);

            if (acceptedSize == 2) {
                setPkHostStreamAndView(acceptedList.get(0));
                setPk2ndStreamAndView(acceptedList.get(1), null);
                binding.pkOtherThirdVideoLayout.setVisibility(GONE);
                binding.pkOtherFourthVideoLayout.setVisibility(GONE);
            } else if (acceptedSize == 3) {
                setPkHostStreamAndView(acceptedList.get(0));
                setPk2ndStreamAndView(acceptedList.get(1), null);
                setPk3rdStreamAndView(acceptedList.get(2), null);
                binding.pkOtherFourthVideoLayout.setVisibility(GONE);
            } else if (acceptedSize == 4) {
                setPkHostStreamAndView(acceptedList.get(0));
                setPk2ndStreamAndView(acceptedList.get(1), null);
                setPk3rdStreamAndView(acceptedList.get(2), null);
                setPk4thStreamAndView(acceptedList.get(3), null);
            }
            // getStreamInfo(liveID,"settingViewsOnPKUserJoin2");
        }

        BattleLay.setVisibility(GONE);
        roomRequestLay.setVisibility(GONE);

        if (isHost) {
            requestPkButton.setVisibility(GONE);
            if (acceptedSize == 2 || acceptedSize == 4) {
                startPk.setVisibility(VISIBLE);
            } else {
                startPk.setVisibility(GONE);
            }

            subscribeStream("pk", "onRoomPkstarted");
        }

        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null &&
                ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null &&
                ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() > 2) {

            Log.e(TAG, "viewissue settingViewsOnPKUserJoin: :::::::1");
            pk_other_viewer_layout1on1.setVisibility(GONE);
            pk_self_viewer_layout1on1.setVisibility(GONE);
            pk_other_viewer_layout.setVisibility(VISIBLE);
            pk_self_viewer_layout.setVisibility(VISIBLE);
        } else {
            Log.e(TAG, "viewissue settingViewsOnPKUserJoin: :::::::2");
            pk_other_viewer_layout1on1.setVisibility(VISIBLE);
            pk_self_viewer_layout1on1.setVisibility(VISIBLE);
            pk_other_viewer_layout.setVisibility(GONE);
            pk_self_viewer_layout.setVisibility(GONE);
        }

        txtViewer_A_count.setVisibility(GONE);
        rv_viewers.setVisibility(GONE);
        binding.pkOtherVideoMute.setVisibility(GONE);
        binding.pkOtherVideoMute.setOnClickListener(v -> {
            if (pkBattleInfo != null && pkBattleInfo.pkUserList != null && pkBattleInfo.pkUserList.size() > 1) {
                boolean pkUserMuted = ZEGOLiveStreamingManager.getInstance().isPKUserMuted(pkBattleInfo.pkUserList.get(1).userID);
                ZEGOLiveStreamingManager.getInstance().mutePKUser(
                        Collections.singletonList(pkBattleInfo.pkUserList.get(1).userID),
                        !pkUserMuted, (errorCode, extendedData1) -> {
                            if (errorCode == 0) {
                                binding.pkOtherVideoMute.setText(pkUserMuted ? "Mute user" : "Unmute user");
                            }
                        }
                );
            }
        });

        setPkProfileListners();

        new Handler().postDelayed(() -> {
            getStreamInfo(liveID, "onPKStarted");
            pkCameraSetup = true;
            if (!isHost) {
                new Handler().postDelayed(() -> getStreamDetails(liveID, "", "", "", "", ""), 250);
            }
        }, 500);

        pk_gift = "1";
        try {
            muteHostStreamAudio(false);
        } catch (Exception e) {
            e.printStackTrace();
        }


    }


    private void setPkHostStreamAndView(PKUser localUser) {
        binding.txtViewHeadingNewPk1.setText(localUser.userName + "");
        if (ZEGOLiveStreamingManager.getInstance().isAudience(GetSet.getUserId())) {
            pk_viewer_heartLay.setVisibility(VISIBLE);
            pkProfileLay1.setVisibility(VISIBLE);
        } else {
//            binding.pkSelfVideo.startPreviewOnly();
        }

        pkProfileLay1.setVisibility(VISIBLE);
        binding.pkSelfVideoLayout.setVisibility(VISIBLE);
        binding.pkSelfVideo.setUserID(localUser.userID);
        binding.pkSelfVideoIcon.setLetter(localUser.userName);
        binding.pkSelfVideo.setStreamID(localUser.getPKUserStream());
        binding.pkSelfVideo.startPlayRemoteAudioVideo();
        onHostCameraUpdate(localUser.isCameraOpen());
        pkHeartLay.setVisibility(VISIBLE);
        binding.host1Speech.setVisibility(VISIBLE);

    }

    private void setPk2ndStreamAndView(PKUser pkInfo, StreamDetails tempDetails) {

        //Aug4 - newly added this portion only
        imgUpdate(binding.userProfileImageNewPk2, binding.pkBlurDP2);


        Log.e(TAG_ZEGO + "Hello", "setPk2ndStreamAndView: :::::" + new Gson().toJson(tempDetails));
        binding.mainHostVideoLayout.getVisibility();
        binding.liveCohostView.getVisibility();
        pkProfileLay2.setVisibility(VISIBLE);
        binding.pkOtherVideoLayout.setVisibility(VISIBLE);
        binding.pkOtherVideo.setUserID(pkInfo.userID);
        binding.pkOtherVideoIcon.setLetter(pkInfo.userName);
        binding.pkOtherVideo.setStreamID(pkInfo.getPKUserStream());
        binding.pkOtherVideo.startPlayRemoteAudioVideo();
        binding.host2Speech.setVisibility(VISIBLE); //myself added
        if (isHost) binding.mutePkUser.setVisibility(VISIBLE);
        else binding.mutePkUser.setVisibility(GONE);
        binding.mutePkUser.setOnClickListener(v -> {
            boolean pkUserMuted = ZEGOLiveStreamingManager.getInstance().isPKUserMuted(pkInfo.userID);
            Log.d("PK_USER_MUTED", "PK User Mute Action : " + new Gson().toJson(pkInfo));

            if (pkInfo != null) {
                ZEGOLiveStreamingManager.getInstance()
                        .mutePKUser(Collections.singletonList(pkInfo.userID), !pkUserMuted, new IZegoMixerStartCallback() {
                            @Override
                            public void onMixerStartResult(int errorCode, JSONObject extendedData) {
                                Log.d("PK_USER_MUTED", "PK User Mute Result : " + errorCode + " Data : " + extendedData);
                                if (errorCode == 0) {
                                    binding.pkOtherVideo.mutePlayAudio(!pkUserMuted);
//                                String roomID = pkInfo.roomID != null ? pkInfo.roomID : "";
//                                String userID = pkInfo.userID != null ? pkInfo.userID : "";
//                                String anotherHostStreamID = roomID + "_" + userID + "_main_host";
//                                Log.d("PK_USER_MUTED", "onUserPKEnded anotherHostStreamID: " + anotherHostStreamID);
//                                ZEGOSDKManager.getInstance().expressService.mutePlayStreamAudio(anotherHostStreamID, true);
//                                muteHostStreamAudio(true);
                                }
                                if (!pkUserMuted) {
                                    binding.mutePkUser.setImageResource(R.drawable.speakeroff);
                                } else {
                                    binding.mutePkUser.setImageResource(R.drawable.speakeron);
                                }
                            }
                        });

            }
        });

        otherLiveID = pkInfo.roomID;
        otherUserName = pkInfo.userName;
        otherUserID = pkInfo.userID;
        binding.txtViewHeadingNewPk2.setText(pkInfo.userName + "");
        if (tempDetails != null) {
            binding.txtViewHeadingNewPk2.setText(tempDetails.getPostedBy() + "");
            Glide.with(requireContext())
                    .load(AdminData.mediaURL + tempDetails.getPublisherImage())
                    .placeholder(R.mipmap.ic_launcher)
                    .dontAnimate()
                    .error(R.mipmap.ic_launcher)
                    .skipMemoryCache(true) // <---- Important
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(binding.userProfileImageNewPk2);
            host2Image = AdminData.mediaURL + tempDetails.getPublisherImage();

            if (tempDetails.getPublisherId().equals(GetSet.getUserId())) {
                Log.e(TAG, "setPk2ndStreamAndView: ::::1");
                binding.followBtnPK2.setVisibility(GONE);
            } else {
                if (tempDetails.getFollow().equals("true")) {
                    Log.e(TAG, "setPk2ndStreamAndView: ::::2");
                    binding.followBtnPK2.setVisibility(GONE);
                } else {
                    Log.e(TAG, "setPk2ndStreamAndView: ::::3");
                    binding.followBtnPK2.setVisibility(VISIBLE);
                }
            }


            binding.followBtnPK2.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                followUser("false", tempDetails.publisherId, tempDetails.postedBy, false);
                tempDetails.setFollow("true");
                binding.followBtnPK2.setVisibility(GONE);
            });
        }else{
            //Aug4 this else condition was added
            //Aug19 imgupdate commented
            // imgUpdate(binding.userProfileImageNewPk2, binding.pkBlurDP2);
            binding.pkOtherImageVideo.setVisibility(VISIBLE);
            binding.pkBlurDP2.setVisibility(VISIBLE);


        }
    }

    private void setPk3rdStreamAndView(PKUser pkInfo, StreamDetails tempDetails) {

        //Aug4 - newly added this portion only
        imgUpdate(binding.userProfileImageNewPk3, binding.pkBlurDP3);

        Log.e(TAG_ZEGO + "Hello", "setPk3rdStreamAndView: :::::" + new Gson().toJson(pkInfo));
        pkProfileLay3.setVisibility(VISIBLE);
        binding.pkOtherThirdVideoLayout.setVisibility(VISIBLE);
        binding.pkOtherThirdVideo.setUserID(pkInfo.userID);
        binding.pkOtherThreeVideoIcon.setLetter(pkInfo.userName);
        binding.pkOtherThirdVideo.setStreamID(pkInfo.getPKUserStream());
        binding.pkOtherThirdVideo.startPlayRemoteAudioVideo();
        binding.host3Speech.setVisibility(VISIBLE); //myself added
        if (isHost) binding.mutePkUser3.setVisibility(VISIBLE);
        else binding.mutePkUser3.setVisibility(GONE);
        binding.mutePkUser3.setOnClickListener(v -> {
            boolean pkUserMuted = ZEGOLiveStreamingManager.getInstance().isPKUserMuted(pkInfo.userID);
            ZEGOLiveStreamingManager.getInstance()
                    .mutePKUser(Collections.singletonList(pkInfo.userID), !pkUserMuted, new IZegoMixerStartCallback() {
                        @Override
                        public void onMixerStartResult(int errorCode, JSONObject extendedData) {
                            if (errorCode == 0) {
                                binding.pkOtherThirdVideo.mutePlayAudio(!pkUserMuted);
                            }
                            if (!pkUserMuted) {
                                binding.mutePkUser3.setImageResource(R.drawable.speakeroff);
                            } else {
                                binding.mutePkUser3.setImageResource(R.drawable.speakeron);
                            }
                        }
                    });
        });

        binding.txtViewHeadingNewPk3.setText(pkInfo.userName + "");
        if (tempDetails != null) {
            binding.txtViewHeadingNewPk3.setText(tempDetails.getPostedBy() + "");
            Glide.with(requireContext())
                    .load(AdminData.mediaURL + tempDetails.getPublisherImage())
                    .placeholder(R.mipmap.ic_launcher)
                    .dontAnimate()
                    .error(R.mipmap.ic_launcher)
                    .skipMemoryCache(true) // <---- Important
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(binding.userProfileImageNewPk3);
            host3Image = AdminData.mediaURL + tempDetails.getPublisherImage();
            Log.e(TAG, "run: :::::diamond:::2" + total_without_blast_host2);
            binding.tvDiamondPk3.setText(Util.formatNumberToAbbreviation(total_without_blast_host2) + "");

            if (tempDetails.getPublisherId().equals(GetSet.getUserId())) {
                Log.e(TAG, "setPk3rdStreamAndView: ::::1");
                binding.followBtnPK3.setVisibility(GONE);
            } else {
                if (tempDetails.getFollow().equals("true")) {
                    Log.e(TAG, "setPk3rdStreamAndView: ::::2");
                    binding.followBtnPK3.setVisibility(GONE);
                } else {
                    Log.e(TAG, "setPk3rdStreamAndView: ::::3");
                    binding.followBtnPK3.setVisibility(VISIBLE);
                }
            }


            binding.followBtnPK3.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                followUser("false", tempDetails.publisherId, tempDetails.postedBy, false);
                tempDetails.setFollow("true");
                binding.followBtnPK3.setVisibility(GONE);
            });
        }else{
            //Aug4 this else condition was added
            //Aug19 imgupdate commented
            // imgUpdate(binding.userProfileImageNewPk3, binding.pkBlurDP3);
            binding.userProfileImageNewPk3.setVisibility(VISIBLE);
            binding.pkBlurDP3.setVisibility(VISIBLE);


        }
    }

    private void setPk4thStreamAndView(PKUser pkInfo, StreamDetails tempDetails) {

        //Aug4 - newly added this portion only
        imgUpdate(binding.userProfileImageNewPk4, binding.pkBlurDP4);

        Log.e(TAG_ZEGO + "Hello", "setPk4thStreamAndView: :::::" + new Gson().toJson(pkInfo));
        pkProfileLay4.setVisibility(VISIBLE);
        binding.pkOtherFourthVideoLayout.setVisibility(VISIBLE);
        binding.pkOtherFourthVideo.setUserID(pkInfo.userID);
        binding.pkOtherFourthVideoIcon.setLetter(pkInfo.userName);
        binding.pkOtherFourthVideo.setStreamID(pkInfo.getPKUserStream());
        binding.pkOtherFourthVideo.startPlayRemoteAudioVideo();
        binding.host4Speech.setVisibility(VISIBLE); //myself added
        if (isHost) binding.mutePkUser4.setVisibility(VISIBLE);
        else binding.mutePkUser4.setVisibility(GONE);
        binding.mutePkUser4.setOnClickListener(v -> {
            boolean pkUserMuted = ZEGOLiveStreamingManager.getInstance().isPKUserMuted(pkInfo.userID);
            ZEGOLiveStreamingManager.getInstance()
                    .mutePKUser(Collections.singletonList(pkInfo.userID), !pkUserMuted, new IZegoMixerStartCallback() {
                        @Override
                        public void onMixerStartResult(int errorCode, JSONObject extendedData) {
                            if (errorCode == 0) {
                                binding.pkOtherFourthVideo.mutePlayAudio(!pkUserMuted);
                            }
                            if (!pkUserMuted) {
                                binding.mutePkUser4.setImageResource(R.drawable.speakeroff);
                            } else {
                                binding.mutePkUser4.setImageResource(R.drawable.speakeron);
                            }
                        }
                    });
        });

        binding.txtViewHeadingNewPk4.setText(pkInfo.userName + "");
        if (tempDetails != null) {
            Glide.with(requireContext())
                    .load(AdminData.mediaURL + tempDetails.getPublisherImage())
                    .placeholder(R.mipmap.ic_launcher)
                    .dontAnimate()
                    .error(R.mipmap.ic_launcher)
                    .skipMemoryCache(true) // <---- Important
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(binding.userProfileImageNewPk4);
            host4Image = AdminData.mediaURL + tempDetails.getPublisherImage();
            Log.e(TAG, "run: :::::diamond:::2" + total_without_blast_host2);
            binding.tvDiamondPk4.setText(Util.formatNumberToAbbreviation(total_without_blast_host2) + "");

            if (tempDetails.getPublisherId().equals(GetSet.getUserId())) {
                Log.e(TAG, "setPk4thStreamAndView: ::::1");
                binding.followBtnPK4.setVisibility(GONE);
            } else {
                if (tempDetails.getFollow().equals("true")) {
                    Log.e(TAG, "setPk4thStreamAndView: ::::2");
                    binding.followBtnPK4.setVisibility(GONE);
                } else {
                    Log.e(TAG, "setPk4thStreamAndView: ::::3");
                    binding.followBtnPK4.setVisibility(VISIBLE);
                }
            }

            binding.followBtnPK4.setOnClickListener(v -> {
                App.preventMultipleClick(v);
                followUser("false", tempDetails.publisherId, tempDetails.postedBy, false);
                tempDetails.setFollow("true");
                binding.followBtnPK4.setVisibility(GONE);
            });
        }else{
            //Aug4 this else condition was added
            //Aug19 imgupdate commented
            //imgUpdate(binding.userProfileImageNewPk4, binding.pkBlurDP4);
            binding.userProfileImageNewPk4.setVisibility(VISIBLE);
            binding.pkBlurDP4.setVisibility(VISIBLE);



        }

    }

    private void setPkProfileListners() {

        binding.layProfile1.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_one != null && !pk_stream_details_host_one.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_one.getPublisherId(), "profile");
            }
        });

        binding.txtViewHeadingNewPk1.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_one != null && !pk_stream_details_host_one.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_one.getPublisherId(), "profile");
            }
        });

        binding.layProfile2.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_two != null && !pk_stream_details_host_two.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_two.getPublisherId(), "profile1");
            }
        });

        binding.txtViewHeadingNewPk2.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_two != null && !pk_stream_details_host_two.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_two.getPublisherId(), "profile1");
            }
        });

        binding.layProfile3.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_three != null && !pk_stream_details_host_three.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_three.getPublisherId(), "profile1");
            }
        });

        binding.txtViewHeadingNewPk3.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_three != null && !pk_stream_details_host_three.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_three.getPublisherId(), "profile1");
            }
        });

        binding.layProfile4.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_four != null && !pk_stream_details_host_four.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_four.getPublisherId(), "profile1");
            }
        });

        binding.txtViewHeadingNewPk4.setOnClickListener(view -> {
            App.preventMultipleClick(view);
            if (pk_stream_details_host_four != null && !pk_stream_details_host_four.getPublisherId().equals(GetSet.getUserId())) {
                getProfile(pk_stream_details_host_four.getPublisherId(), "profile1");
            }
        });
        startPk.setOnClickListener(v -> {
            checkPk("startPk");
            if (pkContributorsDialog != null && pkContributorsDialog.isVisible()) {
                pkContributorsDialog.dismiss();
                pkContributorsDialog = null;
            }

            openBottomLiveTimeSelectionDialog();
        });
    }

    private String createPKTeamListForUpdateStream(ArrayList<PKUser> pkUserList) {
        List<String> filteredList = new ArrayList<>();

        for (int i = 0; i < pkUserList.size(); i++) {
            String localUserId = pkUserList.get(i).userID;
            String roomId = pkUserList.get(i).roomID;
            String hostName = pkUserList.get(i).userName;
            String mainHostID = ZEGOLiveStreamingManager.getInstance().getHostUser().userID;
            if (!Objects.equals(localUserId, mainHostID)) {
                if (localUserId != null && roomId != null) {
                    PKUserObject object = new PKUserObject(localUserId, roomId, hostName);
                    String json = new Gson().toJson(object);
                    filteredList.add(json.toString());
                }
            }
        }


        StringBuilder result = new StringBuilder();
        result.append("[\n");
        for (String item : filteredList) {
            result.append("    ").append(item).append(",\n");
        }
        if (!filteredList.isEmpty()) {
            result.setLength(result.length() - 2); // Remove the last comma and space
        }
        result.append("\n]");

        for (StreamDetails stream : pkViewList) {
            Log.e(TAG, "createPKTeamListForUpdateStream: ::::" + stream.userId + "::::" + stream.name + ":::::" + stream.postedBy);
        }

        Log.e(TAG, "createPKTeamListForUpdateStream: :::::::::1:::" + result + "::::::" + new Gson().toJson(currentHostTeam));

        return result.toString();
    }

    private void showVsAnimation() {
        BattleLay.setVisibility(VISIBLE);
        host1.setText("0");
        host2.setText("0");
        hostName1.setText(publisherName + "");
        try {
            hostName2.setText(otherUserName + "");
        } catch (Exception e) {
            e.printStackTrace();
        }
        Glide.with(requireContext())
                .load(host1Image)
                .error(R.mipmap.ic_launcher)
                .into(hostImg1);
        Glide.with(requireContext())
                .load(host2Image)
                .error(R.mipmap.ic_launcher)
                .into(hostImg2);
        if (is2on2PK()) {
            hostName1.setText(mainPKBattleTeam + "");
            hostName2.setText(getOpponentTeam() + "");
            hostImg3.setVisibility(VISIBLE);
            hostImg4.setVisibility(VISIBLE);
            Glide.with(requireContext())
                    .load(host3Image)
                    .error(R.mipmap.ic_launcher)
                    .into(hostImg3);
            Glide.with(requireContext())
                    .load(host4Image)
                    .error(R.mipmap.ic_launcher)
                    .into(hostImg4);
        }
        vsLottie.setVisibility(VISIBLE);
        vsLottie.loop(false);
        vsLottie.playAnimation();
        vsLottie.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(@NonNull Animator animation) {
            }

            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
            /*    slideInAnimation(host1Anim);
                slideInAnimation(host2Anim);
                host1Anim.setVisibility(VISIBLE);
                host2Anim.setVisibility(VISIBLE);*/
                host1Anim.setVisibility(VISIBLE);
                host2Anim.setVisibility(VISIBLE);
                if (LocaleManager.isRTL()) {
                    slideOutAnimation(host1Anim);
                    slideOutAnimation(host2Anim);
                } else {
                    slideInAnimation(host1Anim);
                    slideInAnimation(host2Anim);
                }
            }

            @Override
            public void onAnimationCancel(@NonNull Animator animation) {
            }

            @Override
            public void onAnimationRepeat(@NonNull Animator animation) {

            }
        });

    }

    private void clearCoHostViews() {
        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
        binding.liveCohostView.setVisibility(GONE);
        ZEGOSDKManager.getInstance().zimService.removeAllRequest();
        if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
            // binding.liveBottomMenuBar.dismissRequestListDialog();
        } else if (ZEGOLiveStreamingManager.getInstance().isCoHost(localUser.userID)) {
            unSubscribeStream(GetSet.getUserId());
            subscribeStream("single", "clearhost");
            ZEGOSDKManager.getInstance().expressService.openCamera(false);
            micStatus = false;
            ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
            ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
        }
    }

    private PKService.PKBattleInfo getPkBattleInfo() {
        return ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
    }

    private void onRoomPKEnded() {
        ZEGOSDKUser hostUser = ZEGOLiveStreamingManager.getInstance().getHostUser();
        binding.pkVideoLayout.setVisibility(INVISIBLE);
        // binding.pkVideoLayout.setVisibility(GONE);
        BattleLay.setVisibility(GONE);

        Log.e(TAG, "viewissue settingViewsOnPKUserJoin: :::::::3");
        pk_other_viewer_layout1on1.setVisibility(GONE);
        pk_self_viewer_layout1on1.setVisibility(GONE);
        pk_other_viewer_layout.setVisibility(GONE);
        pk_self_viewer_layout.setVisibility(GONE);

        txtViewer_A_count.setVisibility(GONE);
        rv_viewers.setVisibility(GONE);
        updateView(cohostList);


        PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
        if (pkBattleInfo == null) {
            Log.e(TAG_ZEGO, "onUserPKEnded" + new Gson().toJson(pkViewList));

            //Aug9
            for (StreamDetails user : pkViewList) {
                if (!user.getPublisherId().equals(hostId)) {
                    String roomID = user.getStreamId() != null ? user.getStreamId() : "";
                    String userID = user.getName() != null ? user.getName() : "";
                    String anotherHostStreamID = roomID + "_" + userID + "_main_host";
                    Log.e(TAG, "onUserPKEnded anotherHostStreamID: " + anotherHostStreamID);
                    ZEGOSDKManager.getInstance().expressService.stopPlayingStream(anotherHostStreamID);
                }
            }

        }
        if (startPk.getVisibility() == VISIBLE) {
            startPk.setVisibility(GONE);
        }

        if (hostUser != null) {
            binding.liveCohostView.setVisibility(VISIBLE);
            binding.liveCohostView.updateList();

        }
        binding.liveCohostView.updateList();
        if (isHost) {

            //updateStream("onRoomPKEnded",GetSet.getUserId(), "single", "", "", "", null);
            //need to call streamleft api
            //callQuitePKUserNew();

            binding.mutePkUser.setVisibility(GONE);
            binding.pkOtherVideo.stopPlayRemoteAudioVideo();
            binding.pkOtherVideo.setUserID("");
            binding.pkOtherVideoIcon.setLetter("");
            binding.pkOtherVideo.setStreamID("");

            binding.pkOtherThirdVideo.stopPlayRemoteAudioVideo();
            binding.pkOtherThirdVideo.setUserID("");
            binding.pkOtherThirdVideo.setStreamID("");
            binding.pkOtherThreeVideoIcon.setLetter("");

            binding.pkOtherFourthVideo.stopPlayRemoteAudioVideo();
            binding.pkOtherFourthVideo.setUserID("");
            binding.pkOtherFourthVideo.setStreamID("");
            binding.pkOtherFourthVideoIcon.setLetter("");


            startPk.setVisibility(GONE);
            mlsTxt.setVisibility(GONE);
            //added on aug18
//            binding.mainHostVideo.startPreviewOnly();
            unSubscribeStreamGuest();
        } else {
            // binding.audienceMixVideo.stopPlayRemoteAudioVideo();
            //  binding.audienceMixVideo.setStreamID("");

            mlsTxt.setVisibility(VISIBLE);
            handView.setVisibility(VISIBLE);
            pk_viewer_heartLay.setVisibility(GONE);
            if (hostUser != null) {
                String hostMainStreamID = hostUser.getMainStreamID();
                if (hostMainStreamID != null) {
//                    binding.mainHostVideo.startPlayRemoteAudioVideo();
                }
            }
        }
        getStreamInfo(liveID, "singlelive");
        checkPk("roompkended");
        if (hostUser != null) {
            onRoomUserCameraOpen(hostUser.userID, hostUser.isCameraOpen());
        }


        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null && cohostList != null) {
            Log.e(TAG, "onRoomPkEnd: :::::hostlist size:::    " + cohostList.size());
            binding.liveCohostView.addUser(cohostList, gemList);

            if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                bottomDialogForGift.dismiss();
            }

            if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                giftDialogForMulti.dismiss();
            }

            binding.liveCohostView.updateList();
        }
    }

    Handler handlerDraw = new Handler();
    Handler handlerWin = new Handler();

    Runnable drawRunnable = new Runnable() {
        @Override
        public void run() {
            Log.e(TAG, "draw_anouncement");
            pkDraw.setVisibility(GONE);
            BattleLay.setVisibility(GONE);
            handleHostButtonOnPKEnd();
        }
    };

    /*  private void stopPkRoom(String timeReached, String endby, String currentTime, String tag) {
          Map<String, String> map = new HashMap<>();
          map.put("time_reached", timeReached);
          map.put("battle_id", BattleID);
          map.put("type", "1on1");
          map.put("ended_by", endby);
          map.put("current_time", currentTime);
          map.put("stream_name", tag.equalsIgnoreCase("closeConfirmDialog") ? otherLiveID : liveID);
          map.put("pk_id", pk_id);
          map.put("host_id", hostId);
          map.put("opponent_id", otherUserID);
          Call<Map<String, String>> call = apiInterface.stopPk(map);
          call.enqueue(new Callback<Map<String, String>>() {
              @Override
              public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                  Log.e(TAG, "aug19 onResponse: ::::::Stoppk::::" + new Gson().toJson(response.body()));
                  Log.e(TAG,"Hostid : " + hostId +" otheruserid : " + otherUserID +"");
                  if (response.isSuccessful()) {
                      if (response.body() != null) {
                          Map<String, String> res = response.body();
                          if (res.get("status").equalsIgnoreCase("true")) {

                              Map<String, String> teamAWinningCount = new Gson().fromJson(res.get("team_a_winning_count"), Map.class);
                              String teamAUserId = teamAWinningCount.get("user_id");
                              String teamAWinningCountValue = teamAWinningCount.get("winning_count");

                              Map<String, String> teamBWinningCount = new Gson().fromJson(res.get("team_b_winning_count"), Map.class);
                              String teamBUserId = teamBWinningCount.get("user_id");
                              String teamBWinningCountValue = teamBWinningCount.get("winning_count");

                              if(teamAUserId.equalsIgnoreCase(hostId)){
                                  binding.txtWincountPk1.setText(teamAWinningCountValue);
                              }else{
                                  binding.txtWincountPk1.setText(teamBWinningCountValue);
                              }

                                if(teamBUserId.equalsIgnoreCase(otherUserID)){
                                  binding.txtWincountPk2.setText(teamBWinningCountValue);
                              }else{
                                  binding.txtWincountPk2.setText(teamAWinningCountValue);
                              }

                              // Now you have the values, you can use them as needed
                              Log.e(TAG, "Team A User ID: " + teamAUserId);
                              Log.e(TAG, "Team A Winning Count: " + teamAWinningCountValue);


                              if (res.get("message").equalsIgnoreCase("Pk Was draw")) {
                                  pkDraw.setVisibility(VISIBLE);
                                  Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                                          R.drawable.draw_ar : R.drawable.draw).into(pkDraw);


                                  handlerDraw.postDelayed(drawRunnable, 60000);
                                  BattleID = "";
                                  isBattleStarted = false;
                                  winner_annoucement = false;

                                  total_pk_gems_host1 = 0;
                                  total_pk_gems_host2 = 0;
                              } else {
                                  winner_annoucement = true;

                                  total_pk_gems_host1 = 0;
                                  total_pk_gems_host2 = 0;

                                  showWinnerAnnouncement(res.get("winner_id").toString(), map);

                              }
                          } else {

                              BattleID = "";
                              isBattleStarted = false;
                              winner_annoucement = false;
                              BattleLay.setVisibility(GONE);
                              total_pk_gems_host1 = 0;
                              total_pk_gems_host2 = 0;
                              isBattleStarted = false;
                          }

                          if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId())) {
                              if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                                  startPk.setVisibility(GONE);
                              } else {
                                  startPk.setVisibility(VISIBLE);
                              }
                          }

                          if (counter != null) {
                              counter.cancel();
                              binding.txtRemainingTime.setVisibility(GONE);
                          }

                      }
                  }
              }

              @Override
              public void onFailure(Call<Map<String, String>> call, Throwable t) {
                  Log.e(TAG, "onFailure: ::::::::stopPk::::" + t);
              }
          });
      }*/
    private void stopPkRoom(String timeReached, String endby, String currentTime, String tag) {
        Map<String, String> map = new HashMap<>();
        map.put("time_reached", timeReached);
        map.put("battle_id", BattleID);
        map.put("type", getPKLiveType());
        map.put("pk_id", pk_id);
        map.put("host_id", hostId);
        map.put("opponent_id", otherUserID);
        map.put("ended_by", endby);
        map.put("current_time", currentTime);
        if (endby.equalsIgnoreCase(hostId)) {
            map.put("stream_name", otherLiveID);
        } else {
            map.put("stream_name", liveID);
        }

        if (is2on2PK()) {
            //Opponent Team
            map.put("opponent_team", getOpponentTeam());
            map.put("host_team", mainPKBattleTeam);
            stopPkStreamFor2On2(map);
        } else {
            stopPkStreamFor1On1(map);
        }

    }

    private void handleHostButtonOnPKEnd() {
        if (isHost) {

            if (getPkBattleInfo() == null) {
                //  hostButton.setVisibility(VISIBLE);
                if (mode.equals("private")) {
                    hostButton.setVisibility(GONE);
                } else {
                    hostButton.setVisibility(VISIBLE);
                }
                return;
            }


            if (getPkBattleInfo().getAcceptedPkUserList() != null && getPkBattleInfo().getAcceptedPkUserList().size() != 4) {
                // hostButton.setVisibility(VISIBLE);
                if (mode.equals("private")) {
                    hostButton.setVisibility(GONE);
                } else {
                    hostButton.setVisibility(VISIBLE);
                }
            } else {
                hostButton.setVisibility(GONE);
            }
        }
/*
        if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo()!=null){
            a_viewer_list.clear();
            viewerListAAdapter.notifyDataSetChanged();
            viewerListAAdapter1on1.notifyDataSetChanged();
            b_viewer_list.clear();
            viewerListBViewAdapter.notifyDataSetChanged();
            viewerListBViewAdapter1on1.notifyDataSetChanged();
        }*/

    }

    private String getOpponentTeam() {

        if (mainPKBattleTeam == null) {
            Log.e(TAG, "Cannot stop PK room: mainPKBattleTeam is null");
            return null;
        }

        if (mainPKBattleTeam.equals("TeamA")) return "TeamB";
        else return "TeamA";

    }

    private void stopPkStreamFor2On2(Map<String, String> request) {
        Call<Map<String, Object>> call = apiInterface.stopPk2On2(request);
        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                Log.e(TAG, "aug19 onResponse: ::::::Stoppk::::" + new Gson().toJson(response.body()));
                if (response.isSuccessful()) {
                    if (response.body() != null && isAdded()) {
                        Map<String, Object> res = response.body();
                        onStopPkStream2on2(request, res);
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e(TAG, "onFailure: ::::::::stopPk::::" + t);
            }
        });

    }

    private void onStopPkStream2on2(Map<String, String> request, Map<String, Object> response) {
        if (response.get("status").toString().equalsIgnoreCase("true")) {

            if (response.get("message").toString().equalsIgnoreCase("Pk Was draw")) {
                pkDraw.setVisibility(VISIBLE);

                // crash log fixes
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    Glide.with(requireContext()).
                            load(R.drawable.draw_ar).into(pkDraw);
                } else {
                    Glide.with(requireContext()).
                            load(R.drawable.draw).into(pkDraw);
                }

                handlerDraw.postDelayed(drawRunnable, 15000);
                BattleID = "";
                isBattleStarted = false;
                winner_annoucement = false;

                total_pk_gems_host1 = 0;
                total_pk_gems_host2 = 0;
            } else {
                String winningTeam = null;
                ArrayList<Map<String, String>> teamADetails = null, teamBDetails = null;
                try {
                    winningTeam = Objects.requireNonNull(response.get("winner_team")).toString();
                    teamADetails = (ArrayList<Map<String, String>>) response.get("team_a_details");
                    teamBDetails = (ArrayList<Map<String, String>>) response.get("team_b_details");
                } catch (Exception e) {
                    Log.e("STOP_PK_LOGS", "Stop PK Exception on initialize :::: " + e.toString());
                    e.printStackTrace();
                }
                winner_annoucement = true;
                total_pk_gems_host1 = 0;
                total_pk_gems_host2 = 0;
                if (response.get("team_a_winning_count") != null && response.get("team_b_winning_count") != null) {
                    JSONObject wincount = new JSONObject((Map) Objects.requireNonNull(response.get("team_a_winning_count")));
                    String teamAWinningCountValue = wincount.optString("winning_count");

                    JSONObject wincountb = new JSONObject((Map) Objects.requireNonNull(response.get("team_b_winning_count")));
                    String teamBWinningCountValue = wincountb.optString("winning_count");
                    if (mainPKBattleTeam.isEmpty()) {

                    } else {
                        if (mainPKBattleTeam.equals("TeamA")) {
                            binding.txtWincountPk1.setText(teamAWinningCountValue);
                            binding.txtWincountPk2.setText(teamBWinningCountValue);
                        } else {
                            binding.txtWincountPk1.setText(teamBWinningCountValue);
                            binding.txtWincountPk2.setText(teamAWinningCountValue);
                        }
                    }

                }

                showWinnerAnnouncement2On2(response.get("winner_id").toString(), response);

                if (winningTeam != null) {
                    if (winningTeam.equals(mainPKBattleTeam)) {
                        showPkContributorsViewersList("selfHost", liveID);
                    } else {
                        showPkContributorsViewersList("otherHost", otherLiveID);
                    }
                }

                //SHOW PK RESULT
//                show2on2PkMatchResultDialog(winningTeam, teamADetails, teamBDetails);
            }
        } else {
            BattleID = "";
            isBattleStarted = false;
            winner_annoucement = false;
            BattleLay.setVisibility(GONE);
            total_pk_gems_host1 = 0;
            total_pk_gems_host2 = 0;
            isBattleStarted = false;
        }

        if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId())) {
            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                startPk.setVisibility(GONE);
            } else {
                startPk.setVisibility(VISIBLE);
                //  startPk.setEnabled(true);
            }
        }

        if (counter != null) {
            counter.cancel();
            binding.txtRemainingTime.setVisibility(GONE);
            binding.linearTimerLayout.setVisibility(GONE);
        }

    }

    private void stopPkStreamFor1On1(Map<String, String> map) {
        Call<Map<String, Object>> call = apiInterface.stopPk(map);
        Log.e(TAG, "aug19 params: ::::::Stoppk::::" + new Gson().toJson(map));

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                Log.e(TAG, "aug19 onResponse: ::::::Stoppk::::" + new Gson().toJson(response.body()));
                if (response.isSuccessful()) {
                    if (response.body() != null) {

                        if (isAdded() && getActivity() != null) {
                            Map<String, Object> res = response.body();
                            if (res.get("status").toString().equalsIgnoreCase("true")) {
//                            handleHostButtonOnPKEnd();
                                if (res.get("message").toString().equalsIgnoreCase("Pk Was draw")) {
                                    pkDraw.setVisibility(VISIBLE);
                              /*  Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                                        R.drawable.draw_ar : R.drawable.draw).into(pkDraw);*/
                                    // crash log fixes
                                    if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                                        Glide.with(requireContext()).
                                                load(R.drawable.draw_ar).into(pkDraw);
                                    } else {
                                        Glide.with(requireContext()).
                                                load(R.drawable.draw).into(pkDraw);
                                    }

                                    handlerDraw.postDelayed(drawRunnable, 15000);
                                    BattleID = "";
                                    isBattleStarted = false;
                                    winner_annoucement = false;

                                    total_pk_gems_host1 = 0;
                                    total_pk_gems_host2 = 0;
                                } else {
                                    //May2 added
                                    BattleID = "";
                                    winner_annoucement = true;

                                    total_pk_gems_host1 = 0;
                                    total_pk_gems_host2 = 0;

                                    if (res != null && res.containsKey("team_a_winning_count")) {
                                        JSONObject wincount = new JSONObject((Map) Objects.requireNonNull(res.get("team_a_winning_count")));
                                        String teamAWinningCountValue = wincount.optString("winning_count");

                                        JSONObject wincountb = new JSONObject((Map) Objects.requireNonNull(res.get("team_b_winning_count")));
                                        String teamBWinningCountValue = wincountb.optString("winning_count");

                                        binding.txtWincountPk1.setText(wincount.optString("user_id").equalsIgnoreCase(hostId) ? teamAWinningCountValue : teamBWinningCountValue);
                                        binding.txtWincountPk2.setText(wincountb.optString("user_id").equalsIgnoreCase(otherUserID) ? teamBWinningCountValue : teamAWinningCountValue);

                                        showWinnerAnnouncement(res.get("winner_id").toString(), map);
                                    }

                                }

                          /*JSONObject wincount  =new JSONObject((Map) Objects.requireNonNull(res.get("team_a_winning_count")));
                          Log.e(TAG, "aug19 onResponse: ::::::Stoppk::::"+wincount );*/

                            } else {

                                BattleID = "";
                                isBattleStarted = false;
                                winner_annoucement = false;
                                BattleLay.setVisibility(GONE);
                                total_pk_gems_host1 = 0;
                                total_pk_gems_host2 = 0;
                                isBattleStarted = false;
                            }

                            if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId())) {
                                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null) {
                                    startPk.setVisibility(GONE);
                                } else {
                                    startPk.setVisibility(VISIBLE);
                                    //  startPk.setEnabled(true);
                                }
                            }

                            if (counter != null) {
                                counter.cancel();
                                binding.txtRemainingTime.setVisibility(GONE);
                                binding.linearTimerLayout.setVisibility(GONE);
                            }
                        }

                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Log.e(TAG, "onFailure: ::::::::stopPk::::" + t);
            }
        });
    }

    public void updateOtherHostViewersSide() {
        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
            JsonObject jsonObjectt = new JsonObject();
            jsonObjectt.addProperty("socket_id", pusher.getConnection().getSocketId());
            jsonObjectt.addProperty("channel_name", "private-" + liveID);
            jsonObjectt.addProperty("opponent_channel_name", "private-" + otherLiveID);
            jsonObjectt.addProperty(Constants.TAG_TYPE, "nomsg");
            jsonObjectt.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObjectt.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObjectt.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
            jsonObjectt.addProperty(StreamConstants.TAG_STREAM_NAME, other_liveId);
            jsonObjectt.addProperty("host_id", other_userId);
            jsonObjectt.addProperty(Constants.TAG_MESSAGE, "" + "hi");
            jsonObjectt.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
            Log.e(TAG_ZEGO, "pusher updateOtherHostViewersSide params: " + jsonObjectt.toString());
            pusherService.sendMessagePusher(jsonObjectt)
                    .enqueue(new Callback<HashMap<String, String>>() {
                        @Override
                        public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                            Log.e(TAG, "pusher updateOtherHostViewersSide onResponse: " + response.body());
                        }

                        @Override
                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                            Log.e(TAG, "pusher updateOtherHostViewersSide failure: " + t);
                        }
                    });

        }
    }

    private void setDpImageview(String url, ImageView imageView) {
        //Aug4
        if (isAdded() && getActivity() != null) {
            Glide.with(requireContext()).clear(imageView);
            imageView.setImageDrawable(null);

            Glide.with(requireContext())
                    .load(url)
                    .error(R.mipmap.ic_launcher)
                    .placeholder(R.mipmap.ic_launcher)
                    .dontAnimate()
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(imageView);
        }
    }

    private void setBgBlurImageview(String coHost, RoundedImageView blur) {
        if (isAdded() && getActivity() != null) {
            Glide.with(requireContext()).clear(blur);
            blur.setImageDrawable(null);

            BlurTransformation blurTransformation = new BlurTransformation(50);
            Glide.with(requireContext())
                    .load(coHost)
                    .error(R.mipmap.ic_launcher)
                    .placeholder(R.mipmap.ic_launcher)
                    .dontAnimate()
                    .apply(RequestOptions.bitmapTransform(blurTransformation))
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(blur);
        }
    }


    /*   private void setBgBlurImageview(String coHost, RoundedImageView blur) {

           new Handler(Looper.getMainLooper()).post(new Runnable() {
               @Override
               public void run() {


                   if (coHost != null) {
                       Log.e(TAG, "testingblurimage : " + coHost + ", test : " + blur);
                       //if (!isAdded() || isWelcomeMessageAdded) return;
                       Log.e(TAG, "testingblurimage : " + coHost + ", test : " + blur);
                       Log.d("TestBlur", "ImageView visible? " + (blur.getVisibility() == View.VISIBLE));
                       Log.d("TestBlur", "Width: " + blur.getWidth() + ", Height: " + blur.getHeight());
                       // Safe to update UI here
                      //blur.setVisibility(View.VISIBLE); // Ensure visibility
                       BlurTransformation blurTransformation = new BlurTransformation(50);
                       Glide.with(requireContext())
                               .load(coHost)
                               .error(R.mipmap.ic_launcher)
                               .placeholder(R.mipmap.ic_launcher)
                               .apply(RequestOptions.bitmapTransform(new BlurTransformation(50)))
                               .into(blur);
                   } else {
                       return;
                   }

               }
           });



       }
   */
    private void openSpeechViewAndCamera(String userID, boolean open) {
        if (ZEGOLiveStreamingManager.getInstance().isHost(userID)) {
            onHostCameraUpdate(open);
        } else {
            if (Objects.equals(userID, binding.pkOtherVideo.getUserID())) {
//                binding.pkHostSpeechView2.setVisibility(open ? GONE : VISIBLE);
                // binding.host2Speech.setVisibility(!open ? GONE : VISIBLE); //myself commented
            } else if (Objects.equals(userID, binding.pkOtherThirdVideo.getUserID())) {
//                binding.pkHostSpeechView3.setVisibility(open ? GONE : VISIBLE);
                // binding.host3Speech.setVisibility(!open ? GONE : VISIBLE); //myself commented
            } else if (Objects.equals(userID, binding.pkOtherFourthVideo.getUserID())) {
//                binding.pkHostSpeechView4.setVisibility(open ? GONE : VISIBLE);
                // binding.host4Speech.setVisibility(!open ? GONE : VISIBLE); //myself commented
            }
            onPKUserCameraUpdate(userID, open);

        }
    }

    private void onPKUserCameraUpdate(String userID, boolean open) {
        Log.e(TAG_ZEGO, "onPKUserCameraUpdate: ::::::" + userID + ":::" + open);

        if (Objects.equals(userID, binding.pkSelfVideo.getUserID())) {
            if (!open) {
                binding.pkSelfImageVideo.setVisibility(VISIBLE);
                binding.pkBlurDP1.setVisibility(VISIBLE);
            } else {
                binding.pkSelfImageVideo.setVisibility(GONE);
                binding.pkBlurDP1.setVisibility(GONE);
            }
        }

        if (Objects.equals(userID, binding.pkOtherVideo.getUserID())) {
            if (!open) {
                binding.pkOtherImageVideo.setVisibility(VISIBLE);
                binding.pkBlurDP2.setVisibility(VISIBLE);
            } else {
                binding.pkOtherImageVideo.setVisibility(GONE);
                binding.pkBlurDP2.setVisibility(GONE);
            }
        }


        if (Objects.equals(userID, binding.pkOtherThirdVideo.getUserID())) {
            if (!open) {
                binding.pkOtherThirdImageVideo.setVisibility(VISIBLE);
                binding.pkBlurDP3.setVisibility(VISIBLE);
            } else {
                binding.pkOtherThirdImageVideo.setVisibility(GONE);
                binding.pkBlurDP3.setVisibility(GONE);
            }
        }

        if (Objects.equals(userID, binding.pkOtherFourthVideo.getUserID())) {
            if (!open) {
                binding.pkOtherFourthImageVideo.setVisibility(VISIBLE);
                binding.pkBlurDP4.setVisibility(VISIBLE);
            } else {
                binding.pkOtherFourthImageVideo.setVisibility(GONE);
                binding.pkBlurDP4.setVisibility(GONE);
            }
        }
    }

    private void onHostCameraUpdate(boolean open) {
//        binding.pkHostSpeechView1.setVisibility(open ? GONE : VISIBLE);
        //      binding.host1Speech.setVisibility(!open ? GONE : VISIBLE); //myself commented
//        if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
        Log.e(TAG, "onHostCameraUpdate : " + open);
        if (!open) {
            binding.pkSelfImageVideo.setVisibility(VISIBLE);
            binding.pkBlurDP1.setVisibility(VISIBLE);
        } else {
            binding.pkSelfImageVideo.setVisibility(GONE);
            binding.pkBlurDP1.setVisibility(GONE);
        }


       /* } else {
            if (!open) {
                binding.audienceMixSelfImg.setVisibility(VISIBLE);
                binding.pkBlurDP1.setVisibility(VISIBLE);
            } else {
                binding.audienceMixSelfImg.setVisibility(GONE);
                binding.pkBlurDP1.setVisibility(GONE);
            }
        }*/
    }

    private void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(getContext(), permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        PermissionX.init(requireActivity()).permissions(permissions).onExplainRequestReason((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(CAMERA)) {
                    message = getString(R.string.permission_explain_camera);
                } else if (deniedList.contains(RECORD_AUDIO)) {
                    message = getString(R.string.permission_explain_mic);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(CAMERA)) {
                        message = getString(R.string.permission_explain_camera);
                    } else if (deniedList.contains(RECORD_AUDIO)) {
                        message = getString(R.string.permission_explain_mic);
                    }
                } else {
                    message = getString(R.string.permission_explain_camera_mic);
                }
            }
            scope.showRequestReasonDialog(deniedList, message, getString(R.string.ok));
        }).onForwardToSettings((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(CAMERA)) {
                    message = getString(R.string.settings_camera);
                } else if (deniedList.contains(RECORD_AUDIO)) {
                    message = getString(R.string.settings_mic);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(CAMERA)) {
                        message = getString(R.string.settings_camera);
                    } else if (deniedList.contains(RECORD_AUDIO)) {
                        message = getString(R.string.settings_mic);
                    }
                } else {
                    message = getString(R.string.settings_camera_mic);
                }
            }
            scope.showForwardToSettingsDialog(deniedList, message, getString(R.string.settings),
                    getString(R.string.cancel));
        }).request(new RequestCallback() {
            @Override
            public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                 @NonNull List<String> deniedList) {
                if (requestCallback != null) {
                    requestCallback.onResult(allGranted, grantedList, deniedList);
                }
            }
        });
    }

    private void sendRequestAsCohost(String from, String userName, String userId, String pos) {

        Log.e(TAG, "sendRequestAsCohost: :::::::" + from + ":::" + userName + ":::" + userId + ":::" + pos);
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_TYPE, Constants.TAG_HAND_RAISE);
        jsonObject.addProperty(Constants.USER_TYPE, from); // 1) host // 2)viewer
        jsonObject.addProperty(Constants.TAG_USER_ID, userId); // 1) selected user id
        jsonObject.addProperty(Constants.TAG_HOST_ID, hostId);
        jsonObject.addProperty("host_name", publisherName);
        jsonObject.addProperty(Constants.TAG_USER_NAME, userName);
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty("pos", pos  + "");

        if (from.equals("viewer")) {
            jsonObject.addProperty("to_user_id", hostId);
            jsonObject.addProperty("to_user_name", publisherName);
            jsonObject.addProperty("to_user_image", hostImage);
            jsonObject.addProperty("from_user_id", GetSet.getUserId());
            jsonObject.addProperty("from_user_name", GetSet.getUserName());
            jsonObject.addProperty("from_user_image", com.cashgate.chobi.model.GetSet.getUserImage());
        } else {
            jsonObject.addProperty("to_user_id", userId);
            jsonObject.addProperty("to_user_name", userName);
            jsonObject.addProperty("to_user_image", com.cashgate.chobi.model.GetSet.getUserImage());
            jsonObject.addProperty("from_user_id", GetSet.getUserId());
            jsonObject.addProperty("from_user_name", GetSet.getUserName());
            jsonObject.addProperty("from_user_image", com.cashgate.chobi.model.GetSet.getUserImage());
        }
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
        Log.e(TAG_ZEGO_PUSHER, "pusher sendRequestAsCohost params: " + jsonObject);

        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        guestRequestedUsers.add(userId);
                        handView.setVisibility(GONE);
                        mlsTxt.setVisibility(GONE);
                        if (!from.equals("host")) {
                            //      handsJoinLay.setVisibility(GONE);
                        }
                        Log.e(TAG, "pusher sendRequestAsCohost onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher sendRequestAsCohost failure: " + t);
                    }
                });
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
     /*   if (id == R.id.handView) {

            App.preventMultipleClick(view);
            if (gemList!=null&&gemsList.size()<2) {
                if (!checkUserInRequestList(GetSet.getUserId())) {
                    if (!ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                        sendRequestAsCohost("viewer", GetSet.getUserName(), GetSet.getUserId(), "");
                    } else if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId())) {
                    } else {
                        mlsTxt.setText(getString(R.string.txt_multilive));
                    }
                } else {
                    Toast.makeText(getContext()) getString(R.string.already_request_received_from_this_host), Toast.LENGTH_SHORT).show();
                }
            }else{
                Toast.makeText(getContext()) "Room is already full!", Toast.LENGTH_SHORT).show();
            }

        } else*/
        if (id == R.id.btnHeart) {
            // sendLikeNew("mls");
//            sendLike();
        } else if (id == R.id.hostFollow) {
            App.preventMultipleClick(binding.header.hostFollow);
            getProfile(hostId, "host_profile_image");
        } /*else if (id == R.id.img_host_profile) {
            getProfile(hostId, "host_profile_image");
            // openFreindsProfileDialog(hostId,"hostprofile");
        } */ else if (id == R.id.live_menu) {
            if (!bottomSheetMenuDialog.isShowing()) {
                bottomSheetMenuDialog.show();
                showMainMenuOnly();
                if (!isHost) {
                    menuBinding.laySwitchMultilive.setVisibility(GONE);
                    menuBinding.laySwitchPklive.setVisibility(GONE);
                }
            }
        } else if (id == R.id.share) {
//            Intent intent = new Intent(Intent.ACTION_SEND);
//            intent.setType("text/plain");
//            intent.putExtra(Intent.EXTRA_TEXT, inviteSocketLink);
//            startActivity(Intent.createChooser(intent, getString(R.string.share_link)));

            String link = SITE_URL_NEW + "/stream_name/" + liveID;

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, link);

            startActivity(
                    Intent.createChooser(
                            intent,
                            getString(R.string.share_link)
                    )
            );


        }/*else if(id == R.id.mlsTxt){
            App.preventMultipleClick(view);
            if (gemList!=null&&gemList.size()<2) {
                if (!checkUserInRequestList(GetSet.getUserId())) {
                    if (!ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                        sendRequestAsCohost("viewer", GetSet.getUserName(), GetSet.getUserId(), "");
                    } else if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId())) {
                    } else {
                        mlsTxt.setText(getString(R.string.txt_multilive));
                    }
                } else {
                    Toast.makeText(getContext()) getString(R.string.already_request_received_from_this_host), Toast.LENGTH_SHORT).show();
                }
            }else{
                Toast.makeText(getContext()) "Room is already full!", Toast.LENGTH_SHORT).show();
            }
        }*/ else if (id == R.id.btnGift || id == R.id.btnGiftLay) {

            App.preventMultipleClick(view);
            //   Working flow in play store
          /*  Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    selected_userId_forGift = hostId;
                    selected_userName_forGift = publisherName;
                    openGiftDialog("", "");
                }
            }, 500);*/
            //new changes for gift multislection
            getStreamDetails(liveID, new StreamDetailsCallback() {
                @Override
                public void onResult(boolean success, StreamDetails details) {
                    if (success && details != null) {
                        // You can use the streamName here directly since it is already in this scope
                        Log.d("CALLER_LOG", "Stream name used in request: " + details.streamType);
                        typeforgift = details.streamType;
                        if(typeforgift.equals("single") || typeforgift.equals("1on1") || typeforgift.equals("2on2")){
                            Handler handler = new Handler(Looper.getMainLooper());
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    isViewTapped = false;
                                    selected_userId_forGift = hostId;
                                    selected_userName_forGift = publisherName;
                                    openGiftDialog("", "");
                                }
                            },500);
                        }
                        else if(typeforgift.equals("multiple")){
                            isViewTapped = false;
                            selected_userId_forGift = hostId;
                            selected_userName_forGift = publisherName;
                            //openGiftDialog("Multiple", "");
                            android.app.Activity act = getActivity();
                            if (act != null && isAdded()) {
                                act.runOnUiThread(() -> {
                                    if (!isAdded()) return;
                                    openGiftDialog("Multiple", "");
                                });
                            }
                        }

                    } else {
                        Log.e("CALLER_LOG", "Failed to fetch stream details");
                    }
                }
            });
            /*getStreamDetails(liveID, new StreamDetailsCallback() {
                @Override
                public void onResult(boolean success, StreamDetails details) {
                    if (success && details != null) {
                        // You can use the streamName here directly since it is already in this scope
                        Log.d("CALLER_LOG", "Stream name used in request: " + details.streamType);
                        typeforgift = details.streamType;
                        if(typeforgift.equals("single")){
                            Handler handler = new Handler(Looper.getMainLooper());
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    selected_userId_forGift = hostId;
                                    selected_userName_forGift = publisherName;
                                    openGiftDialog("", "");
                                }
                            },500);
                        }
                        else if(typeforgift.equals("multiple")){
                            GiftBottomSheetDialogForMulti dialog = new GiftBottomSheetDialogForMulti(gemList,selectedIds -> {
                                for (String userId : selectedIds) {
                                    Log.d("GiftSelection", "Selected user: " + userId);
                                }
                                gift_to_array = new JSONArray();

                                for (String userId : selectedIds) {
                                    for (StreamDetails.StreamCohost cohost : gemList) {
                                        if (cohost.getUserId().equals(userId)) {
                                            JSONObject obj = new JSONObject();
                                            try {
                                                obj.put("user_id", cohost.getUserId());
                                                obj.put("stream_name", liveID);
                                                gift_to_array.put(obj);
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                            break;
                                        }
                                    }
                                }

                                if(gift_to_array.length() > 0) {
                                    openGiftDialog("", "");
                                }else{
                                  Toast.makeText(context, getContext().getString(R.string.select_one_gifter),Toast.LENGTH_SHORT).show();
                                }
                            });
                            dialog.show(getParentFragmentManager(), "GiftBottomSheetDialog");
                        }
                        else if(typeforgift.equals("1on1") || typeforgift.equals("2on2")){
                            Log.e(TAG,"pkViewList : " + new Gson().toJson(pkViewList));
                            GiftBottomSheetDialogForPk dialog = new GiftBottomSheetDialogForPk(pkViewList, selectedIds -> {
                                for (String userId : selectedIds) {
                                    Log.d("GiftSelection", "Selected user: " + userId);
                                } //this is for string array, but in ios they used streamid also so, use below
                                gift_to_array = new JSONArray();
                                for (String userId : selectedIds) {
                                    for (StreamDetails cohost : pkViewList) {
                                        Log.d("GiftSelection", "cohost: " + new Gson().toJson(cohost));
                                        if (userId.equals(cohost.getPublisherId())) {
                                            JSONObject obj = new JSONObject();
                                            try {
                                                obj.put("user_id", userId);
                                                obj.put("stream_name", cohost.getName());
                                                gift_to_array.put(obj);
                                            } catch (JSONException e) {
                                                e.printStackTrace();
                                            }
                                            break;
                                        }
                                    }
                                }
                                if(gift_to_array.length() > 0) {
                                    openGiftDialog("", "");
                                }else{
                                    Toast.makeText(context, getContext().getString(R.string.select_one_gifter),Toast.LENGTH_SHORT).show();
                                }
                            });
                            dialog.show(getParentFragmentManager(), "GiftBottomSheetDialog");
                        }
                    } else {
                        Log.e("CALLER_LOG", "Failed to fetch stream details");
                    }
                }
            });*/
        } else if (id == R.id.btnSend) {
            if (TextUtils.isEmpty(edtMessage.getText())) {
                App.makeToast(getString(R.string.enter_your_message));
            } else {
                sendChat("", null);
            }
        } else if (id == R.id.img_close_) {
            if (isHost) {
                closeConfirmDialog(getString(R.string.stop_publish_description));
            } else {
                if (user_type.equalsIgnoreCase("viewer")) {
                    closeConfirmDialog();
                } else {
                    closeConfirmDialog(getString(R.string.really_want_exit));
                }
            }
        } else if (id == R.id.requestPkButton) { //todo need to change request bt
            App.preventMultipleClick(view);
            txtZoneSelection = "line";
            txtTimeSelection = "3";
            loadItem();
        }/*else if (id == R.id.pk_self_video_layout) {
            App.preventMultipleClick(view);
            StreamDetails tempDetails = pkViewList.get(0);
            Log.e(TAG,"tempdetails : " + new Gson().toJson(tempDetails));
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        isViewTapped = true;
                        selected_userId_forGift = tempDetails.getPublisherId();
                        selected_userName_forGift =  tempDetails.getPostedBy();
                        selected_userId_streamName = tempDetails.getName();
                        selected_userId_channelName = tempDetails.getName();
                        openGiftDialog("", "");
                    }
                }, 500);

        }*/else if (id == R.id.pk_other_video_layout) {
            App.preventMultipleClick(view);
            try{
                StreamDetails tempDetails = pkViewList.get(1);
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        isViewTapped = true;
                        selected_userId_forGift = tempDetails.getPublisherId();
                        selected_userName_forGift =  tempDetails.getPostedBy();
                        selected_userId_streamName = tempDetails.getName();
                        selected_userId_channelName = tempDetails.getName();
                        openGiftDialog("", "");
                    }
                }, 500);
            }catch (Exception e){
                e.printStackTrace();
            }

        }else if (id == R.id.pk_other_third_video_layout) {
            App.preventMultipleClick(view);
            try{
                StreamDetails tempDetails  = pkViewList.get(2);
                Handler handler = new Handler(Looper.getMainLooper());
                handler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        isViewTapped = true;
                        selected_userId_forGift = tempDetails.getPublisherId();
                        selected_userName_forGift =  tempDetails.getPostedBy();
                        selected_userId_streamName = tempDetails.getName();
                        selected_userId_channelName = tempDetails.getName();
                        openGiftDialog("", "");
                    }
                }, 500);
            }catch (Exception e){
                e.printStackTrace();
            }

        }else if (id == R.id.pk_other_fourth_video_layout) {
            App.preventMultipleClick(view);
            if (pkViewList != null) {
                StreamDetails tempDetails = null;

                // Safely get the 3rd or 4th item (index 2 or 3)
                if (pkViewList.size() > 3) {
                    tempDetails = pkViewList.get(3); // 4th element
                } else if (pkViewList.size() > 2) {
                    tempDetails = pkViewList.get(2); // 3rd element
                }

                if (tempDetails != null) {
                    StreamDetails finalTempDetails = tempDetails;
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        isViewTapped = true;
                        selected_userId_forGift = finalTempDetails.getPublisherId();
                        selected_userName_forGift = finalTempDetails.getPostedBy();
                        selected_userId_streamName = finalTempDetails.getName();
                        selected_userId_channelName = finalTempDetails.getName();
                        Log.e(TAG, "test4 : " + selected_userId_forGift + " test");
                        Log.e(TAG, "test4 : " + selected_userName_forGift + " test1");
                        openGiftDialog("", "");
                    }, 500);
                }
            }
        }
    }


    private boolean checkUserInRequestList(String user_id) {
        if (!roomRequestList.isEmpty()) {
            for (Map<String, String> map : roomRequestList) {
                if (map.get("user_id").equalsIgnoreCase(user_id)) {
                    return true;
                }
            }
        }
        return false;
    }

    private void openBottomLiveTimeSelectionDialog() {
        if (bottomZoneTimeSelectionDialog == null) {
            View bottomSheet = getLayoutInflater().inflate(R.layout.pk_battle_zone_selection, null);
            bottomZoneTimeSelectionDialog = new BottomSheetDialog(getContext(), R.style.Bottom_WhiteDialog); // Style here
            bottomZoneTimeSelectionDialog.setContentView(bottomSheet);
            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            layout_pk_zone_slection = bottomSheet.findViewById(R.id.layout_pk_zone_slection);
            layout_pk_zone_time_slection = bottomSheet.findViewById(R.id.layout_pk_zone_time_slection);
            layout_pk_zone_slection.setVisibility(GONE);
            layout_pk_zone_time_slection.setVisibility(VISIBLE);
            zoneTimeRV = bottomSheet.findViewById(R.id.zoneTimeRV);
            List<Map<String, String>> timeList = new ArrayList<>();
            timeList.addAll(AdminData.battle_durations);
            SimpleRecyclerViewAdapter adapter = new SimpleRecyclerViewAdapter(
                    requireContext(),
                    timeList,
                    (onCoHostClicked) (getContext()));
            zoneTimeRV.setLayoutManager(new LinearLayoutManager(requireContext(),
                    RecyclerView.VERTICAL, false));
            zoneTimeRV.setAdapter(adapter);
            adapter.notifyDataSetChanged();
        }

        if (!bottomZoneTimeSelectionDialog.isShowing()) {
            bottomZoneTimeSelectionDialog.show();
        }
    }

    private void loadItem() {

        /*bottomDialogForHost = new BottomSheetDialog(requireContext(),;
        View contentView = LayoutInflater.from(requireContext(),.inflate(R.layout.pk_layout_host_list, null);
        bottomDialogForHost.setContentView(contentView);
        recycler_streamers = bottomDialogForHost.view.findViewById(R.id.recycler_streamers);
        bottomDialogForHost.show();

        Call<StreamersList> call = apiInterface.getStreamersList(*//*GetSet.getToken(),*//* GetSet.getUserId(), liveID);
        call.enqueue(new Callback<StreamersList>() {
            @Override
            public void onResponse(Call<StreamersList> call, Response<StreamersList> response) {
                Log.e(TAG, new Gson().toJson(response.body()));
                if (response.isSuccessful()) {
                    if (response.body().getStatus().equals("true")) {
                        if (response.body().getResult().size() > 0) {
                            hostList = response.body().getResult();
                            hostAdapter = new HostAdapter(requireContext(), hostList);
                            linearLayoutManager = new LinearLayoutManager(requireContext(),;
                            recycler_streamers.setLayoutManager(linearLayoutManager);
                            recycler_streamers.setHasFixedSize(true);
                            recycler_streamers.setAdapter(hostAdapter);
                            hostAdapter.notifyDataSetChanged();

                        } else {
                            Toast.makeText(requireContext(), R.string.no_live_streams, Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<StreamersList> call, Throwable t) {
                Log.e(TAG, t.getMessage());
            }
        });
*/
       /* previously working fine, i was chanaged because of crash
         PkHostInviteBottomSheet.Companion.getInstance(
                requireContext(),
                getSupportFragmentManager(),
                liveID,
                hostList_updated,
                new Function1<StreamersList.Result, Unit>() {
                    @Override
                    public Unit invoke(StreamersList.Result result) {
                        return null;
                    }
                }, new Function1<StreamersList.Result, Unit>() {
                    @Override
                    public Unit invoke(StreamersList.Result result) {
                        sendPkInvite(result);
                        return null;
                    }
                }
        );*/

        PkHostInviteBottomSheet dialog = PkHostInviteBottomSheet.Companion.getInstance(
                liveID,
                hostList_updated
        );

        dialog.setListeners(
                result -> {
                    // onUserClicked
                    return null;
                },
                result -> {
                    sendPkInvite(result); // onInviteClicked
                    return null;
                }
        );

        dialog.show(getChildFragmentManager(), "PkHostInviteBottomSheet");


    }

    private void updatePKButton() {
//        PKService.PKRequest sendPKStartRequest = ZEGOLiveStreamingManager.getInstance().getSendPKStartRequest();
        PKService.PKBattleInfo pkInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
//        if (sendPKStartRequest == null) {
        if (pkInfo == null) {
            pkButton.setText("PK");
        } else {
            pkButton.setText("End PK");
        }
//        } else {
//            pkButton.setText("Cancel PK");
//        }
    }

    private void sendConfirmationToCohost(String userId, String userName, String status, String userType, String position) {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);

        if (status.equals("accept")) {
            jsonObject.addProperty(Constants.TAG_TYPE, Constants.TAG_HAND_RAISE_ACCEPT);
        } else {
            jsonObject.addProperty(Constants.TAG_TYPE, Constants.TAG_HAND_RAISE_REJECT);
        }
        jsonObject.addProperty(Constants.TAG_USER_ID, userId);
        jsonObject.addProperty(Constants.TAG_HOST_ID, hostId);
        jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        jsonObject.addProperty(Constants.USER_TYPE, userType);
        jsonObject.addProperty("pos", position);
        jsonObject.addProperty("from_user_id", GetSet.getUserId());
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
        if (!userType.equals("viewer")) {
            jsonObject.addProperty("to_user_id", hostId);
            jsonObject.addProperty("to_user_name", publisherName);
            jsonObject.addProperty("to_user_image", com.cashgate.chobi.model.GetSet.getUserImage());
        } else {
            jsonObject.addProperty("to_user_id", userId);
            jsonObject.addProperty("to_user_name", userName);
            jsonObject.addProperty("to_user_image", (isHost) ?
                    com.cashgate.chobi.model.GetSet.getUserImage() : hostImage);
        }

        Log.e(TAG_ZEGO_PUSHER, "pusher sendConfirmationToCohost params: " + jsonObject);

        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher sendConfirmationToCohost onResponse: " + response.body());

                        if (userType.equals("host") && status.equals("accept")) {
                            Log.e(TAG, "sendConfirmationToCohost: ::::::::1");
                            user_type = "cohost";
                            // binding.header.callBeautyBtn.setVisibility(VISIBLE);
                            // call_beauty_btn.setVisibility(VISIBLE);
                            if (ZEGOLiveStreamingManager.getInstance().isAudience(com.cashgate.chobi.model.GetSet.getUserId())) {
                                ZEGOSDKManager.getInstance().expressService.openCamera(true);
                                micStatus = true;
                                ZEGOSDKManager.getInstance().expressService.openMicrophone(true);
                                menuBinding.switchVideo.setChecked(false);
                                menuBinding.switchAudio.setChecked(false);
                                menuBinding.switchFlipCamera.setChecked(true);
                                ZEGOLiveStreamingManager.getInstance().startPublishingStream();
                                showBeauty();
                            }
                            unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                            subscribeStream("cohost", "sendConfirmationToCohost");
                            mlsTxt.setVisibility(GONE);
                            handView.setVisibility(GONE);
                            sendNewCohostJoin();
                        } else {

                            Log.e(TAG, "sendConfirmationToCohost: ::::::::2abilash");
                            ZEGOSDKUser cloudUser = ZEGOSDKManager.getInstance().expressService.getUser(userId);
                            if (cloudUser.userID != null) {
                                RoomRequest protocol = ZEGOSDKManager.getInstance().zimService.getRoomRequestBySenderID(cloudUser.userID);
                                if (!ZEGOSDKManager.getInstance().zimService.getMyReceivedRoomRequests().isEmpty()) {
                                    if (protocol != null) {
                                        if (status.equals("accept")) {
                                            ZEGOSDKManager.getInstance().zimService.acceptRoomRequest(protocol.requestID, new RoomRequestCallback() {
                                                @Override
                                                public void onRoomRequestSend(int errorCode, String requestID) {
                                                    Log.e(TAG, "onRoomRequestSend: :::::::::" + errorCode);
                                                }
                                            });
                                        } else {
                                            ZEGOSDKManager.getInstance().zimService.rejectRoomRequest(protocol.requestID, new RoomRequestCallback() {
                                                @Override
                                                public void onRoomRequestSend(int errorCode, String requestID) {

                                                }
                                            });
                                        }
                                    }

                                }
                            }

                        }

                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                getStreamInfo(liveID, "sendConfirmationToCohost");
                            }
                        }, 500);
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher sendConfirmationToCohost failure: " + t);
                    }
                });


    }


    public void sendNewCohostJoin() {
        JsonObject jsonObj = new JsonObject();

        jsonObj.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObj.addProperty("channel_name", "private-" + liveID);

        jsonObj.addProperty(Constants.TAG_TYPE, "newcohostjoin");
        jsonObj.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObj.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        jsonObj.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObj.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        jsonObj.addProperty("host_id", hostId);
        Log.e(TAG_ZEGO_PUSHER, "pusher  sendNewCohostJoin params: " + jsonObj);
        jsonObj.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());

        pusherService.sendMessagePusher(jsonObj).enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                Log.e(TAG, "pusher  sendNewCohostJoin onResponse: " + response.body());
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                Log.e(TAG, "pusher  sendNewCohostJoin failure: " + t);
            }
        });
    }

    private void addComment(HashMap<String, String> map) {
        isWelcomeMessageAdded = true;
//        previousItemCount = commentList.size();
//         previousItemCount = commentsAdapter.getItemCount();
        commentList.add(map);
        if (isCommentsScrolled) {
            showNewItemsCount();
        } else {
            commentsAdapter.notifyItemInserted(commentList.size() - 1);
            rv_comments.scrollToPosition(commentList.size() - 1);
        }
//        rv_comments.scrollToPosition(commentList.size() - 1);  //Commanded for new message bubble notification
    }

    private void addRoomRequestComment(HashMap<String, String> map) {
        Log.e("addRoomRequestComment", "addRoomRequestComment: "+ map);
        roomRequestList.add(map);
        if (roomRequestDialog != null && roomRequestDialog.isShowing()) {
        }
        if (!roomRequestList.isEmpty() && (isHost || GetSet.getUserId().equalsIgnoreCase(map.get(Constants.TAG_USER_ID))) && !isBattleStarted) {
            roomRequestLay.setVisibility(VISIBLE);
        } else {
            roomRequestLay.setVisibility(GONE);
        }
    }

    class CommentsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        public final int VIEW_TYPE_JOIN = 0;
        public final int VIEW_TYPE_TEXT = 1;
        public final int VIEW_TYPE_GIFT = 2;
        public final int VIEW_TYPE_COHOST_ACCEPT = 3;
        public final int VIEW_TYPE_COHOST_REJECT = 4;
        public final int VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT = 5;
        public final int VIEW_TYPE_WELCOME = 6;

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
                    case Constants.TAG_HAND_RAISE:
                        return VIEW_TYPE_COHOST_ACCEPT;
                    case Constants.TAG_HAND_RAISE_REJECT:
                        return VIEW_TYPE_COHOST_REJECT;
                    case Constants.TAG_HAND_RAISE_ACCEPT:
                        return VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT;
                    case "welcome":
                        return VIEW_TYPE_WELCOME;
                }
            }
            return VIEW_TYPE_TEXT;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_JOIN) {
                View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_item_user_join, parent,
                        false);
                return new JoiningViewHolder(itemView, MlsItemUserJoinBinding.bind(itemView));
            } else if (viewType == VIEW_TYPE_TEXT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_item_comment_multihost,
                        parent, false);
                return new MyViewHolder(view, MlsItemCommentMultihostBinding.bind(view));
            } else if (viewType == VIEW_TYPE_GIFT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_item_live_gift_multiguest,
                        parent, false);
                return new GiftViewHolder(view, MlsItemLiveGiftMultiguestBinding.bind(view));
            } else if (viewType == VIEW_TYPE_COHOST_ACCEPT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request,
                        parent, false);
                return new CohostRequestViewHolder(view, MlsLayoutCohostMessageRequestBinding.bind(view));
            } else if (viewType == VIEW_TYPE_COHOST_REJECT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request,
                        parent, false);
                return new CohostRequestRejectViewHolder(view, MlsLayoutCohostMessageRequestBinding.bind(view));
            } else if (viewType == VIEW_TYPE_COHOST_SUCCESSFULLY_ACCEPT) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_layout_cohost_message_request,
                        parent, false);
                return new CohostRequestAcceptSuccViewHolder(view, MlsLayoutCohostMessageRequestBinding.bind(view));
            } else if (viewType == VIEW_TYPE_WELCOME) {
                View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mls_item_comment_multihost,
                        parent, false);
                return new WelcomeViewHolder(view, MlsItemCommentMultihostBinding.bind(view));
            }
            return null;
        }

        @Override
        public void onBindViewHolder(final RecyclerView.ViewHolder viewHolder, int position) {
            if (viewHolder instanceof MyViewHolder) {
                final MyViewHolder holder = (MyViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                holder.setIsRecyclable(false);

                if (map.get(Constants.TAG_USER_ID).equals(hostId)) {
                    holder.textviewhost.setVisibility(VISIBLE);
                } else {
                    holder.textviewhost.setVisibility(GONE);
                }

                if(TextUtils.isEmpty(map.get("crown_url"))) {
                    if (map.get("user_level") != null && map.containsKey("user_level") && map.get("user_level") != "") {
                        holder.levelLay.setVisibility(VISIBLE);
                        holder.textlevel.setText("Lv." + map.get("user_level"));
                        int number = Integer.parseInt(map.get("user_level"));
                        String ficty_plus = map.get("text_color");
                        Log.d(TAG, "onBindViewHolder_ficty_plus: " + ficty_plus);
                        if (number >= 60) {
                            /*
                             * Paint paint = holder.txtMessage.getPaint();
                             * float width = paint.measureText(holder.txtMessage.getText().toString());
                             * Shader textShader = new LinearGradient(0f, 0f, width,
                             * holder.txtMessage.getTextSize(),
                             * new int[]{
                             * Color.parseColor("#D29F2C"),
                             * Color.parseColor("#EBD355"),
                             *
                             * }, null, Shader.TileMode.REPEAT);
                             * holder.txtMessage.getPaint().setShader(textShader);
                             * holder.txtUserName.getPaint().setShader(textShader);
                             */
                            String textColor = map.get("text_color"); // "0" to "5" or empty
                            Log.e(TAG, "textcolor : " + textColor);

                            Paint paint = holder.txtMessage.getPaint();
                            float width = paint.measureText(holder.txtMessage.getText().toString());

                            int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor);

                            Shader textShader = new LinearGradient(
                                    0f, 0f, width, holder.txtMessage.getTextSize(),
                                    colors, null, Shader.TileMode.REPEAT);

                            holder.txtMessage.getPaint().setShader(textShader);
                            holder.txtMessage.invalidate();

                            holder.txtUserName.getPaint().setShader(textShader);
                            holder.txtUserName.invalidate();

                            int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                            holder.img_lay.setVisibility(VISIBLE);
                            holder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_60));
                            // holder.img_commenter.setPadding(margin, margin, margin, margin);
                        } else if (number >= 40) {
                            Paint paint = holder.txtMessage.getPaint();
                            float width = paint.measureText(holder.txtMessage.getText().toString());
                            Shader textShader = new LinearGradient(0f, 0f, width, holder.txtMessage.getTextSize(),
                                    new int[]{
                                            Color.parseColor("#D29F2C"),
                                            Color.parseColor("#EBD355"),

                                    }, null, Shader.TileMode.REPEAT);
                            holder.txtMessage.getPaint().setShader(textShader);
                            holder.txtUserName.getPaint().setShader(textShader);

                            int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                            holder.img_lay.setVisibility(VISIBLE);
                            holder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_40));
                            // holder.img_commenter.setPadding(margin, margin, margin, margin);
                        }

                        if (map.get("user_level").equalsIgnoreCase("-1")) {
                            holder.levelLay.setVisibility(GONE);
                        } else {
                            holder.levelLay.setVisibility(VISIBLE);
                            Glide.with(requireContext())
                                    .load(Util.calculateTier(requireContext(),
                                            Integer.parseInt(map.get("user_level")), map.get("last_gifted_date"), false))
                                    .into(holder.levelIV);
                        }
                    } else {
                        holder.levelLay.setVisibility(GONE);
                    }
                }


                String textColor = map.get("text_color"); // "0" to "5" or empty
                Log.e(TAG, "textcolor : " + textColor);

                //  if(!textColor.isEmpty()) {
                if (!TextUtils.isEmpty(textColor)) {
                    Paint paint = holder.txtMessage.getPaint();
                    float width = paint.measureText(holder.txtMessage.getText().toString());

                    int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor);

                    Shader textShader = new LinearGradient(
                            0f, 0f, width, holder.txtMessage.getTextSize(),
                            colors, null, Shader.TileMode.REPEAT);

                    holder.txtMessage.getPaint().setShader(textShader);
                    holder.txtMessage.invalidate();

                    holder.txtUserName.getPaint().setShader(textShader);
                    holder.txtUserName.invalidate();
                }


                holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE));
                holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME));
                holder.itemLay.setVisibility(VISIBLE);

                if (map.containsKey("verified_user") && map.get("verified_user").equalsIgnoreCase("1")) {
                    holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0);
                } else {
                    holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }

                holder.txtUserName.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(view);
                        getProfile(map.get(Constants.TAG_USER_ID), "profile");
                    }
                });

                holder.img_commenter.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(view);
                        getProfile(map.get(Constants.TAG_USER_ID), "profile");
                    }
                });
                Glide.with(requireContext())
                        .load(map.get(Constants.TAG_USER_IMAGE))
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.img_commenter);
                Log.e("crown_url", "onBindViewHolder: "+ map.get("crown_url"));
                playGiftAnimation(map.get("crown_url"),holder.svgaImageView);
            }
            else if (viewHolder instanceof JoiningViewHolder) {
                final JoiningViewHolder joinViewHolder = (JoiningViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                joinViewHolder.setIsRecyclable(false);
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    joinViewHolder.txt_joined_text.setText("انضم");
                } else {
                    joinViewHolder.txt_joined_text.setText("Joined");
                }
                if (map.get("user_level") != null && map.get("user_level") != "") {
                    int number = Integer.parseInt(map.get("user_level"));
                    if (number >= 60) {

                        String textColor = map.get("text_color"); // "0" to "5" or empty
                        Log.e(TAG, "textcolor : " + textColor);

                        Paint paint = joinViewHolder.txt_joined_text.getPaint();
                        float width = paint.measureText(joinViewHolder.txt_joined_text.getText().toString());

                        int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor);

                        Shader textShader = new LinearGradient(
                                0f, 0f, width, joinViewHolder.txt_joined_text.getTextSize(),
                                colors, null, Shader.TileMode.REPEAT);
                        joinViewHolder.txt_joined_text.getPaint().setShader(textShader);
                        joinViewHolder.txt_joined_text.invalidate();

                        joinViewHolder.txtJoined.getPaint().setShader(textShader);
                        joinViewHolder.txtJoined.invalidate();

                    } else if (number >= 40) {
                        Paint paint = joinViewHolder.txt_joined_text.getPaint();
                        float width = paint.measureText(joinViewHolder.txt_joined_text.getText().toString());
                        Shader textShader = new LinearGradient(0f, 0f, width,
                                joinViewHolder.txt_joined_text.getTextSize(),
                                new int[] {
                                        Color.parseColor("#D29F2C"),
                                        Color.parseColor("#EBD355"),

                                }, null, Shader.TileMode.REPEAT);
                        joinViewHolder.txt_joined_text.getPaint().setShader(textShader);
                        joinViewHolder.txtJoined.getPaint().setShader(textShader);

                        /*
                         * int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                         * // joinViewHolder.img_lay.setVisibility(VISIBLE);
                         * joinViewHolder.img_lay.setBackground(getResources().getDrawable(R.drawable.
                         * level_40));
                         * joinViewHolder.img_viewer.setPadding(margin, margin, margin, margin);
                         */
                    }
                }

                String textColor = map.get("text_color"); // "0" to "5" or empty
                Log.e("colourtext", "textcolor : " + textColor);

                if(!textColor.isEmpty()) {
                    Paint paint = joinViewHolder.txt_joined_text.getPaint();
                    float width = paint.measureText(joinViewHolder.txt_joined_text.getText().toString());

                    int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor);

                    Shader textShader = new LinearGradient(
                            0f, 0f, width, joinViewHolder.txt_joined_text.getTextSize(),
                            colors, null, Shader.TileMode.REPEAT);
                    joinViewHolder.txt_joined_text.getPaint().setShader(textShader);
                    joinViewHolder.txt_joined_text.invalidate();

                    joinViewHolder.txtJoined.getPaint().setShader(textShader);
                    joinViewHolder.txtJoined.invalidate();
                }


                if (map.get("user_level") != null && map.containsKey("user_level") && map.get("user_level") != "") {
                    joinViewHolder.levelLay.setVisibility(VISIBLE);
                    joinViewHolder.textlevel.setText("Lv." + map.get("user_level"));

                    if (map.get("user_level").equalsIgnoreCase("-1")) {
                        joinViewHolder.levelLay.setVisibility(GONE);
                    } else {
                        joinViewHolder.levelLay.setVisibility(VISIBLE);
                        Glide.with(requireContext())
                                .load(Util.calculateTier(requireContext(),
                                        Integer.parseInt(map.get("user_level")), map.get("last_gifted_date"), false))
                                .into(joinViewHolder.levelIV);
                    }
                } else {
                    joinViewHolder.levelLay.setVisibility(GONE);
                }

                joinViewHolder.txtJoined.setText("@" + map.get(Constants.TAG_USER_NAME));
                joinViewHolder.itemLay.setVisibility(VISIBLE);

                if (map.containsKey("verified_user") && map.get("verified_user").equals("1")) {
                    joinViewHolder.txtJoined.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0);
                } else {
                    joinViewHolder.txtJoined.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }

                joinViewHolder.txtJoined.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(view);
                        getProfile(map.get(Constants.TAG_USER_ID), "profile");
                    }
                });

            }
            else if (viewHolder instanceof GiftViewHolder) {

                final GiftViewHolder holder = (GiftViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                String ficty_plus = map.get(
                        "text_color");
                Log.d(TAG, "onBindViewHolder_ficty_plus: " + ficty_plus);
                holder.setIsRecyclable(false);
                Glide.with(requireContext())
                        .load(AdminData.mediaURL + map.get(Constants.TAG_GIFT_ICON))
                        .error(R.drawable.gift)
                        .placeholder(R.drawable.gift)
                        .into(holder.giftImage);

                if (LocaleManager.isRTL()) {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, 5));
                } else {
                    holder.giftImage.setTranslationX(AppUtils.dpToPx(context, -5));
                }

                Glide.with(requireContext())
                        .load(map.get(Constants.TAG_USER_IMAGE))
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.img_commenter);
                Log.e("crown_url", "onBindViewHolder: "+ map.get("crown_url"));
                playGiftAnimation(map.get("crown_url"),holder.svgaImageView);
                String userName = "@" + map.get(Constants.TAG_USER_NAME) + " ";
                String giftTitle = "\"" + map.get(Constants.TAG_GIFT_TITLE) + "\"";
                String content = "";
                String count = map.get("gift_count");
                SpannableString word2 = new SpannableString(map.get("selected_user_name"));
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    if (count.equals("1")) {
                        content = " أرسل أ " + giftTitle + " هدية ل " + map.get("selected_user_name");
                    } else {
                        content = " أرسل أ " + count + " x " + giftTitle + " هدية ل " + map.get("selected_user_name");
                    }
                } else {
                    content = "" + getString(R.string.text_sent) + " " + count + " x " + giftTitle + " "
                            + getString(R.string.text_gift_to) + " " + map.get("selected_user_name");
                }
                Shader textShader = null;
                int number = Integer.parseInt(map.get("user_level"));
                Log.e(TAG, "TESTGIFT : " + number + "hi");

                if(TextUtils.isEmpty(map.get("crown_url"))) {
                    if (number >= 60) {
                        /*
                         * Log.e(TAG, "TESTGIFT : " + number + "hi 60");
                         * Paint paint = holder.txtUserName.getPaint();
                         * float width = paint.measureText(holder.txtUserName.getText().toString());
                         * textShader = new LinearGradient(0f, 0f, width,
                         * holder.txtUserName.getTextSize(),
                         * new int[]{
                         * Color.parseColor("#D29F2C"),
                         * Color.parseColor("#EBD355"),
                         *
                         * }, null, Shader.TileMode.REPEAT);
                         * holder.txtUserName.getPaint().setShader(textShader);
                         * holder.txtGiftName.getPaint().setShader(textShader);
                         */

                        String textColor = map.get("text_color"); // "0" to "5"

                        Paint paint = holder.txtUserName.getPaint();
                        float width = paint.measureText(holder.txtUserName.getText().toString());

                        int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor);

                        textShader = new LinearGradient(
                                0f, 0f, width, holder.txtUserName.getTextSize(),
                                colors, null, Shader.TileMode.REPEAT);

                        holder.txtGiftName.getPaint().setShader(textShader);
                        holder.txtGiftName.invalidate();

                        holder.txtUserName.getPaint().setShader(textShader);
                        holder.txtUserName.invalidate();

                        int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                        // holder.img_lay.setVisibility(VISIBLE);
                        holder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_60));
                        holder.img_commenter.setPadding(margin, margin, margin, margin);
                    } else if (number >= 40) {
                        Log.e(TAG, "TESTGIFT : " + number + "hi 40");
                        String textColor40 = map.get("text_color");
                        int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor40);
                        Paint paint = holder.txtUserName.getPaint();
                        float width = paint.measureText(holder.txtUserName.getText().toString());
                        textShader = new LinearGradient(0f, 0f, width, holder.txtUserName.getTextSize(),
                                colors40, null, Shader.TileMode.REPEAT);
                        holder.txtUserName.getPaint().setShader(textShader);
                        holder.txtGiftName.getPaint().setShader(textShader);

                        int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                        // holder.img_lay.setVisibility(VISIBLE);
                        holder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_40));
                        holder.img_commenter.setPadding(margin, margin, margin, margin);
                    }
                }


                String textColor40 = map.get("text_color");

                if(!textColor40.isEmpty()) {
                    int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor40);
                    Paint paint = holder.txtUserName.getPaint();
                    float width = paint.measureText(holder.txtUserName.getText().toString());
                    textShader = new LinearGradient(0f, 0f, width, holder.txtUserName.getTextSize(),
                            colors40, null, Shader.TileMode.REPEAT);
                    holder.txtUserName.getPaint().setShader(textShader);
                    holder.txtGiftName.getPaint().setShader(textShader);
                }

                holder.txtUserName.setText(userName);
                holder.txtGiftName.setText(content);
                holder.giftLay.setVisibility(VISIBLE);
                if (map.get("user_level") != null && map.containsKey("user_level") && map.get("user_level") != "") {
                    holder.levelLay.setVisibility(VISIBLE);
                    holder.textlevel.setText("Lv." + map.get("user_level"));

                    if (map.get("user_level").equalsIgnoreCase("-1")) {
                        holder.levelLay.setVisibility(GONE);
                    } else {
                        holder.levelLay.setVisibility(VISIBLE);
                        Glide.with(requireContext())
                                .load(Util.calculateTier(requireContext(),
                                        Integer.parseInt(map.get("user_level")), map.get("last_gifted_date"), false))
                                .into(holder.levelIV);
                    }
                } else {
                    holder.levelLay.setVisibility(GONE);
                }



                String textColor= map.get("text_color");
                if(!textColor40.isEmpty()) {
                    int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor40);
                    holder.txtUserName.getPaint().setShader(textShader);
                }

                if (map.containsKey("verified_user") && map.get("verified_user").equals("1")) {
                    holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0);
                } else {
                    holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                }
                holder.img_commenter.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        App.preventMultipleClick(v);
                        getProfile(map.get(Constants.TAG_USER_ID), "profile");
                    }
                });

                holder.txtUserName.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        App.preventMultipleClick(v);
                        getProfile(map.get(Constants.TAG_USER_ID), "profile");
                    }
                });

                holder.txtGiftName.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        App.preventMultipleClick(v);
                        getProfile(map.get(Constants.TAG_GIFT_TO), "profile");
                    }
                });

            }
            else if (viewHolder instanceof CohostRequestViewHolder) {

                // if user_type - host (host send a request)
                final CohostRequestViewHolder cohostViewHolder = (CohostRequestViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);

                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    cohostViewHolder.txt_content.setText(
                            " أرسل طلبًا لتكون في " + (map.get("user_type").equalsIgnoreCase("host") ? publisherName
                                    : map.get(Constants.TAG_USER_NAME)) + " فيديو مباشر ");
                    cohostViewHolder.txt_request_to_join.setText("طلب الانضمام");
                } else {
                    cohostViewHolder.txt_content.setText(/* " " + getString(R.string.text_send_request) + */ map
                            .get("user_type").equalsIgnoreCase("host") ? publisherName
                            : map.get(Constants.TAG_USER_NAME) + " " + getString(R.string.text_live_video));
                }
                cohostViewHolder.itemLay.setVisibility(VISIBLE);
                if (map.get("user_type").equalsIgnoreCase("host")) {
                    cohostViewHolder.txtUserName.setText(publisherName + "");
                } else {
                    cohostViewHolder.txtUserName.setText(map.get(Constants.TAG_USER_NAME));
                }

                cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(view);
                        getProfile(map.get(Constants.TAG_USER_ID), "profile");
                        // openFreindsProfileDialog(map.get("user_id"),"cohostViewHolder2");
                    }
                });

                Glide.with(requireContext()).load(map.get(Constants.TAG_USER_IMAGE))
                        .placeholder(R.mipmap.ic_launcher).error(R.mipmap.ic_launcher)
                        .into(cohostViewHolder.likedImage);

                Shader textShader = null;
                int number = Integer.parseInt(map.get("user_level"));
                if (number >= 60) {
                    String textColor60 = map.get("text_color");
                    int[] colors60 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor60);
                    Paint paint = cohostViewHolder.txtUserName.getPaint();
                    float width = paint.measureText(cohostViewHolder.txtUserName.getText()
                            .toString());
                    textShader = new LinearGradient(0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                            colors60, null, Shader.TileMode.REPEAT);
                    cohostViewHolder.txtUserName.getPaint().setShader(textShader);

                    int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                    // holder.img_lay.setVisibility(VISIBLE);
                    cohostViewHolder.imgLay.setBackground(getResources().getDrawable(R.drawable.level_60));
                    cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin);
                } else if (number >= 40) {
                    String textColor40 = map.get("text_color");
                    int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor40);
                    Paint paint = cohostViewHolder.txtUserName.getPaint();
                    float width = paint.measureText(cohostViewHolder.txtUserName.getText()
                            .toString());
                    textShader = new LinearGradient(0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                            colors40, null, Shader.TileMode.REPEAT);
                    cohostViewHolder.txtUserName.getPaint().setShader(textShader);

                    int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                    // holder.img_lay.setVisibility(VISIBLE);
                    cohostViewHolder.imgLay.setBackground(getResources().getDrawable(R.drawable.level_40));
                    cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin);
                }

                cohostViewHolder.txt_request_to_join.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(view);
                        // Accepted
                        // Rejected
                        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                            Log.e(TAG, "test : " + cohostViewHolder.txt_request_to_join.getText().toString());
                            if (cohostViewHolder.txt_request_to_join.getText().toString().equalsIgnoreCase("قبلت")) {
                                // nothing to show
                            } else if (cohostViewHolder.txt_request_to_join.getText().toString()
                                    .equalsIgnoreCase("مرفوض")) {
                                // nothing to show
                            } else {

                                bottomDialogAccept = new BottomSheetDialog(requireContext(),
                                        R.style.Bottom_HashTagDialog);

                                // passing a layout file for our bottom sheet dialog.
                                View bottomSheet = LayoutInflater.from(requireContext())
                                        .inflate(R.layout.mls_layout_cohost_accept_reject, null);

                                // passing our layout file to our bottom sheet dialo
                                bottomDialogAccept.setContentView(bottomSheet);
                                bottomDialogAccept.show();
                                RoundedImageView likedImage = bottomSheet
                                        .<RoundedImageView>findViewById(R.id.likedImage);
                                TextView txt_name = bottomSheet.<TextView>findViewById(R.id.txt_name);
                                TextView txt_accept = bottomSheet.<TextView>findViewById(R.id.txt_accept);
                                TextView txt_cancel = bottomSheet.<TextView>findViewById(R.id.txt_cancel);
                                TextView text_req_tojoin = bottomSheet.<TextView>findViewById(R.id.text_req_tojoin);

                                Glide.with(requireContext()).load(map.get(Constants.TAG_USER_IMAGE))
                                        .apply(RequestOptions.circleCropTransform())
                                        .thumbnail(0.5f)
                                        .placeholder(R.mipmap.ic_launcher)
                                        .error(R.mipmap.ic_launcher)
                                        .transition(new DrawableTransitionOptions().crossFade())
                                        .into(likedImage);

                                text_req_tojoin.setText("طلب الانضمام");
                                txt_accept.setText("يقبل");
                                txt_cancel.setText("يلغي");
                                txt_name.setText(map.get(Constants.TAG_USER_NAME));

                                txt_cancel.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        App.preventMultipleClick(view);
                                        if (checkUserOnline(map.get("user_id"))) {
                                            bottomDialogAccept.dismiss();
                                            notifyDataSetChanged();
                                            sendConfirmationToCohost(map.get("user_id"),
                                                    map.get(Constants.TAG_USER_NAME), "reject",
                                                    map.get(Constants.USER_TYPE), position + "");
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                        } else {
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                            bottomDialogAccept.dismiss();
                                            Toast.makeText(requireContext(), "User went offline!",
                                                    Toast.LENGTH_SHORT).show();
                                        }

                                    }
                                });

                                txt_accept.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        App.preventMultipleClick(view);
                                        if (checkUserOnline(map.get("user_id"))) {
                                            bottomDialogAccept.dismiss();
                                            notifyDataSetChanged();
                                            sendConfirmationToCohost(map.get("user_id"),
                                                    map.get(Constants.TAG_USER_NAME), "accept",
                                                    map.get(Constants.USER_TYPE), position + "");
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                        } else {
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                            bottomDialogAccept.dismiss();
                                            Toast.makeText(requireContext(), "User went offline!",
                                                    Toast.LENGTH_SHORT).show();
                                        }

                                    }
                                });

                            }
                        } else {

                            Log.e(TAG, "test : " + cohostViewHolder.txt_request_to_join.getText().toString());
                            if (cohostViewHolder.txt_request_to_join.getText().toString()
                                    .equalsIgnoreCase(getString(R.string.text_accepted))) {
                                // nothing to show
                            } else if (cohostViewHolder.txt_request_to_join.getText().toString()
                                    .equalsIgnoreCase(getString(R.string.text_rejected))) {
                                // nothing to show
                            } else {

                                bottomDialogAccept = new BottomSheetDialog(requireContext(),
                                        R.style.Bottom_HashTagDialog);

                                // passing a layout file for our bottom sheet dialog.
                                View bottomSheet = LayoutInflater.from(requireContext())
                                        .inflate(R.layout.mls_layout_cohost_accept_reject, null);

                                // passing our layout file to our bottom sheet dialog.
                                bottomDialogAccept.setContentView(bottomSheet);
                                bottomDialogAccept.show();
                                RoundedImageView likedImage = bottomSheet
                                        .<RoundedImageView>findViewById(R.id.likedImage);
                                TextView txt_name = bottomSheet.<TextView>findViewById(R.id.txt_name);
                                TextView txt_accept = bottomSheet.<TextView>findViewById(R.id.txt_accept);
                                TextView txt_cancel = bottomSheet.<TextView>findViewById(R.id.txt_cancel);

                                Glide.with(requireContext()).load(map.get(Constants.TAG_USER_IMAGE))
                                        .apply(RequestOptions.circleCropTransform())
                                        .thumbnail(0.5f)
                                        .placeholder(R.mipmap.ic_launcher)
                                        .error(R.mipmap.ic_launcher)
                                        .transition(new DrawableTransitionOptions().crossFade())
                                        .into(likedImage);

                                txt_name.setText(map.get(Constants.TAG_USER_NAME));

                                txt_cancel.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        App.preventMultipleClick(view);
                                        if (checkUserOnline(map.get("user_id"))) {
                                            bottomDialogAccept.dismiss();
                                            notifyDataSetChanged();
                                            sendConfirmationToCohost(map.get("user_id"),
                                                    map.get(Constants.TAG_USER_NAME), "reject",
                                                    map.get(Constants.USER_TYPE), position + "");
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                        } else {
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                            bottomDialogAccept.dismiss();
                                            Toast.makeText(requireContext(), "User went offline!",
                                                    Toast.LENGTH_SHORT).show();
                                        }

                                    }
                                });

                                txt_accept.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        App.preventMultipleClick(view);

                                        if (checkUserOnline(map.get("user_id"))) {
                                            bottomDialogAccept.dismiss();
                                            notifyDataSetChanged();
                                            sendConfirmationToCohost(map.get("user_id"),
                                                    map.get(Constants.TAG_USER_NAME), "accept",
                                                    map.get(Constants.USER_TYPE), position + "");
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                        } else {
                                            bottomDialogAccept.dismiss();
                                            commentList.remove(map);
                                            notifyItemRemoved(position);
                                            Toast.makeText(requireContext(), "User went offline!",
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                });
                            }
                        }
                    }
                });

            } else if (viewHolder instanceof CohostRequestRejectViewHolder) {
                final CohostRequestRejectViewHolder cohostViewHolder = (CohostRequestRejectViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                cohostViewHolder.txt_request_to_join.setVisibility(GONE);
                cohostViewHolder.img_lay.setVisibility(GONE);
                if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                    cohostViewHolder.txt_content
                            .setText(/* map.get(Constants.TAG_USER_NAME) */ map.get("user_name") + " رفض طلبك ");
                } else {
                    cohostViewHolder.txt_content.setText(/* map.get(Constants.TAG_USER_NAME) */map.get("user_name")
                            + " " + getString(R.string.text_rejected_your_request));
                }
                cohostViewHolder.txtUserName.setText(map.get(Constants.TAG_USER_NAME));
                cohostViewHolder.itemLay.setVisibility(VISIBLE);

                cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {

                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(view);
                        getProfile(hostId, "profile");
                    }
                });

                Glide.with(context).load(map.get(Constants.TAG_USER_IMAGE)).placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher).into(cohostViewHolder.likedImage);

                Shader textShader = null;
                int number = Integer.parseInt(map.get("user_level"));
                if (number >= 60) {
                    String textColor60 = map.get("text_color");
                    int[] colors60 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor60);
                    Paint paint = cohostViewHolder.txtUserName.getPaint();
                    float width = paint.measureText(cohostViewHolder.txtUserName.getText()
                            .toString());
                    textShader = new LinearGradient(0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                            colors60, null, Shader.TileMode.REPEAT);
                    cohostViewHolder.txtUserName.getPaint().setShader(textShader);

                    int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                    // holder.img_lay.setVisibility(VISIBLE);
                    cohostViewHolder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_60));
                    cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin);
                } else if (number >= 40) {
                    String textColor40 = map.get("text_color");
                    int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor40);
                    Paint paint = cohostViewHolder.txtUserName.getPaint();
                    float width = paint.measureText(cohostViewHolder.txtUserName.getText()
                            .toString());
                    textShader = new LinearGradient(0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                            colors40, null, Shader.TileMode.REPEAT);
                    cohostViewHolder.txtUserName.getPaint().setShader(textShader);

                    int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                    // holder.img_lay.setVisibility(VISIBLE);
                    cohostViewHolder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_40));
                    cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin);
                }
            } else if (viewHolder instanceof CohostRequestAcceptSuccViewHolder) {
                final CohostRequestAcceptSuccViewHolder cohostViewHolder = (CohostRequestAcceptSuccViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);
                cohostViewHolder.txt_request_to_join.setVisibility(GONE);
                cohostViewHolder.txtUserName.setText(map.get(Constants.TAG_USER_NAME));
                cohostViewHolder.img_lay.setVisibility(GONE);
                cohostViewHolder.itemLay.setVisibility(VISIBLE);
                if (LocaleManager.isRTL()) {

                    cohostViewHolder.txt_content
                            .setText(/* map.get(Constants.TAG_USER_NAME) *//* publisherName */ map.get("user_name")
                                    + " قبل طلبك ");

                } else {
                    cohostViewHolder.txt_content
                            .setText(/* map.get(Constants.TAG_USER_NAME) *//* publisherName */map.get("user_name") + " "
                                    + getString(R.string.text_accepted_your_request));

                }
                cohostViewHolder.txt_content.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        App.preventMultipleClick(view);
                        getProfile(hostId, "profile");

                    }
                });
                Glide.with(context)
                        .load(map.get(Constants.TAG_USER_IMAGE))
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(cohostViewHolder.likedImage);

                Shader textShader = null;
                int number = Integer.parseInt(map.get("user_level"));
                if (number >= 60) {
                    String textColor60 = map.get("text_color");
                    int[] colors60 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor60);
                    Paint paint = cohostViewHolder.txtUserName.getPaint();
                    float width = paint.measureText(cohostViewHolder.txtUserName.getText().toString());
                    textShader = new LinearGradient(0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                            colors60, null, Shader.TileMode.REPEAT);
                    cohostViewHolder.txtUserName.getPaint().setShader(textShader);

                    int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                    // holder.img_lay.setVisibility(VISIBLE);
                    cohostViewHolder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_60));
                    cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin);
                } else if (number >= 40) {
                    String textColor40 = map.get("text_color");
                    int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor40);
                    Paint paint = cohostViewHolder.txtUserName.getPaint();
                    float width = paint.measureText(cohostViewHolder.txtUserName.getText().toString());
                    textShader = new LinearGradient(0f, 0f, width, cohostViewHolder.txtUserName.getTextSize(),
                            colors40, null, Shader.TileMode.REPEAT);
                    cohostViewHolder.txtUserName.getPaint().setShader(textShader);

                    int margin = (int) getResources().getDimension(R.dimen.overlap_img);
                    // holder.img_lay.setVisibility(VISIBLE);
                    cohostViewHolder.img_lay.setBackground(getResources().getDrawable(R.drawable.level_40));
                    cohostViewHolder.likedImage.setPadding(margin, margin, margin, margin);
                }
            } else if (viewHolder instanceof WelcomeViewHolder) {
                final WelcomeViewHolder holder = (WelcomeViewHolder) viewHolder;
                final HashMap<String, String> map = commentList.get(position);

                holder.textviewhost.setVisibility(GONE);
                holder.levelLay.setVisibility(GONE);
                holder.txtMessage.setText(map.get(Constants.TAG_MESSAGE) + "\n");
                holder.txtUserName.setText("@" + map.get(Constants.TAG_USER_NAME));
                holder.itemLay.setVisibility(VISIBLE);
                holder.txtUserName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
                Glide.with(requireContext())
                        .load(R.mipmap.ic_launcher)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(holder.img_commenter);
            }
        }

        public class JoiningViewHolder extends RecyclerView.ViewHolder {
            TextView txtJoined;
            LinearLayout itemLay, levelLay;
            ImageView levelIV;
            TextView txt_joined_text, textlevel;
            // RoundedImageView img_viewer;

            // RelativeLayout img_lay;

            public JoiningViewHolder(View view, @NonNull MlsItemUserJoinBinding bind) {
                super(view);
                txtJoined = view.<TextView>findViewById(R.id.txtJoined);
                itemLay = view.<LinearLayout>findViewById(R.id.itemLay);
                txt_joined_text = view.<TextView>findViewById(R.id.txt_joined_text);
                // img_viewer = view.findViewById(R.id.img_viewer);
                levelLay = view.<LinearLayout>findViewById(R.id.levelLay);
                textlevel = view.<TextView>findViewById(R.id.textLevel);
                levelIV = view.<ImageView>findViewById(R.id.levelIV);
                // img_lay = view.findViewById(R.id.img_lay);

            }
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {

            TextView txtUserName;

            TextView txtMessage;

            TextView textviewhost;

            RelativeLayout itemLay;

            RoundedImageView img_commenter;

            SVGAImageView svgaImageView;

            TextView textlevel;

            ImageView levelIV;

            LinearLayout levelLay;

            RelativeLayout img_lay;

            public MyViewHolder(View view, @NonNull MlsItemCommentMultihostBinding bind) {
                super(view);
                txtUserName = bind.txtUserName;
                txtMessage = bind.txtMessage;
                textviewhost = bind.textviewhost;
                textlevel = bind.textLevel;
                levelIV = bind.levelIV;
                levelLay = bind.levelLay;
                img_lay = bind.imgLay;
                img_commenter = bind.imgCommenter;
                itemLay = bind.itemLay;
                svgaImageView =bind.svgaCommenter;
            }
        }

        public class WelcomeViewHolder extends RecyclerView.ViewHolder {
            TextView txtUserName;
            TextView txtMessage;
            TextView textviewhost;
            RelativeLayout itemLay;
            RoundedImageView img_commenter;
            TextView textlevel;
            ImageView levelIV;
            LinearLayout levelLay;

            public WelcomeViewHolder(View view, @NonNull MlsItemCommentMultihostBinding bind) {
                super(view);
                txtUserName = bind.txtUserName;
                txtMessage = bind.txtMessage;
                textviewhost = bind.textviewhost;
                img_commenter = bind.imgCommenter;
                textlevel = bind.textLevel;
                levelIV = bind.levelIV;
                levelLay = bind.levelLay;
                itemLay = bind.itemLay;
            }
        }

        public class GiftViewHolder extends RecyclerView.ViewHolder {

            TextView txtGiftName;

            TextView txtUserName;

            ImageView giftImage;
            SVGAImageView svgaImageView;
            LinearLayout giftLay;

            RoundedImageView img_commenter;

            TextView textlevel;

            ImageView levelIV;

            LinearLayout levelLay;

            RelativeLayout img_lay;

            public GiftViewHolder(View view, @NonNull MlsItemLiveGiftMultiguestBinding bind) {
                super(view);
                txtUserName = bind.txtUserName;
                txtGiftName = bind.txtGiftName;
                giftImage = bind.giftImage;
                giftLay = bind.giftLay;
                img_commenter = bind.imgCommenter;
                textlevel = bind.textLevel;
                levelIV = bind.levelIV;
                levelLay = bind.levelLay;
                img_lay = bind.imgLay;
                svgaImageView =bind.svgaCommenter;
            }
        }

        public class CohostRequestViewHolder extends RecyclerView.ViewHolder {

            TextView txt_content;

            TextView txt_request_to_join;

            LinearLayout itemLay;

            RoundedImageView likedImage;

            TextView txtUserName;

            RelativeLayout imgLay;

            public CohostRequestViewHolder(View view, @NonNull MlsLayoutCohostMessageRequestBinding bind) {
                super(view);
                txtUserName = bind.txtUserName;
                txt_content = bind.txtContent;
                txt_request_to_join = bind.txtRequestToJoin;
                itemLay = bind.itemLay;
                likedImage = bind.likedImage;
                imgLay = bind.imgLay;
            }
        }

        public class CohostRequestRejectViewHolder extends RecyclerView.ViewHolder {

            TextView txt_content;

            TextView txt_request_to_join;

            RelativeLayout img_lay;

            LinearLayout itemLay;

            RoundedImageView likedImage;

            TextView txtUserName;

            public CohostRequestRejectViewHolder(View view, @NonNull MlsLayoutCohostMessageRequestBinding bind) {
                super(view);
                txtUserName = bind.txtUserName;
                txt_content = bind.txtContent;
                img_lay = bind.imgLay;
                txt_request_to_join = bind.txtRequestToJoin;
                itemLay = bind.itemLay;
                likedImage = bind.likedImage;
            }
        }

        public class CohostRequestAcceptSuccViewHolder extends RecyclerView.ViewHolder {

            TextView txt_content;

            TextView txt_request_to_join;

            LinearLayout itemLay;

            RelativeLayout img_lay;

            RoundedImageView likedImage;

            TextView txtUserName;

            public CohostRequestAcceptSuccViewHolder(View view, @NonNull MlsLayoutCohostMessageRequestBinding bind) {
                super(view);
                txtUserName = bind.txtUserName;
                txt_content = bind.txtContent;
                img_lay = bind.imgLay;
                txt_request_to_join = bind.txtRequestToJoin;
                itemLay = bind.itemLay;
                likedImage = bind.likedImage;
            }
        }
    }
    Boolean commentsfrom = false;

    public void openFreindsProfileDialog(String userId, String from) {

        Log.e(TAG, "openFreindsProfileDialog: ::::::::::" + from);
        //  if (bottomDialogForFollowerProfile == null) {
        View bottomSheet = getLayoutInflater().inflate(R.layout.mls_bottomsheet_follower_profile, null);
        bottomDialogForFollowerProfile = new BottomSheetDialog(requireContext(), R.style.Bottom_HashTagDialog); // Style here
        bottomDialogForFollowerProfile.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;

        otherProfileImage = bottomSheet.findViewById(R.id.profileImage);
        btn_follow_status = bottomSheet.findViewById(R.id.btn_follow_status);
        txtName = bottomSheet.findViewById(R.id.txtName);
        txtId = bottomSheet.findViewById(R.id.txtId);
        txtFollowersCount = bottomSheet.findViewById(R.id.txtFollowersCount);
        txtFollowingsCount = bottomSheet.findViewById(R.id.txtFollowingsCount);

        ProfileRequest request = new ProfileRequest();
        request.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
        request.setProfileId(userId);
        Call<ProfileResponse> call = apiInterfaceforProfile.getProfile(request);

        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                try {
                    ProfileResponse profile = response.body();
                    if (profile.getStatus().equals(Constants.TAG_TRUE)) {

                        Glide.with(requireContext())
                                .load(profile.getUserImage())
                                .error(R.drawable.default_profile_image)
                                .into(otherProfileImage);

                        txtId.setText(AppUtils.formatWord(profile.getBio()));
                        txtName.setText(profile.getName());
                        txtFollowersCount.setText("" + profile.getFollowers());
                        txtFollowingsCount.setText("" + profile.getFollowings());

                        // "follow": "false",
                        //if follow equals to false means, need to show "follow"
                        if (profile.getFollow().equals(Constants.TAG_TRUE)) {
                            btn_follow_status.setText(getString(R.string.unfollow));
                            btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_white));
                            btn_follow_status.setTextColor(getResources().getColor(R.color.colorPrimaryTexts));
                        } else {
                            btn_follow_status.setText(getString(R.string.follow));
                            btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_primary));
                            btn_follow_status.setTextColor(getResources().getColor(R.color.white));
                        }

                        btn_follow_status.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                if (profile.getBlockedByMe().equals(Constants.TAG_TRUE)) {
                                    App.makeToast(getString(R.string.unblock_follow_description));
                                } else {
                                    App.preventMultipleClick(btn_follow_status);
                                    commentsfrom = true;
                                    followUnFollowUser(userId, profile, bottomDialogForFollowerProfile, "");
                                }
                            }
                        });

                        if (!userId.equalsIgnoreCase(GetSet.getUserId())) {
                            if (!bottomDialogForFollowerProfile.isShowing()) {
                                bottomDialogForFollowerProfile.show();
                            }
                        }
                    } else {

                    }
                } catch (NullPointerException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
            }
        });

    }

    private void followUnFollowUser(String partnerId, ProfileResponse profileResponse, BottomSheetDialog bottomDialog, String from) {
        if (NetworkReceiver.isConnected()) {
            FollowRequest followRequest = new FollowRequest();
            followRequest.setUserId(partnerId);
            followRequest.setFollowerId(GetSet.getUserId());
            if (profileResponse.getFollow().equals(Constants.TAG_TRUE)) {
                followRequest.setType(Constants.TAG_UNFOLLOW_USER);
            } else {
                followRequest.setType(Constants.TAG_FOLLOW_USER);
            }
            Call<FollowResponse> call = apiInterface.followUser(followRequest);
            call.enqueue(new Callback<FollowResponse>() {
                @Override
                public void onResponse(Call<FollowResponse> call, Response<FollowResponse> response) {
                    if (!isAdded()) {
                        return;
                    }
                    try {
                        FollowResponse followResponse = response.body();
                        Log.e(TAG, "FollowUnFollowResponse" + new Gson().toJson(profileResponse));
                        if (followResponse != null
                                && Constants.TAG_TRUE.equals(followResponse.getStatus())) {
                            if (bottomDialog != null && bottomDialog.isShowing()) {
                                bottomDialog.dismiss();
                            }
                            if (followRequest.getType().equals(Constants.TAG_FOLLOW_USER)) {
                                profileResponse.setFollow("" + Constants.TAG_TRUE);

                                if (commentsfrom) {
                                    btn_follow_status.setText(getString(R.string.unfollow));
                                    btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_white));
                                    btn_follow_status.setTextColor(getResources().getColor(R.color.colorPrimaryTexts));

                                } else {
                                    followBtn.setText(getString(R.string.unfollow));
                                    commentsfrom = false;
                                }

                            } else {
                                profileResponse.setFollow("" + Constants.TAG_FALSE);
                                if (commentsfrom) {
                                    btn_follow_status.setText(getString(R.string.follow));
                                    btn_follow_status.setBackground(getResources().getDrawable(R.drawable.btn_bg_primary));
                                    btn_follow_status.setTextColor(getResources().getColor(R.color.white));
                                } else {
                                    followBtn.setText(getString(R.string.follow));
                                    commentsfrom = false;
                                }
                            }

                            if (from.equals("profile") || from.equals("profile1")) {
                                getStreamInfo(liveID, "follow");
                            }
                            /*if (followRequest.getType().equals(Constants.TAG_FOLLOW_USER)) {
                                binding.header.hostFollow.setVisibility(GONE);
                                sendChat("follow", profileResponse.getName());
                                if(from.equals("profile")||from.equals("profile1")){
                                    if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo()!=null){
                                        updateFollowBtn(partnerId, GONE);
                                    }
                                }
                            } else {
                                binding.header.hostFollow.setVisibility(GONE); //todo follow visible
                                if(from.equals("profile")||from.equals("profile1")){
                                    if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo()!=null){
                                        updateFollowBtn(partnerId, VISIBLE);
                                    }
                                }
                            }*/
                        }
                    } catch (Exception e) {
                        Timber.w(e, "followUnFollowUser onResponse");
                    }

                }

                @Override
                public void onFailure(Call<FollowResponse> call, Throwable t) {
                    call.cancel();
                    if (!isAdded()) {
                        return;
                    }
                    if (bottomDialog != null && bottomDialog.isShowing()) {
                        bottomDialog.dismiss();
                    }
                }
            });
        }
    }

    public void updateFollowBtn(String partnerId, int visible) {
        if (ZEGOLiveStreamingManager.getInstance().isPKUser(partnerId)) {
            PKUser pkUser = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getPkUserInfo(partnerId);
            if (pkUser != null) {
                int index = getPkHostIndex(pkUser.userID);
                switch (index) {
                    default:
                    case 0: {
                        binding.followBtnPK1.setVisibility(visible);
                        break;
                    }
                    case 1: {
                        binding.followBtnPK2.setVisibility(visible);
                        break;
                    }
                    case 2: {
                        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList() != null &&
                                ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().getAcceptedPkUserList().size() <= 3) {
                            binding.followBtnPK4.setVisibility(visible);
                        } else {
                            binding.followBtnPK3.setVisibility(visible);
                        }
                        break;
                    }
                    case 3: {
                        binding.followBtnPK4.setVisibility(visible);
                        break;
                    }
                }
            }
        }
    }

    public int getPkHostIndex(String userId) {
        int index = -1;
        for (int i = 0; i < pkViewList.size(); i++) {
            if (pkViewList.get(i).getPublisherId().equals(userId)) {
                index = i;
                break;
            }
        }
        return index;
    }

    int remainingGiftCount = 0;
    ArrayList<GiftList> giftListItems = new ArrayList<>();

    public void showGiftTest() {
        if (giftListItems == null || giftListItems.isEmpty()) return;

        Log.e(TAG, "showGiftTest : giftListItems size" + new Gson().toJson(giftListItems));
        if (giftListItems.get(0).getType().equals("html")) {
            if (giftListItems.get(0).getAudioPath().contains("img/gifts/undefined")) {
                webView.getSettings().setJavaScriptEnabled(true);
                webView.getSettings().setAllowFileAccess(true);
                webView.getSettings().setAllowFileAccessFromFileURLs(true);
                webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
                webView.clearCache(true);
                webView.clearFormData();
                webView.getSettings().setBuiltInZoomControls(false);
                webView.getSettings().setSupportZoom(false);
                webView.clearCache(true);
                webView.clearHistory();

                Log.e(TAG, "showGiftTest Loop count :" + giftListItems.get(0).getLoopCount());
                String fileName = giftListItems.get(0).getVideoPath().substring(giftListItems.get(0).getVideoPath().lastIndexOf('/') + 1);
                String path = getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/" + fileName;
                File file = new File(path);
                if (file.exists()) {
                    htmlContent = "file://" + file.getAbsolutePath();
                    webView.loadUrl(htmlContent);
                } else {
                    Log.e(TAG, "showGiftTest File does not exist , need to download the file and store on internal storage");
                    webView.loadUrl(giftListItems.get(0).getVideoPath());
                    htmlContent = "";
                    String file_name = giftListItems.get(0).getVideoPath().substring(giftListItems.get(0).getVideoPath().lastIndexOf('/') + 1);
                    FileDownloaderTask downloaderTask = new FileDownloaderTask(requireContext(), 0, giftListItems.get(0).getLoopCount(), "after");
                    downloaderTask.execute(giftListItems.get(0).getVideoPath(), file_name);
                }

                webView.setWebViewClient(new WebViewClient() {

                    @Override
                    public boolean shouldOverrideUrlLoading(final WebView view, final String url) {
                        view.clearHistory();
                        view.loadUrl(url);
                        return true;
                    }

                    @Override
                    public void onPageFinished(WebView view, String url) {
                        webView.setVisibility(VISIBLE);
                        overlayView.setVisibility(VISIBLE);
                        super.onPageFinished(view, url);
                        if (giftListItems != null && giftListItems.size() > 0) {
                            checkFairyNew(giftListItems.get(0).getLoopCount(), 0, giftListItems.get(0).getAnimation_time());
                        }
                    }

                    @Override
                    public void onPageStarted(WebView view, String url, Bitmap fav) {
                        super.onPageStarted(view, url, fav);
                    }
                });
            } else {
                webView.getSettings().setJavaScriptEnabled(true);
                webView.getSettings().setAllowFileAccess(true);
                webView.getSettings().setAllowFileAccessFromFileURLs(true);
                webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
                webView.clearCache(true);
                webView.clearFormData();
                webView.getSettings().setBuiltInZoomControls(false);
                webView.getSettings().setSupportZoom(false);
                webView.clearCache(true);
                webView.clearHistory();

                if (giftListItems == null || giftListItems.size() == 0) {
                    webView.setVisibility(GONE);
                    overlayView.setVisibility(GONE);
                    return;
                }
                String audiofileName = giftListItems.get(0).getAudioPath().substring(giftListItems.get(0).getAudioPath().lastIndexOf('/') + 1);
                String audioPath = getStorageDirectory(requireContext()) + "/Chobi/Gift/Audio/" + audiofileName;
                File audiofile = new File(audioPath);

                String fileName = giftListItems.get(0).getVideoPath().substring(giftListItems.get(0).getVideoPath().lastIndexOf('/') + 1);
                String videoPath = getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/" + fileName;
                File videofile = new File(videoPath);

                if (audiofile.exists() && videofile.exists()) {
                    mediaPlayer = new MediaPlayer();
//                    mediaPlayer.setVolume(0.5f,0.5f);
                    try {
                        mediaPlayer.setDataSource(requireContext(), Uri.parse(audioPath));
                        mediaPlayer.prepare();

                        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                            @Override
                            public void onCompletion(MediaPlayer mp) {
                                count++;
                                if (giftListItems == null || giftListItems.size() == 0) {
                                    // nothing left; cleanup UI
                                    try { mediaPlayer.stop(); mediaPlayer.release(); } catch (Exception ignore) {}
                                    webView.clearCache(true);
                                    webView.clearFormData();
                                    webView.setVisibility(GONE);
                                    overlayView.setVisibility(GONE);
                                    return;
                                }
                                int loopCount = 1;
                                try { loopCount = Integer.parseInt(giftListItems.get(0).getLoopCount()); } catch (Exception ignore) {}
                                if (count >= loopCount) {
                                    count = 0;
                                    if (giftListItems.size() > 0) {
                                        try { giftListItems.remove(0); } catch (Exception ignore) {}
                                    }
                                    mediaPlayer.stop();
                                    mediaPlayer.release();

                                    if (giftListItems.size() == 0) {
                                        webView.clearCache(true);
                                        webView.clearFormData();
                                        webView.setVisibility(GONE);
                                        overlayView.setVisibility(GONE);
                                    } else {
                                        showGiftTest();
                                    }

                                } else {
                                    showGiftTest();
//                                    mediaPlayer.seekTo(0);
//                                    mediaPlayer.start();
                                }
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    htmlContent = "file://" + videofile.getAbsolutePath();
                    webView.loadUrl(htmlContent);

                    webView.setWebViewClient(new WebViewClient() {
                        @Override
                        public boolean shouldOverrideUrlLoading(final WebView view, final String url) {
                            view.clearHistory();
                            view.loadUrl(url);
                            return true;
                        }

                        @Override
                        public void onPageFinished(WebView view, String url) {
                            webView.setVisibility(VISIBLE);
                            overlayView.setVisibility(VISIBLE);
                            super.onPageFinished(view, url);
                        }

                        @Override
                        public void onPageStarted(WebView view, String url, Bitmap fav) {
                            super.onPageStarted(view, url, fav);
                            try {
                                if (mediaPlayer != null) {
                                    mediaPlayer.start();
                                }
                            } catch (IllegalStateException e) {
                                Log.e("MediaPlayer", "start() called in invalid state", e);
                            }
                        }
                    });
                } else if (!audiofile.exists()) {
                    String audio_file_name = giftListItems.get(0).getAudioPath().substring(giftListItems.get(0).getAudioPath().lastIndexOf('/') + 1);
                    AudioFileDownloaderTask downloaderTask_audio = new AudioFileDownloaderTask(requireContext(), 0, giftListItems.get(0).getLoopCount(), "after");
                    downloaderTask_audio.execute(giftListItems.get(0).getAudioPath(), audio_file_name);
                    Log.e(TAG, "showGiftTest: :::::ado:" + giftListItems.get(0).getAudioPath() + ":::" + audio_file_name);
                } else if (!videofile.exists()) {
                    String file_name = giftListItems.get(0).getVideoPath().substring(giftListItems.get(0).getVideoPath().lastIndexOf('/') + 1);
                    FileDownloaderTask downloaderTask = new FileDownloaderTask(requireContext(), 0, giftListItems.get(0).getLoopCount(), "after");
                    downloaderTask.execute(giftListItems.get(0).getVideoPath(), file_name);
                    Log.e(TAG, "showGiftTest: :::::vdo:" + giftListItems.get(0).getVideoPath() + ":::" + file_name);

                }
            }
        }
        else if (giftListItems.get(0).getType().equals("mp4")) {
//                webView.loadUrl("about:blank");
//                webView.clearCache(true);
//                webView.clearHistory();
            LoadMp4Gifts(0, giftListItems.get(0));
        }
        else {
            try {
                int finalI = 0;
                parser.parse(new URL(giftListItems.get(finalI).getSvgaFile()), new SVGAParser.ParseCompletion() {
                    @Override
                    public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                        int count = Integer.parseInt(giftListItems.get(finalI).getLoopCount());
                        svgaImageView.setVideoItem(videoItem);
                        svgaImageView.setLoops(count);
                        svgaImageView.startAnimation();
                    }

                    @Override
                    public void onError() {
                        giftListItems.remove(finalI);
                        svgaImageView.setVisibility(GONE);
                        if (!giftListItems.isEmpty()) {
                            showGiftTest();
//                            getStreamInfo(liveID, "svgCallback");
                        }
                    }
                });
                svgaImageView.setCallback(new SVGACallback() {
                    @Override
                    public void onPause() {
                    }

                    @Override
                    public void onFinished() {
                        giftListItems.remove(finalI);
                        Log.e(TAG, "showGiftTest svga: giftListItems size" + giftListItems.size());

                        if (!giftListItems.isEmpty()) {
                            showGiftTest();
//                            getStreamInfo(liveID, "svgCallback");
                        }
                    }

                    @Override
                    public void onRepeat() {
                        remainingGiftCount = count - svgaImageView.getLoops();
                    }

                    @Override
                    public void onStep(int i, double v) {

                    }
                });
            } catch (MalformedURLException e) {
                e.printStackTrace();
//                throw new RuntimeException(e);
            }
        }
    }


    public void checkFairyNew(String loop_countt, int position, double animation_time) {
        //count is 1, loopcount 3
        count++;
        Log.e(TAG, "showGiftTest check fairy : " + loop_countt + ":::" + animation_time + ":::" + count);
        int maxcount = Integer.parseInt(loop_countt);
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (count >= maxcount) {
                    try {
                        handler.removeCallbacks(this);
                        count = 0;
                        if (!giftListItems.isEmpty()) {
                            giftListItems.remove(0);
                        }
                        Log.e(TAG, "showGiftTest check fairy if: count" + count);
                        Log.e(TAG, "showGiftTest check fairy if: giftListItems size" + giftListItems.size());

                        if (!giftListItems.isEmpty()) {
                            showGiftTest();
                        } else {
                            webView.setVisibility(GONE);
                            overlayView.setVisibility(GONE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    Log.e(TAG, "showGiftTest check fairy else: count" + count);
                    checkFairyNew(loop_countt, position, animation_time);
                }
            }
        }, (long) animation_time * 1000);
    }

    public void showGifts() {
        if (!giftEmpty) {
            if (giftLists.size() > 0) {
                giftEmpty = true;
                if (giftLists.get(0).getType().equals("svga")) {

                    try {
                        int finalI = 0;

                        parser.parse(new URL(giftLists.get(finalI).getSvgaFile()), new SVGAParser.ParseCompletion() {
                            @Override
                            public void onComplete(@NotNull SVGAVideoEntity videoItem) {
                                int count = Integer.parseInt(giftLists.get(finalI).getLoopCount());
                                svgaImageView.setVideoItem(videoItem);
                                svgaImageView.setLoops(count);
                                svgaImageView.startAnimation();
                            }

                            @Override
                            public void onError() {
                                //  Log.e(TAG, "loop count reached");
                                giftLists.remove(finalI);
                                svgaImageView.setVisibility(GONE);
                            }
                        });
                        svgaImageView.setCallback(new SVGACallback() {
                            @Override
                            public void onPause() {
                            }

                            @Override
                            public void onFinished() {
                                //  Log.e(TAG, "onFinished");
                                giftLists.remove(finalI);

                                if (giftLists.size() == 0) {
                                    giftEmpty = false;
                                    giftShow = true;
                                } else {
                                    giftEmpty = false;
                                    giftShow = false; //bcz array not showed completely
                                    showGifts();
//                                    getStreamInfo(liveID, "svgCallback");
                                }
                            }

                            @Override
                            public void onRepeat() {
                                remainingGiftCount = count - svgaImageView.getLoops();

                            }

                            @Override
                            public void onStep(int i, double v) {

                            }
                        });
                    } catch (MalformedURLException e) {
                        e.printStackTrace();
//                        throw new RuntimeException(e);
                    }
                } else if (giftLists.get(0).getType().equals("html")) {
                    webView.loadUrl("about:blank");
                    webView.clearCache(true);
                    webView.clearHistory();
                    loadWebView(0, giftLists.get(0).getAudioPath(), giftLists.get(0).getVideoPath(), giftLists.get(0).getLoopCount(), giftLists.get(0).getAnimation_time());
                } else if (giftLists.get(0).getType().equals("mp4")) {
//                    webView.loadUrl("about:blank");
//                    webView.clearCache(true);
//                    webView.clearHistory();
                    LoadMp4Gifts(0, giftLists.get(0));
                }
            }

        }
    }

    public void loadWebView(int position, String audio_path, String video_path, String loop_count, double animation_time) {
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setAllowFileAccessFromFileURLs(true);
        webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webView.clearCache(true);
        webView.clearFormData();
        webView.getSettings().setBuiltInZoomControls(false);
        webView.getSettings().setSupportZoom(false);

        webView.clearCache(true);
        webView.clearView();
        webView.reload();
        webView.loadUrl("about:blank");

        getFile(position, audio_path, video_path, loop_count, animation_time);

    }

    Boolean isValidWav = true;

    public void getFile(int position, String audio_path, String video_path, String loop_countt, double animation_time) {

        if (!audio_path.contains("img/gifts/undefined")) {
            isValidWav = true;
            getAudioFile(audio_path, position, Integer.parseInt(loop_countt));
        } else {
            isValidWav = false;
        }

        String fileName = video_path.substring(video_path.lastIndexOf('/') + 1);
        String path = getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/" + fileName;
        File file = new File(path);
        if (file.exists()) {
            htmlContent = "file://" + file.getAbsolutePath();
            webView.loadUrl(htmlContent);
        } else {
            Log.e(TAG, "File does not exist , need to download the file and store on internal storage");
            webView.loadUrl(video_path);
            htmlContent = "";
            String file_name = video_path.substring(video_path.lastIndexOf('/') + 1);
            FileDownloaderTask downloaderTask = new FileDownloaderTask(requireContext(), position, loop_countt, "after");
            downloaderTask.execute(video_path, file_name);

            if (isValidWav) {
                String audio_file_name = audio_path.substring(audio_path.lastIndexOf('/') + 1);
                FileDownloaderTask downloaderTask_audio = new FileDownloaderTask(requireContext(), position, loop_countt, "after");
                downloaderTask_audio.execute(audio_path, audio_file_name);
            }
        }


        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(final WebView view, final String url) {
                view.clearHistory();
                view.loadUrl(url);
                // Log.e("MLS Test1", "shouldOverrideUrlLoading");
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                // Log.e(TAG, "MLS Test2" + "onPageFinished");
                webView.setVisibility(VISIBLE);
                overlayView.setVisibility(VISIBLE);
                super.onPageFinished(view, url);
                // webView.setVisibility(VISIBLE);
                isWebViewFinishedLoading[0] = true;
                if (!isValidWav) {
                    count++;
                    checkFairy(loop_countt, position, animation_time);
                }
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap fav) {
                // Log.e("MLS Test3", "onPageStarted");
                super.onPageStarted(view, url, fav);

                if (isValidWav) {
                    mediaPlayer.start();
                }

                if (webView.getVisibility() == GONE) {
                    webView.setVisibility(VISIBLE);
                    overlayView.setVisibility(VISIBLE);
                }

            }
        });
    }

    public void getAudioFile(String html_audio_file, int pos, int loopcountt) {
        String audiofileName = html_audio_file.substring(html_audio_file.lastIndexOf('/') + 1);
        String audioPath = getStorageDirectory(requireContext()) + "/Chobi/Gift/Audio/" + audiofileName;
        mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(requireContext(), Uri.parse(audioPath));
            mediaPlayer.prepare();
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    count++;
                    if (count == loopcountt) {
                        count = 0;
                        giftLists.remove(pos);
                        mediaPlayer.stop();
                        mediaPlayer.release();

                        webView.setVisibility(GONE);
                        overlayView.setVisibility(GONE);
                        webView.clearCache(true);
                        webView.clearFormData();

                        if (giftLists.size() == 0) {
                            giftEmpty = false;
                            giftShow = true;
                            webView.setVisibility(GONE);
                            overlayView.setVisibility(GONE);
                        } else {
                            giftEmpty = false;
                            giftShow = false; //bcz array not showed completely
                            showGifts();
//                            getStreamInfo(liveID, "mediaplayer");
                        }

                    } else {
                        mediaPlayer.seekTo(0);
                        mediaPlayer.start();
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void checkFairy(String loop_countt, int position, double animation_time) {
        if (count == Integer.parseInt(loop_countt)) {
            count = 0;
            if (giftLists.size() > 0) {
                giftLists.remove(position);
            }

            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (giftLists.size() == 0) {
                        isValidWav = true;
                        giftEmpty = false;
                        giftShow = true;
                        webView.clearCache(true);
                        webView.clearFormData();
                        webView.setVisibility(GONE);
                        overlayView.setVisibility(GONE);
                    } else {
                        isValidWav = false;
                        giftEmpty = false;
                        giftShow = false;
                        webView.clearCache(true);
                        webView.clearFormData();
                        webView.setVisibility(GONE);
                        overlayView.setVisibility(GONE);
                        showGifts();
//                        getStreamInfo(liveID, "webview");
                    }
                }
            }, (long) animation_time * 1000);

        } else {
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    count++;
                    checkFairy(loop_countt, position, animation_time);
                }
            }, (long) animation_time * 1000);


        }
    }

    boolean giftDownloading = false;

    public class FileDownloaderTask extends AsyncTask<String, Void, Boolean> {
        private Context context;
        String fileUrl;
        String fileName;
        int position;
        String loop_count;
        String str;

        public FileDownloaderTask(Context context, int pos, String loop_countt, String str) {
            this.context = context;
            position = pos;
            loop_count = loop_countt;
            this.str = str;
        }

        @Override
        protected Boolean doInBackground(String... params) {
            fileUrl = params[0];
            fileName = params[1];
            String directoryPath = getStorageDirectory(context) + File.separator + "/Chobi/Gift/Animated/";

            File directory = new File(directoryPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            FileOutputStream outputStream = null;
            InputStream inputStream = null;

            try {
                URL url = new URL(fileUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                inputStream = connection.getInputStream();
                File file = new File(directory, fileName);
                outputStream = new FileOutputStream(file);

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                return true;
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    if (outputStream != null) {
                        outputStream.close();
                    }
                    if (inputStream != null) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            return false;
        }

      /*  @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                if (str.equalsIgnoreCase("before")) {
                    giftDownloading = true;
                } else {
                    Log.e("TAG", "File downloaded successfully");
                    getAudioFile(fileUrl, position, Integer.parseInt(loop_count));
                    String path = getStorageDirectory(context) + "/Chobi/Gift/Animated/" + fileName;
                    File file = new File(path);
                    if (file.exists()) {
                        htmlContent = "file://" + file.getAbsolutePath();
                        Log.e(TAG, "file exists" + htmlContent);
                        webView.loadUrl(htmlContent);
                    }
                }
            } else {
                giftDownloading = false;
                Log.e("TAG", "File download failed");
            }
        }*/

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                showGiftTest();
                Log.e("TAG", "File downloaded successfully");
             /*   if (str.equalsIgnoreCase("before")) {
                    giftDownloading = true;
                } else {
                    getAudioFile(fileUrl, position, Integer.parseInt(loop_count));
                    String path = getStorageDirectory(context) + "/Chobi/Gift/Animated/" + fileName;
                    File file = new File(path);
                    if (file.exists()) {
                        htmlContent = "file://" + file.getAbsolutePath();
                        webView.loadUrl(htmlContent);
                    }
                }*/
            } else {
                // giftDownloading = false;
                Log.e("TAG", "File download failed");
            }
        }

    }


    //15000

    public class AudioFileDownloaderTask extends AsyncTask<String, Void, Boolean> {
        private Context context;
        String fileUrl;
        String fileName;
        int position;
        String loop_count;
        String str;

        public AudioFileDownloaderTask(Context context, int pos, String loop_countt, String str) {
            this.context = context;
            position = pos;
            loop_count = loop_countt;
            this.str = str;
        }

        @Override
        protected Boolean doInBackground(String... params) {
            fileUrl = params[0];
            fileName = params[1];
            String directoryPath = getStorageDirectory(context) + File.separator + "/Chobi/Gift/Audio/";

            File directory = new File(directoryPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            FileOutputStream outputStream = null;
            InputStream inputStream = null;

            try {
                URL url = new URL(fileUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                inputStream = connection.getInputStream();
                File file = new File(directory, fileName);
                outputStream = new FileOutputStream(file);

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }

                return true;
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    if (outputStream != null) {
                        outputStream.close();
                    }
                    if (inputStream != null) {
                        inputStream.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            return false;
        }


        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Log.e("TAG", "File downloaded successfully");
            } else {
                Log.e("TAG", "File download failed");
            }
        }

    }

    public String getStorageDirectory(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.getExternalFilesDirs(context, null)[0].getPath();
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ContextCompat.getExternalFilesDirs(context, null)[0].getPath();
        } else {
            return Environment.getExternalStorageDirectory().getPath();
        }
    }

    public void openGiftDialog(String from, String gft_id) {

        if (!isAdded()) {
            Log.w(TAG, "Fragment not attached, skipping openGiftDialog");
            return;
        }

        touch_count = 0;
        gift_price = 0;
        clickCount = 1;
        new_count = 0;
        finalGiftPosition = -1;
        total_price = 0;
        View bottomSheet = getLayoutInflater().inflate(R.layout.mls_layout_send_gift, null);
        bottomDialogForGift = new BottomSheetDialog(requireContext(), R.style.BottomHashTagDialogNew); // Style here
        bottomDialogForGift.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;

        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from((View) bottomSheet.getParent());
        behavior.setDraggable(false); // prevents BottomSheet from intercepting vertical swipes

        linear_gift_layout = bottomSheet.findViewById(R.id.linear_gift_layout);
        rechargeLay = bottomSheet.findViewById(R.id.rechargeLay);
        walletlay = bottomSheet.findViewById(R.id.walletLay);
        recycler_gifts = bottomSheet.findViewById(R.id.recycler_gifts);
        lay_gift_slection = bottomSheet.findViewById(R.id.lay_gift_slection);
        tv_gift_name = bottomSheet.findViewById(R.id.tv_gift_name);
        tv_gift_count = bottomSheet.findViewById(R.id.tv_gift_count);
        tv_send_gift = bottomSheet.findViewById(R.id.tv_send_gift);
        txtsendall = bottomSheet.findViewById(R.id.txtsendall);

        //Aug6
        premiumLay = bottomSheet.findViewById(R.id.premiumLay);
        recyclerViewColor = bottomSheet.findViewById(R.id.recyclerViewColor);
        if(com.cashgate.chobi.model.GetSet.getLevel() >= 60){
            premiumLay.setVisibility(View.VISIBLE);
        }else{
            premiumLay.setVisibility(View.GONE);
        }


        colorList.clear();
        colorList.addAll(com.cashgate.chobi.CommonFun.INSTANCE.getColorList(requireContext()));

        String apiSelectedColorId = com.cashgate.chobi.model.GetSet.getTextcolor();
        // Default to "0" if null or empty
        if (apiSelectedColorId == null || apiSelectedColorId.trim().isEmpty()) {
            apiSelectedColorId = "0";
        }
        int selectedId;
        try {
            selectedId = Integer.parseInt(apiSelectedColorId);
        } catch (NumberFormatException e) {
            selectedId = 0; // fallback if parsing fails
        }

        int defaultPosition = 0;
        for (int i = 0; i < colorList.size(); i++) {
            if (colorList.get(i).id == selectedId) {
                defaultPosition = i;
                break;
            }
        }

        colorAdapter = new ColorsAdapter(requireContext(), colorList, new ColorsAdapter.OnColorSelectedListener() {
            @Override
            public void onColorSelected(String colorHex, int id) {
                Log.d("ColorSelected", "Color HEX: " + colorHex + ", colorid: " + id);
                callSetColorApi(colorHex, id);
            }
        });
        recyclerViewColor.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));

        recyclerViewColor.setAdapter(colorAdapter);
        // Set the selected position in the adapter
        colorAdapter.setSelectedPosition(defaultPosition);


        if(from.equals("Multiple")){
            txtsendall.setVisibility(VISIBLE);
        }else{
            txtsendall.setVisibility(GONE);
        }
        linear_gift_layout.setVisibility(VISIBLE);
        lay_gift_slection.setVisibility(GONE);

        //Aug 19
        if (isAdded() && getActivity() != null) {
            if (bottomDialogForGift != null && !bottomDialogForGift.isShowing()) {
                bottomDialogForGift.show();
            }
        }

        if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
            giftDialogForMulti.dismiss();
        }

        loadItems(from, gft_id);
        billingClient = BillingClient.newBuilder(requireContext()).enablePendingPurchases().setListener(this).build();

        getFreeGems(currentPage);

        txtsendall.setOnClickListener(v-> {
            Log.d(TAG, "GEMLISTPRINT: " + new Gson().toJson(gemList));
            /*GiftBottomSheetDialogForMulti dialog*/giftDialogForMulti  = new GiftBottomSheetDialogForMulti(gemList,selectedIds -> {
                for (String userId : selectedIds) {
                    Log.d("GiftSelection", "Selected user: " + userId);
                }
                gift_to_array = new JSONArray();

                for (String userId : selectedIds) {
                    for (StreamDetails.StreamCohost cohost : gemList) {
                        if (cohost.getUserId().equals(userId)) {
                            JSONObject obj = new JSONObject();
                            try {
                                obj.put("user_id", cohost.getUserId());
                                obj.put("stream_name", liveID);
                                gift_to_array.put(obj);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                            break;
                        }
                    }
                }
            });
            giftDialogForMulti.show(getParentFragmentManager(), "GiftBottomSheetDialog");
        });

        walletlay.setOnClickListener(v -> {
            isGoneForRecharge = true;
            App.preventMultipleClick(walletlay);
            //  if (AdminData.is_wallet.equalsIgnoreCase("1")) { //todo admin panel
                /*if (Double.parseDouble(Util.formatArToNumberTest(com.cashgate.chobi.model.GetSet.getGiftEarnings())) == 0) {
                    Toast.makeText(requireContext(), "" + getString(R.string.you_dont_have_any_gifts), Toast.LENGTH_SHORT).show();
                } else {*/
            bottomDialogForGift.dismiss();
            Intent giftIntent = new Intent(requireContext(), WalletActivity.class);
            giftIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(giftIntent);

            // }
          /*  } else {
                Toast.makeText(requireContext(), R.string.wallet_service_under_maintenance, Toast.LENGTH_SHORT).show();
            }*/
        });


        rechargeLay.setOnClickListener(v -> {
            if (!com.cashgate.chobi.model.GetSet.isIsProfileVerified()) {
                if (com.cashgate.chobi.model.GetSet.getCoinPurchaseCount() > 3) {
                    getProfile(GetSet.getUserId(), "recharge");
                    return;
                }
            }
            openRechargeDialog();
        });
    }

    private void confirmDialog(String message, ProfileResponse profileResponse) {
        Builder builder = new Builder(requireContext());
        builder.setMessage(message);
        builder.setCancelable(false);
        builder.setPositiveButton(getString(R.string.yes), new OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent profileIntent = new Intent(requireContext(), EditProfileActivity.class);
                profileIntent.putExtra(com.cashgate.chobi.utils.Constants.TAG_PROFILE_DATA, profileResponse);
                startActivityForResult(profileIntent, com.cashgate.chobi.utils.Constants.PROFILE_REQUEST_CODE);
                requireActivity().overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
                dialog.cancel();
            }
        });
        builder.setNegativeButton(getString(R.string.no), new OnClickListener() {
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
            typeface = ResourcesCompat.getFont(requireContext(), R.font.font_light);
        }
        TextView textView = dialog.findViewById(android.R.id.message);
        textView.setTypeface(typeface);

        Button btn1 = dialog.findViewById(android.R.id.button1);
        btn1.setTypeface(typeface);

        Button btn2 = dialog.findViewById(android.R.id.button2);
        btn2.setTypeface(typeface);
    }


    List<GemsStoreResponse.GemsList> gemsList = new ArrayList<>();
    private final int VIEW_TYPE_FOOTER = 1;
    private final int VIEW_TYPE_BANNER = 2;
    private final int VIEW_TYPE_PLACEHOLDER = 3;
    GemsAdapter gemsAdapter;
    private int currentPage = 0, limit = 100;
    boolean hasLoadMore = true;

    private BillingClient billingClient;
    private String purchaseSku = "", purchasePrice = "", purchaseCurrency = "";
    private final int VIEW_TYPE_ITEM = 0;

    private void getFreeGems(int offset) {
        if (NetworkReceiver.isConnected()) {
            Call<GemsStoreResponse> call = apiInterfaceforProfile.getGemsList(com.cashgate.chobi.model.GetSet.getUserId(), com.cashgate.chobi.utils.Constants.TAG_ANDROID, offset * limit, limit);
            call.enqueue(new Callback<GemsStoreResponse>() {
                @Override
                public void onResponse(Call<GemsStoreResponse> call, Response<GemsStoreResponse> response) {
                    if (offset == 0) {
                        gemsList.clear();
                    }
                    if (response.body() != null && response.body().getStatus() != null)
                        if (response.body().getStatus().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {

                            if (offset == 0 && response.body().getGemsList().size() < 10) {
                                gemsList.addAll(response.body().getGemsList());
                                initBilling(false);
                                /*Add banner*/
                                GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
                                bannerItem.setViewType(VIEW_TYPE_BANNER);
                                gemsList.add(bannerItem);
                            } else {
                                int gemsListSize = response.body().getGemsList().size();
                                for (int i = 0; i < gemsListSize; i++) {
                                    gemsList.add(response.body().getGemsList().get(i));
                                    if ((i + 1) % 10 == 0) {
                                        GemsStoreResponse.GemsList bannerItem = new GemsStoreResponse().new GemsList();
                                        bannerItem.setViewType(VIEW_TYPE_BANNER);
                                        gemsList.add(bannerItem);
                                    }
                                }
                                initBilling(false);
                            }
                        } else {
                            hasLoadMore = false;
                            if (gemsList.size() == 0) {
                            }
                        }

                }

                @Override
                public void onFailure(Call<GemsStoreResponse> call, Throwable t) {
                    call.cancel();
                    if (currentPage != 0)
                        currentPage--;
                }
            });
        } else {
            if (currentPage != 0)
                currentPage--;
        }
    }

    private void initBilling(boolean showAlert) {
        billingClient.startConnection(new BillingClientStateListener() {
            @Override
            public void onBillingSetupFinished(BillingResult billingResult) {
                int billingResponseCode = billingResult.getResponseCode();
                if (billingResponseCode == BillingClient.BillingResponseCode.OK) {
                    // The billing client is ready. You can query purchases here.
                    List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
                    for (GemsStoreResponse.GemsList gems : gemsList) {
                        if (gems.getGemTitle() != null) {
                            QueryProductDetailsParams.Product product = QueryProductDetailsParams.Product.newBuilder().setProductId(gems.getGemTitle())
                                    .setProductType(BillingClient.ProductType.INAPP).build();
                            productList.add(product);
                        }
                    }
                    QueryProductDetailsParams queryProductDetailsParams =
                            QueryProductDetailsParams.newBuilder().setProductList(productList).build();

                    billingClient.queryProductDetailsAsync(queryProductDetailsParams,
                            new ProductDetailsResponseListener() {
                                @Override
                                public void onProductDetailsResponse(BillingResult billingResult, List<ProductDetails> productDetailsList) {
                                    Timber.tag(TAG).i("skuDetailsList: %s", new Gson().toJson(productDetailsList));
                                    if (showAlert) {
                                        Log.e(TAG, "onProductDetailsResponse:1 " );
                                        for (ProductDetails productDetails : productDetailsList) {
                                            String sku = productDetails.getProductId();
                                            String price = productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice();
                                            String currency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();
                                            if (purchaseSku.equals(sku)) {
                                                purchasePrice = price;
                                                purchaseCurrency = currency;
                                                BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                                                        .setProductDetailsParamsList(ImmutableList.of(
                                                                BillingFlowParams.ProductDetailsParams.newBuilder()
                                                                        // retrieve a value for "productDetails" by calling queryProductDetailsAsync()
                                                                        .setProductDetails(productDetails)
                                                                        .build()
                                                        ))
                                                        .build();
                                                BillingResult result = billingClient.launchBillingFlow(requireActivity(), flowParams);
                                            }
                                        }
                                    } else {
                                        Log.e(TAG, "onProductDetailsResponse:2 " );
                                        for (ProductDetails productDetails : productDetailsList) {
                                            purchaseCurrency = productDetails.getOneTimePurchaseOfferDetails().getPriceCurrencyCode();
                                            for (GemsStoreResponse.GemsList list : gemsList) {
                                                if (list.getViewType() == VIEW_TYPE_ITEM && list.getGemTitle().equals(productDetails.getProductId())) {
                                                    list.setGemPrice(productDetails.getOneTimePurchaseOfferDetails().getFormattedPrice());
                                                    break;
                                                }
                                            }
                                        }
                                    }
                                }
                            });
                }

            }

            @Override
            public void onBillingServiceDisconnected() {
            }
        });
    }


    public void openRechargeDialog() {
        View bottomSheet = getLayoutInflater().inflate(R.layout.recharge_dialog, null);
        bottomRecharge = new BottomSheetDialog(requireContext(), R.style.SimpleBottomDialog1); // Style here
        bottomRecharge.setContentView(bottomSheet);
        bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
        if (bottomRecharge != null && !bottomRecharge.isShowing()) {
            bottomRecharge.show();
        }
        rechargeHeader = bottomSheet.findViewById(R.id.tv1);
        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
            rechargeHeader.setText("تعبئة رصيد");
        } else {
            rechargeHeader.setText(getString(R.string.recharge));
        }

        gems_recycler = bottomSheet.findViewById(R.id.gemRV);
        gemBalTV = bottomSheet.findViewById(R.id.gemBalTV);
        gemBalTV.setText(getString(R.string.available_gems) + " " + com.cashgate.chobi.model.GetSet.getGems() + " " + getString(R.string.coins));
        GridLayoutManager mLayoutManager = new GridLayoutManager(requireContext(), 2);
        gems_recycler.setLayoutManager(mLayoutManager);
        gemsAdapter = new GemsAdapter(requireContext(), gemsList);
        gems_recycler.setAdapter(gemsAdapter);
        gems_recycler.setHasFixedSize(true);
        gemsAdapter.notifyDataSetChanged();

        MaterialButton btnCustomRecharge = bottomSheet.findViewById(R.id.getCoins);
        btnCustomRecharge.setOnClickListener(v -> {
           /* if(isHost || ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                isGoneForRecharge = true;
                Intent intent = new Intent(getContext()) PrivacyActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(com.cashgate.chobi.utils.Constants.TAG_TITLE, getString(R.string.get_coins));
                intent.putExtra(com.cashgate.chobi.utils.Constants.TAG_DESCRIPTION, "https://recharge.chobi.live/");
                startActivity(intent);
            }else{
                isGoneForRecharge = true;
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://recharge.chobi.live/"));
                startActivity(browserIntent);
            }*/

            isGoneForRecharge = true;
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://recharge.chobi.live/"));
            startActivity(browserIntent);
        });

        mLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                if (gemsAdapter.isPositionFooter(position)) {
                    return mLayoutManager.getSpanCount();
                } else if (gemsAdapter.getItemViewType(position) == VIEW_TYPE_BANNER) {
                    return mLayoutManager.getSpanCount();
                } else {
                    return 1;
                }
            }
        });
    }

    private void loadItems(String from, String gft_id) {
        ITEM_LIMIT = AdminData.live_giftList.size();
        int start = 0 * ITEM_LIMIT;
        int end = start + (ITEM_LIMIT - 1);

        if (end > AdminData.live_giftList.size()) {
            end = AdminData.live_giftList.size() - 1;
        } else if (AdminData.live_giftList.size() <= end) {
            end = AdminData.live_giftList.size() - 1;
        }
        loadGifts(start, end, from, gft_id);
    }

    private void loadGifts(int start, int end, String from, String gft_id) {
        tempGiftList = new ArrayList<>();
        for (int i = start; i <= end; i++) {
            tempGiftList.add(AdminData.live_giftList.get(i));
        }
        giftAdapter = new GiftAdapter(requireContext(), tempGiftList);
      /*  giftsLayoutManager = new GridLayoutManager(requireContext(), 4, GridLayoutManager.VERTICAL, false);
        recycler_gifts.setLayoutManager(giftsLayoutManager);*/
        recycler_gifts.setHasFixedSize(true);
        recycler_gifts.setLayoutManager(
                new GridLayoutManager(requireContext(), 4, GridLayoutManager.VERTICAL, false)
        );

// Disable nested scrolling so RecyclerView can scroll independently
        recycler_gifts.setNestedScrollingEnabled(false);
        ViewCompat.setNestedScrollingEnabled(recycler_gifts, false);

// Make sure the RecyclerView itself handles touch, not the BottomSheet
        recycler_gifts.setOnTouchListener((v, event) -> {
            v.getParent().requestDisallowInterceptTouchEvent(true);
            return false;
        });
        recycler_gifts.setAdapter(giftAdapter);
        giftAdapter.notifyDataSetChanged();
        Log.e(TAG, "loadGifts: ::::::::" + level_limit);

        if (from.equalsIgnoreCase("galaxyGift")) {
            for (int i = 0; i < tempGiftList.size(); i++) {
                if (tempGiftList.get(i).getGiftId().equalsIgnoreCase(gft_id)) {
                    Gift gift = tempGiftList.get(i);
                    if (gift.getGiftGems() < level_limit) {
                        recycler_gifts.smoothScrollToPosition(i);
                        selected_gift_id = i;
                        touch_count = 1;
                        gift_price = gift.getGiftGems();
                        total_price = gift.getGiftGems() * 1;
                        tv_gift_name.setText(gift.getGiftTitle());
                        tv_gift_count.setText(touch_count + "");
                        icon_type = gift.getIconType();
                        animation_duration = gift.getAnimation_duration();
                        if (icon_type.equals("svga")) {
                            svga_file = gift.getGftSvgaIcon();
                        } else if (icon_type.equals("html")) {
                            html_video_file = gift.getGftHtmlIcon();
                            html_audio_file = gift.getGft_html_wav();
                        } else {
                            html_video_file = gift.getGft_mp4_url();
                            html_audio_file = gift.getGiftdirection();
                        }

                        giftPosition = i;
                        row_index = i;
                        giftAdapter.notifyDataSetChanged();
                        finalGiftPosition = giftPosition;

                    }

                    break;
                }
            }
        } else {
            row_index = -1;
        }

    }

    int row_index = -1;

    public class GiftAdapter extends RecyclerView.Adapter {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private final Context context;
        private List<Gift> giftList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;
        private int selectedPosition = RecyclerView.NO_POSITION;


        boolean isSend = false;

        public GiftAdapter(Context context, List<Gift> giftList) {
            this.context = context;
            this.giftList = giftList;
        }


        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.item_gifts, parent, false);
                viewHolder = new MyViewHolder(itemView, ItemGiftsBinding.bind(itemView));
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v, ItemLoadingBinding.bind(v));
            }
            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                //Aug 19
                if (position >= giftList.size()) return;

                final Gift gift = giftList.get(position);
                boolean isSelected = position == selectedPosition;
                ((MyViewHolder) holder).progressBar.setVisibility(INVISIBLE);
                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);

                Log.e(TAG, "adapter limit : " + level_limit + "");

                //todo gift lock icon level based commanded
            /*    if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
                    if (level_limit == 0) {
                        // Enable selection
                        ((MyViewHolder) holder).itemLay.setEnabled(true);
                        ((MyViewHolder) holder).itemLay.setAlpha(1.0f); // Set alpha to fully visible
                        ((MyViewHolder) holder).img_lock_icon.setVisibility(GONE);
                    } else {
                        if (gift.getGiftGems() < level_limit) {
                            // Enable selection
                            ((MyViewHolder) holder).itemLay.setEnabled(true);
                            ((MyViewHolder) holder).itemLay.setAlpha(1.0f); // Set alpha to fully visible
                            ((MyViewHolder) holder).img_lock_icon.setVisibility(GONE);
                        } else {
                            // Disable selection
                            ((MyViewHolder) holder).itemLay.setEnabled(false);
                            ((MyViewHolder) holder).itemLay.setAlpha(0.5f); // Set alpha to make it semi-transparent
                            ((MyViewHolder) holder).img_lock_icon.setVisibility(VISIBLE);
                            ((MyViewHolder) holder).img_lock_icon.setAlpha(1.0f);
                        }
                    }

                } else {*/
                // Enable selection
                ((MyViewHolder) holder).itemLay.setEnabled(true);
                ((MyViewHolder) holder).itemLay.setAlpha(1.0f); // Set alpha to fully visible
                ((MyViewHolder) holder).img_lock_icon.setVisibility(GONE);
//                }

                float scaleValue = 1.0f;
                if (isSelected) {
                    scaleValue = 1.2f;
                }

                ((MyViewHolder) holder).itemView.animate()
                        .scaleX(scaleValue)
                        .scaleY(scaleValue)
                        .setDuration(150)
                        .start();

                ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        if (!isSend) {
                            selected_gift_id = position;
                            touch_count = 1;
                            gift_price = gift.getGiftGems();
                            total_price = gift.getGiftGems() * 1;
                            tv_gift_name.setText(gift.getGiftTitle());
                            tv_gift_count.setText(touch_count + "");
                            icon_type = gift.getIconType();
                            animation_duration = gift.getAnimation_duration();
                            if (icon_type.equals("svga")) {
                                svga_file = gift.getGftSvgaIcon();
                            } else if (icon_type.equals("html")) {
                                html_video_file = gift.getGftHtmlIcon();
                                html_audio_file = gift.getGft_html_wav();
                            } else {
                                html_video_file = gift.getGft_mp4_url();
                                html_audio_file = gift.getGiftdirection();
                            }
                            int previousPosition = selectedPosition;
                            selectedPosition = position;
                            notifyItemChanged(previousPosition); // Reset previous selected item
                            notifyItemChanged(selectedPosition);  // Apply zoom to new selected item
                            giftPosition = position;
                            row_index = giftPosition;
                            //Aug 19
                            // notifyDataSetChanged();
                            finalGiftPosition = giftPosition;   //click
                        }

                    }
                });

                ((MyViewHolder) holder).relative_lottie_view.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        clickCount++;
                        new_count = clickCount;
                        touch_count++;
                        int totalPrice = gift_price * touch_count;
                        Log.e(TAG, "TotalPrice : " + totalPrice + ", touch_count : " + touch_count);
                        Log.e(TAG, "TotalPrice : " + com.cashgate.chobi.model.GetSet.getGems());
                        if (com.cashgate.chobi.model.GetSet.getGems() >= totalPrice) {
                            ((MyViewHolder) holder).tv_lottie_count.setText(clickCount + "");
                            handler.removeCallbacks(removeLayoutRunnable);
                            startTimer();
                        } else {
                            clickCount = clickCount - 1;
                            new_count = clickCount;
                            touch_count = (touch_count - 1);
//                            sendGift(finalGiftPosition);
                            sendGiftPusher();
                            ((MyViewHolder) holder).tv_lottie_count.setText(/*clickCount + */"1");
                            handler.removeCallbacks(removeLayoutRunnable);
                            ((MyViewHolder) holder).relative_lottie_view.setVisibility(GONE);
                            ((MyViewHolder) holder).lottieCountDown.setVisibility(GONE);
                            ((MyViewHolder) holder).giftLay.setVisibility(VISIBLE);
                            openRechargeDialog();
                            if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                                bottomDialogForGift.dismiss();
                            }

                            if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                                giftDialogForMulti.dismiss();
                            }
                        }

                    }
                });


                ((MyViewHolder) holder).txtSendGft.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ((MyViewHolder) holder).giftLay.setVisibility(GONE);
                        ((MyViewHolder) holder).relative_lottie_view.setVisibility(VISIBLE);
//                      getProfile(com.cashgate.chobi.model.GetSet.getUserId(),"gems");
//                      relative_lottie_view.setVisibility(VISIBLE);
                        ((MyViewHolder) holder).lottieCountDown.setVisibility(VISIBLE);
                        isSend = true;

                        if (finalGiftPosition == -1) {
                            isSend = false;
                            Toast.makeText(requireContext(), getString(R.string.text_select_gift), Toast.LENGTH_SHORT).show();
                            ((MyViewHolder) holder).relative_lottie_view.setVisibility(GONE);
                            ((MyViewHolder) holder).lottieCountDown.setVisibility(GONE);
                            ((MyViewHolder) holder).giftLay.setVisibility(VISIBLE);
                            return;
                        } else {
                            int totalPrice = gift_price * touch_count;
                            if (com.cashgate.chobi.model.GetSet.getGems() < totalPrice) {
                                isSend = false;
                                int count = clickCount - 1;
                                ((MyViewHolder) holder).relative_lottie_view.setVisibility(GONE);
                                ((MyViewHolder) holder).lottieCountDown.setVisibility(GONE);
                                ((MyViewHolder) holder).giftLay.setVisibility(VISIBLE);
                                openRechargeDialog();
                            } else {
                                handler = new Handler();
                                removeLayoutRunnable = new Runnable() {
                                    @Override
                                    public void run() {
                                        if (new_count == clickCount) {
//                                            sendGift(finalGiftPosition);
                                            sendGiftPusher();
                                            ((MyViewHolder) holder).relative_lottie_view.setVisibility(GONE);
                                            ((MyViewHolder) holder).lottieCountDown.cancelAnimation();
                                            ((MyViewHolder) holder).giftLay.setVisibility(VISIBLE);
                                        } else if (clickCount > new_count) {
//                                            sendGift(finalGiftPosition);
                                            sendGiftPusher();
                                            ((MyViewHolder) holder).relative_lottie_view.setVisibility(GONE);
                                            ((MyViewHolder) holder).lottieCountDown.cancelAnimation();
                                            ((MyViewHolder) holder).giftLay.setVisibility(VISIBLE);
                                        }
                                        if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                                            bottomDialogForGift.dismiss();
                                        }

                                        if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                                            giftDialogForMulti.dismiss();
                                        }

                                        isSend = false;
                                    }
                                };
                                startTimer();
                            }
                        }
                    }
                });

                if (row_index == position) {
//                    ((MyViewHolder) holder).itemLay.setBackgroundResource(R.color.new_pk_bg);
                    ((MyViewHolder) holder).txtSendGft.setVisibility(VISIBLE);
//                    ((MyViewHolder) holder).giftLay.setVisibility(GONE);
//                    ((MyViewHolder) holder).relative_lottie_view.setVisibility(VISIBLE);
                } else {
//                    ((MyViewHolder) holder).itemLay.setBackgroundResource(R.color.transparent);
                    ((MyViewHolder) holder).txtSendGft.setVisibility(GONE);
//                    ((MyViewHolder) holder).giftLay.setVisibility(VISIBLE);
//                    ((MyViewHolder) holder).relative_lottie_view.setVisibility(GONE);
                }

                Log.e(TAG, "onBindViewHolder: ::::::gift:::::" + AdminData.mediaURL + gift.getGiftIcon());
                Glide.with(requireContext())
                        .load(AdminData.mediaURL + gift.getGiftIcon())
                        .apply(new RequestOptions().diskCacheStrategy(DiskCacheStrategy.ALL))
                        .listener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                ((MyViewHolder) holder).progressBar.setVisibility(GONE);
                                ((MyViewHolder) holder).giftImage.setImageDrawable(context.getDrawable(R.drawable.gift_primary));
                                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                ((MyViewHolder) holder).progressBar.setVisibility(GONE);
                                ((MyViewHolder) holder).giftImage.setImageDrawable(resource);
                                ((MyViewHolder) holder).giftImage.setVisibility(VISIBLE);
                                return false;
                            }
                        }).apply(new RequestOptions().error(R.drawable.gift_primary))
                        .into(((MyViewHolder) holder).giftImage);
                ((MyViewHolder) holder).txtGiftPrice.setText(gift.getGiftGems() + "");
                ((MyViewHolder) holder).txtGiftName.setText(gift.getGiftTitle() + "");
                ((MyViewHolder) holder).txtGiftName.setVisibility(GONE);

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

            ImageView giftImage;

            TextView txtGiftPrice;

            RelativeLayout itemLay;

            ProgressBar progressBar;

            TextView txtGiftName;

            TextView txtSendGft;


            RelativeLayout relative_lottie_view;

            LinearLayout giftLay;

            LottieAnimationView lottieCountDown;

            TextView tv_lottie_count;

            ImageView img_lock_icon;


            public MyViewHolder(View view, @NonNull ItemGiftsBinding bind) {
                super(view);

                giftLay = bind.giftLay;
                giftImage = bind.giftImage;
                txtGiftPrice = bind.txtGiftPrice;
                itemLay = bind.itemLay;
                progressBar = bind.progressBar;
                img_lock_icon = bind.imgLockIcon;
                tv_lottie_count = bind.tvLottieCount;
                lottieCountDown = bind.lottieCountDown;
                relative_lottie_view = bind.relativeLottieView;
                txtSendGft = bind.txtSendGft;
                txtGiftName = bind.txtGiftName;

                bind.itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        onViewClicked();
                    }
                });
            }


            public void onViewClicked() {
                giftPosition = getAdapterPosition();
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {

            ProgressBar progressBar;

            public FooterViewHolder(View parent, @NonNull ItemLoadingBinding bind) {
                super(parent);
                progressBar = bind.progressBar;
            }
        }
    }

    private void startTimer() {
        handler.postDelayed(removeLayoutRunnable, 1000);
    }

    public class HostAdapter extends RecyclerView.Adapter {
        private final int VIEW_TYPE_ITEM = 0;
        private final int VIEW_TYPE_FOOTER = 1;
        private Context context;
        private List<StreamersList.Result> hostList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;
        int row_index = -1;

        public HostAdapter(Context context, List<StreamersList.Result> hostList) {
            this.context = context;
            this.hostList = hostList;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.pk_layout_host_list_item, parent, false);
                viewHolder = new MyViewHolder(itemView, PkLayoutHostListItemBinding.bind(itemView));
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v, ItemLoadingBinding.bind(v));
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {

                ((MyViewHolder) holder).txtInviteSend.setVisibility(VISIBLE);
                final StreamersList.Result userList = hostList.get(position);

                for (String str : hostList_updated) {
                    if (str.equalsIgnoreCase(userList.getHostId())) {
                        //  ((MyViewHolder) holder).txtInviteSend.setEnabled(false);
                        // ((MyViewHolder) holder).txtInviteSend.setBackgroundColor(getResources().getColor(R.color.bottom_btn_background));
//                        ((MyViewHolder) holder).txtInviteSend.setVisibility(GONE);
                        ((MyViewHolder) holder).txtInviteSend.setText(R.string.invite_sent);
                        break;
                    } else {
                        // ((MyViewHolder) holder).txtInviteSend.setEnabled(false);
                        //  ((MyViewHolder) holder).txtInviteSend.setBackgroundColor(getResources().getColor(R.color.bottom_btn_background));
//                        ((MyViewHolder) holder).txtInviteSend.setVisibility(GONE);
                        ((MyViewHolder) holder).txtInviteSend.setText(getString(R.string.text_send));
                    }
                }

                ((MyViewHolder) holder).itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        row_index = position;
                        user_id = hostList.get(position).getHostId(); //huwavi
                        streamId = hostList.get(position).getStreamname();
                        notifyDataSetChanged();
                        ((MyViewHolder) holder).txtInviteSend.setVisibility(VISIBLE);
                    }
                });

                ((MyViewHolder) holder).txtInviteSend.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (((MyViewHolder) holder).txtInviteSend.getText().toString().equalsIgnoreCase(getString(R.string.text_send))) {
                            bottomDialogForHost.dismiss();
                            sendPkInvite(userList);
                            notifyDataSetChanged();
                        }
                    }
                });
                ((MyViewHolder) holder).txtHostName.setText(hostList.get(position).getHostName() + "");

                Glide.with(context)
                        .load(hostList.get(position).getHostImage())
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(((MyViewHolder) holder).userImage);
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
            int itemCount = hostList.size();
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

            ImageView userImage;

            TextView txtHostName;

            LinearLayout itemLay;

            TextView txtInviteSend;

            public MyViewHolder(View view, @NonNull PkLayoutHostListItemBinding bind) {
                super(view);
                userImage = bind.userImage;
                txtHostName = bind.txtHostName;
                itemLay = bind.itemLay;
                txtInviteSend = bind.txtInviteSend;
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {


            ProgressBar progressBar;

            public FooterViewHolder(View parent, @NonNull ItemLoadingBinding bind) {
                super(parent);
                progressBar = bind.progressBar;
            }
        }

    }

    private void sendPkInvite(StreamersList.Result user) {
        Log.e(TAG, "hello world sendPkInvite: ::::::" + user.getHostId() + "::::" + GetSet.getUserId());
        ZEGOLiveStreamingManager.getInstance()
                .invitePKBattle(user.getHostId(), new UserRequestCallback() {
                    @Override
                    public void onUserRequestSend(int errorCode, String requestID) {
                        Log.e(TAG_ZEGO, "errorCode = " + errorCode + "request" + requestID);
                    }
                });

        hostList_updated.add(user.getHostId());

        Toast.makeText(requireContext(), getString(R.string.request_sent_successfully), Toast.LENGTH_SHORT).show();
        oppUserId = user.getHostId();
        oppStreamName = user.getStreamname();
        updatePKButton();
    }

    private void initiateBattle(String team, StreamDetails partner) {
        Map<String, String> map = new HashMap<String, String>();
        map.put("current_user_id", GetSet.getUserId());
        map.put("type", getPKLiveType());
        map.put("current_stream_id", liveID);
        map.put("zone", "line");
        map.put("zone_duration", txtTimeSelection);
        map.put("selected_battle_user_id", otherUserID);
        map.put("selected_stream_id", otherLiveID);
        map.put("default_duration", "3");
        map.put("pk_id", pk_id);
        if (is2on2PK()) {
//            map.put("team", mainPKBattleTeam);
            map.put("team", team);
            map.put("main_stream_id", getMainStreamName());
            map.put("partner_stream_id", partner.getName());
            map.put("partner_id", partner.getPublisherId());
        }

        Call<Map<String, String>> call = apiInterface.initiateBattle(map);
        call.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    if (response.body() != null) {
                        Map<String, String> map = response.body();
                        if (Objects.equals(map.get("status"), "true")) {
                            handlerWin.removeCallbacks(winRunnable);
                            handlerDraw.removeCallbacks(drawRunnable);
                            pkWinner1.setVisibility(GONE);
                            pkWinner2.setVisibility(GONE);
                            pkDraw.setVisibility(GONE);
                            BattleLay.setVisibility(GONE);
                            BattleID = map.get("battle_id").toString();
                            pk_id = map.get("pk_id").toString();
//                            sendBattle(BattleID, otherLiveID);
//                            sendBattle(BattleID, liveID);
                            startPk.setEnabled(false);
                            startBattlePusher(partner);
                          /*  if(ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null &&
                            ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().pkAcceptedUsersList.size() == 4) {
                           */
                            startPk.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    startPk.setEnabled(true);
                                }
                            }, 10000);
                            //}
//                            startBattle();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
            }
        });
    }


    private void sendBattle(String BattleId, String streamName, String s) {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + s);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
        jsonObject.addProperty(Constants.TAG_TYPE, "to_get_battleid_for_viewers");
        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, streamName);
        jsonObject.addProperty("battle_id", BattleId);
        jsonObject.addProperty("pk_id", pk_id);
        jsonObject.addProperty("to_user_id", s);
        jsonObject.addProperty("battle_started", true);
        jsonObject.addProperty("battle_choosed_duration", Integer.parseInt(txtTimeSelection));
        jsonObject.addProperty("battle_start_time", battleStartTime);
        jsonObject.addProperty("host_id", hostId);
        jsonObject.addProperty("host_name", publisherName);
        jsonObject.addProperty(Constants.TAG_MESSAGE, "" + BattleId);
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());

        Log.e(TAG_ZEGO_PUSHER, "pusher sendBattle params: " + jsonObject);

        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher sendBattle onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher sendBattle failure: " + t);
                    }
                });

    }


    BottomsheetPkInviteBinding bottomsheetPkInviteBinding;
    StreamDetails selectedPartner;
    StreamDetails currentHostUser;
    StreamDetails coHostUser;

    String currentHostTeam = "";

    private void showMatchInviteDialog(String from, JSONObject data) {
        if (MatchInviteDialog != null) {
            MatchInviteDialog = null;
        }

        startBattle = false;

        bottomsheetPkInviteBinding = BottomsheetPkInviteBinding.inflate(LayoutInflater.from(requireContext()));
        MatchInviteDialog = new BottomSheetDialog(requireContext(), R.style.SimpleBottomDialog); // Style here
        MatchInviteDialog.setContentView(bottomsheetPkInviteBinding.getRoot());
        BottomSheetBehavior<View> mBehavior = BottomSheetBehavior.from((View) bottomsheetPkInviteBinding.getRoot().getParent());
        int maxHeight = (DevicePref.getInstance(requireContext()).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100;
        mBehavior.setPeekHeight(maxHeight);
        bottomsheetPkInviteBinding.getRoot().requestLayout();
        MatchInviteDialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        MatchInviteDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                BottomSheetBehavior.from(bottomSheet).setHideable(true);
            }
        });

        Glide.with(requireContext())
                .load(com.cashgate.chobi.model.GetSet.getUserImage())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bottomsheetPkInviteBinding.host1Img);

        Glide.with(requireContext())
                .load(host2Image)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bottomsheetPkInviteBinding.host2Img);

        if (host3Image != null) {
            Glide.with(requireContext())
                    .load(host3Image)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(bottomsheetPkInviteBinding.host3Img);
        }
        if (host4Image != null) {
            Glide.with(requireContext())
                    .load(host4Image)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(bottomsheetPkInviteBinding.host4Img);
        }

        bottomsheetPkInviteBinding.host1Name.setText(GetSet.getUserName() + "");
        bottomsheetPkInviteBinding.host2Name.setText(other_userName2);
        bottomsheetPkInviteBinding.host3Name.setText(other_userName3);
        bottomsheetPkInviteBinding.host4Name.setText(other_userName4);


        if (from.equals("startBattle")) {
            bottomsheetPkInviteBinding.acceptLay.setVisibility(VISIBLE);
            bottomsheetPkInviteBinding.startMatch.setVisibility(GONE);
            MatchInviteDialog.setCancelable(false);
            MatchInviteDialog.setCanceledOnTouchOutside(false);
        } else {
            bottomsheetPkInviteBinding.acceptLay.setVisibility(GONE);
            bottomsheetPkInviteBinding.startMatch.setVisibility(VISIBLE);
            MatchInviteDialog.setCancelable(true);
            MatchInviteDialog.setCanceledOnTouchOutside(true);
            bottomsheetPkInviteBinding.cardHost3.setCardBackgroundColor(Color.TRANSPARENT);
            bottomsheetPkInviteBinding.cardHost2.setCardBackgroundColor(Color.TRANSPARENT);
            bottomsheetPkInviteBinding.cardHost4.setCardBackgroundColor(Color.TRANSPARENT);

            bottomsheetPkInviteBinding.cardHost2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectCard(bottomsheetPkInviteBinding.cardHost2, bottomsheetPkInviteBinding, bottomsheetPkInviteBinding.host2Name);
                    selectedPartner = getPartnerFromHosts(pkViewList, 1);
                }
            });

            bottomsheetPkInviteBinding.cardHost3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectCard(bottomsheetPkInviteBinding.cardHost3, bottomsheetPkInviteBinding, bottomsheetPkInviteBinding.host3Name);
                    selectedPartner = getPartnerFromHosts(pkViewList, 2);
                }
            });

            bottomsheetPkInviteBinding.cardHost4.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectCard(bottomsheetPkInviteBinding.cardHost4, bottomsheetPkInviteBinding, bottomsheetPkInviteBinding.host4Name);
                    selectedPartner = getPartnerFromHosts(pkViewList, 3);
                }
            });
        }
        Log.d(TAG_ZEGO, "pkLiveTypeInShowMatch  " + is2on2PK());

        if (is2on2PK()) {

            bottomsheetPkInviteBinding.lay3.setVisibility(VISIBLE);
            bottomsheetPkInviteBinding.lay4.setVisibility(VISIBLE);


            if (data != null) {

                Log.d(TAG_ZEGO, "pkLiveTypeInShowMatch  1");
                try {

                    ArrayList<StreamDetails> myTeam = new ArrayList<>();
                    ArrayList<StreamDetails> opponentsTeam = new ArrayList<>();

                    JSONArray teamADetails = data.getJSONArray("teamA");
                    JSONArray teamBDetails = data.getJSONArray("teamB");

                    Log.e("PkTeamCheck", "setTeamsInBattleDialog: :::::::4 teamA " + new Gson().toJson(teamADetails) + "\nteamB " + new Gson().toJson(teamBDetails));
                    // Check if user belongs to teamA
                    boolean isMyTeamA = false;
                    for (int i = 0; i < teamADetails.length(); i++) {
                        JSONObject user = teamADetails.getJSONObject(i);
                        if (user.getString("userId").equals(GetSet.getUserId())) {
                            isMyTeamA = true;
                            break;
                        }
                    }

                    // Populate myTeam and opponentTeam based on which team user belongs to
                    if (isMyTeamA) {
                        currentHostTeam = "TeamA";
                        myTeam.add(getCurrentStreamDetails());
                        // Add members to myTeam
                        for (int i = 0; i < teamADetails.length(); i++) {
                            JSONObject user = teamADetails.getJSONObject(i);
                            String userId = user.getString("userId");
                            if (!userId.equals(GetSet.getUserId())) {
                                myTeam.add(setTeamsInBattleDialog(userId));
                            }
                        }
                        // Add members to opponentTeam
                        for (int i = 0; i < teamBDetails.length(); i++) {
                            JSONObject user = teamBDetails.getJSONObject(i);
                            opponentsTeam.add(setTeamsInBattleDialog(user.getString("userId")));
                        }
                    } else {
                        currentHostTeam = "TeamB";
                        myTeam.add(getCurrentStreamDetails());
                        // Add members to myTeam
                        for (int i = 0; i < teamADetails.length(); i++) {
                            JSONObject user = teamADetails.getJSONObject(i);
                            opponentsTeam.add(setTeamsInBattleDialog(user.getString("userId")));
                        }
                        // Add members to opponentTeam
                        for (int i = 0; i < teamBDetails.length(); i++) {
                            JSONObject user = teamBDetails.getJSONObject(i);
                            String userId = user.getString("userId");
                            if (!userId.equals(GetSet.getUserId())) {
                                myTeam.add(setTeamsInBattleDialog(userId));
                            }
                        }
                    }

//                    pairHostID = myTeam.get(1).getUserId();
                    Log.e("PkTeamCheck", "setTeamsInBattleDialog: :::::::18  myteam  " + new Gson().toJson(myTeam) + "\nopp Team  " + new Gson().toJson(opponentsTeam));
                    setImageInBattleLay(bottomsheetPkInviteBinding.host1Img, AdminData.mediaURL + myTeam.get(0).getPublisherImage());
                    bottomsheetPkInviteBinding.host1Name.setText(myTeam.get(0).getPostedBy() + "");

                    setImageInBattleLay(bottomsheetPkInviteBinding.host4Img, AdminData.mediaURL + myTeam.get(1).getPublisherImage());
                    bottomsheetPkInviteBinding.host4Name.setText(myTeam.get(1).getPostedBy() + "");


                    setImageInBattleLay(bottomsheetPkInviteBinding.host2Img, AdminData.mediaURL + opponentsTeam.get(0).getPublisherImage());
                    bottomsheetPkInviteBinding.host2Name.setText(opponentsTeam.get(0).getPostedBy() + "");


                    setImageInBattleLay(bottomsheetPkInviteBinding.host3Img, AdminData.mediaURL + opponentsTeam.get(1).getPublisherImage());
                    bottomsheetPkInviteBinding.host3Name.setText(opponentsTeam.get(1).getPostedBy() + "");


                } catch (Exception ex) {
                    ex.printStackTrace();
                    Log.d(TAG_ZEGO, "pkLiveTypeInShowMatch  1 catch");
                }

            } else {
                Log.d(TAG_ZEGO, "pkLiveTypeInShowMatch  2");
                if (pkViewList != null && pkViewList.size() > 3) {
                    setImageInBattleLay(bottomsheetPkInviteBinding.host1Img, com.cashgate.chobi.model.GetSet.getUserImage());
                    setImageInBattleLay(bottomsheetPkInviteBinding.host2Img, AdminData.mediaURL + pkViewList.get(1).getPublisherImage());
                    setImageInBattleLay(bottomsheetPkInviteBinding.host3Img, AdminData.mediaURL + pkViewList.get(2).getPublisherImage());
                    setImageInBattleLay(bottomsheetPkInviteBinding.host4Img, AdminData.mediaURL + pkViewList.get(3).getPublisherImage());

                    bottomsheetPkInviteBinding.host1Name.setText(GetSet.getUserName() + "");
                    bottomsheetPkInviteBinding.host2Name.setText(pkViewList.get(1).getPostedBy() + "");
                    bottomsheetPkInviteBinding.host3Name.setText(pkViewList.get(2).getPostedBy() + "");
                    bottomsheetPkInviteBinding.host4Name.setText(pkViewList.get(3).getPostedBy() + "");
                }
            }


        } else {

            Glide.with(requireContext())
                    .load(com.cashgate.chobi.model.GetSet.getUserImage())
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(bottomsheetPkInviteBinding.host1Img);

            Glide.with(requireContext())
                    .load(host2Image)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(bottomsheetPkInviteBinding.host2Img);

            bottomsheetPkInviteBinding.host1Name.setText(GetSet.getUserName() + "");
            bottomsheetPkInviteBinding.host2Name.setText(other_userName2 + "");

            bottomsheetPkInviteBinding.lay3.setVisibility(GONE);
            bottomsheetPkInviteBinding.lay4.setVisibility(GONE);
        }

        bottomsheetPkInviteBinding.startMatch.setOnClickListener(v -> {
            if (MatchInviteDialog.isShowing())
                MatchInviteDialog.dismiss();
            winner_annoucement = false;
            if (is2on2PK()) {
                if (selectedPartner != null) {
                    if (from.equals("initiate")) {
                        currentHostTeam = "TeamA";
                    }

                    initiateBattle(getCurrentUserTeam(), selectedPartner);
                } else {
                    Toast.makeText(getContext(), getString(R.string.select_a_partner_host_to_start_battle), Toast.LENGTH_SHORT).show();
                }
            } else {
                initiateBattle(null, null);
            }
        });


        bottomsheetPkInviteBinding.accept.setOnClickListener(v -> {
            if (MatchInviteDialog.isShowing()) {
                MatchInviteDialog.dismiss();
            }
            winner_annoucement = false;
            handlerWin.removeCallbacks(winRunnable);
            handlerDraw.removeCallbacks(drawRunnable);
            pkWinner1.setVisibility(GONE);
            pkWinner2.setVisibility(GONE);
            pkDraw.setVisibility(GONE);
            BattleLay.setVisibility(GONE);
//            acceptBattle("accept");
            acceptBattlePusher("accept");
        });
        bottomsheetPkInviteBinding.decline.setOnClickListener(v -> {
            if (MatchInviteDialog.isShowing()) {
                MatchInviteDialog.dismiss();
            }
            handlerWin.removeCallbacks(winRunnable);
            handlerDraw.removeCallbacks(drawRunnable);
            pkWinner1.setVisibility(GONE);
            pkWinner2.setVisibility(GONE);
            pkDraw.setVisibility(GONE);
            BattleLay.setVisibility(GONE);
//            rejectBattle("reject");
            rejectBattlePusher("reject");
        });
        MatchInviteDialog.show();
    }

    private StreamDetails getCurrentStreamDetails() {
        for (StreamDetails stream : pkViewList) {
            if (stream.getPublisherId().equals(GetSet.getUserId())) {
                return stream;
            }
        }
        return null;
    }

    private StreamDetails setTeamsInBattleDialog(String userID) {
      /*  if (Objects.equals(userID, GetSet.getUserId())) {
            if (Objects.equals(pkViewList.get(0).publisherId, userID)) {
                setImageInBattleLay(bottomsheetPkInviteBinding.host1Img, com.cashgate.chobi.model.GetSet.getUserImage());
                bottomsheetPkInviteBinding.host1Name.setText(GetSet.getUserName() + "");

                setImageInBattleLay(bottomsheetPkInviteBinding.host4Img, AdminData.mediaURL + pkViewList.get(3).getPublisherImage());
                bottomsheetPkInviteBinding.host4Name.setText(pkViewList.get(3).getPostedBy() + "");


                setImageInBattleLay(bottomsheetPkInviteBinding.host2Img, AdminData.mediaURL + pkViewList.get(1).getPublisherImage());
                bottomsheetPkInviteBinding.host2Name.setText(pkViewList.get(1).getPostedBy() + "");


                setImageInBattleLay(bottomsheetPkInviteBinding.host3Img, AdminData.mediaURL + pkViewList.get(2).getPublisherImage());
                bottomsheetPkInviteBinding.host3Name.setText(pkViewList.get(2).getPostedBy() + "");
                return;
            } else {
                for (StreamDetails stream : pkViewList) {
                    if (stream.getPublisherId().equals(GetSet.getUserId())) {
//                        currentUserStream = stream;
//                        currentUserTeam = stream.team;
                        setImageInBattleLay(bottomsheetPkInviteBinding.host1Img, com.cashgate.chobi.model.GetSet.getUserImage());
                        bottomsheetPkInviteBinding.host1Name.setText(GetSet.getUserName() + "");

                        setImageInBattleLay(bottomsheetPkInviteBinding.host4Img, AdminData.mediaURL + pkViewList.get(3).getPublisherImage());
                        bottomsheetPkInviteBinding.host4Name.setText(pkViewList.get(3).getPostedBy() + "");


                        setImageInBattleLay(bottomsheetPkInviteBinding.host2Img, AdminData.mediaURL + pkViewList.get(1).getPublisherImage());
                        bottomsheetPkInviteBinding.host2Name.setText(pkViewList.get(1).getPostedBy() + "");


                        setImageInBattleLay(bottomsheetPkInviteBinding.host3Img, AdminData.mediaURL + pkViewList.get(2).getPublisherImage());
                        bottomsheetPkInviteBinding.host3Name.setText(pkViewList.get(2).getPostedBy() + "");
                        break;
                    }
                }
            }
        } */


        Log.e("PkTeamCheck", "setTeamsInBattleDialog: :::::::1 " + new Gson().toJson(pkViewList) + "::::" + userID);

        if (pkViewList == null && pkViewList.isEmpty()) {
            return null;
        } else {
            for (StreamDetails streams : pkViewList) {
                if (streams.publisherId.equals(userID)) {
                    return streams;
                }
            }
        }

/*
        if (Objects.equals(pkViewList.get(0).publisherId, userID)) {
            Log.e("PkTeamCheck", "setTeamsInBattleDialog: :::::::2" );
            setImageInBattleLay(bottomsheetPkInviteBinding.host1Img, com.cashgate.chobi.model.GetSet.getUserImage());
            bottomsheetPkInviteBinding.host1Name.setText(GetSet.getUserName() + "");
            return pkViewList.get(0);
        } else {
            Log.e("PkTeamCheck", "setTeamsInBattleDialog: :::::::3" );
            for (StreamDetails stream : pkViewList) {
                if (stream.getPublisherId().equals(GetSet.getUserId())) {
                    setImageInBattleLay(bottomsheetPkInviteBinding.host1Img, com.cashgate.chobi.model.GetSet.getUserImage());
                    bottomsheetPkInviteBinding.host1Name.setText(GetSet.getUserName() + "");
                    return stream;
                }
            }
        }*/
        return null;
    }

    private void setImageInBattleLay(ImageView targetView, String image) {
        Glide.with(requireContext())
                .load(image)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(targetView);
    }

  /*  private StreamDetails getPartnerFromHosts(ArrayList<StreamDetails> pkViewList, Integer index) {
        if (pkViewList != null && !pkViewList.isEmpty()) {
            return selectedPartner = pkViewList.get(index);
        }
        return null;
    }*/

    private StreamDetails getPartnerFromHosts(ArrayList<StreamDetails> pkViewList, Integer index) {
        Log.e(TAG, "getPartnerFromHosts : " + index + "hello");
        if (pkViewList != null && !pkViewList.isEmpty() && index != null
                && index >= 0 && index < pkViewList.size()) {
            return selectedPartner = pkViewList.get(index);
        }
        return null;
    }

    private void selectCard(MaterialCardView selectedCard, BottomsheetPkInviteBinding bottomsheetPkInviteBinding, TextView selectedName) {
        bottomsheetPkInviteBinding.cardHost3.setCardBackgroundColor(Color.TRANSPARENT);
        bottomsheetPkInviteBinding.cardHost2.setCardBackgroundColor(Color.TRANSPARENT);
        bottomsheetPkInviteBinding.cardHost4.setCardBackgroundColor(Color.TRANSPARENT);
        // Then safely access views
        bottomsheetPkInviteBinding.host2Name.setTextColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.transparent_semi_dim_black)));
        bottomsheetPkInviteBinding.host3Name.setTextColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.transparent_semi_dim_black)));
        bottomsheetPkInviteBinding.host4Name.setTextColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.transparent_semi_dim_black)));
        selectedName.setTextColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.white)));
        selectedCard.setCardBackgroundColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.transparent_semi_dim_black)));
    }

    public void checkBottomsButtons(String streamName) {
        try {
            ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
            if (localUser != null && ZEGOLiveStreamingManager.getInstance().isAudience(localUser.userID)
                    || ZEGOLiveStreamingManager.getInstance().isCoHost(localUser.userID)) {
                pkButton.setVisibility(GONE);  //todo commanded on aug2
            } else {
                pkButton.setVisibility(GONE);//todo commanded on aug2
            }

            if (localUser != null && ZEGOLiveStreamingManager.getInstance().isAudience(localUser.userID)) {
                menuBinding.switchAudio.setVisibility(GONE);
                menuBinding.switchFlipCamera.setVisibility(GONE);
                menuBinding.switchVideo.setVisibility(GONE);
                live_menu.setVisibility(GONE);
            } else {
                menuBinding.switchAudio.setVisibility(VISIBLE);
                menuBinding.switchFlipCamera.setVisibility(VISIBLE);
                menuBinding.switchVideo.setVisibility(VISIBLE);
                live_menu.setVisibility(VISIBLE);
            }
            updatePKButton();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void getStreamInfo(String streamName, String from) {
        Log.e("AnuPrakash", "pusher getStreamInfo: :::::::" + from);

        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() == null && from != "onPKStarted") {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
            jsonObject.addProperty("channel_name", "private-" + liveID);
            jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
            jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
            jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, streamName);
            if (from.equals("initial")) {
                jsonObject.addProperty("from", "");
            } else {
                jsonObject.addProperty("from", from);
            }

            //NEWLY ADDED 2x2


            Log.e(TAG_ZEGO_PUSHER, "pusher streaminfo param: " + jsonObject);
            pusherService.getstreamInfo(jsonObject).enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    Log.e(TAG, "pusher streaminfo onResponse: " + response.body());
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    Log.e(TAG, "pusher streaminfo failure: " + t);
                }
            });

        } else {
            if (!from.equalsIgnoreCase("initial")) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
                jsonObject.addProperty("channel_name", "private-" + liveID);
                jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
                jsonObject.addProperty("user_type", isHost ? "host" : "viewer");
                jsonObject.addProperty("battle_id", BattleID);
                jsonObject.addProperty("pk_id", pk_id);
                jsonObject.addProperty("pkhost1user_id", hostId);
                jsonObject.addProperty("pkhost1stream_name", liveID);
                jsonObject.addProperty("pkhost2user_id", otherUserID);
                jsonObject.addProperty("pkhost2stream_name", otherLiveID);
                //com.cashgate.chobi.model.GetSet.getUserId()
                //jsonObject.addProperty("for_user_id", GetSet.getUserId());
                String userId = GetSet.getUserId();
                if (userId != null && !userId.isEmpty()) {
                    jsonObject.addProperty("for_user_id", userId);
                } else {
                    jsonObject.addProperty("for_user_id", com.cashgate.chobi.model.GetSet.getUserId());
                }

                //NEWLY ADDED 2x2
                if (is2on2PK()) {
                    if (mainStreamName == null || mainStreamName.isEmpty()) {
                        Log.d("TEST_2X2_PK", "Stream name is null or empty... ");
                        jsonObject.addProperty("main_stream_name", liveID);
                    } else {
                        jsonObject.addProperty("main_stream_name", mainStreamName);
                    }
                }
                Log.d("TEST_2X2_PK", "Get Stream Info : " + jsonObject.toString());

                Log.e(TAG_ZEGO_PUSHER, "pusher pkstreaminfo param: " + jsonObject);
                pusherService.getpkstreamInfo(jsonObject)
                        .enqueue(new Callback<HashMap<String, String>>() {
                            @Override
                            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                                Log.e(TAG, "pusher pkstreaminfo onResponse: " + response.body());
                            }

                            @Override
                            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                                Log.e(TAG, "pusher pkstreaminfo failure: " + t);
                            }
                        });

                if (from.equals("stoppk")) {
                    BattleID = "";
                }

            }
        }
    }


    private String battleStartTime;

    Set<HashMap<String, String>> uniqueSet = new HashSet<>();

    private void subscribeStream(String from, String s) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("text_color", com.cashgate.chobi.model.GetSet.getTextcolor());
        new Handler(Looper.getMainLooper()).post(() -> {
            if (isAdded() && getActivity() != null) {
                Glide.with(requireContext())
                        .load(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .placeholder(R.mipmap.ic_launcher)
                        .into(binding.pkOtherImageVideo);

                Glide.with(requireContext())
                        .load(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .placeholder(R.mipmap.ic_launcher)
                        .into(binding.pkBlurDP2);
            }
        });
        jsonObject.addProperty("version_type", true);

        if (from.equals("single")) {
            jsonObject.addProperty(Constants.USER_TYPE, "viewer");
            jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        } else if (from.equals("cohost")) {
            jsonObject.addProperty(Constants.USER_TYPE, "cohost");
            jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        } else {
            jsonObject.addProperty(Constants.USER_TYPE, "guest");
            jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, otherLiveID);
        }

        jsonObject.addProperty("opponent_channel_name", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? "private-" + otherLiveID : "");

        jsonObject.addProperty("live_type", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? getPKLiveType() : "");
        if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null && ZEGOLiveStreamingManager.getInstance().getPKBattleInfo().pkAcceptedUsersList.size() == 3) {
            jsonObject.addProperty("host_count", "3");
        }
        jsonObject.addProperty("opponent_stream_name", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? otherLiveID : "");
        jsonObject.addProperty(Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId());
        jsonObject.addProperty("publisher_name", publisherName);
        jsonObject.addProperty(Constants.TAG_USER_NAME, com.cashgate.chobi.model.GetSet.getName());
        // GetSet.getUserImage() can be null during cold start; use empty string to avoid NPE.
        String userImage = com.cashgate.chobi.model.GetSet.getUserImage();
        String mediaUrl = AdminData.mediaURL != null ? AdminData.mediaURL : "";
        String cleanedUserImage = userImage != null ? userImage.replace(mediaUrl, "") : "";
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, cleanedUserImage);
        Log.e(TAG_ZEGO_PUSHER, "pusher subscribeStream: params: from::" + s + ":::" + jsonObject);

        pusherService.subscribeStream(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher subscribe onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher subscribe failuer: " + t);
                    }
                });
    }


    private void sendUserJoined() {
        if (isUserJoined) return;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty(Constants.TAG_TYPE, StreamConstants.TAG_STREAM_JOINED);
        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        jsonObject.addProperty(StreamConstants.TAG_TIME, "");
        jsonObject.addProperty("version_type", true);
        jsonObject.addProperty("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
        jsonObject.addProperty("text_color", com.cashgate.chobi.model.GetSet.getTextcolor());
        jsonObject.addProperty("opponent_channel_name", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? "private-" + otherLiveID : "");
        jsonObject.addProperty("opponent_stream_name", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? otherLiveID : "");
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());

        Log.e("Colourtext", "sendUserJoined: "+ com.cashgate.chobi.model.GetSet.getTextcolor());

        if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
            jsonObject.addProperty("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
        } else {
            jsonObject.addProperty("user_level", "-1");
        }
        jsonObject.addProperty("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
        Log.e(TAG_ZEGO_PUSHER, "pusher sendUserJoined params: " + jsonObject);

        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher sendUserJoined onResponse: " + response.body());
                        isUserJoined = true;
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher sendUserJoined failure: " + t);
                    }
                });

    }

    private void checkPk(String from) {
//        getStreamInfo(liveID, from);
    }


    private void sendChat(String follow_type, String username) {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);


        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getUserName());
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
            jsonObject.addProperty("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
        } else {
            jsonObject.addProperty("user_level", "-1");
        }
        jsonObject.addProperty("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
        jsonObject.addProperty("host_id", hostId);
        jsonObject.addProperty("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());
       /* if (selected_text_color != null && selected_text_color.equalsIgnoreCase("FFFFFF")) {
            jsonObject.addProperty("text_color", "");
        } else {
            jsonObject.addProperty("text_color", selected_text_color);
        }*/
        jsonObject.addProperty("text_color", com.cashgate.chobi.model.GetSet.getTextcolor());
        String followedUserName;
        if (follow_type.equals("follow") && username != null) {
            followedUserName = username;
        } else {
            followedUserName = publisherName;
        }
        if (follow_type.equalsIgnoreCase("follow")) {
            jsonObject.addProperty(Constants.TAG_TYPE, follow_type);
            jsonObject.addProperty(Constants.TAG_MESSAGE, GetSet.getUserName() + " followed " + followedUserName);
        } else {
            jsonObject.addProperty(Constants.TAG_TYPE, Constants.TAG_TEXT);
            jsonObject.addProperty(Constants.TAG_MESSAGE, "" + edtMessage_new.getText());
        }
        HashMap<String, String> map = new HashMap<>();
        map.put(Constants.TAG_USER_ID, GetSet.getUserId());
        map.put(Constants.TAG_USER_NAME, GetSet.getUserName());
        map.put(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        map.put("text_color", com.cashgate.chobi.model.GetSet.getTextcolor());
        if (!com.cashgate.chobi.model.GetSet.isHide_my_level()) {
            map.put("user_level", com.cashgate.chobi.model.GetSet.getLevel() + "");
        }
        map.put("last_gifted_date", com.cashgate.chobi.model.GetSet.getLast_gifted_date());
        map.put(StreamConstants.TAG_STREAM_NAME, liveID);
        if (follow_type.equalsIgnoreCase("follow")) {
            map.put(Constants.TAG_MESSAGE, "" + GetSet.getUserName() + " followed " + followedUserName);
            map.put(Constants.TAG_TYPE, follow_type);
        } else {
            map.put(Constants.TAG_MESSAGE, "" + edtMessage_new.getText());
            map.put(Constants.TAG_TYPE, Constants.TAG_TEXT);
        }
        map.put("verified_user", com.cashgate.chobi.model.GetSet.getVerified_user());
        //addComment(map); //myself newly added
        /*  edtMessage.getText().clear();*/
        edtMessage_new.getText().clear();
        map.put("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());

        Log.e(TAG_ZEGO_PUSHER, "pusher sendChat params: " + map);

        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher sendChat onResponse: " + response.body());
                        safeDismissCommentEditDialog();
                        //myself commented
                        if (response.isSuccessful() && response.body() != null) {
                            HashMap<String, String> responseMap = response.body();
                            String status = responseMap.get("status");
                            String message = responseMap.get("message");
                            if ("true".equalsIgnoreCase(status)) {
                                Log.d(TAG, "Comment allowed");
                                addComment(map);
                            } else {
                                Log.w(TAG, "Comment blocked: " + message);
                            }
                        } else {
                            Log.e(TAG, "pusher sendChat: response unsuccessful or empty");
                        }
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher sendChat failure: " + t);
                        safeDismissCommentEditDialog();
                    }
                });
    }

    private void safeDismissCommentEditDialog() {
        SafeDialogUtil.dismiss(this, commentEditDialog);
    }

    public void unSubscribeStream(String user_id) {
        try {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
            jsonObject.addProperty("channel_name", "private-" + liveID);
            jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);
            jsonObject.addProperty(Constants.TAG_USER_ID, user_id);
            jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
            jsonObject.addProperty("live_type", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? getPKLiveType() : "");
            jsonObject.addProperty("opponent_stream_name", ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null ? otherLiveID : "");
            Log.e(TAG_ZEGO_PUSHER, "pusher unSubscribeStream: params " + jsonObject.toString());
            pusherService.unsubscribeStream(jsonObject)
                    .enqueue(new Callback<HashMap<String, String>>() {
                        @Override
                        public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                            Log.e(TAG, "pusher unsubscribe onResponse: " + response.body());
                            // pusher.unsubscribe("private-" + liveID);
                        }

                        @Override
                        public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                            Log.e(TAG, "pusher unsubscribe failure: " + t);
                        }
                    });
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void unSubscribeStreamGuest() {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);
        jsonObject.addProperty("opponent_channel_name", "private-" + otherLiveID);

        jsonObject.addProperty(Constants.TAG_USER_ID, GetSet.getUserId());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, otherLiveID);

        Log.e(TAG_ZEGO_PUSHER, "pusher unSubscribeStreamGuest params: " + jsonObject);

        pusherService.unsubscribeStream(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher unSubscribeStreamGuest onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher unSubscribeStreamGuest failure: " + t);
                    }
                });
    }


    int tc, tp;


    private void livestopstream() {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("socket_id", pusher.getConnection().getSocketId());
        jsonObject.addProperty("channel_name", "private-" + liveID);

        jsonObject.addProperty(Constants.TAG_TYPE, "livestopstream");
        jsonObject.addProperty(Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId());
        jsonObject.addProperty(Constants.TAG_USER_NAME, com.cashgate.chobi.model.GetSet.getName());
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage());
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID);
        jsonObject.addProperty("host_id", hostId);
        jsonObject.addProperty("crown_url",com.cashgate.chobi.model.GetSet.getIs_crown_url());

        Log.e(TAG_ZEGO_PUSHER, "pusher live stop params: " + jsonObject);

        pusherService.sendMessagePusher(jsonObject)
                .enqueue(new Callback<HashMap<String, String>>() {
                    @Override
                    public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                        Log.e(TAG, "pusher live stop onResponse: " + response.body());
                    }

                    @Override
                    public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                        Log.e(TAG, "pusher live stop failure: " + t);
                    }
                });

    }

    boolean foundMatch = false;
    String targetStreamId = "";
    StreamDetails pk_stream_details_host_one, pk_stream_details_host_two, pk_stream_details_host_three, pk_stream_details_host_four;


    String other_liveId, other_userName1, other_userName2, other_userName3, other_userName4, other_userId, other_userImage, other_userGem;
    boolean winner_annoucement = false;
    int gem_earned_host1 = 0, blast_like_gems_host1 = 0, twox_gems_host1 = 0, threex_gems_host1 = 0,
            total_without_blast_host1 = 0, total_without_blast_host2 = 0, total_pk_gems_host1 = screenWidth / 2;
    int gem_earned_host2 = 0, blast_like_gems_host2 = 0, twox_gems_host2 = 0, threex_gems_host2 = 0, total_pk_gems_host2 = screenWidth / 2;
    boolean isBattleStarted = false;

    public void startTimerForViewer(String startTime, int duration, String bottleTime) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        inputFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        Log.d(TAG, "startTimerForViewer_bottleTime: " + bottleTime);

        for (Map<String, String> map : AdminData.battle_durations) {
            if (Integer.parseInt(map.get("match_duaration")) == duration) {
                AdminData.two_x_duration = Integer.parseInt(map.get("two_x_duration")) * 60;
                AdminData.three_x_duration = Integer.parseInt(map.get("three_x_duration")) * 60;
                break;
            }
        }

        try {
            long timeInMilliseconds = System.currentTimeMillis();
            Date date = inputFormat.parse(startTime);
            long currentTimeMillis = timeInMilliseconds;
            Log.d(TAG, "startTimerForViewer_currentTimeMillis: " + currentTimeMillis + "::::::" + timeInMilliseconds);
            long elapsedMillis = currentTimeMillis - date.getTime();
            long remainingSeconds = (duration * 60) - (elapsedMillis / 1000);
            if (remainingSeconds > 0) {
                long hours = remainingSeconds / 3600;
                long minutes = (remainingSeconds % 3600) / 60;
                long secs = remainingSeconds % 60;
                resetGunView();
                BattleLay.setVisibility(VISIBLE);
                showVsAnimation();
                startCountDown((int) hours, (int) minutes, (int) secs, "onPk", "startTimerForViewer", duration * 60, "");
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }


    Runnable winRunnable = new Runnable() {
        @Override
        public void run() {
//            BattleID = "";
            Log.e(TAG, "winner_anouncement");
            pkWinner1.setVisibility(GONE);
            pkWinner2.setVisibility(GONE);
            BattleLay.setVisibility(GONE);
            handleHostButtonOnPKEnd();
            getStreamInfo(liveID, "stoppk");
        }
    };

    public void showWinnerAnnouncement2On2(String winner_id, Map<String, Object> response) {

        try {


            pkWinner1.setVisibility(VISIBLE);
            pkWinner2.setVisibility(VISIBLE);
            String team = Objects.requireNonNull(response.get("winner_team")).toString();
            Log.d(TAG_ZEGO, "STOP-PK-MAIN-STREAM" + mainPKBattleTeam + "winner_team" + team);
            if (getCurrentUserTeam().equals(team)) {
                Log.d(TAG_ZEGO, "STOP-PK-MAIN-STREAM-INSIDE-IF" + mainPKBattleTeam);
                Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                        R.drawable.win : R.drawable.victory_emoji).into(pkWinner1);
                Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                        R.drawable.sad : R.drawable.lose_emoji).into(pkWinner2);
            } else {
                Log.d(TAG_ZEGO, "STOP-PK-MAIN-STREAM-INSIDE-ELSE" + mainPKBattleTeam);
                Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                        R.drawable.sad : R.drawable.lose_emoji).into(pkWinner1);
                Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                        R.drawable.win : R.drawable.victory_emoji).into(pkWinner2);
            }
            winner_annoucement = false;
            isBattleStarted = false;
//        setGunView(total_pk_gems_host1,total_pk_gems_host2,"stoppk");
            handlerWin.postDelayed(winRunnable, 15000);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showWinnerAnnouncement(String winner_id, Map<String, String> map) {

        if (isAdded() && getActivity() != null) {
            pkWinner1.setVisibility(VISIBLE);
            pkWinner2.setVisibility(VISIBLE);

            if (winner_id.equalsIgnoreCase(hostId)) {
                if (user_type.equals("viewer") && map.get("time_reached").equalsIgnoreCase("false") && hostId.equalsIgnoreCase(map.get("ended_by"))) {
                    Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                            R.drawable.sad : R.drawable.lose_emoji).into(pkWinner1);
                    Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                            R.drawable.win : R.drawable.victory_emoji).into(pkWinner2);
                } else {
                    Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                            R.drawable.win : R.drawable.victory_emoji).into(pkWinner1);
                    Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                            R.drawable.sad : R.drawable.lose_emoji).into(pkWinner2);
                }
            } else {
                Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                        R.drawable.sad : R.drawable.lose_emoji).into(pkWinner1);
                Glide.with(requireContext()).load(LocaleManager.isRTL() ?
                        R.drawable.win : R.drawable.victory_emoji).into(pkWinner2);
            }

            winner_annoucement = false;
            isBattleStarted = false;


            handlerWin.postDelayed(winRunnable, 15000);
        }
    }

    private boolean checkUserOnline(String userId) {
        boolean isOnline = false;
        Log.e(TAG_Updatestream, zimstate + " : zimstateTEST");
        if (zimstate == ZIMConnectionState.CONNECTED) {
            for (int i = 0; i < tempViewList.size(); i++) {
                if (tempViewList.get(i).getUserId().equals(userId)) {
                    isOnline = true;
                    break;
                }
            }

        }

        return isOnline;
    }

    //* end socket work *//

    private void updateGemView() {
        if (!isBattleStarted) {
            Log.e("size:", gemList.size() + "");
            if (gemList.isEmpty()) {
                Log.e("PrakashMani", "Gem Earned6" + gemList.get(0).getGemEarned());
                tv_diamond.setText("0");
            } else {
                Log.e("PrakashMani", "Gem Earned7" + gemList.get(0).getGemEarned());
                int value = gemList.get(0).getGemEarned();
                tv_diamond.setText(Util.formatNumberToAbbreviation(value) + "");
            }
        }
    }

    private Locale usLocale;
    String minimized_time;
    // Add as a field in the class
    private boolean loggedThreeXStart = false;
    private boolean loggedThreeXEnd = false;

    private void startCountDown(int hour, int mints, int secon, String from, String tag, int duration, String requestID) {
        binding.txtRemainingTime.setVisibility(VISIBLE);
        binding.linearTimerLayout.setVisibility(VISIBLE);
        startPk.setVisibility(GONE);
        //1 hour 60mins
        // here (60(1 Hour) * 60)
        // int interval = (int) ((60  60)  1000);

        hour = ((hour * 60) * 60) * 1000;
        mints = (mints * 60) * 1000;
        secon = secon * 1000;

        int interval = hour + mints + secon;
        Log.e(TAG, "start time" + interval + "");

        if (/*from.equals("pkStart") &&*/ counter != null) {
            counter.cancel();
        }

        counter = new CountDownTimer(interval, 1000) {
            public void onTick(long millisUntilFinished) {
                long secondsRemaining = millisUntilFinished / 1000;
                int twox_timer = duration - AdminData.two_x_duration;
                int threex_timer = duration - AdminData.three_x_duration;
              /*  int twox_timer_stop = duration - AdminData.two_x_duration - 10;
                int threex_timer_stop = duration - AdminData.three_x_duration - 10;*/

                int twox_timer_stop = duration - AdminData.two_x_duration - AdminData.two_x_duration_gapseconds;
                int threex_timer_stop = duration - AdminData.three_x_duration - AdminData.three_x_duration_gapseconds;

                // Used for formatting digit to be in 2 digits only
                NumberFormat f = new DecimalFormat("00");
                usLocale = new Locale("en", "US");
                f = f.getInstance(usLocale);

                long hour = (millisUntilFinished / 3600000) % 24;
                long min = (millisUntilFinished / 60000) % 60;
                long sec = (millisUntilFinished / 1000) % 60;
                String hours, mins, secs;
                long hour_final = Long.parseLong(f.format(hour));
                if (hour_final > 9) {
                    // nothing
                    hours = hour_final + "";
                } else {
                    hours = "0" + hour_final;
                }

                long hour_mins = Long.parseLong(f.format(min));
                if (hour_mins > 9) {
                    mins = hour_mins + "";
                } else {
                    mins = "0" + hour_mins;
                }

                long hour_secs = Long.parseLong(f.format(sec));
                if (hour_secs > 9) {
                    secs = hour_secs + "";
                } else {
                    secs = "0" + hour_secs;
                }

                if (from.equals("requestPk")) {
                    binding.txtRemainingTime.setText(/*"Request Lap " +*/ mins + ":" + secs);
                } else if (from.equals("onPk")) {
                    binding.txtRemainingTime.setText(/*getString(R.string.victory_lap) + */mins + ":" + secs);
                    if (secondsRemaining <= twox_timer && secondsRemaining >= twox_timer_stop) {
                        //Log.e(TAG, "onTick: :::::::::::::::160-150:::::" + secondsRemaining);
                        boost_type = "2x";
                        binding.txtTimerType.setVisibility(VISIBLE);
                        binding.txtTimerType.setText("2x");
                    } else if (secondsRemaining <= threex_timer && secondsRemaining >= threex_timer_stop) {
                        // Log.e(TAG, "onTick: :::::::::::::::150-0:::::" + secondsRemaining);
                        boost_type = "3x";
                        binding.txtTimerType.setVisibility(VISIBLE);
                        binding.txtTimerType.setText("3x");
                    } else {
                        //   Log.e(TAG, "onTick: :::::::::::::::180-160:::::" + secondsRemaining);
                        boost_type = "1x";
                        binding.txtTimerType.setVisibility(GONE);
                    }
                }
                SharedPref.putString(SharedPref.TAG_MINIMISED_TIME, "Nothing");
            }

            // When the task is over it will print 00:00:00 there
            public void onFinish() {
                try {
                    if (from.equals("requestPk")) {
                        if (requestID != null && !requestID.equals("")) {
                            ZEGOLiveStreamingManager.getInstance().rejectPKBattle(requestID);
                            if (startPKDialog != null && startPKDialog.isVisible()) {
                                startPKDialog.dismiss();
                            }
                        }
                    } else if (from.equals("onPk")) {
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                isTimereached = "true";
                                if(isAdded()) {
                                    stopPkRoom(isTimereached, "", AppUtils.getCurrentUTCTime(requireActivity()), tag);
                                }
                            }
                        }, 2000);
                    }
                    binding.txtRemainingTime.setText("00:00");
                    SharedPref.putString(SharedPref.TAG_MINIMISED_TIME, "00:00:00");
                    binding.txtRemainingTime.setVisibility(GONE);
                    binding.linearTimerLayout.setVisibility(GONE);
                } catch (Exception e) {
                    Log.e(TAG, "onFinish: "+e.getMessage() );
                }
            }
        }.start();
    }

    private void initPowerOptions() {
        powerManager = (PowerManager) getActivity().getSystemService(POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(
                PowerManager.SCREEN_BRIGHT_WAKE_LOCK | PowerManager.ACQUIRE_CAUSES_WAKEUP, TAG_CPU_WAKELOCK);
        wakeLock.acquire(600000);
        isScreenOn = powerManager.isInteractive();
    }

    public void releaseWakeLock() {
        if (wakeLock != null && wakeLock.isHeld())
            wakeLock.release();
    }

    public void turnOnScreen() {
        releaseWakeLock();
        if (!isScreenOn) {
            if (!wakeLock.isHeld()) {
                wakeLock.acquire();
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                requireActivity().setShowWhenLocked(true);
                requireActivity().setTurnScreenOn(true);

            }
            isScreenOn = true;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent sensorEvent) {

        if (sensorEvent.values[0] == 0) {
            //TODO Turn on screen
            turnOnScreen();
        } else {
            //TODO Turn off screen
            turnOffScreen();
        }

    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

    private static final String TAG_CPU_WAKELOCK = "MyApp::MyWakelockTag";

    public void turnOffScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            releaseWakeLock();
            wakeLock = powerManager.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, TAG_CPU_WAKELOCK);
            wakeLock.acquire();
        } else {
            getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        isScreenOn = false;
    }


    public class GemsAdapter extends RecyclerView.Adapter {

        private final Context context;
        private List<GemsStoreResponse.GemsList> gemsList = new ArrayList<>();
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;
        Typeface typefaceLight = null, typefaceRegular;

        public GemsAdapter(Context context, List<GemsStoreResponse.GemsList> gemsList) {
            this.context = context;
            this.gemsList = gemsList;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                typefaceLight = getResources().getFont(R.font.font_light);
                typefaceRegular = getResources().getFont(R.font.font_regular);
            } else {
                typefaceLight = ResourcesCompat.getFont(context, R.font.font_light);
                typefaceRegular = ResourcesCompat.getFont(context, R.font.font_regular);
            }
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            Log.e("Gift", "onCreateViewHolder: "+viewType);
            if (viewType == VIEW_TYPE_ITEM) {
                View itemView = LayoutInflater.from(context).inflate(R.layout.item_gems_store, parent, false);
                viewHolder = new MyViewHolder(itemView, ItemGemsStoreBinding.bind(itemView));
            } else if (viewType == VIEW_TYPE_PLACEHOLDER) {
                View itemView = LayoutInflater.from(context).inflate(R.layout.placeholder_gems_store, parent, false);
                viewHolder = new PlaceHolder(itemView);
            } else if (viewType == VIEW_TYPE_BANNER) {
                View v;
                if (com.cashgate.chobi.model.GetSet.getPremiumMember() != null && com.cashgate.chobi.model.GetSet.getPremiumMember().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                    v = LayoutInflater.from(requireContext()).inflate(R.layout.layout_prime_banner, parent, false);
                    viewHolder = new PrimeViewHolder(v, LayoutPrimeBannerBinding.bind(v));
                } else if (com.cashgate.chobi.model.GetSet.isOncePurchased()) {
                    v = LayoutInflater.from(requireContext()).inflate(R.layout.layout_renewal_banner, parent, false);
                    viewHolder = new RenewalViewHolder(v, LayoutRenewalBannerBinding.bind(v));
                } else {
                    v = LayoutInflater.from(requireContext()).inflate(R.layout.layout_prime_banner, parent, false);
                    viewHolder = new PrimeViewHolder(v, LayoutPrimeBannerBinding.bind(v));
                }
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(requireContext()).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof MyViewHolder) {
                final GemsStoreResponse.GemsList gems = gemsList.get(position);
                ((MyViewHolder) holder).txtGemsCount.setText("" + Math.round(gems.getGemCount()));
                ((MyViewHolder) holder).txtPrice.setText(gems.getGemPrice());
                Glide.with(context)
                        /*.load(Constants.GEMS_IMAGE_URL + gems.getGemIcon())*/
                        .load(gems.getGemIcon())
                        .apply(new RequestOptions().placeholder(R.drawable.diamond).error(R.drawable.diamond).dontAnimate().diskCacheStrategy(DiskCacheStrategy.ALL))
                        .into(((MyViewHolder) holder).giftImage);
            } else if (holder instanceof PlaceHolder) {

            } else if (holder instanceof PrimeViewHolder) {
                if (com.cashgate.chobi.model.GetSet.getPremiumMember() != null && com.cashgate.chobi.model.GetSet.getPremiumMember().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                    ((PrimeViewHolder) holder).btnSubscribe.setVisibility(GONE);
                    ((PrimeViewHolder) holder).premiumLay.setVisibility(GONE);
                    ((PrimeViewHolder) holder).subscribeLay.setVisibility(GONE);
                } else {
                    ((PrimeViewHolder) holder).premiumLay.setVisibility(GONE);
                    ((PrimeViewHolder) holder).btnSubscribe.setVisibility(GONE);
                    ((PrimeViewHolder) holder).subscribeLay.setVisibility(GONE);
                }
                ((PrimeViewHolder) holder).txtPrimeTitle.setText(AppUtils.getPrimeTitle(context));
                ((PrimeViewHolder) holder).txtPrice.setText(AppUtils.getPrimeContent(context));
            } else if (holder instanceof RenewalViewHolder) {
                RenewalViewHolder renewalViewHolder = (RenewalViewHolder) holder;
                ((RenewalViewHolder) holder).renewalLay.setVisibility(GONE);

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
            else if (gemsList == null || gemsList.size() == 0 ||
                    position > gemsList.size() || gemsList.get(position) == null)
                return VIEW_TYPE_PLACEHOLDER;
            else if (gemsList.get(position).getViewType() == VIEW_TYPE_BANNER) {
                return VIEW_TYPE_BANNER;
            } else
                return VIEW_TYPE_ITEM;
        }

        @Override
        public int getItemCount() {
            int itemCount = gemsList.size();
            if (showLoading)
                itemCount++;
            return itemCount;
        }

        public boolean isPositionFooter(int position) {
            return position == getItemCount() - 1 && showLoading;
        }

        public void showLoading(boolean value) {
            showLoading = value;
            notifyDataSetChanged();
        }

        public class MyViewHolder extends RecyclerView.ViewHolder {


            ImageView giftImage;

            TextView txtGemsCount;

            TextView txtPrice;

            CardView itemLay;

            public MyViewHolder(View view, @NonNull ItemGemsStoreBinding bind) {
                super(view);
                giftImage = bind.giftImage;
                txtGemsCount = bind.txtGemsCount;
                txtPrice = bind.txtPrice;
                itemLay = bind.itemLay;
                txtGemsCount.setTypeface(typefaceRegular);
                txtPrice.setTypeface(typefaceRegular);

                bind.itemLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        onViewClicked();
                        Log.e(TAG, "onProductDetailsResponse:3" );
                    }
                });
            }


            public void onViewClicked() {
                isGoneForRecharge = true;
                App.preventMultipleClick(itemView);
                purchaseSku = gemsList.get(getAdapterPosition()).getGemTitle();
                initBilling(true);
                Log.e(TAG, "onProductDetailsResponse:3" );
            }
        }

        public class PlaceHolder extends RecyclerView.ViewHolder {

            ShimmerFrameLayout shimmerLayout;

            public PlaceHolder(View view) {
                super(view);
                shimmerLayout = view.findViewById(R.id.shimmerLayout);
            }
        }

        public class FooterViewHolder extends RecyclerView.ViewHolder {


            ProgressBar progressBar;

            public FooterViewHolder(View parent) {
                super(parent);
                progressBar = parent.findViewById(R.id.progressBar);
            }
        }

        public class PrimeViewHolder extends RecyclerView.ViewHolder {

            /*Subscribe Lay*/

            TextView txtPrice;

            Button btnSubscribe;

            MaterialCardView subscribeLay;

            TextView txtPrimeTitle;

            RelativeLayout premiumLay;

            RelativeLayout primeBgLay;


            public PrimeViewHolder(View parent, @NonNull LayoutPrimeBannerBinding bind) {
                super(parent);
                txtPrice = bind.txtPrice;
                btnSubscribe = bind.btnSubscribe;
                subscribeLay = bind.subscribeLay;
                premiumLay = bind.premiumLay;
                primeBgLay = bind.primeBgLay;
                txtPrimeTitle = bind.txtPrimeTitle;
                txtPrimeTitle.setTypeface(typefaceLight);
                txtPrice.setTypeface(typefaceLight);
                btnSubscribe.setTypeface(typefaceLight);

                bind.subscribeLay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (com.cashgate.chobi.model.GetSet.getPremiumMember() != null && !com.cashgate.chobi.model.GetSet.getPremiumMember().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                            App.preventMultipleClick(btnSubscribe);
                            App.preventMultipleClick(subscribeLay);
                            startActivity(new Intent(requireContext(), PrimeActivity.class));
                        }
                    }
                });
            }
        }

        public class RenewalViewHolder extends RecyclerView.ViewHolder {

            Button btnRenewal;

            RelativeLayout renewalBgLay;

            MaterialCardView renewalLay;

            TextView txtRenewalTitle;

            TextView txtRenewalDes;

            public RenewalViewHolder(View parent, @NonNull LayoutRenewalBannerBinding bind) {
                super(parent);
                btnRenewal = bind.btnRenewal;
                renewalBgLay = bind.renewalBgLay;
                renewalLay = bind.renewalLay;
                txtRenewalTitle = bind.txtRenewalTitle;
                txtRenewalDes = bind.txtRenewalDes;
                RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                params.setMargins(5, 10, 5, 30);
                renewalLay.setLayoutParams(params);
                txtRenewalTitle.setTypeface(typefaceLight);
                txtRenewalDes.setTypeface(typefaceLight);
                btnRenewal.setTypeface(typefaceLight);
                btnRenewal.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (com.cashgate.chobi.model.GetSet.getPremiumMember() != null && !com.cashgate.chobi.model.GetSet.getPremiumMember().equals(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {
                            App.preventMultipleClick(btnRenewal);
                            App.preventMultipleClick(renewalLay);
                            startActivity(new Intent(requireContext(), PrimeActivity.class));
                        }
                    }
                });
            }


        }
    }

    private void getStreamViewersInfo(String from) {

        //Aug 19
        LiveViewersListBtmsheet.Companion.getInstance(
                from,
                liveID,
                guestRequestedUsers,
                viewer -> {
                    getProfile(viewer.getUserId(), "profile");
                    return null;
                },
                viewer -> {
                    if (!checkUserInRequestList(viewer.getUserId())) {
                        String[] mRoomRequestID = {null};
                        ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                        ZEGOSDKUser hostUser = ZEGOLiveStreamingManager.getInstance().getHostUser();

                        // Null check for localUser and hostUser
                        if (hostUser == null) {
                            Log.e(TAG, "localUser or hostUser is null");
                            return null;  // Early return to avoid crash
                        }

                        RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(mRoomRequestID[0]);
                        if (roomRequest == null) {
                            JSONObject jsonObject = new JSONObject();
                            try {
                                jsonObject.put("room_request_type", RoomRequestType.INVITE_COHOST);
                            } catch (JSONException e) {

                            }
                            ZEGOSDKManager.getInstance().zimService.sendRoomRequest(hostUser.userID, jsonObject.toString(),
                                    new RoomRequestCallback() {
                                        @Override
                                        public void onRoomRequestSend(int errorCode, String requestID) {
                                            Log.d(TAG_ZEGO, "onRoomRequestSend");
                                            if (errorCode == 0) {
                                                Toast.makeText(requireContext(), getString(R.string.request_send_successfully), Toast.LENGTH_SHORT).show();
                                                mRoomRequestID[0] = requestID;
                                                Log.e(TAG, "onRoomRequestSend: ::::::::::" + errorCode + ":::" + requestID);
                                                sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), "0");
                                            }
                                        }
                                    });
                        }


                    } else {
                        Toast.makeText(requireContext(), getString(R.string.already_request_received_from_this_guest), Toast.LENGTH_SHORT).show();
                    }
                    return null;
                },
                () -> {
                    isViewTapped = false;
                    openGiftDialog("", "");
                    return null;
                }
        ).show(getParentFragmentManager(), "LiveViewersList");

        //Aug 19 , I commented previosuly working fine, for crash i changed this to above
       /* LiveViewersListBtmsheet.Companion.getInstance(
                requireContext(),
                getParentFragmentManager(),
                from,
                liveID,
                guestRequestedUsers,
                new Function1<StreamDetails.LiveViewers, Unit>() {
                    @Override
                    public Unit invoke(StreamDetails.LiveViewers viewer) {
                        getProfile(viewer.userId, "profile");
                        return null;
                    }
                }, new Function1<StreamDetails.LiveViewers, Unit>() {
                    @Override
                    public Unit invoke(StreamDetails.LiveViewers viewer) {
                        if (!checkUserInRequestList(viewer.getUserId())) {
                            String[] mRoomRequestID = {null};
                            ZEGOSDKUser localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser();
                            ZEGOSDKUser hostUser = ZEGOLiveStreamingManager.getInstance().getHostUser();

                            // Null check for localUser and hostUser
                            if (hostUser == null) {
                                Log.e(TAG, "localUser or hostUser is null");
                                return null;  // Early return to avoid crash
                            }

                            RoomRequest roomRequest = ZEGOSDKManager.getInstance().zimService.getRoomRequestByRequestID(mRoomRequestID[0]);
                            if (roomRequest == null) {
                                JSONObject jsonObject = new JSONObject();
                                try {
                                    jsonObject.put("room_request_type", RoomRequestType.INVITE_COHOST);
                                } catch (JSONException e) {

                                }
                                ZEGOSDKManager.getInstance().zimService.sendRoomRequest(hostUser.userID, jsonObject.toString(),
                                        new RoomRequestCallback() {
                                            @Override
                                            public void onRoomRequestSend(int errorCode, String requestID) {
                                                Log.d(TAG_ZEGO, "onRoomRequestSend");
                                                if (errorCode == 0) {
                                                    Toast.makeText(requireContext(), getString(R.string.request_send_successfully), Toast.LENGTH_SHORT).show();
                                                    mRoomRequestID[0] = requestID;
                                                    Log.e(TAG, "onRoomRequestSend: ::::::::::" + errorCode + ":::" + requestID);
                                                    sendRequestAsCohost("host", viewer.getUserName(), viewer.getUserId(), "0");
                                                }
                                            }
                                        });
                            }


                        } else {
                            Toast.makeText(requireContext(), getString(R.string.already_request_received_from_this_guest), Toast.LENGTH_SHORT).show();
                        }

                        return null;
                    }
                }, new Function0<Unit>() {
                    @Override
                    public Unit invoke() {
                        isViewTapped = false;
                        openGiftDialog("", "");
                        return null;
                    }
                }
        );*/

    }

    public class StreamReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            // Handle the broadcast event here
            if (intent.getAction() != null && intent.getAction().equals("streamBlocked")) {
                Log.e("streamBlocked", String.valueOf(isHost + "--" + ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null));
                if (isHost) {
                    guestRequestedUsers.clear();
                    if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                        if (BattleID.equals("") || BattleID == null) {
                            // endOrQuitePkBattleStream();
                            streamersLeft();
                            unSubscribeStreamGuest();
                        } else {
                            if (isBattleStarted) {
                                endBattlePusher();
                                isBattleStarted = false;
                            } else {
                                // endOrQuitePkBattleStream();
                                streamersLeft();
                                unSubscribeStreamGuest();
                            }
                        }
                    } else {
                        stopStream("close dialog", "");
                        livestopstream();   //BroadcastReceiver
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                    }
                } else {

                    if (ZEGOLiveStreamingManager.getInstance().isCoHost(com.cashgate.chobi.model.GetSet.getUserId())) {
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                        micStatus = false;
                        ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
                        ZEGOSDKManager.getInstance().expressService.openCamera(false);
                        ZEGOSDKManager.getInstance().expressService.stopPreview();
                        ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
                        subscribeStream("single", "closedialog");
                        handView.setVisibility(VISIBLE);
                        menuBinding.filterLay.setVisibility(GONE);
                        mlsTxt.setVisibility(VISIBLE);
                        //feb1 mlsTxt.setText("Multilive");
                        getStreamInfo(liveID, "cohost exist");
                        binding.liveCohostView.updateList();

                        if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                            bottomDialogForGift.dismiss();
                        }

                        if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                            giftDialogForMulti.dismiss();
                        }
                    } else {
                        unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                        ZEGOSDKManager.getInstance().logoutRoom(null);
                        requireActivity().getSupportFragmentManager().popBackStack();
                        userLists.clear();
                        a_viewer_list.clear();
                        b_viewer_list.clear();
                    }
                }
            } else if (intent.getAction() != null && intent.getAction().equals("switchLive")) {
                // closeConfirmDialog("");
                closeConfirmDialog();
            }
        }

    }

    Animation slideInAnimation, slideOutAnimation;

    public void galaxyGiftAnimation() {
        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {

                try {
                    if (galaxyArray != null && galaxyArray.length() > 0) {
                        JSONObject data = galaxyArray.getJSONObject(0);

                        String type = data.getString("type");

                        switch (type) {
                            case "galaxy_gift":
                                String gft_img = AdminData.mediaURL + data.optString("gift_icon");
                                String gft_id = data.optString("gift_id");
//                                int gft_count =2 /*data.optString("gift_count")*/;
                                String msg = String.format(getString(R.string.s_sent_a_galaxy_gift_s_to_s), data.optString("user_name"), data.optString("gift_title"), data.optString("receiver_name"));

                                Log.e(TAG, "PushergalaxyGiftAnimation: :::::::" + galaxyArray.toString());

                                // Create a SpannableString to apply color to the gift_title
                                SpannableString spannableString = new SpannableString(msg);

                                // Find the start and end indices of the gift_title in the message
                                int startIndex = msg.indexOf(data.optString("gift_title"));
                                int endIndex = startIndex + data.optString("gift_title").length();

                                // Set the color (you can use any color you want)
                                int color = Color.YELLOW;

                                // Apply the color to the gift_title part of the string
                                spannableString.setSpan(new ForegroundColorSpan(color), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

                                binding.galaxyGiftTxt.setText(spannableString);

                                Glide.with(requireContext())
                                        .load(gft_img)
                                        .placeholder(R.mipmap.ic_launcher)
                                        .error(R.mipmap.ic_launcher)
                                        .into(binding.galaxyGiftImg);

                                binding.galaxyGiftLay.setOnClickListener(v -> {
                                    App.preventMultipleClick(v);
                                    isViewTapped = false;
                                    selected_userId_forGift = hostId;
                                    selected_userName_forGift = publisherName;
                                    openGiftDialog("galaxyGift", gft_id);
                                });

                                break;
                            case "high_level_viewer":
                                msg = String.format(getString(R.string.s_joined_on_s_s_live), data.optString("user_name"), data.optString("publisher_name"));
                                spannableString = new SpannableString(msg);
                                int start = msg.indexOf(data.optString("user_name"));
                                int end = start + data.optString("user_name").length();

                                // Apply the color to the gift_title part of the string
                                spannableString.setSpan(new ForegroundColorSpan(Color.YELLOW), start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                                binding.galaxyGiftTxt.setText(spannableString);

                                Glide.with(requireContext())
                                        .load(AdminData.mediaURL + data.optString("user_image"))
                                        .placeholder(R.mipmap.ic_launcher)
                                        .error(R.mipmap.ic_launcher)
                                        .into(binding.galaxyGiftImg);

                                break;
                        }

                        // Set up TranslateAnimation for scrolling from start to end

                        binding.galaxyGiftLay.setVisibility(VISIBLE);
                        if (LocaleManager.isRTL()) {
                            slideInAnimation = new TranslateAnimation(
                                    Animation.RELATIVE_TO_PARENT, -1.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f
                            );
                            slideOutAnimation = new TranslateAnimation(
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, -1.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f
                            );
                        } else {
                            slideInAnimation = new TranslateAnimation(
                                    Animation.RELATIVE_TO_PARENT, 1.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f
                            );
                            slideOutAnimation = new TranslateAnimation(
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, 1.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f,
                                    Animation.RELATIVE_TO_PARENT, 0.0f
                            );
                        }
                        // Slide in animation

                        slideInAnimation.setDuration(2000); // Adjust the duration as needed
                        slideInAnimation.setFillAfter(true);

                        // Slide out animation
                        slideOutAnimation.setDuration(2000); // Adjust the duration as needed
                        slideOutAnimation.setFillAfter(true);

                        // Set up the animation listener to start the slide out animation when slide in is complete
                        slideInAnimation.setAnimationListener(new Animation.AnimationListener() {
                            @Override
                            public void onAnimationStart(Animation animation) {
                            }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Start slide out animation when slide in is complete
                                new Handler().postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        binding.galaxyGiftLay.startAnimation(slideOutAnimation);
                                    }
                                }, 2000);

                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) {
                            }
                        });

                        // Set up the animation listener to hide the TextView when slide out is complete
                        slideOutAnimation.setAnimationListener(new Animation.AnimationListener() {
                            @Override
                            public void onAnimationStart(Animation animation) {
                            }

                            @Override
                            public void onAnimationEnd(Animation animation) {
                                // Hide the TextView when slide out is complete
                                binding.galaxyGiftLay.setVisibility(GONE);
                                galaxyArray.remove(0);
                                if (galaxyArray.length() > 0) {
                                    galaxyGiftAnimation();
                                }
                            }

                            @Override
                            public void onAnimationRepeat(Animation animation) {
                            }
                        });

                        // Start the slide in animation
                        binding.galaxyGiftLay.startAnimation(slideInAnimation);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

    }

    @Override
    public void onStart() {
        super.onStart();
        // EventBus.getDefault().register(getContext());
        handleSwitchesOnRestart(); //newly added for june15
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onProfilevideoUpdated(PostviedoRefresh postviedoRefresh) {

        if (isHost) {
            guestRequestedUsers.clear();
            if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                if (BattleID.equals("") || BattleID == null) {
                    // endOrQuitePkBattleStream();
                    streamersLeft();
                    unSubscribeStreamGuest();
                } else {
                    if (isBattleStarted) {
//                                endBattle();
                        endBattlePusher();
                        isBattleStarted = false;
                    } else {
                        // endOrQuitePkBattleStream();
                        streamersLeft();
                        unSubscribeStreamGuest();
                    }
                }
            } else {
                stopStream("close dialog", "");
                livestopstream();   //BroadcastReceiver
                unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
            }
        } else {

            if (ZEGOLiveStreamingManager.getInstance().isCoHost(com.cashgate.chobi.model.GetSet.getUserId())) {
                unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
                micStatus = false;
                ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
                ZEGOSDKManager.getInstance().expressService.openCamera(false);
                ZEGOSDKManager.getInstance().expressService.stopPreview();
                ZEGOSDKManager.getInstance().expressService.stopPublishingStream();
                subscribeStream("single", "closedialog");
                handView.setVisibility(VISIBLE);
                menuBinding.filterLay.setVisibility(GONE);
                mlsTxt.setVisibility(VISIBLE);
                //feb1 mlsTxt.setText("Multilive");
                getStreamInfo(liveID, "cohost exist");
                binding.liveCohostView.updateList();

            } else {
                unSubscribeStream(GetSet.getUserId());
                ZEGOSDKManager.getInstance().logoutRoom(null);
                requireActivity().getSupportFragmentManager().popBackStack();
                userLists.clear();
                a_viewer_list.clear();
                b_viewer_list.clear();
            }
        }
    }


    public void textviewGradient(TextView title) {
        Shader textShader = new LinearGradient(0, 0, userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                new int[]{
                        Color.parseColor("#D29F2C"),
                        Color.parseColor("#EBD355"),

                },
                new float[]{0, 1}, Shader.TileMode.CLAMP);
        title.getPaint().setShader(textShader);
    }

    public void textviewGradientFor60(TextView title) {
        Shader textShader;
        String textColor = com.cashgate.chobi.model.GetSet.getTextcolor();

        if (textColor.equals("0")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#FFD700"), Color.parseColor("#B8860B") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("1")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#E6B8A2"), Color.parseColor("#C2886A") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("2")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#D1B2E0"), Color.parseColor("#A87DC2") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("3")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#D5E8A6"), Color.parseColor("#8FCB81") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("4")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#CFE8FF"), Color.parseColor("#6FB1FC") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else if (textColor.equals("5")) {
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#F2B8A0"), Color.parseColor("#E06666") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        } else {
            // Default fallback
            textShader = new LinearGradient(0, 0,  userName.getPaint().measureText(userName.getText().toString()), userName.getTextSize(),
                    new int[]{ Color.parseColor("#D29F2C"), Color.parseColor("#EBD355") },
                    new float[]{0, 1}, Shader.TileMode.CLAMP);
        }
        title.getPaint().setShader(textShader);
    }

    public void showProgressDialog() {
        if (pd == null) {
            pd = new ProgressDialog(getContext(), R.style.AppCompatAlertDialogStyle);
            pd.setIndeterminate(true);
            pd.setCancelable(false);
        }
        pd.setMessage(getString(R.string.msg_please_wait));
        pd.show();
    }

    public void dismissProgressDialog() {
        SafeDialogUtil.dismiss(this, pd);
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "ACTIVITY_LOG onResume");
        CommonApi.getAppDefaultDataForGifts(requireContext());
        requireActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (isGoneForRecharge) {
            handleSwitchesOnRestart();
        }
        // muteHostStreamAudio(false);
        try {
            muteHostStreamAudio(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
//        pauseStreamSoundForViewer(false);  //Commanded on 5 mar for getmainstreamid null return
    }

    @Override
    public void onDestroyView() {
        SafeDialogUtil.dismiss(commentEditDialog);
        commentEditDialog = null;
        SafeDialogUtil.dismiss(this, pd);
        super.onDestroyView();
        Log.d(TAG, "ACTIVITY_LOG + onDestroyView");
        // Stop preview playback to prevent Zego from using destroyed views
        ZegoExpressEngine.getEngine().stopPreview();

    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "ACTIVITY_LOG  onPause");

        requireActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        rootView.getViewTreeObserver().removeOnGlobalLayoutListener(layoutListener);
        //  muteHostStreamAudio(true);
        try {
            muteHostStreamAudio(true);
        } catch (Exception e) {
            e.printStackTrace();
        }
        //Aug4 - crash fixes
        String userId = com.cashgate.chobi.model.GetSet.getUserId();
        if (userId != null && (ZEGOLiveStreamingManager.getInstance().isHost(userId)
                || ZEGOLiveStreamingManager.getInstance().isCoHost(userId))) {
            micStatus = false;
            try {
                ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
                ZEGOSDKManager.getInstance().expressService.openCamera(false);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        if (requireActivity().isFinishing()) {
            if (ZEGOLiveStreamingManager.getInstance().isCurrentUserHost()) {
                //   TAG_STREAM_HOST = false;
                if (ZEGOLiveStreamingManager.getInstance().getPKBattleInfo() != null) {
                    //endOrQuitePkBattleStream(); --new changes
                    streamersLeft();
                    unSubscribeStreamGuest();
                }
                stopStream("onPause", "");
                livestopstream();
            }
            ZEGOLiveStreamingManager.getInstance().removeRoomData();
            ZEGOLiveStreamingManager.getInstance().removeRoomListeners();
            unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId());
            ZEGOSDKManager.getInstance().logoutRoom(null);
            if (pusher != null) {
                pusher.disconnect();
            }
        }
        pauseStreamSoundForViewer(true);
    }


    private void handleSwitchesOnRestart() {

        if (isAdded() && getActivity() != null) {
            isGoneForRecharge = false;
            // muteHostStreamAudio(false);
            try {
                muteHostStreamAudio(false);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId()) ||
                    ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                if (isEnableCamera) {
                    menuBinding.switchVideo.setChecked(!isEnableCamera);
                    ZEGOSDKManager.getInstance().expressService.openCamera(true);
                }
                if (isEnableMic) {
                    ZEGOSDKManager.getInstance().expressService.openMicrophone(true);
                    menuBinding.switchAudio.setChecked(!isEnableMic);
                }
            }
            pauseStreamSoundForViewer(false);
        }
    }

    private void disableVideoAndAudio() {
        if (requireActivity() != null &&!requireActivity().isFinishing() && !requireActivity().isDestroyed()) {

            // Set UI switches ON (assuming ON = disabled?)
            menuBinding.switchFlipCamera.setChecked(true);
            menuBinding.switchAudio.setChecked(true);
            menuBinding.switchVideo.setChecked(true);


            Log.e("Prakash check", "disableVideoAndAudio: ");


            // ✅ Disable camera and mic via ZEGOSDK
            ZEGOSDKManager.getInstance().expressService.openMicrophone(false);
            ZEGOSDKManager.getInstance().expressService.openCamera(false);

            // ✅ Show bottom sheet after a delay
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!bottomSheetMenuDialog.isShowing()) {
                    bottomSheetMenuDialog.show();
                    joinCoHost.onDataReceived(true);

                    if (!isHost) {
                        menuBinding.laySwitchMultilive.setVisibility(GONE);
                        menuBinding.laySwitchPklive.setVisibility(GONE);
                        menuBinding.layChatLive.setVisibility(GONE);
                    }
                }
            }, 1500);
        }
    }

    public void showSwitchProgressBar(Switch switchCompat, ProgressBar bar) {
        try {
            bar.setVisibility(VISIBLE);
            switchCompat.setVisibility(GONE);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                bar.setVisibility(GONE);
                switchCompat.setVisibility(VISIBLE);
            }, 1200);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getPKLiveType() {
        try {
            PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
            if (pkBattleInfo != null && !pkBattleInfo.getAcceptedPkUserList().isEmpty()) {
                int size = pkBattleInfo.getAcceptedPkUserList().size();
                Log.e(TAG_Updatestream, "AcceptedUserList size: " + size);
                Log.e(TAG_Updatestream, "AcceptedUserList: " + new Gson().toJson(pkBattleInfo.getAcceptedPkUserList()));

                if (size == 2) {
                    Log.e(TAG_Updatestream, "AcceptedUserList size 2: " + size);
                    return OneXOne;
                } else if (size > 2) {
                    Log.e(TAG_Updatestream, "AcceptedUserList size is greater 2: " + size);
                    return TwoXTwo;
                }
            }
            return OneXOne;
        } catch (Exception e) {
            e.printStackTrace();
            return OneXOne;
        }
    }

    public Boolean is2on2PK() {
        return getPKLiveType().equals(TwoXTwo);
    }
    private BottomSheetDialog bottomSheetMatchResultDialog;
    private BottomSheetPkResultBinding bottomSheetMatchResultBinding;
    private void streamersLeft() {
        callQuitePKUserNew();
        Log.e(TAG_Updatestream, "streamerleftbeginning mainStreamName : " + mainStreamName);
        Log.e(TAG_Updatestream, "streamerleftbeginning liveID : " + liveID);

        // If mainStreamName is null or empty, set it to liveID
        String streamName = TextUtils.isEmpty(mainStreamName) ? liveID : mainStreamName;

      /*
        if (TextUtils.isEmpty(mainStreamName)) {
            mainStreamName = liveID;
        }
        if (mainStreamName != null && mainStreamName.equalsIgnoreCase(liveID)) {
            ZEGOLiveStreamingManager.getInstance().endPKBattle();
        } else {
            ZEGOLiveStreamingManager.getInstance().quitPKBattle();
        }
        */
        Log.e(TAG_Updatestream, "streamerleftbeginning mainStreamName : " + mainStreamName + ", streamName : " + streamName);

        if (streamName != null && streamName.equalsIgnoreCase(liveID)) {
            ZEGOLiveStreamingManager.getInstance().endPKBattle();
        } else {
            ZEGOLiveStreamingManager.getInstance().quitPKBattle();
        }
    }

    private String getMainStreamName() {
        return mainStreamName == null || mainStreamName.isEmpty() ? liveID : mainStreamName;
    }

    private String getMainHostTeam() {
        String team = "";
        if (mainStreamName != null && !mainStreamName.isEmpty()) {
            if (pkViewList != null && pkViewList.size() > 0) {
                for (StreamDetails stream : pkViewList) {
                    if (stream.getName().equals(mainStreamName)) {
                        team = stream.team;
                        break;
                    }
                }
            }
        }
        return team;
    }


    private String getCurrentUserTeam() {
        String team = "";
        if (!(pkViewList == null || pkViewList.isEmpty())) {
            for (StreamDetails stream : pkViewList) {
                Log.d("HOST_TEAM_", "StreamDetails : " + new Gson().toJson(stream));
                if (hostId.isEmpty()) {
                    Log.d("HOST_TEAM_", "Host Team As Main : " + team);
                    team = mainPKBattleTeam;
                } else {
                    if (stream.publisherId.equals(hostId)) {
                        team = stream.team;
                        Log.d("HOST_TEAM_", "Host Team : " + team);
                        break;
                    }
                }
            }
        }
        String finalTeam = isHost ? currentHostTeam : (team == null || team.isEmpty() ? mainPKBattleTeam : team);
        Log.d("HOST_TEAM_", "Host Final Team : " + finalTeam + ":::" + team + "::::" + mainPKBattleTeam);
        return finalTeam;
    }


    private void resetGunView() {

        if (isAdded() && getActivity() != null) {
            vote1 = 0;
            vote2 = 0;
            host1.setText(Util.formatNumberToAbbreviation(vote1) + "");
            host2.setText(Util.formatNumberToAbbreviation(vote2) + "");
            if (vote1 == 0) {
                vote1 = 1;
            }
            if (vote2 == 0) {
                vote2 = 1;
            }
            DisplayMetrics displayMetrics = new DisplayMetrics();
            requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            screenWidth = displayMetrics.widthPixels;
            try {
                double totalvote = vote1 + vote2;
                if (totalvote != 0) {
                    double onegem = screenWidth / totalvote;
                    double lay1 = onegem * vote1;
                    double lay2 = onegem * vote2;
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(binding.host11.getLayoutParams());
                    layoutParams.width = (int) Math.round(lay1);
                    binding.host11.setLayoutParams(layoutParams);
                    binding.host11.requestLayout();

                    LinearLayout.LayoutParams layoutParams1 = new LinearLayout.LayoutParams(binding.host22.getLayoutParams());
                    layoutParams1.width = (int) Math.round(lay2);
                    binding.host22.setLayoutParams(layoutParams1);

                    binding.host22.requestLayout();
                } else {

                }
            } catch (ArithmeticException e) {
                e.printStackTrace();
            }
        }
    }


    public void muteHostStreamAudio(boolean isEnable) {
        if (isHost) {
            ZEGOSDKManager.getInstance().expressService.disableHostStreamAndChangeAudioRouteToSpeaker();
        } else {
            ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(true);
        }
    }


    public void pauseStreamSoundForViewer(boolean mute) {
        try {
            PKService.PKBattleInfo pkBattleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
            if (pkBattleInfo == null) {
                ZEGOSDKUser hostUser = ZEGOLiveStreamingManager.getInstance().getHostUser();
                ZEGOSDKManager.getInstance().expressService.mutePlayStreamAudio(
                        hostUser.getMainStreamID(), mute);
            } else {
                if (pkBattleInfo.pkUserList == null || pkBattleInfo.pkUserList.isEmpty())
                    return;
                for (PKUser pkInfo : pkBattleInfo.pkUserList) {
                    ZEGOSDKManager.getInstance().expressService.mutePlayStreamAudio(
                            pkInfo.getPKUserStream(), mute);
                }
            }
            // muteHostStreamAudio(true);
            try {
                muteHostStreamAudio(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



    public boolean isHostAcceptedBattle(String userId, String from) {
        PKService.PKBattleInfo battleInfo = ZEGOLiveStreamingManager.getInstance().getPKBattleInfo();
        Log.e("AnuPrakash", "isHostAcceptedBattle: "+from+new Gson().toJson(battleInfo));
        if (battleInfo == null || battleInfo.getAcceptedPkUserList() == null) {
            return false; // No battle info or accepted users yet
        }
        for (PKUser pkUser : battleInfo.getAcceptedPkUserList()) {
            if (pkUser != null && userId.equals(pkUser.userID)) {
                return true;
            }
        }
        return false;
    }

    private void initGiftPlayer() {
        if (!isAdded()) return; // Fragment is not attached
        giftMediaPlayer = ZEGOSDKManager.getInstance().expressService.getMediaPlayer();
        giftSurfaceView = new SurfaceView(requireContext());
        giftSurfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
        giftSurfaceView.setZOrderOnTop(true);
        ZegoCanvas canvas = new ZegoCanvas(giftSurfaceView);
        canvas.alphaBlend = true;
        giftMediaPlayer.setPlayerCanvas(canvas);
    }


    private void stopGiftPlayer() {
        try {
            if (giftMediaPlayer != null) {
                giftMediaPlayer.stop();
            }

            if (giftSurfaceView != null && giftSurfaceView.getParent() != null) {
                giftPlayerLay.removeView(giftSurfaceView);
            }

            giftPlayerLay.setVisibility(GONE);
        } catch (Exception ignore) {}
    }

    private void entranceEffect(GiftList giftList) {

        stopGiftPlayer();
        // Ensure surface view is initialized
        if (giftSurfaceView == null) {
            try {
                giftSurfaceView = new SurfaceView(requireActivity());
                giftSurfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
                giftSurfaceView.setZOrderOnTop(true);
                ZegoCanvas canvasInit = new ZegoCanvas(giftSurfaceView);
                canvasInit.alphaBlend = true;
                giftMediaPlayer.setPlayerCanvas(canvasInit);
            } catch (Exception ignore) {}
        }

        giftPlayerLay.setVisibility(VISIBLE);

        ZegoMediaPlayerResource resource = new ZegoMediaPlayerResource();
        resource.loadType = ZegoMultimediaLoadType.FILE_PATH;
        String fileName = giftList.getVideoPath().substring(giftList.getVideoPath().lastIndexOf("/") + 1);
        String path = getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/" + fileName;
        File file = new File(path);
        if (file.exists()) {
            Log.e(TAG, "LoadMp4Gifts: file exists " + file.getAbsolutePath());
            resource.filePath = file.getAbsolutePath();
        } else {
            Log.e(TAG, "LoadMp4Gifts: File not exists " + giftList.getVideoPath());
            resource.filePath = giftList.getVideoPath();
        }


        resource.alphaLayout = ZegoAlphaLayoutType.RIGHT; // Set the layout type of the Alpha channel based on your actual resource.



        ZEGOSDKManager.getInstance().expressService.loadResourceFile(resource, new IZegoMediaPlayerLoadResourceCallback() {

            @Override
            public void onLoadResourceCallback(int errorCode) {
                if (errorCode == 0) {
                    if (giftSurfaceView == null) {
                        try {
                            giftSurfaceView = new SurfaceView(requireContext());
                            giftSurfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
                            giftSurfaceView.setZOrderOnTop(true);
                            ZegoCanvas canvasAgain = new ZegoCanvas(giftSurfaceView);
                            canvasAgain.alphaBlend = true;
                            giftMediaPlayer.setPlayerCanvas(canvasAgain);
                        } catch (Exception ignore) {}
                    }
                    if (giftSurfaceView != null) {
                        ViewParent parent = giftSurfaceView.getParent();
                        if (parent == null && giftPlayerLay != null && isAdded()) {
                            try { giftPlayerLay.addView(giftSurfaceView); } catch (Exception ignore) {}
                        }
                        try { giftMediaPlayer.start(); } catch (Exception ignore) {}
                    }
                }
            }
        });

        ZEGOSDKManager.getInstance().expressService.setMediaPlayerEventHandler(new IZegoMediaPlayerEventHandler() {
            @Override
            public void onMediaPlayerStateUpdate(ZegoMediaPlayer mediaPlayer, ZegoMediaPlayerState state, int errorCode) {
                super.onMediaPlayerStateUpdate(mediaPlayer, state, errorCode);
                if (state == ZegoMediaPlayerState.PLAY_ENDED) {
                    try {
                        if (giftSurfaceView != null && giftSurfaceView.getParent() != null) {
                            giftPlayerLay.removeView(giftSurfaceView);
                        }
                    } catch (Exception ignore) {}
                    giftPlayerLay.setVisibility(GONE);
                }
            }
        });

    }

    private void LoadMp4Gifts(int position, GiftList giftList) {
        if (giftListItems == null || giftListItems.isEmpty()) return;

        // Ensure surface view is initialized
        if (giftSurfaceView == null) {
            try {
                giftSurfaceView = new SurfaceView(requireContext());
                giftSurfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
                giftSurfaceView.setZOrderOnTop(true);
                ZegoCanvas canvasInit = new ZegoCanvas(giftSurfaceView);
                canvasInit.alphaBlend = true;
                giftMediaPlayer.setPlayerCanvas(canvasInit);
            } catch (Exception ignore) {}
        }

        giftPlayerLay.setVisibility(VISIBLE);

        ZegoMediaPlayerResource resource = new ZegoMediaPlayerResource();
        resource.loadType = ZegoMultimediaLoadType.FILE_PATH;
        String fileName = giftList.getVideoPath().substring(giftList.getVideoPath().lastIndexOf("/") + 1);
        String path = getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/" + fileName;
        File file = new File(path);
        if (file.exists()) {
            Log.e(TAG, "LoadMp4Gifts: file exists " + file.getAbsolutePath());
            resource.filePath = file.getAbsolutePath();
        } else {
            Log.e(TAG, "LoadMp4Gifts: File not exists " + giftList.getVideoPath());
            resource.filePath = giftList.getVideoPath();
        }

        if (giftList.getAudioPath().equals("left")) {
            resource.alphaLayout =
                    ZegoAlphaLayoutType.LEFT; // Set the layout type of the Alpha channel based on your actual resource.
        } else if (giftList.getAudioPath().equals("right")) {
            resource.alphaLayout =
                    ZegoAlphaLayoutType.RIGHT;// Set the layout type of the Alpha channel based on your actual resource.
        } else if (giftList.getAudioPath().equals("none")) {
            resource.alphaLayout =
                    ZegoAlphaLayoutType.NONE;// Set the layout type of the Alpha channel based on your actual resource.
        }

        ZEGOSDKManager.getInstance().expressService.loadResourceFile(resource, new IZegoMediaPlayerLoadResourceCallback() {

            @Override
            public void onLoadResourceCallback(int errorCode) {
                if (errorCode == 0) {
                    if (giftSurfaceView == null) {
                        try {
                            giftSurfaceView = new SurfaceView(requireContext());
                            giftSurfaceView.getHolder().setFormat(PixelFormat.TRANSLUCENT);
                            giftSurfaceView.setZOrderOnTop(true);
                            ZegoCanvas canvasAgain = new ZegoCanvas(giftSurfaceView);
                            canvasAgain.alphaBlend = true;
                            giftMediaPlayer.setPlayerCanvas(canvasAgain);
                        } catch (Exception ignore) {}
                    }
                    if (giftSurfaceView != null) {
                        ViewParent parent = giftSurfaceView.getParent();
                        if (parent == null && giftPlayerLay != null && isAdded()) {
                            try { giftPlayerLay.addView(giftSurfaceView); } catch (Exception ignore) {}
                        }
                        try { giftMediaPlayer.start(); } catch (Exception ignore) {}
                    }
                }
            }
        });

        ZEGOSDKManager.getInstance().expressService.setMediaPlayerEventHandler(new IZegoMediaPlayerEventHandler() {
            @Override
            public void onMediaPlayerStateUpdate(ZegoMediaPlayer mediaPlayer, ZegoMediaPlayerState state, int errorCode) {
                super.onMediaPlayerStateUpdate(mediaPlayer, state, errorCode);
                if (state == ZegoMediaPlayerState.PLAY_ENDED) {
                    try {
                        if (giftSurfaceView != null && giftSurfaceView.getParent() != null) {
                            giftPlayerLay.removeView(giftSurfaceView);
                        }
                    } catch (Exception ignore) {}
                    giftPlayerLay.setVisibility(GONE);
                    if (!giftListItems.isEmpty()) {
                        giftListItems.remove(0);
                        if (!giftListItems.isEmpty()) {
                            showGiftTest();
                        }
                    }
                }
            }
        });

    }
    private boolean isMyTeamA(String streamName) {
        boolean isMyTeamA = false;
        for (int i = 0; i < pkViewList.size(); i++) {
            StreamDetails user = pkViewList.get(i);
            if (user.getName().equals(streamName) && i == 2) {
                isMyTeamA = true;
                break;
            }
        }
        return isMyTeamA;
    }
    private void saveProfile(boolean isChecked, String from) {

        if (NetworkReceiver.isConnected()) {
            //  showLoading();
            ProfileRequest request = new ProfileRequest();
            request.setUserId(com.cashgate.chobi.model.GetSet.getUserId());
            if (from.equals("rank")) {
                request.setHide_my_ranking(String.valueOf(isChecked));
            } else if (from.equals("level")) {
                request.setHide_my_level(String.valueOf(isChecked));
            } else if (from.equals("hour")) {
                request.setHide_my_ranking_hour(String.valueOf(isChecked));
            } else if (from.equals("daily")) {
                request.setHide_my_ranking_daily(String.valueOf(isChecked));
            } else if (from.equals("week")) {
                request.setHide_my_ranking_week(String.valueOf(isChecked));
            } else if (from.equals("month")) {
                request.setHide_my_ranking_month(String.valueOf(isChecked));
            } else if (from.equalsIgnoreCase("dailyhourlyweekly")) {
                request.setHide_my_ranking_daily(String.valueOf(isChecked));
                request.setHide_my_ranking_week(String.valueOf(isChecked));
                request.setHide_my_ranking_hour(String.valueOf(isChecked));
            }
            request.setProfileId(com.cashgate.chobi.model.GetSet.getUserId());
            request.setTime_zone(TimeZone.getDefault().getID());
            //request.setLocation("" + edtBio.getText());
            Log.e(TAG, "saveProfile: ::::::::" + new Gson().toJson(request));
            Call<ProfileResponse> call = apiInterface.getProfile(request);
            call.enqueue(new Callback<ProfileResponse>() {
                @Override
                public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {

                    try {
                        ProfileResponse profile = response.body();
                        Log.e(TAG, "saveProfile: ::::::::" + new Gson().toJson(response.body()));
                        if (profile.getStatus().equalsIgnoreCase(com.cashgate.chobi.utils.Constants.TAG_TRUE)) {

                            App.makeToast(getString(R.string.profile_updated_successfully));
                            // hideLoading();
                            if (from.equals("rank")) {
                                SharedPref.putBoolean("hide_my_rank", isChecked);
                                com.cashgate.chobi.model.GetSet.setHide_my_rank(profile.isHide_my_ranking().equals("true"));
                            } else if (from.equals("level")) {
                                SharedPref.putBoolean("hide_my_level", isChecked);
                                com.cashgate.chobi.model.GetSet.setHide_my_level(profile.getHide_my_level().equals("true"));
                            } else if (from.equals("hour")) {
                                SharedPref.putBoolean("hide_my_rank_hourly", isChecked);
                                com.cashgate.chobi.model.GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                            } else if (from.equals("daily")) {
                                SharedPref.putBoolean("hide_my_rank_daily", isChecked);
                                com.cashgate.chobi.model.GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));
                            } else if (from.equals("week")) {
                                SharedPref.putBoolean("hide_my_rank_weekly", isChecked);
                                com.cashgate.chobi.model.GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                            } else if (from.equals("month")) {
                                SharedPref.putBoolean("hide_my_rank_monthly", isChecked);
                                com.cashgate.chobi.model.GetSet.setHide_my_rank_monthly(profile.getHide_my_ranking_month().equals("true"));
                            } else if (from.equals("dailyhourlyweekly")) {
                                SharedPref.putBoolean("hide_my_rank_hourly", isChecked);
                                SharedPref.putBoolean("hide_my_rank_daily", isChecked);
                                SharedPref.putBoolean("hide_my_rank_weekly", isChecked);
                                com.cashgate.chobi.model.GetSet.setHide_my_rank_hourly(profile.getHide_my_ranking_hour().equals("true"));
                                com.cashgate.chobi.model.GetSet.setHide_my_rank_daily(profile.getHide_my_ranking_daily().equals("true"));
                                com.cashgate.chobi.model.GetSet.setHide_my_rank_weekly(profile.getHide_my_ranking_week().equals("true"));
                            }


                        } else {
                            // hideLoading();
//                        Toast.makeText(getContext()) profile.getPhonenumbermessage(), Toast.LENGTH_LONG).show();
                        }
                    } catch (NullPointerException e) {
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailure(Call<ProfileResponse> call, Throwable t) {
                    Log.d(TAG, "API onFailure: " + t.getMessage());
//                    swipeRefreshLayout.setRefreshing(false);
                    //hideLoading();
                    call.cancel();
                }
            });
        } else {
            /*App.makeToast(getString(R.string.no_internet_connection));*/
            Toast.makeText(requireContext(), getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show();

        }
    }

    public void getStreamDetails(String streamName, StreamDetailsCallback callback) {
        if (NetworkReceiver.isConnected()) {
            Log.e("00000000", streamName);
            Call<StreamDetails> call = apiInterface.getStreamDetailsNew(com.cashgate.chobi.model.GetSet.getUserId(), liveID);

            if (call != null) {
                call.enqueue(new Callback<StreamDetails>() {
                    @Override
                    public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Log.e("00000000", "i am good");
                            callback.onResult(true, response.body());
                        } else {
                            callback.onResult(false, null);
                        }
                    }

                    @Override
                    public void onFailure(Call<StreamDetails> call, Throwable t) {
                        callback.onResult(false, null);
                    }
                });
            } else {
                callback.onResult(false, null);
            }
        } else {
            callback.onResult(false, null);
        }
    }

    public interface StreamDetailsCallback {
        void onResult(boolean success, StreamDetails data);
    }
    private void showMainMenuOnly() {
        menuBinding.menuMuteAudioLay.setVisibility(View.VISIBLE);
        menuBinding.menuMuteVideoLay.setVisibility(View.VISIBLE);
        menuBinding.menuFilpCameraLay.setVisibility(View.VISIBLE);
        menuBinding.zegofilterlay.setVisibility(View.VISIBLE);
        menuBinding.zegoViocelay.setVisibility(View.VISIBLE);
        menuBinding.additionalSettingsLay.setVisibility(View.VISIBLE);
        menuBinding.laySwitchMultilive.setVisibility(View.GONE);
        menuBinding.laySwitchPklive.setVisibility(View.GONE);
        menuBinding.layChatLive.setVisibility(View.GONE);
        menuBinding.hideMyRank.setVisibility(View.GONE);
        menuBinding.hideMyLevel.setVisibility(View.GONE);
        menuBinding.hideMyRankHourDailyWeekly.setVisibility(View.GONE);
        menuBinding.hideMyRankHour.setVisibility(View.GONE);
        menuBinding.hideMyRankDaily.setVisibility(View.GONE);
        menuBinding.hideMyRankWeek.setVisibility(View.GONE);
        menuBinding.blockUserLay.setVisibility(View.GONE);
        menuBinding.moderatorUserLay.setVisibility(View.GONE);
        menuBinding.titleText.setText(getString(R.string.control_menu));
        menuBinding.backIcon.setVisibility(View.GONE);
    }

    private void showAdditionalSettings() {
        menuBinding.menuMuteAudioLay.setVisibility(View.GONE);
        menuBinding.menuMuteVideoLay.setVisibility(View.GONE);
        menuBinding.menuFilpCameraLay.setVisibility(View.GONE);
        menuBinding.zegofilterlay.setVisibility(View.GONE);
        menuBinding.zegoViocelay.setVisibility(View.GONE);
        menuBinding.additionalSettingsLay.setVisibility(View.GONE);
        menuBinding.laySwitchMultilive.setVisibility(View.GONE);
        menuBinding.laySwitchPklive.setVisibility(View.GONE);
        menuBinding.layChatLive.setVisibility(View.GONE);
        menuBinding.hideMyRank.setVisibility(View.VISIBLE);
        menuBinding.hideMyLevel.setVisibility(View.VISIBLE);
        menuBinding.hideMyRankHourDailyWeekly.setVisibility(View.VISIBLE);
        menuBinding.hideMyRankHour.setVisibility(View.GONE);
        menuBinding.hideMyRankDaily.setVisibility(View.GONE);
        menuBinding.hideMyRankWeek.setVisibility(View.GONE);
        menuBinding.blockUserLay.setVisibility(View.GONE);
        menuBinding.moderatorUserLay.setVisibility(View.GONE);
        menuBinding.titleText.setText(getString(R.string.settings));
        menuBinding.backIcon.setVisibility(View.VISIBLE);
    }


    public void userJoinCommon(HashMap<String, String> map){
        Log.e("userJoinCommon", "userJoinCommon: 4"+map );

        if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
            txt_joined_textJoined.setText("انضم");
        } else {
            txt_joined_textJoined.setText("Joined");
        }
        if (map.get("user_level") != null && map.get("user_level") != "") {
            int number = Integer.parseInt(map.get("user_level"));
            Log.e("userJoinCommon", "userJoinCommon:3 "+number );
            if (number >= 60) {
                String textColor = map.get("text_color"); // "0" to "5"
                Log.e("userJoinCommon","textcolor : " + textColor);

                Paint paint = txt_joined_textJoined.getPaint();
                float width = paint.measureText(txt_joined_textJoined.getText().toString());

                int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor);

                Shader textShader = new LinearGradient(
                        0f, 0f, width, txt_joined_textJoined.getTextSize(),
                        colors, null, Shader.TileMode.REPEAT
                );
                txt_joined_textJoined.getPaint().setShader(textShader);
                txt_joined_textJoined.invalidate();

                txtJoinedJoined.getPaint().setShader(textShader);
                txtJoinedJoined.invalidate();

            }
            else if (number >= 40) {
                String textColor40 = map.get("text_color");
                int[] colors40 = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor40);
                Paint paint = txt_joined_textJoined.getPaint();
                float width = paint.measureText(txt_joined_textJoined.getText().toString());
                Shader textShader = new LinearGradient(0f, 0f, width, txt_joined_textJoined.getTextSize(),
                        colors40, null, Shader.TileMode.REPEAT);
                txt_joined_textJoined.getPaint().setShader(textShader);
                txtJoinedJoined.getPaint().setShader(textShader);
            }
        }

        if (map.get("user_level") != null && map.containsKey("user_level") && map.get("user_level") != "") {
            Log.e("userJoinCommon", "userJoinCommon:2 "+map.get("user_level") );
            levelIVJoined.setVisibility(VISIBLE);
            textlevelJoined.setText("Lv." + map.get("user_level"));
            if (map.get("user_level").equalsIgnoreCase("-1")) {
                Log.e("userJoinCommon", "userJoinCommon:1 "+map.get("user_level") );
                levelIVJoined.setVisibility(GONE);
            } else {
                levelIVJoined.setVisibility(VISIBLE);
                if (isAdded()) {
                    Context ctx = getContext();
                    Glide.with(ctx)
                            .load(Util.calculateTier(ctx, Integer.parseInt(map.get("user_level")), map.get("last_gifted_date"), false))
                            .into(levelIVJoined);
                }
            }
        } else {
            levelIVJoined.setVisibility(GONE);
        }
        levelIVJoined.setVisibility(VISIBLE);
        Log.e("userJoinCommon", "userJoinCommon:0 "+map.get(Constants.TAG_USER_NAME) );
        txtJoinedJoined.setText("@" + map.get(Constants.TAG_USER_NAME));
        txtJoinedJoined.setVisibility(VISIBLE);
        itemLayJoined.setVisibility(VISIBLE);

        if (map.containsKey("verified_user") && map.get("verified_user").equals("1")) {
            txtJoinedJoined.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0);
        } else {
            txtJoinedJoined.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
        }

        txtJoinedJoined.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                App.preventMultipleClick(view);
                getProfile(map.get(Constants.TAG_USER_ID), "profile");
            }
        });


        String textColor = map.get("text_color"); // "0" to "5"
        Log.e("userJoinCommon","textcolor : " + textColor);

        if(!textColor.isEmpty()) {
            Paint paint = txt_joined_textJoined.getPaint();
            float width = paint.measureText(txt_joined_textJoined.getText().toString());

            int[] colors = com.cashgate.chobi.CommonFun.INSTANCE.getTextColorGradient(textColor);

            Shader textShader = new LinearGradient(
                    0f, 0f, width, txt_joined_textJoined.getTextSize(),
                    colors, null, Shader.TileMode.REPEAT
            );
            txt_joined_textJoined.getPaint().setShader(textShader);
            txt_joined_textJoined.invalidate();

            txtJoinedJoined.getPaint().setShader(textShader);
            txtJoinedJoined.invalidate();
        }

    }

    private void callSetColorApi(String colorHex, int id) {
        apiInterface.setColorCode(GetSet.getUserId(), id, "text_color")
                .enqueue(new Callback<CommonResponse>() {
                    @Override
                    public void onResponse(Call<CommonResponse> call, Response<CommonResponse> response) {
                        Log.e(TAG,"setcolor : " + new Gson().toJson(response.body()));
                        if (response.isSuccessful() && "true".equals(response.body().getStatus())) {
                            com.cashgate.chobi.model.GetSet.setTextcolor(id+"");
                            Toast.makeText(requireContext(), response.body().getMessage(),Toast.LENGTH_SHORT).show();

                            if (bottomDialogForGift != null && bottomDialogForGift.isShowing()) {
                                bottomDialogForGift.dismiss();
                            }

                            if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                                giftDialogForMulti.dismiss();
                            }

                        } else {
                            Toast.makeText(requireContext(), response.body().getMessage(),Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<CommonResponse> call, Throwable t) {
                        Toast.makeText(requireContext(), t.getMessage(),Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public void imgUpdate(RoundedImageView img, RoundedImageView roundimage){

        //Aug19
        if (!isAdded()) {
            Log.w("PkLiveStreamingFragment", "imgUpdate called when fragment not added.");
            return;
        }

        requireActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {

                Glide.with(requireContext()).clear(img);
                Glide.with(requireContext()).clear(roundimage);
                img.setImageDrawable(null);
                roundimage.setImageDrawable(null);

                Glide.with(requireContext())
                        .load(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .placeholder(R.mipmap.ic_launcher)
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .into(img);

                Glide.with(requireContext())
                        .load(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .placeholder(R.mipmap.ic_launcher)
                        .skipMemoryCache(true)
                        .diskCacheStrategy(DiskCacheStrategy.NONE)
                        .into(roundimage);

            }
        });
    }

    private void configureLowPowerVideo() {
        ZegoVideoConfig videoConfig = new ZegoVideoConfig(ZegoVideoConfigPreset.PRESET_540P);
        videoConfig.fps = 15;
        videoConfig.bitrate = 400; // kbps
        ZegoExpressEngine.getEngine().setVideoConfig(videoConfig);
    }

    /*
     * Small Reflection helper to avoid compile errors when field/getter names differ across SDK versions.
     * You can place this inner class in your Activity file or a util class.
     */
    private static class ReflectUtil {
        // try to read a public field; returns null if not present
        static Object getFieldOrNull(Object obj, String fieldName) {
            try {
                java.lang.reflect.Field f = obj.getClass().getField(fieldName);
                return f.get(obj);
            } catch (Exception e) {
                return null;
            }
        }

        // try to call a no-arg getter method; returns null if not present
        static Object callMethodOrNull(Object obj, String methodName) {
            try {
                java.lang.reflect.Method m = obj.getClass().getMethod(methodName);
                return m.invoke(obj);
            } catch (Exception e) {
                return null;
            }
        }
    }
}
