package com.cashgate.chobi.chobi;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.Context;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.Rational;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.cashgate.chobi.Zego.pkbattle.activity.PiPListener;
import com.cashgate.chobi.utils.Logging;
import com.cashgate.chobi.utils.SharedPref;
import com.cashgate.chobi.R;
import com.cashgate.chobi.helper.AppWebSocket;
import com.cashgate.chobi.helper.LocaleManager;
import com.cashgate.chobi.helper.NetworkReceiver;
import com.cashgate.chobi.model.GetSet;

import java.util.List;

import io.reactivex.rxjava3.annotations.NonNull;

public abstract class BaseActivity extends AppCompatActivity implements NetworkReceiver.ConnectivityReceiverListener {

    private static final String TAG = BaseActivity.class.getSimpleName();
    NetworkReceiver networkReceiver;
    private int displayHeight;
    private int displayWidth;
    boolean previousState = NetworkReceiver.isConnected();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.anim_slide_left_in, R.anim.anim_stay);
        SharedPref.initPref(this);
        networkReceiver = new NetworkReceiver();
        networkReceiver.setConnectivityListener(this);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        this.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        displayHeight = displayMetrics.heightPixels;
        displayWidth = displayMetrics.widthPixels;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleManager.setLocale(base));
        Log.d(TAG, "attachBaseContext");
    }

   /* @Override
    public void applyOverrideConfiguration(Configuration overrideConfiguration) {
        if (overrideConfiguration != null) {
            int uiMode = overrideConfiguration.uiMode;
            overrideConfiguration.setTo(getResources().getConfiguration());
            overrideConfiguration.uiMode = uiMode;
        }
        super.applyOverrideConfiguration(overrideConfiguration);
    }*/

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    public int getDisplayHeight() {
        return displayHeight;
    }

    public int getDisplayWidth() {
        return displayWidth;
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        App.setCurrentActivity(this);
    }

    @Override
    protected void onStop() {
        clearReferences();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        clearReferences();
        super.onDestroy();
    }

    public void registerNetworkReceiver() {
        IntentFilter intentFilter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.registerReceiver(this, networkReceiver, intentFilter, ContextCompat.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(networkReceiver, intentFilter);
        }
    }

    public void unregisterNetworkReceiver() {
        try {
            if (networkReceiver != null) {
                unregisterReceiver(networkReceiver);
            }
        } catch (Exception e) {
            Logging.e(TAG, "unregisterNetworkReceiver: " + e.getMessage());
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.anim_stay, R.anim.anim_slide_right_out);
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {
        if (isConnected && GetSet.isIsLogged()) {
            AppWebSocket.getInstance(this);
        } else {
            if (AppWebSocket.getInstance(this) != null) {
                AppWebSocket.getInstance(this).disconnect();
            }
            AppWebSocket.mInstance = null;
        }
        if (previousState != isConnected) {
            previousState = isConnected;
            onNetworkChanged(isConnected);
        }
    }

    public abstract void onNetworkChanged(boolean isConnected);

    @Override
    public void setRequestedOrientation(int requestedOrientation) {
        try {
            super.setRequestedOrientation(requestedOrientation);
        } catch (IllegalStateException e) {
            // Only fullscreen activities can request orientation
            Logging.e(TAG, "setRequestedOrientation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void clearReferences() {
        Activity currActivity = App.getCurrentActivity();
        if (currActivity != null && currActivity.equals(this))
            App.setCurrentActivity(null);
    }

    /** Enter Picture-in-Picture mode */
//    public void enterPipMode() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            // Set aspect ratio (width:height)
//            Rational aspectRatio = new Rational(15, 21);
//
//            // Define the visible bounds of your video view
//            Rect sourceRect = new Rect(0, 0, 1080, 607); // width x height in px
//
//            PictureInPictureParams.Builder builder = new PictureInPictureParams.Builder()
//                    .setAspectRatio(aspectRatio)
//                    .setSourceRectHint(sourceRect);
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                // Optional: expanded aspect ratio for Android 12+
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//                    builder.setExpandedAspectRatio(new Rational(15, 21));
//                }
//            }
//            enterPictureInPictureMode(builder.build());
//        } else {
//            enterPictureInPictureMode();
//        }
//    }
//
//
//    /** Automatically enter PiP when user presses Home/Recents */
//    @Override
//    public void onUserLeaveHint() {
//        super.onUserLeaveHint();
//        enterPipMode();
//    }
//
//    /** Handle PiP state changes */
//    @Override
//    public void onPictureInPictureModeChanged(boolean isInPictureInPictureMode,
//                                              @NonNull Configuration newConfig) {
//        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig);
//
//        if (isInPictureInPictureMode) {
//            // Hide UI elements (like buttons, toolbar etc.)
//            View rootView = findViewById(android.R.id.content);
//            if (rootView != null) {
//                rootView.setSystemUiVisibility(View.GONE);
//            }
//        } else {
//            // Restore UI when back to fullscreen
//            View rootView = findViewById(android.R.id.content);
//            if (rootView != null) {
//                rootView.setSystemUiVisibility(View.VISIBLE);
//            }
//        }
//
//        // Notify all fragments
//        List<Fragment> fragments = getSupportFragmentManager().getFragments();
//        for (Fragment fragment : fragments) {
//            if (fragment instanceof PiPListener) {
//                ((PiPListener) fragment).onPiPModeChanged(isInPictureInPictureMode);
//            }
//        }
//    }


}
