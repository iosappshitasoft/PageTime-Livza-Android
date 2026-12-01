package com.cashgate.chobi.Zego.pkbattle.dialogs

import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.Constants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.BtmsheetPkInviteRequestBinding
import com.cashgate.chobi.model.GetSet
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAParser.ParseCompletion
import com.opensource.svgaplayer.SVGAVideoEntity
import java.net.MalformedURLException
import java.net.URL

class PkInviteAcceptDeclineBtmsheet : BottomSheetDialogFragment() {
    private lateinit var streamDetails: StreamDetails
    private lateinit var onPositiveBtnClick: () -> Unit
    private lateinit var onNegativeBtnClicked: () -> Unit
    private var countDownTimer: CountDownTimer? = null
    private lateinit var bind: BtmsheetPkInviteRequestBinding

    companion object {
        private const val TAG = "PkInviteAcceptDeclineBt"
        private const val ARG_STREAM_DETAILS = "streamDetails"

        // Use this to pass values
        fun getInstance(
            fm: FragmentManager,
            streamDetails: StreamDetails,
            onPositiveBtnClick: () -> Unit,
            onNegativeBtnClicked: () -> Unit
        ): PkInviteAcceptDeclineBtmsheet? {

            if (fm.isStateSaved) {
               // Log.w(TAG, "Cannot show dialog: FragmentManager state is already saved.")
                return null // Avoid crash
            }
            val dialog = PkInviteAcceptDeclineBtmsheet()
            dialog.streamDetails = streamDetails
            dialog.onPositiveBtnClick = onPositiveBtnClick
            dialog.onNegativeBtnClicked = onNegativeBtnClicked

            if (!dialog.isVisible) {
                dialog.isCancelable = false
                dialog.show(fm, TAG)
            }
            return dialog
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_WhiteDialogNew)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = BtmsheetPkInviteRequestBinding.inflate(inflater)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        try {
            bind.apply {
                userName.text = streamDetails.getPostedBy()
                Glide.with(requireContext())
                    .load(streamDetails.getPublisherImage())
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(userImage)
                Log.e(TAG, "onViewCreated: "+ Gson().toJson(streamDetails) )

                playGiftAnimation2(streamDetails.crown_url,svgaCommenter)

                userBio.text = "Lv.${streamDetails.getUser_level()}"
                viewerscount.text = "${streamDetails.watchCount}"

                btnAccept.setOnClickListener {
                    App.preventMultipleClick(it)
                    onPositiveBtnClick()
                    dismissSafely()
                }

                btnDecline.setOnClickListener {
                    App.preventMultipleClick(it)
                    onNegativeBtnClicked()
                    dismissSafely()
                }

                countDownTimer = object : CountDownTimer(15000, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        btnDecline.text = getString(R.string.decline) + " (${millisUntilFinished / 1000}s)"
                    }

                    override fun onFinish() {
                        ZEGOLiveStreamingManager.getInstance().quitPKBattle() //previously working fine
                       // july 14, based on conversation between ios and android with suriya
                       // ZEGOLiveStreamingManager.getInstance().rejectPKBattle(streamDetails.streamName);
                        btnDecline.text = getString(R.string.decline)
                        countDownTimer?.cancel()
                        onNegativeBtnClicked()
                        dismissSafely()
                    }
                }.start()
            }
        } catch (e: Exception) {
            Log.e(TAG, "onViewCreated: "+e.message )
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        countDownTimer?.cancel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
    }

    private fun dismissSafely() {
        if (isAdded && !parentFragmentManager.isStateSaved) {
            dismiss()
        } else {
            dismissAllowingStateLoss()
        }
    }

    fun playGiftAnimation2(crown_url : String, svgaImage: SVGAImageView) {
        if (!crown_url.isEmpty()) {
            svgaImage.setVisibility(View.VISIBLE)
            val parser = SVGAParser(requireContext())

            try {
                parser.decodeFromURL(
                    URL(crown_url),
                    object : ParseCompletion {
                        override fun onComplete(videoItem: SVGAVideoEntity) {
                            val drawable = SVGADrawable(videoItem)
                            svgaImage.setImageDrawable(drawable)
                            svgaImage.startAnimation()
                        }

                        override fun onError() {
                            svgaImage.setVisibility(View.INVISIBLE)
                        }
                    },
                    null // ✅ REQUIRED third argument
                )
            } catch (e: MalformedURLException) {
                e.printStackTrace()
                svgaImage.setVisibility(View.INVISIBLE)
            }
        }
    }
}

