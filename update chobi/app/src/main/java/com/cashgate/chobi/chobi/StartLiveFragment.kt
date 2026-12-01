package com.cashgate.chobi.Zego


import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.Model.CreateStreamModel
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity
import com.cashgate.chobi.Zego.pkbattle.dialogs.LivePrivacyModeBtmSheet
import com.cashgate.chobi.Zego.pkbattle.fragments.VoiceEffectDialogUtil
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.effect.BeautyDialog
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.addon.livestream.external.utils.UserAgentInterceptor
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BlockedUser
import com.cashgate.chobi.chobi.MutualListActivity
import com.cashgate.chobi.chobi.profile.BottomSheetProfilePIc
import com.cashgate.chobi.databinding.ActivityPublishNewBinding
import com.cashgate.chobi.db.DBHelper
import com.cashgate.chobi.helper.AppWebSocket
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.MyFirebaseMessagingService
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.meishe.MeisheBeautyManager
import com.cashgate.chobi.meishe.MeisheEffectsHelper
import com.cashgate.chobi.meishe.MeisheFilterBottomSheet
import com.cashgate.chobi.meishe.MeisheFilterApiWarmup
import com.cashgate.chobi.meishe.MeisheRemoteMakeupRegistry
import com.cashgate.chobi.model.ChatResponse
import com.cashgate.chobi.model.FollowersResponse
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.AppUtils
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.Constants.TAG_STREAM_HOST
import com.cashgate.chobi.utils.Logging
import com.cashgate.chobi.utils.api.CommonApi
import com.cashgate.chobi.utils.api.TokenAuthendicatior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.makeramen.roundedimageview.RoundedImageView
import com.meicam.sdk.NvsCaptureVideoFx
import com.meicam.sdk.NvsStreamingContext
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import com.permissionx.guolindev.PermissionX
import com.permissionx.guolindev.callback.ExplainReasonCallback
import com.permissionx.guolindev.callback.ForwardToSettingsCallback
import com.permissionx.guolindev.callback.RequestCallback
import com.permissionx.guolindev.request.ExplainScope
import com.permissionx.guolindev.request.ForwardScope
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions
import com.pusher.client.channel.PrivateChannel
import com.pusher.client.channel.PrivateChannelEventListener
import com.pusher.client.channel.PusherEvent
import com.pusher.client.connection.ConnectionEventListener
import com.pusher.client.connection.ConnectionState
import com.pusher.client.connection.ConnectionStateChange
import com.pusher.client.util.HttpChannelAuthorizer
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.constants.ZegoVideoCodecID
import im.zego.zegoexpress.constants.ZegoVideoConfigPreset
import im.zego.zegoexpress.entity.ZegoVideoConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import timber.log.Timber
import java.io.Serializable
import java.net.MalformedURLException
import java.net.URL
import java.util.concurrent.TimeUnit


class StartLiveFragment : Fragment(), BottomSheetProfilePIc.onProfilePicChoosed {

    companion object {
        /**
         * Host activity calls [Activity.finish] after starting PK. [onDestroyView] would then run
         * after PK [onCreate] and clear Meishe with setFilter("None"), wiping the filter PK just
         * restored from [MeisheEffectsHelper.getLastRequestedFilterName].
         */
        @JvmField
        var suppressMeisheClearForPkHandoff: Boolean = false
    }

    private val TAG = "StartLiveFragment"

    private var _bind: ActivityPublishNewBinding? = null
    private val bind get() = _bind

