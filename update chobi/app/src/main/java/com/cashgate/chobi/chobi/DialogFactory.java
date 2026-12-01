package com.cashgate.chobi.chobi;


import android.app.ProgressDialog;
import android.content.Context;

import com.cashgate.chobi.R;

public final class DialogFactory {
    private DialogFactory() {
    }

    public static ProgressDialog createLoadingDialog(Context context) {
        ProgressDialog loadingDialog = new ProgressDialog(context, ProgressDialog.THEME_HOLO_LIGHT);
        loadingDialog.setCancelable(false);
        loadingDialog.setCanceledOnTouchOutside(false);
        loadingDialog.setMessage(context.getString(R.string.loading));
        return loadingDialog;
    }
}