package com.app.pagetime.pagetime;


import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.media.ExifInterface;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.ParcelFileDescriptor;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.Html;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.TypefaceSpan;
import android.transition.TransitionManager;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.webkit.MimeTypeMap;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.content.res.ResourcesCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.app.pagetime.BuildConfig;

import com.app.pagetime.R;
import com.app.pagetime.apprtc.util.AppRTCUtils;
import com.app.pagetime.db.DBHelper;
import com.app.pagetime.external.CustomTypefaceSpan;
import com.app.pagetime.external.EndlessRecyclerOnScrollListener;
import com.app.pagetime.external.MediaPlayerUtils;
import com.app.pagetime.external.ProgressWheel;
import com.app.pagetime.helper.AppWebSocket;
import com.app.pagetime.helper.DownloadFiles;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.PermissionsUtils;
import com.app.pagetime.helper.StorageUtils;
import com.app.pagetime.helper.TranslateLanguageTasks;
import com.app.pagetime.helper.callback.OnOkCancelClickListener;
import com.app.pagetime.livedata.MessageLiveModel;
import com.app.pagetime.pagetime.antmedia.PlayerActivity;
import com.app.pagetime.pagetime.antmedia.SubscribeActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.pagetime.profile.OthersProfileActivity;

import com.app.pagetime.model.AdminMessageResponse;
import com.app.pagetime.model.ChatResponse;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.StreamDetails;
import com.app.pagetime.utils.AdminData;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.FileUtil;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.devlomi.record_view.RecordButton;
import com.devlomi.record_view.RecordView;
import com.giphy.sdk.core.GiphyCore;
import com.giphy.sdk.core.models.Media;
import com.giphy.sdk.ui.GPHContentType;
import com.giphy.sdk.ui.GPHSettings;
import com.giphy.sdk.ui.themes.GPHTheme;
import com.giphy.sdk.ui.views.GiphyDialogFragment;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.InterstitialAd;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.common.io.ByteStreams;
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks;
import com.google.firebase.dynamiclinks.PendingDynamicLinkData;
import com.google.gson.Gson;
import com.google.mlkit.nl.smartreply.SmartReply;
import com.google.mlkit.nl.smartreply.SmartReplyGenerator;
import com.google.mlkit.nl.smartreply.SmartReplySuggestion;
import com.google.mlkit.nl.smartreply.SmartReplySuggestionResult;
import com.google.mlkit.nl.smartreply.TextMessage;
import com.makeramen.roundedimageview.RoundedImageView;
import com.r0adkll.slidr.model.SlidrInterface;

import org.greenrobot.eventbus.EventBus;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import jp.wasabeef.glide.transformations.BlurTransformation;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.READ_EXTERNAL_STORAGE;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

import com.devlomi.record_view.OnRecordClickListener;
import com.devlomi.record_view.OnRecordListener;

/*import com.google.mlkit.nl.smartreply.SmartReply;
import com.google.mlkit.nl.smartreply.SmartReplyGenerator;
import com.google.mlkit.nl.smartreply.SmartReplySuggestion;
import com.google.mlkit.nl.smartreply.SmartReplySuggestionResult;
import com.google.mlkit.nl.smartreply.TextMessage;*/


public class ChatActivity extends BaseFragmentActivity implements AppWebSocket.WebSocketChannelEvents, AdapterView.OnItemClickListener, GiphyDialogFragment.GifSelectionListener,
        MediaPlayerUtils.Listener,ReplyChipAdapter.ClickListener
        /*, GiphyDialogFragment.GifSelectionListener , */ {

    private static final String TAG = ChatActivity.class.getSimpleName();
    @BindView(R.id.bgImage)
    ImageView bgImage;
    @BindView(R.id.btnBack)
    ImageView btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtSubTitle)
    TextView txtSubTitle;
    @BindView(R.id.btnVideoCall)
    ImageView btnVideoCall;
    @BindView(R.id.toolbar)
    Toolbar toolbar;
    @BindView(R.id.btnGallery)
    ImageView btnGallery;
    @BindView(R.id.btnCamera)
    ImageView btnCamera;
    @BindView(R.id.attachLay)
    LinearLayout attachLay;
    @BindView(R.id.btnAdd)
    ImageView btnAdd;
    @BindView(R.id.edtMessage)
    EditText edtMessage;
    @BindView(R.id.btnSend)
    ImageView btnSend;
    @BindView(R.id.edtLay)
    RelativeLayout edtLay;
    @BindView(R.id.recyclerView)
    RecyclerView recyclerView;
    @BindView(R.id.btnMenu)
    ImageView btnMenu;
    public String partnerId = "";
    @BindView(R.id.txtTyping)
    TextView txtTyping;
    @BindView(R.id.btnContactUs)
    Button btnContactUs;
    @BindView(R.id.profileLayout)
    LinearLayout profileLayout;
    @BindView(R.id.imgPartner)
    RoundedImageView imgPartner;
    @BindView(R.id.onlineDot)
    View onlineDot;
    @BindView(R.id.onlineStatusDot)
    View onlineStatusDot;
    @BindView(R.id.btnEmoji)
    ImageView btnEmoji;

    // for chat translation addon
    @BindView(R.id.btnLanguage)
    ImageView btnLanguage;

    // for emojis and gifs in chat addon
    @BindView(R.id.btnGif)
    ImageView btnGif;

    // for voice messages addon
    @BindView(R.id.btnRecord)
    RecordButton btnRecord;
    @BindView(R.id.recordView)
    RecordView recordView;
    @BindView(R.id.edtMsgLay)
    RelativeLayout edtMsgLay;
    @BindView(R.id.bottomLay)
    RelativeLayout bottomLay;
    private TextView txtAudioTime;

    //for audio call addon
    @BindView(R.id.btnAudioCall)
    ImageView btnAudioCall;

    @BindView(R.id.text23)
    TextView admintit;

    // for smart reply addon
    @BindView(R.id.smartRepliesRecycler)
    RecyclerView mSmartRepliesRecyler;

    private Call<StreamDetails> streamApiCall;
    private ApiInterface apiInterface;
    private String partnerImage = "";
    private String partnerName = "";
    private DBHelper dbHelper;
    private MessageLiveModel liveModel;
    int currentPage = 0, limit = 20;
    private ChatAdapter adapter;
    public String chatId;
    LinearLayoutManager mLayoutManager;
    private EndlessRecyclerOnScrollListener endlessRecyclerOnScrollListener;
    StorageUtils storageUtils;
    Handler handler = new Handler();
    Runnable runnable;
    private String blockStatus = Constants.TAG_FALSE;
    Handler onlineHandler = new Handler();
    int delay = 5000; //milliseconds
    private PopupMenu popupMenu;
    PopupWindow popupWindow;
    boolean btnSendShow = false;
    private static final int ALPHA_ANIMATIONS_DURATION = 200;
    private boolean isAdminChat = false, isBackPressed = false;
    private List<ChatResponse> chatList = new ArrayList<>();
    private DialogLoading dialogLoading;
    private AppUtils appUtils;
    // for voice messages addon
    boolean visible = false;
    MediaRecorder mediaRecorder;
    int playingPosition = -1;
    private SeekBar seekBar;
    String recordVoicePath = null;
    private SlidrInterface sliderInterface;
    private String currentMessageId = null;
    private Parcelable state;
    // for interstitial advertisements addon
    private InterstitialAd mInterstitialAd;

    // for emojis and gifs in chat addon
    GiphyDialogFragment giphyDialogFragment;
    GPHSettings settings = new GPHSettings();

    // for smart reply addon
    private SmartReplyGenerator smartReply = SmartReply.getClient();
    ReplyChipAdapter mChipAdapter;

    // for chat translation addon
    boolean from = false;

//voice message
    private boolean isRecording = false;

    Runnable onlineRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_PROFILE_LIVE);
                jsonObject.put(Constants.TAG_RECEIVER_ID, partnerId);
                Logging.i(TAG, "checkOnline: " + jsonObject);
                AppWebSocket.getInstance(ChatActivity.this).send(jsonObject.toString());
            } catch (JSONException e) {
                Logging.e(TAG, "checkOnline: " + e.getMessage());
                e.printStackTrace();
            }
            onlineHandler.postDelayed(onlineRunnable, delay);
        }
    };


    private File currentPhotoFile;
    private Uri mCurrentPhotoUri;
    private ActivityResultLauncher<String[]> storagePermissionResult;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private boolean isGalleryClicked = false, isCameraClicked = false;
    private Context mContext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        ButterKnife.bind(this);
        mContext = this;
        getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.chatHeaderBg));
        getWindow().setNavigationBarColor(ContextCompat.getColor(this, R.color.chatScreenBg));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            View decor = getWindow().getDecorView();
            int flags = decor.getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        appUtils = new AppUtils(ChatActivity.this);

        // for interstitial advertisements addon
//        loadAd();

        // for chat translation addon
        from = false;

        //old version
        // for emojis and gifs in chat addon
       /* GiphyCoreUI.INSTANCE.configure(this, Constants.KEY_GIPHY_API);
        settings.setGridType(GridType.waterfall);
        settings.setTheme(LightTheme.INSTANCE);
        settings.setDimBackground(true);
        settings.setMediaTypeConfig(new GPHContentType[]{GPHContentType.sticker, GPHContentType.emoji, GPHContentType.gif, GPHContentType.text});

*/
        GiphyCore.INSTANCE.configure(this, Constants.KEY_GIPHY_API, false);
        settings.setTheme(GPHTheme.Dark);
        settings.setMediaTypeConfig(new GPHContentType[]{GPHContentType.sticker, GPHContentType.emoji, GPHContentType.gif, GPHContentType.text});
        // for smart reply addon
        // Set up recycler view for smart replies
        LinearLayoutManager chipManager = new LinearLayoutManager(this);
        chipManager.setOrientation(RecyclerView.HORIZONTAL);
        mChipAdapter = new ReplyChipAdapter(this);
        mSmartRepliesRecyler.setLayoutManager(chipManager);
        mSmartRepliesRecyler.setAdapter(mChipAdapter);


        if (getIntent().hasExtra(Constants.TAG_FROM)) {
            isAdminChat = getIntent().getStringExtra(Constants.TAG_FROM).equals(Constants.TAG_ADMIN);
        }

        partnerName = getIntent().getStringExtra(Constants.TAG_PARTNER_NAME);
        dbHelper = DBHelper.getInstance(this);
        storageUtils = StorageUtils.getInstance(this);

        liveModel = new ViewModelProvider(ChatActivity.this).get(MessageLiveModel.class);
        if (!isAdminChat) {
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancel(1);
            }
            partnerId = getIntent().getStringExtra(Constants.TAG_PARTNER_ID);
            partnerImage = getIntent().getStringExtra(Constants.TAG_PARTNER_IMAGE);
            chatId = GetSet.getUserId() + partnerId;
            blockStatus = dbHelper.getBlockStatus(chatId);
            dbHelper.updateRecent(chatId, Constants.TAG_UNREAD_COUNT, "0");
            if (getIntent().hasExtra(Constants.TAG_BLOCKED_BY_ME)) {
                blockStatus = getIntent().getStringExtra(Constants.TAG_BLOCKED_BY_ME);
            }
        } else {
            NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (notificationManager != null) {
                notificationManager.cancel(0);
            }
            chatId = GetSet.getUserId();
            dbHelper.updateRecent(chatId, Constants.TAG_UNREAD_COUNT, "0");
        }

        initView();
        initPermissions();

        if (LocaleManager.isRTL()) {
            btnBack.setRotation(180);
        } else {
            btnBack.setRotation(0);
        }
        
        /*if (ContextCompat.checkSelfPermission(ChatActivity.this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_DENIED)
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            {
                ActivityCompat.requestPermissions(ChatActivity.this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 2);
                return;
            }
        }*/

    }

    // for interstitial advertisements addon
    private void loadAd() {
        mInterstitialAd = new InterstitialAd(this);
        mInterstitialAd.setAdUnitId(Constants.InterstitialAd_ID);
        mInterstitialAd.loadAd(new AdRequest.Builder().addTestDevice("2B125C77FEDAAAACF9E05411F4E1BDFE").build());
        mInterstitialAd.setAdListener(new AdListener() {
            @Override
            public void onAdLoaded() {
                Log.d(TAG, "onAdLoaded: ");
                // Code to be executed when an ad finishes loading.
            }

            @Override
            public void onAdFailedToLoad(int errorCode) {
                // Code to be executed when an ad request fails.
                Log.e("TAG", "FailedToLoad: " + errorCode);

            }

            @Override
            public void onAdOpened() {
                // Code to be executed when the ad is displayed.
            }

            @Override
            public void onAdClicked() {
                // Code to be executed when the user clicks on an ad.
            }

            @Override
            public void onAdLeftApplication() {
                // Code to be executed when the user has left the app.
            }

            @Override
            public void onAdClosed() {

                // Code to be executed when the interstitial ad is closed.

                mInterstitialAd.loadAd(new AdRequest.Builder().build());
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    if (GetSet.getGems() >= AdminData.videoCallsGems) {
                        if (NetworkReceiver.isConnected()) {
                            AppRTCUtils appRTCUtils = new AppRTCUtils(getApplicationContext());
                            Intent callIntent = appRTCUtils.connectToRoom(partnerId, Constants.TAG_SEND, Constants.TAG_VIDEO);
                            callIntent.putExtra(Constants.TAG_USER_NAME, partnerName);
                            callIntent.putExtra(Constants.TAG_USER_IMAGE, partnerImage);
                            callIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            startActivity(callIntent);
                        } else {
                            App.makeToast(getString(R.string.no_internet_connection));
                        }
                    } else {
                        App.makeToast(getString(R.string.not_enough_gems));
                    }
                }

            }
        });


    }


    private void initView() {
        /*SlidrConfig config = new SlidrConfig.Builder()
                .position(SlidrPosition.LEFT)
                .sensitivity(1f)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();

        sliderInterface = Slidr.attach(this, config);
        Slidr.attach(this, config);*/

        initLoadingDialog();
        txtTitle.setText(partnerName);
        if (!isAdminChat && imgPartner != null) {
            Glide.with(this)
                    .load(Constants.IMAGE_URL + partnerImage)
                    .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                    .into(imgPartner);
            imgPartner.setVisibility(View.VISIBLE);
        } else if (imgPartner != null) {
            imgPartner.setVisibility(View.GONE);
            setPartnerOnline(false);
        }
        adapter = new ChatAdapter(this);
        mLayoutManager = new LinearLayoutManager(this, RecyclerView.VERTICAL, true);
        mLayoutManager.setReverseLayout(true);
        mLayoutManager.setStackFromEnd(true);
        recyclerView.setLayoutManager(mLayoutManager);
        recyclerView.setAdapter(adapter);
        if (recyclerView.getItemAnimator() != null) {
            ((SimpleItemAnimator) recyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        }
        if (isAdminChat) {
            txtTitle.setVisibility(View.GONE);
            btnContactUs.setVisibility(View.VISIBLE);
            txtSubTitle.setVisibility(View.GONE);
            setPartnerOnline(false);
            edtMessage.setVisibility(View.GONE);
            edtLay.setVisibility(View.GONE);
            btnVideoCall.setVisibility(View.GONE);
            btnMenu.setVisibility(View.GONE);
            admintit.setVisibility(View.VISIBLE);

            // for chat translation addon
            btnLanguage.setVisibility(View.INVISIBLE);

            //for audio call addon
            btnAudioCall.setVisibility(View.INVISIBLE);

            getMessageList(currentPage = 0);
            getAdminMessages();
        } else {
            admintit.setVisibility(View.GONE);
            txtTitle.setVisibility(View.VISIBLE);
            btnLanguage.setVisibility(View.GONE);

            //for audio call addon (make visible)
            btnAudioCall.setVisibility(View.VISIBLE);

            if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
            txtSubTitle.setVisibility(View.GONE);
            setPartnerOnline(false);
            }
            else {
            txtSubTitle.setVisibility(View.VISIBLE);
            }
            profileLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(isRecording)
                        return;
                    Intent profile = new Intent(getApplicationContext(), OthersProfileActivity.class);
                    profile.putExtra(Constants.TAG_PARTNER_ID, partnerId);
                    profile.putExtra(Constants.TAG_PARTNER_NAME, partnerName);
                    profile.putExtra(Constants.TAG_PARTNER_IMAGE, partnerImage);
                    profile.putExtra(Constants.TAG_FROM, Constants.TAG_MESSAGE);
                    profile.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(profile);
                }
            });
            getMessageList(currentPage = 0);
        }

        edtMessage.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                stopAudioViewHolder();
                return false;
            }
        });
        edtMessage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).showSoftInput(edtMessage, InputMethodManager.SHOW_FORCED);
