package com.app.pagetime.helper;

import android.Manifest;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;

import com.app.pagetime.R;
import com.app.pagetime.helper.callback.OnOkCancelClickListener;


public class PermissionsUtils {

    private static final String TAG = PermissionsUtils.class.getSimpleName();
    public static final int CALL_PERMISSION_REQUEST_CODE = 101;
    public static final int CAMERA_PERMISSION_REQUEST_CODE = 106;
    public static final int CONTACT_PERMISSION_REQUEST_CODE = 110;
    public static final int RECORD_PERMISSION_REQUEST_CODE = 111;
    public static final int CAMERA_RECORD_PERMISSION_REQUEST_CODE = 112;

    public static final String[] HOMEPAGE_PERMISSION = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
    };

    public static final String[] HOMEPAGE_V11_PERMISSION = {
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
    };

    public static final String[] HOMEPAGE_V10_PERMISSION = {
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
    };

    public static final String[] CAMERA_STORAGE_PERMISSION = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA
    };

    public static final String[] LOCATION_PERMISSION = {
            Manifest.permission.ACCESS_FINE_LOCATION
    };
    public static final String[] CALL_PERMISSION = {
            Manifest.permission.CALL_PHONE
    };

    public static final String[] GETLOCATION_PERMISSION = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
    };

    public static final String[] CAMERA_PERMISSION = {
            Manifest.permission.CAMERA
    };


    public static final String[] READ_WRITE_PERMISSIONS = {
            Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    public static final String[] READ_PERMISSIONS = {
            Manifest.permission.READ_EXTERNAL_STORAGE
    };


    public static final String[] WRITE_STORAGE_PERMISSION = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE
    };

    public static final String[] READ_STORAGE_PERMISSION = {
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    public static final String[] READ_MEDIA_PERMISSIONS = {
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VIDEO,
            Manifest.permission.READ_MEDIA_AUDIO
    };

    public static final String[] READ_MEDIA_IMAGES_PERMISSION = {
            Manifest.permission.READ_MEDIA_IMAGES
    };

    /**
     * Returns the runtime storage permissions required for the current Android version.
     * Uses scoped media permissions on Android 13+ instead of MANAGE_EXTERNAL_STORAGE.
     */
    public static String[] getStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return READ_MEDIA_PERMISSIONS;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return READ_STORAGE_PERMISSION;
        } else {
            return READ_WRITE_PERMISSIONS;
        }
    }

    /**
     * Image-only storage permissions (profile photo, QR code, gallery pick).
     */
    public static String[] getImageStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return READ_MEDIA_IMAGES_PERMISSION;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return READ_STORAGE_PERMISSION;
        } else {
            return READ_WRITE_PERMISSIONS;
        }
    }

    //
    public static boolean checkPermissionsArray(String[] permissions, Context mContext) {
        for (String permission : permissions) {
            if (!checkPermissions(permission, mContext)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Check a single permission is it has been verified
     */
    public static boolean checkPermissions(String permission, Context mContext) {
        Log.d(TAG, "checkPermissions: " + permission);

        int permissionRequest = ActivityCompat.checkSelfPermission(mContext, permission);
        if (permissionRequest != PackageManager.PERMISSION_GRANTED) {
            Log.d(TAG, "checkPermissions: \n Permission was not granted for: " + permission);
            return false;
        } else {
            Log.d(TAG, "checkPermissions: \n Permission was granted for: " + permission);
            return true;
        }
    }

    public static boolean checkStoragePermission(Context mContext) {
        return checkPermissionsArray(getStoragePermissions(), mContext);
    }

    public static boolean checkImageStoragePermission(Context mContext) {
        return checkPermissionsArray(getImageStoragePermissions(), mContext);
    }

    public static void openStorageDialogV11(Context mContext, String description, OnOkCancelClickListener callback) {
        final Dialog dialog = new Dialog(mContext);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.default_popup);
        dialog.getWindow().setLayout(mContext.getResources().getDisplayMetrics().widthPixels * 90 / 100, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        TextView title = dialog.findViewById(R.id.txtTitle);
        TextView yes = dialog.findViewById(R.id.txtYes);
        TextView no = dialog.findViewById(R.id.txtNo);
        yes.setText(mContext.getString(R.string.allow));
        no.setText(mContext.getString(R.string.no));
        title.setText(description);
        no.setVisibility(View.VISIBLE);

        yes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                callback.onOkClicked("");
            }
        });

        no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                callback.onCancelClicked("");
            }
        });

        dialog.show();
    }

    public static void openPermissionDialog(Context mContext, OnOkCancelClickListener callback, String description) {
        new AlertDialog.Builder(mContext)
                .setMessage(description)
                .setPositiveButton(mContext.getString(R.string.okay), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        callback.onOkClicked("");
                        dialog.dismiss();
                    }
                })
                .setNegativeButton(mContext.getString(R.string.cancel), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        callback.onCancelClicked("");
                        dialog.cancel();
                    }
                })
                .create()
                .show();
    }
}
