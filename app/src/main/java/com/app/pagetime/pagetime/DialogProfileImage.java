package com.app.pagetime.pagetime;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.app.pagetime.helper.PermissionsUtils;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.app.pagetime.BuildConfig;
import com.app.pagetime.external.ImagePicker;
import com.app.pagetime.helper.callback.OnOkClickListener;
import com.app.pagetime.R;
import com.app.pagetime.model.GetSet;
import com.app.pagetime.utils.SharedPref;

import java.io.InputStream;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.Manifest.permission.CAMERA;
import static com.app.pagetime.external.ImagePicker.IMAGE_PICKER_REQUEST_CODE;

public class DialogProfileImage extends DialogFragment {

    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtDescription)
    TextView txtDescription;
    @BindView(R.id.profileImage)
    ImageView profileImage;
    @BindView(R.id.uploadImage)
    ImageView uploadImage;
    @BindView(R.id.btnFinish)
    Button btnFinish;
    @BindView(R.id.progressBar)
    ProgressBar progressBar;
    @BindView(R.id.headerLay)
    RelativeLayout headerLay;
    private OnOkClickListener callBack;
    private Context context;
    InputStream imageStream;

    private ActivityResultLauncher<String[]> storagePermissionResult;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().requestFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            getActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(getResources().getColor(R.color.colorTransparent)));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            Window window = dialog.getWindow();
            WindowManager.LayoutParams wlp = window.getAttributes();
            wlp.gravity = Gravity.CENTER;
            // wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
            window.setAttributes(wlp);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup
            container, @Nullable Bundle savedInstanceState) {
        View itemView = inflater.inflate(R.layout.dialog_profile_image, container, false);
        ButterKnife.bind(this, itemView);

        initPermission();

        progressBar.setIndeterminate(true);

        if (SharedPref.getString(SharedPref.FACEBOOK_IMAGE, null) != null) {
            Glide.with(context)
                    .load(SharedPref.getString(SharedPref.FACEBOOK_IMAGE, null))
                    .apply(RequestOptions.circleCropTransform())
                    .apply(App.getProfileImageRequest())
                    .into(profileImage);
        }
        return itemView;

    }

    private void initPermission() {
        storagePermissionResult = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), new ActivityResultCallback<Map<String, Boolean>>() {
            @Override
            public void onActivityResult(Map<String, Boolean> result) {
                boolean granted = true;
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

    public void setCallBack(OnOkClickListener callBack) {
        this.callBack = callBack;
    }

    @OnClick({R.id.profileLayout, R.id.btnFinish})
    public void onViewClicked(View view) {
        switch (view.getId()) {
            case R.id.profileLayout:
                if (ContextCompat.checkSelfPermission(context, CAMERA) != PackageManager.PERMISSION_GRANTED) {

                    ActivityCompat.requestPermissions(getActivity(), new String[]{CAMERA}, PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE);
                } else if (!PermissionsUtils.checkImageStoragePermission(context)) {
                    requestStoragePermissions();
                } else {
                    openImagePicker();
                }
                break;
            case R.id.btnFinish:
                App.preventMultipleClick(btnFinish);
                callBack.onOkClicked(imageStream);
                break;
        }
    }

    private void openImagePicker() {
        ImagePicker.pickImage(this, "Select your image:");
    }

    private void openCamera() {
        ImagePicker.pickImageCameraOnly(getActivity(), IMAGE_PICKER_REQUEST_CODE);
    }

    private void requestStoragePermissions() {
        storagePermissionResult.launch(PermissionsUtils.getImageStoragePermissions());
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == -1 && requestCode == 234) {
            try {
                uploadImage.setVisibility(View.GONE);
                profileImage.setVisibility(View.VISIBLE);
                imageStream = ImagePicker.getInputStreamFromResult(context, requestCode, resultCode, data);
                String filePath = ImagePicker.getImagePathFromResult(context, requestCode, resultCode, data);
                GetSet.setUserImage(filePath);
                Glide.with(context)
                        .load(filePath)
                        .apply(App.getProfileImageRequest())
                        .into(profileImage);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case PermissionsUtils.CAMERA_PERMISSION_REQUEST_CODE: {
                int permStorage = ContextCompat.checkSelfPermission(context,
                        CAMERA);
                if (permStorage == PackageManager.PERMISSION_GRANTED) {

                    if (!PermissionsUtils.checkImageStoragePermission(context)) {
                        requestStoragePermissions();
                    } else {
                        openImagePicker();
                    }
                } else {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        App.makeToast(context.getString(R.string.camera_storage_error));
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + BuildConfig.APPLICATION_ID));
                        startActivity(i);
                    }
                }
            }
            break;
        }
    }


    public void setContext(Context context) {
        this.context = context;
    }

    public void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        if (getActivity() != null)
            getActivity().getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        btnFinish.setEnabled(false);
    }

    public void hideLoading() {
        progressBar.setVisibility(View.GONE);
        btnFinish.setEnabled(true);
        if (getActivity() != null)
            getActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    }
}