//                hideAttachment();
                stopAudioViewHolder();
            }
        });

        edtMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (runnable != null) {
                    handler.removeCallbacks(runnable);
                }

                // for voice messages addon
                if (charSequence.length() > 0)
                    setTyping(true);
                if (charSequence.length() > 0) {
                    btnRecord.setVisibility(View.VISIBLE);
                    setTyping(true);
                } else {
                    btnRecord.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {
                runnable = new Runnable() {
                    public void run() {
                        setTyping(false);
                    }
                };
                handler.postDelayed(runnable, 1000);

                if (editable.length() > 0 && !btnSendShow) {
                    btnSendShow = true;
                    slideOutAnim();
                } else if (editable.length() == 0) {
                    btnSendShow = false;
                    slideInAnim();
                }
            }
        });

        endlessRecyclerOnScrollListener = new EndlessRecyclerOnScrollListener(mLayoutManager) {
            @Override
            public void onLoadMore(int page, int totalItemsCount, RecyclerView view) {
                getMessageList(currentPage = page);
            }
        };
        endlessRecyclerOnScrollListener.resetState();
        recyclerView.addOnScrollListener(endlessRecyclerOnScrollListener);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                recyclerView.scrollToPosition(0);
            }
        }, 10);

        // for voice messages addon
        setVoiceRecorder();

        if (!isAdminChat) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    dbHelper.updateMessageReadStatus(chatId, GetSet.getUserId());
                    if (blockStatus != null && blockStatus.equals(Constants.TAG_FALSE)) {
                        sendReadStatus();
                    }
                }
            }, 2000);
        }
    }

    private void setPartnerOnline(boolean online) {
        int vis = online ? View.VISIBLE : View.GONE;
        if (onlineDot != null) {
            onlineDot.setVisibility(vis);
        }
        if (onlineStatusDot != null) {
            onlineStatusDot.setVisibility(vis);
        }
    }

    private void initPermissions() {


        storagePermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {
                    if (isCameraClicked) btnCamera.performClick();
                    else if (isGalleryClicked) btnGallery.performClick();
                } else {
                    Log.d(TAG, "requestPermissions: ");
                    for (Map.Entry<String, Boolean> x : result.entrySet()) {
                        if (!x.getValue()) {
                            if (ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, x.getKey())) {
                                if (isCameraClicked) {
                                    openCameraIntent();
                                } else {
                                    storagePermissionResult.launch(PermissionsUtils.getStoragePermissions());
                                }
                            } else {
                                PermissionsUtils.openPermissionDialog(ChatActivity.this, new OnOkCancelClickListener() {
                                    @Override
                                    public void onOkClicked(Object o) {
                                        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                Uri.fromParts("package", BuildConfig.APPLICATION_ID, null));
                                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                        startActivity(intent);
                                    }

                                    @Override
                                    public void onCancelClicked(Object o) {
                                        if (isCameraClicked && ActivityCompat.checkSelfPermission(getApplicationContext(), CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                            openCameraIntent();
                                        }
                                    }
                                }, getString(R.string.storage_error));
                            }
                            break;
                        }
                    }
                }

            }
        });

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == Activity.RESULT_OK) {
                            // There are no request codes
                            Intent data = result.getData();
                            try {
                                boolean isCamera = (data == null
                                        || data.getData() == null);
                                String fileName = getString(R.string.app_name) + System.currentTimeMillis() + Constants.IMAGE_EXTENSION;
                                Uri file = null;
                                if (isCamera) {     /** CAMERA **/
                                    Log.d(TAG, "onActivityResult: " + mCurrentPhotoUri.getPath());

                                    file = storageUtils.saveToSDCard(FileUtil.decodeBitmap(ChatActivity.this, mCurrentPhotoUri), Constants.TAG_SENT, fileName);

                                    deleteFileForUri(mCurrentPhotoUri);
                                    mCurrentPhotoUri = null;
                                } else {            /** ALBUM **/

                                    //String mimeType = getContentResolver().getType(data.getData());
                                    String mimeType = getMimeType(data.getData());
                                    if (mimeType != null && mimeType.startsWith("image")) {
                                        //   Bitmap bitmap=getRotatedBitmap(data.getData(),FileUtil.decodeBitmap(ChatActivity.this, data.getData()));
                                        file = storageUtils.saveToSDCard(FileUtil.decodeBitmap(ChatActivity.this, data.getData()), Constants.TAG_SENT, fileName);

                                    } else {
                                        return;
                                    }
                                }
                                /*Bitmap bitmap = ImagePicker.getImageFromResult(getApplicationContext(), requestCode, resultCode, data);
                                Log.d(TAG, "onActivityResult: " + bitmap);
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    try {
                                        if (storageUtils.saveToGallery(bitmap, Constants.TAG_SENT, fileName)) {
                                            App.makeToast(getString(R.string.saved_to_gallery));
                                        }
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                } else {
                                    file = storageUtils.saveToSDCard(bitmap, Constants.TAG_SENT, fileName);
                                    if (file != null)
                                        App.makeToast(getString(R.string.saved_to_gallery));

                                }*/

                                if (file != null) {
                                    String thumbnail = storageUtils.saveThumbNail(FileUtil.decodeBitmap(ChatActivity.this, file), fileName);
                                    try {
                                        ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(file, "r");
                                        byte[] imageBytes = ByteStreams.toByteArray(new FileInputStream(pfd.getFileDescriptor()));
                                        JSONObject jsonObject = updateDB(Constants.TAG_IMAGE, fileName, fileName, thumbnail, Constants.TAG_SENDING);
                                        uploadChatImage(imageBytes, fileName, thumbnail, jsonObject);
                                    } catch (Exception e) {
                                        //   Timber.e(e);
                                        //   Toasty.error(this, R.string.something_went_wrong).show();
                                    }
                                    /**
                                     * The image is working fine without a compression.
                                     */
                                    /*Runnable compressionTask = new ImageCompressionTask(this, imageUri,
                                            outUri -> {
                                                try {
                                                    ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(outUri, "r");
                                                    byte[] imageBytes = ByteStreams.toByteArray(new FileInputStream(pfd.getFileDescriptor()));
                                                    JSONObject jsonObject = updateDB(Constants.TAG_IMAGE, fileName, fileName, thumbnail, Constants.TAG_SENDING);
                                                    uploadChatImage(imageBytes, fileName, thumbnail, jsonObject);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                    Toasty.error(this, R.string.something_went_wrong).show();
                                                }
                                            });
                                    mExecutorService.execute(compressionTask);*/

                                    /*@SuppressLint("StaticFieldLeak")
                                    ImageCompression imageComimageCompressionpression = new ImageCompression(ChatActivity.this) {
                                        @Override
                                        protected void onPostExecute(String imagePath) {
                                            try {
                                                JSONObject jsonObject = updateDB(Constants.TAG_IMAGE, fileName, fileName, thumbnail, Constants.TAG_SENDING);
                                                uploadChatImage(AppUtils.getBytes(imageStream), fileName, thumbnail, jsonObject);
                                            } catch (IOException ex) {
                                                ex.printStackTrace();
                                            }
                                        }
                                    };
                                    imageCompression.execute(uploadedFile.getPath());*/
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                });
    }

