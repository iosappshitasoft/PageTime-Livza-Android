package com.app.pagetime.pagetime.ZegoLivestream;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.app.pagetime.R;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.app.pagetime.zego.pkbattle.ZEGOSDKKeyCenter;
import com.app.pagetime.zego.pkbattle.activity.PkLiveStreamingActivity;
import com.app.pagetime.zego.pkbattle.effects.PkLiveEffectsHelper;
import com.app.pagetime.zego.pkbattle.internal.sdk.ZEGOSDKManager;
import com.app.pagetime.zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack;
import com.app.pagetime.zego.pkbattle.internal.sdk.components.express.ZEGOVideoView;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.face.Face;
import com.google.mlkit.vision.face.FaceDetection;
import com.google.mlkit.vision.face.FaceDetector;
import com.google.mlkit.vision.face.FaceDetectorOptions;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import im.zego.zegoexpress.ZegoExpressEngine;
import im.zego.zegoexpress.constants.ZegoScenario;
import im.zego.zegoexpress.constants.ZegoVideoMirrorMode;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Preview via Zego hostView, signInZEGOSDK, then hand off to {@link PkLiveStreamingActivity}.
 * Go Live stays disabled until ML Kit detects a valid face in the preview.
 */
public class GoLiveActivity extends AppCompatActivity {

    private static final String TAG = "GoLiveActivity";
    private static final int REQ_CAMERA = 201;
    private static final long PREPARE_DELAY_MS = 1000L;
    /** Poll often so layoutFaceVerification hides as soon as a face is in frame. */
    private static final long FACE_CHECK_INTERVAL_MS = 150L;
    /** First check almost immediately after preview (was 500ms). */
    private static final long FACE_CHECK_FIRST_DELAY_MS = 60L;
    /** Face must cover at least this fraction of the frame to count as "correct". */
    private static final float MIN_FACE_AREA_RATIO = 0.025f;
    /** One valid frame is enough — no multi-check streak delay. */
    private static final int FACE_PASS_STREAK_NEEDED = 1;

    private ZEGOVideoView hostView;
    private EditText edtTitle;
    private View btnGoLive;
    private View layoutFaceVerification;
    private ProgressBar progressBar;
    private ImageButton btnShare;
    private ImageButton btnClose;

    private ApiInterface apiInterface;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private FaceDetector faceDetector;
    private final AtomicBoolean faceCheckInFlight = new AtomicBoolean(false);
    private boolean faceDetected;
    private int facePassStreak;
    private boolean faceWatching;

    private boolean frontFacing = true;
    private boolean enableCamera = true;
    private boolean enableMic = true;
    private boolean staleStreamCleanupAttempted;
    private boolean launchingPublish;
    private String pendingInviteLink = "";
    private String streamName = "";
    private String streamToken = "";
    private String liveTitle = "";

