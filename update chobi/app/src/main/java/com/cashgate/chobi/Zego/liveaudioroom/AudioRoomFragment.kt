package com.cashgate.chobi.Zego.liveaudioroom

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.KeyboardUtils.hideSoftKeyboard
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModelFactory
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StreamUiState
import com.cashgate.chobi.Zego.pkbattle.dialogs.LivePrivacyModeBtmSheet
import com.cashgate.chobi.Zego.pkbattle.fragments.VoiceEffectDialogUtil
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.App.pauseExternalAudio
import com.cashgate.chobi.chobi.MutualListActivity
import com.cashgate.chobi.databinding.FragmentAudioRoomBinding
import com.cashgate.chobi.helper.MyFirebaseMessagingService
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.Constants.TAG_STREAM_HOST
import com.cashgate.chobi.utils.TransparentProgressDialog.Companion.hideProgress
import com.cashgate.chobi.utils.TransparentProgressDialog.Companion.showProgressDialog
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AudioRoomFragment : Fragment() {

    private var _binding: FragmentAudioRoomBinding? = null
    private val binding get() = _binding!!

    private var enableMic: Boolean = true

    private var param1: String? = null
    private var param2: String? = null

    private var TAG = "AudioRoomFragment"

    var apiInterface: ApiInterface? = null

    private var selectedMutualId: ArrayList<String> = ArrayList()

    private lateinit var viewModel: StartLiveViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        viewModel = ViewModelProvider(
            this,
            StartLiveViewModelFactory(apiInterface!!)
        )[StartLiveViewModel::class.java]
        pauseExternalAudio(requireContext())


        Log.e(TAG, "onCreate: "+ GetSet.getAuthToken() )

        viewModel.streamState.observe(this) { state ->
            when (state) {
                is StreamUiState.Loading -> {
                    _binding?.btnGoLive?.isEnabled = false
                    showProgressDialog(requireActivity())
                }
                is StreamUiState.Success -> {
                    hideProgress()
                    _binding?.btnGoLive?.isEnabled = true
                    startStreamAPI(state.title,state.streamName,state.inviteLink,state.streamToken){
                        if(isAdded) {
                            val intent = Intent(requireContext(), LiveAudioRoomActivity::class.java)
                            intent.putExtra("host", true)
                            intent.putExtra("liveID", state.streamName)
                            intent.putExtra("enableMic", enableMic)
                            intent.putExtra(StreamConstants.TAG_INVITE_LINK, state.inviteLink)
                            startActivity(intent)
                            requireActivity().finish()
                        }
                    }
                }
                is StreamUiState.Error -> {
                    hideProgress()
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAudioRoomBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        _binding?.btnCancel?.setOnClickListener {
//            streamersLeft()
//            unSubscribeStreamGuest()
            requireActivity().finish()
        }

        _binding?.let {
            Glide.with(requireContext())
                .load(com.cashgate.chobi.model.GetSet.getUserImage())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(it.userImagePo)
            it.userImagePo.alpha = 0.1f
        }


        _binding?.let {

            Glide.with(requireContext())
                .load(com.cashgate.chobi.model.GetSet.getUserImage())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(it.userImage)



            val scaleX = ObjectAnimator.ofFloat(it.userImage, "scaleX", 1f, 1.2f, 1f)
            val scaleY = ObjectAnimator.ofFloat(it.userImage, "scaleY", 1f, 1.2f, 1f)
            scaleX.duration = 1500
            scaleY.duration = 1500
            scaleX.repeatCount = ValueAnimator.INFINITE
            scaleY.repeatCount = ValueAnimator.INFINITE
            scaleX.start()
            scaleY.start()
        }
        _binding?.voicelay?.setOnClickListener {
            VoiceEffectDialogUtil.showVoiceEffectBottomSheet(requireContext())
        }

        _binding?.micLay?.setOnClickListener {

            val microphoneOpen = ZEGOSDKManager.getInstance().expressService.isMicrophoneOpen()
            val newState = !microphoneOpen
            ZEGOSDKManager.getInstance().expressService.openMicrophone(newState)
            enableMic = newState
            setMicLayView(newState)
        }
        _binding?.btnGoLive?.setOnClickListener {
            App.preventMultipleClick(it)
            if (NetworkReceiver.isConnected().not()) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.no_internet_connection),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                hideSoftKeyboard(requireActivity())
                pauseExternalAudio(requireContext())
                it.isEnabled = false
                openLiveModeDialog()
            }
        }

    }

    private fun openLiveModeDialog() {
        LivePrivacyModeBtmSheet.getInstance(
            requireContext(),
            parentFragmentManager,"Audio",
            onBtnClicked = { mode ->
                if (mode == "private") {
                    Intent(requireActivity(), MutualListActivity::class.java)
                        .apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            putExtra("from", "publish")
                           // putExtra(Constants.TAG_INTENT_DATA, selectedMutual as Serializable)
                           // putExtra("mutualfollowers", selectedMutual.size)
                            startActivityForResult(this, 500)
                        }
                } else {
                    viewModel.getStreamName(GetSet.getUserId(), mode,"audio")
                }
            }
        )
    }

    private fun startStreamAPI(title: String, streamName: String, inviteLink: String, streamToken: String, onTaskCreated: (String) -> Unit) {
        val map = HashMap<String, String>().apply {
            put(StreamConstants.TAG_PUBLISHER_ID, GetSet.getUserId())
            put(StreamConstants.TAG_TITLE, "title")
            put(StreamConstants.TAG_NAME, streamName)
            put(com.cashgate.chobi.utils.Constants.TAG_TYPE, "audio")
            put(StreamConstants.TAG_STREAM_TOKEN, streamToken)
            put(StreamConstants.TAG_INVITE_LINK, inviteLink)
            put(StreamConstants.TAG_RECORDING, false.toString())
            put(StreamConstants.TAG_GROUP_MEMBERS, TextUtils.join(",", selectedMutualId))
            put("mode", "public")
            put("stream_type", "audio")
        }

        Log.e(TAG, "startStreamAPI: " + Gson().toJson(map))

        apiInterface?.startStream(map)?.enqueue(object : Callback<com.cashgate.chobi.model.StartStreamResponse> {
            override fun onResponse(
                call: Call<com.cashgate.chobi.model.StartStreamResponse>,
                response: Response<com.cashgate.chobi.model.StartStreamResponse>
            ) {
                Log.e(
                    TAG,
                    "startStream: Params-> $map ${Gson().toJson(response.body())}"
                )
                if (response.isSuccessful && response.body()?.status.toString() == com.cashgate.chobi.utils.Constants.TAG_TRUE) {
                    TAG_STREAM_HOST = true
                    onTaskCreated(response.body()?.taskId.toString())
                    if (isAdded) {
                        context?.let { ctx ->
                            MyFirebaseMessagingService.clearAllNotifications(ctx)
                        }
                   }
                }
            }

            override fun onFailure(call: Call<com.cashgate.chobi.model.StartStreamResponse>, t: Throwable) {
                Log.e(TAG, "startStream: Params-> $map", t)
            }
        })
    }


    private fun setMicLayView(microphoneOpen: Boolean) {
        val ctx = context ?: return
        val color = if (microphoneOpen) ContextCompat.getColor(ctx, R.color.white)
        else ContextCompat.getColor(ctx, R.color.colorPrimary)
        _binding?.micIcon?.setColorFilter(color)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PARAM1 = "param1"
        private const val ARG_PARAM2 = "param2"

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            AudioRoomFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
