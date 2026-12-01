package com.cashgate.chobi.Zego.pkbattle.util;

import android.app.Activity;
import android.app.Dialog;
import android.os.Build;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Prevents IllegalArgumentException when dismissing dialogs after Activity/Fragment teardown.
 */
public final class SafeDialogUtil {

    private static final String TAG = "SafeDialogUtil";

    private SafeDialogUtil() {
    }

    public static void dismiss(@Nullable Dialog dialog) {
        if (dialog == null) {
            return;
        }
        try {
            if (dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "Dialog already detached, skip dismiss", e);
        } catch (Exception e) {
            Log.w(TAG, "Dialog dismiss failed", e);
        }
    }

    public static void dismiss(@Nullable Fragment fragment, @Nullable Dialog dialog) {
        if (dialog == null) {
            return;
        }
        if (fragment != null) {
            if (!fragment.isAdded()) {
                dismiss(dialog);
                return;
            }
            Activity activity = fragment.getActivity();
            if (activity == null || activity.isFinishing()
                    || (Build.VERSION.SDK_INT >= 17 && activity.isDestroyed())) {
                dismiss(dialog);
                return;
            }
        }
        dismiss(dialog);
    }
}
