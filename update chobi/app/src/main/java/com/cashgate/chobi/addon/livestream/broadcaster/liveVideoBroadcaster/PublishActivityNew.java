package com.cashgate.chobi.addon.livestream.broadcaster.liveVideoBroadcaster;

import static android.Manifest.permission.BLUETOOTH_CONNECT;
import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.INTERNET;
import static android.Manifest.permission.MODIFY_AUDIO_SETTINGS;
import static android.Manifest.permission.READ_PHONE_STATE;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WAKE_LOCK;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.cashgate.chobi.chobi.App.makeToast;
import static com.cashgate.chobi.chobi.App.preventMultipleClick;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.hardware.Camera;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.TranslateAnimation;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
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
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GestureDetectorCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;
import com.cashgate.chobi.R;
import com.cashgate.chobi.Zego.Model.CreateStreamModel;
import com.cashgate.chobi.Zego.pkbattle.ZEGOSDKKeyCenter;
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity;
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.express.ZEGOVideoView;
import com.cashgate.chobi.addon.livestream.external.avloading.AVLoadingIndicatorView2;
import com.cashgate.chobi.addon.livestream.external.heartlayout.HeartLayout;
import com.cashgate.chobi.addon.livestream.external.helper.SocketIO;
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails;
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface;
import com.cashgate.chobi.addon.livestream.external.utils.Constants;
import com.cashgate.chobi.addon.livestream.external.utils.GetSet;
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants;
import com.cashgate.chobi.chobi.BaseActivity;
import com.cashgate.chobi.chobi.MutualListActivity;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.ProfileResponse;
import com.cashgate.chobi.utils.AdminData;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.CommonApi;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.google.gson.Gson;
import com.makeramen.roundedimageview.RoundedImageView;
import com.permissionx.guolindev.PermissionX;
import com.permissionx.guolindev.callback.RequestCallback;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Timer;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.entity.ZegoCanvas;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class PublishActivityNew extends BaseActivity implements SocketIO.SocketEvents,
        GestureDetector.OnGestureListener, GestureDetector.OnDoubleTapListener,View.OnClickListener/*,IWebRTCListener, IDataChannelObserver*/{

    private static final String TAG = PublishActivityNew.class.getSimpleName();
    FrameLayout cameraView;
    ProgressBar progress_bar;
    private EditText edtTitle;
    private TextView btnGoLive;
    private ImageView btnCancelTips, btnCancel;
    private FrameLayout cameraLay;

    private ConstraintLayout publishLay;

    private MaterialCardView tipsLay;
    private LinearLayout loadingTipsLay;
    private TextView txtTips;


    private BottomSheetDialog bottomCameraDialog,bottomLiveMode;
    private BottomSheetDialog bottomLiveSelectionDialog;
    private LinearLayout frontCameraLay;
    private LinearLayout backCameraLay;
    private LinearLayout lay_single_live,lay_multi_live;
    private RelativeLayout bottomLay;
    private RelativeLayout commentsLay;
    private RecyclerView rvComments;
    private HeartLayout heartLay;
    private LinearLayout viewersLay;
    private RelativeLayout viewLay;
    private ImageView iconView;
    private AppCompatTextView txtViewCount;
    private RecyclerView rvViewers;
    private LinearLayout stopLay;
    private Button btnStopBroadCast;
    private RoundedImageView btnDetail;
    private RelativeLayout loadingLay;
    private ImageView loadingImage;
    private LinearLayout initializeLay;
    private AVLoadingIndicatorView2 avBallIndicator;
    private AppCompatTextView txtLiveCount;
    private RelativeLayout liveCountLay;
    private FrameLayout liveTxtLay;
    private View transparentCover;
    RelativeLayout bottomDurationLay;
    AppCompatTextView bottomStreamTitle;
    RoundedImageView publisherImage;
    RoundedImageView publisherColorImage;
    AppCompatTextView txtPublisherName;
    LinearLayout bottomFirstLay, bottomDeleteLay, bottomReportLay, chatHideLay, bottomDetailsLay,
            bottomUserLay, bottomTopLay, bottomViewersLay;
    AppCompatTextView bottomViewerCount, txtBottomDuration;
    RecyclerView bottomRecyclerView, bottomGiftView;
    private BottomSheetDialog bottomDialog, bottomCommentsDialog, bottomGiftsDialog, bottomHashTagsDialog;
    private View bottomSheet;
    private String  streamMode = null, streamLink = null,
            inviteSocketLink = null, inviteApiLink = null;
    private static final long FADE_DURATION = 1000;
    // private Intent mLiveVideoBroadcasterServiceIntent;
    //  private ILiveVideoBroadcaster mLiveVideoBroadcaster;
    private Animation fadeOut, shake;
    // Gestures are used to toggle the focus modes
    protected GestureDetectorCompat mAutoFocusDetector = null;
    private boolean mIsRecording = false, isPublished = false;
    private ApiInterface apiInterface;

    private String title="Chobi Live", streamName, getVideoId, streamToken = null;
    private final Handler handler = new Handler();
    private int resultCode = RESULT_CANCELED;

//    private ListenableFuture<ProcessCameraProvider> cameraProviderFuture;

    private BottomListAdapter bottomListAdapter;

    private final String[] mRequiredPermissions = new String[]{
            CAMERA,
            RECORD_AUDIO,
            WRITE_EXTERNAL_STORAGE
    };
    private static final int PERMISSIONS_REQUEST_CODE = 0x1;

    private int displayHeight, displayWidth;

    public Bitmap screenBitmap;
    public String from;

    private GestureDetector gestureScanner;
//    Utils appUtils;
    AppUtils utils;

    //    private DatabaseHandler dbHelper;
    private static final long SECONDS_INTERVAL = 1000;
    private static final long SCREEN_UPLOAD_INTERVAL = 10000;
    private boolean isCameraOpened = false;
    private int lensFacing = Camera.CameraInfo.CAMERA_FACING_FRONT;
    private SharedPreferences pref;
    private Context context;

    private long startTime;
    Timer netWorktimer = new Timer();
    private Timer timer = new Timer();

    private boolean isBroadCastStopped = false;


    public static final String[] MANDATORY_PERMISSIONSFORANDROID12 = {MODIFY_AUDIO_SETTINGS,
            RECORD_AUDIO, INTERNET, CAMERA, WAKE_LOCK, BLUETOOTH_CONNECT,READ_PHONE_STATE};

    private boolean mPermissionsGranted = false;
    private boolean isRequested = false;

    RelativeLayout publicLay,publicCheckLay,privateLay,privateCheckLay;
    TextView txtLocation,labelPrivate,txtPrivate;
    CheckBox btnPublic,btnPrivate;
    public boolean isPrivateClick = false;
    public List<ProfileResponse> selectedMutual = new ArrayList();

    public ArrayList<String> selectedMutualId = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        overridePendingTransition(0, 0);
        context = this;
        Intent intent = getIntent();

        title = intent.getStringExtra(StreamConstants.TAG_TITLE);
        streamName = intent.getStringExtra(StreamConstants.TAG_STREAM_NAME);
        Log.d(TAG, "onCreatecheckname: "+streamName);
        streamToken = intent.getStringExtra(StreamConstants.TAG_STREAM_TOKEN);
        lensFacing = intent.getIntExtra(StreamConstants.TAG_LENS_FACING, lensFacing);
        fadeOut = AnimationUtils.loadAnimation(context, R.anim.fade_out_fast);
        shake = AnimationUtils.loadAnimation(context, R.anim.shake);

        setContentView(R.layout.activity_publish_new);

        com.cashgate.chobi.helper.LocaleManager.updateResources(PublishActivityNew.this, com.cashgate.chobi.helper.LocaleManager.getLanguageCode(PublishActivityNew.this));

        pref = getSharedPreferences(Constants.SHARED_PREFERENCE, MODE_PRIVATE);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        Constants.isInStream = true;
//        appUtils = new Utils(this);
        gestureScanner = new GestureDetector(this, this);
        cameraView = findViewById(R.id.cameraView);
        if (AdminData.is_livestream.equalsIgnoreCase("0")){
            Toast.makeText(PublishActivityNew.this, getString(R.string.live_stream_service_unavailable), Toast.LENGTH_SHORT).show();
            finish();
        }
        findViews();

//        this.cameraProviderFuture = ProcessCameraProvider.getInstance(this.context);
        initCameraView();
        streamLink = intent.getStringExtra(StreamConstants.TAG_INVITE_LINK);
        if(com.cashgate.chobi.helper.LocaleManager.getLanguageCode(PublishActivityNew.this).equalsIgnoreCase("ar")){
            edtTitle.setHint("ماذا يحدث");
            btnGoLive.setText("اذهب على الهواء مباشرة");
            txtTips.setText("نصيحة: اكتب عنوانًا قبل بدء البث والتعرف على أشخاص لديهم اهتمامات مماثلة!");

        }

        CommonApi.getAppDefaultData(PublishActivityNew.this);
    }