    private final Runnable faceCheckRunnable = new Runnable() {
        @Override
        public void run() {
            if (!faceWatching || isFinishing() || isDestroyed()) {
                return;
            }
            runFaceCheckOnce();
            mainHandler.postDelayed(this, FACE_CHECK_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_go_live);

        hostView = findViewById(R.id.hostView);
        edtTitle = findViewById(R.id.edtTitle);
        btnGoLive = findViewById(R.id.btnGoLive);
        layoutFaceVerification = findViewById(R.id.layoutFaceVerification);
        progressBar = findViewById(R.id.progressBar);
        btnShare = findViewById(R.id.btnShare);
        btnClose = findViewById(R.id.btnClose);

        View mainView = findViewById(R.id.main);
        View layoutActions = findViewById(R.id.layoutActions);
        View layoutWarning = findViewById(R.id.layoutWarning);

        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, windowInsets) -> {
                Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());

                if (layoutActions != null) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) layoutActions.getLayoutParams();
                    int baseMarginBottom = (int) (28 * v.getResources().getDisplayMetrics().density);
                    lp.bottomMargin = systemBars.bottom + baseMarginBottom;
                    layoutActions.setLayoutParams(lp);
                }

                if (btnClose != null) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) btnClose.getLayoutParams();
                    int baseMarginTop = (int) (16 * v.getResources().getDisplayMetrics().density);
                    lp.topMargin = systemBars.top + baseMarginTop;
                    btnClose.setLayoutParams(lp);
                }

                if (layoutWarning != null) {
                    ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) layoutWarning.getLayoutParams();
                    int baseMarginTop = (int) (50 * v.getResources().getDisplayMetrics().density);
                    lp.topMargin = systemBars.top + baseMarginTop;
                    layoutWarning.setLayoutParams(lp);
                }

                return windowInsets;
            });
        }

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        initFaceDetector();

        ensureZegoEngine();
        bindClicks();
        applyFaceGateUi(false);

        if (hasCameraPermission()) {
            startCameraPreview();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO},
                    REQ_CAMERA);
        }
    }

    private void initFaceDetector() {
        FaceDetectorOptions options = new FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                // Lower min size so a normal selfie face is accepted immediately.
                .setMinFaceSize(0.08f)
                .enableTracking()
                .build();
        faceDetector = FaceDetection.getClient(options);
    }

    private void ensureZegoEngine() {
        try {
            ZEGOSDKManager.getInstance().initSDK(
                    getApplication(),
                    ZEGOSDKKeyCenter.appID,
                    ZEGOSDKKeyCenter.appSign,
                    ZegoScenario.BROADCAST);
        } catch (Exception e) {
            Log.e(TAG, "ensureZegoEngine: " + e.getMessage());
        }
    }

    private void bindClicks() {
        btnClose.setOnClickListener(v -> finish());

        btnShare.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            shareInvite();
        });

        btnGoLive.setOnClickListener(v -> {
            App.preventMultipleClick(v);
            startLive();
        });
    }

    /**
     * Same role as Chobi StartLiveFragment btnGoLive → getStreamName → PrepareToLive.
     */
    private void startLive() {
        if (!faceDetected) {
            Toast.makeText(this, R.string.go_live_face_required, Toast.LENGTH_SHORT).show();
            applyFaceGateUi(false);
            return;
        }
        if (!NetworkReceiver.isConnected()) {
            Toast.makeText(this, R.string.no_internet_connection, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!hasCameraPermission()) {
            Toast.makeText(this, R.string.go_live_camera_permission, Toast.LENGTH_SHORT).show();
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO},
                    REQ_CAMERA);
            return;
        }
        hideSoftKeyboard();
        staleStreamCleanupAttempted = false;
        updateGoLiveButtonState(false);
        showProgress();
        requestStreamName();
    }

    private void requestStreamName() {
        Call<HashMap<String, String>> call = apiInterface.getStreamName(GetSet.getUserId());
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<HashMap<String, String>> call,
                                   @NonNull Response<HashMap<String, String>> response) {
                if (isFinishing()) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    hideProgress();
                    updateGoLiveButtonState();
                    Toast.makeText(GoLiveActivity.this,
                            R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
                    return;
                }
                HashMap<String, String> map = response.body();
                Log.d(TAG, "createstream response: " + map);
                String status = map.get(Constants.TAG_STATUS);
                if (Constants.TAG_TRUE.equals(status)) {
                    liveTitle = edtTitle.getText() != null
                            ? edtTitle.getText().toString().trim()
                            : "";
                    if (TextUtils.isEmpty(liveTitle)) {
                        liveTitle = getString(R.string.go_live_default_title);
                    }
                    streamName = map.get(StreamConstants.TAG_STREAM_NAME);
                    streamToken = map.get(StreamConstants.TAG_STREAM_TOKEN);
                    pendingInviteLink = map.get(StreamConstants.TAG_INVITE_LINK);
                    if (pendingInviteLink == null) {
                        pendingInviteLink = "";
                    }
                    prepareToLive(StreamConstants.TAG_PUBLIC);
                    return;
                }
                if (Constants.TAG_ACCOUNT_BLOCKED.equals(status)) {
                    hideProgress();
                    App.makeToast(getString(R.string.account_deactivated_by_admin));
                    GetSet.reset();
                    SharedPref.clearAll();
                    startActivity(new Intent(GoLiveActivity.this, LoginActivity.class));
                    finish();
                    return;
                }
                String existingStreamName = map.get(StreamConstants.TAG_STREAM_NAME);
                String message = map.get(Constants.TAG_MESSAGE);
                if (!staleStreamCleanupAttempted
                        && shouldRecoverFromStaleStream(message, existingStreamName)) {
                    stopStaleStreamAndRetry(existingStreamName);
                    return;
                }
                hideProgress();
                updateGoLiveButtonState();
                if (!TextUtils.isEmpty(message)) {
                    Toast.makeText(GoLiveActivity.this, message, Toast.LENGTH_SHORT).show();
                } else if (Constants.isInStream) {
                    Toast.makeText(GoLiveActivity.this, R.string.already_in_live, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(GoLiveActivity.this,
                            R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<HashMap<String, String>> call, @NonNull Throwable t) {
                Log.e(TAG, "createstream failed", t);
                if (isFinishing()) {
                    return;
                }
                hideProgress();
                updateGoLiveButtonState();
                Toast.makeText(GoLiveActivity.this,
                        R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean shouldRecoverFromStaleStream(String message, String streamName) {
        if (!TextUtils.isEmpty(streamName)) {
            return true;
        }
        if (!TextUtils.isEmpty(message)) {
            String lower = message.toLowerCase(Locale.US);
            return lower.contains("already") || lower.contains("live");
        }
        return true;
    }

    private void stopStaleStreamAndRetry(String existingName) {
        staleStreamCleanupAttempted = true;
        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        if (!TextUtils.isEmpty(existingName)) {
            map.put(Constants.TAG_NAME, existingName);
        }
        apiInterface.stopStream(map).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NonNull Call<Map<String, String>> call,
                                   @NonNull Response<Map<String, String>> response) {
                Constants.isInStream = false;
                requestStreamName();
            }

            @Override
            public void onFailure(@NonNull Call<Map<String, String>> call, @NonNull Throwable t) {
                Constants.isInStream = false;
                requestStreamName();
            }
        });
    }

    /**
     * Chobi PrepareToLive: stop preview → signInZEGOSDK → open live screen.
     */
    private void prepareToLive(String mode) {
        mainHandler.postDelayed(() -> {
            Log.e(TAG, "PublishFlow: start (mode=" + mode + ")");
            try {
                ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
                if (engine != null) {
                    engine.stopPreview();
                }
            } catch (Exception e) {
                Log.e(TAG, "stopPreview: " + e.getMessage());
            }
            if (hostView != null) {
                try {
                    hostView.stopPreviewOnly();
                } catch (Exception ignored) {
                }
            }
            // Keep process pipeline as passthrough (do not disable — that breaks 2nd-live effects).
            try {
                PkLiveEffectsHelper.clearEffectKeepPipeline();
            } catch (Exception e) {
                Log.e(TAG, "prepareToLive clearEffect: " + e.getMessage());
            }
            if (edtTitle.getText() != null) {
                edtTitle.getText().clear();
            }
            updateGoLiveButtonState();

            signInZEGOSDK(GetSet.getUserId(), GetSet.getName(), (errorCode, message) -> {
                Log.e(TAG, "PrepareToLive: Zego login errorCode:" + errorCode + " , message: " + message);
                if (errorCode == 0 || errorCode == ZEGOSDKManager.ZIM_ALREADY_LOGGED_IN) {
                    if (isFinishing()) {
                        return;
                    }
                    launchingPublish = true;
                    Intent stream = new Intent(GoLiveActivity.this, PkLiveStreamingActivity.class);
                    stream.putExtra(StreamConstants.TAG_TITLE, liveTitle);
                    stream.putExtra(StreamConstants.TAG_STREAM_NAME, streamName);
                    stream.putExtra(StreamConstants.TAG_INVITE_LINK, pendingInviteLink);
                    stream.putExtra(StreamConstants.TAG_STREAM_TOKEN, streamToken);
                    stream.putExtra(StreamConstants.TAG_LENS_FACING, frontFacing ? 0 : 1);
                    stream.putExtra(StreamConstants.TAG_MODE, mode);
                    stream.putExtra("from", "host");
                    stream.putExtra("type", "single");
                    stream.putExtra("cameraStatus", frontFacing);
                    stream.putExtra("publisherName", GetSet.getName());
                    stream.putExtra("host", true);
                    stream.putExtra("liveID", streamName);
                    stream.putExtra("hostId", GetSet.getUserId());
                    stream.putExtra("mode", mode);
                    stream.putExtra("enableCamera", enableCamera);
                    stream.putExtra("enableMic", enableMic);
                    // Fresh instance each live — avoid REORDER_TO_FRONT reusing a torn-down session.
                    stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                    hideProgress();
                    Log.e(TAG, "PublishFlow: startActivity(PkLiveStreaming)");
                    startActivity(stream);
                    finish();
                } else {
                    hideProgress();
                    updateGoLiveButtonState();
                    launchingPublish = false;
                    Toast.makeText(GoLiveActivity.this,
                            TextUtils.isEmpty(message)
                                    ? getString(R.string.something_went_wrong_try_again)
                                    : message,
                            Toast.LENGTH_SHORT).show();
                    startCameraPreview();
                }
            });
        }, PREPARE_DELAY_MS);
    }

    /**
     * Same as Chobi StartLiveFragment.signInZEGOSDK.
     */
    private void signInZEGOSDK(String userID, String userName, ZEGOSDKCallBack callback) {
        if (!TextUtils.isEmpty(userID)) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback);
        } else if (callback != null) {
            callback.onResult(-1, "empty userId");
        }
    }

    private void shareInvite() {
        String link = pendingInviteLink;
        if (TextUtils.isEmpty(link)) {
            String title = edtTitle.getText() != null ? edtTitle.getText().toString().trim() : "";
            link = TextUtils.isEmpty(title) ? getString(R.string.go_live_default_title) : title;
        }
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, link);
        startActivity(Intent.createChooser(share, getString(R.string.go_live_share_chooser)));
    }

    /**
     * Same as Chobi StartLiveFragment.initViews():
     * openCamera + openMicrophone + useFrontCamera + hostView.startPreviewOnly()
     */
    private void startCameraPreview() {
        applyFaceGateUi(false);
        try {
            ensureZegoEngine();
            ZEGOSDKManager sdk = ZEGOSDKManager.getInstance();
            String userId = GetSet.getUserId();
            String userName = GetSet.getName();
            if (!TextUtils.isEmpty(userId)) {
                sdk.expressService.connectUser(userId,
                        TextUtils.isEmpty(userName) ? userId : userName);
            }

            // Same path as PkLiveStreamingActivity normal view:
            // stop → custom process passthrough ON → NO_MIRROR → camera → preview.
            // Disabling custom process makes front-camera preview mirror again.
            try {
                if (hostView != null) {
                    hostView.stopPreviewOnly();
                } else {
                    sdk.expressService.stopPreview();
                }
            } catch (Exception ignored) {
            }
            PkLiveEffectsHelper.clearEffectKeepPipeline();
            PkLiveEffectsHelper.installEnginePipeline(true);
            applyNoMirrorPreview();

            sdk.expressService.openCamera(enableCamera);
            sdk.expressService.openMicrophone(enableMic);
            sdk.expressService.useFrontCamera(frontFacing);
            applyNoMirrorPreview();

            if (hostView == null) {
                Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
                return;
            }
            hostView.post(() -> {
                if (isFinishing() || hostView == null) {
                    return;
                }
                hostView.setScaleY(1f);
                hostView.startPreviewOnly();
                applyNoMirrorPreview();
                // Preview-only often keeps front-camera selfie mirror even with NO_MIRROR.
                // Flip locally so Go Live matches PkLiveStreamingActivity normal view.
                hostView.setScaleX(-1f);
                hostView.postDelayed(() -> {
                    if (isFinishing() || hostView == null) {
                        return;
                    }
                    applyNoMirrorPreview();
                    hostView.setScaleX(-1f);
                }, 300L);
                startFaceWatching();
            });
        } catch (Exception e) {
            Log.e(TAG, "startCameraPreview: " + e.getMessage());
            Toast.makeText(this, R.string.something_went_wrong_try_again, Toast.LENGTH_SHORT).show();
        }
    }

    private void stopCameraPreview() {
        stopFaceWatching();
        try {
            if (hostView != null) {
                hostView.stopPreviewOnly();
            } else {
                ZEGOSDKManager.getInstance().expressService.stopPreview();
            }
        } catch (Exception ignored) {
        }
    }

    /**
     * Match {@link PkLiveStreamingActivity} when Mirror Stream is OFF.
     * Front camera + custom process + {@link ZegoVideoMirrorMode#NO_MIRROR} = normal view.
     */
    private void applyNoMirrorPreview() {
        try {
            ZegoExpressEngine engine = ZegoExpressEngine.getEngine();
            if (engine != null) {
                engine.setVideoMirrorMode(ZegoVideoMirrorMode.NO_MIRROR);
            }
        } catch (Exception e) {
            Log.w(TAG, "applyNoMirrorPreview: " + e.getMessage());
        }
    }

    private void startFaceWatching() {
        faceWatching = true;
        facePassStreak = 0;
        faceDetected = false;
        faceCheckInFlight.set(false);
        mainHandler.removeCallbacks(faceCheckRunnable);
        applyFaceGateUi(false);
        // Start almost immediately so verification UI clears as soon as face is visible.
        mainHandler.postDelayed(faceCheckRunnable, FACE_CHECK_FIRST_DELAY_MS);
    }

    private void stopFaceWatching() {
        faceWatching = false;
        mainHandler.removeCallbacks(faceCheckRunnable);
        faceCheckInFlight.set(false);
    }

    private void runFaceCheckOnce() {
        if (!faceWatching || faceDetector == null || hostView == null) {
            return;
        }
        if (!faceCheckInFlight.compareAndSet(false, true)) {
            return;
        }
        Bitmap frame = null;
        try {
            if (hostView.isAvailable()) {
                frame = hostView.getBitmap();
            }
        } catch (Exception e) {
            Log.w(TAG, "getBitmap: " + e.getMessage());
        }
        if (frame == null || frame.isRecycled() || frame.getWidth() <= 0) {
            faceCheckInFlight.set(false);
            onFaceCheckResult(false);
            return;
        }

        // Downscale for faster ML Kit — full TextureView frames are slow to process.
        final Bitmap bitmap = downscaleForFaceCheck(frame);
        if (bitmap != frame && !frame.isRecycled()) {
            frame.recycle();
        }
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        faceDetector.process(image)
                .addOnSuccessListener(faces -> {
                    boolean ok = hasValidFace(faces, bitmap.getWidth(), bitmap.getHeight());
                    if (!bitmap.isRecycled()) {
                        bitmap.recycle();
                    }
                    faceCheckInFlight.set(false);
                    onFaceCheckResult(ok);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "face detect failed: " + e.getMessage());
                    if (!bitmap.isRecycled()) {
                        bitmap.recycle();
                    }
                    faceCheckInFlight.set(false);
                    onFaceCheckResult(false);
                });
    }

    /** Shrink preview bitmap so face detect returns quickly. */
    private static Bitmap downscaleForFaceCheck(Bitmap src) {
        int w = src.getWidth();
        int h = src.getHeight();
        int maxSide = 480;
        if (w <= maxSide && h <= maxSide) {
            return src;
        }
        float scale = Math.min((float) maxSide / w, (float) maxSide / h);
        int nw = Math.max(1, Math.round(w * scale));
        int nh = Math.max(1, Math.round(h * scale));
        try {
            return Bitmap.createScaledBitmap(src, nw, nh, true);
        } catch (Exception e) {
            return src;
        }
    }

    private boolean hasValidFace(List<Face> faces, int frameW, int frameH) {
        if (faces == null || faces.isEmpty() || frameW <= 0 || frameH <= 0) {
            return false;
        }
        float frameArea = (float) frameW * frameH;
        for (Face face : faces) {
            Rect box = face.getBoundingBox();
            if (box == null || box.width() <= 0 || box.height() <= 0) {
                continue;
            }
            float faceArea = (float) box.width() * box.height();
            if (faceArea / frameArea >= MIN_FACE_AREA_RATIO) {
                return true;
            }
        }
        return false;
    }

    private void onFaceCheckResult(boolean faceOk) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (faceOk) {
            facePassStreak++;
        } else {
            facePassStreak = 0;
        }
        boolean passed = facePassStreak >= FACE_PASS_STREAK_NEEDED;
        if (passed != faceDetected) {
            faceDetected = passed;
            applyFaceGateUi(faceDetected);
            Log.d(TAG, "faceDetected=" + faceDetected);
        } else if (!faceDetected) {
            // Keep overlay visible / button disabled while waiting
            applyFaceGateUi(false);
        }
    }

    /**
     * Face OK → hide scan UI + enable Go Live.
     * No / bad face → show scan UI + disable Go Live.
     */
    private void applyFaceGateUi(boolean faceOk) {
        if (layoutFaceVerification != null) {
            layoutFaceVerification.setVisibility(faceOk ? View.GONE : View.VISIBLE);
        }
        updateGoLiveButtonState();
    }

    private boolean hasCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void showProgress() {
        progressBar.setVisibility(View.VISIBLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        updateGoLiveButtonState(false);
    }

    private void hideProgress() {
        progressBar.setVisibility(View.GONE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        updateGoLiveButtonState();
    }

    private void updateGoLiveButtonState() {
        updateGoLiveButtonState(null);
    }

    private void updateGoLiveButtonState(Boolean forceEnabled) {
        if (btnGoLive == null) {
            return;
        }
        boolean loading = progressBar != null && progressBar.getVisibility() == View.VISIBLE;
        if (!faceDetected || loading) {
            btnGoLive.setBackgroundResource(R.drawable.bg_go_live_btn_disabled);
            btnGoLive.setEnabled(forceEnabled != null ? forceEnabled : false);
            return;
        }
        btnGoLive.setBackgroundResource(R.drawable.btn_bg_primary);
        if (forceEnabled != null) {
            btnGoLive.setEnabled(forceEnabled);
        } else {
            btnGoLive.setEnabled(true);
        }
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQ_CAMERA) {
            return;
        }
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCameraPreview();
        } else {
            Toast.makeText(this, R.string.go_live_camera_permission, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopFaceWatching();
        if (!launchingPublish) {
            stopCameraPreview();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!launchingPublish && hasCameraPermission() && !isFinishing()) {
            startCameraPreview();
        }
    }

    @Override
    protected void onDestroy() {
        stopFaceWatching();
        if (faceDetector != null) {
            try {
                faceDetector.close();
            } catch (Exception ignored) {
            }
            faceDetector = null;
        }
        if (!launchingPublish) {
            stopCameraPreview();
        }
        super.onDestroy();
    }
}
