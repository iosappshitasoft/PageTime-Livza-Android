package com.cashgate.chobi.Zego.pkbattle.activity

//import com.cashgate.chobi.Security.SecurityUtils
import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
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
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.Model.CreateStreamModel
import com.cashgate.chobi.Zego.StartLiveFragment.PusherService
import com.cashgate.chobi.Zego.TokenResponse
import com.cashgate.chobi.Zego.pkbattle.dialogs.LivePrivacyModeBtmSheet
import com.cashgate.chobi.Zego.pkbattle.fragments.VoiceEffectDialogUtil
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.components.effect.BeautyDialog
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.effect.bean.BeautyType
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.Constants
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.chobi.BlockedUser
import com.cashgate.chobi.chobi.MutualListActivity
import com.cashgate.chobi.chobi.profile.BottomSheetProfilePIc
import com.cashgate.chobi.databinding.ActivityPublishNewBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.meishe.MeisheEffectsHelper
import com.cashgate.chobi.meishe.MeisheFilterApiWarmup
import com.cashgate.chobi.meishe.MeisheFilterBottomSheet
import com.cashgate.chobi.model.FollowersResponse
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.api.CommonApi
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
import com.pusher.client.channel.PrivateChannel
import im.zego.zegoexpress.ZegoExpressEngine
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.Serializable
import java.net.MalformedURLException
import java.net.URL
import java.util.Arrays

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
 * Created by Karthik Muru on 23/01/25.
 * cashgate-chobi-android project.
 */

class StartLiveActivity : BaseActivity(), BottomSheetProfilePIc.onProfilePicChoosed {
    companion object {
        @JvmField
        var suppressMeisheClearForPkHandoff: Boolean = false
    }

    private val TAG = "StartLiveActivity"

    lateinit var bind: ActivityPublishNewBinding

    var title = "Chobi Live"
    var streamName: String = ""
    var streamToken: String = ""
    var inviteLink: String = ""
    var frontFacing: Boolean = true
    var enableCamera: Boolean = true
    var enableMic: Boolean = true
    lateinit var fadeOut: Animation
    var apiInterface: ApiInterface? = null

    var selectedMutual: List<ProfileResponse> = ArrayList()