ZEGOVideoView hostView;
    private void initCameraView() {
        pauseExternalAudio(this);
//        bindCameraUseCases();
        ZEGOSDKManager.getInstance().expressService.openCamera(true);
        ZEGOSDKManager.getInstance().expressService.openMicrophone(true);
        hostView.startPreviewOnly();
    }

/*
    private void bindCameraUseCases() {
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                bindPreview(cameraProvider);
            } catch (ExecutionException | InterruptedException e) {
            }
        }, ContextCompat.getMainExecutor(this));
    }
*/


/*
    void bindPreview(@NonNull ProcessCameraProvider cameraProvider) {
        Preview preview = new Preview.Builder()
                .build();

        int lensfac = 0;
        if(lensFacing == Camera.CameraInfo.CAMERA_FACING_FRONT){
            lensfac = CameraSelector.LENS_FACING_FRONT;             //for front camera
        } else{
            lensfac = CameraSelector.LENS_FACING_BACK;             //for back camera
        }

        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(lensfac)
                .build();

        preview.setSurfaceProvider(previewView.createSurfaceProvider());

        try{
            cameraProvider.bindToLifecycle((LifecycleOwner) context, cameraSelector, preview);
        }catch (Exception e){
            e.printStackTrace();
        }

    }
*/

    ZegoCanvas previewCanvas;
    public void findViews() {
        publishLay = findViewById(R.id.publishLay);
        edtTitle = findViewById(R.id.edtTitle);
        loadingTipsLay = findViewById(R.id.loadingTipsLay);
        tipsLay = findViewById(R.id.tipsLay);
        txtTips = findViewById(R.id.txtTips);
        btnCancelTips = findViewById(R.id.btnCancelTips);
        btnCancel = findViewById(R.id.btnCancel);

        btnGoLive = findViewById(R.id.btnGoLive);
        progress_bar = findViewById(R.id.progress_bar);
        hostView = findViewById(R.id.hostView);

//        previewView = findViewById(R.id.previewView);

        publicLay = findViewById(R.id.publicLay);
        txtLocation = findViewById(R.id.txtLocation);
        publicCheckLay = findViewById(R.id.publicCheckLay);
        btnPublic = findViewById(R.id.btnPublic);
        privateLay = findViewById(R.id.privateLay);
        labelPrivate = findViewById(R.id.labelPrivate);
        txtPrivate = findViewById(R.id.txtPrivate);
        privateCheckLay = findViewById(R.id.privateCheckLay);
        btnPrivate = findViewById(R.id.btnPrivate);

        btnGoLive.setOnClickListener(this);
        tipsLay.setOnClickListener(this);
        btnCancelTips.setOnClickListener(this);
        privateLay.setOnClickListener(this);
        btnPublic.setOnClickListener(this);
        publicLay.setOnClickListener(this);


        btnCancel.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                finish();
                System.exit(0);
            }
        });

        setPublicLay();

        btnPublic.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.e("checkBox", "-" + isChecked);
                if (isChecked) {
                    setPublicLay();
                }
            }
        });

        btnPrivate.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                Log.e("checkBox", "-" + isChecked);
                if (selectedMutual.size() == 0) {
                    btnPrivate.setChecked(false);
                }
                if (isChecked && !isPrivateClick) {
                    Intent intent2 = new Intent(context, MutualListActivity.class);
                    intent2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    intent2.putExtra("from", "publish");
                    intent2.putExtra(Constants.TAG_INTENT_DATA, (Serializable) selectedMutual);
                    intent2.putExtra("mutualfollowers", selectedMutual.toArray().length);
                    btnPrivate.setChecked(false);
                    startActivityForResult(intent2, 500);
                }
            }
        });

        edtTitle.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                if(editable.length() >=80){
                    Toast.makeText(PublishActivityNew.this, "you are reach out the limit..", Toast.LENGTH_SHORT).show();
                }
            }
        });


    }

    private void setPublicLay() {
        publicCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_primary_outline));
        privateCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_white_outline));
        btnPrivate.setChecked(false);
        txtPrivate.setVisibility(View.GONE);
        labelPrivate.setTextColor(getResources().getColor(R.color.colorWhite));
        txtLocation.setTextColor(getResources().getColor(R.color.normalcolorText));
        selectedMutual.clear();
    }

    private void setPrivateLay() {
        privateCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_primary_outline));
        publicCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_white_outline));
        btnPublic.setChecked(false);
        labelPrivate.setTextColor(getResources().getColor(R.color.normalcolorText));
        txtLocation.setTextColor(getResources().getColor(R.color.colorWhite));
        txtPrivate.setVisibility(View.VISIBLE);
    }

    public void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        if(netWorktimer!=null){
            netWorktimer.cancel();
            netWorktimer=null;
        }
    }

    public void triggerStopRecording() {
        stopTimer();
    }


    private void setPublishLayVisible(final int visiblity) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (visiblity == VISIBLE) {
                    publishLay.setVisibility(visiblity);
                } else {
                    publishLay.setVisibility(visiblity);
                }
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
    }


    @Override
    public void onBackPressed() {
        finish();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {

    }

    /**
     * Android Activity lifecycle methods
     */
    @Override
    protected void onResume() {
        super.onResume();
        CommonApi.getAppDefaultData(PublishActivityNew.this);
    }


    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    protected void onStop() {
        super.onStop();
        triggerStopRecording();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE || newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
        Constants.isInStream = false;
    }



    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mAutoFocusDetector != null)
            mAutoFocusDetector.onTouchEvent(event);

        return super.onTouchEvent(event);
    }

    private void closeActivity() {
        setResult(resultCode);
        finish();
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btnCancelTips) {
            tipsLay.setVisibility(GONE);
            tipsLay.startAnimation(fadeOut);
        }
        else if (id == R.id.btnGoLive) {
            if (!NetworkReceiver.isConnected()) {
                makeToast(context.getString(R.string.no_internet_connection));
            } else {
                hideSoftKeyboard(this);
                pauseExternalAudio(this);
                btnGoLive.setEnabled(false);
                openBottomCameraDialog("multiple");
            }
        }else if(id == R.id.privateLay) {
            Log.e("checkBox", "clicklay");
            if (selectedMutual.size() == 0) {
                btnPrivate.setChecked(false);
            }
            Intent intent2 = new Intent(context, MutualListActivity.class);
            intent2.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent2.putExtra("from", "publish");
            intent2.putExtra(Constants.TAG_INTENT_DATA, (Serializable) selectedMutual);
            startActivityForResult(intent2, 500);
        } else if(id == R.id.btnPublic){
            if (!btnPublic.isChecked()) {
                btnPublic.setChecked(true);
                setPublicLay();
            }
        } else if(id == R.id.publicLay){
            if (!btnPublic.isChecked()) {
                btnPublic.setChecked(true);
                setPublicLay();
            }
        }
    }

    public static void hideSoftKeyboard(Activity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
            //Find the currently focused view, so we can grab the correct window token from it.
            View view = activity.getCurrentFocus();
            //If no view currently has focus, create a new one, just so we can grab a window token from it
            if (view == null) {
                view = new View(activity);
            }
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public void openBottomLiveSelectionDialog() {
        if (bottomLiveSelectionDialog == null) {
            View bottomSheet = getLayoutInflater().inflate(R.layout.mls_dialog_bottom_stream_selection, null);
            bottomLiveSelectionDialog = new BottomSheetDialog(this, R.style.Bottom_WhiteDialog); // Style here
            bottomLiveSelectionDialog.setContentView(bottomSheet);
            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lay_multi_live = bottomSheet.findViewById(R.id.lay_multi_live);
            lay_single_live = bottomSheet.findViewById(R.id.lay_single_live);

            lay_single_live.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //unBindCamera();
                    lay_single_live.setEnabled(false);
                    pauseExternalAudio(PublishActivityNew.this);
                    openBottomCameraDialog("single");
                    bottomLiveSelectionDialog.dismiss();
                }
            });

            lay_multi_live.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    //  unBindCamera();
                    lay_multi_live.setEnabled(false);
                    pauseExternalAudio(PublishActivityNew.this);
                    openBottomCameraDialog("multiple");
                    bottomLiveSelectionDialog.dismiss();
                }
            });

            bottomLiveSelectionDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface dialogInterface) {
                    BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                    View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                    BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                    BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                    BottomSheetBehavior.from(bottomSheet).setHideable(true);
                    lay_single_live.setEnabled(true);
                    lay_multi_live.setEnabled(true);
                    btnGoLive.setEnabled(false);
                }
            });

            bottomLiveSelectionDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {
                    BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                    View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                    BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                    BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                    BottomSheetBehavior.from(bottomSheet).setHideable(true);
                    lay_single_live.setEnabled(true);
                    lay_multi_live.setEnabled(true);
                    btnGoLive.setEnabled(true);
//                    bindCameraUseCases();
                }
            });
        }

        if (!bottomLiveSelectionDialog.isShowing()) {
            bottomLiveSelectionDialog.show();
        }
    }

    public void openBottomCameraDialog(String type) {
        if (bottomCameraDialog == null) {
            View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_camera, null);
            bottomCameraDialog = new BottomSheetDialog(this, R.style.Bottom_WhiteDialog); // Style here
            bottomCameraDialog.setContentView(bottomSheet);
            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            frontCameraLay = bottomSheet.findViewById(R.id.frontCameraLay);
            backCameraLay = bottomSheet.findViewById(R.id.backCameraLay);

            frontCameraLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    preventMultipleClick(view);
                    frontCameraLay.setClickable(false);
//                    unBindCamera();
                    frontCameraLay.setEnabled(false);
                    pauseExternalAudio(PublishActivityNew.this);
                    cameraView.setVisibility(View.GONE);
                    ZegoExpressEngine.getEngine().useFrontCamera(true);
                    getStreamName(Camera.CameraInfo.CAMERA_FACING_FRONT, type);
                }
            });

            backCameraLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    preventMultipleClick(view);