    private var title = "Chobi Live"
    private var streamName: String = ""
    private var streamToken: String = ""
    private var inviteLink: String = ""
    private var frontFacing: Boolean = true
    private var enableCamera: Boolean = true
    private var enableMic: Boolean = true
    private lateinit var fadeOut: Animation
    private var apiInterface: ApiInterface? = null
    private var beautyDialog: BeautyDialog? = null
    private var selectedMutual: List<ProfileResponse> = emptyList()
    private var selectedMutualId: ArrayList<String> = ArrayList()
    private val permissions = listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)

    private val limitBlock = 10
    private var blockedUsersAdapter: BlockedUsersAdapter? = null

    private var followersAdapter : FollowersAdapter? = null
    private lateinit var pusher: Pusher
    private var channel: PrivateChannel? = null
    private var userChannel: PrivateChannel? = null
    public var pusherService: PusherService? = null

    private var offsetBlock = 0
    private var isLastPage = false
    private var isLoading = false

    private val followersList = mutableListOf<FollowersResponse.FollowersList>()
    private var offsetFollowers = 0
    private var isLastPageFollowers = false
    private var isFollowersListLoaded = false
    private var isFollowersScrollListenerAdded = false
    private var isFollowersLoading = false

    private var originalBrightness: Float = -1f // Store original brightness

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _bind = ActivityPublishNewBinding.inflate(inflater, container, false)
        return bind?.root!!
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        suppressMeisheClearForPkHandoff = false

        // MeisheEffectsHelper is a process singleton — clear any filter left from a previous visit
        // so preview does not keep the last selected normal/makeup filter after back + reopen.
        try {
            MeisheEffectsHelper.getInstance().setFilter(requireContext().applicationContext, "None")
            // After PK live, Zego's GL context is new; drop stale EffectRenderCore / prewarm.
            MeisheEffectsHelper.getInstance().resetEffectRenderPipelineForNewCameraSession()
        } catch (_: Exception) {
        }

        LocaleManager.updateResources(requireContext(), LocaleManager.getLanguageCode(requireContext()))
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        if (AdminData.is_livestream == "0") {
            Toast.makeText(requireContext(), getString(R.string.live_stream_service_unavailable), Toast.LENGTH_SHORT).show()
            requireActivity().finish()
        }



        CommonApi.getAppDefaultData(requireContext())
        //Aug19 i commneted
        initPusher()
        getIntentData()
        if (com.cashgate.chobi.model.GetSet.getStreamToken().isNullOrEmpty()) getStreamToken()
        // Important: enable ZEGO custom processing before starting preview
        setupMeishe()
        // Pre-fetch filter API + pre-download/install remote makeup packs so first makeup tap
        // doesn't block on network + install (fixes "makeup shows after some time").

        initViews()
        // setupMeishe schedules AR Scene prewarm before initViews(); Zego capture size may still be 0.
        // Prewarm again after the camera is up so the first makeup tap can reuse the shell with correct aspect.
        view?.postDelayed({
            if (isAdded) {
                MeisheEffectsHelper.getInstance().scheduleArSceneEffectPrewarm()
            }
        }, 500L)
        ClickEvents()


        // Set brightness to 80%
        setScreenBrightness(0.8f)
    }

    private fun getStreamToken() {
        apiInterface?.getStreamToken(com.cashgate.chobi.model.GetSet.getUserId())?.enqueue(object : Callback<TokenResponse?> {
            override fun onResponse(call: Call<TokenResponse?>, response: Response<TokenResponse?>) {
                response.body()?.let {
                    com.cashgate.chobi.model.GetSet.setStreamToken(it.stream_token)
                }
            }

            override fun onFailure(call: Call<TokenResponse?>, t: Throwable) {}
        })
    }

    private fun initViews() {
        pauseExternalAudio(requireContext())
        // Restore original ZEGO camera preview so it always shows
        ZEGOSDKManager.getInstance().expressService.openCamera(true)
        ZEGOSDKManager.getInstance().expressService.openMicrophone(true)
        ZegoExpressEngine.getEngine().useFrontCamera(true)
        bind?.hostView?.startPreviewOnly()

        bind?.publishContentLay?.let {
            Glide.with(requireContext())
                .load(com.cashgate.chobi.model.GetSet.getUserImage())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(it.userImage!!)
        }
    }

    private fun ClickEvents() {
        bind.apply {
            this?.publishContentLay?.previewBeauty?.setOnClickListener {
                try {
                    MeisheFilterApiWarmup.scheduleLiveStartMakeupPrefetch(requireContext().applicationContext)
                } catch (_: Exception) {
                }

                showMeisheFilterSheet()
            }


            this?.publishContentLay?.beautyfilterLay?.setOnClickListener {
                try {
                    MeisheFilterApiWarmup.scheduleLiveStartMakeupPrefetch(requireContext().applicationContext)
                } catch (_: Exception) {
                }

                showMeisheFilterSheet(MeisheFilterBottomSheet.TAB_BEAUTY)
            }


            this?.publishContentLay?.segmentationLay?.setOnClickListener {
                try {
                    MeisheFilterApiWarmup.scheduleLiveStartMakeupPrefetch(requireContext().applicationContext)
                } catch (_: Exception) {
                }

                showMeisheFilterSheet(MeisheFilterBottomSheet.TAB_BACKGROUND)
            }

            this?.publishContentLay?.btnCancel?.setOnClickListener {
                beautyDialog?.resetCohostSelection()
                requireActivity().finish()
            }

            this?.publishContentLay?.voicelay?.setOnClickListener {
                VoiceEffectDialogUtil.showVoiceEffectBottomSheet(requireContext())
            }

            this?.publishContentLay?.edtTitle?.addTextChangedListener(object : TextWatcher {
                override fun afterTextChanged(p0: Editable) {
                    if (p0.length >= 80) {
                        Toast.makeText(requireContext(), "you are reach out the limit..", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            })

            this?.publishContentLay?.btnCancelTips?.setOnClickListener {
                publishContentLay.tipsLay.apply {
                    visibility = View.GONE
                    startAnimation(fadeOut)
                }
            }

            this?.publishContentLay?.btnGoLive?.setOnClickListener {
                App.preventMultipleClick(it)
                if (!NetworkReceiver.isConnected()) {
                    Toast.makeText(requireContext(), getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                } else {
                    hideSoftKeyboard(requireActivity())
                    pauseExternalAudio(requireContext())
                    it.isEnabled = false
                    openLiveModeDialog()
                }
            }

            this?.publishContentLay?.moderatorLay?.setOnClickListener {
                App.preventMultipleClick(it)
                //  Toast.makeText(requireContext(), "Clicked", Toast.LENGTH_SHORT).show()
                showBlockedUsersBottomSheet("moderator")
            }


            this?.publishContentLay?.flipLay?.setOnClickListener {
                frontFacing = !frontFacing
                ZegoExpressEngine.getEngine().useFrontCamera(frontFacing)
            }

            this?.publishContentLay?.cameraLay?.setOnClickListener {
                enableCamera = !enableCamera
                ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera)
                setCameraLayView()
            }

            this?.publishContentLay?.micLay?.setOnClickListener {
                enableMic = !enableMic
                ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic)
                setMicLayView()
            }

            this?.publishContentLay?.liveCenterLay?.setOnClickListener {
                /*startActivity(Intent(requireContext(), StreamListActivity::class.java).apply {
                    putExtra(com.cashgate.chobi.utils.Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId())
                    putExtra(com.cashgate.chobi.utils.Constants.TAG_USER_NAME, com.cashgate.chobi.model.GetSet.getName())
                    putExtra(com.cashgate.chobi.utils.Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage())
                    putExtra(com.cashgate.chobi.utils.Constants.TAG_TOKEN, com.cashgate.chobi.model.GetSet.getAuthToken())
                    putExtra(com.cashgate.chobi.utils.Constants.TAG_STREAM_BASE_URL, com.cashgate.chobi.model.GetSet.getStreamBaseUrl())
                    com.cashgate.chobi.addon.livestream.external.utils.GetSet.setIsStreamFragment(true)
                })*/
                requireActivity().finish()
            }

            this?.publishContentLay?.btnEdit?.setOnClickListener {
                BottomSheetProfilePIc.getInstance(parentFragmentManager, requireContext())
            }
        }
    }

    private fun setCameraLayView() {
        val color = if (enableCamera) ContextCompat.getColor(requireContext(), R.color.white)
        else ContextCompat.getColor(requireContext(), R.color.colorPrimary)
        bind?.publishContentLay?.cameraIcon?.setColorFilter(color)
    }

    private fun setMicLayView() {
        val color = if (enableMic) ContextCompat.getColor(requireContext(), R.color.white)
        else ContextCompat.getColor(requireContext(), R.color.colorPrimary)
        bind?.publishContentLay?.micIcon?.setColorFilter(color)
    }

    private fun openLiveModeDialog() {
        LivePrivacyModeBtmSheet.getInstance(
            requireContext(),
            parentFragmentManager,"Live"
        ) { mode ->
            if (mode == "private") {
                startActivityForResult(Intent(requireContext(), MutualListActivity::class.java).apply {
                    putExtra("from", "publish")
                    putExtra(com.cashgate.chobi.utils.Constants.TAG_INTENT_DATA, selectedMutual as Serializable)
                    putExtra("mutualfollowers", selectedMutual.size)
                }, 500)
            } else {
                getStreamName(mode)
            }
        }
    }

    // All remaining methods (getStreamName, startStream, sendChat, signInZEGOSDK, etc.)
    // can be copied as-is from the activity, just replacing `this`/`this@StartLiveActivity`
    // with `requireContext()` or `requireActivity()` as needed.

    override fun onDestroyView() {
        hideMeisheFirstMakeupLoaderOverlay()
        // Clear filter when leaving (back), but not on rotation — same as clearing on next onViewCreated.
        // Do not clear when handing off to PkLiveStreamingActivity (finish() runs after startActivity;
        // otherwise we wipe the filter after PK onCreate reapplies it).
        try {
            if (!requireActivity().isChangingConfigurations) {
                if (suppressMeisheClearForPkHandoff) {
                    suppressMeisheClearForPkHandoff = false
                } else {
                    MeisheEffectsHelper.getInstance().setFilter(requireContext().applicationContext, "None")
                }
            }
        } catch (_: Exception) {
        }
        MeisheEffectsHelper.setFirstMakeupLoadUiCallback(null)
        super.onDestroyView()
        // Restore original brightness
        restoreScreenBrightness()
        _bind = null
    }

    override fun onResume() {
        super.onResume()
        //Aug19 i added
        requestPermissionIfNeeded(requireActivity(), permissions) { allGranted, grantedList, deniedList ->
            // Your logic here
        }
        // Set brightness to 80%
        setScreenBrightness(0.8f)
    }

    override fun onPause() {
        super.onPause()
        // Restore original brightness
        restoreScreenBrightness()
    }

    override fun onDataPass(uri: Uri?) {
        Glide.with(requireContext())
            .load(uri)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(bind?.publishContentLay?.userImage!!)
    }

    private fun hideSoftKeyboard(activity: Activity) {
        try {
            val imm = activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            val view = activity.currentFocus ?: View(activity)
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun pauseExternalAudio(context: Context) {
        val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (manager.isMusicActive) {
            com.cashgate.chobi.addon.livestream.external.utils.Constants.isExternalPlay = true
            val i = Intent("com.android.music.musicservicecommand").apply {
                putExtra("command", "pause")
            }
            context.sendBroadcast(i)
        }
    }

    private fun getStreamName(mode: String) {
        if (NetworkReceiver.isConnected()) {
            bind?.publishContentLay?.btnGoLive?.isEnabled = false
            showProgress()
            ZEGOLiveStreamingManager.getInstance().init()
            apiInterface?.getLiveStreamName(
                com.cashgate.chobi.model.GetSet.getUserId(),
                "single",""
            )?.enqueue(object : Callback<CreateStreamModel> {
                override fun onResponse(
                    call: Call<CreateStreamModel>,
                    response: Response<CreateStreamModel>
                ) {
                    if (response.isSuccessful) {
                        if (!isAdded || view == null || bind == null) return
                        Log.e(TAG, "onResponse: CreateStream::" + Gson().toJson(response.body()))
                        if (response.body()?.status.toString() == Constants.TAG_TRUE) {
                            title = bind?.publishContentLay?.edtTitle?.text.toString().trim().takeIf { it.isNotEmpty() } ?: "Chobi Live"
                            streamName = response.body()?.streamName.toString()
                            streamToken = response.body()?.stream_token.toString()
                            inviteLink = response.body()?.inviteLink.toString()
                            // startStream(mode)
                            PrepareToLive(mode)
                        } else {
                            Toast.makeText(
                                requireContext(),
                                response.body()?.message.toString() + "",
                                Toast.LENGTH_SHORT
                            ).show()
                            hideProgress()
                        }
                    } else {
                        bind?.publishContentLay?.btnGoLive?.isEnabled = true
                        hideProgress()
                    }
                }

                override fun onFailure(call: Call<CreateStreamModel>, t: Throwable) {
                    Log.e(TAG, "onFailure: CreateStream:", t)
                    hideProgress()
                }
            })
        }
    }

    private fun signInZEGOSDK(userID: String, userName: String, callback: ZEGOSDKCallBack) {
        //Aug4
        if(userID.isNotBlank()) {
            ZEGOSDKManager.getInstance().connectUser(userID, userName, callback)
        }
    }

    private fun PrepareToLive(mode: String) {
        Handler(Looper.getMainLooper()).postDelayed(Runnable {
            //saveCurrentBeautyFilters()

            Log.e(TAG, "PublishFlow: start (mode=$mode)")
            // Snapshot stacked handoff (makeup + color filters) before tearing down GL — PK reapplies in order.
            val handoffBg = try {
                MeisheEffectsHelper.getInstance().getHandoffBackgroundFilterName()
            } catch (_: Exception) {
                null
            }
            val handoffMakeup = try {
                MeisheEffectsHelper.getInstance().getHandoffMakeupFilterName()
            } catch (_: Exception) {
                null
            }
            val handoffColors = try {
                MeisheEffectsHelper.getInstance().getHandoffColorFilterNamesSnapshot()
            } catch (_: Exception) {
                ArrayList()
            }
            val pendingMeisheFilter = try {
                MeisheEffectsHelper.getInstance().getLastRequestedFilterName()
            } catch (_: Exception) {
                "None"
            }
            Log.e(
                TAG,
                "PublishFlow: meishe handoff bg=$handoffBg makeup=$handoffMakeup colors=$handoffColors legacy=$pendingMeisheFilter"
            )
            // While AR makeup is still bound, stash install metadata so PK hits fast cache path (skip
            // slow reinstall + human-detection on the live screen).
            try {
                MeisheEffectsHelper.getInstance().warmMakeupInstallCacheForPkHandoff(requireContext().applicationContext)
            } catch (_: Exception) {
            }
            // Stop Meishe work without heavy capture-fx removal on UI thread.
            try {
                MeisheEffectsHelper.getInstance().prepareForPkHandoff()
            } catch (_: Exception) {
            }
            // Stop preview first (safe point), then remove Meishe capture FX after a small delay
            // so the GL thread fully shuts down (prevents native white-screen crash).
            try {
                ZegoExpressEngine.getEngine().stopPreview()
            } catch (_: Exception) {
            }
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    Log.e(TAG, "PublishFlow: cleanupMeisheCaptureVideoFxIfAny")
                    MeisheEffectsHelper.getInstance().cleanupMeisheCaptureVideoFxIfAny()
                } catch (_: Exception) {
                }
            }, 300L)
            bind?.publishContentLay?.edtTitle?.text?.clear()
            bind?.publishContentLay?.btnGoLive?.isEnabled = true

            signInZEGOSDK(com.cashgate.chobi.model.GetSet.getUserId(),
                com.cashgate.chobi.model.GetSet.getName()){
                    errorCode,msg->
                Log.e(TAG, "PrepareToLive: :::::Zego login errorcode:$errorCode , message: $msg")
                if(errorCode == 0||errorCode == 6000111){
                    //Aug 19 added below isadded and context and added intent
                    if (isAdded && context != null) {
                        val ctx = requireContext()
                        //Aug9 changed context to requirecontext
                        val intent =  Intent(ctx,PkLiveStreamingActivity::class.java).apply {

                            /*val effectsMap = beautyDialog?.getSelectedEffectsWithValues()
                            if (effectsMap != null) {
                                putExtra("selected_effects", HashMap(effectsMap))
                                Log.d("EffectsSelected", Gson().toJson(effectsMap))
                            }*/

                            putExtra("from", "host")
                            putExtra("type", "single")
                            putExtra("cameraStatus", frontFacing)
                            putExtra("publisherName", com.cashgate.chobi.model.GetSet.getName())
                            putExtra(StreamConstants.TAG_TITLE, title)
                            putExtra(StreamConstants.TAG_STREAM_NAME, streamName)
                            putExtra(StreamConstants.TAG_INVITE_LINK, inviteLink)
                            putExtra(StreamConstants.TAG_STREAM_TOKEN, streamToken)
                            putExtra("host", true)
                            putExtra("liveID", streamName)
                            putExtra("hostId", com.cashgate.chobi.model.GetSet.getUserId())
                            putExtra("mode", mode)
                            putExtra(
                                "profile_verified",
                                com.cashgate.chobi.model.GetSet.getVerified_user()
                            )
                            putExtra("enableCamera", enableCamera)
                            putExtra("enableMic", enableMic)
                            putExtra(MeisheEffectsHelper.EXTRA_MEISHE_HANDOFF_BG, handoffBg)
                            putExtra(MeisheEffectsHelper.EXTRA_MEISHE_HANDOFF_MAKEUP, handoffMakeup)
                            putStringArrayListExtra(
                                MeisheEffectsHelper.EXTRA_MEISHE_HANDOFF_COLOR_STACK,
                                handoffColors
                            )
                            putExtra("meishe_filter", pendingMeisheFilter)
                            if (mode == "private") {
                                putStringArrayListExtra(
                                    StreamConstants.TAG_GROUP_MEMBERS_ID,
                                    selectedMutualId
                                )
                                putExtra(
                                    StreamConstants.TAG_GROUP_MEMBERS,
                                    selectedMutual as Serializable
                                )
                            }
                        }
                        try {
                            MeisheEffectsHelper.getInstance().clearHandoffFilterSelections()
                        } catch (_: Exception) {
                        }
                        hideProgress()
                        Log.e(TAG, "PublishFlow: startActivity(PK)")
                        suppressMeisheClearForPkHandoff = true
                        startActivity(intent)
                        requireActivity().finish()
                    }

                    Log.d(TAG, "PrepareToLive_open: ")

                }
            }

        },1000)
    }

    private fun showProgress() {
        _bind?.let {
            it.progressBar.visibility = View.VISIBLE
            requireActivity().window.setFlags(
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            )
        }
    }

    private fun hideProgress() {
        _bind?.let { binding ->
            binding.progressBar.visibility = View.GONE
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        }
    }

    private fun startStream(mode: String) {
        val task = CommonFun.getShareLink(requireContext(), "stream", inviteLink)
        task.addOnCompleteListener(requireActivity()) { task ->
            if (task.isSuccessful) {
                val shortLink = task.result.shortLink
                val longLink = "${com.cashgate.chobi.model.GetSet.getName()} ${getString(R.string.stream_share_description)} $shortLink"
                startStreamAPI(title, streamName, longLink, streamToken) {
                    selectedMutual.forEach {
                        sendChat(longLink, Constants.TAG_LIVE, it)
                    }
                    PrepareToLive(mode, longLink)
                }
            }
        }.addOnFailureListener { e ->
            Log.e(TAG, "getStreamLink error:", e)
        }
    }


    private fun startStreamAPI(title: String, streamName: String, inviteLink: String, streamToken: String, onTaskCreated: (String) -> Unit) {
        val map = HashMap<String, String>().apply {
            put(StreamConstants.TAG_PUBLISHER_ID, com.cashgate.chobi.model.GetSet.getUserId())
            put(StreamConstants.TAG_TITLE, title)
            put(StreamConstants.TAG_NAME, streamName)
            put(Constants.TAG_TYPE, "single")
            put(StreamConstants.TAG_STREAM_TOKEN, streamToken)
            put(StreamConstants.TAG_INVITE_LINK, inviteLink)
            put(StreamConstants.TAG_RECORDING, false.toString())
            put(StreamConstants.TAG_GROUP_MEMBERS, TextUtils.join(",", selectedMutualId))
            put("mode", "public")
        }

        apiInterface?.startStream(map)?.enqueue(object : Callback<com.cashgate.chobi.model.StartStreamResponse> {
            override fun onResponse(
                call: Call<com.cashgate.chobi.model.StartStreamResponse>,
                response: Response<com.cashgate.chobi.model.StartStreamResponse>
            ) {
                Log.e(
                    TAG,
                    "startStream: Params-> $map ${Gson().toJson(response.body())}"
                )
                if (response.isSuccessful && response.body()?.status.toString() == Constants.TAG_TRUE) {
                    TAG_STREAM_HOST = true
                    onTaskCreated(response.body()?.taskId.toString())
                    MyFirebaseMessagingService.clearAllNotifications(requireContext())
                }
            }

            override fun onFailure(call: Call<com.cashgate.chobi.model.StartStreamResponse>, t: Throwable) {
                Log.e(
                    TAG,
                    "startStream: Params-> $map", t
                )
            }
        })
    }

    private fun sendChat(
        shareMessage: String,
        streamType: String,
        profileResponse: ProfileResponse
    ) {
        try {
            val dbHelper = DBHelper.getInstance(requireContext())
            val utcTime = AppUtils.getCurrentUTCTime(requireContext())
            val chatResponse = ChatResponse().apply {
                chatId = com.cashgate.chobi.model.GetSet.getUserId() + profileResponse.userId
                type = Constants.TAG_SEND_CHAT
                userId = com.cashgate.chobi.model.GetSet.getUserId()
                userName = com.cashgate.chobi.model.GetSet.getName()
                userImage = com.cashgate.chobi.model.GetSet.getUserImage()
                receiverId = profileResponse.userId
                messageType = streamType
                messageEnd = Constants.TAG_SEND
                message = shareMessage
                messageId = com.cashgate.chobi.model.GetSet.getUserId() + (System.currentTimeMillis() / 1000)
                chatTime = utcTime
                receivedTime = AppUtils.getCurrentUTCTime(App.getInstance())
                chatType = Constants.TAG_USER_CHAT
                deliveryStatus = Constants.TAG_SEND
                thumbnail = ""
                progress = ""
                userId = profileResponse.userId
                userName = profileResponse.name
                userImage = profileResponse.userImage
                message = shareMessage
            }
            dbHelper.addMessage(chatResponse)
            dbHelper.addRecentMessage(chatResponse)

            val json = JSONObject().apply {
                put("type", chatResponse.type as Any)
                put(Constants.TAG_RECEIVER_ID, chatResponse.receiverId as Any)
                put("user_id", chatResponse.userId as Any)
                put(Constants.TAG_USER_NAME, chatResponse.userName as Any)
                put(Constants.TAG_USER_IMAGE, chatResponse.userImage as Any)
                put(Constants.TAG_CHAT_ID, chatResponse.chatId as Any)
                put(Constants.TAG_CHAT_TYPE, chatResponse.chatType as Any)
                put(Constants.TAG_MSG_TYPE, chatResponse.messageType as Any)
                put(Constants.TAG_MESSAGE_END, chatResponse.messageEnd as Any)
                put("message", AppUtils.encryptMessage(chatResponse.message) as Any)
                put(Constants.TAG_MSG_ID, chatResponse.messageId as Any)
                put(Constants.TAG_CHAT_TIME, chatResponse.chatTime as Any)
                put(Constants.TAG_THUMBNAIL, chatResponse.thumbnail as Any)
            }

            Logging.e(TAG, "sendChat:  $shareMessage   $json")
            AppWebSocket.getInstance(requireContext()).send(json.toString())
        } catch (e: JSONException) {
            Logging.e(TAG, "sendChat: ${e.message}")
        }
    }

    private fun PrepareToLive(mode: String, longLink: String) {
        Handler(Looper.getMainLooper()).postDelayed({
            bind?.publishContentLay?.edtTitle?.text?.clear()
            bind?.publishContentLay?.btnGoLive?.isEnabled = true

            Log.e(TAG, "PublishFlow2: start (mode=$mode)")
            val handoffBg = try {
                MeisheEffectsHelper.getInstance().getHandoffBackgroundFilterName()
            } catch (_: Exception) {
                null
            }
            val handoffMakeup = try {
                MeisheEffectsHelper.getInstance().getHandoffMakeupFilterName()
            } catch (_: Exception) {
                null
            }
            val handoffColors = try {
                MeisheEffectsHelper.getInstance().getHandoffColorFilterNamesSnapshot()
            } catch (_: Exception) {
                ArrayList()
            }
            val pendingMeisheFilter = try {
                MeisheEffectsHelper.getInstance().getLastRequestedFilterName()
            } catch (_: Exception) {
                "None"
            }
            Log.e(
                TAG,
                "PublishFlow2: handoff bg=$handoffBg makeup=$handoffMakeup colors=$handoffColors legacy=$pendingMeisheFilter"
            )
            try {
                MeisheEffectsHelper.getInstance().warmMakeupInstallCacheForPkHandoff(requireContext().applicationContext)
            } catch (_: Exception) {
            }
            try {
                MeisheEffectsHelper.getInstance().prepareForPkHandoff()
            } catch (_: Exception) {
            }
            // Stop preview first (safe point), then remove Meishe capture FX after a small delay
            // so the GL thread fully shuts down (prevents native white-screen crash).
            try {
                ZegoExpressEngine.getEngine().stopPreview()
            } catch (_: Exception) {
            }
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    Log.e(TAG, "PublishFlow2: cleanupMeisheCaptureVideoFxIfAny")
                    MeisheEffectsHelper.getInstance().cleanupMeisheCaptureVideoFxIfAny()
                } catch (_: Exception) {
                }
            }, 300L)

            //Aug4 crash fixes
            if(com.cashgate.chobi.model.GetSet.getUserId().isNotBlank()) {
                ZEGOSDKManager.getInstance().connectUser(com.cashgate.chobi.model.GetSet.getUserId(), com.cashgate.chobi.model.GetSet.getName()) { errorCode, msg ->
                    Log.e(TAG, "PrepareToLive: :::::Zego login errorcode:$errorCode , message: $msg")
                    if (errorCode == 0 || errorCode == 6000111) {
                        val intent = Intent(requireContext(), PkLiveStreamingActivity::class.java).apply {
                            val effectsMap = beautyDialog?.getSelectedEffectsWithValues()
                            if (effectsMap != null) {
                                putExtra("selected_effects", HashMap(effectsMap))
                                Log.d("EffectsSelected", Gson().toJson(effectsMap))
                            }
                            putExtra("from", "host")
                            putExtra("type", "single")
                            putExtra("cameraStatus", frontFacing)
                            putExtra("publisherName", com.cashgate.chobi.model.GetSet.getName())
                            putExtra("api_hit_time", "")
                            putExtra(StreamConstants.TAG_TITLE, title)
                            putExtra(StreamConstants.TAG_STREAM_NAME, streamName)
                            putExtra(StreamConstants.TAG_INVITE_LINK, longLink)
                            putExtra(StreamConstants.TAG_STREAM_TOKEN, streamToken)
                            putExtra("host", true)
                            putExtra("liveID", streamName)
                            putExtra("hostId", com.cashgate.chobi.model.GetSet.getUserId())
                            putExtra("mode", mode)
                            putExtra("profile_verified", com.cashgate.chobi.model.GetSet.getVerified_user())
                            putExtra("enableCamera", enableCamera)
                            putExtra("enableMic", enableMic)
                            putExtra(MeisheEffectsHelper.EXTRA_MEISHE_HANDOFF_BG, handoffBg)
                            putExtra(MeisheEffectsHelper.EXTRA_MEISHE_HANDOFF_MAKEUP, handoffMakeup)
                            putStringArrayListExtra(
                                MeisheEffectsHelper.EXTRA_MEISHE_HANDOFF_COLOR_STACK,
                                handoffColors
                            )
                            putExtra("meishe_filter", pendingMeisheFilter)
                            if (mode == "private") {
                                putStringArrayListExtra(StreamConstants.TAG_GROUP_MEMBERS_ID, selectedMutualId)
                                putExtra(StreamConstants.TAG_GROUP_MEMBERS, selectedMutual as Serializable)
                            }
                        }
                        try {
                            MeisheEffectsHelper.getInstance().clearHandoffFilterSelections()
                        } catch (_: Exception) {
                        }
                        hideProgress()
                        Log.e(TAG, "PublishFlow2: startActivity(PK)")
                        startActivity(intent)
                    }
                }
            } }, 1000)
    }

    private fun getIntentData() {
        val intent = requireActivity().intent

        title = intent.getStringExtra(StreamConstants.TAG_TITLE).toString()
        streamName = intent.getStringExtra(StreamConstants.TAG_STREAM_NAME).toString()
        Log.d(TAG, "onCreatecheckname: $streamName")
        streamToken = intent.getStringExtra(StreamConstants.TAG_STREAM_TOKEN).toString()
        frontFacing = /*intent.getIntExtra(StreamConstants.TAG_LENS_FACING, lensFacing)*/true
        fadeOut = AnimationUtils.loadAnimation(context, R.anim.fade_out_fast)
    }


    fun initPusher() {
        val channelAuthorizer = HttpChannelAuthorizer(com.cashgate.chobi.addon.livestream.external.utils.Constants.PUSHER_AUTH_URL)
        val options = PusherOptions()
            .setCluster("ap2")
            .setChannelAuthorizer(channelAuthorizer)

        pusher = Pusher(com.cashgate.chobi.addon.livestream.external.utils.Constants.PUSHER_KEY, options)

        Log.e("Pusher authorization:", Gson().toJson(channelAuthorizer))


        val httpClient = OkHttpClient.Builder()
            .addNetworkInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(UserAgentInterceptor())
            .authenticator(TokenAuthendicatior(requireContext()))
            .addNetworkInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                    .addHeader(Constants.TAG_AUTHORIZATION, com.cashgate.chobi.model.GetSet.getAuthToken() ?: "")
                    .addHeader("Connection", "close")
                    .addHeader(Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId() ?: "")

                Timber.tag(TAG).i("getClient: %s", "-" + com.cashgate.chobi.model.GetSet.getAuthToken())
                Log.d(TAG, "intercept_userId: ${com.cashgate.chobi.model.GetSet.getUserId()}")

                chain.proceed(requestBuilder.build())
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(com.cashgate.chobi.addon.livestream.external.utils.Constants.PUSHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(httpClient)
            .build()

        pusherService = retrofit.create(PusherService::class.java)

        pusher.connect(object : ConnectionEventListener {
            override fun onConnectionStateChange(change: ConnectionStateChange) {
                Log.e(TAG, "State changed to ${change.currentState} from ${change.previousState}")
            }

            override fun onError(message: String?, code: String?, e: Exception?) {
                Log.e(TAG, "Pusher There was a problem connecting! $code ::: $message ::::: ${e?.message}")
            }
        }, ConnectionState.ALL)


        // USER CHANNEL
        userChannel = pusher.subscribePrivate("private-${com.cashgate.chobi.model.GetSet.getUserId()}", object :
            PrivateChannelEventListener {
            override fun onEvent(event: PusherEvent) {
                Log.i("Pusher", "Received event: ${event.data}")
            }

            override fun onAuthenticationFailure(message: String?, e: Exception?) {
                Log.e("Pusher", "Authentication failure: $message")
                e?.printStackTrace()
            }

            override fun onSubscriptionSucceeded(channelName: String) {
                Log.i(TAG, "Subscribed to private channel: $channelName")
            }
        })


    }

    interface PusherService {
        @POST("streammoderator")
        fun makeAsModeratorNew(@Body eventData: JsonObject): Call<HashMap<String, String>>
    }


    private fun showBlockedUsersBottomSheet(type: String) {
        val view =
            LayoutInflater.from(requireContext()).inflate(R.layout.bottomsheet_blocked_users, null)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerBlockedUsers)
        val recyclerFollowers = view.findViewById<RecyclerView>(R.id.recyclerFollowers)
        val swipeRefreshLayout = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefreshLayout)
        val noBlockUser = view.findViewById<LinearLayout>(R.id.no_block_user)
        val txt_block_users = view.findViewById<TextView>(R.id.txt_block_users);
        val profile_icon = view.findViewById<ImageView>(R.id.profile_icon);
        val back_icon = view.findViewById<ImageView>(R.id.back_icon);
        profile_icon.visibility = View.VISIBLE
        txt_block_users.text = getString(R.string.string_materators)
        isFollowersListLoaded = false
        isFollowersScrollListenerAdded = false

        val dialog = BottomSheetDialog(requireContext(), R.style.BottomWhiteDialog1)
        dialog.setContentView(view)
        dialog.setCanceledOnTouchOutside(true)

        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.layoutParams?.height = resources.getDimensionPixelSize(R.dimen.fixed_bottomsheet_height)


        followersAdapter = FollowersAdapter(followersList) { follower, isAdd ->
            val type = if (isAdd) "0" else "1"
            makeAsModerator("moderator", type, follower.userId.toString())
            follower.isprofilemoderator = if (isAdd) "true" else "false"
            followersAdapter?.notifyDataSetChanged()
        }

        recyclerFollowers.layoutManager = LinearLayoutManager(requireContext())
        recyclerFollowers.adapter = followersAdapter

        val blockedList = mutableListOf<BlockedUser.Result>()

        blockedUsersAdapter = BlockedUsersAdapter(blockedList) { user ->

            AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.remove_modulator_title))
                .setMessage(getString(R.string.remove_modulator_message))
                .setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.yes), null)
                .create()
                .apply {
                    setOnShowListener {
                        getButton(AlertDialog.BUTTON_POSITIVE)?.setOnClickListener {
                            try {
                                makeAsModerator("moderator", "1", user.userId.toString())
                                blockedList.remove(user)
                                blockedUsersAdapter?.notifyDataSetChanged()
                                dialog.dismiss()
                                dismiss()
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                    show()
                }
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = blockedUsersAdapter // ✅ this must be set before loading data

        profile_icon.setOnClickListener {
            txt_block_users.text = getString(R.string.string_add_materators)
            recyclerView.visibility = View.GONE
            recyclerFollowers.visibility = View.VISIBLE
            back_icon.visibility = View.VISIBLE

            // Reset paging state
            offsetFollowers = 0
            isLastPageFollowers = false
            isFollowersLoading = false
            isFollowersListLoaded = false

            followersList.clear()
            followersAdapter?.notifyDataSetChanged()

            // Load first followers page
            loadFollowersList(
                offsetFollowers,
                limitBlock,
                followersList,
                recyclerFollowers,
                swipeRefreshLayout,
                noBlockUser
            )

            // Set refresh listener to load followers
            swipeRefreshLayout.setOnRefreshListener {
                offsetFollowers = 0
                isLastPageFollowers = false
                isFollowersLoading = false
                followersList.clear()
                followersAdapter?.notifyDataSetChanged()
                loadFollowersList(offsetFollowers, limitBlock, followersList, recyclerFollowers, swipeRefreshLayout, noBlockUser)
            }

            recyclerFollowers.clearOnScrollListeners()
            recyclerFollowers.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(rv, dx, dy)
                    if (!rv.canScrollVertically(1) && !isFollowersLoading && !isLastPageFollowers) {
                        //  offsetFollowers++
                        offsetFollowers += limitBlock
                        loadFollowersList(offsetFollowers, limitBlock, followersList, recyclerFollowers, swipeRefreshLayout, noBlockUser)
                    }
                }
            })
        }

        back_icon.setOnClickListener {
            txt_block_users.text = getString(R.string.modulators_users)
            recyclerView.visibility = View.VISIBLE
            recyclerFollowers.visibility = View.GONE
            back_icon.visibility = View.GONE

            // Reset paging state
            offsetBlock = 0
            isLastPage = false
            isLoading = false

            // Clear data list and adapter
            blockedList.clear()
            blockedUsersAdapter?.let {
                it.notifyDataSetChanged()
            }

            loadBlockedUsers(
                offsetBlock,
                limitBlock,
                blockedList, // use temp list
                swipeRefreshLayout,
                recyclerView,
                noBlockUser,
                type
            )

            swipeRefreshLayout.setOnRefreshListener {
                offsetBlock = 0
                isLastPage = false
                blockedList.clear()
                blockedUsersAdapter?.notifyDataSetChanged()
                loadBlockedUsers(
                    offsetBlock,
                    limitBlock,
                    blockedList,
                    swipeRefreshLayout,
                    recyclerView,
                    noBlockUser,
                    type
                )
            }

            recyclerView.clearOnScrollListeners()
            recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(rv, dx, dy)
                    if (!rv.canScrollVertically(1) && !isLoading && !isLastPage) {
                        //  offsetBlock++
                        offsetBlock += limitBlock
                        loadBlockedUsers(
                            offsetBlock,
                            limitBlock,
                            blockedList,
                            swipeRefreshLayout,
                            recyclerView,
                            noBlockUser,
                            type
                        )
                    }
                }
            })
        }

        offsetBlock = 0
        isLastPage = false
        isLoading = false
        blockedList.clear()
        blockedUsersAdapter?.notifyDataSetChanged()

        loadBlockedUsers(
            offsetBlock,
            limitBlock,
            blockedList,
            swipeRefreshLayout,
            recyclerView,
            noBlockUser,
            type
        )

        swipeRefreshLayout.setOnRefreshListener {
            offsetBlock = 0
            isLastPage = false
            blockedList.clear()
            blockedUsersAdapter?.notifyDataSetChanged()
            loadBlockedUsers(
                offsetBlock,
                limitBlock,
                blockedList,
                swipeRefreshLayout,
                recyclerView,
                noBlockUser,
                type
            )
        }

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                if (!rv.canScrollVertically(1) && !isLoading && !isLastPage) {
                    offsetBlock++
                    loadBlockedUsers(
                        offsetBlock,
                        limitBlock,
                        blockedList,
                        swipeRefreshLayout,
                        recyclerView,
                        noBlockUser,
                        type
                    )
                }
            }
        })

        dialog.show()
    }

    class BlockedUsersAdapter(
        private val userList: MutableList<BlockedUser.Result>,
        private val onUnblockClick: (BlockedUser.Result) -> Unit
    ) : RecyclerView.Adapter<BlockedUsersAdapter.ViewHolder>() {

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
            val btnUnblock: Button = itemView.findViewById(R.id.btnUnblock)
            val profileImage: RoundedImageView = itemView.findViewById(R.id.profileImage)
            val svgaCommenter: SVGAImageView = itemView.findViewById(R.id.svgaCommenter)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_blocked_user_new, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val user = userList[position]
            holder.tvUserName.text = user.name
            holder.btnUnblock.setOnClickListener {
                onUnblockClick(user)
            }

            Glide.with(holder.itemView.context)
                .load(user.userImage?.trim())
                .placeholder(R.drawable.default_profile_image)
                .into(holder.profileImage)
            playGiftAnimation(user.crown_url,holder.svgaCommenter,holder.itemView.context)
        }

        override fun getItemCount(): Int = userList.size

        private fun playGiftAnimation(
            isCrownUrl: String,
            svgaImageView: SVGAImageView,
            context: Context
        ) {

            Log.e("good", "playGiftAnimation: "+isCrownUrl )
            svgaImageView.visibility = View.VISIBLE

            val parser = SVGAParser(context)

            try {
                parser.decodeFromURL(
                    URL(isCrownUrl),
                    object : SVGAParser.ParseCompletion {

                        override fun onComplete(videoItem: SVGAVideoEntity) {
                            val drawable = SVGADrawable(videoItem)
                            svgaImageView.setImageDrawable(drawable)
                            svgaImageView.startAnimation()
                        }

                        override fun onError() {
                            svgaImageView.visibility = View.INVISIBLE
                        }
                    },
                    null // ✅ required PlayCallback
                )
            } catch (e: MalformedURLException) {
                e.printStackTrace()
                svgaImageView.visibility = View.INVISIBLE
            }
        }
    }



    fun loadBlockedUsers(
        offset: Int,
        limit: Int,
        list: MutableList<BlockedUser.Result>,
        swipeRefreshLayout: SwipeRefreshLayout,
        recyclerView: RecyclerView,
        noBlockUser: LinearLayout,
        type: String
    ) {
        isLoading = true
        swipeRefreshLayout.isRefreshing = true

        apiInterface?.getModulatorUsers(com.cashgate.chobi.model.GetSet.getUserId(), offset, limit)
            ?.enqueue(object : Callback<BlockedUser> {
                override fun onResponse(call: Call<BlockedUser>, response: Response<BlockedUser>) {
                    isLoading = false
                    swipeRefreshLayout.isRefreshing = false

                    if (response.isSuccessful && response.body()?.status == "true") {
                        val results = response.body()?.result ?: emptyList()
                        noBlockUser.visibility = View.GONE
                        recyclerView.visibility = View.VISIBLE
                        list.addAll(results)
                        if (results.size < limit) isLastPage = true
                        blockedUsersAdapter?.notifyDataSetChanged()
                    } else {
                        noBlockUser.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(call: Call<BlockedUser>, t: Throwable) {
                    isLoading = false
                    swipeRefreshLayout.isRefreshing = false
                    noBlockUser.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), t.localizedMessage, Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun loadFollowersList(
        offset: Int,
        limit: Int,
        list: MutableList<FollowersResponse.FollowersList>,
        recyclerView: RecyclerView,
        swipeRefreshLayout: SwipeRefreshLayout,
        noBlockUser: LinearLayout
    ) {
        isFollowersLoading = true
        swipeRefreshLayout.isRefreshing = true

        apiInterface?.getFollowers(com.cashgate.chobi.model.GetSet.getUserId(), offset, limit)
            ?.enqueue(object : Callback<FollowersResponse> {
                override fun onResponse(
                    call: Call<FollowersResponse>,
                    response: Response<FollowersResponse>
                ) {
                    isFollowersLoading = false
                    swipeRefreshLayout.isRefreshing = false

                    val resultList = response.body()!!.followersList ?: emptyList()
                    if (!resultList.isNullOrEmpty()) {
                        val newItems = resultList.filterNot { newItem ->
                            list.any { existing -> existing.userId == newItem.userId }
                        }

                        if (newItems.isNotEmpty()) {
                            list.addAll(newItems)
                            recyclerView.adapter?.notifyDataSetChanged()
                            noBlockUser.visibility = View.GONE
                        }

                        if (resultList.size < limit) isLastPageFollowers = true

                        if (list.isEmpty()) {
                            noBlockUser.visibility = View.VISIBLE
                        }
                    } else {
                        isLastPageFollowers = true
                        noBlockUser.visibility = View.VISIBLE
                    }

                }

                override fun onFailure(call: Call<FollowersResponse>, t: Throwable) {
                    isFollowersLoading = false
                    swipeRefreshLayout.isRefreshing = false
                    noBlockUser.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), t.localizedMessage, Toast.LENGTH_SHORT).show()
                }
            })
    }


    fun makeAsModerator(from: String, type: String, blockUserId: String) {
        val eventData = JsonObject().apply {
            addProperty("moderator_id", blockUserId)
            addProperty("user_id",com.cashgate.chobi.model.GetSet.getUserId())
            addProperty("api", "false")
            // 1 = block = true, 0 = unblock = false
            addProperty("moderator", if (type == "1") "false" else "true")
        }

        Log.e(TAG, "print Block User pusher params --> $eventData")
        pusherService?.makeAsModeratorNew( eventData)
            ?.enqueue(object : Callback<HashMap<String, String>> {
                override fun onResponse(
                    call: Call<HashMap<String, String>>,
                    response: Response<HashMap<String, String>>
                ) {
//                    Log.e(TAG, "Moderator onResponse: ${Gson().toJson(response)}")

                    if (response.isSuccessful) {
                        Log.i(TAG, "Moderator change success: ${response.body()}")
                    } else {
                        Log.e(TAG, "Moderator change failed: ${response.errorBody()?.string()}")
                    }
                }

                override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                    Log.e(TAG, "Moderator change error: ${t.localizedMessage}")
                }
            })
    }


    class FollowersAdapter(
        private val userList: MutableList<FollowersResponse.FollowersList>,
        private val onToggleModerator: (FollowersResponse.FollowersList, Boolean) -> Unit
    ) : RecyclerView.Adapter<FollowersAdapter.ViewHolder>() {

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
            val btnToggle: Button = itemView.findViewById(R.id.btnUnblock)
            val profileImage: RoundedImageView = itemView.findViewById(R.id.profileImage)
            val svgaCommenter: SVGAImageView = itemView.findViewById(R.id.svgaCommenter)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_blocked_user_new, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val user = userList[position]

            holder.tvUserName.text = user.name
            holder.btnToggle.text = if (user.isprofilemoderator == "true") "Remove" else "Add"
            holder.btnToggle.setBackgroundResource(
                if (user.isprofilemoderator == "true") R.drawable.bg_remove_curved
                else R.drawable.bg_primary_curved_
            )

            holder.btnToggle.setOnClickListener {
                val isAdd = user.isprofilemoderator != "true"
                onToggleModerator(user, isAdd)
            }

            Glide.with(holder.itemView.context)
                .load(user.userImage)
                .placeholder(R.drawable.default_profile_image)
                .into(holder.profileImage)

            playGiftAnimation(user.is_crown_url,holder.svgaCommenter,holder.itemView.context)
        }

        override fun getItemCount(): Int = userList.size


        private fun playGiftAnimation(
            isCrownUrl: String,
            svgaImageView: SVGAImageView,
            context: Context
        ) {

            Log.e("good", "playGiftAnimation: "+isCrownUrl )
            svgaImageView.visibility = View.VISIBLE

            val parser = SVGAParser(context)

            try {
                parser.decodeFromURL(
                    URL(isCrownUrl),
                    object : SVGAParser.ParseCompletion {

                        override fun onComplete(videoItem: SVGAVideoEntity) {
                            val drawable = SVGADrawable(videoItem)
                            svgaImageView.setImageDrawable(drawable)
                            svgaImageView.startAnimation()
                        }

                        override fun onError() {
                            svgaImageView.visibility = View.INVISIBLE
                        }
                    },
                    null // ✅ required PlayCallback
                )
            } catch (e: MalformedURLException) {
                e.printStackTrace()
                svgaImageView.visibility = View.INVISIBLE
            }
        }
    }

    fun requestPermissionIfNeeded(
        context: FragmentActivity,
        permissions: List<String>,
        requestCallback: RequestCallback?
    ) {
        var allGranted = true
        for (permission in permissions) {
            if (ContextCompat.checkSelfPermission(
                    context,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                allGranted = false
            }
        }
        if (allGranted) {
            requestCallback!!.onResult(true, permissions, ArrayList())
            return
        }

        PermissionX.init(context).permissions(permissions).onExplainRequestReason(
            ExplainReasonCallback { scope: ExplainScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = context.getString(R.string.permission_explain_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = context.getString(R.string.permission_explain_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = context.getString(R.string.permission_explain_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = context.getString(R.string.permission_explain_mic)
                        }
                    } else {
                        message = context.getString(R.string.permission_explain_camera_mic)
                    }
                }
                scope.showRequestReasonDialog(deniedList as List<String>, message, context.getString(R.string.ok))
            })
            .onForwardToSettings(ForwardToSettingsCallback { scope: ForwardScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = context.getString(R.string.settings_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = context.getString(R.string.settings_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = context.getString(R.string.settings_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = context.getString(R.string.settings_mic)
                        }
                    } else {
                        message = context.getString(R.string.settings_camera_mic)
                    }
                }
                scope.showForwardToSettingsDialog(
                    deniedList as List<String>, message, context.getString(R.string.settings),
                    context.getString(R.string.cancel)
                )
            }).request(RequestCallback { allGranted, grantedList, deniedList ->
                requestCallback?.onResult(
                    allGranted,
                    grantedList,
                    deniedList
                )
            })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 500 && resultCode == Activity.RESULT_OK && data != null) {
            val mutualList = data.getSerializableExtra(Constants.TAG_INTENT_DATA) as? ArrayList<ProfileResponse>
            val mutualCount = data.getStringExtra("mutuallist")?.toIntOrNull() ?: 0

            if (!mutualList.isNullOrEmpty()) {
                selectedMutual = mutualList

                selectedMutualId.clear()
                selectedMutual.forEach { selectedMutualId.add(it.userId ?: "") }

                Log.e(TAG, " Received $mutualCount mutual followers")
                Log.e(TAG, " User IDs: $selectedMutualId")

                getStreamName("private")
            }
        }
    }

    /**
     * Set screen brightness to specified value (0.0 to 1.0)
     * @param brightness Brightness value between 0.0 (minimum) and 1.0 (maximum)
     */
    private fun setScreenBrightness(brightness: Float) {
        try {
            activity?.window?.let { window ->
                val layoutParams = window.attributes
                // Store original brightness if not already stored
                if (originalBrightness < 0) {
                    originalBrightness = layoutParams.screenBrightness
                }
                // Set new brightness (clamp between 0.0 and 1.0)
                layoutParams.screenBrightness = brightness.coerceIn(0f, 1f)
                window.attributes = layoutParams
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set screen brightness: ${e.message}")
        }
    }

    /**
     * Restore screen brightness to original value
     */
    private fun restoreScreenBrightness() {
        try {
            if (originalBrightness >= 0) {
                activity?.window?.let { window ->
                    val layoutParams = window.attributes
                    layoutParams.screenBrightness = originalBrightness
                    window.attributes = layoutParams
                    originalBrightness = -1f // Reset flag
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore screen brightness: ${e.message}")
        }
    }
    /* private fun showMeisheFilterSheet() {
         val sheet = MeisheFilterBottomSheet.newInstance()
         sheet.setOnFilterSelectedListener { filterName ->
             MeisheEffectsHelper.getInstance()
                 .setFilter(requireContext(), filterName)  // ✅ correct method name
         }
         sheet.show(parentFragmentManager, "MeisheFilter")
     }*/


    private fun setupMeishe() {
        // SDK already initialized in App.java — do NOT call init() again here.
        // A second init() with a different license silently fails and returns null,
        // causing setupMeishe/setupMeisheZegoBridge to be skipped entirely.
        val sc = NvsStreamingContext.getInstance()
        if (sc != null) {
            Log.d("MeisheSDK", "✅ NvsStreamingContext ready")
            MeisheEffectsHelper.getInstance().setupMeishe(requireContext())
            MeisheEffectsHelper.getInstance().setupMeisheZegoBridge()
            registerMeisheFirstMakeupLoaderUi()
        } else {
            Log.e("MeisheSDK", "❌ NvsStreamingContext null — check App.java initMeisheSDK()")
        }
    }

    /** First makeup apply per session — Lottie overlay + toast until preview ready. */
    private fun registerMeisheFirstMakeupLoaderUi() {
        MeisheEffectsHelper.setFirstMakeupLoadUiCallback(object :
            MeisheEffectsHelper.FirstMakeupLoadUiCallback {
            override fun onShow() {
                if (!isAdded) return
                val loader = bind?.meisheFirstMakeupLoader ?: return
                loader.root.visibility = View.VISIBLE
                loader.progress.playAnimation()
                Toast.makeText(
                    requireContext(),
                    getString(R.string.meishe_first_makeup_face_analysis_toast),
                    Toast.LENGTH_LONG
                ).show()
            }

            override fun onHide() {
                hideMeisheFirstMakeupLoaderOverlay()
            }
        })
    }

    private fun hideMeisheFirstMakeupLoaderOverlay() {
        val loader = bind?.meisheFirstMakeupLoader ?: return
        try {
            loader.progress.cancelAnimation()
        } catch (_: Exception) {
        }
        loader.root.visibility = View.GONE
    }


    private fun showMeisheFilterSheet(initialTopTab: Int = MeisheFilterBottomSheet.TAB_FILTER) {
        val sheet = MeisheFilterBottomSheet.newInstance(initialTopTab)
        sheet.setOnFilterSelectedListener { filterName ->
            MeisheEffectsHelper.getInstance().setFilter(requireContext(), filterName)  // correct method name
        }
        sheet.show(parentFragmentManager, "MeisheFilter")
    }
}