    var selectedMutualId: java.util.ArrayList<String> = ArrayList()
    var permissions: List<String> =
        Arrays.asList(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
    private var beautyDialog: BeautyDialog? = null


    private val limitBlock = 10
    private var blockedUsersAdapter: BlockedUsersAdapter? = null

    private var followersAdapter: FollowersAdapter? = null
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




    override fun onNetworkChanged(isConnected: Boolean) {

    }

    override fun onResume() {
        super.onResume()
        App.setCurrentActivity(this)
        App.showFloatingIcon(getApplicationContext())
        // Set brightness to 80%
        setScreenBrightness(0.8f)
        // App.enableZEGOEffects() may finish after onCreate and replace the custom-video handler.
        // Re-assert Meishe-in-chain so filters apply to preview (same pipeline as StartLiveFragment).
        try {
            MeisheEffectsHelper.getInstance().setupMeisheZegoBridge()
        } catch (_: Exception) {
        }
    }
    
    override fun onPause() {
        super.onPause()
        // Restore original brightness
        restoreScreenBrightness()
    }
    
    override fun onDestroy() {
        hideMeisheFirstMakeupLoaderOverlay()
        try {
            if (!isChangingConfigurations) {
                if (suppressMeisheClearForPkHandoff) {
                    suppressMeisheClearForPkHandoff = false
                } else {
                    MeisheEffectsHelper.getInstance().setFilter(applicationContext, "None")
                }
            }
        } catch (_: Exception) {
        }
        MeisheEffectsHelper.setFirstMakeupLoadUiCallback(null)
        super.onDestroy()
        // Restore original brightness
        restoreScreenBrightness()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityPublishNewBinding.inflate(layoutInflater)

        CommonFun.setFullScreenActivity(this)
        overridePendingTransition(0, 0)
        setContentView(bind.root)
        // Set brightness to 80%
        setScreenBrightness(0.8f)
        //newly added
        //ZEGOSDKManager.getInstance().logoutRoom(null)

        suppressMeisheClearForPkHandoff = false
        try {
            MeisheEffectsHelper.getInstance().setFilter(applicationContext, "None")
            MeisheEffectsHelper.getInstance().resetEffectRenderPipelineForNewCameraSession()
        } catch (_: Exception) {
        }

        setupMeishe()
        initViews()
        bind.root.postDelayed({
            MeisheEffectsHelper.getInstance().scheduleArSceneEffectPrewarm()
        }, 500L)

        LocaleManager.updateResources(this, LocaleManager.getLanguageCode(this))
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        Constants.isInStream = true
        bind.publishContentLay.voicelay.setOnClickListener {
            VoiceEffectDialogUtil.showVoiceEffectBottomSheet(this)
        }

        if (AdminData.is_livestream == "0") {
            Toast.makeText(
                this@StartLiveActivity,
                getString(R.string.live_stream_service_unavailable),
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
        CommonApi.getAppDefaultData(this)
        requestPermissionIfNeeded(permissions) { allGranted, grantedList, deniedList -> }
        getIntentData()

        if (GetSet.getStreamToken().isNullOrEmpty()) {
            getStreamToken()
        }

        ClickEvents()

//        // Create video config with a preset (1080p recommended)
//        val videoConfig = ZegoVideoConfig(ZegoVideoConfigPreset.PRESET_360P)
//        // Override defaults if needed
//        videoConfig.setCaptureResolution(640,360)  // capture resolution
//        videoConfig.setEncodeResolution(640,360)   // encoded resolution
//        videoConfig.setVideoFPS(15)                   // 30 FPS for smoothness
//        videoConfig.setVideoBitrate(0)             // bitrate in kbps (2 kb good for 1080p)
//
//        // Apply video config before publishing
//        ZegoExpressEngine.getEngine().setVideoConfig(videoConfig)
    }

    private fun getStreamToken() {
        val call: Call<TokenResponse>? = apiInterface?.getStreamToken(
            GetSet.getUserId()
        )
        call?.enqueue(object : Callback<TokenResponse?> {
            override fun onResponse(
                call: Call<TokenResponse?>,
                response: Response<TokenResponse?>
            ) {
                val tokenResponse = response.body()
                Log.e(TAG, "streamToken : " + Gson().toJson(response.body()))
                if (tokenResponse != null) {
                    GetSet.setStreamToken(tokenResponse.stream_token)
                }
            }

            override fun onFailure(call: Call<TokenResponse?>, t: Throwable) {
            }
        })
    }

    private fun initViews() {
        pauseExternalAudio(this)
        // ExpressService.openCamera no-ops until connectUser() set currentUser (StartLiveFragment
        // often relies on App/MainActivity login; this activity may be opened standalone).
        GetSet.getName()?.let { name ->
            signInZEGOSDK(GetSet.getUserId(), name) { _, _ -> }
        }
        ZEGOSDKManager.getInstance().expressService.openCamera(true)
        ZEGOSDKManager.getInstance().expressService.openMicrophone(true)
        ZegoExpressEngine.getEngine().useFrontCamera(true)
        // Defer preview until TextureView is attached; re-register Zego↔Meishe bridge here so
        // enableCustomVideoProcessing + handler match the live surface (PK screen uses the same pattern).
        bind.hostView.post {
            try {
                MeisheEffectsHelper.getInstance().setupMeisheZegoBridge()
            } catch (_: Exception) {
            }
            bind.hostView.startPreviewOnly()
        }
        Glide.with(this)
            .load(GetSet.getUserImage())
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(bind.publishContentLay.userImage)
    }

    private fun ClickEvents() {
        bind.apply {
            publishContentLay.previewBeauty.setOnClickListener {
                try {
                    MeisheFilterApiWarmup.scheduleLiveStartMakeupPrefetch(applicationContext)
                } catch (_: Exception) {
                }
                showMeisheFilterSheet()
            }


            this?.publishContentLay?.beautyfilterLay?.setOnClickListener {
                try {
                    MeisheFilterApiWarmup.scheduleLiveStartMakeupPrefetch(applicationContext)
                } catch (_: Exception) {
                }

                showMeisheFilterSheet(MeisheFilterBottomSheet.TAB_BEAUTY)
            }


            this?.publishContentLay?.segmentationLay?.setOnClickListener {
                try {
                    MeisheFilterApiWarmup.scheduleLiveStartMakeupPrefetch(applicationContext)
                } catch (_: Exception) {
                }

                showMeisheFilterSheet(MeisheFilterBottomSheet.TAB_BACKGROUND)
            }



            publishContentLay.btnCancel.setOnClickListener {
                finish()
            }

            publishContentLay.edtTitle.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                }

                override fun afterTextChanged(p0: Editable) {
                    if (p0.length >= 80) {
                        Toast.makeText(
                            this@StartLiveActivity,
                            "you are reach out the limit..",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            })

            publishContentLay.btnCancelTips.setOnClickListener {
                publishContentLay.tipsLay.apply {
                    visibility = View.GONE
                    startAnimation(fadeOut)
                }
            }

            publishContentLay.btnGoLive.setOnClickListener {
                App.preventMultipleClick(it)
                if (NetworkReceiver.isConnected().not()) {
                    Toast.makeText(
                        this@StartLiveActivity,
                        getString(R.string.no_internet_connection),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    hideSoftKeyboard(this@StartLiveActivity)
                    pauseExternalAudio(this@StartLiveActivity)
                    it.isEnabled = false
                    openLiveModeDialog()
                }
            }
            publishContentLay.moderatorLay.setOnClickListener {
                showBlockedUsersBottomSheet("moderator")
            }


            publishContentLay.flipLay.setOnClickListener {
                frontFacing = !frontFacing
                ZegoExpressEngine.getEngine().useFrontCamera(frontFacing)
//                setFlipCameraLayView()
            }

            publishContentLay.cameraLay.setOnClickListener {
                enableCamera = !enableCamera
                ZEGOSDKManager.getInstance().expressService.openCamera(enableCamera)
                setCameraLayView()
            }

            publishContentLay.micLay.setOnClickListener {
                enableMic = !enableMic
                ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic)
                setMicLayView()
            }

            publishContentLay.liveCenterLay.setOnClickListener {
                finish()
            }
            publishContentLay.btnEdit.setOnClickListener {
                BottomSheetProfilePIc.getInstance(
                    supportFragmentManager,
                    this@StartLiveActivity
                )
            }

        }
    }

    private fun setFlipCameraLayView() {
        val color = if (frontFacing) ContextCompat.getColor(
            this,
            R.color.white
        ) else ContextCompat.getColor(this, R.color.colorPrimary)
        bind.publishContentLay.flipIcon.setColorFilter(color)
    }

    private fun setCameraLayView() {
        val color = if (enableCamera) ContextCompat.getColor(
            this,
            R.color.white
        ) else ContextCompat.getColor(this, R.color.colorPrimary)
        bind.publishContentLay.cameraIcon.setColorFilter(color)
    }

    private fun setMicLayView() {
        val color =
            if (enableMic) ContextCompat.getColor(this, R.color.white) else ContextCompat.getColor(
                this,
                R.color.colorPrimary
            )
        bind.publishContentLay.micIcon.setColorFilter(color)
    }

    private fun openLiveModeDialog() {
        LivePrivacyModeBtmSheet.getInstance(
            this,
            supportFragmentManager,"Live",
            onBtnClicked = { mode ->
                if (mode == "private") {
                    Intent(this, MutualListActivity::class.java)
                        .apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            putExtra("from", "publish")
                            putExtra(Constants.TAG_INTENT_DATA, selectedMutual as Serializable)
                            putExtra("mutualfollowers", selectedMutual.size)
                            startActivityForResult(this, 500)
                        }
                } else {
                    getStreamName(mode)
                }
            }
        )
    }

    private fun getStreamName(mode: String) {
        if (NetworkReceiver.isConnected()) {
            bind.publishContentLay.btnGoLive.isEnabled = false
            showProgress()
            ZEGOLiveStreamingManager.getInstance().init()
            apiInterface?.getLiveStreamName(
                GetSet.getUserId(),
                "single",""
            )?.enqueue(object : Callback<CreateStreamModel> {
                override fun onResponse(
                    call: Call<CreateStreamModel>,
                    response: Response<CreateStreamModel>
                ) {
                    if (response.isSuccessful) {
                        Log.e(TAG, "onResponse: CreateStream::" + Gson().toJson(response.body()))
                        if (response.body()?.status.toString() == Constants.TAG_TRUE) {
                            title = bind.publishContentLay.edtTitle.text.toString().trim().takeIf { it.isNotEmpty() } ?: "Chobi Live"
                            streamName = response.body()?.streamName.toString()
                            streamToken = response.body()?.stream_token.toString()
                            inviteLink = response.body()?.inviteLink.toString()
                            PrepareToLive(mode)
                        } else {
                            Toast.makeText(
                                this@StartLiveActivity,
                                response.body()?.message.toString() + "",
                                Toast.LENGTH_SHORT
                            ).show()
                            hideProgress()
                        }
                    } else {
                        bind.publishContentLay.btnGoLive.isEnabled = true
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
        if(userID.isNotBlank()){
        ZEGOSDKManager.getInstance().connectUser(userID, userName, callback)
        }
    }

    private fun PrepareToLive(mode: String) {
        Handler(Looper.getMainLooper()).postDelayed(Runnable {
            //saveCurrentBeautyFilters()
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

            try {
                MeisheEffectsHelper.getInstance().warmMakeupInstallCacheForPkHandoff(applicationContext)
            } catch (_: Exception) {
            }
            try {
                MeisheEffectsHelper.getInstance().prepareForPkHandoff()
            } catch (_: Exception) {
            }
            try {
                ZegoExpressEngine.getEngine().stopPreview()
            } catch (_: Exception) {
            }
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    MeisheEffectsHelper.getInstance().cleanupMeisheCaptureVideoFxIfAny()
                } catch (_: Exception) {
                }
            }, 300L)

            bind.publishContentLay.edtTitle.text.clear()
            bind.publishContentLay.btnGoLive.isEnabled = true

            signInZEGOSDK(
                GetSet.getUserId(),
                GetSet.getName()
            ) { errorCode, msg ->
                Log.e(TAG, "PrepareToLive: :::::Zego login errorcode:$errorCode , message: $msg")
                if (errorCode == 0 || errorCode == 6000111) {
                    Intent(this@StartLiveActivity, PkLiveStreamingActivity::class.java).apply {
                        val effectsMap = beautyDialog?.getSelectedEffectsWithValues()
                        if (effectsMap != null) {
                            putExtra("selected_effects", HashMap(effectsMap))
                            Log.d("EffectsSelected", Gson().toJson(effectsMap))
                        }
                        putExtra("from", "host")
                        putExtra("type", "single")
                        putExtra("cameraStatus", frontFacing)
                        putExtra("publisherName", GetSet.getName())
                        putExtra(StreamConstants.TAG_TITLE, title)
                        putExtra(StreamConstants.TAG_STREAM_NAME, streamName)
                        putExtra(StreamConstants.TAG_INVITE_LINK, inviteLink)
                        putExtra(StreamConstants.TAG_STREAM_TOKEN, streamToken)
                        putExtra("host", true)
                        putExtra("liveID", streamName)
                        putExtra("hostId", GetSet.getUserId())
                        putExtra("mode", mode)
                        putExtra("profile_verified", GetSet.getVerified_user())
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
                        try {
                            MeisheEffectsHelper.getInstance().clearHandoffFilterSelections()
                        } catch (_: Exception) {
                        }
                        hideProgress()
                        suppressMeisheClearForPkHandoff = true
                        startActivity(this)
                        finishAffinity() // Closes all activities in the current task
                    }
                }
            }

        }, 1000)
    }

    private fun getIntentData() {
        val intent = intent
        title = intent.getStringExtra(StreamConstants.TAG_TITLE).toString()
        streamName = intent.getStringExtra(StreamConstants.TAG_STREAM_NAME).toString()
        Log.d(TAG, "onCreatecheckname: $streamName")
        streamToken = intent.getStringExtra(StreamConstants.TAG_STREAM_TOKEN).toString()
        frontFacing = /*intent.getIntExtra(StreamConstants.TAG_LENS_FACING, lensFacing)*/true
        fadeOut = AnimationUtils.loadAnimation(this@StartLiveActivity, R.anim.fade_out_fast)
    }

    fun hideSoftKeyboard(activity: Activity) {
        try {
            val imm = activity.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            //Find the currently focused view, so we can grab the correct window token from it.
            var view = activity.currentFocus
            //If no view currently has focus, create a new one, just so we can grab a window token from it
            if (view == null) {
                view = View(activity)
            }
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun pauseExternalAudio(context: Context) {
        val manager = context.getSystemService(AUDIO_SERVICE) as AudioManager
        if (manager.isMusicActive) {
            Constants.isExternalPlay = true
            val i = Intent("com.android.music.musicservicecommand")
            i.putExtra("command", "pause")
            context.sendBroadcast(i)
        }
    }

    fun showProgress() {
        window.setFlags(
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        )
    }

    fun hideProgress() {
        /*Enable touch options*/
        window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
    }

    override fun onDataPass(uri: Uri?) {
        Glide.with(this)
            .load(uri)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(bind.publishContentLay.userImage)
    }


    private fun requestPermissionIfNeeded(
        permissions: List<String>,
        requestCallback: RequestCallback?
    ) {
        var allGranted = true
        for (permission in permissions) {
            if (ContextCompat.checkSelfPermission(
                    this,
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

        PermissionX.init(this).permissions(permissions)
            .onExplainRequestReason { scope: ExplainScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.permission_explain_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = this.getString(R.string.permission_explain_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = this.getString(R.string.permission_explain_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = this.getString(R.string.permission_explain_mic)
                        }
                    } else {
                        message = this.getString(R.string.permission_explain_camera_mic)
                    }
                }
                scope.showRequestReasonDialog(
                    deniedList as List<String>,
                    message!!,
                    getString(R.string.ok)
                )
            }.onForwardToSettings { scope: ForwardScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = this.getString(R.string.settings_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = this.getString(R.string.settings_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = this.getString(R.string.settings_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = this.getString(R.string.settings_mic)
                        }
                    } else {
                        message = this.getString(R.string.settings_camera_mic)
                    }
                }
                scope.showForwardToSettingsDialog(
                    deniedList as List<String>, message!!, getString(R.string.settings),
                    getString(R.string.cancel)
                )
            }.request { allGranted, grantedList, deniedList ->
                requestCallback?.onResult(
                    allGranted,
                    grantedList,
                    deniedList
                )
            }
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 500 && resultCode == RESULT_OK && data != null) {
            selectedMutual =
                data.getSerializableExtra(Constants.TAG_INTENT_DATA) as List<ProfileResponse>
            val builder = StringBuilder()
            selectedMutualId = java.util.ArrayList()
            selectedMutual.forEach {
                selectedMutualId.add(it.userId)
//                selectedMutualId.add(",")
                builder.append(it.name)
                builder.append(",")
            }
            builder.deleteCharAt(builder.length - 1)
            getStreamName("private")
        }
    }

    private fun saveCurrentBeautyFilters() {
        val prefs = getSharedPreferences("beauty_prefs", MODE_PRIVATE)
        val editor = prefs.edit()

        for (type in BeautyType.values()) {
            Log.e(TAG, BeautyType.values().toString())
            val value = ZEGOSDKManager.getInstance().effectsService.getBeautyValue(type)
            editor.putInt(type.name, value)
        }

        editor.apply()
    }

    private fun showBlockedUsersBottomSheet(type: String) {
        val view =
            LayoutInflater.from(this@StartLiveActivity)
                .inflate(R.layout.bottomsheet_blocked_users, null)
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

        val dialog = BottomSheetDialog(this@StartLiveActivity, R.style.BottomWhiteDialog1)
        dialog.setContentView(view)
        dialog.setCanceledOnTouchOutside(true)

        val bottomSheet =
            dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.layoutParams?.height =
            resources.getDimensionPixelSize(R.dimen.fixed_bottomsheet_height)


        followersAdapter = FollowersAdapter(followersList) { follower, isAdd ->
            val type = if (isAdd) "0" else "1"
            makeAsModerator("moderator", type, follower.userId.toString())
            follower.isprofilemoderator = if (isAdd) "true" else "false"
            followersAdapter?.notifyDataSetChanged()
        }

        try {
            recyclerFollowers.layoutManager = LinearLayoutManager(this@StartLiveActivity)
            recyclerFollowers.adapter = followersAdapter
        } catch (e: Exception) {

        }

        val blockedList = mutableListOf<BlockedUser.Result>()

        blockedUsersAdapter = BlockedUsersAdapter(blockedList) { user ->

            AlertDialog.Builder(this@StartLiveActivity)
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

        recyclerView.layoutManager = LinearLayoutManager(this@StartLiveActivity)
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
                loadFollowersList(
                    offsetFollowers,
                    limitBlock,
                    followersList,
                    recyclerFollowers,
                    swipeRefreshLayout,
                    noBlockUser
                )
            }

            recyclerFollowers.clearOnScrollListeners()
            recyclerFollowers.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(rv, dx, dy)
                    if (!rv.canScrollVertically(1) && !isFollowersLoading && !isLastPageFollowers) {
                        //  offsetFollowers++
                        offsetFollowers += limitBlock
                        loadFollowersList(
                            offsetFollowers,
                            limitBlock,
                            followersList,
                            recyclerFollowers,
                            swipeRefreshLayout,
                            noBlockUser
                        )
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
            playGiftAnimation(user.crown_url, holder.svgaCommenter, holder.itemView.context)
        }

        override fun getItemCount(): Int = userList.size

        private fun playGiftAnimation(
            isCrownUrl: String,
            svgaImageView: SVGAImageView,
            context: Context
        ) {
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
                    Toast.makeText(this@StartLiveActivity, t.localizedMessage, Toast.LENGTH_SHORT).show()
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
                    Toast.makeText(this@StartLiveActivity, t.localizedMessage, Toast.LENGTH_SHORT)
                        .show()
                }
            })
    }


    fun makeAsModerator(from: String, type: String, blockUserId: String) {
        val eventData = JsonObject().apply {
            addProperty("moderator_id", blockUserId)
            addProperty("user_id", com.cashgate.chobi.model.GetSet.getUserId())
            addProperty("api", "false")
            // 1 = block = true, 0 = unblock = false
            addProperty("moderator", if (type == "1") "false" else "true")
        }

        Log.e(TAG, "print Block User pusher params --> $eventData")
        pusherService?.makeAsModeratorNew(eventData)
            ?.enqueue(object : Callback<java.util.HashMap<String, String>> {
                override fun onResponse(
                    call: Call<java.util.HashMap<String, String>>,
                    response: Response<java.util.HashMap<String, String>>
                ) {
//                    Log.e(TAG, "Moderator onResponse: ${Gson().toJson(response)}")

                    if (response.isSuccessful) {
                        Log.i(TAG, "Moderator change success: ${response.body()}")
                    } else {
                        Log.e(TAG, "Moderator change failed: ${response.errorBody()?.string()}")
                    }
                }

                override fun onFailure(
                    call: Call<java.util.HashMap<String, String>>,
                    t: Throwable
                ) {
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
                scope.showRequestReasonDialog(
                    deniedList as List<String>,
                    message,
                    context.getString(R.string.ok)
                )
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
    
    /**
     * Set screen brightness to specified value (0.0 to 1.0)
     * @param brightness Brightness value between 0.0 (minimum) and 1.0 (maximum)
     */
    private fun setScreenBrightness(brightness: Float) {
        try {
            val layoutParams = window.attributes
            // Store original brightness if not already stored
            if (originalBrightness < 0) {
                originalBrightness = layoutParams.screenBrightness
            }
            // Set new brightness (clamp between 0.0 and 1.0)
            layoutParams.screenBrightness = brightness.coerceIn(0f, 1f)
            window.attributes = layoutParams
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
                val layoutParams = window.attributes
                layoutParams.screenBrightness = originalBrightness
                window.attributes = layoutParams
                originalBrightness = -1f // Reset flag
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to restore screen brightness: ${e.message}")
        }
    }

    private fun setupMeishe() {
        val sc = NvsStreamingContext.getInstance()
        if (sc != null) {
            MeisheEffectsHelper.getInstance().setupMeishe(this)
            MeisheEffectsHelper.getInstance().setupMeisheZegoBridge()
            registerMeisheFirstMakeupLoaderUi()
        } else {
            Log.e("MeisheSDK", "NvsStreamingContext null")
        }
    }

    private fun registerMeisheFirstMakeupLoaderUi() {
        MeisheEffectsHelper.setFirstMakeupLoadUiCallback(object :
            MeisheEffectsHelper.FirstMakeupLoadUiCallback {
            override fun onShow() {
                val loader = bind.meisheFirstMakeupLoader
                loader.root.visibility = View.VISIBLE
                loader.progress.playAnimation()
                Toast.makeText(
                    this@StartLiveActivity,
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
        val loader = bind.meisheFirstMakeupLoader
        try {
            loader.progress.cancelAnimation()
        } catch (_: Exception) {
        }
        loader.root.visibility = View.GONE
    }

    private fun showMeisheFilterSheet(initialTopTab: Int = MeisheFilterBottomSheet.TAB_FILTER) {
        val sheet = MeisheFilterBottomSheet.newInstance(initialTopTab)
        sheet.setOnFilterSelectedListener { filterName ->
            MeisheEffectsHelper.getInstance().setFilter(this@StartLiveActivity, filterName)  // correct method name
        }
        sheet.show(supportFragmentManager, "MeisheFilter")
    }
}