//                    unBindCamera();
                    backCameraLay.setEnabled(false);
                    backCameraLay.setClickable(false);
                    cameraView.setVisibility(View.GONE);
                    pauseExternalAudio(PublishActivityNew.this);
                    ZegoExpressEngine.getEngine().useFrontCamera(false);
                    getStreamName(Camera.CameraInfo.CAMERA_FACING_BACK, type);
                }
            });

            bottomCameraDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface dialogInterface) {
                    BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                    View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                    BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
                    BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                    BottomSheetBehavior.from(bottomSheet).setHideable(true);
                    frontCameraLay.setEnabled(true);
                    backCameraLay.setEnabled(true);
                    btnGoLive.setEnabled(false);
                }
            });

            bottomCameraDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {
                    BottomSheetDialog dialog = (BottomSheetDialog) dialogInterface;
                    View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
                    BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_COLLAPSED);
                    BottomSheetBehavior.from(bottomSheet).setSkipCollapsed(true);
                    BottomSheetBehavior.from(bottomSheet).setHideable(true);
                    frontCameraLay.setEnabled(true);
                    backCameraLay.setEnabled(true);
                    btnGoLive.setEnabled(true);
//                    bindCameraUseCases();
                }
            });
        }

        if (!bottomCameraDialog.isShowing()) {
            bottomCameraDialog.show();
        }
    }

    public void pauseExternalAudio(Context context) {
        AudioManager manager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (manager.isMusicActive()) {
            Constants.isExternalPlay = true;
            Intent i = new Intent("com.android.music.musicservicecommand");
            i.putExtra("command", "pause");
            context.sendBroadcast(i);
        }
    }


    String str;
 /*   private void getStreamName(final int mLensFacing, String type) {
        if (NetworkReceiver.isConnected()) {
            btnGoLive.setEnabled(false);
            showProgress();
            //ZEGOLiveStreamingManager.getInstance().addUserLoginListeners();
            ZEGOLiveStreamingManager.getInstance().init();
            //For pk module, we need to pass type as single

            Call<CreateStreamModel> call = apiInterface.getLiveStreamName(*//*GetSet.getToken(),*//* GetSet.getUserId(), "single");
            Log.e(TAG, "id: " + GetSet.getUserId());
            Log.e(TAG, "type: " + type);
            call.enqueue(new Callback<CreateStreamModel>() {
                @Override
                public void onResponse(Call<CreateStreamModel> call, Response<CreateStreamModel> response) {
                    if (response.isSuccessful()) {
                        isPublished = true;

                        Log.e(TAG, "getStreamNameRes: " + new Gson().toJson(response.body()));
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                            title = edtTitle.getText().toString().trim().isEmpty()?"Chobi Live":edtTitle.getText().toString().trim();
                            getVideoId = response.body().getVideo_id();
                            streamName = response.body().getStreamName();
                            streamToken = response.body().getStream_token();
                            String inviteLink = response.body().getInviteLink();
                            //  setPublishLayVisible(GONE);

                            lensFacing = mLensFacing;
                            //lenfacing - front - 1
                            //lenfacing - back - 0

                            if (btnPublic.isChecked()) {
                                str = "public";
                            } else {
                                str = "private";
                            }


                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    ZegoExpressEngine.getEngine().stopPreview();
                                    edtTitle.getText().clear();
                                    btnGoLive.setEnabled(true);
                                    if (bottomCameraDialog.isShowing()) {
                                        bottomCameraDialog.dismiss();
                                    }


//                                    bindCameraUseCases();
                                    List<String> permissions = Arrays.asList(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO);
                                    requestPermissionIfNeeded(permissions, new RequestCallback() {
                                        @Override
                                        public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                                             @NonNull List<String> deniedList) {
                                            if (allGranted) {

                                                Log.e(TAG,"userName :" + GetSet.getUserName());
                                                signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (errorCode, message) -> {
                                                    Log.e(TAG, "onResult: ::::::::"+errorCode+":::"+message );
                                                    if (errorCode == 0||errorCode==6000111) {
//                                          if(type.equals("single")) {

                                                        Intent intent = new Intent(PublishActivityNew.this, PkLiveStreamingActivity.class);
                                                        intent.putExtra("from", "host"); //from this page
                                                        //intent.putExtra("type", type);
                                                        intent.putExtra("type", "single");
                                                        intent.putExtra("cameraStatus", mLensFacing + "");
                                                        intent.putExtra("publisherName", GetSet.getUserName());
                                                        intent.putExtra(StreamConstants.TAG_TITLE, title);
                                                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                                                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, inviteLink);
                                                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, streamToken);
                                                        intent.putExtra("host", true);
                                                        intent.putExtra("liveID", streamName);
                                                        intent.putExtra("hostId", GetSet.getUserId());
                                                        intent.putExtra("mode", str);
                                                        intent.putExtra("profile_verified", com.cashgate.chobi.model.GetSet.getVerified_user());
                                                        if (btnPrivate.isChecked()) {
                                                            intent.putStringArrayListExtra(StreamConstants.TAG_GROUP_MEMBERS_ID, selectedMutualId);
                                                            intent.putExtra(StreamConstants.TAG_GROUP_MEMBERS, (Serializable) selectedMutual);
                                                        }
//                                                        startActivityForResult(intent, Constants.PUBLISH_REQUEST_CODE);
                                                        startActivity(intent);
                                                        finish();
                                                    }
                                                    else {
//                                                        initZEGOSDK();
                                                    }
                                                });

                                            }else{
                                                Toast.makeText(PublishActivityNew.this, "Hi", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                                }

                            }, 1000);

                        }
                    } else {
                        btnGoLive.setEnabled(true);
                        //    initCameraView();
                    }
                    hideProgress();
                }

                @Override
                public void onFailure(Call<CreateStreamModel> call, Throwable t) {
                    t.printStackTrace();
                    hideProgress();
                    btnGoLive.setEnabled(true);
                    //  initCameraView();
                }
            });
        }
    }*/

    private void getStreamName(final int mLensFacing, String type) {
        if (NetworkReceiver.isConnected()) {
            btnGoLive.setEnabled(false);
            showProgress();
            //ZEGOLiveStreamingManager.getInstance().addUserLoginListeners();
            ZEGOLiveStreamingManager.getInstance().init();
            //For pk module, we need to pass type as single

            Call<CreateStreamModel> call = apiInterface.getLiveStreamName(/*GetSet.getToken(),*/ com.cashgate.chobi.model.GetSet.getUserId(), "single","");
            Log.e(TAG, "id: " + GetSet.getUserId());
            Log.e(TAG, "type: " + type);
            call.enqueue(new Callback<CreateStreamModel>() {
                @Override
                public void onResponse(Call<CreateStreamModel> call, Response<CreateStreamModel> response) {
                    if (response.isSuccessful()) {
                        isPublished = true;

                        Log.e(TAG, "getStreamNameRes: " + new Gson().toJson(response.body()));
                        if (response.body().getStatus().equals(Constants.TAG_TRUE)) {

                            title = edtTitle.getText().toString().trim().isEmpty()?"Chobi Live":edtTitle.getText().toString().trim();
                            getVideoId = response.body().getVideo_id();
                            streamName = response.body().getStreamName();
                            streamToken = response.body().getStream_token();
                            String inviteLink = response.body().getInviteLink();
                            //  setPublishLayVisible(GONE);

                            lensFacing = mLensFacing;
                            //lenfacing - front - 1
                            //lenfacing - back - 0

                            if (btnPublic.isChecked()) {
                                str = "public";
                            } else {
                                str = "private";
                            }


                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    ZegoExpressEngine.getEngine().stopPreview();
                                    edtTitle.getText().clear();
                                    btnGoLive.setEnabled(true);
                                    if (bottomCameraDialog.isShowing()) {
                                        bottomCameraDialog.dismiss();
                                    }


//                                    bindCameraUseCases();
                                    List<String> permissions = Arrays.asList(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO);
                                    requestPermissionIfNeeded(permissions, new RequestCallback() {
                                        @Override
                                        public void onResult(boolean allGranted, @NonNull List<String> grantedList,
                                                             @NonNull List<String> deniedList) {
                                            if (allGranted) {

                                                Log.e(TAG,"userName :" + GetSet.getUserName());
                                                signInZEGOSDK(GetSet.getUserId(), GetSet.getUserName(), (errorCode, message) -> {
                                                    Log.e(TAG, "onResult: ::::::::"+errorCode+":::"+message );
                                                    if (errorCode == 0||errorCode==6000111) {
//                                          if(type.equals("single")) {

                                                        Intent intent = new Intent(PublishActivityNew.this, PkLiveStreamingActivity.class);
                                                        intent.putExtra("from", "host"); //from this page
                                                        //intent.putExtra("type", type);
                                                        intent.putExtra("type", "single");
                                                        intent.putExtra("cameraStatus", mLensFacing + "");
                                                        intent.putExtra("publisherName", GetSet.getUserName());
                                                        intent.putExtra(StreamConstants.TAG_TITLE, title);
                                                        intent.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                                                        intent.putExtra(StreamConstants.TAG_INVITE_LINK, inviteLink);
                                                        intent.putExtra(StreamConstants.TAG_STREAM_TOKEN, streamToken);
                                                        intent.putExtra("host", true);
                                                        intent.putExtra("liveID", streamName);
                                                        intent.putExtra("hostId", GetSet.getUserId());
                                                        intent.putExtra("mode", str);
                                                        intent.putExtra("profile_verified", com.cashgate.chobi.model.GetSet.getVerified_user());
                                                        if (btnPrivate.isChecked()) {
                                                            intent.putStringArrayListExtra(StreamConstants.TAG_GROUP_MEMBERS_ID, selectedMutualId);
                                                            intent.putExtra(StreamConstants.TAG_GROUP_MEMBERS, (Serializable) selectedMutual);
                                                        }
//                                                        startActivityForResult(intent, Constants.PUBLISH_REQUEST_CODE);
                                                        startActivity(intent);
                                                        finish();
                                                    }
                                                    else {
//                                                        initZEGOSDK();
                                                    }
                                                });

                                            }else{
                                                Toast.makeText(PublishActivityNew.this, "Hi", Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                                }

                            }, 1000);

                        }else{
                            Toast.makeText(PublishActivityNew.this, ""+response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        btnGoLive.setEnabled(true);
                        //    initCameraView();
                    }
                    hideProgress();
                }

                @Override
                public void onFailure(Call<CreateStreamModel> call, Throwable t) {
                    t.printStackTrace();
                    hideProgress();
                    btnGoLive.setEnabled(true);
                    //  initCameraView();
                }
            });
        }
    }

    private void initZEGOSDK() {
        ZEGOSDKManager.getInstance().initSDK(getApplication(), ZEGOSDKKeyCenter.appID, ZEGOSDKKeyCenter.appSign);
    }
    private void requestPermissionIfNeeded(List<String> permissions, RequestCallback requestCallback) {
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, new ArrayList<>());
            return;
        }

        PermissionX.init(this).permissions(permissions).onExplainRequestReason((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = this.getString(R.string.permission_explain_camera);
                } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                    message = this.getString(R.string.permission_explain_mic);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.permission_explain_camera);
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = this.getString(R.string.permission_explain_mic);
                    }
                } else {
                    message = this.getString(R.string.permission_explain_camera_mic);
                }
            }
            scope.showRequestReasonDialog(deniedList, message, getString(R.string.ok));
        }).onForwardToSettings((scope, deniedList) -> {
            String message = "";
            if (permissions.size() == 1) {
                if (deniedList.contains(Manifest.permission.CAMERA)) {
                    message = this.getString(R.string.settings_camera);
                } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                    message = this.getString(R.string.settings_mic);
                }
            } else {
                if (deniedList.size() == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.settings_camera);
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = this.getString(R.string.settings_mic);
                    }
                } else {
                    message = this.getString(R.string.settings_camera_mic);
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
    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        //Aug4 crash fixes
        if (!TextUtils.isEmpty(userID)) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        }
    }



