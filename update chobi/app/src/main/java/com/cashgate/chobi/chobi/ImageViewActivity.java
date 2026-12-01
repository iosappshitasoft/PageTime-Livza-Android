package com.cashgate.chobi.chobi;

import static android.Manifest.permission.CAMERA;
import static android.Manifest.permission.WRITE_EXTERNAL_STORAGE;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;

import com.airbnb.lottie.LottieAnimationView;
import com.cashgate.chobi.external.ImagePicker;
import com.cashgate.chobi.helper.OnSwipeTouchListener;
import com.cashgate.chobi.utils.AppUtils;
import com.cashgate.chobi.utils.Constants;
import com.cashgate.chobi.utils.FileUtil;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.utils.api.ApiClient;
import com.cashgate.chobi.utils.api.ApiInterface;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.cashgate.chobi.BuildConfig;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.NetworkReceiver;

import com.cashgate.chobi.helper.PermissionsUtils;
import com.cashgate.chobi.helper.StorageUtils;
import com.cashgate.chobi.model.GetSet;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import es.dmoral.toasty.Toasty;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import timber.log.Timber;
import android.media.MediaPlayer;
import android.animation.ObjectAnimator;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.android.material.slider.RangeSlider;
import com.arthenica.ffmpegkit.FFmpegKit;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.view.ViewTreeObserver;

@SuppressLint("NonConstantResourceId")
public class ImageViewActivity extends BaseFragmentActivity {
    private static final String TAG = ImageViewActivity.class.getSimpleName();

    private static final int REQUEST_CODE_PICK_IMAGE = 100;
    private static final int REQUEST_CODE_TRIM_AUDIO = 2001;

    ImageView imageView;
    LottieAnimationView lottieImage;
    ShimmerFrameLayout shimmerLayout;
    LinearLayout bottomLay;
    LinearLayout audioTopBar;
    LinearLayout audioBottomContainer;
    ProgressBar progressBar;
    ImageButton btnClose;
    FrameLayout parentLay;
    TextView txtChangePhoto;
    TextView txtAudioStatus;
    android.widget.Button btnChooseAudio;
    android.widget.Button btnPlayAudio;
    android.widget.Button pickAudioBottom;
    ImageView waveformImage;
    TextView txtAudioStart;
    TextView txtAudioEnd;
    RangeSlider audioRangeSlider;
    android.widget.Button btnApplyTrim;

    private ApiInterface apiInterface;
    int resultCode = 0;
    private RequestOptions profileImageRequest;
    StorageUtils storageUtils;
    String from;
    private String imagePath;
    private Uri imageUri;

    private File currentPhotoFile;
    private Uri mCurrentPhotoUri;

    private MediaPlayer audioPlayer;
    private String trimmedAudioPath;
    private ObjectAnimator waveformAnimator;
    private android.os.Handler timeHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable timeUpdater;
    private int selectedStartMs = 0;
    private int selectedEndMs = 0;
    private ActivityResultLauncher<String[]> audioPickerLauncher;
    private Runnable waveformUpdater;
    private int waveformPhase = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //     overridePendingTransition(R.anim.anim_slide_up, R.anim.anim_stay);
        setContentView(R.layout.activity_image_view);
        apiInterface = ApiClient.INSTANCE.getClient(this).create(ApiInterface.class);
        storageUtils = StorageUtils.getInstance(this);
        from = getIntent().getStringExtra(Constants.TAG_FROM);
        if (getIntent().hasExtra(Constants.TAG_USER_IMAGE)) {
            imagePath = getIntent().getExtras().getString(Constants.TAG_USER_IMAGE);
        } else {
            imageUri = getIntent().getData();
        }
        findViews();
        initClickListeners();

        /*profileImageRequest = new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.default_profile_image)
                .error(R.drawable.default_profile_image)
                .dontAnimate();*/

        Timber.d("onCreate: %s", imagePath);
        if (from.equals(Constants.TAG_PROFILE)) {
            shimmerLayout.startShimmer();
            initListeners();
        } else {
            bottomLay.setVisibility(View.GONE);
        }

