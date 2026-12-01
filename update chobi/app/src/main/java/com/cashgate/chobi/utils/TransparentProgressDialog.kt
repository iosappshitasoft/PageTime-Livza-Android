package com.cashgate.chobi.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import com.cashgate.chobi.R

class TransparentProgressDialog(context: Context) :
    Dialog(context, R.style.TransparentProgressDialog) {
    var mCtx: Context

    companion object {
        var dialog: TransparentProgressDialog? = null
        fun showProgressDialog(activity: Activity) {

            if (activity.isFinishing || activity.isDestroyed) return

            if (dialog == null) {
                dialog = TransparentProgressDialog(activity)
                dialog?.setCancelable(false)
                dialog?.show()
            } else {
                try {
                    if (!dialog!!.isShowing) dialog?.show()
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }

        fun hideProgress() {
          /*  if (dialog != null && dialog!!.isShowing) dialog?.dismiss()
            dialog = null*/
            try {
                if (dialog != null && dialog!!.isShowing) {
                    val context = dialog!!.context
                    if (context is Activity && (context.isFinishing || context.isDestroyed)) {
                        return // Don't dismiss if the activity is not in a valid state
                    }
                    dialog?.dismiss()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                dialog = null
            }
        }
    }

    init {
        setTitle(null)
        setCancelable(false)
        setOnCancelListener(null)
        mCtx = context
        setContentView(R.layout.loading_dialog)
    }
}