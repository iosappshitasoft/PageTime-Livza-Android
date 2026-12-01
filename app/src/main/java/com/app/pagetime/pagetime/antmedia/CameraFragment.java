/**
 * This is sample code provided by Wowza Media Systems, LLC.  All sample code is intended to be a reference for the
 * purpose of educating developers, and is not intended to be used in any production environment.
 * <p>
 * IN NO EVENT SHALL WOWZA MEDIA SYSTEMS, LLC BE LIABLE TO YOU OR ANY PARTY FOR DIRECT, INDIRECT, SPECIAL, INCIDENTAL,
 * OR CONSEQUENTIAL DAMAGES, INCLUDING LOST PROFITS, ARISING OUT OF THE USE OF THIS SOFTWARE AND ITS DOCUMENTATION,
 * EVEN IF WOWZA MEDIA SYSTEMS, LLC HAS BEEN ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 * <p>
 * WOWZA MEDIA SYSTEMS, LLC SPECIFICALLY DISCLAIMS ANY WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES
 * OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE. ALL CODE PROVIDED HEREUNDER IS PROVIDED "AS IS".
 * WOWZA MEDIA SYSTEMS, LLC HAS NO OBLIGATION TO PROVIDE MAINTENANCE, SUPPORT, UPDATES, ENHANCEMENTS, OR MODIFICATIONS.
 * <p>
 * © 2015 – 2019 Wowza Media Systems, LLC. All rights reserved.
 */

package com.app.pagetime.pagetime.antmedia;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.hardware.Camera;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.AspectRatio;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GestureDetectorCompat;
import androidx.fragment.app.Fragment;

import com.app.pagetime.BuildConfig;
import com.app.pagetime.R;
import com.app.pagetime.external.avloading.AVLoadingIndicatorView;
import com.app.pagetime.helper.LocaleManager;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.PermissionsUtils;
import com.app.pagetime.pagetime.App;
import com.app.pagetime.pagetime.HashTagActivity;
import com.app.pagetime.pagetime.LoginActivity;
import com.app.pagetime.pagetime.MutualListActivity;
import com.app.pagetime.pagetime.antmedia.config.StreamConstants;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.model.ProfileResponse;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.Logging;
import com.app.pagetime.utils.SharedPref;
import com.app.pagetime.utils.StreamConfigHelper;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.RECORD_AUDIO;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;


public class CameraFragment extends Fragment {

    private static final String TAG = CameraFragment.class.getSimpleName();

    // Gestures are used to toggle the focus modes
    protected GestureDetectorCompat mAutoFocusDetector = null;
    @BindView(R.id.cameraView)
    FrameLayout cameraLay;
    @BindView(R.id.edtTitle)
    EditText edtTitle;
    @BindView(R.id.btnCancelTips)
    ImageView btnCancelTips;
    @BindView(R.id.txtTips)
    TextView txtTips;
    @BindView(R.id.tipsLay)
    RelativeLayout tipsLay;
    @BindView(R.id.parentLay)
    CoordinatorLayout parentLay;
    @BindView(R.id.btnGoLive)
    Button btnGoLive;
    Animation fadeOut, shake;
    @BindView(R.id.previewView)
    PreviewView previewView;
    @BindView(R.id.progress)
    AVLoadingIndicatorView progress;
    @BindView(R.id.btnHashTag)
    FrameLayout btnHashTag;
    @BindView(R.id.iconHashTag)
    ImageView iconHashTag;
    @BindView(R.id.hashTagLay)
    RelativeLayout hashTagLay;
    @BindView(R.id.btnPublic)
    CheckBox btnPublic;
    @BindView(R.id.publicCheckLay)
    RelativeLayout publicCheckLay;
    @BindView(R.id.publicLay)
    RelativeLayout publicLay;
    @BindView(R.id.btnPrivate)
    CheckBox btnPrivate;
    @BindView(R.id.privateLay)
    RelativeLayout privateLay;
    @BindView(R.id.privateCheckLay)
    RelativeLayout privateCheckLay;
    @BindView(R.id.txtPrivate)
    TextView txtPrivate;
    @BindView(R.id.txtHashTagName)
    TextView txtHashTagName;