/*
    public void unBindCamera() {
        ProcessCameraProvider cameraProvider = null;
        try {
            cameraProvider = cameraProviderFuture.get();// Must unbind the use-cases before rebinding them
            cameraProvider.unbindAll();
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }
    }
*/



    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(context, CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean checkStreamPermissions() {
        return ContextCompat.checkSelfPermission(context, CAMERA)
                == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, WRITE_EXTERNAL_STORAGE)
                        == PackageManager.PERMISSION_GRANTED;
    }

    private void requestStreamPermissions() {
        if (ActivityCompat.checkSelfPermission(context,
                CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{CAMERA, RECORD_AUDIO, WRITE_EXTERNAL_STORAGE}, Constants.STREAM_REQUEST_CODE);
        }
    }

    public boolean isPermissionsGranted(String[] permissions) {
        boolean isGranted = false;
        for (String permission : permissions) {
            if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                isGranted = false;
                break;
            } else {
                isGranted = true;
            }
        }
        return isGranted;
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
//        unBindCamera();
        Log.i(TAG, "onDoubleTapEvent: " + motionEvent.getAction());
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
            Log.e("onTouchEvent","-"+motionEvent.getAction());
//            bindCameraUseCases();
            if(lensFacing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
                lensFacing = Camera.CameraInfo.CAMERA_FACING_BACK;
                ZegoExpressEngine.getEngine().useFrontCamera(false);
            }
            else {
                lensFacing = Camera.CameraInfo.CAMERA_FACING_FRONT;
                ZegoExpressEngine.getEngine().useFrontCamera(true);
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

    private void setFadeAnimation(final View view, final int position) {
        /*sets animation from complete opaque state(1.0f) to complete transparent state(0.0f)*/
        AlphaAnimation anim = new AlphaAnimation(1.0f, 0.0f);
        anim.setDuration(FADE_DURATION);
        view.startAnimation(anim);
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
                    .error(R.mipmap.ic_launcher)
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
            RoundedImageView userImage;
            RoundedImageView colorImage;
            TextView txtUserName;
            RelativeLayout mainLay;

            public MyViewHolder(View view) {
                super(view);
                mainLay = view.findViewById(R.id.mainLay);
                userImage = view.findViewById(R.id.userImage);
                txtUserName = view.findViewById(R.id.txtUserName);
                colorImage = view.findViewById(R.id.colorImage);
            }
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String permissions[],
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        mPermissionsGranted = true;
        switch (requestCode) {
            case PERMISSIONS_REQUEST_CODE: {
                if (hasPermissions(this, mRequiredPermissions)) {

                } else {
                    if (ActivityCompat.shouldShowRequestPermissionRationale(this,
                            Manifest.permission.CAMERA) ||
                            ActivityCompat.shouldShowRequestPermissionRationale(this,
                                    Manifest.permission.MODIFY_AUDIO_SETTINGS) ||
                            ActivityCompat.shouldShowRequestPermissionRationale(this,
                                    Manifest.permission.RECORD_AUDIO)) {

                    } else {
                        new AlertDialog.Builder(PublishActivityNew.this)
                                .setTitle(R.string.permission)
                                .setMessage(getString(R.string.app_doesnot_work_without_permissions))
                                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                                    public void onClick(DialogInterface dialog, int which) {

                                        try {
                                            //Open the specific App Info page:
                                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                            intent.setData(Uri.parse("package:" + getApplicationContext().getPackageName()));
                                            startActivity(intent);

                                        } catch (ActivityNotFoundException e) {
                                            //e.printStackTrace();

                                            //Open the generic Apps page:
                                            Intent intent = new Intent(Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS);
                                            startActivity(intent);

                                        }
                                    }
                                })
                                .show();
                    }
                }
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

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.PUBLISH_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_CANCELED) {
                finish();
                try {
                    ZEGOSDKManager.getInstance().disconnectUser();
                }catch (Exception e){
                    e.printStackTrace();
                }


            }
        }  else if (requestCode == 500) {
            if (resultCode == -1) {
                selectedMutual = (List) data.getSerializableExtra(Constants.TAG_INTENT_DATA);
                StringBuilder builder = new StringBuilder();
                selectedMutualId = new ArrayList<>();
                for (ProfileResponse profileResponse : selectedMutual) {
                    selectedMutualId.add(profileResponse.getUserId());
                    selectedMutualId.add(",");
                    builder.append(profileResponse.getName());
                    builder.append(",");
                }
                builder.deleteCharAt(builder.length() - 1);
                ArrayList<String> arrayList = selectedMutualId;
                arrayList.remove(arrayList.size() - 1);
                txtPrivate.setText(/* mutuallist*/String.format(getString(R.string.d_selected), selectedMutual.size()));
                Log.d(TAG, "onActivityResult: " + getIntent().getStringExtra("mutuallist"));
                btnPublic.setChecked(false);
                isPrivateClick = true;
                btnPrivate.setChecked(true);
                isPrivateClick = false;
                btnPrivate.setBackground(getResources().getDrawable(R.drawable.location_selector_primary));
                setPrivateLay();
            }
        }
    }


}