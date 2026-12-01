package com.cashgate.chobi.Zego.liveaudioroom

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.PixelFormat
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.text.Spannable
import android.text.SpannableString
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
import android.view.inputmethod.InputMethodManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.legacy.view.ViewCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.airbnb.lottie.LottieAnimationView
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import com.cashgate.chobi.BuildConfig
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.Model.GiftList
import com.cashgate.chobi.Zego.Screenshare.LiveScreenShareActivity
import com.cashgate.chobi.Zego.StartLiveFragment
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.AudioFileDownloaderTask
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.CommentsAdapter
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.FileDownloaderTask
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.RechargeDialog
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.ApiCallViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.CohostRequest
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.PusherViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StreamViewModelFactory
import com.cashgate.chobi.Zego.pkbattle.Adapter.ColorsAdapter
import com.cashgate.chobi.Zego.pkbattle.activity.LeaderBoardActivity
import com.cashgate.chobi.Zego.pkbattle.activity.onCoHostClicked
import com.cashgate.chobi.Zego.pkbattle.components.RoomRequestListDialog
import com.cashgate.chobi.Zego.pkbattle.components.audioroom.LiveAudioRoomSeatContainer
import com.cashgate.chobi.Zego.pkbattle.components.audioroom.RoomRequestButton
import com.cashgate.chobi.Zego.pkbattle.dialogs.LiveViewersListBtmsheet
import com.cashgate.chobi.Zego.pkbattle.fragments.VoiceEffectDialogUtil
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestExtendedData
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestType
import com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom.LiveAudioRoomLayoutConfig
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.IZIMEventHandler
import com.cashgate.chobi.Zego.pkbattle.internal.utils.ToastUtil
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.chobi.BlockedUser
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.chobi.purchase.WalletActivity
import com.cashgate.chobi.databinding.ActivityLiveAudioRoomBinding
import com.cashgate.chobi.databinding.BottomSheetPkAudioMenuBinding
import com.cashgate.chobi.databinding.ItemGiftsBinding
import com.cashgate.chobi.databinding.ItemLoadingBinding
import com.cashgate.chobi.external.CustomLayoutManager
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.CommonResponse
import com.cashgate.chobi.model.ColorData
import com.cashgate.chobi.model.GemsStoreResponse
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.Gift
import com.cashgate.chobi.model.ProfileRequest
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.TransparentProgressDialog
import com.cashgate.chobi.utils.Util
import com.google.android.gms.tasks.Task
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.dynamiclinks.DynamicLink
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.ShortDynamicLink
import com.google.gson.Gson
import com.opensource.svgaplayer.SVGACallback
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import im.zego.zegoexpress.ZegoMediaPlayer
import im.zego.zegoexpress.callback.IZegoMediaPlayerEventHandler
import im.zego.zegoexpress.constants.ZegoAlphaLayoutType
import im.zego.zegoexpress.constants.ZegoMediaPlayerState
import im.zego.zegoexpress.constants.ZegoMultimediaLoadType
import im.zego.zegoexpress.constants.ZegoScenario
import im.zego.zegoexpress.constants.ZegoStreamResourceMode
import im.zego.zegoexpress.constants.ZegoUpdateType
import im.zego.zegoexpress.entity.ZegoCanvas
import im.zego.zegoexpress.entity.ZegoMediaPlayerResource
import im.zego.zegoexpress.entity.ZegoPlayerConfig
import im.zego.zegoexpress.entity.ZegoStream
import im.zego.zim.ZIM
import im.zego.zim.callback.ZIMRoomAttributesOperatedCallback
import im.zego.zim.entity.ZIMError
import im.zego.zim.entity.ZIMUserFullInfo
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.net.MalformedURLException
import java.net.URL


class LiveAudioRoomActivity : BaseActivity(), PurchasesUpdatedListener {


    private var first = false
    private var networkJob: Job? = null
    var apiInterface: ApiInterface? = null
    var blockedUsersAdapter: StartLiveFragment.BlockedUsersAdapter?=null
    private lateinit var slideInAnimation: TranslateAnimation
    private lateinit var slideOutAnimation: TranslateAnimation



    override fun onNetworkChanged(isConnected: Boolean) {
        Log.e(TAG, "onNetworkChanged: $isConnected")

        if (!isConnected) {
            // Start a 30s timer for disconnection
            networkJob?.cancel()
            networkJob = lifecycleScope.launch {
                delay(30_000) // wait 30 sec
                // If still disconnected after 30s, mark for cleanup
                first = true
                Log.e(TAG, "No network for 30s → first=true (ready to stop stream on reconnect)")
            }
        } else {
            // Network restored
            if (first) {
                // Only stop stream if disconnection lasted >= 30s
                first = false
                Log.e(TAG, "Reconnected after 30s → stopping stream")
                apiCallViewModel.stopStream("", liveID ?: "")
                pusherViewModel.livestopstream(GetSet.getUserId(), liveID ?: "")
                pusherViewModel.unSubscribeStreamGuest(liveID ?: "")
            } else {
                Log.e(TAG, "Reconnected before 30s → no cleanup")
            }
            // Always cancel pending timer
            networkJob?.cancel()
        }
    }


    private var binding: ActivityLiveAudioRoomBinding? = null
    private var seatLayoutConfig: LiveAudioRoomLayoutConfig? = null

    // Variable to track speaker state
    var isSpeakerOn = false

    private var ITEM_LIMIT = 8

    val giftLists = ArrayList<GiftList>()
    val giftListItems = ArrayList<GiftList>()
    var loopcount = 0
    var count = 0
    private lateinit var giftMediaPlayer: ZegoMediaPlayer
    private lateinit var giftSurfaceView: SurfaceView
    var remainingGiftCount = 0

    val guestRequestedUsers = mutableListOf<String>()
    private var currentCohostRequests: List<CohostRequest>? = null

    var edtMessageNew: EditText?= null

    companion object {
        var selected_gift_id = 0
        var publisherColor = 0
        var clickCount = 1
        var new_count = 0
        var giftPosition = 0
        var finalGiftPosition = -1
        var touch_count = 0
        var new_touch_count = 0
        var total_price = 0
        var gift_price = 0
        var isWelcomeMessageAdded = false

        var selectedUserNameForGift = ""
        var selectedUserIdForGift = ""

        lateinit var tv_lottie_count: TextView
        lateinit var tv_gift_name: TextView
        lateinit var tv_send_gift: TextView
        lateinit var tv_gift_count: TextView
        lateinit var txtsendall: TextView

        var roomRequestButton: RoomRequestButton?=null

        private var    rechargeDialog: RechargeDialog?=null

        var icon_type: String? = null
        var svga_file: String? = null
        var likes_count: String = "0"
        var html_video_file: String? = null
        var html_audio_file: String? = null

        private var animation_duration: Double = 5.0

        private var row_index = -1

        private var handler = Handler(Looper.getMainLooper())
        
        private var timeoutRunnable: Runnable? = null

        private var removeLayoutRunnable: Runnable? = null

        private var bottomDialogAccept: BottomSheetDialog? = null
        private var bottomDialogForGift: BottomSheetDialog? = null

        private var level_limit = 0

        private lateinit var pusherViewModel: PusherViewModel
        private lateinit var apiCallViewModel: ApiCallViewModel

        var liveID: String? = ""
        private val gemsList: MutableList<GemsStoreResponse.GemsList> = mutableListOf()

    }


    private val VIEW_TYPE_BANNER = 2

    var commentList = arrayListOf<HashMap<String?, String?>>()

    private var isCommentsScrolled = false
    private lateinit var commentsAdapter: CommentsAdapter

    private lateinit var recyclerStreamers: RecyclerView
    private lateinit var recyclerGifts: RecyclerView


    private lateinit var menuBinding: BottomSheetPkAudioMenuBinding

    var bottomSheetMenuDialog: BottomSheetDialog? = null
    private var commentEditDialog: BottomSheetDialog? = null

    private var apiInterfaceforProfile: com.cashgate.chobi.utils.api.ApiInterface? = null


    var TAG: String = "LiveAudioRoomActivity"
    private var previousItemCount = 0

    var tempGiftList = mutableListOf<Gift>()

    var gemsRecycler: RecyclerView? = null

    var inviteApiLink: String? = ""
    var inviteSocketLink: String? = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        timeoutRunnable = Runnable {
            val lastStreamId = SharedPref.getString("lastStreamId", "")
            if (!TextUtils.isEmpty(lastStreamId)) {
                pushStreamLeft(lastStreamId)
            }
        }
        
        binding = ActivityLiveAudioRoomBinding.inflate(layoutInflater)
        setContentView(binding!!.root)
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        rechargeDialog = RechargeDialog(this@LiveAudioRoomActivity,
           gemsList
        )
        val isHost = getIntent().getBooleanExtra("host", false)
        liveID = getIntent().getStringExtra("liveID")
        inviteApiLink = getIntent().getStringExtra(StreamConstants.TAG_INVITE_LINK);
        val enableMic = getIntent().getBooleanExtra("enableMic", false)
        Log.e(TAG, "onCreate: "+enableMic )
        menuBinding = BottomSheetPkAudioMenuBinding.inflate(layoutInflater)

        pusherViewModel = ViewModelProvider(this)[PusherViewModel::class.java]
        val apiInterface = com.cashgate.chobi.utils.api.ApiClient.getClient(applicationContext).create(ApiInterface::class.java)
        apiInterfaceforProfile = com.cashgate.chobi.utils.api.ApiClient.getClient(applicationContext).create(com.cashgate.chobi.utils.api.ApiInterface::class.java)

        apiCallViewModel = ViewModelProvider(this, StreamViewModelFactory(apiInterface!!, apiInterfaceforProfile!!))[ApiCallViewModel::class.java]

        // Initialize Pusher
        pusherViewModel.initPusher()
        pusherViewModel.subscribePrivateChannel(liveID ?: "", isHost, "" , "audio")


        onBackPressedDispatcher.addCallback(this) {
            // Called when back is pressed
            closeConfirmDialog(getString(R.string.stop_publish_description))
            // Remove `super.onBackPressed()` since it’s deprecated
        }

        playGiftAnimation(GetSet.Is_crown_url, binding?.header?.hadersvgaImage)

        commentsAdapter = CommentsAdapter(this, commentList, GetSet.getUserId(),
            object : CommentsAdapter.OnCommentClickListener {
                override fun onUserClicked(userId: String) {
                    getProfile(userId)
                }
            })

        val commentLayoutManager = CustomLayoutManager(this)
        commentLayoutManager.setScrollEnabled(true)
        binding?.liveMessageView?.layoutManager = commentLayoutManager
        binding?.liveMessageView?.adapter = commentsAdapter
        commentsAdapter.notifyDataSetChanged()

        binding?.liveMessageView?.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()
                val totalItemCount = layoutManager.itemCount

