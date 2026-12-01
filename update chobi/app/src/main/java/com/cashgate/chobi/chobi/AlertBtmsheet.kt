package com.cashgate.chobi.chobi

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment.STYLE_NORMAL
import androidx.fragment.app.FragmentManager
import com.cashgate.chobi.R
import com.cashgate.chobi.databinding.BtmSheetLiveAllowBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2025 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 04/02/25.
 * cashgate-chobi-android project.
 */
class AlertBtmsheet() : BottomSheetDialogFragment() {

    lateinit var bind: BtmSheetLiveAllowBinding
    private var from: String = ""
    private var msg: String = ""
    private var onNegativeBtnClicked: ((String) -> Unit)? = null
    private var onPositiveBtnClicked: ((String) -> Unit)? = null

    companion object {
        private const val TAG = "LiveAlertBtmSheer"
        lateinit var dialog: AlertBtmsheet

        fun getInstance(
            context: Context,
            fragmentManager: FragmentManager,
            from: String,
            msg: String,
            onNegativeBtnClicked: (String) -> Unit,
            onPositiveBtnClicked: (String) -> Unit
        ): AlertBtmsheet {
            dialog = AlertBtmsheet().apply {
                this.from = from
                this.msg = msg
                this.onNegativeBtnClicked = onNegativeBtnClicked
                this.onPositiveBtnClicked = onPositiveBtnClicked
            }
            dialog.show(fragmentManager, TAG)
            return dialog
        }
    }

/*
class AlertBtmsheet : BottomSheetDialogFragment() {

    private lateinit var from: String
    private lateinit var msg: String
    private var onNegativeBtnClicked: ((String) -> Unit)? = null
    private var onPositiveBtnClicked: ((String) -> Unit)? = null

    lateinit var bind: BtmSheetLiveAllowBinding

    companion object {
        private const val ARG_FROM = "arg_from"
        private const val ARG_MSG = "arg_msg"

        fun getInstance(
            from: String,
            msg: String,
            onNegativeBtnClicked: (String) -> Unit,
            onPositiveBtnClicked: (String) -> Unit
        ): AlertBtmsheet {
            val fragment = AlertBtmsheet()
            fragment.arguments = Bundle().apply {
                putString(ARG_FROM, from)
                putString(ARG_MSG, msg)
            }
            fragment.onNegativeBtnClicked = onNegativeBtnClicked
            fragment.onPositiveBtnClicked = onPositiveBtnClicked
            return fragment
        }
    }
*/
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = BtmSheetLiveAllowBinding.inflate(layoutInflater)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (from.startsWith("validAmount_")) {
            bind.alertTxt.text = getString(R.string.action_needed)
            bind.secondaryTxt.text = from.replace("validAmount_", "")
            bind.secondaryTxt.visibility = View.VISIBLE
            bind.applyGuest.visibility = View.VISIBLE
            bind.positiveBtnLay.visibility = View.GONE
            bind.applyGuest.text = getString(R.string.okay)
        } else {
            when (from) {
                "verifyProfile" -> {
                    bind.alertTxt.text = getString(R.string.action_needed)
                    bind.secondaryTxt.text = getString(R.string.please_validate_profile)
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.GONE
                    bind.positiveBtnLay.visibility = View.VISIBLE
                    bind.positiveBtn.text = getString(R.string.okay)
                    bind.cancelBtn.text = getString(R.string.cancel)
                }

                "request sent" -> {
                    bind.alertTxt.text = getString(R.string.request_success_new)
                    bind.secondaryTxt.text = getString(R.string.credited_amount_note)
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.VISIBLE
                    bind.positiveBtnLay.visibility = View.GONE
                    bind.applyGuest.text = getString(R.string.okay)
                }
                "response"->{
                    bind.alertTxt.text = getString(R.string.payout_failed)
                    bind.secondaryTxt.text = msg+""
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.VISIBLE
                    bind.positiveBtnLay.visibility = View.GONE
                    bind.applyGuest.text = getString(R.string.okay)
                }
                "logout"->{
                    bind.alertTxt.apply {
                        text = getString(R.string.logout)
                        setTextColor(resources.getColor(R.color.colorPrimary))
                    }
                    bind.secondaryTxt.apply {
                        visibility = View.VISIBLE
                        text = getString(R.string.really_want_logout)
                    }

                    bind.applyGuest.visibility = View.GONE
                    bind.positiveBtnLay.visibility = View.VISIBLE
                    bind.positiveBtn.text = getString(R.string.yes_logout)
                    bind.cancelBtn.text = getString(R.string.cancel)
                    bind.positiveBtn.cornerRadius = 24.dpToPx(requireContext())
                    bind.cancelBtn.cornerRadius = 24.dpToPx(requireContext())
                }
                "delete Account"->{
                    bind.alertTxt.apply {
                        text = getString(R.string.delete_account)
                        setTextColor(resources.getColor(R.color.colorPrimary))
                    }
                    bind.secondaryTxt.apply {
                        visibility = View.VISIBLE
                        text = getString(R.string.really_want_del_acc)
                    }

                    bind.applyGuest.visibility = View.GONE
                    bind.positiveBtnLay.visibility = View.VISIBLE
                    bind.positiveBtn.text = getString(R.string.yes_delete)
                    bind.cancelBtn.text = getString(R.string.cancel)
                    bind.positiveBtn.cornerRadius = 24.dpToPx(requireContext())
                    bind.cancelBtn.cornerRadius = 24.dpToPx(requireContext())
                }
                "deleteAccDialog" -> {
                    bind.alertTxt.text = getString(R.string.login)
                    bind.secondaryTxt.text = getString(R.string.response_del_acc) + ""
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.VISIBLE
                    bind.positiveBtnLay.visibility = View.GONE
                    bind.applyGuest.text = getString(R.string.okay)
                }

                "locationDisable" -> {
                    bind.alertTxt.text = getString(R.string.action_needed)
                    bind.secondaryTxt.text = getString(R.string.settings_location)
                    bind.applyGuest.visibility = View.GONE
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.positiveBtnLay.visibility = View.VISIBLE
                    bind.positiveBtn.text = getString(R.string.settings)
                    bind.cancelBtn.text = getString(R.string.cancel)
                    bind.positiveBtn.cornerRadius = 24.dpToPx(requireContext())
                    bind.cancelBtn.cornerRadius = 24.dpToPx(requireContext())
                }

                "deletedPost"->{
                    bind.alertTxt.text = getString(R.string.user_not_found)
                    bind.secondaryTxt.text = getString(R.string.notification_del_acc) + ""
                    bind.secondaryTxt.visibility = View.VISIBLE
                    bind.applyGuest.visibility = View.VISIBLE
                    bind.positiveBtnLay.visibility = View.GONE
                    bind.applyGuest.text = getString(R.string.okay)
                }
            }
        }

        bind.applyGuest.setOnClickListener {
            App.preventMultipleClick(it)
           // onPositiveBtnClicked(from)
            onPositiveBtnClicked?.invoke(from)
            dismiss()
        }

        bind.positiveBtn.setOnClickListener {
            App.preventMultipleClick(it)
          //  onPositiveBtnClicked(from)
            onPositiveBtnClicked?.invoke(from)
            dismiss()
        }
        bind.cancelBtn.setOnClickListener {
            App.preventMultipleClick(it)
         //   onNegativeBtnClicked(from)
            onNegativeBtnClicked?.invoke(from)
            dismiss()
        }

    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
    }

    fun Int.dpToPx(context: Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }
}