/*

    public static Bitmap getRotatedBitmap(Uri uri,Bitmap bitmap) throws IOException {
        ExifInterface exif = null;
        try {

            exif = new ExifInterface(getImageFilePath(new ChatActivity(),uri));
            int rotation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            int rotationInDegrees = exifToDegrees(rotation);
            Matrix matrix = new Matrix();
            if (rotation != 0) {matrix.preRotate(rotationInDegrees);}
            BitmapFactory.Options options = new BitmapFactory.Options();
            Bitmap adjustedBitmap = Bitmap.createBitmap(bitmap, 0, 0, options.outWidth, options.outHeight, matrix, true);
            return adjustedBitmap;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
    public static String getImageFilePath(Context context, Uri uri) {
        String path = null;*/
    /*from  w ww  . j av  a2s  .c o m*//*

        Cursor cursor = null;

        try {
            cursor = context.getContentResolver().query(uri, new String[] { MediaStore.Images.Media.DATA }, null, null, null);
            cursor.moveToFirst();

            path = cursor.getString(cursor.getColumnIndex(MediaStore.Images.Media.DATA));
        } finally {
            cursor.close();
        }

        return path;
    }
    private static int exifToDegrees(int exifOrientation) {
        if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_90) { return 90; }
        else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_180) {  return 180; }
        else if (exifOrientation == ExifInterface.ORIENTATION_ROTATE_270) {  return 270; }
        return 0;
    }

*/


    public String getMimeType(Uri uri) {
        String mimeType = null;
        if (uri.getScheme().equals(ContentResolver.SCHEME_CONTENT)) {
            ContentResolver cr = this.getContentResolver();
            mimeType = cr.getType(uri);
        } else {
            String fileExtension = MimeTypeMap.getFileExtensionFromUrl(uri
                    .toString());
            mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                    fileExtension.toLowerCase());
        }
        Log.d(TAG, "getMimeType: " + mimeType);
        return mimeType;
    }

    private void slideOutAnim() {
        btnSend.setVisibility(View.VISIBLE);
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
            btnSend.setVisibility(View.VISIBLE);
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

    private void slideInAnim() {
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
                btnSend.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        btnSend.startAnimation(animate);
    }

    private void getMessageList(int offset) {

        if (isAdminChat) {
            liveModel.getAdminMessages(this, chatId, limit, offset * limit)
                    .observe(this, new Observer<List<ChatResponse>>() {
                        @Override
                        public void onChanged(List<ChatResponse> chatResponses) {
                            adapter.setData(chatResponses);
                        }
                    });

        } else {
            liveModel.getMessages(this, chatId, limit, offset * limit).observe(this, new Observer<List<ChatResponse>>() {
                @Override
                public void onChanged(List<ChatResponse> chatResponses) {
                    adapter.setData(chatResponses);
//                    Log.d(TAG, "getMessageList: "+chatResponses.get(0).getMessage().toString());
                    // for smart reply addon
                    if (chatResponses.size() > 0){
                        for (ChatResponse messagesData : chatResponses){
                            if (messagesData.getMessageType().equals(Constants.TAG_TEXT)){
                                if (messagesData.getUserId()!=null && !messagesData.getUserId().equals(chatId)){
                                    generateReplies(messagesData);
                                }
                                break;
                            }else {
                                mSmartRepliesRecyler.setVisibility(View.GONE);
                            }


                        }
                    }

                    // for chat translation addon
                    applyChatTranslations(chatResponses);

                }
            });
        }
    }

    private void applyChatTranslations(List<ChatResponse> chatResponses) {
        if (chatResponses == null || chatResponses.isEmpty()) {
            return;
        }

        String chatLanguage = SharedPref.getString(SharedPref.CHAT_LANGUAGE, SharedPref.DEFAULT_CHAT_LANGUAGE);
        if (chatLanguage.equals("")) {
            return;
        }

        for (int i = 0; i < chatResponses.size(); i++) {
            ChatResponse messagesData = chatResponses.get(i);
            if (!Constants.TAG_RECEIVED.equals(messagesData.getMessageEnd())
                    || !Constants.TAG_TEXT.equals(messagesData.getMessageType())) {
                continue;
            }
            if (messagesData.getUserId() == null || messagesData.getUserId().equals(chatId)) {
                continue;
            }

            final int position = i;
            String message = messagesData.getMessage();
            new TranslateLanguageTasks(ChatActivity.this, message, true) {
                @Override
                protected void onPostExecute(String translatedMsg) {
                    messagesData.setMessage(translatedMsg);
                    adapter.notifyItemChanged(position);
                }
            }.execute();
        }
    }

    /*  new TranslateLanguageTask(ChatActivity.this,messagesData.getMessage()){

                                    @Override
                                    protected void onPostExecute(String translatedMsg) {
                                        messagesData.setMessage(translatedMsg);
                                        Log.i(TAG, "chatactranslatedMsgonClick: "+translatedMsg);

                                    }
                                }.execute();*/
    public void getAdminMessages() {
        if (NetworkReceiver.isConnected()) {
            long lastTime = 0L;
            ChatResponse lastMessage;
            lastMessage = dbHelper.getLastAdminMessage();
            if (lastMessage != null && lastMessage.getCreatedAt() != null) {
                lastTime = Long.parseLong(lastMessage.getCreatedAt());
            }
            Call<AdminMessageResponse> call = apiInterface.getAdminMessages(GetSet.getUserId(), Constants.TAG_ANDROID, GetSet.getCreatedAt(), lastTime);
            call.enqueue(new Callback<AdminMessageResponse>() {
                @Override
                public void onResponse(Call<AdminMessageResponse> call, Response<AdminMessageResponse> response) {

                    if (response.isSuccessful() && response.body().getStatus().equals(Constants.TAG_TRUE)) {
                        Log.d(TAG, "onResponse: " + response.body().getMessage());
                        for (AdminMessageResponse.MessageData messageData : response.body().getMessageData()) {
                            dbHelper.addAdminMessage(messageData);
                            dbHelper.addAdminRecentMessage(messageData, 0);
                            ChatResponse chatResponse = new ChatResponse();
                            chatResponse.setChatId(GetSet.getUserId());
                            chatResponse.setReceiverId(GetSet.getUserId());
                            chatResponse.setMessageType(messageData.getMsgType());
                            chatResponse.setMessageEnd(Constants.TAG_RECEIVE);
                            chatResponse.setMessage(messageData.getMsgData());
                            chatResponse.setMessageId(messageData.getMsgId());
                            chatResponse.setChatTime(messageData.getCreateaAt());
                            chatResponse.setCreatedAt(messageData.getMsgAt());
                            chatResponse.setChatType(Constants.TAG_ADMIN);
                            liveModel.addAdminMessage(chatResponse);
                        }
                    }
                }

                @Override
                public void onFailure(Call<AdminMessageResponse> call, Throwable t) {

                }
            });
        } else {
            getMessageList(currentPage = 0);
        }
    }

    private void setTyping(boolean isTyping) {
        if (blockStatus != null && !blockStatus.equals(Constants.TAG_TRUE)) {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put(Constants.TAG_TYPE, Constants.TAG_USER_TYPING);
                jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
                jsonObject.put(Constants.TAG_RECEIVER_ID, partnerId);
                jsonObject.put(Constants.TAG_TYPING_STATUS, isTyping ? Constants.TAG_TYPING : Constants.TAG_UNTYPING);
                Logging.i(TAG, "setTyping: " + jsonObject);
                AppWebSocket.getInstance(this).send(jsonObject.toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void sendReadStatus() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(Constants.TAG_TYPE, Constants.TAG_UPDATE_READ);
            jsonObject.put(Constants.TAG_USER_ID, GetSet.getUserId());
            jsonObject.put(Constants.TAG_RECEIVER_ID, partnerId);
            Log.i(TAG, "sendReadStatus: " + jsonObject.toString());
            AppWebSocket.getInstance(this).send(jsonObject.toString());
        } catch (JSONException e) {
            Log.i(TAG, "sendReadStatus: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), isConnected);
        if (isConnected) {
            AppWebSocket.getInstance(this).setWebSocketClient(null);
            AppWebSocket.setNullInstance();
            AppWebSocket.getInstance(this);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
//        EventBus.getDefault().register(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        appUtils.resumeExternalAudio();
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
        AppWebSocket.setCallEvents(this);
        blockStatus = dbHelper.getBlockStatus(chatId);
        Log.i(TAG, "onResume: " + blockStatus);
        checkOnline();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.LANGUAGE_REQUEST_CODE) {
            getMessageList(currentPage);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();

//        EventBus.getDefault().unregister(this);
    }

    @Override
    protected void onPause() {
        Log.i(TAG, "stopAudioViewHolderonPause: "+"");
        try {
            AppWebSocket.setCallEvents(null);
        } catch (Exception e) {
            Logging.e(TAG, "onDestroy: " + e.getMessage());
        }
//        edtMessage.setError(null);
        onlineHandler.removeCallbacks(onlineRunnable);
        AppUtils.hideKeyboard(ChatActivity.this);
        stopAudioViewHolder();
        super.onPause();

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterNetworkReceiver();
    }

    private void checkOnline() {
        if (blockStatus != null && !blockStatus.equals(Constants.TAG_TRUE)) {
            onlineHandler.post(onlineRunnable);
        }
    }

    /*@Subscribe(threadMode = ThreadMode.MAIN)
    public void onMessageEvent(String userId) {
        if (partnerId.equals(userId)) {
            getProfile(partnerId);
        }
    }*/

    @OnClick({R.id.btnBack, R.id.btnMenu, R.id.btnVideoCall, R.id.btnGallery, R.id.btnCamera,
            R.id.btnAdd, R.id.btnSend, R.id.btnContactUs, R.id.btnLanguage, R.id.btnGif, R.id.btnEmoji, R.id.btnAudioCall})
    public void onViewClicked(View view) {
        stopAudioViewHolder();
        switch (view.getId()) {
            case R.id.btnBack:
                if(isRecording)
                    return;
                hideKeyboard(ChatActivity.this);
                onBackPressed();
                break;
            case R.id.btnVideoCall:
                if(isRecording)
                    return;
                if (ContextCompat.checkSelfPermission(ChatActivity.this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_DENIED)
                {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    {
                        ActivityCompat.requestPermissions(ChatActivity.this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 2);
                        return;
                    }
                }
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_call_description));
                } else {
                    if (GetSet.getGems() >= AdminData.videoCallsGems) {
                        if (NetworkReceiver.isConnected()) {
                            AppRTCUtils appRTCUtils = new AppRTCUtils(getApplicationContext());
                            Intent callIntent = appRTCUtils.connectToRoom(partnerId, Constants.TAG_SEND, Constants.TAG_VIDEO);
                            callIntent.putExtra(Constants.TAG_USER_NAME, partnerName);
                            callIntent.putExtra(Constants.TAG_USER_IMAGE, partnerImage);
                            callIntent.putExtra(Constants.TAG_USER_ID, GetSet.getUserId());
                            callIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            startActivity(callIntent);
                        } else {
                            App.makeToast(getString(R.string.no_internet_connection));
                        }
                    } else {
                        App.makeToast(getString(R.string.not_enough_gems));
                    }
                }
                break;

            //for audio call addon
            case R.id.btnAudioCall:
                if(isRecording)
                    return;
                if (ContextCompat.checkSelfPermission(ChatActivity.this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_DENIED)
                {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    {
                        ActivityCompat.requestPermissions(ChatActivity.this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, 2);
                        return;
                    }
                }
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    if (NetworkReceiver.isConnected()) {
                        AppRTCUtils appRTCUtils = new AppRTCUtils(getApplicationContext());
                        Intent callIntent = appRTCUtils.connectToRoom(partnerId, Constants.TAG_SEND, Constants.TAG_AUDIO);
                        callIntent.putExtra(Constants.TAG_USER_NAME, partnerName);
                        callIntent.putExtra(Constants.TAG_USER_IMAGE, partnerImage);
                        callIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                        startActivity(callIntent);
                    } else {
                        App.makeToast(getString(R.string.no_internet_connection));
                    }
                }
                break;

            case R.id.btnMenu:
                if(isRecording)
                    return;
                openMenu(view);
                break;
            case R.id.btnGallery:
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    App.preventMultipleClick(btnGallery);
                    pickImage();
                    //   ImagePicker.pickImage(ChatActivity.this);

                  /*  Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                    Intent pickIntent = new Intent(Intent.ACTION_PICK, collection);
                    pickIntent.setType("image/jpeg");

                    Intent chooserIntent = Intent.createChooser(pickIntent, "Select a picture");

                    if (chooserIntent.resolveActivity(getPackageManager()) != null) {
                        startActivityForResult(chooserIntent, REQUEST_CODE_PICK_IMAGE);
                    }*/
                }
                break;
            case R.id.btnCamera:
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    App.preventMultipleClick(btnCamera);
                    pickImage();
                    //  ImagePicker.pickImage(ChatActivity.this);
                }
                break;
           /* case R.id.btnAdd:
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else if (ActivityCompat.checkSelfPermission(getApplicationContext(), WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(getApplicationContext(), CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(ChatActivity.this, new String[]{WRITE_EXTERNAL_STORAGE, CAMERA},
                            Constants.STORAGE_REQUEST_CODE);
                } else {
                    ImagePicker.pickImage(ChatActivity.this);
                }
                break;*/

            case R.id.btnAdd:
               /* if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
                    btnAdd.setVisibility(View.GONE);
                    AppUtils.hideKeyboard(this);
                    showAttachment();

                }*/
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else {
//                    ImagePicker.pickImage(ChatActivity.this);
                    pickImage();
                }
                break;

            // for emojis and gifs in chat addon
            case R.id.btnGif:
            case R.id.btnEmoji:
                if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                }
                else {
                    giphyDialogFragment = GiphyDialogFragment.Companion.newInstance(settings, Constants.KEY_GIPHY_API, false);
                    giphyDialogFragment.show(getSupportFragmentManager(), "giphy_dialog");
                    giphyDialogFragment.setGifSelectionListener(this);
                }
                //old version
               /* giphyDialogFragment = GiphyDialogFragment.Companion.newInstance(settings);
                giphyDialogFragment.show(getSupportFragmentManager(), "giphy_dialog");
                giphyDialogFragment.setGifSelectionListener(this);*/


                break;

            case R.id.btnSend:
                if (TextUtils.isEmpty("" + edtMessage.getText().toString().trim())) {
                    edtMessage.setError(getString(R.string.enter_your_message));
                } else if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                    App.makeToast(getString(R.string.unblock_description));
                } else if (!NetworkReceiver.isConnected()) {
                    App.makeToast(getString(R.string.no_internet_connection));
                } else {
//                    sendChat(Constants.TAG_TEXT, "", "", "");
                    String textsend = edtMessage.getText().toString();
                    sendChat(Constants.TAG_TEXT, "", "", "", textsend);
                    edtMessage.setText("");
                }
                break;
            case R.id.btnContactUs:
                if (NetworkReceiver.isConnected()) {
                    sendEmail();
                } else {
                    App.makeToast(getString(R.string.no_internet_connection));
                }
                break;

            // for chat translation addon
            case R.id.btnLanguage:
                if(isRecording)
                    return;
                Intent language = new Intent(getApplicationContext(), LanguageActivity.class);
                language.putExtra(Constants.TAG_FROM, Constants.TAG_CHAT);
                language.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK );
                language.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivityForResult(language,Constants.LANGUAGE_REQUEST_CODE);
                Log.i(TAG, "onViewClicked1: "+language);
                break;
        }
    }

    @Override
    public void onBackPressed() {
        isBackPressed = true;
        if (streamApiCall != null) {
            streamApiCall.cancel();
        }
        MediaPlayerUtils.pauseMediaPlayer();
        MediaPlayerUtils.releaseMediaPlayer();
        currentMessageId = null;
        super.onBackPressed();
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );

        // Save a file: path for use with ACTION_VIEW intents
        currentPhotoFile = image;
        return image;
    }


    private void sendEmail() {
        try {

            String reportContent = "\n\n" + "DEVICE OS VERSION CODE: " + Build.VERSION.SDK_INT + "\n" +
                    "DEVICE VERSION CODE NAME: " + Build.VERSION.CODENAME + "\n" +
                    "DEVICE NAME: " + AppUtils.getDeviceName() + "\n" +
                    "VERSION CODE: " + BuildConfig.VERSION_CODE + "\n" +
                    "VERSION NAME: " + BuildConfig.VERSION_NAME + "\n" +
                    "PACKAGE NAME: " + BuildConfig.APPLICATION_ID + "\n" +
                    "BUILD TYPE: " + BuildConfig.BUILD_TYPE;

            final Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:")); // only email apps should handle this
            emailIntent.putExtra(Intent.EXTRA_EMAIL,
                    new String[]{"" + AdminData.contactEmail});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Feedback");
            emailIntent.putExtra(Intent.EXTRA_TEXT, reportContent);
            try {
                //start email intent
                startActivity(Intent.createChooser(emailIntent, "Email"));
            } catch (Exception e) {
                //if any thing goes wrong for example no email client application or any exception
                //get and show exception message
                App.makeToast(e.getMessage());
            }
        } catch (Exception e) {
            Logging.e(TAG, "sendEmail: " + e.getMessage());
        }
    }

    private void openMenu(View view) {
        popupMenu = new PopupMenu(ChatActivity.this, btnMenu, R.style.PopupMenuBackground);
        popupMenu.getMenuInflater().inflate(R.menu.chat_menu, popupMenu.getMenu());
        popupMenu.setGravity(Gravity.START);
        if (blockStatus.equals(Constants.TAG_TRUE))
            popupMenu.getMenu().getItem(1).setTitle(getString(R.string.unblock));
        else popupMenu.getMenu().getItem(1).setTitle(getString(R.string.block));

        Typeface typeface;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            typeface = getResources().getFont(R.font.font_light);
        } else {
            typeface = ResourcesCompat.getFont(this, R.font.font_light);
        }
        for (int i = 0; i < popupMenu.getMenu().size(); i++) {
            MenuItem menuItem = popupMenu.getMenu().getItem(i);
            SpannableString mNewTitle = new SpannableString(menuItem.getTitle());
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                mNewTitle.setSpan(new TypefaceSpan(typeface), 0, mNewTitle.length(), Spannable.SPAN_INCLUSIVE_INCLUSIVE);
            } else {
                mNewTitle.setSpan(new CustomTypefaceSpan("", typeface), 0, mNewTitle.length(), Spannable.SPAN_INCLUSIVE_INCLUSIVE);
            }
            menuItem.setTitle(mNewTitle);
        }

        popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            public boolean onMenuItemClick(MenuItem item) {
                if (item.getTitle().toString().equals(getString(R.string.clear_chat))) {
                    openClearChatDialog();
                } else if (item.getTitle().toString().equals(getString(R.string.block))) {
                    JSONObject json = new JSONObject();
                    try {
                        json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
                        json.put(Constants.TAG_RECEIVER_ID, partnerId);
                        json.put(Constants.TAG_BLOCKED, true);
                        Logging.i(TAG, "blockUser: " + json);
                        AppWebSocket.getInstance(ChatActivity.this).send(json.toString());
                        blockUnBlockUser(partnerId);
                        if (dbHelper.isChatIdExists(chatId)) {
                            dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_TRUE);
                            dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                            dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                        } else {
                            dbHelper.insertBlockStatus(chatId, partnerId, partnerName, partnerImage, Constants.TAG_TRUE);
                            if (dbHelper.isChatIdExists(chatId)) {
                                dbHelper.updateChatDB(chatId, Constants.TAG_ONLINE_STATUS, Constants.TAG_FALSE);
                                dbHelper.updateChatDB(chatId, Constants.TAG_TYPING_STATUS, Constants.TAG_UNTYPING);
                            }
                        }
                        EventBus.getDefault().postSticky(partnerId);
                        blockStatus = Constants.TAG_TRUE;
                        onlineHandler.removeCallbacks(onlineRunnable);
                        txtSubTitle.setVisibility(View.GONE);
                        setPartnerOnline(false);
                        txtTyping.setVisibility(View.GONE);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    popupMenu.dismiss();
                    App.makeToast(getString(R.string.user_blocked_successfully));
                } else if (item.getTitle().toString().equals(getString(R.string.unblock))) {
                    JSONObject json = new JSONObject();
                    try {
                        json.put(Constants.TAG_TYPE, Constants.TAG_BLOCK_USER);
                        json.put(Constants.TAG_RECEIVER_ID, partnerId);
                        json.put(Constants.TAG_BLOCKED, false);
                        Logging.i(TAG, "UnBlockUser: " + json);
                        AppWebSocket.getInstance(ChatActivity.this).send(json.toString());
                        blockUnBlockUser(partnerId);
                        if (dbHelper.isChatIdExists(chatId)) {
                            dbHelper.updateChatDB(chatId, Constants.TAG_BLOCKED_BY_ME, Constants.TAG_FALSE);
                        } else {
                            dbHelper.insertBlockStatus(chatId, partnerId, partnerName, partnerImage, Constants.TAG_FALSE);
                        }
                        EventBus.getDefault().postSticky(partnerId);
                        blockStatus = Constants.TAG_FALSE;
                        txtSubTitle.setVisibility(View.VISIBLE);
                        checkOnline();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    popupMenu.dismiss();
                    App.makeToast(getString(R.string.unblocked_successfully));
                }
                return true;
            }
        });
        popupMenu.show();
    }

    @Override
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

    }

    private void openClearChatDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(ChatActivity.this, R.style.Theme_AppCompat_DayNight_Dialog_Alert);
        builder.setMessage(getString(R.string.really_want_clear));
        builder.setPositiveButton(getString(R.string.okay), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                hideKeyboard(ChatActivity.this);
                dbHelper.deleteMessages(chatId);
                if (MessageLiveModel.msgLiveData != null) {
                    MessageLiveModel.msgLiveData.setValue(new ArrayList<>());
                }
                AppUtils.hideKeyboard(ChatActivity.this);
                popupMenu.dismiss();
                ChatFragment.isClearChat = true;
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

    private void blockUnBlockUser(String partnerId) {
        if (NetworkReceiver.isConnected()) {
            HashMap<String, String> requestMap = new HashMap<>();
            requestMap.put(Constants.TAG_USER_ID, GetSet.getUserId());
            requestMap.put(Constants.TAG_BLOCK_USER_ID, partnerId);
            Call<HashMap<String, String>> call = apiInterface.blockUser(requestMap);
            call.enqueue(new Callback<HashMap<String, String>>() {
                @Override
                public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                    if (response.isSuccessful()) {
                        HashMap<String, String> responseMap = response.body();
                        if (responseMap.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
//                            Log.i(TAG, "onResponse: " + responseMap);
                        }
                    }
                }

                @Override
                public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                    call.cancel();
                    t.printStackTrace();
                }
            });
        }
    }

    private void deleteFileForUri(Uri uri) {
        if (uri != null) {
            ContentResolver contentResolver = getContentResolver();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                if (contentResolver.delete(uri, null, null) > 0) {
                    // Timber.i("Save to gallery: deleted %s", uri.getPath());
                } else {
                    //   Timber.i("Save to gallery: failed deleting %s", uri.getPath());
                }
            } else {
                /* For Android 11 (R) and above, use this snippet */
                        /*PendingIntent trashPendingIntent = MediaStore.createTrashRequest(contentResolver, Collections.singleton(mTempSavedFileUri), true);
                        try {
                            startIntentSenderForResult(trashPendingIntent.getIntentSender(), 120, null, 0, 0, 0);
                        } catch (IntentSender.SendIntentException e) {
                            e.printStackTrace();
                            Timber.e("Save to gallery: failed deleting %s", mTempSavedFileUri.getPath());
                        }*/
            }
        }
    }

    private void pickImage() {

        View contentView = getLayoutInflater().inflate(R.layout.bottom_sheet_image_pick_options, findViewById(R.id.parentLay), false);
        BottomSheetDialog pickerOptionsSheet = new BottomSheetDialog(this, R.style.SimpleBottomDialog);
        pickerOptionsSheet.setCanceledOnTouchOutside(true);
        pickerOptionsSheet.setContentView(contentView);
        //    pickerOptionsSheet.setDismissWithAnimation(true);

        View layoutCamera = contentView.findViewById(R.id.container_camera_option);
        View layoutGallery = contentView.findViewById(R.id.container_gallery_option);

        layoutCamera.setOnClickListener(v -> {
            isGalleryClicked = false;
            isCameraClicked = true;
            String[] permissionArray;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                permissionArray = PermissionsUtils.CAMERA_PERMISSION;
            } else {
                permissionArray = PermissionsUtils.CAMERA_STORAGE_PERMISSION;
            }
            if (PermissionsUtils.checkPermissionsArray(permissionArray, ChatActivity.this)) {
                openCameraIntent();
            } else {
                ActivityCompat.requestPermissions(ChatActivity.this, permissionArray,
                        PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE);
            }
            pickerOptionsSheet.dismiss();
        });
        layoutGallery.setOnClickListener(v -> {
            isCameraClicked = false;
            isGalleryClicked = true;
            if (PermissionsUtils.checkStoragePermission(ChatActivity.this)) {
                Uri collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                Intent pickIntent = new Intent(Intent.ACTION_PICK, collection);
                pickIntent.setType("image/jpeg");

                Intent chooserIntent = Intent.createChooser(pickIntent, "Select a picture");

                if (chooserIntent.resolveActivity(getPackageManager()) != null) {
                    pickImageLauncher.launch(chooserIntent);
                }
                pickerOptionsSheet.dismiss();
            } else {
                pickerOptionsSheet.dismiss();
                requestStoragePermissions();
            }
        });

        pickerOptionsSheet.show();
    }

    private void openCameraIntent() {
        Intent captureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        captureIntent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

        if (captureIntent.resolveActivity(getPackageManager()) != null) {
            // Create the File where the photo should go
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                // Error occurred while creating the File
                //     Timber.e(ex);
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                mCurrentPhotoUri = FileProvider.getUriForFile(this,
                        getString(R.string.file_provider_authority),
                        photoFile);
                captureIntent.putExtra(MediaStore.EXTRA_OUTPUT, mCurrentPhotoUri);
                pickImageLauncher.launch(captureIntent);
            }
        }
    }

    private void requestStoragePermissions() {
        storagePermissionResult.launch(PermissionsUtils.getStoragePermissions());
    }

    private void uploadChatImage(byte[] imageBytes, String fileName, String thumbnail, JSONObject jsonObject) {
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageBytes);
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_CHAT_IMAGE, "image.jpg", requestFile);
        RequestBody userId = RequestBody.create(MediaType.parse("multipart/form-data"), GetSet.getUserId());

        Log.d(TAG, "uploadChatImage: "+ GetSet.getUserId());
        Call<Map<String, String>> call3 = apiInterface.uploadChatImage(body, userId);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Map<String, String> data = response.body();

                Log.d(TAG, "onResponse: "+data.get(Constants.TAG_STATUS)+"  - "+data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE));
                if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                    liveModel.updateImageUpload(jsonObject);
                    sendImageChat(jsonObject, data.get(Constants.TAG_USER_IMAGE), fileName);
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
                Log.d(TAG, "onFailure: "+t.getMessage());
            }
        });
    }

    private void sendChat(String type, String chatImage, String filePath, String thumbnail, String txt) {
        try {
            long unixStamp = System.currentTimeMillis() / 1000L;
            String utcTime = AppUtils.getCurrentUTCTime(this);
            String messageId = GetSet.getUserId() + unixStamp;
            String msg = "";
            switch (type) {
                case Constants.TAG_TEXT:
//                    msg = edtMessage.getText().toString();
                    msg = txt;
                    break;
                case Constants.TAG_IMAGE:
                    msg = chatImage;
                    break;
                // for emojis and gifs in chat addon
                case Constants.TAG_GIF:
                    msg = chatImage;
                    break;

                case Constants.TAG_AUDIO:
                    msg = getFileName(filePath);
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_USER_NAME, GetSet.getName());
            json.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE_END, Constants.TAG_SEND);
            json.put(Constants.TAG_MESSAGE, AppUtils.encryptMessage(msg));
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_CHAT_TIME, utcTime);
            Logging.i(TAG, "sendChat: " + json);
            AppWebSocket.getInstance(this).send(json.toString());

            /*Add receiver info in DB*/
            json.put(Constants.TAG_USER_ID, partnerId);
            json.put(Constants.TAG_USER_NAME, partnerName);
            json.put(Constants.TAG_USER_IMAGE, partnerImage);
            /*Add original message to DB*/
            json.put(Constants.TAG_MESSAGE, msg);
            json.put(Constants.TAG_THUMBNAIL, thumbnail);
            json.put(Constants.TAG_DELIVERY_STATUS, Constants.TAG_SEND);
            json.put(Constants.TAG_PROGRESS, "");
            liveModel.addMessage(getApplicationContext(), json);
            liveModel.addRecentChat(json);
            recyclerView.smoothScrollToPosition(0);
            edtMessage.setText("");
        } catch (JSONException e) {
            Logging.e(TAG, "sendChat: " + e.getMessage());
        }
    }

    private void sendImageChat(JSONObject jsonObject, String chatImage, String fileName) {
        try {
            String utcTime = jsonObject.getString(Constants.TAG_CHAT_TIME);
            String messageId = jsonObject.getString(Constants.TAG_MSG_ID);
            String msg = "";
            String type = jsonObject.getString(Constants.TAG_MSG_TYPE);
            switch (type) {
                case Constants.TAG_TEXT:
                    msg = edtMessage.getText().toString();
                    break;
                case Constants.TAG_IMAGE:
                    msg = chatImage;
                    break;

                // for emojis and gifs in chat addon
                case Constants.TAG_GIF:
                    msg = chatImage;
                    break;

                case Constants.TAG_AUDIO:
                    msg = fileName;
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_USER_NAME, GetSet.getName());
            json.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE, AppUtils.encryptMessage(msg));
            json.put(Constants.TAG_CHAT_TIME, utcTime);
            Logging.i(TAG, "sendImageChat: " + json);
            AppWebSocket.getInstance(this).send(json.toString());
            dbHelper.updateMessage(messageId, Constants.TAG_PROGRESS, Constants.TAG_COMPLETED);
            recyclerView.smoothScrollToPosition(0);
        } catch (JSONException e) {
            Logging.e(TAG, "sendImageChat: " + e.getMessage());
        }
    }

    private JSONObject updateDB(String type, String chatImage, String filePath,
                                String thumbnail, String progress) {
        JSONObject json = new JSONObject();
        try {
            long unixStamp = System.currentTimeMillis() / 1000L;
            String utcTime = AppUtils.getCurrentUTCTime(this);
            String messageId = GetSet.getUserId() + unixStamp;
            String msg = "";
            switch (type) {
                case Constants.TAG_TEXT:
                    msg = edtMessage.getText().toString();
                    break;
                case Constants.TAG_IMAGE:
                    msg = chatImage;
                    break;

                // for emojis and gifs in chat addon
                case Constants.TAG_GIF:
                    msg = chatImage;
                    break;

                case Constants.TAG_AUDIO:
                    msg = getFileName(filePath);
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE_END, Constants.TAG_SEND);
            json.put(Constants.TAG_CHAT_TIME, utcTime);
            json.put(Constants.TAG_USER_ID, partnerId);
            json.put(Constants.TAG_USER_NAME, partnerName);
            json.put(Constants.TAG_USER_IMAGE, partnerImage);
            /*Add original message to DB*/
            json.put(Constants.TAG_MESSAGE, msg);
            json.put(Constants.TAG_THUMBNAIL, thumbnail);
            json.put(Constants.TAG_DELIVERY_STATUS, Constants.TAG_UNREAD);
            json.put(Constants.TAG_PROGRESS, progress);
            liveModel.addMessage(getApplicationContext(), json);
            liveModel.addRecentChat(json);
            recyclerView.smoothScrollToPosition(0);
        } catch (JSONException e) {
            Logging.e(TAG, "updateDB: " + e.getMessage());
        }
        return json;
    }

    private String getFileName(String url) {
        String imgSplit = url;
        int endIndex = imgSplit.lastIndexOf("/");
        if (endIndex != -1) {
            imgSplit = imgSplit.substring(endIndex + 1);
        }
        return imgSplit;
    }

    private void showAttachment() {
        // Prepare the View for the animation
        attachLay.setVisibility(View.VISIBLE);
        // Start the animation
        attachLay.animate()
                .translationX(0)
                .alpha(1.0f)
                .setDuration(100)
                .setListener(null);
    }

    private void hideAttachment() {
        attachLay.animate()
                .translationX(-100)
                .setDuration(100)
                .alpha(1.0f)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        attachLay.setVisibility(View.GONE);

                        btnAdd.setVisibility(View.VISIBLE);
                    }
                });
    }

    public void showLoading() {
        /*Disable touch options*/
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public void hideLoading() {
        /*Enable touch options*/
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    @Override
    public void onWebSocketConnected() {

    }

    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                JSONObject jsonObject = null;
                try {
                    jsonObject = new JSONObject(message);
                    String type = jsonObject.getString(Constants.TAG_TYPE);
                    Log.e(TAG, "onWebSocketMessage: " + isAdminChat + " " + type);
                    if (!isAdminChat) {
                        switch (type) {
                            case Constants.TAG_RECEIVE_CHAT:
                                recyclerView.smoothScrollToPosition(0);

                                if (blockStatus != null && blockStatus.equals(Constants.TAG_FALSE)) {
                                    sendReadStatus();
                                }
                                break;
                            case Constants.TAG_lISTEN_TYPING:
                                Log.e("listenTyping", "- typingMessage");
                                if (jsonObject.getString(Constants.TAG_RECEIVER_ID).equals(GetSet.getUserId())) {
                                    if (blockStatus.equals(Constants.TAG_FALSE)) {
                                        if (jsonObject.getString(Constants.TAG_TYPING_STATUS).equals(Constants.TAG_TYPING)) {
                                            txtSubTitle.setVisibility(View.GONE);
                                            txtTyping.setVisibility(View.VISIBLE);
                                        } else {
                                            new Handler().postDelayed(new Runnable() {
                                                @Override
                                                public void run() {
                                                    txtTyping.setVisibility(View.GONE);
                                                    txtSubTitle.setVisibility(View.VISIBLE);
                                                }
                                            }, 1000);
                                        }
                                    } else {
                                        txtTyping.setVisibility(View.GONE);
                                    }
                                }
                                break;
                            case Constants.TAG_PROFILE_STATUS:
                                if (jsonObject.optString(Constants.TAG_ONLINE_STATUS).equals(Constants.TAG_TRUE)) {

                                    // for chat translation addon
                                    from = true;

                                    if (txtTyping.getVisibility() != View.VISIBLE) {
                                        txtSubTitle.setVisibility(View.VISIBLE);
                                        txtSubTitle.setText(getString(R.string.online));
                                        setPartnerOnline(true);
                                    } else {
                                        txtSubTitle.setVisibility(View.GONE);
                                    }
                                } else if (jsonObject.getString(Constants.TAG_ONLINE_STATUS).equals(Constants.TAG_FALSE)) {
                                    txtSubTitle.setVisibility(View.GONE);
                                    setPartnerOnline(false);
                                } else {
                                    setPartnerOnline(false);
                                    if (txtTyping.getVisibility() != View.VISIBLE) {
                                        txtSubTitle.setVisibility(View.VISIBLE);
                                        txtSubTitle.setText(getString(R.string.last_seen_at) + " " + AppUtils.getRecentDate(getApplicationContext(),
                                                AppUtils.getTimeFromUTC(getApplicationContext(), jsonObject.optString(Constants.TAG_ONLINE_STATUS))).toLowerCase());
                                    }
                                }
                                break;
                            case Constants.TAG_RECEIVE_READ_STATUS:
                                liveModel.changeSentStatus();
                                break;
                            case Constants.TAG_OFFLINE_READ_STATUS:
                                liveModel.changeSentStatus();
                                break;
                        }
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "onWebSocketMessage: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });
    }

    @Override
    public void onWebSocketClose() {

    }

    @Override
    public void onWebSocketError(String description) {

    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case Constants.STORAGE_REQUEST_CODE:
                if (checkPermissions(permissions)) {
                    //   ImagePicker.pickImage(this, "Select your image:");
                    pickImage();
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && shouldShowRequestPermissionRationale(CAMERA)) {
                            requestPermissions(permissions, Constants.STORAGE_REQUEST_CODE);
                        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && shouldShowRequestPermissionRationale(CAMERA) &&
                                shouldShowRequestPermissionRationale(WRITE_EXTERNAL_STORAGE)) {
                            requestPermissions(permissions, Constants.STORAGE_REQUEST_CODE);
                        } else {
                            App.makeToast(getString(R.string.camera_storage_error));
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                            startActivity(i);
                        }
                    }
                }
                break;
            case PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE:
                if (isPermissionsGranted(permissions)) {
                    openCameraIntent();
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, CAMERA)) {
                            requestPermissions(permissions, PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE);
                        } else {
                            App.makeToast(getString(R.string.camera_error));
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                            startActivity(i);
                        }
                    } else {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, CAMERA) &&
                                ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, WRITE_EXTERNAL_STORAGE) &&
                                ActivityCompat.shouldShowRequestPermissionRationale(ChatActivity.this, READ_EXTERNAL_STORAGE)
                        ) {
                            ActivityCompat.requestPermissions(ChatActivity.this, permissions, PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE);
                        } else {
                            App.makeToast(getString(R.string.camera_storage_error));
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                            startActivity(i);
                        }
                    }
                }
                break;
            case Constants.DOWNLOAD_REQUEST_CODE:
                if (!checkPermissions(permissions)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (shouldShowRequestPermissionRationale(WRITE_EXTERNAL_STORAGE)) {
                            requestPermissions(permissions, Constants.DOWNLOAD_REQUEST_CODE);
                        } else {
                            App.makeToast(getString(R.string.storage_error));
                            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                            startActivity(i);
                        }
                    }
                }
                break;
        }

        // for voice messages addon
        if (requestCode == 111) {
            int permissionAudio = ContextCompat.checkSelfPermission(ChatActivity.this,
                    RECORD_AUDIO);
            int permissionStorage = ContextCompat.checkSelfPermission(ChatActivity.this,
                    WRITE_EXTERNAL_STORAGE);

            setVoiceRecorder();
        }
    }

    public boolean isPermissionsGranted(String[] permissions) {
        for (String permission : permissions) {
            if (ActivityCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    public boolean checkPermissions(String[] permissions) {
        boolean permissionGranted = true;
        for (String permission : permissions) {
            if (ActivityCompat.checkSelfPermission(getApplicationContext(), permission) != PackageManager.PERMISSION_GRANTED) {
                permissionGranted = false;
                break;
            }
        }
        return permissionGranted;
    }

    public String getPartnerId() {
        return partnerId;
    }

    //old version
    // for emojis and gifs in chat addon
  /*  @Override
    public void onDismissed() {
        hideAttachment();

    }*/

    //old version
/*
    @Override
    public void onGifSelected(@NotNull Media media) {
        hideAttachment();

        JSONObject jsonObject = updateDB(Constants.TAG_GIF, "" + media.getImages().getFixedHeightDownsampled().getGifUrl(), "", "", Constants.TAG_SENDING);
        sendFileChat(jsonObject, jsonObject.optString(Constants.TAG_MESSAGE));

    }
*/


    // for smart reply addon
    @Override
    public void onChipClick(@NonNull String chipText) {

        Log.i(TAG, "onChipClick: "+chipText);
//        sendChat(Constants.TAG_TEXT, "", "", "",chipText);
        if (blockStatus!=null &&blockStatus.equals(Constants.TAG_TRUE)){
            App.makeToast(getString(R.string.unblock_description));
        }else {
            sendChat(Constants.TAG_TEXT, "", "", "",chipText);
        }

    }

    private void sendFileChat(JSONObject jsonObject, String file) {
        try {
            String utcTime = jsonObject.getString(Constants.TAG_CHAT_TIME);
            String messageId = jsonObject.getString(Constants.TAG_MSG_ID);
            String msg = "";
            String type = jsonObject.getString(Constants.TAG_MSG_TYPE);
            switch (type) {
                case Constants.TAG_TEXT:
                    msg = edtMessage.getText().toString();
                    break;
                case Constants.TAG_IMAGE:
                    msg = file;
                    break;
                case Constants.TAG_GIF:
                    msg = file;
                    break;
                case Constants.TAG_AUDIO:
                    msg = file;
                    break;
                case Constants.TAG_VIDEO:
                    msg = getString(R.string.video);
                    break;
            }

            JSONObject json = new JSONObject();
            json.put(Constants.TAG_TYPE, Constants.TAG_SEND_CHAT);
            json.put(Constants.TAG_RECEIVER_ID, partnerId);
            json.put(Constants.TAG_USER_ID, GetSet.getUserId());
            json.put(Constants.TAG_USER_NAME, GetSet.getUserName());
            json.put(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
            json.put(Constants.TAG_CHAT_ID, chatId);
            json.put(Constants.TAG_CHAT_TYPE, Constants.TAG_USER_CHAT);
            json.put(Constants.TAG_MSG_ID, messageId);
            json.put(Constants.TAG_MSG_TYPE, type);
            json.put(Constants.TAG_MESSAGE, AppUtils.encryptMessage(msg));
            json.put(Constants.TAG_CHAT_TIME, utcTime);
            Logging.i(TAG, "sendFileChat: " + json);
            AppWebSocket.getInstance(this).send(json.toString());
            dbHelper.updateMessage(messageId, Constants.TAG_PROGRESS, Constants.TAG_COMPLETED);
            recyclerView.smoothScrollToPosition(0);
        } catch (JSONException e) {
            Logging.e(TAG, "sendFileChat: " + e.getMessage());
        }
    }

    @Override
    public void didSearchTerm(@NonNull String s) {

    }

    @Override
    public void onDismissed(@NonNull GPHContentType gphContentType) {
//        hideAttachment();

    }

    @Override
    public void onGifSelected(@NonNull Media media, @Nullable String s, @NonNull GPHContentType gphContentType) {
//        hideAttachment();
        JSONObject jsonObject = updateDB(Constants.TAG_GIF, "" + media.getImages().getFixedHeightDownsampled().getGifUrl(), "", "", Constants.TAG_SENDING);
        sendFileChat(jsonObject, jsonObject.optString(Constants.TAG_MESSAGE));
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) {

    }

    @Override
    public void onAudioUpdate(int currentPosition) {

        if (currentMessageId != null) {
            ChatResponse tempMsgData = dbHelper.getSingleMessage(currentMessageId);
            int tempPosition = -1;

            for (int i=0;i<chatList.size();i++){
                Log.d(TAG, "onAudioComplete: "+chatList.get(i).getChatId());
                Log.d(TAG, "onAudioComplete: "+tempMsgData.getChatId());
                if(chatList.get(i).getMessage()!=null){
                    if(chatList.get(i).getMessage().equalsIgnoreCase(tempMsgData.getMessage())){
                        tempPosition=i;
                    }
                }
            }
            if (tempPosition != -1) {
                RecyclerView.ViewHolder tempViewHolder = recyclerView.findViewHolderForLayoutPosition(tempPosition);
                if (tempViewHolder instanceof ChatAdapter.SentAudioHolder) {
                    ChatAdapter.SentAudioHolder holder = (ChatAdapter.SentAudioHolder) tempViewHolder;
                    holder.uploadProgress.setVisibility(View.GONE);
                    holder.btnUpload.setVisibility(View.GONE);
                    holder.uploadProgress.stopSpinning();
                    holder.btnPlay.setVisibility(View.VISIBLE);
                    holder.songSeekbar.setProgress(currentPosition);
                    holder.txtDuration.setText(milliSecondsToTimer(currentPosition));
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                } else if (tempViewHolder instanceof ChatAdapter.ReceiveAudioHolder) {
                    ChatAdapter.ReceiveAudioHolder holder = (ChatAdapter.ReceiveAudioHolder) tempViewHolder;
                    holder.downloadProgress.setVisibility(View.GONE);
                    holder.btnDownload.setVisibility(View.GONE);
                    holder.downloadProgress.stopSpinning();
                    holder.btnPlay.setVisibility(View.VISIBLE);
                    holder.songSeekbar.setProgress(currentPosition);
                    holder.txtDuration.setText(milliSecondsToTimer(currentPosition));
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(mContext, R.drawable.ic_pause_white));
                }
            }
        }
    }

    @Override
    public void onAudioComplete() {
        state = recyclerView.getLayoutManager().onSaveInstanceState();
        // Main position of RecyclerView when loaded again
        if (state != null) {
            recyclerView.getLayoutManager().onRestoreInstanceState(state);
        }
        Log.d(TAG, "onAudioComplete: "+"state");
        Log.d(TAG, "onAudioComplete: "+(currentMessageId != null));
        Log.d(TAG, "onAudioComplete: "+currentMessageId);

        if (currentMessageId != null) {
            ChatResponse tempMsgData = dbHelper.getSingleMessage(currentMessageId);
            Log.d(TAG, "onAudioComplete: "+new Gson().toJson(tempMsgData));
            int tempPosition = -1;
            Log.d(TAG, "onAudioComplete: "+chatList.contains(tempMsgData));
            Log.d(TAG, "onAudioComplete: "+new Gson().toJson(chatList));
            Log.d(TAG, "onAudioComplete: "+chatList.size());
            for (int i=0;i<chatList.size();i++){
                Log.d(TAG, "onAudioComplete: "+chatList.get(i).getChatId());
                Log.d(TAG, "onAudioComplete: "+tempMsgData.getChatId());
                if(chatList.get(i).getMessage()!=null){
                    if(chatList.get(i).getMessage().equalsIgnoreCase(tempMsgData.getMessage())){
                        tempPosition=i;
                    }
                }

            }
        /*    if (chatList.contains(tempMsgData)) {
                tempPosition = chatList.indexOf(tempMsgData);
            }*/
            Log.d(TAG, "onAudioComplete: "+(tempPosition));
            if (tempPosition != -1) {
                RecyclerView.ViewHolder tempViewHolder = recyclerView.findViewHolderForLayoutPosition(tempPosition);
                Log.d(TAG, "onAudioComplete: "+(tempViewHolder instanceof ChatAdapter.SentAudioHolder));
                if (tempViewHolder instanceof ChatAdapter.SentAudioHolder) {
                    ChatAdapter.SentAudioHolder holder = (ChatAdapter.SentAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(0);
                    File file = storageUtils.getAudioFile(Constants.TAG_AUDIO_SENT, tempMsgData.getMessage());
                    if (file != null) {
                        holder.txtDuration.setVisibility(View.VISIBLE);
                        holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(file)));
                    } else {
                        holder.txtDuration.setVisibility(View.INVISIBLE);
                    }
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_play_white));
                } else if (tempViewHolder instanceof ChatAdapter.ReceiveAudioHolder) {
                    ChatAdapter.ReceiveAudioHolder holder = (ChatAdapter.ReceiveAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(0);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Uri fileUri = storageUtils.getAudioUri(Constants.TAG_AUDIO_RECEIVE, tempMsgData.getMessage());
                        if (fileUri != null) {
                            holder.txtDuration.setVisibility(View.VISIBLE);
                            holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(mContext, fileUri)));
                        } else {
                            holder.txtDuration.setVisibility(View.INVISIBLE);
                        }
                    } else {
                        File file = storageUtils.getAudioFile(Constants.TAG_AUDIO_RECEIVE, tempMsgData.getMessage());
                        if (file != null) {
                            holder.txtDuration.setVisibility(View.VISIBLE);
                            holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(file)));
                        } else {
                            holder.txtDuration.setVisibility(View.INVISIBLE);
                        }
                    }
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_play_white));
                }
            }
        }
    }

    public void stopAudioViewHolder() {
        if (currentMessageId != null) {
            MediaPlayerUtils.releaseMediaPlayer();
            ChatResponse tempMsgData = dbHelper.getSingleMessage(currentMessageId);
            int tempPosition = -1;
            for (int i=0;i<chatList.size();i++){
                Log.d(TAG, "onAudioComplete: "+chatList.get(i).getChatId());
                Log.d(TAG, "onAudioComplete: "+tempMsgData.getChatId());
                if(chatList.get(i).getMessage()!=null){
                    if(chatList.get(i).getMessage().equalsIgnoreCase(tempMsgData.getMessage())){
                        tempPosition=i;
                    }
                }

            }
            if (tempPosition != -1) {
                adapter.notifyItemChanged(tempPosition);
            }


/*
            if (tempPosition != -1) {
                RecyclerView.ViewHolder tempViewHolder = recyclerView.findViewHolderForLayoutPosition(tempPosition);
                if (tempViewHolder instanceof ChatAdapter.SentAudioHolder) {
                    ChatAdapter.SentAudioHolder holder = (ChatAdapter.SentAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(0);
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_play_white));
                    File file = storageUtils.getAudioFile(Constants.TAG_AUDIO_SENT, getFileName(tempMsgData.getMessage()));
                    if (file != null) {
                        holder.txtDuration.setVisibility(View.VISIBLE);
                        holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(file)));
                    } else {
                        holder.txtDuration.setVisibility(View.INVISIBLE);
                    }
                } else if (tempViewHolder instanceof ChatAdapter.ReceiveAudioHolder) {
                    ChatAdapter.ReceiveAudioHolder holder = (ChatAdapter.ReceiveAudioHolder) tempViewHolder;
                    holder.songSeekbar.setProgress(0);
                    holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(getApplicationContext(), R.drawable.ic_play_white));
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Uri fileUri = storageUtils.getAudioUri(Constants.TAG_AUDIO_RECEIVE, getFileName(tempMsgData.getMessage()));
                        if (fileUri != null) {
                            holder.txtDuration.setVisibility(View.VISIBLE);
                            holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(mContext, fileUri)));
                        } else {
                            holder.txtDuration.setVisibility(View.INVISIBLE);
                        }
                    } else {
                        File file = storageUtils.getAudioFile(Constants.TAG_AUDIO_RECEIVE, getFileName(tempMsgData.getMessage()));

                        if (file != null && file.exists()) {
                            Uri fileUri = storageUtils.getUriFromFile(file);
                            if (fileUri != null) {
                                holder.txtDuration.setVisibility(View.VISIBLE);
                                holder.txtDuration.setText(milliSecondsToTimer(storageUtils.getMediaDuration(mContext, fileUri)));
                            } else {
                                holder.txtDuration.setVisibility(View.INVISIBLE);
                            }
                        }
                    }
                }
            }
*/
        }
    }

    public class ChatAdapter extends RecyclerView.Adapter {
        public static final int VIEW_TYPE_SENT_TEXT = 0;
        public static final int VIEW_TYPE_RECEIVE_TEXT = 1;
        public static final int VIEW_TYPE_SENT_IMAGE = 2;
        public static final int VIEW_TYPE_RECEIVE_IMAGE = 3;
        public static final int VIEW_TYPE_SENT_STREAM = 4;
        public static final int VIEW_TYPE_RECEIVE_STREAM = 5;
        public static final int VIEW_TYPE_FOOTER = 7;
        public static final int VIEW_TYPE_CALL = 8;
        public static final int VIEW_TYPE_DATE = 9;

        // for voice messages addon
        public static final int VIEW_TYPE_SENT_AUDIO = 10;
        public static final int VIEW_TYPE_RECEIVE_AUDIO = 11;

        private final Context context;
        private boolean showLoading = false;
        private RecyclerView.ViewHolder viewHolder;
        RequestOptions requestOptions;


        public ChatAdapter(Context context) {
            this.context = context;
            requestOptions = new RequestOptions().error(R.drawable.rounded_square_semi_transparent)
                    .dontAnimate().diskCacheStrategy(DiskCacheStrategy.ALL)
                    .transform(new BlurTransformation(25, 3));
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            if (viewType == VIEW_TYPE_RECEIVE_TEXT) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_text_bubble_receive, parent, false);
                viewHolder = new ReceiveMessageHolder(itemView);
            } else if (viewType == VIEW_TYPE_RECEIVE_IMAGE) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_image_bubble_receive, parent, false);
                viewHolder = new ReceiveImageHolder(itemView);
            } else if (viewType == VIEW_TYPE_RECEIVE_STREAM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_stream_bubble_receive, parent, false);
                viewHolder = new ReceiveStreamHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_TEXT) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_text_bubble_sent, parent, false);
                viewHolder = new SentMessageHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_IMAGE) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_image_bubble_sent, parent, false);
                viewHolder = new SentImageHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_STREAM) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_stream_bubble_sent, parent, false);
                viewHolder = new SentStreamHolder(itemView);
            } else if (viewType == VIEW_TYPE_DATE) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_date_layout, parent, false);
                viewHolder = new DateHolder(itemView);
            } else if (viewType == VIEW_TYPE_CALL) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_call_layout, parent, false);
                viewHolder = new CallHolder(itemView);
            }
            // for voice messages addon
            else if (viewType == VIEW_TYPE_RECEIVE_AUDIO) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_voice_receive, parent, false);
                viewHolder = new ReceiveAudioHolder(itemView);
            } else if (viewType == VIEW_TYPE_SENT_AUDIO) {
                View itemView = LayoutInflater.from(context)
                        .inflate(R.layout.chat_voice_sent, parent, false);
                viewHolder = new SentAudioHolder(itemView);
            } else if (viewType == VIEW_TYPE_FOOTER) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false);
                viewHolder = new FooterViewHolder(v);
            }

            return viewHolder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
            if (holder instanceof ReceiveMessageHolder) {
                ChatResponse chat = chatList.get(position);
                ((ReceiveMessageHolder) holder).bind(chat);
            } else if (holder instanceof ReceiveImageHolder) {
                ChatResponse chat = chatList.get(position);
                ((ReceiveImageHolder) holder).bind(chat);
                //     Log.d(TAG, "onBindViewHolder: "+chat.getMessage().toString());
            } else if (holder instanceof ReceiveStreamHolder) {
                ChatResponse chat = chatList.get(position);
                ((ReceiveStreamHolder) holder).bind(chat);
            } else if (holder instanceof SentMessageHolder) {
                ChatResponse chat = chatList.get(position);
                ((SentMessageHolder) holder).bind(chat);
            } else if (holder instanceof SentImageHolder) {
                ((SentImageHolder) holder).bind(chatList.get(position));
            } else if (holder instanceof SentStreamHolder) {
                ((SentStreamHolder) holder).bind(chatList.get(position));
            } else if (holder instanceof DateHolder) {
                ChatResponse chat = chatList.get(position);
                ((DateHolder) holder).bind(chat);
            } else if (holder instanceof CallHolder) {
                ChatResponse chat = chatList.get(position);
                ((CallHolder) holder).bind(chat);
            }
            // for voice messages addon
            else if (holder instanceof SentAudioHolder) {
                ((SentAudioHolder) holder).bind(chatList.get(position), position);
            } else if (holder instanceof ReceiveAudioHolder) {
                ((ReceiveAudioHolder) holder).bind(chatList.get(position), (ReceiveAudioHolder) holder, position);
            } else if (holder instanceof ChatFragment.ChatAdapter.FooterViewHolder) {
                ChatFragment.ChatAdapter.FooterViewHolder footerHolder = (ChatFragment.ChatAdapter.FooterViewHolder) holder;
                footerHolder.progressBar.setIndeterminate(true);
                footerHolder.progressBar.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public int getItemViewType(int position) {
            ChatResponse chat = chatList.get(position);
            if (showLoading && isPositionFooter(position))
                return VIEW_TYPE_FOOTER;
            else if (chat.getMessageType().equals(Constants.TAG_DATE)) {
                return VIEW_TYPE_DATE;
            } else if (chat.getMessageType().equals(Constants.TAG_MISSED)) {
                return VIEW_TYPE_CALL;
            } else if (chat.getChatType().equals(Constants.TAG_ADMIN) || chat.getMessageEnd().equals(Constants.TAG_RECEIVED)) {
                switch (chat.getMessageType()) {
                    case Constants.TAG_TEXT:
                        return VIEW_TYPE_RECEIVE_TEXT;
                    case Constants.TAG_IMAGE:
                    case Constants.TAG_GIF:
                        return VIEW_TYPE_RECEIVE_IMAGE;
                    case Constants.TAG_LIVE:
                    case Constants.TAG_RECORDED:
                        return VIEW_TYPE_RECEIVE_STREAM;

                    case Constants.TAG_AUDIO:
                        return VIEW_TYPE_RECEIVE_AUDIO;

                    default:
                        return VIEW_TYPE_RECEIVE_TEXT;
                }
            } else {
                switch (chat.getMessageType()) {
                    case Constants.TAG_TEXT:
                        return VIEW_TYPE_SENT_TEXT;
                    case Constants.TAG_IMAGE:
                    case Constants.TAG_GIF:
                        return VIEW_TYPE_SENT_IMAGE;
                    case Constants.TAG_LIVE:
                    case Constants.TAG_RECORDED:
                        return VIEW_TYPE_SENT_STREAM;

                    case Constants.TAG_AUDIO:
                        return VIEW_TYPE_SENT_AUDIO;

                    default:
                        return VIEW_TYPE_SENT_TEXT;
                }
            }
        }

        @Override
        public int getItemCount() {
            int itemCount = chatList.size();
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

        private boolean isGiftChat(ChatResponse chat) {
            if (chat == null || chat.getMessage() == null) {
                return chat != null && Constants.TAG_GIFT.equals(chat.getMessageType());
            }
            if (Constants.TAG_GIFT.equals(chat.getMessageType())) {
                return true;
            }
            String message = chat.getMessage().toLowerCase(java.util.Locale.US);
            return message.contains("gift sent") || message.startsWith("gift:");
        }

        private void bindGiftBubble(ChatResponse chat, LinearLayout giftLay, TextView titleView,
                                    TextView subtitleView, TextView messageView) {
            if (giftLay == null) {
                return;
            }
            if (isGiftChat(chat)) {
                giftLay.setVisibility(View.VISIBLE);
                messageView.setVisibility(View.GONE);
                String raw = chat.getMessage() == null ? "" : chat.getMessage().trim();
                if (raw.toLowerCase(java.util.Locale.US).startsWith("gift sent")) {
                    titleView.setText(raw.split("\\n")[0]);
                } else if (!raw.isEmpty()) {
                    titleView.setText(context.getString(R.string.gift_sent_label, raw));
                } else {
                    titleView.setText(context.getString(R.string.gift_sent_label, ""));
                }
                subtitleView.setText(R.string.redeemable_in_app);
            } else {
                giftLay.setVisibility(View.GONE);
                messageView.setVisibility(View.VISIBLE);
            }
        }

        public void setData(List<ChatResponse> newData) {
            chatList = newData;
            adapter.notifyDataSetChanged();
        }

        /*public void setData(List<ChatResponse> newData) {
            if (chatList == null) {
                chatList = newData;
                notifyItemRangeInserted(0, newData.size());
            } else {
                DiffUtil.DiffResult result = DiffUtil.calculateDiff(new DiffUtil.Callback() {
                    @Override
                    public int getOldListSize() {
                        return chatList.size();
                    }

                    @Override
                    public int getNewListSize() {
                        return newData.size();
                    }

                    @Override
                    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
                        if ((chatList.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                                newData.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                            return true;
                        } else
                            return (chatList.get(oldItemPosition).getMessageId() != null && newData.get(newItemPosition).getMessageId() != null) &&
                                    (chatList.get(oldItemPosition).getMessageId().equals(newData.get(newItemPosition).getMessageId()));
                    }

                    @Override
                    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
                        if ((chatList.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                                newData.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                            return true;
                        } else {
                            return Objects.equals(chatList.get(oldItemPosition).getDeliveryStatus(), newData.get(newItemPosition).getDeliveryStatus());
                        }
                    }
                });
                chatList.clear();
                chatList.addAll(newData);
                result.dispatchUpdatesTo(adapter);
            }
        }*/

        public class DateHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtMsgTime)
            TextView txtMsgTime;

            public DateHolder(View itemView) {
                super(itemView);
                ButterKnife.bind(this, itemView);
            }

            public void bind(ChatResponse chat) {
                txtMsgTime.setText(chat.getChatTime());
            }
        }

        public class CallHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtMsg)
            TextView txtMsg;

            public CallHolder(View itemView) {
                super(itemView);
                ButterKnife.bind(this, itemView);
            }

            public void bind(ChatResponse chat) {
                txtMsg.setText(context.getString(R.string.missed_call_at) + " " +
                        AppUtils.getChatTime(context, chat.getChatTime()));
            }
        }

        public class SentMessageHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.txtChatTime)
            TextView txtChatTime;
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.giftLay)
            LinearLayout giftLay;
            @BindView(R.id.giftIcon)
            ImageView giftIcon;
            @BindView(R.id.txtGiftTitle)
            TextView txtGiftTitle;
            @BindView(R.id.txtGiftSubtitle)
            TextView txtGiftSubtitle;
            int start = 0;

            public SentMessageHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(ChatResponse chat) {
                Spanned spannedText;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    spannedText = Html.fromHtml(chat.getMessage(), Html.FROM_HTML_MODE_LEGACY);
                } else {
                    spannedText = Html.fromHtml(chat.getMessage());
                }
                txtMessage.setText(spannedText);
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());

                txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
                userImage.setVisibility(View.GONE);
                bindGiftBubble(chat, giftLay, txtGiftTitle, txtGiftSubtitle, txtMessage);
            }

            private ChatResponse getLastSentMessage(String s) {
                for (ChatResponse chatResponse : chatList) {
                    if (chatResponse.getMessageEnd().equals(Constants.TAG_SEND)) {
                        return chatResponse;
                    }
                }
                return null;
            }
        }

        public class SentImageHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.chatImage)
            RoundedImageView chatImage;
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.btnUpload)
            ImageView btnUpload;
            @BindView(R.id.uploadProgress)
            ProgressWheel uploadProgress;
            @BindView(R.id.uploadLay)
            RelativeLayout uploadLay;
            @BindView(R.id.txtChatTime)
            TextView txtChatTime;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            // for emojis and gifs in chat addon
            @BindView(R.id.gifImage)
            ImageView gifImage;


            public SentImageHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(ChatResponse chat) {
                txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));

                if (chat.getMessageType().equals(Constants.TAG_IMAGE)) {
                    gifImage.setVisibility(View.GONE);
                    chatImage.setVisibility(View.VISIBLE);
                    if (storageUtils.checkIfImageExists(Constants.TAG_SENT, chat.getMessage())) {
                        uploadLay.setVisibility(View.GONE);
                        uploadProgress.stopSpinning();
                        Glide.with(context)
                                //.load(storageUtils.getImageUri(Constants.TAG_SENT, chat.getMessage()))
                                .load(storageUtils.getImage(Constants.TAG_SENT, chat.getMessage()))
                                .into(chatImage);
                        if (chat.getProgress().equals(Constants.TAG_COMPLETED)) {
                            uploadProgress.stopSpinning();
                            uploadLay.setVisibility(View.GONE);
                        } else {
                            btnUpload.setVisibility(View.VISIBLE);
                            uploadProgress.setVisibility(View.VISIBLE);
                        }
                    } else {
                        uploadLay.setVisibility(View.GONE);
                    }

                    Log.i(TAG, "bindchatimg: " + chat.getMessage());
                    userImage.setVisibility(View.GONE);
                    ChatResponse chatResponse = dbHelper.getLastReadMessage(chatId);
                    if (chatResponse.getMessageId() != null && chatResponse.getMessageId().equals(chat.getMessageId())) {
                        if (chat.getDeliveryStatus().equals(Constants.TAG_READ)) {
                            userImage.setVisibility(View.GONE);
                            Glide.with(context)
                                    .load(Constants.IMAGE_URL + partnerImage)
                                    .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                                    .into(userImage);
                        }
                    }

                    btnUpload.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                            if(isRecording)
                                return;
                            if (NetworkReceiver.isConnected()) {
                                if (storageUtils.checkIfImageExists(Constants.TAG_SENT, chat.getMessage())) {
                                    File uploadedFile = storageUtils.getImage(Constants.TAG_SENT, chat.getMessage());
                                    String sentPath = uploadedFile.getAbsolutePath();
                                    BufferedInputStream buf;
                                    try {
                                        int size = (int) uploadedFile.length();
                                        byte[] bytes = new byte[size];
                                        buf = new BufferedInputStream(new FileInputStream(uploadedFile));
                                        buf.read(bytes, 0, bytes.length);
                                        buf.close();
                                        uploadProgress.spin();
                                        uploadChatImage(bytes, sentPath, "", new JSONObject());
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }
                            } else {
                                App.makeToast(getString(R.string.no_internet_connection));
                            }
                        }
                    });
                    chatImage.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if(isRecording)
                                return;
                            if (storageUtils.checkIfImageExists(Constants.TAG_SENT, chat.getMessage())) {
                                Intent imageIntent = new Intent(getApplicationContext(), ImageViewActivity.class);
                                imageIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                imageIntent.putExtra(Constants.TAG_USER_IMAGE, chat.getMessage());
                                Log.d(TAG, "onClick: " + chat.getMessage());
                                imageIntent.putExtra(Constants.TAG_FROM, Constants.TAG_SENT);
                                startActivity(imageIntent);
                            }
                        }
                    });

                } else {
                    btnUpload.setVisibility(View.GONE);
                    txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
                    gifImage.setVisibility(View.VISIBLE);
                    chatImage.setVisibility(View.GONE);
                    Glide
                            .with(context)
                            .asGif()
                            .load(chat.getMessage())
                            .into(gifImage);

                    userImage.setVisibility(View.GONE);
                    ChatResponse chatResponse = dbHelper.getLastReadMessage(chatId);
                    if (chatResponse.getMessageId() != null && chatResponse.getMessageId().equals(chat.getMessageId())) {
                        if (chat.getDeliveryStatus().equals(Constants.TAG_READ)) {
                            userImage.setVisibility(View.GONE);
                            Glide.with(context)
                                    .load(Constants.IMAGE_URL + partnerImage)
                                    .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                                    .into(userImage);
                        }
                    }


                    gifImage.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                          /*  Intent imageIntent = new Intent(getApplicationContext(), ImageViewActivity.class);
                            imageIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            imageIntent.putExtra(Constants.TAG_USER_IMAGE, chat.getMessage());
                            imageIntent.putExtra(Constants.TAG_FROM, Constants.TAG_GIF);
                            startActivity(imageIntent);*/
                        }
                    });
                }

            }
        }

        public class SentStreamHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.txtChatTime)
            TextView txtChatTime;

            public SentStreamHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(ChatResponse chat) {
                txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
                userImage.setVisibility(View.GONE);
                String[] link = chat.getMessage().split(Constants.TAG_HTTP);
                String message = null;
                if (link.length > 1) {
                    message = Constants.TAG_HTTP + link[1];

                    SpannableStringBuilder str = new SpannableStringBuilder(link[0] + message);
                    int startIndex = link[0].length();
                    int endIndex;
                    if (message.charAt(message.length() - 1) == '\"') {
                        endIndex = link[0].length() + message.length() - 1;
                    } else {
                        endIndex = link[0].length() + message.length();
                    }
//                    str.setSpan(new UnderlineSpan(), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    String finalMessage = message.trim();
                    ClickableSpan clickableSpan = new ClickableSpan() {
                        @Override
                        public void onClick(@NonNull View view) {
                            if (NetworkReceiver.isConnected()) {
                                showLoadingDialog();
                                Log.i(TAG, "onClick: " + finalMessage);
                                FirebaseDynamicLinks.getInstance()
                                        .getDynamicLink(Uri.parse(finalMessage))
                                        .addOnSuccessListener(new OnSuccessListener<PendingDynamicLinkData>() {
                                            @Override
                                            public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                                                Uri deepLink = null;
                                                if (pendingDynamicLinkData != null) {
                                                    deepLink = pendingDynamicLinkData.getLink();
                                                    if (deepLink.getQueryParameter("stream_name") != null) {
                                                        String streamName = deepLink.getQueryParameter("stream_name");
                                                        getStreamDetails(streamName);
                                                    }
                                                }
                                                Log.i(TAG, "onSuccess: " + deepLink);
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Logging.e(TAG, "onSuccess: " + e.getMessage());
                                            }
                                        });
                            }
                        }
                    };
                    str.setSpan(clickableSpan, startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    txtMessage.setText(str);
                } else {
                    message = link[0];
                    txtMessage.setText(message);
                }
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());
//                txtMessage.setText(chat.getMessage());
                ChatResponse chatResponse = dbHelper.getLastReadMessage(chatId);
                if (chatResponse.getMessageId() != null && chatResponse.getMessageId().equals(chat.getMessageId())) {
                    if (chat.getDeliveryStatus().equals(Constants.TAG_READ)) {
                        userImage.setVisibility(View.GONE);
                        Glide.with(context)
                                .load(Constants.IMAGE_URL + partnerImage)
                                .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                                .into(userImage);
                    }
                }
            }
        }

        public class ReceiveMessageHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.txtMessage)
            TextView txtMessage;
            @BindView(R.id.txtChatTime)
            TextView txtChatTime;

            // for chat translation addon
            @BindView(R.id.translatebtn)
            TextView translatebtn;
            @BindView(R.id.giftLay)
            LinearLayout giftLay;
            @BindView(R.id.giftIcon)
            ImageView giftIcon;
            @BindView(R.id.txtGiftTitle)
            TextView txtGiftTitle;
            @BindView(R.id.txtGiftSubtitle)
            TextView txtGiftSubtitle;

            public ReceiveMessageHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(ChatResponse chat) {
                txtMessage.setText(chat.getMessage());
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());
                txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
                userImage.setVisibility(View.GONE);
                bindGiftBubble(chat, giftLay, txtGiftTitle, txtGiftSubtitle, txtMessage);
                if (isAdminChat) {
                    translatebtn.setVisibility(View.GONE);
                } else {
                    if (SharedPref.getString(SharedPref.CHAT_LANGUAGE, SharedPref.DEFAULT_CHAT_LANGUAGE).equals("")) {
                        translatebtn.setVisibility(View.GONE);
                    } else {
                        translatebtn.setVisibility(View.GONE);
                    }
                }

                // for chat translation addon
                translatebtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        String translatedMsg = null;
                        new TranslateLanguageTasks(ChatActivity.this,chat.getMessage(),true){

                            @Override
                            protected void onPostExecute(String translatedMsg) {
                                chat.setMessage(translatedMsg);
                                notifyItemChanged(getAbsoluteAdapterPosition());

                            }
                        }.execute();
                    }
                });
            }
        }

        // for voice messages addon
        public class SentAudioHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.btnUpload)
            ImageView btnUpload;
            @BindView(R.id.song_seekbar)
            SeekBar songSeekbar;
            @BindView(R.id.txtFileName)
            TextView txtFileName;
            @BindView(R.id.txtDuration)
            TextView txtDuration;
            @BindView(R.id.uploadProgress)
            ProgressWheel uploadProgress;
            @BindView(R.id.btnPlay)
            ImageView btnPlay;
            @BindView(R.id.contentLay)
            RelativeLayout contentLay;
            @BindView(R.id.uploadLay)
            FrameLayout uploadLay;
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;
            @BindView(R.id.txtChatTime)
            TextView txtChatTime;

            public SentAudioHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(ChatResponse chat, int position) {

                txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
                if (currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                    if (MediaPlayerUtils.isPlaying()) {
                        btnPlay.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_pause_white));
                        songSeekbar.setMax(MediaPlayerUtils.getTotalDuration());
                        songSeekbar.setProgress(MediaPlayerUtils.getCurrentDuration());
                    } else {
                        btnPlay.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_play_white));
                        File file = storageUtils.getAudioFile(Constants.TAG_AUDIO_SENT, getFileName(chat.getMessage()));
                        if (file != null && file.exists()) {
                            setAudio(chat, file);
                        } else {
                            setError();
                        }
                    }
                } else {
                    btnPlay.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_play_white));
                    File file = storageUtils.getAudioFile(Constants.TAG_AUDIO_SENT, getFileName(chat.getMessage()));
                    if (file != null && file.exists()) {
                        setAudio(chat, file);
                    } else {
                        setError();
                    }
                }
                btnPlay.setVisibility(View.VISIBLE);
                if (storageUtils.checkIfAudioExists(Constants.TAG_AUDIO_SENT, chat.getMessage())) {
                    uploadLay.setVisibility(View.GONE);
                    uploadProgress.stopSpinning();
                    if (chat.getProgress().equals(Constants.TAG_COMPLETED)) {
                        uploadProgress.stopSpinning();
                        uploadLay.setVisibility(View.GONE);
                    } else {
                        uploadLay.setVisibility(View.VISIBLE);
                        btnUpload.setVisibility(View.GONE);
                        uploadProgress.setVisibility(View.VISIBLE);
                        uploadProgress.spin();
                    }
                } else {
                    uploadLay.setVisibility(View.VISIBLE);
                    txtDuration.setVisibility(View.VISIBLE);
                }

                userImage.setVisibility(View.GONE);
                ChatResponse chatResponse = dbHelper.getLastReadMessage(chatId);
                if (chatResponse.getMessageId() != null && chatResponse.getMessageId().equals(chat.getMessageId())) {
                    if (chat.getDeliveryStatus().equals(Constants.TAG_READ)) {
                        userImage.setVisibility(View.GONE);
                        Glide.with(context)
                                .load(Constants.IMAGE_URL + partnerImage)
                                .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                                .into(userImage);
                    }
                }

                btnUpload.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (NetworkReceiver.isConnected()) {
                            File audioFile = storageUtils.getAudioFile(Constants.TAG_AUDIO_SENT, chat.getMessage());
                            if (audioFile != null && audioFile.exists()) {
                                uploadLay.setVisibility(View.VISIBLE);
                                uploadProgress.setVisibility(View.VISIBLE);
                                btnPlay.setVisibility(View.GONE);
                                uploadProgress.spin();
                                uploadAudio(storageUtils.getFileBytes(audioFile.getAbsolutePath()), getFileName(audioFile.getAbsolutePath()), new JSONObject());
                            } else {
                                App.makeToast(getString(R.string.file_not_found));
                            }
                        } else {
                            App.makeToast(getString(R.string.no_internet_connection));
                        }
                    }
                });

                btnPlay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if(isRecording)
                            return;

                        File audioFile = storageUtils.getAudioFile(Constants.TAG_AUDIO_SENT, chat.getMessage());
                        if (audioFile != null && audioFile.exists()) {
                            txtDuration.setVisibility(View.VISIBLE);
                            txtDuration.setVisibility(View.VISIBLE);
                            if (currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                                if (MediaPlayerUtils.isPlaying()) {
                                    btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_play_white));
                                    MediaPlayerUtils.pauseMediaPlayer();
                                } else {
                                    songSeekbar.setMax(storageUtils.getMediaDuration(audioFile));
                                    btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                                    Uri voiceURI = storageUtils.getUriFromFile(audioFile);
                                    startPlayer(voiceURI, songSeekbar.getProgress(), context);
                                }

                            } else {
                                if (currentMessageId != null) {
                                    stopAudioViewHolder();
                                }
                                currentMessageId = chat.getMessageId();
                                songSeekbar.setMax(storageUtils.getMediaDuration(audioFile));
                                btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                                Uri voiceURI = storageUtils.getUriFromFile(audioFile);
                                startPlayer(voiceURI, songSeekbar.getProgress(), context);
                            }
                        } else {
                            App.makeToast(getString(R.string.file_not_found));
                        }

                    }
                });
            }

            private void setAudio(ChatResponse chat, File file) {

                if (chat.getProgress().equals(Constants.TAG_COMPLETED)) {
                    uploadLay.setVisibility(View.GONE);
                    uploadProgress.stopSpinning();
                    btnPlay.setVisibility(View.VISIBLE);
                } else {
                    btnPlay.setVisibility(View.GONE);
                    uploadLay.setVisibility(View.VISIBLE);
                    btnUpload.setVisibility(View.VISIBLE);
                    uploadProgress.setVisibility(View.VISIBLE);
                }

                long totalDuration = storageUtils.getMediaDuration(file);
                txtDuration.setVisibility(View.VISIBLE);
                songSeekbar.setEnabled(true);
                txtDuration.setText(milliSecondsToTimer(totalDuration));
                Log.d(TAG, "setAudio: " + totalDuration);
                songSeekbar.setMax((int) totalDuration);
                songSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (fromUser && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                            btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_play_white));
                            MediaPlayerUtils.applySeekBarValue(progress);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        if (MediaPlayerUtils.isPlaying() && currentMessageId != null && currentMessageId.equals(chat.getMessageId())) {
                            btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                        }
                    }
                });
            }

            private void setError() {
                songSeekbar.setEnabled(false);
                songSeekbar.setMax(0);
                txtDuration.setVisibility(View.GONE);
            }
        }


        // for voice messages addon
        public class ReceiveAudioHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.btnDownload)
            ImageView btnDownload;
            @BindView(R.id.song_seekbar)
            SeekBar songSeekbar;
            @BindView(R.id.txtFileName)
            TextView txtFileName;
            @BindView(R.id.txtDuration)
            TextView txtDuration;
            @BindView(R.id.downloadProgress)
            ProgressWheel downloadProgress;
            @BindView(R.id.btnPlay)
            ImageView btnPlay;
            @BindView(R.id.contentLay)
            RelativeLayout contentLay;
            @BindView(R.id.downloadLay)
            FrameLayout downloadLay;
            @BindView(R.id.txtChatTime)
            TextView txtChatTime;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            public ReceiveAudioHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(final ChatResponse message, ReceiveAudioHolder holder, int position) {

                Glide.with(context)
                        .load(Constants.IMAGE_URL + partnerImage)
                        .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                        .into(userImage);
                userImage.setVisibility(View.GONE);
                txtChatTime.setText(AppUtils.getChatTime(context, message.getChatTime()));

                if (currentMessageId != null && currentMessageId.equals(message.getMessageId())) {
                    if (MediaPlayerUtils.isPlaying()) {
                        btnPlay.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_pause_white));
                        songSeekbar.setMax(MediaPlayerUtils.getTotalDuration());
                        songSeekbar.setProgress(MediaPlayerUtils.getCurrentDuration());
                    } else {
                        setError(holder, position);
                        btnPlay.setImageDrawable(context.getResources().getDrawable(R.drawable.ic_play_white));
                        Uri voiceURI = null;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            voiceURI = storageUtils.getAudioUri(Constants.TAG_AUDIO_RECEIVE, getFileName(message.getMessage()));
                        } else {
                            File file = storageUtils.getFile(Constants.TAG_AUDIO_RECEIVE, getFileName(message.getMessage()));
                            if (file != null && file.exists()) {
                                voiceURI = storageUtils.getUriFromFile(file);
                            }
                        }
                        if (voiceURI != null) {
                            setAudioUri(message, voiceURI, null, holder);
                        }
                    }
                } else {
                    btnPlay.setImageResource(R.drawable.ic_play_white);
                    Uri voiceURI = null;

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        voiceURI = storageUtils.getAudioUri(Constants.TAG_AUDIO_RECEIVE, getFileName(message.getMessage()));
                    } else {
                        File file = storageUtils.getFile(Constants.TAG_AUDIO_RECEIVE, getFileName(message.getMessage()));
                        if (file != null && file.exists()) {
                            voiceURI = storageUtils.getUriFromFile(file);
                        }
                    }
                    if (voiceURI != null) {
                        setAudioUri(message, voiceURI, null, holder);
                    } else {
                        Log.e(TAG, "bind: setError: " + position);
                        setError(holder, position);
                    }
                }

                btnDownload.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ActivityCompat.checkSelfPermission(getApplicationContext(),
                                READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(ChatActivity.this, new String[]{READ_EXTERNAL_STORAGE},
                                    Constants.DOWNLOAD_REQUEST_CODE);
                        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && ActivityCompat.checkSelfPermission(getApplicationContext(),
                                WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(ChatActivity.this, new String[]{WRITE_EXTERNAL_STORAGE},
                                    Constants.DOWNLOAD_REQUEST_CODE);
                        } else {
                            if (NetworkReceiver.isConnected()) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    App.preventMultipleClick(btnDownload);
                                    DownloadFiles downloadFiles = new DownloadFiles(ChatActivity.this) {
                                        @Override
                                        protected void onPostExecute(String downPath) {
                                            if (TextUtils.isEmpty(downPath)) {
                                                Toast.makeText(mContext, getString(R.string.something_went_wrong), Toast.LENGTH_SHORT).show();
                                            } else {
                                                notifyItemChanged(position);
                                            }
                                        }
                                    };
                                    downloadFiles.execute(Constants.CHAT_IMAGE_URL + message.getMessage(), Constants.TAG_AUDIO_RECEIVE);
                                    downloadProgress.setVisibility(View.VISIBLE);
                                    downloadProgress.spin();
                                    btnDownload.setVisibility(View.GONE);
                                } else {
                                    App.preventMultipleClick(btnDownload);
                                    DownloadAudio downloadImage = new DownloadAudio(message.getMessage(), new DownloadListener() {

                                        @Override
                                        public void onDownloading() {

                                        }

                                        @Override
                                        public void onDownloaded(Bitmap bitmap) {

                                        }

                                        @Override
                                        public void onAudioDownloaded(String filePath, Uri fileUri) {
                                            Uri voiceURI = null;
                                            File voiceFile = null;
                                            voiceFile = new File(filePath);
                                            voiceURI = storageUtils.getUriFromFile(voiceFile);
                                            setAudioUri(message, null, voiceFile, holder);
                                        }
                                    });
                                    downloadImage.execute();
                                    btnDownload.setVisibility(View.GONE);
                                    btnPlay.setVisibility(View.GONE);
                                    downloadLay.setVisibility(View.VISIBLE);
                                    downloadProgress.setVisibility(View.VISIBLE);
                                    downloadProgress.spin();
                                }
                            } else {
                                App.makeToast(getString(R.string.no_internet_connection));
                            }
                        }
                    }
                });

                btnPlay.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {

                        if(isRecording)
                            return;

                        try {
                            Uri voiceURI = null;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                voiceURI = storageUtils.getAudioUri(Constants.TAG_AUDIO_RECEIVE, getFileName(message.getMessage()));
                            } else {
                                File file = storageUtils.getFile(Constants.TAG_AUDIO_RECEIVE, getFileName(message.getMessage()));
                                voiceURI = storageUtils.getUriFromFile(file);
                            }
                            if (voiceURI != null) {
                                songSeekbar.setEnabled(true);
                                btnDownload.setVisibility(View.GONE);
                                downloadProgress.setVisibility(View.GONE);
                                downloadProgress.stopSpinning();
                                txtDuration.setVisibility(View.VISIBLE);
                                if (currentMessageId != null && currentMessageId.equals(message.getMessageId())) {
                                    if (MediaPlayerUtils.isPlaying()) {
                                        btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_play_white));
                                        MediaPlayerUtils.pauseMediaPlayer();
                                    } else {
                                        songSeekbar.setMax(storageUtils.getMediaDuration(context, voiceURI));
                                        btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                                        startPlayer(voiceURI, songSeekbar.getProgress(), context);
                                    }
                                } else {
                                    stopAudioViewHolder();
                                    currentMessageId = message.getMessageId();
                                    int duration = storageUtils.getMediaDuration(context, voiceURI);
                                    songSeekbar.setMax(duration);
                                    btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                                    startPlayer(voiceURI, songSeekbar.getProgress(), context);
                                }
                            } else {
                                App.makeToast(getString(R.string.file_not_found));
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }

            private void setAudioUri(ChatResponse message, Uri voiceURI, File voiceFile, ReceiveAudioHolder holder) {
                Log.d(TAG, "setAudioUri: " + (voiceURI != null) + ", " + (voiceFile != null));
                holder.downloadProgress.setVisibility(View.GONE);
                holder.downloadProgress.stopSpinning();
                holder.btnDownload.setVisibility(View.GONE);
                holder.txtDuration.setVisibility(View.VISIBLE);
                holder.btnPlay.setVisibility(View.VISIBLE);
                holder.btnPlay.setEnabled(true);
                holder.songSeekbar.setEnabled(true);
                long totalDuration = 0;
                if (voiceURI != null) {
                    totalDuration = storageUtils.getMediaDuration(context, voiceURI);
                } else {
                    totalDuration = storageUtils.getMediaDuration(voiceFile);
                }

                holder.txtDuration.setText(milliSecondsToTimer(totalDuration));
                holder.songSeekbar.setMax((int) totalDuration);
                holder.songSeekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (fromUser && currentMessageId != null && currentMessageId.equals(message.getMessageId())) {
                            holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_play_white));
                            MediaPlayerUtils.applySeekBarValue(progress);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {

                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                        if (MediaPlayerUtils.isPlaying() && currentMessageId != null && currentMessageId.equals(message.getMessageId())) {
                            holder.btnPlay.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_pause_white));
                        }
                    }
                });
            }

            public void setError(ReceiveAudioHolder holder, int position) {
                btnDownload.setVisibility(View.VISIBLE);
                downloadProgress.setVisibility(View.VISIBLE);
                downloadProgress.stopSpinning();
                txtDuration.setVisibility(View.INVISIBLE);
                btnPlay.setVisibility(View.GONE);
                songSeekbar.setEnabled(false);
            }
        }

        @SuppressLint("StaticFieldLeak")
        private class DownloadAudio extends AsyncTask<String, Integer, String> {
            String filePath, fileurl;
            String fileName;
            Uri fileUri = null;
            int fileLength;
            DownloadListener downloadListener;

            public DownloadAudio(String fileurl, DownloadListener downloadListener) {
                this.fileurl = fileurl;
                this.downloadListener = downloadListener;
            }

            protected String doInBackground(String... urls) {
                String imageURL = Constants.CHAT_IMAGE_URL + fileurl;
                Log.i(TAG, "doInBackground: " + imageURL);
                fileName = getFileName(imageURL);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    if (!fileName.endsWith(".mp3")) {
                        fileName = fileName + ".mp3";
                    }
                    filePath = new File(storageUtils.getCacheDir(context), fileName).getAbsolutePath();
                } else {
                    filePath = storageUtils.getFile(Constants.TAG_AUDIO_RECEIVE, fileName).getAbsolutePath();
                }
                try {
                    BufferedInputStream in = new BufferedInputStream(new URL(imageURL).openStream());
                    FileOutputStream fileOutputStream = new FileOutputStream(filePath);
                    byte dataBuffer[] = new byte[1024];
                    int bytesRead;
                    while ((bytesRead = in.read(dataBuffer, 0, 1024)) != -1) {
                        fileOutputStream.write(dataBuffer, 0, bytesRead);
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        fileUri = storageUtils.saveFileInStorageV10(new File(filePath), fileName, Constants.TAG_AUDIO_RECEIVE, Constants.TAG_AUDIO);
                    }
                } catch (Exception e) {
                    Log.e("Error Message", e.getMessage());
                    e.printStackTrace();
                }
                return filePath;
            }

            @Override
            protected void onProgressUpdate(Integer... values) {
                super.onProgressUpdate(values);
                Log.e(TAG, "onProgressUpdate: " + values[0]);
            }

            protected void onPostExecute(String result) {
                super.onPostExecute(result);
                downloadListener.onAudioDownloaded(result, fileUri);
            }
        }

        private void startPlayer(Uri voiceURI, int progress, Context context) {
            Log.d(TAG, "startPlayer: "+"test");
            try {
                MediaPlayerUtils.startAndPlayMediaPlayer(context, voiceURI, ChatActivity.this, progress);
            } catch (IOException e) {
                Log.e(TAG, "startPlayer: " + e.getMessage());
                e.printStackTrace();
            }
        }

        public class ReceiveImageHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.chatImage)
            RoundedImageView chatImage;
            @BindView(R.id.btnDownload)
            ImageView btnDownload;
            @BindView(R.id.downloadProgress)
            ProgressWheel downloadProgress;
            @BindView(R.id.downloadLay)
            FrameLayout downloadLay;
            @BindView(R.id.txtChatTime)
            TextView txtChatTime;

            // for emojis and gifs in chat addon
            @BindView(R.id.gifImage)
            ImageView gifImage;

            public ReceiveImageHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(ChatResponse chat) {
                if (isAdminChat) {
                    userImage.setVisibility(View.GONE);
                } else {
                    Log.d(TAG, "bind: "+Constants.IMAGE_URL + partnerImage);
                    Glide.with(context)
                            .load(Constants.IMAGE_URL + partnerImage)
                            .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                            .into(userImage);
                    userImage.setVisibility(View.GONE);
                }

                chatImage.setVisibility(View.VISIBLE);
                downloadLay.setVisibility(View.VISIBLE);
                downloadProgress.setVisibility(View.VISIBLE);
                btnDownload.setVisibility(View.VISIBLE);


                Log.i(TAG, "chatbind: " + chat.getMessageType().equals(Constants.TAG_IMAGE));
                if (chat.getMessageType().equals(Constants.TAG_IMAGE)) {
                    gifImage.setVisibility(View.GONE);
                    chatImage.setVisibility(View.VISIBLE);
                    Log.i(TAG, "chatreceivebind: " + storageUtils.checkIfImageExists(Constants.TAG_RECEIVED, chat.getMessage() + Constants.IMAGE_EXTENSION));
                    txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
                    if (storageUtils.checkIfImageExists(Constants.TAG_RECEIVED, chat.getMessage() + Constants.IMAGE_EXTENSION)) {
                        //  Uri file = storageUtils.getImageUri(Constants.TAG_RECEIVED, chat.getMessage() + Constants.IMAGE_EXTENSION);

                        /*downloadLay.setAlpha(1f);*/
                        //Timber.i("DownloadLay gone file.getPath=> %s", file.getPath());

                        //   Timber.i("DownloadLay visible");
                        //    Timber.i("DownloadLay visible %s", getAbsoluteAdapterPosition());
                        /*downloadLay.setVisibility(View.VISIBLE);*/
                        // pass the request as a a parameter to thediskcache thumbnail request
                        File file = storageUtils.getImage(Constants.TAG_RECEIVED, chat.getMessage() + Constants.IMAGE_EXTENSION);
                        Glide
                                .with(context)
                                .load(file)
                                .into(chatImage);
                        Log.d(TAG, "bind: " + file.getAbsolutePath());
//                        Log.d(TAG, "bind:"+Constants.IMAGE_URL + chat.getMessage() + Constants.IMAGE_EXTENSION);
                        downloadLay.setVisibility(View.GONE);
                        btnDownload.setVisibility(View.GONE);
                        downloadProgress.setVisibility(View.GONE);
                    } else {
                        //  downloadLay.setVisibility(View.VISIBLE);
                        downloadLay.setVisibility(View.VISIBLE);
                        btnDownload.setVisibility(View.VISIBLE);
                        downloadProgress.setVisibility(View.VISIBLE);


                        Log.e("chatImge", "-" + Constants.CHAT_IMAGE_URL + chat.getMessage());
                        Log.i(TAG, "chatrecimgbind: " + Constants.CHAT_IMAGE_URL + chat.getMessage());
                        // pass the request as a a parameter to thediskcache thumbnail request
                        Glide
                                .with(context)
                                .asBitmap()
                                .load(Constants.CHAT_IMAGE_URL + chat.getMessage())
                                .thumbnail(0.1f)
                                .apply(requestOptions)
                                .listener(new RequestListener<Bitmap>() {
                                    @Override
                                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {
                                        return false;
                                    }

                                    @Override
                                    public boolean onResourceReady(Bitmap resource, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {
//                                    storageUtils.saveToSDCard(resource, Constants.TAG_THUMBNAIL, chat.getAttachment() + Constants.IMAGE_EXTENSION);
                                        chatImage.setImageBitmap(resource);
                                        return false;
                                    }
                                }).into(chatImage);
                    }

                    btnDownload.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if(isRecording)
                                return;

                            if ((Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) && (ActivityCompat.checkSelfPermission(getApplicationContext(),
                                    WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)) {
                                ActivityCompat.requestPermissions(ChatActivity.this, new String[]{WRITE_EXTERNAL_STORAGE},
                                        Constants.DOWNLOAD_REQUEST_CODE);
                            } else {
                                if (NetworkReceiver.isConnected()) {
                                    downloadProgress.spin();
                                    DownloadImage downloadImage = new DownloadImage(chat.getMessage(), new DownloadListener() {
                                        @Override
                                        public void onDownloading() {

                                        }

                                        @Override
                                        public void onDownloaded(Bitmap bitmap) {
                                            Glide.with(context)
                                                    .load(bitmap)
                                                    .into(chatImage);
                                            downloadProgress.stopSpinning();
                                            downloadLay.setVisibility(View.GONE);
                                            //  downloadLay.setAlpha(0f);
                                        }

                                        @Override
                                        public void onAudioDownloaded(String filePath, Uri fileUri) {

                                        }
                                    });
                                    downloadImage.execute();
                                } else {
                                    App.makeToast(getString(R.string.no_internet_connection));
                                }
                            }
                        }
                    });

                    chatImage.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            if(isRecording)
                                return;

                            if (storageUtils.checkIfImageExists(Constants.TAG_RECEIVED, chat.getMessage() + Constants.IMAGE_EXTENSION)) {
                                Intent imageIntent = new Intent(getApplicationContext(), ImageViewActivity.class);
                                imageIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                imageIntent.putExtra(Constants.TAG_USER_IMAGE, chat.getMessage() + Constants.IMAGE_EXTENSION);
                                imageIntent.putExtra(Constants.TAG_FROM, Constants.TAG_RECEIVED);
                                startActivity(imageIntent);
                            } else {
                                btnDownload.performClick();
                            }
                        }
                    });

                } else if (chat.getMessageType().equals(Constants.TAG_GIF)) {
                    gifImage.setVisibility(View.VISIBLE);
                    chatImage.setVisibility(View.GONE);
                    downloadLay.setVisibility(View.GONE);
                    txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
                    Log.d(TAG, "bind: "+chat.getMessage());
                    Glide
                            .with(context)
                            .asGif()
                            .load(chat.getMessage())
                            .into(gifImage);
                   /* downloadProgress.stopSpinning();
                    downloadLay.setVisibility(View.GONE);*/

                    gifImage.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                          /*  Intent imageIntent = new Intent(getApplicationContext(), ImageViewActivity.class);
                            imageIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                            imageIntent.putExtra(Constants.TAG_USER_IMAGE, chat.getMessage());
                            imageIntent.putExtra(Constants.TAG_FROM, Constants.TAG_GIF);
                            startActivity(imageIntent);*/
                        }
                    });

                } else {

                    gifImage.setVisibility(View.GONE);
                    downloadLay.setVisibility(View.GONE);
                    downloadProgress.setVisibility(View.GONE);
                    btnDownload.setVisibility(View.GONE);
                    chatImage.setVisibility(View.GONE);

                }

            }
        }

        public class ReceiveStreamHolder extends RecyclerView.ViewHolder {
            @BindView(R.id.userImage)
            RoundedImageView userImage;
            @BindView(R.id.txtMessage)
            AppCompatTextView txtMessage;
            @BindView(R.id.txtChatTime)
            AppCompatTextView txtChatTime;
            @BindView(R.id.itemLay)
            RelativeLayout itemLay;

            public ReceiveStreamHolder(View view) {
                super(view);
                ButterKnife.bind(this, view);
            }

            public void bind(ChatResponse chat) {
                Glide.with(context)
                        .load(Constants.IMAGE_URL + partnerImage)
                        .apply(new RequestOptions().placeholder(R.drawable.avatar).error(R.drawable.avatar))
                        .into(userImage);
                userImage.setVisibility(View.GONE);
                String[] link = chat.getMessage().split(Constants.TAG_HTTP);
                String message = null;
                if (link.length > 1) {
                    message = Constants.TAG_HTTP + link[1];
                    SpannableStringBuilder str = new SpannableStringBuilder(link[0] + message);
                    int startIndex = link[0].length();
                    int endIndex;
                    if (message.charAt(message.length() - 1) == '\"') {
                        endIndex = link[0].length() + message.length() - 1;
                    } else {
                        endIndex = link[0].length() + message.length();
                    }
//                    str.setSpan(new UnderlineSpan(), startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    String finalMessage = message.trim();
                    str.setSpan(new ClickableSpan() {
                        @Override
                        public void onClick(@NonNull View view) {
                            if (NetworkReceiver.isConnected()) {
                                showLoadingDialog();
                                FirebaseDynamicLinks.getInstance()
                                        .getDynamicLink(Uri.parse(finalMessage))
                                        .addOnSuccessListener(new OnSuccessListener<PendingDynamicLinkData>() {
                                            @Override
                                            public void onSuccess(PendingDynamicLinkData pendingDynamicLinkData) {
                                                Uri deepLink = null;
                                                if (pendingDynamicLinkData != null) {
                                                    deepLink = pendingDynamicLinkData.getLink();
                                                    if (deepLink.getQueryParameter("stream_name") != null) {
                                                        String streamName = deepLink.getQueryParameter("stream_name");
                                                        getStreamDetails(streamName);
                                                    }
                                                }
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                Logging.e(TAG, "onSuccess: " + e.getMessage());
                                            }
                                        });
                            }
                        }
                    }, startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    txtMessage.setText(str);
                } else {
                    message = link[0];
                    txtMessage.setText(message);
                }
                txtMessage.setMovementMethod(LinkMovementMethod.getInstance());
//                txtMessage.setText(chat.getMessage());
                txtChatTime.setText(AppUtils.getChatTime(context, chat.getChatTime()));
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

    // for smart reply addon
    private void generateReplies(ChatResponse lastMessage) {
        Log.d(TAG, "generateReplies: "+"generate");
        // If the last message in the chat thread is not sent by the "other" user, don't generate
        // smart replies.
        Log.d(TAG, "generateReplies: "+lastMessage.getMessageType().equals(Constants.TAG_TEXT) +""+ lastMessage.getMessageEnd().equals(Constants.TAG_RECEIVED) +""+ !lastMessage.getUserId().equals(chatId));
        if (lastMessage.getMessageType().equals(Constants.TAG_TEXT) && lastMessage.getMessageEnd().equals(Constants.TAG_RECEIVED) && !lastMessage.getUserId().equals(chatId))
        //   if (lastMessage.getMessageType().equals(Constants.TAG_TEXT) && lastMessage.getMessageEnd().equals(Constants.TAG_RECEIVED) && !lastMessage.getUserId().equals(chatId))
        {

            //smart replies addon
         //   mSmartRepliesRecyler.setVisibility(View.VISIBLE);
            List<TextMessage> chatHistory = new ArrayList<>();
            chatHistory.add(TextMessage.createForRemoteUser(lastMessage.getMessage(),
                    System.currentTimeMillis(), GetSet.getUserId()));

            smartReply.suggestReplies(chatHistory)
                    .addOnSuccessListener(smartReplySuggestionResult -> {
                        if (smartReplySuggestionResult.getStatus() == SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE) {
                            // The conversation's language isn't supported, so
                            // the result doesn't contain any suggestions.
                            Log.e(TAG, "generateReplies: " + SmartReplySuggestionResult.STATUS_NOT_SUPPORTED_LANGUAGE);
                        } else if (smartReplySuggestionResult.getStatus() == SmartReplySuggestionResult.STATUS_SUCCESS) {
                            // Task completed successfully
                            // ...
                            List<SmartReplySuggestion> suggestion = smartReplySuggestionResult.getSuggestions();
                            Log.i(TAG, "generateRepliess: " + new Gson().toJson(suggestion));
                            mChipAdapter.setSuggestions(suggestion);

                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.e(TAG, "generateRepliesonFailure: " + e.getMessage());
                        }
                    });
        } else {
            mSmartRepliesRecyler.setVisibility(View.GONE);
        }
    }

    // for voice messages addon
    private void uploadAudio(byte[] audioBytes, String fileName, JSONObject jsonObject) {
        RequestBody requestFile = RequestBody.create(MediaType.parse("audio/*"), audioBytes);
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_CHAT_IMAGE, "audio.mp3", requestFile);
        RequestBody userId = RequestBody.create(MediaType.parse("multipart/form-data"), GetSet.getUserId());
        RequestBody type = RequestBody.create(MediaType.parse("multipart/form-data"), Constants.TAG_AUDIO);
        RequestBody extension = RequestBody.create(MediaType.parse("multipart/form-data"), ".mp3");

        Log.d(TAG, "uploadAudio: "+GetSet.getUserId());
        Log.d(TAG, "uploadAudio: "+Constants.TAG_AUDIO);
        Log.d(TAG, "uploadAudio: "+"chat_image");
        Log.d(TAG, "uploadAudio: "+"extension  "+".mp3");
        Call<Map<String, String>> call3 = apiInterface.uploadAudio(body, userId, type, extension);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Log.d(TAG, "onResponse: "+response.isSuccessful());
                if (response.isSuccessful()) {
                    Map<String, String> data = response.body();
                    Log.d(TAG, "onResponse: "+(data.get(Constants.TAG_STATUS) != null)+"  - "+data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE));
                    if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                        liveModel.updateImageUpload(jsonObject);
                        sendFileChat(jsonObject, data.get(Constants.TAG_USER_IMAGE));
                    }
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
                Log.d(TAG, "onFailure: "+ t.getMessage());
            }
        });
    }

    public void getStreamDetails(String streamName) {
        if (NetworkReceiver.isConnected()) {
            if (streamApiCall != null) {
                streamApiCall.cancel();
            }
            if (!isBackPressed) {
                showLoadingDialog();
                streamApiCall = apiInterface.getStreamDetails(GetSet.getUserId(), streamName);
                streamApiCall.enqueue(new Callback<StreamDetails>() {
                    @Override
                    public void onResponse(Call<StreamDetails> call, Response<StreamDetails> response) {
                        if (response.isSuccessful()) {
                            if (response.body().getStatus().equals(Constants.TAG_TRUE)) {
                                StreamDetails streamDetails = response.body();
                                if (streamDetails.getStreamBlocked() == 1) {
                                    App.makeToast(getString(R.string.broadcast_deactivated_by_admin));
                                } else {
                                    if (streamDetails.getType().equals(Constants.TAG_LIVE)) {
                                        appUtils.pauseExternalAudio();
                                        Intent i = new Intent(getApplicationContext(), SubscribeActivity.class);
                                        Bundle arguments = new Bundle();
                                        arguments.putSerializable(StreamConstants.TAG_STREAM_DATA, streamDetails);
                                        i.putExtra(Constants.TAG_FROM, Constants.TAG_CHAT);
                                        i.putExtras(arguments);
                                        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                        startActivity(i);
                                    } else {
                                        appUtils.pauseExternalAudio();
                                        Intent intent = new Intent(getApplicationContext(), PlayerActivity.class);
                                        intent.putExtra(StreamConstants.TAG_STREAM_DATA, streamDetails);
                                        intent.putExtra(Constants.TAG_FROM, Constants.TAG_CHAT);
                                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                                        startActivity(intent);
                                    }
                                }
                                hideLoadingDialog();
                            } else {
                                if (response.body().getMessage() != null && response.body().getMessage().equals("No Stream found")) {
                                    App.makeToast(getString(R.string.no_stream_found));
                                } else {
                                    App.makeToast(getString(R.string.something_went_wrong));
                                }
                                hideLoadingDialog();
                            }
                        } else {
                            App.makeToast(getString(R.string.something_went_wrong));
                            hideLoadingDialog();
                        }
                    }

                    @Override
                    public void onFailure(Call<StreamDetails> call, Throwable t) {
                        if (!call.isCanceled()) {
                            call.cancel();
                            hideLoadingDialog();
                        }
                        Log.e(TAG, "onFailure: " + t.getMessage());
                    }
                });
            }
        } else {
            App.makeToast(getString(R.string.no_internet_connection));
            finish();
            getParentActivityIntent();
        }
    }

    private void initLoadingDialog() {
        dialogLoading = new DialogLoading();
        dialogLoading.setContext(this);
        dialogLoading.setCancelable(false);
    }

    private void showLoadingDialog() {
        if (!dialogLoading.isAdded())
            dialogLoading.show(getSupportFragmentManager(), TAG);
    }

    private void hideLoadingDialog() {
        dialogLoading.dismissAllowingStateLoss();
    }

    class PostDiffCallback extends DiffUtil.Callback {

        private final List<ChatResponse> oldPosts, newPosts;
        private ChatResponse temp;

        public PostDiffCallback(List<ChatResponse> oldPosts, List<ChatResponse> newPosts) {
            this.oldPosts = oldPosts;
            this.newPosts = newPosts;
        }

        @Override
        public int getOldListSize() {
            return oldPosts.size();
        }

        @Override
        public int getNewListSize() {
            return newPosts.size();
        }

        @Override
        public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
            if ((oldPosts.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                    newPosts.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                return true;
            } else {
                return oldPosts.get(oldItemPosition).getMessageId().equals(newPosts.get(newItemPosition).getMessageId());
            }
        }

        @Override
        public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
            if ((oldPosts.get(oldItemPosition).getMessageType().equals(Constants.TAG_DATE) &&
                    newPosts.get(newItemPosition).getMessageType().equals(Constants.TAG_DATE))) {
                return true;
            } else {
                ChatResponse newProduct = newPosts.get(newItemPosition);
                ChatResponse oldProduct = oldPosts.get(oldItemPosition);
                return newProduct.getMessageId().equals(oldProduct.getMessageId()) &&
                        newProduct.getDeliveryStatus().equals(oldProduct.getDeliveryStatus());


            }
        }

        @Nullable
        @Override
        public Object getChangePayload(int oldItemPosition, int newItemPosition) {
            newPosts.get(newItemPosition).setDeliveryStatus(Constants.TAG_READ);
            return super.getChangePayload(oldItemPosition, newItemPosition);
        }
    }

    @SuppressLint("StaticFieldLeak")
    private class DownloadImage extends AsyncTask<String, Integer, Bitmap> {
        String imagePath;
        private Bitmap rotatedBitmap;
        int orientation = 0;
        String fileName;
        int fileLength;
        DownloadListener downloadListener;

        public DownloadImage(String imagePath, DownloadListener downloadListener) {
            this.imagePath = imagePath;
            this.downloadListener = downloadListener;
        }

        protected Bitmap doInBackground(String... urls) {
            String imageURL = Constants.CHAT_IMAGE_URL + imagePath;
            Bitmap bitmap = null;
            fileName = getFileName(imageURL);
            rotatedBitmap = null;
            try {
                try {
                    InputStream inputStream = new URL(imageURL).openStream();
                   /* Log.i(TAG, "doInBackgroundchatimgre: " + imageURL);
                    Log.i(TAG, "doInBackgroundchatimgrec: " + inputStream);*/
                    /*ExifInterface exif = null;     //Since API Level 5
                    try {
                        exif = new ExifInterface(inputStream);
                        orientation = exif.getRotationDegrees();
                        Logging.e(TAG, " orientation " + orientation);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }*/
                    bitmap = BitmapFactory.decodeStream(inputStream);
                    if (bitmap == null) {
                        return null;
                    } else {
//                        rotatedBitmap = rotateImage(bitmap, orientation);
                        rotatedBitmap = bitmap;
                        storageUtils.saveToSDCard(rotatedBitmap, Constants.TAG_RECEIVED, fileName + Constants.IMAGE_EXTENSION);

                    }

                } catch (Exception e) {
                    Logging.e("Error Message", e.getMessage());
                    e.printStackTrace();
                }
            } catch (Exception e) {
                Log.e("Error Message", e.getMessage());
                e.printStackTrace();
            }
            return rotatedBitmap;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            super.onProgressUpdate(values);
            Log.e(TAG, "onProgressUpdate: " + values[0]);
        }

        protected void onPostExecute(Bitmap result) {
            super.onPostExecute(result);
            downloadListener.onDownloaded(result);
        }
    }

    public static Bitmap rotateImage(Bitmap source, float angle) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        return Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(),
                matrix, true);
    }

    public interface DownloadListener {
        void onDownloading();

        void onDownloaded(Bitmap bitmap);

        void onAudioDownloaded(String filePath, Uri fileUri);
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
    }


    public void resumeExternalAudio(Context context) {
        if (AppUtils.isExternalPlay) {
            AppUtils.isExternalPlay = false;
            Intent i = new Intent("com.android.music.musicservicecommand");
            i.putExtra("command", "play");
            context.sendBroadcast(i);
        }
    }

    public void pauseExternalAudio(Context context) {
        AudioManager manager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (manager.isMusicActive()) {
            AppUtils.isExternalPlay = true;
            Intent i = new Intent("com.android.music.musicservicecommand");
            i.putExtra("command", "pause");
            context.sendBroadcast(i);
        }
    }


    // for voice messages addon
    private void startVoice() {
        btnAdd.setVisibility(View.GONE);
        btnGif.setVisibility(View.GONE);
        if (visible) {
            TransitionManager.beginDelayedTransition(bottomLay);
            visible = !visible;
        }
        if (visible) {
            androidx.transition.TransitionManager.beginDelayedTransition(bottomLay);
            visible = !visible;
            attachLay.setVisibility(visible ? View.VISIBLE : View.GONE);
            btnAdd.setVisibility(View.GONE);
            btnGif.setVisibility(View.GONE);
        }

        recordView.setVisibility(View.VISIBLE);
        edtMsgLay.setVisibility(View.GONE);
        btnAdd.setVisibility(View.GONE);
        btnGif.setVisibility(View.GONE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(ChatActivity.this, RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(ChatActivity.this, new String[]{RECORD_AUDIO}, 111);
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(ChatActivity.this, WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(ChatActivity.this, RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(ChatActivity.this, new String[]{WRITE_EXTERNAL_STORAGE, RECORD_AUDIO}, 111);
        } else if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(ChatActivity.this, findViewById(R.id.parentLay), false);
        } else {
            String fileName = (getString(R.string.app_name) + "_" + System.currentTimeMillis() + ".mp3").replaceAll(" ", "");
            recordVoicePath = storageUtils.getPathMusic("audio_sent") + "/" + fileName;
            Log.d(TAG, "startVoice: " + recordVoicePath);
            MediaRecorderReady();
            try {
                mediaRecorder.prepare();
                mediaRecorder.start();
            } catch (Exception e) {
                Log.e(TAG, "startVoice: " + e.getMessage());
                e.printStackTrace();
            }

        }
    }


    @RequiresApi(api = Build.VERSION_CODES.Q)
    private boolean containsNoMedia(@NonNull final String dir) {

        ContentResolver resolver = getContentResolver();
        final String selection = MediaStore.MediaColumns.RELATIVE_PATH + "=? AND " +
                MediaStore.MediaColumns.TITLE + "=?";
        final String[] selectionArgs = new String[]{dir, MediaStore.MEDIA_IGNORE_FILENAME};
        //   final Uri collection = MediaStore.Audio.Media.getContentUri(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);

        //  final Uri collection = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, 0);
        try (Cursor c = resolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                null, selection, selectionArgs, null)) {
            return c.moveToFirst();
        } catch (Exception e) {
            //   Timber.e(e);
            return false;
        }
    }


    public void MediaRecorderReady() {
        ContentResolver resolver = getContentResolver();
        Uri outUri;

        ContentValues values = new ContentValues();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Audio.Media.TITLE, MediaStore.MEDIA_IGNORE_FILENAME);
            values.put(MediaStore.Audio.Media.DATE_ADDED, (int) (System.currentTimeMillis() / 1000));
            values.put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg");
            values.put(MediaStore.Audio.Media.RELATIVE_PATH, recordVoicePath);

            values.put(MediaStore.MediaColumns.IS_PENDING, 1);

            if (Objects.equals(from, Constants.TAG_SENT) && !containsNoMedia(Environment.DIRECTORY_MUSIC + recordVoicePath)) {
                makeNoMedia(Environment.DIRECTORY_MUSIC + recordVoicePath);
            }


            try {
                mediaRecorder = new MediaRecorder();
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                mediaRecorder.setOutputFile(recordVoicePath);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            if (mediaRecorder != null) {
                mediaRecorder.release();
                mediaRecorder = null;
            }
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mediaRecorder.setOutputFile(recordVoicePath);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void makeNoMedia(@NonNull final String dir) {
        ContentResolver resolver = getContentResolver();
        ContentValues contentValues = new ContentValues();

        contentValues.put(MediaStore.Audio.Media.TITLE, MediaStore.MEDIA_IGNORE_FILENAME);
        contentValues.put(MediaStore.Audio.Media.DATE_ADDED, (int) (System.currentTimeMillis() / 1000));
        contentValues.put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg");
        contentValues.put(MediaStore.Audio.Media.RELATIVE_PATH, recordVoicePath);

        final Uri target = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, contentValues);

        try (ParcelFileDescriptor pfd = new ParcelFileDescriptor(resolver.openFileDescriptor(target, "w"));
             FileOutputStream outputStream = new FileOutputStream(pfd.getFileDescriptor())) {
            outputStream.flush();
            //   Timber.d("Gallery: .nomedia created at " + dir);
            Log.d(TAG, "makeNoMedia: " + dir);
        } catch (IOException e) {
            // Timber.e(e);
            Log.d(TAG, "makeNoMedia: " + e.toString());

        }
    }

    private String milliSecondsToTimer(long milliseconds) {
        String finalTimerString = "";
        String secondsString = "";

        // Convert total duration into time
        int hours = (int) (milliseconds / (1000 * 60 * 60));
        int minutes = (int) (milliseconds % (1000 * 60 * 60)) / (1000 * 60);
        int seconds = (int) ((milliseconds % (1000 * 60 * 60)) % (1000 * 60) / 1000);
        // Add hours if there
        if (hours > 0) {
            finalTimerString = hours + ":";
        }

        // Prepending 0 to seconds if it is one digit
        if (seconds < 10) {
            secondsString = "0" + seconds;
        } else {
            secondsString = "" + seconds;
        }

        finalTimerString = finalTimerString + minutes + ":" + secondsString;

        // return timer string
        return finalTimerString;
    }


    // for voice message addon
    private void setVoiceRecorder() {

        recordView.setCounterTimeColor(Color.parseColor("#a3a3a3"));
        recordView.setSmallMicColor(ContextCompat.getColor(ChatActivity.this, R.color.colorPrimary));
        recordView.setSlideToCancelTextColor(Color.parseColor("#a3a3a3"));
        recordView.setLessThanSecondAllowed(false);
        recordView.setSlideToCancelText(getString(R.string.slide_to_cancel));
        recordView.setCustomSounds(0, 0, 0);

        btnRecord.setOnRecordClickListener(new OnRecordClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        btnRecord.setRecordView(recordView);

        if (!NetworkReceiver.isConnected()) {
            AppUtils.showSnack(ChatActivity.this, findViewById(R.id.parentLay), false);
        } else if (blockStatus == null || blockStatus.equals(Constants.TAG_FALSE)) {
            setRecordListener();
        }

        setRecordListener();
    }


    private void setRecordListener() {
        recordView.setOnRecordListener(new OnRecordListener() {
            @Override
            public void onStart() {
                isRecording = true;

                stopAudioViewHolder();
                edtMsgLay.setVisibility(View.VISIBLE);
                // edtMessage.setHint("");
                attachLay.setVisibility(View.GONE);
                btnAdd.setVisibility(View.GONE);
                btnGif.setVisibility(View.GONE);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(ChatActivity.this, RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    recordView.setOnRecordListener(null);
                    btnGif.setVisibility(View.VISIBLE);
                    btnAdd.setVisibility(View.VISIBLE);
                    // edtMsgLay.setVisibility(View.VISIBLE);
                    ActivityCompat.requestPermissions(ChatActivity.this, new String[]{RECORD_AUDIO}, 111);
                } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && ContextCompat.checkSelfPermission(ChatActivity.this, WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(ChatActivity.this, RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    recordView.setOnRecordListener(null);
                    btnGif.setVisibility(View.VISIBLE);
                    btnAdd.setVisibility(View.VISIBLE);
                    // edtMsgLay.setVisibility(View.VISIBLE);
                    ActivityCompat.requestPermissions(ChatActivity.this, new String[]{WRITE_EXTERNAL_STORAGE, RECORD_AUDIO}, 111);
                } else {
                    if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                        App.makeToast(getString(R.string.unblock_description));
                    } else {
                        startVoice();

                    }

                }
            }

            @Override
            public void onCancel() {
                isRecording = false;
                edtMessage.requestFocus();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        AppUtils.hideKeyboard(ChatActivity.this);
                        edtMessage.requestFocus();
                        edtMsgLay.setVisibility(View.VISIBLE);
                        btnGif.setVisibility(View.VISIBLE);
                        btnAdd.setVisibility(View.VISIBLE);
                        recordView.setVisibility(View.GONE);
                        attachLay.setVisibility(View.VISIBLE);
                    }
                }, 1000);

            }

            @Override
            public void onFinish(long recordTime) {
                isRecording = false;

                attachLay.setVisibility(View.VISIBLE);
                if (recordTime > 1000) {
                    edtMessage.requestFocus();
                    if (!NetworkReceiver.isConnected()) {
                        AppUtils.showSnack(ChatActivity.this, findViewById(R.id.parentLay), false);
                    } else if (blockStatus != null && blockStatus.equals(Constants.TAG_TRUE)) {
                        Log.i(TAG, "onFinish: ");
                        if (null != mediaRecorder) {
                            try {
                                mediaRecorder.stop();
                            } catch (RuntimeException ignored) {
                            }
                        }
                        edtMsgLay.setVisibility(View.VISIBLE);
                        btnAdd.setVisibility(View.GONE);
                        recordView.setVisibility(View.GONE);
                        btnGif.setVisibility(View.GONE);

                    } else {
                        if (null != mediaRecorder) {
                            try {
                                mediaRecorder.stop();
                            } catch (RuntimeException ignored) {
                            }
                        }
                        edtMsgLay.setVisibility(View.VISIBLE);
                        btnAdd.setVisibility(View.VISIBLE);
                        recordView.setVisibility(View.GONE);
                        btnGif.setVisibility(View.VISIBLE);
                        attachLay.setVisibility(View.VISIBLE);
                        Log.d(TAG, "onFinish: " + recordVoicePath);
                        String fileName = getFileName(recordVoicePath);
                        JSONObject jsonObject = updateDB(Constants.TAG_AUDIO, fileName, recordVoicePath, "", Constants.TAG_SENDING);
                        uploadAudio(storageUtils.getFileBytes(recordVoicePath), fileName, jsonObject);
                    }
                } else {
                    edtMsgLay.setVisibility(View.VISIBLE);
                    btnAdd.setVisibility(View.VISIBLE);
                    btnGif.setVisibility(View.VISIBLE);
                    attachLay.setVisibility(View.VISIBLE);
                    recordView.setVisibility(View.GONE);
                    AppUtils.hideKeyboard(ChatActivity.this);
                    App.makeToast(getString(R.string.audio_length_error));

                }


            }

            @Override
            public void onLessThanSecond() {
                edtMsgLay.setVisibility(View.VISIBLE);
                btnAdd.setVisibility(View.VISIBLE);
                btnGif.setVisibility(View.VISIBLE);
                attachLay.setVisibility(View.VISIBLE);
                recordView.setVisibility(View.GONE);
                AppUtils.hideKeyboard(ChatActivity.this);
                App.makeToast(getString(R.string.audio_length_error));
            }
        });
    }
}