        if (from.equals(Constants.TAG_SENT) || from.equals(Constants.TAG_RECEIVED)
                || from.equals(Constants.TAG_MESSAGE)) {
            Glide.with(getApplicationContext())
                    .load(!TextUtils.isEmpty(imagePath) ? imagePath : imageUri != null ? imageUri : R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            imageView.setImageDrawable(resource);
                            return false;
                        }
                    })
                    .into(imageView);

        } else {
            Glide.with(getApplicationContext())
                    /*.load(  image)*/
                    .load(imagePath)
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                            imageView.setImageDrawable(resource);
                            return false;
                        }
                    })
                    // .apply(profileImageRequest)
                    .into(imageView);
        }

        SlidrConfig config = new SlidrConfig.Builder()
                .primaryColor(getResources().getColor(R.color.colorBlack))
                .secondaryColor(getResources().getColor(R.color.colorBlack))
                .position(SlidrPosition.TOP)
                .velocityThreshold(2400)
                .distanceThreshold(0.25f)
                .build();
        Slidr.attach(this, config);

    }

    private void findViews() {
        imageView = findViewById(R.id.imageView);
        lottieImage = findViewById(R.id.lottieImage);
        shimmerLayout = findViewById(R.id.shimmerLayout);
        bottomLay = findViewById(R.id.bottomLay);
        audioTopBar = findViewById(R.id.audioTopBar);
        audioBottomContainer = findViewById(R.id.audioBottomContainer);
        progressBar = findViewById(R.id.progressBar);
        btnClose = findViewById(R.id.btnClose);
        parentLay = findViewById(R.id.parentLay);
        txtChangePhoto = findViewById(R.id.txtChangePhoto);
        txtAudioStatus = findViewById(R.id.txtAudioStatus);
        btnChooseAudio = findViewById(R.id.btnChooseAudio);
        btnPlayAudio = findViewById(R.id.btnPlayAudio);
        pickAudioBottom = findViewById(R.id.pickAudioBottom);
        waveformImage = findViewById(R.id.waveformImage);
        txtAudioStart = findViewById(R.id.txtAudioStart);
        txtAudioEnd = findViewById(R.id.txtAudioEnd);
        audioRangeSlider = findViewById(R.id.audioRangeSlider);
        btnApplyTrim = findViewById(R.id.btnApplyTrim);

        audioPickerLauncher = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) {
                onAudioPicked(uri);
            }
        });
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initListeners() {
        parentLay.setOnTouchListener(new OnSwipeTouchListener(this) {
            @Override
            public void onSwipeUp() {
                if (ActivityCompat.checkSelfPermission(getApplicationContext(),
                        CAMERA) != PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(getApplicationContext(),
                                WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(ImageViewActivity.this, new String[]{CAMERA,
                                    WRITE_EXTERNAL_STORAGE},
                            Constants.CAMERA_REQUEST_CODE);
                } else {
//                    ImagePicker.pickImage(ImageViewActivity.this);
                    pickImage();
                }
            }
        });
    }

    private void initClickListeners() {
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        btnChooseAudio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                audioPickerLauncher.launch(new String[]{"audio/*"});
            }
        });

        btnPlayAudio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePlayAudio();
            }
        });

        pickAudioBottom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                audioPickerLauncher.launch(new String[]{"audio/*"});
            }
        });

        btnApplyTrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyTrim();
            }
        });
    }

    private void pickImage() {

        View contentView = getLayoutInflater().inflate(R.layout.bottom_sheet_image_pick_options, findViewById(R.id.parentLay), false);
        BottomSheetDialog pickerOptionsSheet = new BottomSheetDialog(this, R.style.SimpleBottomDialog);
        pickerOptionsSheet.setCanceledOnTouchOutside(true);
        pickerOptionsSheet.setContentView(contentView);
        pickerOptionsSheet.setDismissWithAnimation(true);

        View layoutCamera = contentView.findViewById(R.id.container_camera_option);
        View layoutGallery = contentView.findViewById(R.id.container_gallery_option);

        layoutCamera.setOnClickListener(v -> {
            Intent captureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            captureIntent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);

            if (captureIntent.resolveActivity(getPackageManager()) != null) {
                // Create the File where the photo should go
                File photoFile = null;
                try {
                    currentPhotoFile = FileUtil.createImageFile(this);
                    photoFile = currentPhotoFile;
                } catch (IOException ex) {
                    // Error occurred while creating the File
                    Timber.e(ex);
                }
                // Continue only if the File was successfully created
                if (photoFile != null) {
                    mCurrentPhotoUri = FileProvider.getUriForFile(this,
                            getString(R.string.file_provider_authority),
                            photoFile);
                    captureIntent.putExtra(MediaStore.EXTRA_OUTPUT, mCurrentPhotoUri);
                    startActivityForResult(captureIntent, REQUEST_CODE_PICK_IMAGE);
                }
            }
            pickerOptionsSheet.dismiss();
        });
        layoutGallery.setOnClickListener(v -> {
            Uri collection = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    ? MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            Intent pickIntent = new Intent(Intent.ACTION_PICK);
            pickIntent.setDataAndType(collection, "image/*");
            Intent chooserIntent = Intent.createChooser(pickIntent, "Select a picture");
            if (chooserIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(chooserIntent, REQUEST_CODE_PICK_IMAGE);
            }

            /*Intent pickIntent = new Intent(Intent.ACTION_GET_CONTENT);
            pickIntent.setDataAndType(collection, "image/jpeg");
            pickIntent.addCategory(Intent.CATEGORY_OPENABLE);
            Intent chooserIntent = Intent.createChooser(pickIntent, "Select a picture");
            if (chooserIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(chooserIntent, REQUEST_CODE_PICK_IMAGE);
            }*/

            pickerOptionsSheet.dismiss();
        });

        pickerOptionsSheet.show();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ( requestCode == 234) {
            if (resultCode == -1 ){
                try {
                    InputStream imageStream = ImagePicker.getInputStreamFromResult(this, requestCode, resultCode, data);
                    uploadImage(AppUtils.getBytes(imageStream));
                    String filePath = ImagePicker.getImagePathFromResult(getApplicationContext(), requestCode, resultCode, data);
                    Glide.with(getApplicationContext())
                            .load(filePath)
                            .listener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {
                                    imageView.setImageDrawable(resource);
                                    return false;
                                }
                            })
                            //  .apply(profileImageRequest)
                            .into(imageView);
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        }

        else if (requestCode == REQUEST_CODE_PICK_IMAGE) {
            if (resultCode == RESULT_OK) {
                boolean isCamera = (data == null
                        || data.getData() == null);
                Uri imageUri = null;
                String fileName = getString(R.string.app_name) + System.currentTimeMillis() + Constants.IMAGE_EXTENSION;
                if (isCamera) {     /** CAMERA **/
                    imageUri = storageUtils.saveToSDCard(FileUtil.decodeBitmap(this,
                            mCurrentPhotoUri), Constants.TAG_TEMP, fileName);

                    //deleteFileForUri(mCurrentPhotoUri);
                    mCurrentPhotoUri = null;
                    Timber.d("Picked: %s fromCamera: %s", imageUri, true);
                } else {            /** ALBUM **/
                    String mimeType = getContentResolver().getType(data.getData());
                    if (mimeType != null && mimeType.startsWith("image")) {

                        imageUri = storageUtils.saveToSDCard(FileUtil.decodeBitmap(this,
                                data.getData()), Constants.TAG_TEMP, fileName);

                        Timber.d("Picked: %s", imageUri);
                    } else {
                        Toasty.info(this
                                , "Videos are not supported yet").show();
                        return;
                    }
                }

                if (imageUri != null) {
                    try {
                        ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(imageUri, "r");

                        InputStream imageStream = new FileInputStream(pfd.getFileDescriptor());
                        uploadImage(AppUtils.getBytes(imageStream));
                        Glide.with(imageView)
                                .load(imageUri)
                                .into(imageView);

                    } catch (Exception e) {
                        Timber.e(e);
                        Toasty.error(this, R.string.something_went_wrong).show();
                    }
                    /**
                     * The image is working fine without a compression.
                     */
                    /*Runnable compressionTask = new ImageCompressionTask(getContext()
                    , imageUri,
                            outUri -> {
                                try {
                                    ParcelFileDescriptor pfd = getContentResolver().openFileDescriptor(outUri, "r");
                                    byte[] imageBytes = ByteStreams.toByteArray(new FileInputStream(pfd.getFileDescriptor()));
                                    JSONObject jsonObject = updateDB(Constants.TAG_IMAGE, fileName, fileName, thumbnail, Constants.TAG_SENDING);
                                    uploadChatImage(imageBytes, fileName, thumbnail, jsonObject);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                    Toasty.error(getContext()
                                    , R.string.something_went_wrong).show();
                                }
                            });
                    mExecutorService.execute(compressionTask);*/

                    /*@SuppressLint("StaticFieldLeak")
                    ImageCompression imageComimageCompressionpression = new ImageCompression(ChatActivity.getContext()
                    ) {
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
            }
        }

        else if (requestCode == REQUEST_CODE_TRIM_AUDIO) {
            if (resultCode == RESULT_OK && data != null) {
                String path = data.getStringExtra("trimmed_audio_path");
                if (path != null) {
                    trimmedAudioPath = path;
                    txtAudioStatus.setText("Audio selected");
                    prepareAudioPlayer(path);
                    // show waveform area and hide bottom pick button
                    waveformImage.setVisibility(View.VISIBLE);
                    pickAudioBottom.setVisibility(View.GONE);
                }
            }
        }
    }

    private void uploadImage(byte[] imageBytes) {
        lottieImage.setVisibility(View.GONE);
        txtChangePhoto.setText(R.string.uploading);
        showLoading();
        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageBytes);
        MultipartBody.Part body = MultipartBody.Part.createFormData(Constants.TAG_PROFILE_IMAGE, "image.jpg", requestFile);
        RequestBody userid = RequestBody.create(MediaType.parse("multipart/form-data"), GetSet.getUserId());
        Call<Map<String, String>> call3 = apiInterface.uploadProfileImage(body, userid);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(@NotNull Call<Map<String, String>> call, @NotNull Response<Map<String, String>> response) {
                if (response.isSuccessful()&&response.body()!=null) {
                    Map<String, String> data = response.body();
                    hideLoading();
                    resultCode = -1;
                    if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {

                        GetSet.setUserImage(Constants.USER_IMAGE_URL + data.get(Constants.TAG_USER_IMAGE));
//                    com.cashgate.chobi.addon.livestream.external.utils.GetSet.setImageUrl(data.get(Constants.TAG_USER_IMAGE));

                        Timber.d("getUserImage: %s", GetSet.getUserImage());
                        Timber.d("getUserImage data: %s", data.get(Constants.TAG_USER_IMAGE));
                        SharedPref.putString(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                        txtChangePhoto.setText(R.string.profile_image_updated);
                        new Handler().postDelayed(() -> onBackPressed(), 500);
                    }
                }

            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                call.cancel();
                hideLoading();
                txtChangePhoto.setText(R.string.swipe_change_photo);
                lottieImage.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String @NotNull [] permissions, int @NotNull [] grantResults) {
        switch (requestCode) {
            case Constants.CAMERA_REQUEST_CODE:
                boolean permissionGranted = true;
                for (String permission : permissions) {
                    if (ActivityCompat.checkSelfPermission(getApplicationContext(), permission) != PackageManager.PERMISSION_GRANTED) {
                        permissionGranted = false;
                        break;
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                    if (PermissionsUtils.checkStoragePermissionEditprofile(ImageViewActivity.this)) {
                        pickImage();
                    }else{
                        App.makeToast(getString(R.string.need_chat_permission_to_access));
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                        startActivity(i);
                    }
                }else{
                    if (permissionGranted) {
//                    ImagePicker.pickImage(this, "Select your image:");
                        pickImage();
                    } else {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            if (shouldShowRequestPermissionRationale(CAMERA) &&
                                    shouldShowRequestPermissionRationale(WRITE_EXTERNAL_STORAGE)) {
                                requestPermissions(permissions, Constants.CAMERA_REQUEST_CODE);
                            } else {
                                App.makeToast(getString(R.string.camera_storage_error));
                                Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                                startActivity(i);
                            }
                        }
                    }
                }

                break;
        }
    }

    @Override
    public void onBackPressed() {
        setResult(resultCode);
        super.onBackPressed();
        // overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_down);
        overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out);
    }


    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    public void hideLoading() {
        progressBar.setVisibility(View.GONE);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }

    private void prepareAudioPlayer(String path) {
        releaseAudioPlayer();
        try {
            audioPlayer = new MediaPlayer();
            audioPlayer.setDataSource(path);
            audioPlayer.setOnCompletionListener(mp -> {
                btnPlayAudio.setText("Play");
                stopWaveformAnimation();
            });
            audioPlayer.prepare();
            btnPlayAudio.setEnabled(true);
            // ensure UI reflects selected audio
            waveformImage.setVisibility(View.VISIBLE);
            pickAudioBottom.setVisibility(View.GONE);
            // update end timing and start auto-play
            int duration = audioPlayer.getDuration();
            txtAudioEnd.setText(formatTimeMs(duration));
            txtAudioStart.setText(formatTimeMs(0));
            // configure range slider
            audioRangeSlider.setValueFrom(0f);
            audioRangeSlider.setValueTo((float) duration);
            audioRangeSlider.setValues(0f, (float) duration);
            audioRangeSlider.setStepSize(0f);
            audioRangeSlider.setVisibility(View.VISIBLE);
            btnApplyTrim.setVisibility(View.VISIBLE);
            selectedStartMs = 0;
            selectedEndMs = duration;
            audioRangeSlider.addOnChangeListener(new RangeSlider.OnChangeListener() {
                @Override
                public void onValueChange(RangeSlider slider, float value, boolean fromUser) {
                    if (fromUser) {
                        java.util.List<Float> vals = slider.getValues();
                        selectedStartMs = Math.max(0, Math.round(vals.get(0)));
                        selectedEndMs = Math.max(selectedStartMs + 200, Math.round(vals.get(1))); // enforce minimal duration
                        txtAudioStart.setText(formatTimeMs(selectedStartMs));
                        txtAudioEnd.setText(formatTimeMs(selectedEndMs));
                        // if current position is out of range, seek inside
                        try {
                            if (audioPlayer != null) {
                                int pos = audioPlayer.getCurrentPosition();
                                if (pos < selectedStartMs || pos > selectedEndMs) {
                                    audioPlayer.seekTo(selectedStartMs);
                                }
                            }
                        } catch (Exception ignore) {}
                    }
                }
            });
            // render waveform graphic
            renderWaveform(trimmedAudioPath);
            audioPlayer.start();
            btnPlayAudio.setText("Pause");
            startWaveformAnimation();
            startTimeUpdater();
        } catch (Exception e) {
            Timber.e(e);
            btnPlayAudio.setEnabled(false);
            waveformImage.setVisibility(View.GONE);
            pickAudioBottom.setVisibility(View.VISIBLE);
            audioRangeSlider.setVisibility(View.GONE);
            btnApplyTrim.setVisibility(View.GONE);
        }
    }

    private void togglePlayAudio() {
        if (audioPlayer == null) return;
        try {
            if (audioPlayer.isPlaying()) {
                audioPlayer.pause();
                btnPlayAudio.setText("Play");
                stopWaveformAnimation();
            } else {
                try { audioPlayer.seekTo(selectedStartMs); } catch (Exception ignore) {}
                audioPlayer.start();
                btnPlayAudio.setText("Pause");
                startWaveformAnimation();
                startTimeUpdater();
            }
        } catch (Exception e) {
            Timber.e(e);
        }
    }

    private void releaseAudioPlayer() {
        if (audioPlayer != null) {
            try { audioPlayer.stop(); } catch (Exception ignore) {}
            try { audioPlayer.release(); } catch (Exception ignore) {}
            audioPlayer = null;
        }
        stopWaveformAnimation();
        if (timeUpdater != null) {
            timeHandler.removeCallbacks(timeUpdater);
            timeUpdater = null;
        }
    }

    private void startWaveformAnimation() {
        // Animate inside waveform by redrawing with a phase shift
        if (waveformUpdater != null) return;
        waveformUpdater = new Runnable() {
            @Override
            public void run() {
                if (audioPlayer != null && audioPlayer.isPlaying()) {
                    waveformPhase++;
                    renderWaveformAnimated(trimmedAudioPath, waveformPhase);
                    timeHandler.postDelayed(this, 120);
                } else {
                    waveformUpdater = null;
                }
            }
        };
        timeHandler.post(waveformUpdater);
    }

    private void stopWaveformAnimation() {
        if (waveformAnimator != null) { waveformAnimator.cancel(); waveformAnimator = null; }
        if (waveformUpdater != null) { timeHandler.removeCallbacks(waveformUpdater); waveformUpdater = null; }
    }

    private void startTimeUpdater() {
        if (timeUpdater != null) return;
        timeUpdater = new Runnable() {
            @Override
            public void run() {
                if (audioPlayer != null) {
                    try {
                        int pos = audioPlayer.getCurrentPosition();
                        if (pos >= selectedEndMs && audioPlayer.isPlaying()) {
                            audioPlayer.seekTo(selectedStartMs);
                        }
                        if (audioPlayer.isPlaying()) {
                            timeHandler.postDelayed(this, 250);
                        } else {
                            timeUpdater = null;
                        }
                    } catch (Exception e) {
                        timeUpdater = null;
                    }
                } else {
                    timeUpdater = null;
                }
            }
        };
        timeHandler.post(timeUpdater);
    }

    private String formatTimeMs(int ms) {
        int totalSeconds = ms / 1000;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(java.util.Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    private void applyTrim() {
        if (trimmedAudioPath == null) return;
        showLoading();
        final String inPath = trimmedAudioPath;
        final int start = selectedStartMs;
        final int end = selectedEndMs;
        final double startSec = start / 1000.0;
        final double durationSec = Math.max(0.2, (end - start) / 1000.0);
        final java.io.File outFile = new java.io.File(getCacheDir(), "trimmed_" + System.currentTimeMillis() + ".mp3");
        final String outPath = outFile.getAbsolutePath();
        new Thread(new Runnable() {
            @Override
            public void run() {
                String cmd = "-ss " + startSec + " -t " + durationSec + " -i \"" + inPath + "\" -c copy \"" + outPath + "\"";
                com.arthenica.ffmpegkit.ReturnCode rc = FFmpegKit.execute(cmd).getReturnCode();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        hideLoading();
                        if (rc != null && rc.isValueSuccess()) {
                            trimmedAudioPath = outPath;
                            prepareAudioPlayer(outPath);
                            renderWaveform(outPath);
                        } else {
                            App.makeToast("Trim failed");
                        }
                    }
                });
            }
        }).start();
    }

    private void onAudioPicked(android.net.Uri uri) {
        try {
            java.io.File file = copyUriToFile(uri);
            if (file != null) {
                trimmedAudioPath = file.getAbsolutePath();
                txtAudioStatus.setText("Audio selected");
                prepareAudioPlayer(trimmedAudioPath);
                renderWaveform(trimmedAudioPath);
            } else {
                App.makeToast("Failed to load audio");
            }
        } catch (Exception e) {
            Timber.e(e);
            App.makeToast("Failed to load audio");
        }
    }

    private java.io.File copyUriToFile(android.net.Uri uri) {
        try {
            String name = queryFileName(uri);
            if (name == null) name = "audio_" + System.currentTimeMillis();
            java.io.File outFile = new java.io.File(getCacheDir(), name);
            java.io.InputStream in = getContentResolver().openInputStream(uri);
            java.io.FileOutputStream out = new java.io.FileOutputStream(outFile);
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            in.close();
            out.close();
            return outFile;
        } catch (Exception e) {
            Timber.e(e);
            return null;
        }
    }

    private String queryFileName(android.net.Uri uri) {
        String name = null;
        android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
            if (cursor.moveToFirst() && nameIndex >= 0) name = cursor.getString(nameIndex);
            cursor.close();
        }
        return name;
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(), parentLay, NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        releaseAudioPlayer();
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, parentLay, isConnected);
    }

    private void renderWaveform(final String path) {
        if (path == null) return;
        waveformImage.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                waveformImage.getViewTreeObserver().removeOnPreDrawListener(this);
                final int w = Math.max(1, waveformImage.getWidth());
                final int h = Math.max(1, waveformImage.getHeight());
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        final Bitmap bmp = generateWaveformBitmap(path, w, h);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                waveformImage.setImageBitmap(bmp);
                            }
                        });
                    }
                }).start();
                return true;
            }
        });
    }

    private void renderWaveformAnimated(final String path, final int phaseTicks) {
        if (path == null) return;
        final int w = Math.max(1, waveformImage.getWidth());
        final int h = Math.max(1, waveformImage.getHeight());
        if (w == 1 || h == 1) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Bitmap bmp = generateWaveformBitmap(path, w, h, phaseTicks * 0.5);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        waveformImage.setImageBitmap(bmp);
                    }
                });
            }
        }).start();
    }

    private Bitmap generateWaveformBitmap(String path, int width, int height) {
        return generateWaveformBitmap(path, width, height, 0.0);
    }

    private Bitmap generateWaveformBitmap(String path, int width, int height, double phase) {
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStrokeWidth(3f);
        int barWidth = 6;
        int gap = 4;
        java.io.File file = new java.io.File(path);
        int size = (int) Math.max(1, file.length());
        for (int x = 0; x < width; x += (barWidth + gap)) {
            double frac = (double) x / (double) width;
            double amp = Math.sin(frac * Math.PI * 6 + phase) * (size / (1024.0 * 1024.0));
            amp = Math.max(0.2, Math.min(1.0, Math.abs(amp)));
            float lineHeight = (float) (amp * (height * 0.7f));
            float cy = height / 2f;
            float left = x;
            float right = Math.min(width, x + barWidth);
            float top = cy - lineHeight / 2f;
            float bottom = cy + lineHeight / 2f;
            canvas.drawRoundRect(left, top, right, bottom, 3f, 3f, paint);
        }
        return bmp;
    }
}