    private Context context;
    private BottomSheetDialog bottomDialog;
    private LinearLayout frontCameraLay;
    private LinearLayout backCameraLay;
    private ApiInterface apiInterface;
    private AppUtils appUtils;
    private boolean isRequested = false;
    private ExecutorService executor;
    private String streamToken = null;
    private ListenableFuture<ProcessCameraProvider> cameraProviderFuture;
    private List<ProfileResponse> selectedMutual = new ArrayList<>();
    private ArrayList<String> selectedMutualId = new ArrayList<>();
    private ArrayList<String> selectedHashTags = new ArrayList<>();
    private boolean staleStreamCleanupAttempted = false;
    private final Runnable initCameraRunnable = this::initCameraView;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        ViewGroup rootView = (ViewGroup) inflater.inflate(
                R.layout.fragment_camera, container, false);
        ButterKnife.bind(this, rootView);
        appUtils = new AppUtils(context);
        executor = Executors.newSingleThreadExecutor();
        cameraProviderFuture = ProcessCameraProvider.getInstance(context);

        initView(rootView);
        return rootView;
    }

    private void initView(ViewGroup rootView) {
        btnHashTag.setScaleX(LocaleManager.isRTL() ? -1 : 1);
        btnHashTag.setTranslationX(LocaleManager.isRTL() ? -12 : 0);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        params.width = appUtils.dpToPx(context, 20);
        params.height = appUtils.dpToPx(context, 20);
        if (LocaleManager.isRTL()) {
            params.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        } else {
            params.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
        }
        iconHashTag.setLayoutParams(params);

        /*int height = appUtils.getNavigationBarHeight(context);
        height = height - (height / 2);
        btnGoLive.setTranslationY(-height);*/

        CoordinatorLayout.LayoutParams relativeParams = new CoordinatorLayout.LayoutParams(CoordinatorLayout.LayoutParams.MATCH_PARENT, CoordinatorLayout.LayoutParams.WRAP_CONTENT);
        relativeParams.gravity = Gravity.BOTTOM | Gravity.CENTER;
        relativeParams.setMargins(appUtils.dpToPx(context, 30), appUtils.dpToPx(context, 0), appUtils.dpToPx(context, 30), appUtils.dpToPx(context, 10));
        btnGoLive.setLayoutParams(relativeParams);

        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        fadeOut = AnimationUtils.loadAnimation(getActivity(), R.anim.fade_out_fast);
        shake = AnimationUtils.loadAnimation(getActivity(), R.anim.shake);
        setPublicLay();
    }

    private void initCameraView() {
        // Wait for the views to be properly laid out
        previewView.post(new Runnable() {
            @Override
            public void run() {
                // Bind use cases
                bindCameraUseCases();
            }
        });
    }

    private void bindCameraUseCases() {
        Activity activity = getActivity();
        if (activity == null || previewView == null || !isAdded()) {
            return;
        }
        // Get screen metrics used to setup camera for full screen resolution
        DisplayMetrics displayMetrics = new DisplayMetrics();
        activity.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        int screenAspectRatio = aspectRatio(displayMetrics.widthPixels, displayMetrics.heightPixels);
        int rotation = previewView.getDisplay().getRotation();
        // Bind the CameraProvider to the LifeCycleOwner
        CameraSelector cameraSelector = new CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build();

        cameraProviderFuture.addListener(new Runnable() {
            @Override
            public void run() {
                // CameraProvider
                try {
                    ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                    // Preview
                    Preview preview = new Preview.Builder()
                            // We request aspect ratio but no resolution
                            .setTargetAspectRatio(screenAspectRatio)
                            // Set initial target rotation
                            .setTargetRotation(rotation)
                            .build();

                    // Attach the viewfinder's surface provider to preview use case
                    preview.setSurfaceProvider(previewView.createSurfaceProvider());
                    // Must unbind the use-cases before rebinding them
                    cameraProvider.unbindAll();

                    try {
                        // A variable number of use-cases can be passed here -
                        // camera provides access to CameraControl & CameraInfo
                        cameraProvider.bindToLifecycle(CameraFragment.this, cameraSelector, preview);
                    } catch (Exception exception) {
                        Logging.e(TAG, "Use case binding failed: " + exception.getMessage());
                    }

                } catch (ExecutionException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    public void openBottomCameraDialog() {
        if (bottomDialog == null) {
            View bottomSheet = getLayoutInflater().inflate(R.layout.dialog_bottom_camera, null);
            bottomDialog = new BottomSheetDialog(getActivity(), R.style.Bottom_HashTagDialog); // Style here
            bottomDialog.setContentView(bottomSheet);
            bottomSheet.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
            frontCameraLay = bottomSheet.findViewById(R.id.frontCameraLay);
            backCameraLay = bottomSheet.findViewById(R.id.backCameraLay);

            frontCameraLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    frontCameraLay.setEnabled(false);
                    backCameraLay.setEnabled(false);
                    appUtils.pauseExternalAudio();
                    getStreamName(Camera.CameraInfo.CAMERA_FACING_FRONT);
                }
            });

            backCameraLay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    frontCameraLay.setEnabled(false);
                    backCameraLay.setEnabled(false);
                    appUtils.pauseExternalAudio();
                    getStreamName(Camera.CameraInfo.CAMERA_FACING_BACK);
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
                    frontCameraLay.setEnabled(true);
                    backCameraLay.setEnabled(true);
                    btnGoLive.setEnabled(false);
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
                    frontCameraLay.setEnabled(true);
                    backCameraLay.setEnabled(true);
                    btnGoLive.setEnabled(true);
                }
            });
        }

        if (!bottomDialog.isShowing()) {
            bottomDialog.show();
        }
    }

    /**
     * Inflate camera controls and update the UI manually upon config changes to avoid removing
     * and re-adding the view finder from the view hierarchy; this provides a seamless rotation
     * transition on devices that support it.
     * <p>
     * NOTE: The flag is supported starting in Android 8 but there still is a small flash on the
     * screen for devices that run Android 9 or below.
     */
    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        updateCameraUi();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Shut down our background executor
        executor.shutdown();
    }

    /**
     * Method used to re-draw the camera UI controls, called every time configuration changes.
     */
    private void updateCameraUi() {
        // Remove previous UI if any
//        parentLay.removeView(this);

        // In the background, load latest photo taken (if any) for gallery thumbnail
        // We can only change the foreground Drawable using API level 23+ API
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            // Display flash animation to indicate that photo was captured
            parentLay.postDelayed(new Runnable() {
                @Override
                public void run() {
                    parentLay.setForeground(new ColorDrawable(Color.WHITE));
                    parentLay.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            parentLay.setForeground(null);
                        }
                    }, Constants.ANIMATION_FAST_MILLIS);
                }
            }, Constants.ANIMATION_SLOW_MILLIS);
        }
    }

    /**
     * [androidx.camera.core.ImageAnalysisConfig] requires enum value of
     * [androidx.camera.core.AspectRatio]. Currently it has values of 4:3 & 16:9.
     * <p>
     * Detecting the most suitable ratio for dimensions provided in @params by counting absolute
     * of preview ratio to one of the provided values.
     *
     * @param width  - preview width
     * @param height - preview height
     * @return suitable aspect ratio
     */
    private int aspectRatio(int width, int height) {
        int previewRatio = Math.max(width, height) / Math.min(width, height);
        if (Math.abs(previewRatio - AspectRatio.RATIO_4_3) <= Math.abs(previewRatio - AspectRatio.RATIO_16_9)) {
            return AspectRatio.RATIO_4_3;
        }
        return AspectRatio.RATIO_16_9;
    }

    /**
     * Android Activity lifecycle methods
     */
    @Override
    public void onResume() {
        super.onResume();
        if (Constants.isInStream) {
            // Recover if a previous publish attempt exited without clearing the flag.
            Constants.isInStream = false;
        }
        if (checkCameraPermission()) {
            if (previewView != null) {
                previewView.removeCallbacks(initCameraRunnable);
                // Give PublishActivity time to release the camera before rebinding.
                previewView.postDelayed(initCameraRunnable, 250);
            } else {
                initCameraView();
            }
        } else {
            if (!isRequested) {
                isRequested = true;
                requestCameraPermission();
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (previewView != null) {
            previewView.removeCallbacks(initCameraRunnable);
        }
        if (!Constants.isInStream) {
            unBindCamera();
        }
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(context, CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean checkCameraMicroPhonePermission() {
        return ContextCompat.checkSelfPermission(context, CAMERA)
                == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, RECORD_AUDIO)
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

    private void requestCameraPermission() {
        if (ActivityCompat.checkSelfPermission(context,
                CAMERA) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{CAMERA}, Constants.CAMERA_REQUEST_CODE);
        }
    }

    private void requestCameraAndMicroPhonePermission() {
        if (ActivityCompat.checkSelfPermission(context,
                CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{CAMERA, RECORD_AUDIO}, PermissionsUtils.CAMERA_RECORD_PERMISSION_REQUEST_CODE);
        }
    }

    private void requestStreamPermissions() {
        if (ActivityCompat.checkSelfPermission(context,
                CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(context,
                        WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{CAMERA, RECORD_AUDIO, WRITE_EXTERNAL_STORAGE}, Constants.STREAM_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        if (requestCode == Constants.CAMERA_REQUEST_CODE) {
            if (!isPermissionsGranted(permissions)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                            openPermissionDialog(permissions);
                    App.makeToast(getString(R.string.camera_error));
                    Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                    startActivity(i);
                }
            } else {
                initCameraView();
            }
        } else if (requestCode == PermissionsUtils.CAMERA_RECORD_PERMISSION_REQUEST_CODE) {
            if (!isPermissionsGranted(permissions)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                            openPermissionDialog(permissions);
                    App.makeToast(getString(R.string.camera_microphone_permission_error));
                    Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                    startActivity(i);
                }
            } else {
                btnGoLive.performClick();
            }
        } else if (requestCode == Constants.STREAM_REQUEST_CODE) {
            if (!isPermissionsGranted(permissions)) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (shouldShowRequestPermissionRationale(CAMERA) &&
                            shouldShowRequestPermissionRationale(RECORD_AUDIO) &&
                            shouldShowRequestPermissionRationale(WRITE_EXTERNAL_STORAGE)) {
                        requestPermissions(permissions, Constants.STREAM_REQUEST_CODE);
                    } else {
//                            openPermissionDialog(permissions);
                        App.makeToast(getString(R.string.camera_microphone_storage_permission_error));
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                        startActivity(i);
                    }
                }
            } else {
                btnGoLive.performClick();
            }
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

    @OnClick({R.id.btnCancelTips, R.id.btnGoLive, R.id.hashTagLay, R.id.btnHashTag, R.id.publicLay,
            R.id.btnPublic, R.id.privateLay, R.id.btnPrivate})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.btnCancelTips:
                tipsLay.setVisibility(View.GONE);
                tipsLay.startAnimation(fadeOut);
                break;
            case R.id.btnGoLive:
                if (TextUtils.isEmpty(edtTitle.getText().toString().trim())) {
                    tipsLay.setVisibility(View.VISIBLE);
                    tipsLay.startAnimation(shake);
                } else if (!checkCameraMicroPhonePermission()) {
                    requestCameraAndMicroPhonePermission();
                } /*else if (!checkStreamPermissions()) {
                    requestStreamPermissions();
                }*/ else if (!NetworkReceiver.isConnected()) {
                    App.makeToast(context.getString(R.string.no_internet_connection));
                } else if (btnPrivate.isChecked() && selectedMutual.isEmpty()) {
                    App.makeToast(getString(R.string.no_mutual_description));
                } else {
                    AppUtils.hideKeyboard(getActivity());
                    btnGoLive.setEnabled(false);
                    openBottomCameraDialog();
                }

                /*unBindCamera();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = new Intent(context, LiveVideoBroadcasterActivity.class);
                        startActivity(intent);
                    }
                }, 1000);*/
                break;
            case R.id.hashTagLay:
            case R.id.btnHashTag: {
                Intent intent = new Intent(context, HashTagActivity.class);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_PUBLISH);
                intent.putStringArrayListExtra(Constants.TAG_INTENT_DATA, selectedHashTags);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivityForResult(intent, Constants.HASHTAG_REQUEST_CODE);
            }
            break;
            case R.id.publicLay:
            case R.id.btnPublic:
                if (!btnPublic.isChecked()) {
                    btnPublic.setChecked(true);
                    setPublicLay();
                }
                break;
            case R.id.privateLay:
            case R.id.btnPrivate: {
                if (selectedMutual.size() == 0) {
                    btnPrivate.setChecked(false);
                }

                Intent intent = new Intent(context, MutualListActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_PUBLISH);
                intent.putExtra(Constants.TAG_INTENT_DATA, (Serializable) selectedMutual);
                startActivityForResult(intent, Constants.MUTUAL_REQUEST_CODE);
            }
            break;
        }
    }

    private void setPublicLay() {
        publicCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_primary_bg));
        privateCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_white_outline));
        btnPrivate.setChecked(false);
    }

    private void setPrivateLay() {
        privateCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_primary_bg));
        publicCheckLay.setBackground(getResources().getDrawable(R.drawable.circle_white_outline));
        btnPublic.setChecked(false);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.MUTUAL_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                selectedMutual = (List<ProfileResponse>) data.getSerializableExtra(Constants.TAG_INTENT_DATA);
                StringBuilder builder = new StringBuilder();
                selectedMutualId = new ArrayList<>();
                for (ProfileResponse profileResponse : selectedMutual) {
                    selectedMutualId.add(profileResponse.getUserId());
                    builder.append(profileResponse.getName());
                    builder.append(",");
                }
                if (builder.length() > 0) {
                    builder.deleteCharAt(builder.length() - 1);
                }
                txtPrivate.setText(builder.toString());
                btnPrivate.setChecked(true);
                setPrivateLay();
            }
        } else if (requestCode == Constants.HASHTAG_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                selectedHashTags = data.getStringArrayListExtra(Constants.TAG_INTENT_DATA);
                txtHashTagName.setText(TextUtils.join(",", selectedHashTags));
            }
        } else if (requestCode == Constants.PUBLISH_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                selectedHashTags = new ArrayList<>();
                selectedMutual = new ArrayList<>();
                selectedMutualId = new ArrayList<>();
                edtTitle.setText("");
                txtHashTagName.setText("");
                txtPrivate.setText("");
                btnPublic.setChecked(true);
                setPublicLay();
            }
        }
    }

    private void getStreamName(int lensFacing) {
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection));
            resetCameraSelectionUi();
            return;
        }
        if (TextUtils.isEmpty(GetSet.getUserId())) {
            handleStreamSetupFailure(getString(R.string.something_went_wrong_try_again));
            return;
        }
        staleStreamCleanupAttempted = false;
        showProgress();
        StreamConfigHelper.ensureStreamConfig(context, success -> {
            if (!isAdded()) {
                return;
            }
            hideProgress();
            if (!success) {
                handleStreamSetupFailure(getString(R.string.something_went_wrong_try_again));
                return;
            }
            startStreamCreation(lensFacing);
        });
    }

    private void startStreamCreation(int lensFacing) {
        if (!NetworkReceiver.isConnected()) {
            handleStreamSetupFailure(getString(R.string.no_internet_connection));
            return;
        }
        btnGoLive.setEnabled(false);
        showProgress();
        requestStreamName(lensFacing);
    }

    private void requestStreamName(int lensFacing) {
        if (!isAdded()) {
            return;
        }
        Call<HashMap<String, String>> call = apiInterface.getStreamName(GetSet.getUserId());
        call.enqueue(new Callback<HashMap<String, String>>() {
            @Override
            public void onResponse(Call<HashMap<String, String>> call, Response<HashMap<String, String>> response) {
                if (!isAdded()) {
                    return;
                }
                hideProgress();
                if (response.isSuccessful() && response.body() != null) {
                    HashMap<String, String> map = response.body();
                    Log.d(TAG, "createstream response: " + map);
                    String status = map.get(Constants.TAG_STATUS);
                    if (Constants.TAG_TRUE.equals(status)) {
                        launchPublishActivity(lensFacing, map);
                        return;
                    }
                    if (Constants.TAG_ACCOUNT_BLOCKED.equals(status)) {
                        App.makeToast(getString(R.string.account_deactivated_by_admin));
                        GetSet.reset();
                        SharedPref.clearAll();
                        Intent intent = new Intent(context, LoginActivity.class);
                        startActivity(intent);
                        if (getActivity() != null) {
                            getActivity().finish();
                        }
                        dismissCameraDialog();
                        return;
                    }
                    String existingStreamName = map.get(StreamConstants.TAG_STREAM_NAME);
                    String message = map.get(Constants.TAG_MESSAGE);
                    if (!staleStreamCleanupAttempted
                            && shouldRecoverFromStaleStream(message, existingStreamName)) {
                        stopStaleStreamAndRetry(existingStreamName, lensFacing);
                        return;
                    }
                    if (!TextUtils.isEmpty(message)) {
                        handleStreamSetupFailure(message);
                    } else if (Constants.isInStream) {
                        handleStreamSetupFailure(getString(R.string.already_in_live));
                    } else {
                        handleStreamSetupFailure(getString(R.string.something_went_wrong_try_again));
                    }
                } else {
                    Log.e(TAG, "createstream HTTP error: " + response.code());
                    handleStreamSetupFailure(getString(R.string.something_went_wrong_try_again));
                }
            }

            @Override
            public void onFailure(Call<HashMap<String, String>> call, Throwable t) {
                Log.e(TAG, "createstream failed", t);
                if (!isAdded()) {
                    return;
                }
                hideProgress();
                handleStreamSetupFailure(getString(R.string.something_went_wrong_try_again));
            }
        });
    }

    private boolean shouldRecoverFromStaleStream(String message, String streamName) {
        if (!TextUtils.isEmpty(streamName)) {
            return true;
        }
        if (!TextUtils.isEmpty(message)) {
            String lowerMessage = message.toLowerCase(Locale.US);
            return lowerMessage.contains("already") || lowerMessage.contains("live");
        }
        // False status with no message often means a leftover session after ANR or force-close.
        return true;
    }

    private void stopStaleStreamAndRetry(String streamName, int lensFacing) {
        staleStreamCleanupAttempted = true;
        showProgress();
        Map<String, String> map = new HashMap<>();
        map.put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId());
        if (!TextUtils.isEmpty(streamName)) {
            map.put(Constants.TAG_NAME, streamName);
        }
        apiInterface.stopStream(map).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (!isAdded()) {
                    return;
                }
                Constants.isInStream = false;
                requestStreamName(lensFacing);
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Log.e(TAG, "stopStaleStream failed", t);
                if (!isAdded()) {
                    return;
                }
                Constants.isInStream = false;
                requestStreamName(lensFacing);
            }
        });
    }

    private void launchPublishActivity(int lensFacing, HashMap<String, String> map) {
        Intent stream = new Intent(context, PublishActivity.class);
        stream.putExtra(StreamConstants.TAG_TITLE, edtTitle.getText().toString().trim());
        stream.putExtra(StreamConstants.TAG_STREAM_NAME, map.get(StreamConstants.TAG_STREAM_NAME));
        stream.putExtra(StreamConstants.TAG_INVITE_LINK, map.get(StreamConstants.TAG_INVITE_LINK));
        stream.putExtra(StreamConstants.TAG_STREAM_TOKEN, map.get(StreamConstants.TAG_STREAM_TOKEN));
        stream.putExtra(StreamConstants.TAG_LENS_FACING, lensFacing);
        stream.putStringArrayListExtra(StreamConstants.TAG_HASHTAGS, selectedHashTags);
        stream.putExtra(StreamConstants.TAG_MODE, btnPublic.isChecked() ? StreamConstants.TAG_PUBLIC :
                StreamConstants.TAG_PRIVATE);
        if (btnPrivate.isChecked()) {
            stream.putStringArrayListExtra(StreamConstants.TAG_GROUP_MEMBERS_ID, selectedMutualId);
            stream.putExtra(StreamConstants.TAG_GROUP_MEMBERS, (Serializable) selectedMutual);
        }
        stream.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);

        unBindCamera(() -> {
            if (!isAdded() || getActivity() == null) {
                return;
            }
            edtTitle.getText().clear();
            resetCameraSelectionUi();
            dismissCameraDialog();
            startActivityForResult(stream, Constants.PUBLISH_REQUEST_CODE);
        });
    }

    private void handleStreamSetupFailure(@Nullable String message) {
        if (!TextUtils.isEmpty(message)) {
            App.makeToast(message);
        }
        resetCameraSelectionUi();
        dismissCameraDialog();
        initCameraView();
    }

    private void resetCameraSelectionUi() {
        btnGoLive.setEnabled(true);
        if (frontCameraLay != null) {
            frontCameraLay.setEnabled(true);
        }
        if (backCameraLay != null) {
            backCameraLay.setEnabled(true);
        }
    }

    private void dismissCameraDialog() {
        if (bottomDialog != null && bottomDialog.isShowing()) {
            bottomDialog.dismiss();
        }
    }

    public void unBindCamera() {
        unBindCamera(null);
    }

    private void unBindCamera(@Nullable Runnable onComplete) {
        if (cameraProviderFuture == null || context == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                cameraProvider.unbindAll();
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "unBindCamera failed", e);
            }
            if (onComplete != null) {
                Activity activity = getActivity();
                if (activity != null) {
                    activity.runOnUiThread(onComplete);
                }
            }
        }, ContextCompat.getMainExecutor(context));
    }

    public void showProgress() {
        Activity activity = getActivity();
        if (activity == null || progress == null) {
            return;
        }
        progress.setVisibility(View.VISIBLE);
        activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }


    public void hideProgress() {
        Activity activity = getActivity();
        if (activity == null || progress == null) {
            return;
        }
        progress.setVisibility(View.GONE);
        activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }
}