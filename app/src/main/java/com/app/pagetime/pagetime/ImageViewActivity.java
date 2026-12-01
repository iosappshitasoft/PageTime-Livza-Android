package com.app.pagetime.pagetime;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.app.pagetime.R;
import com.app.pagetime.external.ImagePicker;
import com.app.pagetime.helper.NetworkReceiver;
import com.app.pagetime.helper.OnSwipeTouchListener;
import com.app.pagetime.helper.PermissionsUtils;
import com.app.pagetime.helper.StorageUtils;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.utils.ApiClient;
import com.app.pagetime.utils.ApiInterface;
import com.app.pagetime.utils.AppUtils;
import com.app.pagetime.utils.Constants;
import com.app.pagetime.utils.SharedPref;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.facebook.shimmer.ShimmerFrameLayout;
import com.r0adkll.slidr.Slidr;
import com.r0adkll.slidr.model.SlidrConfig;
import com.r0adkll.slidr.model.SlidrPosition;

import java.io.InputStream;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import static android.Manifest.permission.CAMERA;
import static com.app.pagetime.external.ImagePicker.IMAGE_PICKER_REQUEST_CODE;

public class ImageViewActivity extends BaseFragmentActivity {

    private static final String TAG = ImageViewActivity.class.getSimpleName();
    String image = "";
    @BindView(R.id.imageView)
    ImageView imageView;
    @BindView(R.id.lottieImage)
    LottieAnimationView lottieImage;
    @BindView(R.id.shimmerLayout)
    ShimmerFrameLayout shimmerLayout;
    @BindView(R.id.bottomLay)
    LinearLayout bottomLay;
    @BindView(R.id.progressBar)
    ProgressBar progressBar;
    ApiInterface apiInterface;
    int resultCode = 0;
    @BindView(R.id.btnClose)
    ImageButton btnClose;
    @BindView(R.id.parentLay)
    FrameLayout parentLay;
    @BindView(R.id.txtChangePhoto)
    TextView txtChangePhoto;
    private RequestOptions profileImageRequest;
    StorageUtils storageUtils;
    String from;
    private ActivityResultLauncher<String[]> storagePermissionResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.anim_slide_up, R.anim.anim_stay);

        setContentView(R.layout.activity_image_view);
        ButterKnife.bind(this);
        apiInterface = ApiClient.getClient().create(ApiInterface.class);
        image = getIntent().getStringExtra(Constants.TAG_USER_IMAGE);
        storageUtils = StorageUtils.getInstance(this);
        initPermission();
        profileImageRequest = new RequestOptions()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.drawable.avatar)
                .error(R.drawable.avatar)
                .dontAnimate();

        from = getIntent().getStringExtra(Constants.TAG_FROM);
        if (from.equals(Constants.TAG_PROFILE)) {
            shimmerLayout.startShimmer();
            initListeners();
        } else {
            bottomLay.setVisibility(View.GONE);
        }

        if (from.equals(Constants.TAG_SENT) ||
                from.equals(Constants.TAG_RECEIVED)) {
            Glide.with(getApplicationContext())
                    //.load(storageUtils.getImageUri(from, image))
                    .load(storageUtils.getImage(from, image))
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

        }
        // for addon gif

        else if (from.equals(Constants.TAG_GIF)) {
            Glide
                    .with(getApplicationContext())
                    .asGif()
                    .load(image)
                    .into(imageView);
        } else {
            Glide.with(getApplicationContext())
                    .load(Constants.IMAGE_URL + image)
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
                    .apply(from.equals(Constants.TAG_PROFILE)
                            ? App.getMyProfileImageRequest(false)
                            : profileImageRequest)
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

    private void initListeners() {
        parentLay.setOnTouchListener(new OnSwipeTouchListener(this) {
            @Override
            public void onSwipeDown() {

            }

            @Override
            public void onSwipeLeft() {

            }

            @Override
            public void onSwipeUp() {
                if (ContextCompat.checkSelfPermission(ImageViewActivity.this, CAMERA) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(ImageViewActivity.this, new String[]{CAMERA}, PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE);
                } else if (!PermissionsUtils.checkImageStoragePermission(ImageViewActivity.this)) {
                    requestStoragePermissions();
                } else {
                    ImagePicker.pickImage(ImageViewActivity.this);
                }
            }

            @Override
            public void onSwipeRight() {

            }
        });
    }

    private void initPermission() {
        storagePermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
                Log.d(TAG, "onActivityResult: " + result);
                for (Map.Entry<String, Boolean> x : result.entrySet()) {
                    if (!x.getValue()) granted = false;
                }

                if (granted) {
                    openImagePicker();
                } else {
//                    App.makeToast(getString(R.string.storage_permisson_description_to_access_gallery));
                    openCamera();
                }

            }
        });

    }

    private void requestStoragePermissions() {
        storagePermissionResult.launch(PermissionsUtils.getImageStoragePermissions());
    }

    private void openImagePicker() {
        ImagePicker.pickImage(ImageViewActivity.this);
    }

    private void openCamera() {
        ImagePicker.pickImageCameraOnly(ImageViewActivity.this, IMAGE_PICKER_REQUEST_CODE);
    }

    @Override

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == -1 && requestCode == 234) {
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
                        .apply(profileImageRequest)
                        .into(imageView);
            } catch (Exception e) {
                e.printStackTrace();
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
        Log.i(TAG, "uploadImageapi: " + body);
        Log.i(TAG, "uploadImageapii: " + userid);

        Call<Map<String, String>> call3 = apiInterface.uploadProfileImage(body, userid);
        call3.enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                Map<String, String> data = response.body();
                hideLoading();
                resultCode = -1;
                if (data.get(Constants.TAG_STATUS) != null && data.get(Constants.TAG_STATUS).equals(Constants.TAG_TRUE)) {
                    Log.i(TAG, "uploadImageapionResponse: " + response.body());
                    App.saveUploadedUserImage(data.get(Constants.TAG_USER_IMAGE));
                    txtChangePhoto.setText(R.string.profile_image_updated);

                    Log.i(TAG, "uploadImageapionResponseimg: " + data.get(Constants.TAG_USER_IMAGE));
//                    App.makeToast(getString(R.string.profile_image_updated));
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {

                            onBackPressed();
                        }
                    }, 500);
                }
                Log.i(TAG, "uploadImageapionResponsefa: " + response);
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Log.i(TAG, "uploadImageapionFailure: " + t.getMessage());
                call.cancel();
                hideLoading();
                txtChangePhoto.setText(R.string.swipe_change_photo);
                lottieImage.setVisibility(View.VISIBLE);
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE:
                int permStorage = ContextCompat.checkSelfPermission(ImageViewActivity.this,
                        CAMERA);
                if (permStorage == PackageManager.PERMISSION_GRANTED) {
                    if (!PermissionsUtils.checkImageStoragePermission(ImageViewActivity.this)) {
                        requestStoragePermissions();
                    } else {
                        openImagePicker();
                    }
                }
                break;
        }
    }

  /*  @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((resultCode == KeyEvent.KEYCODE_BACK)) {
            onBackPressed();
            return true;
        }
        return false;
    }*/




    @Override
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed: "+"test");
        setResult(resultCode);
        super.onBackPressed();
        overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_down);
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

    @OnClick(R.id.btnClose)
    public void onViewClicked() {
        onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AppUtils.showSnack(getApplicationContext(), findViewById(R.id.parentLay), NetworkReceiver.isConnected());
        registerNetworkReceiver();
    }

    @Override
    protected void onDestroy() {
        unregisterNetworkReceiver();
        super.onDestroy();
    }

    @Override
    public void onNetworkChanged(boolean isConnected) {
        AppUtils.showSnack(this, parentLay, isConnected);
    }
}