                if (dy < 0) {
                    // Scrolling up
                    if (previousItemCount == 0) {
                        previousItemCount = totalItemCount
                    }
                    isCommentsScrolled = true
                } else if (lastVisibleItem == totalItemCount - 1) {
                    isCommentsScrolled = false
                    binding?.bubbleView?.visibility = View.GONE
                    previousItemCount = 0
                }
            }
        })

        apiCallViewModel.getFreeGems(0)
        binding?.webView!!.settings.apply {
            javaScriptEnabled = true
            builtInZoomControls = false
            setSupportZoom(false)
        }
        binding?.webView?.clearCache(true)
        binding?.webView?.setBackgroundColor(Color.TRANSPARENT)
        GetSet.setHostImage(com.cashgate.chobi.addon.livestream.external.utils.GetSet.getImageUrl()?:"")


        apiCallViewModel.gemsList.observe(this) {
            gemsList.clear()
            gemsList.addAll(it)
            commentsAdapter.notifyDataSetChanged()
        }

        pusherViewModel.privateEventsComment.observe(this) { event ->
            event.getContentIfNotHandled()?.let {
                addComment(it)
            }
        }



        binding?.liveMessageView?.setOnTouchListener { v, event ->
            hideKeyboard() // Hide the keyboard when the parent layout is touched
            false
        }
        binding?.seatContainer?.setKickUserSeatDialog(object : LiveAudioRoomSeatContainer.KickUserCallback {
            override fun onUserKickedSuccess(userID: String, name: String?) {
                pusherViewModel.sendUserRemoveResponseViaPusher(userID,name?:"",liveID?:"","user_removes")
            }

            override fun onUserKickedFailed(userId: String?, errorMessage: String?) {

            }
        })

        binding?.seatContainer?.setBlockSeatDialog(object : LiveAudioRoomSeatContainer.BlackUserCallback{
            override fun onUserKickedSuccess(userID: String?, name: String?) {
                pusherViewModel.sendBlockComment("block","0",userID?:"",liveID?:"", GetSet.getUserId(),liveID?:"")
               // pusherViewModel.sendUserRemoveResponseViaPusher(userID?:"",name?:"",liveID?:"","user_removes")
            }

        })


        pusherViewModel.galaxyArrayLiveData.observe(this){ event ->
            event.getContentIfFresh(5000L)?.let {
                galaxyGiftAnimation(it)
            }
        }


        pusherViewModel.giftInfo.observe(this) { event ->
            val it = event.getContentIfFresh(5000L) ?: return@observe
            val iconType = it.iconType
            val tcount = it.giftCount
            val data = it.data


            when (iconType) {
                "svga" -> {
                    App.hideKeyboardActivity(this@LiveAudioRoomActivity)
                    val svgaFile = data.optString("svgatype_url")
                    giftLists.add(
                        GiftList(
                            iconType,
                            " ",
                            " ",
                            svgaFile,
                            "$tcount",
                            animation_duration
                        )
                    )
                    val giftList =
                        GiftList(iconType, " ", " ", svgaFile, "$tcount", animation_duration)
                    giftListItems.add(giftList)
                    if (giftListItems.size == 1) showGiftTest()
                }

                "html" -> {
                    App.hideKeyboardActivity(this@LiveAudioRoomActivity)
                    html_audio_file = AdminData.mediaURL + data.optString("gft_html_wav")
                    html_video_file = AdminData.mediaURL + data.optString("gft_html_icon")
                    loopcount = tcount
                    html_audio_file = html_audio_file?.replace("\"", "")
                    html_video_file = html_video_file?.replace("\"", "")
                    giftLists.add(
                        GiftList(
                            iconType,
                            html_video_file?:"",
                            html_audio_file?:"",
                            " ",
                            "$tcount",
                            animation_duration
                        )
                    )

                    val giftList = GiftList(
                        iconType,
                        html_video_file?:"",
                        html_audio_file?:"",
                        " ",
                        "$tcount",
                        animation_duration
                    )
                    giftListItems.add(giftList)
                    if (giftListItems.size == 1) showGiftTest()
                }

                "mp4" -> {
                    App.hideKeyboardActivity(this@LiveAudioRoomActivity)
                    repeat(tcount) {
                        val giftList = GiftList(
                            iconType,
                            AdminData.mediaURL + data.optString("gft_mp4_url").replace("\"", ""),
                            data.optString("giftdirection"),
                            "",
                            "$tcount",
                            animation_duration
                        )
                        giftListItems.add(giftList)
                    }
                    if (giftListItems.isNotEmpty()) showGiftTest()
                }
            }
        }

        ZEGOSDKManager.getInstance().expressService.addEventHandler(object :
            IExpressEngineEventHandler() {
            override fun onMicrophoneOpen(userID: String, open: Boolean) {
                val localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser()
                if (userID == localUser.userID) {
                    //binding?.liveBottomMenuBar?.btnToggleMic?.updateState(open)
                }
            }

            override fun onReceiveStreamAdd(userList: MutableList<ZEGOSDKUser?>?) {
            }
        })
        ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic)
        ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(enableMic)
        //binding?.liveBottomMenuBar?.btnToggleMic?.updateState(enableMic)
        if (TextUtils.isEmpty(liveID)) {
            finish()
            return
        }

        binding?.header?.userProfileImageNew?.let { imageView ->
            Glide.with(applicationContext)
                .load(GetSet.getUserImage())
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(imageView)
        }

        Glide.with(applicationContext)
            .load(GetSet.getUserImage())
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(binding?.imageBackground!!)

        binding?.header?.txtViewHeadingNew?.text = GetSet.getName()


        pusherViewModel.cohostRequestResult.observe(this@LiveAudioRoomActivity) { cohostRequest ->
            currentCohostRequests = cohostRequest
            RoomRequestListDialog(this@LiveAudioRoomActivity, currentCohostRequests?:emptyList())
            if(cohostRequest?.size !=0) {
                binding?.liveBottomMenuBar?.btnRoomSeat?.showRedPoint()
            }
        }

        pusherViewModel.privateEventsEnd.observe(this){ event ->
            event.getContentIfNotHandled()?.let {
                pusherViewModel.removeCohostRequestByUserId(it)
            }
        }

        binding?.liveBottomMenuBar.apply {
            //mic fun
//            this?.btnToggleMic?.setOnClickListener {
//                val microphoneOpen = ZEGOSDKManager.getInstance().expressService.isMicrophoneOpen()
//                Log.e("miro", "onCreate: " + microphoneOpen)
//                ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(microphoneOpen)
//            }
            this?.btnRoomSeat?.setOnClickListener {
                val dialog = RoomRequestListDialog(
                    this@LiveAudioRoomActivity,
                    pusherViewModel,
                    currentCohostRequests?:emptyList()
                )
                dialog.setRoomRequestType(RoomRequestType.REQUEST_TAKE_SEAT)
                dialog.show()
            }

             //   this?.btnAudioOutputButton?.open()

            this?.liveMenu?.setOnClickListener {
                bottomSheetMenuDialog = BottomSheetDialog(
                    this@LiveAudioRoomActivity,
                    R.style.Bottom_WhiteDialogNew
                )

                // Make sure the view has no parent
                (menuBinding.root.parent as? ViewGroup)?.removeView(menuBinding.root)

                bottomSheetMenuDialog?.setContentView(menuBinding.root)
                bottomSheetMenuDialog?.show()
            }


            this?.txtcom?.setOnClickListener {
                topBottomSheet()
            }
            this?.btnGiftLay?.setOnClickListener { v ->
                App.preventMultipleClick(v)
                openGiftDialog("", "", GetSet.getName(), GetSet.getUserId())
            }
            this?.share?.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, inviteSocketLink)
                }
                startActivity(Intent.createChooser(intent, getString(R.string.share_link)))
            }
        }

        pusherViewModel.privateEventsUserJoin.observe(this) { event ->
            event.getContentIfNotHandled()?.let {
                userJoinCommon(it)
            }
        }


        pusherViewModel.entranceEffectInfo.observe(this) { event ->
            event.getContentIfNotHandled()?.let { effectUrl ->
                val giftList = GiftList("mp4", effectUrl, "", effectUrl, "0", animation_duration)
                entranceEffect(giftList)
            }
        }

        roomRequestButton = binding?.liveBottomMenuBar?.btnRoomSeat


        pusherViewModel.updated_gem.observe(this) {
            updateGemFromPkChannel(it ?: "")
        }

        pusherViewModel.streamDetailsViewersInfo.observe(this) {
            binding?.header?.textViewViewerscount?.text =
                it?.watchCount?.let { Util.formatNumberToAbbreviation(it.toLong()) } ?: "0"
        }

        binding?.header?.textViewViewerscount?.setOnClickListener { v ->
            App.preventMultipleClick(v)
            // nov29
            getStreamViewersInfo("viewers")
        }

        apiCallViewModel.stopStreamResult.observe(this) {
            val intent = Intent(this@LiveAudioRoomActivity, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding?.header?.imgClose?.setOnClickListener {
            closeConfirmDialog(getString(R.string.stop_publish_description))
        }


        menuBinding.apply {
            this.switchAudio.isChecked = enableMic
            this.switchAudio2.isChecked = true
            this.switchAudio.setOnClickListener {
                val microphoneOpen = ZEGOSDKManager.getInstance().expressService.isMicrophoneOpen()
                ZEGOSDKManager.getInstance().expressService.openMicrophone(!microphoneOpen)
            }
            this.switchAudio2.setOnClickListener {
                isSpeakerOn = !isSpeakerOn
                ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(isSpeakerOn)
            }

            this.zegoViocelay.setOnClickListener {
                bottomSheetMenuDialog?.dismiss()
                VoiceEffectDialogUtil.showVoiceEffectBottomSheet(this@LiveAudioRoomActivity)
            }
            this.blockUserLay.setOnClickListener {
                showBlockedUsersBottomSheet()
            }
        }




        binding?.textLevell?.setOnClickListener { v ->
            App.preventMultipleClick(v)
            val from = "hour"
            LeaderBoardActivity.getInstance(
                supportFragmentManager,
                from,
                "",
                "",
                "",
                this@LiveAudioRoomActivity,
                object : onCoHostClicked {
                    override fun onUserTapped(x: Float, y: Float) {}
                    override fun onCoHostClick(userId: String?, type: String?, userName: String?, v: View?) {
                        Log.e(TAG, "onCoHostClick: "+userId+"  "+ type + " "+ userName)
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "")
                        }
                    }
                    override fun onFirstItemSizeCalculated(width: Int, height: Int, viewtype: Int) {}
                    override fun onZoneTimeClicked(str: MutableMap<String, String>?) {}
                    override fun onLeaderBoardClick(stream: com.cashgate.chobi.Zego.Model.LeaderBoardUser.Stream?, type: String?, userId: String?) {
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "")
                        }
                    }
                    override fun onSendRequest(from: String?, name: String?, userId: String?, position: String?) {}
                },
                ""
            )
        }

        binding?.header?.ranking?.setOnClickListener { v ->
            App.preventMultipleClick(v)
            val from = "mls"
            LeaderBoardActivity.getInstance(
                supportFragmentManager,
                from,
                "",
                "",
                "",
                this@LiveAudioRoomActivity,
                object : onCoHostClicked {
                    override fun onUserTapped(x: Float, y: Float) {}
                    override fun onCoHostClick(userId: String?, type: String?, userName: String?, v: View?) {
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "")
                        }
                    }
                    override fun onFirstItemSizeCalculated(width: Int, height: Int, viewtype: Int) {}
                    override fun onZoneTimeClicked(str: MutableMap<String, String>?) {}
                    override fun onLeaderBoardClick(stream: com.cashgate.chobi.Zego.Model.LeaderBoardUser.Stream?, type: String?, userId: String?) {
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "")
                        }
                    }
                    override fun onSendRequest(from: String?, name: String?, userId: String?, position: String?) {}
                },
                ""
            )
        }

        // two rows, four columns
        seatLayoutConfig = LiveAudioRoomLayoutConfig()
        seatLayoutConfig!!.rowSpacing = Utils.dp2px(8f, getResources().getDisplayMetrics())

        binding!!.seatContainer.setRoleCheckListener(object : LiveAudioRoomSeatContainer.RoleCheckListener {
            override fun onRoleChecked(userId: String, role: LiveAudioRoomSeatContainer.UserRole) {
                //viwer send the cohost and host send git fun
                //openGiftDialog("",userId)
                //getProfile(userId)
            }
        })

        ZEGOLiveAudioRoomManager.getInstance().init(seatLayoutConfig)
        binding!!.seatContainer.setLayoutConfig(seatLayoutConfig)
        ZEGOSDKManager.getInstance().expressService.openCamera(false)
        ZEGOSDKManager.getInstance().expressService.addEventHandler(object :
            IExpressEngineEventHandler() {
            override fun onRoomStreamUpdate(
                roomID: String?, updateType: ZegoUpdateType?, streamList: ArrayList<ZegoStream>,
                extendedData: JSONObject?
            ) {
                super.onRoomStreamUpdate(roomID, updateType, streamList, extendedData)
                for (zegoStream in streamList) {
                    if (updateType == ZegoUpdateType.ADD) {
                        val config = ZegoPlayerConfig()
                        config.resourceMode = ZegoStreamResourceMode.ONLY_RTC
                        ZEGOSDKManager.getInstance().expressService.startPlayingStream(
                            zegoStream.streamID,
                            config
                        )
                    } else {
                        ZEGOSDKManager.getInstance().expressService.stopPlayingStream(zegoStream.streamID)
                    }
                }
            }
        })

        val chatRoom = ZegoScenario.HIGH_QUALITY_CHATROOM
        ZEGOSDKManager.getInstance().loginRoom(liveID, chatRoom, object : ZEGOSDKCallBack {
            override fun onResult(errorCode: Int, message: String?) {
                if (errorCode != 0) {
                    Log.e(TAG, "onRoomLoginResult: error: " + errorCode)
                    finish()
                } else {
                    if (isHost) {
                        ZEGOLiveAudioRoomManager.getInstance().setHostAndLockSeat()
                        ZEGOLiveAudioRoomManager.getInstance()
                            .takeSeat(0, object : ZIMRoomAttributesOperatedCallback {
                                override fun onRoomAttributesOperated(
                                    roomID: String?,
                                    errorKeys: ArrayList<String?>?,
                                    errorInfo: ZIMError?
                                ) {
                                    // Enforce mic state after seat assignment
                                    ZEGOSDKManager.getInstance().expressService.openMicrophone(enableMic)
                                   // binding?.liveBottomMenuBar?.btnToggleMic?.updateState(enableMic)
                                }
                            })
                    }
                    initListenerAfterLoginRoom()
                }
            }
        })
        getstreamLink()
    }




    private fun getStreamViewersInfo(from: String) {
        LiveViewersListBtmsheet.getInstance(
            from,
            liveID ?: "",
            guestRequestedUsers,
            { viewer ->
                //getProfile(viewer.userId, "profile")
                null
            },
            { viewer ->
            },
            {
                openGiftDialog("", "", GetSet.getName(), GetSet.getUserId())
                null
            }
        ).show(supportFragmentManager, "LiveViewersList")
    }

    private fun initListenerAfterLoginRoom() {
        ZEGOSDKManager.getInstance().zimService.addEventHandler(object : IZIMEventHandler() {
            override fun onOutgoingRoomRequestAccepted(requestID: String?, extendedData: String?) {
                val data = RoomRequestExtendedData.parse(extendedData)
                if (data != null && data.roomRequestType == RoomRequestType.REQUEST_TAKE_SEAT) {
                    val seatIndex = ZEGOLiveAudioRoomManager.getInstance().findFirstAvailableSeatIndex()
                    if (seatIndex != -1) {
                        ZEGOLiveAudioRoomManager.getInstance()
                            .takeSeat(seatIndex, object : ZIMRoomAttributesOperatedCallback {
                                override fun onRoomAttributesOperated(
                                    roomID: String?, errorKeys: ArrayList<String?>?,
                                    errorInfo: ZIMError?
                                ) {
                                }
                            })
                    } else {
                        ToastUtil.show(this@LiveAudioRoomActivity, "Cannot find available seat")
                    }
                }
            }

            override fun onUserInfoUpdated(zim: ZIM?, info: ZIMUserFullInfo) {
                Handler(Looper.getMainLooper()).postDelayed({
                    binding?.seatContainer?.onUserAvatarUpdated(
                        info.baseInfo.userID,
                        GetSet.getUserImage()
                    )
                }, 2000) // 2000 ms = 2 seconds delay
            }
        })
    }

    override fun onPause() {
        super.onPause()
        SharedPref.putLong(com.cashgate.chobi.addon.livestream.external.utils.Constants.KEY_LAST_BG_TIME, System.currentTimeMillis())
        timeoutRunnable?.let { handler.postDelayed(it, com.cashgate.chobi.addon.livestream.external.utils.Constants.TIMEOUT_MS.toLong()) }
        if (isFinishing()) {
            ZEGOLiveAudioRoomManager.getInstance().leave()
        }
    }

    private fun updateGemFromPkChannel(eventData: String) {
        try {
            val data = JSONObject(eventData)

            if (!data.isNull("user_id")) {
                val userId2 = data.optString("user_id")
                val earnedGem2 = data.optInt("earned_gem")

                Log.e("PrakashMani", "Gem Earned8::: $userId2")
                Log.e("PrakashMani", "Gem Earned8::: ${GetSet.getUserId()}")

                if (userId2.equals(GetSet.getUserId(), ignoreCase = true)) {
                    binding?.header?.tvDiamond?.text =
                        Util.formatNumberToAbbreviation(earnedGem2.toLong())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun pushStreamLeft(lastStreamId: String) {
        apiInterface?.pushStreamerLeft(
            com.cashgate.chobi.model.GetSet.getUserId(),
            lastStreamId
        )?.enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                ZEGOSDKManager.getInstance().logoutRoomWithRoomID(
                    SharedPref.getString("lastStreamId", ""),
                    object : ZEGOSDKCallBack {
                        override fun onResult(errorCode: Int, message: String) {
                            Log.e("AppLifecycle11", "onResult: :::::LastStreamId:::" + SharedPref.getString("lastStreamId", "") + "::::::" + errorCode + "::::" + message)
                            SharedPref.getString("lastStreamId", "")
                            SharedPref.getString("pkInfo", "")
                        }
                    }
                )
                val intent = Intent(this@LiveAudioRoomActivity, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finish()
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                val intent = Intent(this@LiveAudioRoomActivity, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                startActivity(intent)
                finish()
            }
        })
    }

    private fun closeConfirmDialog(message: String) {
        val builder = AlertDialog.Builder(this@LiveAudioRoomActivity)
        builder.setMessage(message)
        builder.setPositiveButton(getString(R.string.okay)) { dialog, _ ->
            apiCallViewModel.stopStream("", liveID ?: "")
            pusherViewModel.livestopstream(GetSet.getUserId(), liveID ?: "")
            pusherViewModel.unSubscribeStreamGuest(liveID ?: "")
            pusherViewModel.emitHostLeave(liveID ?: "")
        }

        builder.setNegativeButton(getString(R.string.no)) { dialog, _ ->
            dialog.cancel()
        }

        val dialog = builder.create()
        dialog.show()

        var typeface: Typeface? = null
        try {
            typeface = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                resources.getFont(R.font.font_regular)
            } else {
                ResourcesCompat.getFont(this, R.font.font_regular)
            }
        } catch (e: Exception) {
            // ignored
        }

        dialog.findViewById<TextView>(android.R.id.message)?.typeface = typeface
        dialog.findViewById<Button>(android.R.id.button1)?.typeface = typeface
        dialog.findViewById<Button>(android.R.id.button2)?.typeface = typeface
    }


    private fun addComment(map: HashMap<String?, String?>) {
        commentEditDialog?.let { dialog ->
            if (dialog.isShowing && !isFinishing && !isDestroyed) {
                dialog.dismiss()
            }
        }
        // ✅ If it's a "welcome" comment, ensure only one exists
        val type = map["type"] ?: ""
        if (type == "welcome") {
            val alreadyHasWelcome = commentList.any { it["type"] == "welcome" }
            if (alreadyHasWelcome) {
                // Skip adding duplicate welcome
                return
            }
        }

        isWelcomeMessageAdded = true
        commentList.add(map)

        if (isCommentsScrolled) {
            showNewItemsCount()
        } else {
            commentsAdapter.notifyItemInserted(commentList.size - 1)
            // Use post to ensure scrolling happens after layout
            binding?.liveMessageView?.post {
                binding?.liveMessageView?.smoothScrollToPosition(commentList.size - 1)
            }
        }
    }


    private fun showNewItemsCount() {
        val currentItemCount = commentList.size
        val newItemsCount = currentItemCount - previousItemCount

        if (newItemsCount > 0) {
            binding?.bubbleView?.text = getString(
                R.string.d_new_comments,
                Util.formatArToNumber(newItemsCount.toString())
            )
            binding?.bubbleView?.visibility = View.VISIBLE
        } else {
            binding?.bubbleView?.visibility = View.GONE
        }

        commentsAdapter.notifyItemInserted(commentList.size - 1)

        binding?.bubbleView?.setOnClickListener {
            binding?.liveMessageView?.smoothScrollToPosition(commentList.size - 1)
            isCommentsScrolled = false
            previousItemCount = 0
            binding?.bubbleView?.visibility = View.GONE
        }
    }

    private fun showBlockedUsersBottomSheet() {
        val view = LayoutInflater.from(this).inflate(R.layout.bottomsheet_blocked_users, null)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerBlockedUsers)
        val swipeRefreshLayout = view.findViewById<SwipeRefreshLayout>(R.id.swipeRefreshLayout)
        val noBlockUser = view.findViewById<LinearLayout>(R.id.no_block_user)

        val dialog = BottomSheetDialog(this, R.style.BottomWhiteDialog1)
        dialog.setContentView(view)

        val blockedList = mutableListOf<BlockedUser.Result>()
        blockedUsersAdapter = StartLiveFragment.BlockedUsersAdapter(blockedList, { user ->
            // remove from local list and update UI
            val alertDialog = AlertDialog.Builder(this)
                .setTitle(getString(R.string.user_unblc))
                .setMessage(getString(R.string.are_you_sure_wantto_unblock))
                .setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.yes), null) // handle click later
                .create()

            alertDialog.setOnShowListener {
                val yesButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                val noButton = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                noButton.setOnClickListener {
                    dialog.dismiss()
                    alertDialog.dismiss()
                }
                yesButton.setOnClickListener {
                    try {
                        blockedList.remove(user)
                        blockedUsersAdapter?.notifyDataSetChanged()
                        dialog.dismiss()
                        pusherViewModel.sendBlockComment("block","1",user.userId?:"",liveID?:"", GetSet.getUserId(),liveID?:"")
                        alertDialog.dismiss()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }

            alertDialog.show()
        },)

        val layoutManager = LinearLayoutManager(this)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = blockedUsersAdapter

        var offset_block = 0
        var isLastPage = false
        val isLoading = false
        blockedList.clear()
        blockedUsersAdapter?.notifyDataSetChanged()

        // Load first page
        loadBlockedUsersPaginated(
            offset_block,
            100,
            blockedList,
            swipeRefreshLayout,
            recyclerView,
            noBlockUser
        )

        // Pull-to-refresh
        swipeRefreshLayout.setOnRefreshListener {
            offset_block = 0
            isLastPage = false
            blockedList.clear()
            blockedUsersAdapter?.notifyDataSetChanged()

        }

        // Load more when scrolled to bottom
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                if (!rv.canScrollVertically(1) && !isLoading && !isLastPage) {
                    offset_block++
                    loadBlockedUsersPaginated(
                        offset_block,
                        100,
                        blockedList,
                        swipeRefreshLayout,
                        recyclerView,
                        noBlockUser
                    )
                }
            }
        })

        dialog.show()
    }

    private fun loadBlockedUsersPaginated(
        offset: Int,
        limit: Int,
        list: MutableList<BlockedUser.Result>,
        swipeRefreshLayout: SwipeRefreshLayout,
        recyclerView: RecyclerView,
        noBlockUser: LinearLayout,
    ) {
        //isLoading = true
        swipeRefreshLayout.isRefreshing = true

        if (apiInterface == null) return

        apiInterface?.getBlockedUsers(com.cashgate.chobi.addon.livestream.external.utils.GetSet.getUserId(), offset, limit)
            ?.enqueue(object : Callback<BlockedUser> {
                override fun onResponse(call: Call<BlockedUser>, response: Response<BlockedUser>) {
                    // isLoading = false
                    swipeRefreshLayout.isRefreshing = false

                    if (response.isSuccessful && response.body()?.status == "true") {
                        val results = response.body()?.result ?: emptyList()
                        if (offset == 0 && results.isEmpty() && list.isEmpty()) {
                            // First page and truly empty -> show empty view only now
                            noBlockUser.visibility = View.VISIBLE
                            recyclerView.visibility = View.GONE
                        } else {
                            noBlockUser.visibility = View.GONE
                            recyclerView.visibility = View.VISIBLE
                            list.addAll(results)
                            if (results.size < limit) {
                                //isLastPage = true
                            }
                            blockedUsersAdapter?.notifyDataSetChanged()
                        }
                    } else {
                        // Do not show empty state unless it's truly empty on first page
                        if (offset == 0 && list.isEmpty()) {
                            noBlockUser.visibility = View.VISIBLE
                            recyclerView.visibility = View.GONE
                        } else {
                            noBlockUser.visibility = View.GONE
                        }
                    }
                }

                override fun onFailure(call: Call<BlockedUser>, t: Throwable) {
                    // isLoading = false
                    swipeRefreshLayout.isRefreshing = false
                    // Keep current content; don't show empty state on failures
                    noBlockUser.visibility = View.GONE
                    Toast.makeText(applicationContext, t.localizedMessage ?: "Something went wrong", Toast.LENGTH_SHORT).show()
                }
            })
    }


    @SuppressLint("InflateParams")
    fun openGiftDialog(from: String, gftId: String, name: String, userId: String) {
        touch_count = 0
        gift_price = 0
        clickCount = 1
        new_count = 0
        finalGiftPosition = -1
        total_price = 0
        selectedUserNameForGift = name
        selectedUserIdForGift = userId

        val bottomSheet = layoutInflater.inflate(R.layout.mls_layout_send_gift, null)
        bottomDialogForGift = BottomSheetDialog(this, R.style.BottomHashTagDialogNew).apply {
            setContentView(bottomSheet)
        }
        bottomSheet.layoutParams?.height = ViewGroup.LayoutParams.WRAP_CONTENT

        BottomSheetBehavior.from(bottomSheet.parent as View).apply {
            isDraggable = false // Prevent vertical swipe dismiss
        }

        val linear_gift_layout: LinearLayout = bottomSheet.findViewById(R.id.linear_gift_layout)
        val rechargeLay: LinearLayout = bottomSheet.findViewById(R.id.rechargeLay)
        val walletlay: LinearLayout = bottomSheet.findViewById(R.id.walletLay)
        val recycler_gifts: RecyclerView = bottomSheet.findViewById(R.id.recycler_gifts)
        val lay_gift_slection: LinearLayout = bottomSheet.findViewById(R.id.lay_gift_slection)
        tv_gift_name = bottomSheet.findViewById(R.id.tv_gift_name)
        tv_gift_count = bottomSheet.findViewById(R.id.tv_gift_count)
        tv_send_gift = bottomSheet.findViewById(R.id.tv_send_gift)
        txtsendall = bottomSheet.findViewById(R.id.txtsendall)

        // Premium Section
        val premiumLay: LinearLayout = bottomSheet.findViewById(R.id.premiumLay)
        val recyclerViewColor: RecyclerView = bottomSheet.findViewById(R.id.recyclerViewColor)
        premiumLay.visibility = if (GetSet.getLevel() >= 60) View.VISIBLE else View.GONE

        val colorList = CommonFun.getColorList(this)

        val selectedId = GetSet.getTextcolor()
            ?.takeIf { it.isNotBlank() }
            ?.toIntOrNull() ?: 0

        val defaultPosition = colorList.indexOfFirst { it.id == selectedId }.takeIf { it >= 0 } ?: 0

        val colorAdapter = ColorsAdapter(this, colorList,
            object : ColorsAdapter.OnColorSelectedListener {
                override fun onColorSelected(colorHex: String, colorId: Int) {
                    Log.d("ColorSelected", "Color HEX: $colorHex, colorid: $colorId")
                     callSetColorApi(colorHex, colorId)
                }
            }
        )


        recyclerViewColor.apply {
            layoutManager = LinearLayoutManager(
                this@LiveAudioRoomActivity,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = colorAdapter
        }
        colorAdapter.setSelectedPosition(defaultPosition)

        // Send All Button
        txtsendall.visibility = if (from == "Multiple") View.VISIBLE else View.GONE
        linear_gift_layout.visibility = View.VISIBLE
        lay_gift_slection.visibility = View.GONE

        if (!isFinishing && !isDestroyed) {
            bottomDialogForGift?.takeIf { !it.isShowing }?.show()
        }


        loadItems(from, gftId, recycler_gifts)


        // Wallet Click
        walletlay.setOnClickListener {
            App.preventMultipleClick(walletlay)
            bottomDialogForGift?.dismiss()
            val giftIntent = Intent(this, WalletActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            startActivity(giftIntent)
        }
        // rechargeLay.visibility = View.GONE
//
//        // Recharge Click
        rechargeLay.setOnClickListener {
            if (!GetSet.isIsProfileVerified() && GetSet.getCoinPurchaseCount() > 3) {
                //  getProfile(GetSet.getUserId(), "recharge")
            } else {
                val rechargeDialog = RechargeDialog(this@LiveAudioRoomActivity, gemsList)
                rechargeDialog.show()
            }
        }
    }


    private fun loadItems(from: String, gftId: String, recycler_gifts: RecyclerView) {
        ITEM_LIMIT = AdminData.live_giftList.size
        val start = 0 * ITEM_LIMIT
        var end = start + (ITEM_LIMIT - 1)

        end = if (end >= AdminData.live_giftList.size) {
            AdminData.live_giftList.size - 1
        } else {
            end
        }

        loadGifts(start, end, from, gftId, recycler_gifts)
    }

    private fun loadGifts(
        start: Int,
        end: Int,
        from: String,
        gftId: String,
        recycler_gifts: RecyclerView
    ) {
        tempGiftList = ArrayList()
        for (i in start..end) {
            tempGiftList.add(AdminData.live_giftList[i])
        }

        val giftAdapter = GiftAdapter(applicationContext, tempGiftList)

        recycler_gifts.setHasFixedSize(true)
        recycler_gifts.layoutManager = GridLayoutManager(
            this@LiveAudioRoomActivity,
            4,
            GridLayoutManager.VERTICAL,
            false
        )

        // Disable nested scrolling so RecyclerView can scroll independently
        recycler_gifts.isNestedScrollingEnabled = false
        ViewCompat.setNestedScrollingEnabled(recycler_gifts, false)

        // Make sure the RecyclerView itself handles touch, not the BottomSheet
        recycler_gifts.setOnTouchListener { v, event ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

        recycler_gifts.adapter = giftAdapter
        giftAdapter.notifyDataSetChanged()

        //  Log.e(TAG, "loadGifts: ::::::::$level_limit")

        if (from.equals("galaxyGift", ignoreCase = true)) {
            for (i in tempGiftList.indices) {
                if (tempGiftList[i].giftId.equals(gftId, ignoreCase = true)) {
                    val gift = tempGiftList[i]
                    if (gift.giftGems < level_limit) {
                        recycler_gifts.smoothScrollToPosition(i)
                        selected_gift_id = i
                        touch_count = 1
                        gift_price = gift.giftGems
                        total_price = gift.giftGems * 1
                        tv_gift_name.text = gift.giftTitle
                        tv_gift_count.text = touch_count.toString()
                        icon_type = gift.iconType
                        animation_duration = gift.animation_duration

                        when (icon_type) {
                            "svga" -> {
                                svga_file = gift.gftSvgaIcon
                            }

                            "html" -> {
                                html_video_file = gift.gftHtmlIcon
                                html_audio_file = gift.gft_html_wav
                            }

                            else -> {
                                html_video_file = gift.gft_mp4_url
                                html_audio_file = gift.giftdirection
                            }
                        }

                        giftPosition = i
                        row_index = i
                        giftAdapter.notifyDataSetChanged()
                        finalGiftPosition = giftPosition
                    }
                    break
                }
            }
        } else {
            row_index = -1
        }
    }


    private fun topBottomSheet() {
        val commentSentDialog = layoutInflater.inflate(R.layout.bottom_lay, null)
        commentEditDialog = BottomSheetDialog(this, R.style.DialogKeyBoardStyle)

        commentEditDialog?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
        commentEditDialog?.setContentView(commentSentDialog)
        commentEditDialog?.behavior?.isHideable = true
        commentEditDialog?.setCanceledOnTouchOutside(true)

        edtMessageNew = commentSentDialog.findViewById(R.id.edtMessage_new)
        val btnSendNew: ImageView = commentSentDialog.findViewById(R.id.btnSend_new)

        edtMessageNew?.requestFocus()

        edtMessageNew?.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                commentEditDialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
            } else {
                commentEditDialog?.dismiss()
            }
        }

        btnSendNew.setOnClickListener {
            if (edtMessageNew?.text.isNullOrEmpty()) {
                App.makeToast(getString(R.string.enter_your_message))
            } else {
                pusherViewModel.sendChat(
                    "",
                    GetSet.getName(),
                    GetSet.getName(),
                    liveID ?: "",
                    GetSet.getUserId(),
                    edtMessageNew?.text.toString(),
                    GetSet.Is_crown_url
                )
            }
        }

        commentEditDialog?.show()
    }

    fun Activity.hideKeyboard() {
        val view = currentFocus ?: View(this)
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun userJoinCommon(map: HashMap<String?, String?>) {
        Log.e(TAG, "userjoined : ${Gson().toJson(map)}")
        binding?.userJoin?.visibility = View.VISIBLE
        binding?.itemLayJoined.apply {
            val txtLabel = this?.txtJoinedText
            val txtName = this?.txtJoined
            txtLabel?.paint?.shader = null
            txtLabel?.invalidate()
            txtName?.paint?.shader = null
            txtName?.invalidate()

            if (com.cashgate.chobi.helper.LocaleManager.isRTL()) {
                txtLabel?.text = "انضم"
            } else {
                txtLabel?.text = "Joined"
            }

            val userLevelStr = map["user_level"]
            if (!userLevelStr.isNullOrEmpty()) {
                val number = userLevelStr.toIntOrNull() ?: 0
                if (number >= 60) {
                    val textColor = map["text_color"]
                    Log.e(TAG, "textcolor : $textColor")
                    txtLabel?.let { label ->
                        val width = label.paint.measureText(label.text.toString())
                        val colors = CommonFun.getTextColorGradient(textColor)
                        val textShader = LinearGradient(
                            0f, 0f, width, label.textSize,
                            colors, null, Shader.TileMode.REPEAT
                        )
                        label.paint.shader = textShader
                        label.invalidate()
                        txtName?.paint?.shader = textShader
                        txtName?.invalidate()
                    }
                } else if (number >= 40) {
                    val textColor40 = map["text_color"]
                    txtLabel?.let { label ->
                        val width = label.paint.measureText(label.text.toString())
                        val colors40 = CommonFun.getTextColorGradient(textColor40)
                        val textShader = LinearGradient(
                            0f, 0f, width, label.textSize,
                            colors40, null, Shader.TileMode.REPEAT
                        )
                        label.paint.shader = textShader
                        label.invalidate()
                        txtName?.paint?.shader = textShader
                        txtName?.invalidate()
                    }
                } else {
                    txtLabel?.paint?.shader = null
                    txtLabel?.invalidate()
                    txtName?.paint?.shader = null
                    txtName?.invalidate()
                }
            } else {
                txtLabel?.paint?.shader = null
                txtLabel?.invalidate()
                txtName?.paint?.shader = null
                txtName?.invalidate()
            }

            if (!userLevelStr.isNullOrEmpty()) {
                this?.levelIV?.visibility = View.VISIBLE
                this?.textLevel?.text = "Lv.$userLevelStr"

                if (userLevelStr == "-1") {
                    this?.levelIV?.visibility = View.GONE
                } else {
                    this?.levelIV?.visibility = View.VISIBLE
                    Glide.with(applicationContext)
                        .load(
                            Util.calculateTier(
                                this@LiveAudioRoomActivity,
                                userLevelStr.toInt(),
                                map["last_gifted_date"],
                                false
                            )
                        )
                        .into(this?.levelIV!!)
                }
            } else {
                this?.levelIV?.visibility = View.GONE
            }

            val displayName = map[Constants.TAG_USER_NAME]?.trim().orEmpty()
                .ifEmpty { map["username"]?.trim().orEmpty() }
                .ifEmpty { map["display_name"]?.trim().orEmpty() }
                .ifEmpty { map["name"]?.trim().orEmpty() }
            txtName?.text = if (displayName.isNotEmpty()) "@$displayName" else ""

            val avatarUrl = map[Constants.TAG_USER_IMAGE]?.trim().orEmpty()
            if (avatarUrl.isNotEmpty()) {
                this?.joinedHandContainer?.visibility = View.GONE
                this?.joinedAvatarContainer?.visibility = View.VISIBLE
                this?.imgViewer?.let { iv ->
                    Glide.with(this@LiveAudioRoomActivity).load(avatarUrl).into(iv)
                }
            } else {
                this?.joinedHandContainer?.visibility = View.VISIBLE
                this?.joinedAvatarContainer?.visibility = View.GONE
            }

            this?.itemLay?.visibility = View.VISIBLE

            if (map["verified_user"] == "1") {
                txtName?.setCompoundDrawablesWithIntrinsicBounds(
                    0,
                    0,
                    R.drawable.ic_verified,
                    0
                )
            } else {
                txtName?.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            }

            txtName?.setOnClickListener { view ->
                App.preventMultipleClick(view)
                getProfile(map[Constants.TAG_USER_ID] ?: "")
            }

            val textColorFinal = map["text_color"]?.trim().orEmpty()
            if (textColorFinal.isNotEmpty()) {
                txtLabel?.let { label ->
                    txtName?.let { name ->
                        Log.e(TAG, "userJoinCommon textcolor final: $textColorFinal")
                        val colors = CommonFun.getTextColorGradient(textColorFinal)
                        val widthJoined = label.paint.measureText(label.text.toString())
                        val textShader = LinearGradient(
                            0f, 0f, widthJoined, label.textSize,
                            colors, null, Shader.TileMode.REPEAT
                        )
                        label.paint.shader = textShader
                        label.invalidate()
                        name.paint.shader = textShader
                        name.invalidate()
                    }
                }
            }
        }
    }


    class GiftAdapter(
        private val context: Context,
        private var giftList: List<Gift>
    ) :
        RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        private val VIEW_TYPE_ITEM = 0
        private val VIEW_TYPE_FOOTER = 1
        private var showLoading = false
        private var selectedPosition = RecyclerView.NO_POSITION
        private var isSend = false

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            return if (viewType == VIEW_TYPE_ITEM) {
                val itemView =
                    LayoutInflater.from(context).inflate(R.layout.item_gifts, parent, false)
                MyViewHolder(itemView, ItemGiftsBinding.bind(itemView))
            } else {
                val v = LayoutInflater.from(context).inflate(R.layout.item_loading, parent, false)
                FooterViewHolder(v, ItemLoadingBinding.bind(v))
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            when (holder) {
                is MyViewHolder -> {
                    if (position >= giftList.size) return
                    val gift = giftList[position]
                    val isSelected = position == selectedPosition

                    holder.progressBar.visibility = View.INVISIBLE
                    holder.giftImage.visibility = View.VISIBLE

                    //  Log.e(TAG, "adapter limit : $level_limit")

                    // enable selection by default
                    holder.itemLay.isEnabled = true
                    holder.itemLay.alpha = 1.0f
                    holder.imgLockIcon.visibility = View.GONE

                    val scaleValue = if (isSelected) 1.2f else 1.0f
                    holder.itemView.animate()
                        .scaleX(scaleValue)
                        .scaleY(scaleValue)
                        .setDuration(150)
                        .start()

                    holder.itemLay.setOnClickListener {
                        if (!isSend) {
                            selected_gift_id = position
                            touch_count = 1
                            gift_price = gift.giftGems
                            total_price = gift.giftGems * 1
                            tv_gift_name.text = gift.giftTitle
                            tv_gift_count.text = touch_count.toString()
                            icon_type = gift.iconType
                            animation_duration = gift.animation_duration

                            when (icon_type) {
                                "svga" -> svga_file = gift.gftSvgaIcon
                                "html" -> {
                                    html_video_file = gift.gftHtmlIcon
                                    html_audio_file = gift.gft_html_wav
                                }

                                else -> {
                                    html_video_file = gift.gft_mp4_url
                                    html_audio_file = gift.giftdirection
                                }
                            }

                            val previousPosition = selectedPosition
                            selectedPosition = position
                            notifyItemChanged(previousPosition)
                            notifyItemChanged(selectedPosition)

                            giftPosition = position
                            row_index = giftPosition
                            finalGiftPosition = giftPosition
                        }
                    }

                    holder.relativeLottieView.setOnClickListener {
                        clickCount++
                        new_count = clickCount
                        touch_count++
                        val totalPrice = gift_price * touch_count
//                        Log.e(TAG, "TotalPrice : $totalPrice, touch_count : $touch_count")
//                        Log.e(TAG, "TotalPrice : ${com.cashgate.chobi.model.GetSet.getGems()}")

                        if (GetSet.getGems() >= totalPrice) {
                            holder.tvLottieCount.text = clickCount.toString()
                            handler.removeCallbacks(removeLayoutRunnable!!)
                            startTimer()
                        } else {
                            clickCount--
                            new_count = clickCount
                            touch_count--
                            pusherViewModel.sendGiftPusher(
                                giftPosition,
                                touch_count,
                                totalPrice,
                                selectedUserIdForGift,
                                selectedUserNameForGift,
                                GetSet.getUserId(),
                                GetSet.getUserId(),
                                liveID ?: "",
                                icon_type ?: "",
                                svga_file ?: "",
                                html_video_file ?: "",
                                html_audio_file ?: "",
                                gift.giftId,
                                "",
                                "Audio",
                                GetSet.getName(),
                                GetSet.Is_crown_url
                            )
                            holder.tvLottieCount.text = "1"
                            handler.removeCallbacks(removeLayoutRunnable!!)
                            holder.relativeLottieView.visibility = View.GONE
                            holder.lottieCountDown.visibility = View.GONE
                            holder.giftLay.visibility = View.VISIBLE
                            //  openRechargeDialog()
                            bottomDialogForGift?.takeIf { it.isShowing }?.dismiss()
                            // giftDialogForMulti?.takeIf { it.isVisible }?.dismiss()
                        }
                    }

                    holder.txtSendGift.setOnClickListener {
                        holder.giftLay.visibility = View.GONE
                        holder.relativeLottieView.visibility = View.VISIBLE
                        holder.lottieCountDown.visibility = View.VISIBLE
                        isSend = true

                        if (finalGiftPosition == -1) {
                            isSend = false
                            Toast.makeText(
                                context,
                                context.getString(R.string.text_select_gift),
                                Toast.LENGTH_SHORT
                            ).show()
                            holder.relativeLottieView.visibility = View.GONE
                            holder.lottieCountDown.visibility = View.GONE
                            holder.giftLay.visibility = View.VISIBLE
                            return@setOnClickListener
                        } else {
                            val totalPrice = gift_price * touch_count
                            if (GetSet.getGems() < totalPrice) {
                                isSend = false
                                clickCount--
                                holder.relativeLottieView.visibility = View.GONE
                                holder.lottieCountDown.visibility = View.GONE
                                holder.giftLay.visibility = View.VISIBLE
                                Toast.makeText(
                                    holder.itemView.context,
                                    "please recharge in your wallet",
                                    Toast.LENGTH_SHORT
                                ).show()
                                rechargeDialog?.show()
                            } else {
                                handler = Handler()
                                removeLayoutRunnable = Runnable {
                                    if (new_count == clickCount || clickCount > new_count) {
                                        pusherViewModel.sendGiftPusher(
                                            giftPosition,
                                            touch_count,
                                            totalPrice,
                                            selectedUserIdForGift,
                                            selectedUserNameForGift,
                                            GetSet.getUserId(),
                                            GetSet.getUserId(),
                                            liveID ?: "",
                                            icon_type ?: "",
                                            svga_file ?: "",
                                            html_video_file ?: "",
                                            html_audio_file ?: "",
                                            gift.giftId,
                                            "",
                                            "Audio",
                                            GetSet.getName(),
                                            GetSet.Is_crown_url
                                        )
                                        holder.relativeLottieView.visibility = View.GONE
                                        holder.lottieCountDown.cancelAnimation()
                                        holder.giftLay.visibility = View.VISIBLE
                                    }
                                    bottomDialogForGift?.takeIf { it.isShowing }?.dismiss()
                                    // giftDialogForMulti?.takeIf { it.isVisible }?.dismiss()
                                    isSend = false
                                }
                                startTimer()
                            }
                        }
                    }

                    if (row_index == position) {
                        holder.txtSendGift.visibility = View.VISIBLE
                    } else {
                        holder.txtSendGift.visibility = View.GONE
                    }

                    //  Log.e(TAG, "onBindViewHolder: ::::::gift:::::${AdminData.mediaURL}${gift.giftIcon}")

                    Glide.with(context.applicationContext)
                        .load(AdminData.mediaURL + gift.giftIcon)
                        .apply(RequestOptions().diskCacheStrategy(DiskCacheStrategy.ALL))
                        .listener(object : RequestListener<Drawable> {
                            override fun onLoadFailed(
                                e: GlideException?,
                                model: Any?,
                                target: Target<Drawable>?,
                                isFirstResource: Boolean
                            ): Boolean {
                                holder.progressBar.visibility = View.GONE
                                holder.giftImage.setImageDrawable(
                                    ContextCompat.getDrawable(context, R.drawable.gift_primary)
                                )
                                holder.giftImage.visibility = View.VISIBLE
                                return false
                            }

                            override fun onResourceReady(
                                resource: Drawable?,
                                model: Any?,
                                target: Target<Drawable>?,
                                dataSource: DataSource?,
                                isFirstResource: Boolean
                            ): Boolean {
                                holder.progressBar.visibility = View.GONE
                                holder.giftImage.setImageDrawable(resource)
                                holder.giftImage.visibility = View.VISIBLE
                                return false
                            }
                        })
                        .apply(RequestOptions().error(R.drawable.gift_primary))
                        .into(holder.giftImage)


                    holder.txtGiftPrice.text = gift.giftGems.toString()
                    holder.txtGiftName.text = gift.giftTitle
                    holder.txtGiftName.visibility = View.GONE
                }

                is FooterViewHolder -> {
                    holder.progressBar.isIndeterminate = true
                    holder.progressBar.visibility = View.VISIBLE
                }
            }
        }

        override fun getItemViewType(position: Int): Int {
            return if (showLoading && isPositionFooter(position)) VIEW_TYPE_FOOTER else VIEW_TYPE_ITEM
        }

        override fun getItemCount(): Int {
            var itemCount = giftList.size
            if (showLoading) itemCount++
            return itemCount
        }

        private fun isPositionFooter(position: Int): Boolean {
            return position == itemCount - 1 && showLoading
        }

        fun showLoading(value: Boolean) {
            showLoading = value
        }

        private fun startTimer() {
            removeLayoutRunnable?.let { handler.postDelayed(it, 1000) }
        }

        inner class MyViewHolder(view: View, bind: ItemGiftsBinding) :
            RecyclerView.ViewHolder(view) {
            val giftImage: ImageView = bind.giftImage
            val txtGiftPrice: TextView = bind.txtGiftPrice
            val itemLay: RelativeLayout = bind.itemLay
            val progressBar: ProgressBar = bind.progressBar
            val txtGiftName: TextView = bind.txtGiftName
            val txtSendGift: TextView = bind.txtSendGft
            val relativeLottieView: RelativeLayout = bind.relativeLottieView
            val giftLay: LinearLayout = bind.giftLay
            val lottieCountDown: LottieAnimationView = bind.lottieCountDown
            val tvLottieCount: TextView = bind.tvLottieCount
            val imgLockIcon: ImageView = bind.imgLockIcon

            init {
                bind.itemLay.setOnClickListener { onViewClicked() }
            }

            private fun onViewClicked() {
                giftPosition = bindingAdapterPosition
            }
        }

        inner class FooterViewHolder(parent: View, bind: ItemLoadingBinding) :
            RecyclerView.ViewHolder(parent) {
            val progressBar: ProgressBar = bind.progressBar
        }
    }

    fun showGiftTest() {
        if (giftListItems.isEmpty()) return

        Log.e(TAG, "showGiftTest : giftListItems size ${Gson().toJson(giftListItems)}")

        val gift = giftListItems[0]

        when (gift.type) {
            "html" -> {
                if (giftListItems[0].audioPath.contains("img/gifts/undefined")) {
                    binding?.webView!!.settings.apply {
                        javaScriptEnabled = true
                        allowFileAccess = true
                        allowFileAccessFromFileURLs = true
                        allowUniversalAccessFromFileURLs = true
                        builtInZoomControls = false
                        setSupportZoom(false)
                    }
                    binding?.webView?.clearCache(true)
                    binding?.webView?.clearFormData()
                    binding?.webView?.clearHistory()

                    Log.e(TAG, "showGiftTest Loop count : ${giftListItems[0].loopCount}")

                    val fileName = giftListItems[0].videoPath.substringAfterLast("/")
                    val path =
                        getStorageDirectory(this@LiveAudioRoomActivity) + "/Chobi/Gift/Animated/$fileName"
                    val file = File(path)

                    if (file.exists()) {
                        val htmlContent = "file://${file.absolutePath}"
                        binding?.webView?.loadUrl(htmlContent)
                    } else {
                        Log.e(
                            TAG,
                            "showGiftTest File does not exist , need to download the file and store on internal storage"
                        )
                        binding?.webView?.loadUrl(giftListItems[0].videoPath)
                        val htmlContent = ""
                        val fileNameDownload = giftListItems[0].videoPath.substringAfterLast("/")
                        FileDownloaderTask(
                            this@LiveAudioRoomActivity,
                            0,
                            giftListItems[0].loopCount,
                            "after"
                        )
                            .execute(giftListItems[0].videoPath, fileNameDownload)
                    }

                    binding?.webView?.webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                            view.clearHistory()
                            view.loadUrl(url)
                            return true
                        }

                        override fun onPageFinished(view: WebView, url: String) {
                            binding?.webView?.visibility = View.VISIBLE
                            binding?.overlayView?.visibility = View.VISIBLE
                            super.onPageFinished(view, url)
                            checkFairyNew(
                                giftListItems[0].loopCount,
                                0,
                                giftListItems[0].animation_time
                            )
                        }

                        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                        }
                    }
                } else {
                    binding?.webView!!.settings.apply {
                        javaScriptEnabled = true
                        allowFileAccess = true
                        allowFileAccessFromFileURLs = true
                        allowUniversalAccessFromFileURLs = true
                        builtInZoomControls = false
                        setSupportZoom(false)
                    }
                    binding?.webView?.clearCache(true)
                    binding?.webView?.clearFormData()
                    binding?.webView?.clearHistory()

                    val audioFileName = giftListItems[0].audioPath.substringAfterLast("/")
                    val audioPath =
                        getStorageDirectory(this@LiveAudioRoomActivity) + "/Chobi/Gift/Audio/$audioFileName"
                    val audioFile = File(audioPath)

                    val videoFileName = giftListItems[0].videoPath.substringAfterLast("/")
                    val videoPath =
                        getStorageDirectory(this@LiveAudioRoomActivity) + "/Chobi/Gift/Animated/$videoFileName"
                    val videoFile = File(videoPath)

                    if (audioFile.exists() && videoFile.exists()) {
                        val mediaPlayer = MediaPlayer()
                        try {
                            mediaPlayer?.setDataSource(
                                this@LiveAudioRoomActivity,
                                Uri.parse(audioPath)
                            )
                            mediaPlayer?.prepare()

                            mediaPlayer?.setOnCompletionListener { mp ->
                                count++
                                if (count == giftListItems[0].loopCount.toInt()) {
                                    count = 0
                                    giftListItems.removeAt(0)
                                    mediaPlayer?.stop()
                                    mediaPlayer?.release()
                                    if (giftListItems.isEmpty()) {
                                        binding?.webView?.clearCache(true)
                                        binding?.webView?.clearFormData()
                                        binding?.webView?.visibility = View.GONE
                                        binding?.overlayView?.visibility = View.GONE
                                    } else {
                                        showGiftTest()
                                    }
                                } else {
                                    showGiftTest()
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                        val htmlContent = "file://${videoFile.absolutePath}"
                        binding?.webView?.loadUrl(htmlContent)

                        binding?.webView?.webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView,
                                url: String
                            ): Boolean {
                                view.clearHistory()
                                view.loadUrl(url)
                                return true
                            }

                            override fun onPageFinished(view: WebView, url: String) {
                                binding?.webView?.visibility = View.VISIBLE
                                binding?.overlayView?.visibility = View.VISIBLE
                                super.onPageFinished(view, url)
                            }

                            override fun onPageStarted(
                                view: WebView,
                                url: String,
                                favicon: Bitmap?
                            ) {
                                super.onPageStarted(view, url, favicon)
                                try {
                                    mediaPlayer?.start()
                                } catch (e: IllegalStateException) {
                                    Log.e("MediaPlayer", "start() called in invalid state", e)
                                }
                            }
                        }
                    } else if (!audioFile.exists()) {
                        val audioFileNameDownload =
                            giftListItems[0].audioPath.substringAfterLast("/")
                        AudioFileDownloaderTask(
                            this@LiveAudioRoomActivity,
                            0,
                            giftListItems[0].loopCount,
                            "after"
                        )
                            .execute(giftListItems[0].audioPath, audioFileNameDownload)
                        Log.e(
                            TAG,
                            "showGiftTest: :::::ado:${giftListItems[0].audioPath} ::: $audioFileNameDownload"
                        )
                    } else if (!videoFile.exists()) {
                        val videoFileNameDownload =
                            giftListItems[0].videoPath.substringAfterLast("/")
                        FileDownloaderTask(
                            this@LiveAudioRoomActivity,
                            0,
                            giftListItems[0].loopCount,
                            "after"
                        )
                            .execute(giftListItems[0].videoPath, videoFileNameDownload)
                        Log.e(
                            TAG,
                            "showGiftTest: :::::vdo:${giftListItems[0].videoPath} ::: $videoFileNameDownload"
                        )
                    }
                }

            }

            "mp4" -> {
                LoadMp4Gifts(0, gift)
            }

            else -> {
                try {
                    val finalIndex = 0
                    val parser = SVGAParser(this@LiveAudioRoomActivity)
                    parser.parse(URL(gift.svgaFile), object : SVGAParser.ParseCompletion {
                        override fun onComplete(videoItem: SVGAVideoEntity) {
                            val loopCount = gift.loopCount.toInt()
                            binding?.svgaImage?.setVideoItem(videoItem)
                            binding?.svgaImage?.loops = loopCount
                            binding?.svgaImage?.startAnimation()
                        }

                        override fun onError() {
                            giftListItems.removeAt(finalIndex)
                            binding?.svgaImage?.visibility = View.GONE
                            if (giftListItems.isNotEmpty()) showGiftTest()
                        }
                    })

                    binding?.svgaImage?.callback = object : SVGACallback {
                        override fun onPause() {}
                        override fun onFinished() {
                            giftListItems.removeAt(finalIndex)
                            Log.e(
                                TAG,
                                "showGiftTest svga: giftListItems size ${giftListItems.size}"
                            )
                            if (giftListItems.isNotEmpty()) showGiftTest()
                        }

                        override fun onRepeat() {
                            remainingGiftCount = count - binding?.svgaImage!!.loops
                        }

                        override fun onStep(frame: Int, progress: Double) {}
                    }
                } catch (e: MalformedURLException) {
                    e.printStackTrace()
                }
            }
        }
    }


    fun getStorageDirectory(context: Context): String {
        return when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                ContextCompat.getExternalFilesDirs(context, null)[0].path ?: ""
            }

            else -> {
                Environment.getExternalStorageDirectory().path
            }
        }
    }

    fun checkFairyNew(loopCountStr: String, position: Int, animationTime: Double) {
        count++
        Log.e(TAG, "showGiftTest check fairy : $loopCountStr ::: $animationTime ::: $count")

        val maxCount = loopCountStr.toIntOrNull() ?: 0
        val handler = Handler(Looper.getMainLooper())

        handler.postDelayed(object : Runnable {
            override fun run() {
                if (count >= maxCount) {
                    try {
                        handler.removeCallbacks(this)
                        count = 0
                        if (giftListItems.isNotEmpty()) {
                            giftListItems.removeAt(0)
                        }
                        Log.e(TAG, "showGiftTest check fairy if: count $count")
                        Log.e(
                            TAG,
                            "showGiftTest check fairy if: giftListItems size ${giftListItems.size}"
                        )

                        if (giftListItems.isNotEmpty()) {
                            showGiftTest()
                        } else {
                            binding?.webView?.visibility = View.GONE
                            binding?.overlayView?.visibility = View.GONE
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                } else {
                    Log.e(TAG, "showGiftTest check fairy else: count $count")
                    checkFairyNew(loopCountStr, position, animationTime)
                }
            }
        }, (animationTime * 1000).toLong())
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun LoadMp4Gifts(position: Int, giftList: GiftList) {
        // Initialize MediaPlayer & SurfaceView (only once)
        if (!::giftMediaPlayer.isInitialized) {
            giftMediaPlayer = ZEGOSDKManager.getInstance().expressService.mediaPlayer
            giftSurfaceView = SurfaceView(this).apply {
                holder.setFormat(PixelFormat.TRANSLUCENT)
                setZOrderOnTop(true)
            }
            val canvas = ZegoCanvas(giftSurfaceView).apply {
                alphaBlend = true
            }
            giftMediaPlayer.setPlayerCanvas(canvas)
        }

        // Guard condition
        if (giftListItems.isNullOrEmpty()) return

        binding?.giftPlayerLay?.visibility = View.VISIBLE

        // Prepare resource
        val resource = ZegoMediaPlayerResource().apply {
            loadType = ZegoMultimediaLoadType.FILE_PATH

            val fileName = giftList.videoPath.substring(giftList.videoPath.lastIndexOf("/") + 1)
            val path =
                getStorageDirectory(this@LiveAudioRoomActivity) + "/Chobi/Gift/Animated/$fileName"
            val file = File(path)

            filePath = if (file.exists()) {
                Log.e(TAG, "playGift: file exists ${file.absolutePath}")
                file.absolutePath
            } else {
                Log.e(TAG, "playGift: file not exists ${giftList.videoPath}")
                giftList.videoPath
            }

            alphaLayout = when (giftList.audioPath) {
                "left" -> ZegoAlphaLayoutType.LEFT
                "right" -> ZegoAlphaLayoutType.RIGHT
                "none" -> ZegoAlphaLayoutType.NONE
                else -> ZegoAlphaLayoutType.NONE
            }
        }

        // Load and play
        ZEGOSDKManager.getInstance().expressService.loadResourceFile(resource) { errorCode ->
            if (errorCode == 0 && giftSurfaceView.parent == null) {
                binding?.giftPlayerLay?.addView(giftSurfaceView)
                giftMediaPlayer.start()
            }
        }

        // Playback events
        ZEGOSDKManager.getInstance().expressService.setMediaPlayerEventHandler(
            object : IZegoMediaPlayerEventHandler() {
                override fun onMediaPlayerStateUpdate(
                    mediaPlayer: ZegoMediaPlayer,
                    state: ZegoMediaPlayerState,
                    errorCode: Int
                ) {
                    super.onMediaPlayerStateUpdate(mediaPlayer, state, errorCode)
                    if (state == ZegoMediaPlayerState.PLAY_ENDED) {
                        binding?.giftPlayerLay?.removeView(giftSurfaceView)
                        binding?.giftPlayerLay?.visibility = View.GONE
                        if (giftListItems.isNotEmpty()) {
                            giftListItems.removeAt(0)
                            if (giftListItems.isNotEmpty()) {
                                showGiftTest()
                            }
                        }
                    }
                }
            }
        )
    }



    private fun entranceEffect(giftList: GiftList) {
        stopGiftPlayer()
        if (!::giftMediaPlayer.isInitialized) {
            try {
                giftMediaPlayer = ZEGOSDKManager.getInstance().expressService.mediaPlayer
                giftSurfaceView = SurfaceView(this).apply {
                    holder.setFormat(PixelFormat.TRANSLUCENT)
                    setZOrderOnTop(true)
                }
                val canvasInit = ZegoCanvas(giftSurfaceView).apply {
                    alphaBlend = true
                }
                giftMediaPlayer.setPlayerCanvas(canvasInit)
            } catch (ignore: Exception) {
            }
        }

        binding?.giftPlayerLay?.visibility = View.VISIBLE

        val resource = ZegoMediaPlayerResource().apply {
            loadType = ZegoMultimediaLoadType.FILE_PATH
            val fileName = giftList.videoPath.substring(giftList.videoPath.lastIndexOf("/") + 1)
            val path =
                getStorageDirectory(this@LiveAudioRoomActivity) + "/Chobi/Gift/Animated/" + fileName
            val file = File(path)
            filePath = if (file.exists()) {
                Log.e(TAG, "entranceEffect: file exists ${file.absolutePath}")
                file.absolutePath
            } else {
                Log.e(TAG, "entranceEffect: File not exists ${giftList.videoPath}")
                giftList.videoPath
            }
            alphaLayout = ZegoAlphaLayoutType.RIGHT
        }

        ZEGOSDKManager.getInstance().expressService.loadResourceFile(resource) { errorCode ->
            if (errorCode == 0) {
                if (!::giftSurfaceView.isInitialized) {
                    giftSurfaceView = SurfaceView(applicationContext).apply {
                        holder.setFormat(PixelFormat.TRANSLUCENT)
                        setZOrderOnTop(true)
                    }
                    val canvasAgain = ZegoCanvas(giftSurfaceView).apply {
                        alphaBlend = true
                    }
                    giftMediaPlayer.setPlayerCanvas(canvasAgain)
                }

                binding?.giftPlayerLay?.let { lay ->
                    if (giftSurfaceView.parent == null) {
                        try {
                            lay.addView(giftSurfaceView)
                        } catch (ignore: Exception) {
                        }
                    }
                }
                try {
                    giftMediaPlayer.start()
                } catch (ignore: Exception) {
                }
            }
        }

        ZEGOSDKManager.getInstance().expressService.setMediaPlayerEventHandler(object :
            IZegoMediaPlayerEventHandler() {
            override fun onMediaPlayerStateUpdate(
                mediaPlayer: ZegoMediaPlayer,
                state: ZegoMediaPlayerState,
                errorCode: Int
            ) {
                super.onMediaPlayerStateUpdate(mediaPlayer, state, errorCode)
                if (state == ZegoMediaPlayerState.PLAY_ENDED) {
                    runOnUiThread {
                        try {
                            if (giftSurfaceView.parent != null) {
                                binding?.giftPlayerLay?.removeView(giftSurfaceView)
                            }
                        } catch (ignore: Exception) {
                        }
                        binding?.giftPlayerLay?.visibility = View.GONE
                    }
                }
            }
        })
    }

    private fun stopGiftPlayer() {
        try {
            if (::giftMediaPlayer.isInitialized) {
                giftMediaPlayer.stop()
            }

            if (::giftSurfaceView.isInitialized && giftSurfaceView.parent != null) {
                binding?.giftPlayerLay?.removeView(giftSurfaceView)
            }

            binding?.giftPlayerLay?.visibility = View.GONE
        } catch (ignore: Exception) {
        }
    }



    fun getProfile(userid: String) {
        if(NetworkReceiver.isConnected()){
            TransparentProgressDialog.showProgressDialog(this)
            val request = ProfileRequest().apply {
                userId = GetSet.getUserId()
                profileId = userid
                lang = if(LocaleManager.isRTL())"ar" else "en"
            }
            Log.e(TAG, "getProfile: ::::Params:::"+ Gson().toJson(request) )
            apiInterfaceforProfile?.getProfile(request)?.enqueue(object:Callback<ProfileResponse>{
                override fun onResponse(
                    call: Call<ProfileResponse>,
                    response: Response<ProfileResponse>
                ) {
                    if(response.isSuccessful){
                        Log.e(TAG, "onResponse: ")
                        val dialogHelper = ProfileDialogHelper(
                            this@LiveAudioRoomActivity,
                            { mentionText ->
                                topBottomSheet()
                                edtMessageNew?.setText(mentionText)
                                edtMessageNew?.setSelection(mentionText.length)
                            },
                            { profile ->
                                openGiftDialog(
                                    "",
                                    profile,
                                    response.body()?.name ?: "",
                                    response.body()?.userId ?: ""
                                )
                            },{ block, int ->
                               pusherViewModel.sendBlockComment(block,int,response.body()?.userId?:"",liveID?:"",
                                    GetSet.getUserId(),liveID?:"")
                            }
                        )
                        dialogHelper.showProfileDialog(response.body()!!, "profile")

                    }
                    TransparentProgressDialog.hideProgress()
                }

                override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                    Log.e(TAG, "getProfile onFailure: ",t )
                    TransparentProgressDialog.hideProgress()
                }
            })
        }
    }


    fun galaxyGiftAnimation(galaxyArray2: JSONArray) {
        var galaxyArray: JSONArray = galaxyArray2
        runOnUiThread {
            try {
                if (galaxyArray != null && galaxyArray!!.length() > 0) {
                    val data: JSONObject = galaxyArray!!.getJSONObject(0)
                    val type = data.getString("type")
                    when (type) {
                        "galaxy_gift" -> {
                            val gftImg = AdminData.mediaURL + data.optString("gift_icon")
                            val gftId = data.optString("gift_id")
                            val msg = String.format(
                                getString(R.string.s_sent_a_galaxy_gift_s_to_s),
                                data.optString("user_name"),
                                data.optString("gift_title"),
                                data.optString("receiver_name")
                            )
                            android.util.Log.e(TAG, "PushergalaxyGiftAnimation: :::::::${galaxyArray.toString()}")
                            var spannableString = SpannableString(msg)

                            // Find gift title indices and color it
                            val giftTitle = data.optString("gift_title")
                            val startIndex = msg.indexOf(giftTitle)
                            val endIndex = startIndex + giftTitle.length
                            val color = Color.YELLOW
                            if (startIndex >= 0) {
                                spannableString.setSpan(
                                    ForegroundColorSpan(color),
                                    startIndex,
                                    endIndex,
                                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                                )
                            }

                            binding?.galaxyGiftTxt?.text = spannableString

                            Glide.with(applicationContext)
                                .load(gftImg)
                                .placeholder(R.mipmap.ic_launcher)
                                .error(R.mipmap.ic_launcher)
                                .into(binding?.galaxyGiftImg!!)

                            binding?.galaxyGiftLay?.setOnClickListener { v ->
                                App.preventMultipleClick(v)
                                //openGiftDialog("galaxyGift", gftId,p)
                            }
                        }

                        "high_level_viewer" -> {
                            val msg = String.format(
                                getString(R.string.s_joined_on_s_s_live),
                                data.optString("user_name"),
                                data.optString("publisher_name")
                            )
                            var spannableString = SpannableString(msg)
                            val userName = data.optString("user_name")
                            val start = msg.indexOf(userName)
                            val end = start + userName.length
                            if (start >= 0) {
                                spannableString.setSpan(
                                    ForegroundColorSpan(Color.YELLOW),
                                    start,
                                    end,
                                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                                )
                            }
                            binding?.galaxyGiftTxt?.text = spannableString

                            Glide.with(applicationContext)
                                .load(AdminData.mediaURL + data.optString("user_image"))
                                .placeholder(R.mipmap.ic_launcher)
                                .error(R.mipmap.ic_launcher)
                                .into(binding?.galaxyGiftImg!!)
                        }
                    }

                    // Make the layout visible
                    binding?.galaxyGiftLay?.visibility = View.VISIBLE

                    // Prepare slideIn and slideOut animations based on RTL
                    val (inAnim, outAnim) = if (LocaleManager.isRTL()) {
                        Pair(
                            TranslateAnimation(
                                Animation.RELATIVE_TO_PARENT, -1.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f
                            ),
                            TranslateAnimation(
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, -1.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f
                            )
                        )
                    } else {
                        Pair(
                            TranslateAnimation(
                                Animation.RELATIVE_TO_PARENT, 1.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f
                            ),
                            TranslateAnimation(
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, 1.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                Animation.RELATIVE_TO_PARENT, 0.0f
                            )
                        )
                    }

                    slideInAnimation = inAnim
                    slideOutAnimation = outAnim

                    slideInAnimation.duration = 2000L
                    slideInAnimation.fillAfter = true

                    slideOutAnimation.duration = 2000L
                    slideOutAnimation.fillAfter = true

                    slideInAnimation.setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation) {}
                        override fun onAnimationRepeat(animation: Animation) {}
                        override fun onAnimationEnd(animation: Animation) {
                            // Start slide out after a delay (2000 ms)
                            Handler(Looper.getMainLooper()).postDelayed({
                                binding?.galaxyGiftLay?.startAnimation(slideOutAnimation)
                            }, 2000L)
                        }
                    })

                    slideOutAnimation.setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation) {}
                        override fun onAnimationRepeat(animation: Animation) {}
                        override fun onAnimationEnd(animation: Animation) {
                            binding?.galaxyGiftLay?.visibility = View.GONE
                            // Remove the first element and process next if present (compat without JSONArray#remove)
                                try {
                                    val newArray = JSONArray()
                                for (i in 1 until galaxyArray.length()) {
                                    newArray.put(galaxyArray.get(i))
                                    }
                                    galaxyArray = newArray
                                } catch (ex: Exception) {
                                    ex.printStackTrace()
                            }
                            if (galaxyArray!!.length() > 0) {
                                galaxyGiftAnimation(galaxyArray)
                            }
                        }
                    })

                    // Start slide-in animation
                    binding?.galaxyGiftLay?.startAnimation(slideInAnimation)
                }
            } catch (e: JSONException) {
                e.printStackTrace()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun playGiftAnimation(
        isCrownUrl: String,
        svgaImageView: SVGAImageView?
    ) {
        svgaImageView?.visibility = View.VISIBLE

        val parser = SVGAParser(this)

        try {
            parser.decodeFromURL(
                URL(isCrownUrl),
                object : SVGAParser.ParseCompletion {

                    override fun onComplete(videoItem: SVGAVideoEntity) {
                        val drawable = SVGADrawable(videoItem)
                        svgaImageView?.setImageDrawable(drawable)
                        svgaImageView?.startAnimation()
                    }

                    override fun onError() {
                        svgaImageView?.visibility = View.INVISIBLE
                    }
                },
                null // ✅ required PlayCallback
            )
        } catch (e: MalformedURLException) {
            e.printStackTrace()
            svgaImageView?.visibility = View.INVISIBLE
        }
    }

    override fun onPurchasesUpdated(
        p0: BillingResult,
        p1: List<Purchase?>?
    ) {
        TODO("Not yet implemented")
    }

    private fun callSetColorApi(colorHex: String, id: Int) {
        apiInterface?.setColorCode(GetSet.getUserId(), id, "text_color")
            ?.enqueue(object : Callback<CommonResponse> {
                override fun onResponse(
                    call: Call<CommonResponse>,
                    response: Response<CommonResponse>
                ) {
                    Log.e(TAG, "setcolor : " + Gson().toJson(response.body()))
                    if (response.isSuccessful && "true" == response.body()?.status) {
                        GetSet.setTextcolor(id.toString())
                        Toast.makeText(
                            applicationContext,
                            response.body()?.message,
                            Toast.LENGTH_SHORT
                        ).show()

                        bottomDialogForGift?.takeIf { it.isShowing }?.dismiss()

                    } else {
                        Toast.makeText(
                            applicationContext,
                            response.body()?.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<CommonResponse>, t: Throwable) {
                    Log.e(TAG, "setColorCode onFailure: ", t)
                }
            })
    }


    fun getstreamLink(){
        // TODO -> app link
        Log.e(TAG, "Invitelink : ${inviteApiLink}")
        val shortLinkTask = getStreamShareLink(inviteApiLink!!)
        shortLinkTask.addOnCompleteListener(this) { task ->
            Log.e(TAG, "publishTask response ${task.isSuccessful} streamlink ${inviteApiLink}")
            if (task.isSuccessful) {
                val shortLink = task.result?.shortLink
                inviteApiLink = shortLink.toString()
                inviteSocketLink = "${GetSet.getUserName()} ${getString(R.string.stream_share_description)} $shortLink"
                Log.e(TAG, "onComplete:sendChat ::::::::${inviteApiLink}::::${inviteSocketLink}")
                //   startStream(inviteSocketLink)
                /* for (profileResponse in selectedMutual) {
                     Log.e(
                         TAG,
                         "onComplete: :::::::sendChat::::${Gson().toJson(profileResponse)}"
                     )
                     sendChat(inviteSocketLink, Constants.TAG_LIVE, profileResponse)
                 }*/
            } else {
                //  startStream(inviteSocketLink)
            }
        }
            .addOnFailureListener { e ->
                e.printStackTrace()
            }
    }

    fun getStreamShareLink(shareLink: String): Task<ShortDynamicLink> {

        val url = "${Constants.APP_SHARE_URL}/$shareLink"

        return FirebaseDynamicLinks.getInstance()
            .createDynamicLink()
            .setLink(Uri.parse(url))
            .setDomainUriPrefix("https://${getString(R.string.dynamic_link_filter)}/")
            .setIosParameters(
                /* iosParameters = */ DynamicLink.IosParameters.Builder(getString(R.string.ios_bundle_id))
                    .setAppStoreId(getString(R.string.ios_app_store_id))
                    .setCustomScheme(getString(R.string.ios_bundle_id))
                    .build()
            )
            .setAndroidParameters(
                DynamicLink.AndroidParameters.Builder(BuildConfig.APPLICATION_ID)
                    .build()
            )
            .setSocialMetaTagParameters(
                DynamicLink.SocialMetaTagParameters.Builder()
                    .setTitle("CHOBI")
                    .setDescription("This link works whether the app is installed or not!")
                    .setImageUrl(
                        Uri.parse(
                            "https://firebasestorage.googleapis.com/v0/b/hiddy-89381.appspot.com/o/Untitled%202.png?alt=media&token=5662a93b-1764-43ab-8aee-9e12ab64337b"
                        )
                    )
                    .build()
            )
            .buildShortDynamicLink()
    }

}

