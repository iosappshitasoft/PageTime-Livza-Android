package com.cashgate.chobi.Zego.Screenshare

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.AlertDialog
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Rect
import android.graphics.PixelFormat
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.media.MediaPlayer
import android.net.Uri
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.content.ComponentName
import android.content.ServiceConnection
import android.content.res.Configuration
import android.os.IBinder
import android.text.Spannable
import android.text.SpannableString
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.util.Rational
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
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
import androidx.constraintlayout.widget.ConstraintLayout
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
import com.cashgate.chobi.Zego.StartLiveFragment
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.AudioFileDownloaderTask
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.CommentsAdapter
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.FileDownloaderTask
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.RechargeDialog
import com.cashgate.chobi.Zego.liveaudioroom.ProfileDialogHelper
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
import com.cashgate.chobi.databinding.ActivityLiveScreenShareBinding
import com.cashgate.chobi.databinding.BottomSheetPkAudioMenuBinding
import com.cashgate.chobi.databinding.ItemGiftsBinding
import com.cashgate.chobi.databinding.ItemLoadingBinding
import com.cashgate.chobi.external.CustomLayoutManager
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.CommonResponse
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
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.ZegoMediaPlayer
import im.zego.zegoexpress.callback.IZegoEventHandler
import im.zego.zegoexpress.callback.IZegoMediaPlayerEventHandler
import im.zego.zegoexpress.constants.ZegoAlphaLayoutType
import im.zego.zegoexpress.constants.ZegoAudioSourceType
import im.zego.zegoexpress.constants.ZegoMediaPlayerState
import im.zego.zegoexpress.constants.ZegoMultimediaLoadType
import im.zego.zegoexpress.constants.ZegoPublishChannel
import im.zego.zegoexpress.constants.ZegoRoomStateChangedReason
import im.zego.zegoexpress.constants.ZegoScenario
import im.zego.zegoexpress.constants.ZegoScreenCaptureExceptionType
import im.zego.zegoexpress.constants.ZegoStreamResourceMode
import im.zego.zegoexpress.constants.ZegoUpdateType
import im.zego.zegoexpress.constants.ZegoVideoSourceType
import im.zego.zegoexpress.constants.ZegoVoiceChangerPreset
import im.zego.zegoexpress.entity.ZegoCanvas
import im.zego.zegoexpress.entity.ZegoEngineProfile
import im.zego.zegoexpress.entity.ZegoMediaPlayerResource
import im.zego.zegoexpress.entity.ZegoPlayerConfig
import im.zego.zegoexpress.entity.ZegoScreenCaptureConfig
import im.zego.zegoexpress.entity.ZegoStream
import im.zego.zegoexpress.entity.ZegoUser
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
import kotlin.jvm.JvmStatic


class LiveScreenShareActivity : BaseActivity(), PurchasesUpdatedListener {
    private lateinit var connectivityManager: ConnectivityManager
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var isNetworkLost = false
    private var networkLossRunnable: Runnable? = null

    private var first = false
    var apiInterface: ApiInterface? = null
    var blockedUsersAdapter: StartLiveFragment.BlockedUsersAdapter?=null
    private lateinit var slideInAnimation: TranslateAnimation
    private lateinit var slideOutAnimation: TranslateAnimation

    //screen share
    lateinit var engine: ZegoExpressEngine
    lateinit var user: ZegoUser
    var appID: Long? = null
    var appSign: String? = null
    var userID: String? = null
    val screenCaptureConfig = ZegoScreenCaptureConfig()
    private var micStreamID: String? = null
    private var currentVoicePreset: ZegoVoiceChangerPreset = ZegoVoiceChangerPreset.NONE
    private var micEnabled: Boolean = false
    private var micFgServiceStarted: Boolean = false

    private var wasInPipMode = false
    private var pipClosedByUser = false
    private var screenShareEventHandler: com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler? = null


    override fun onNetworkChanged(isConnected: Boolean) {
        // Handled by initNetworkCallback
    }

    private fun initNetworkCallback() {
        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                super.onAvailable(network)
                Log.d("NetworkCallback", "Network available")
                if (isNetworkLost) {
                    networkLossRunnable?.let { handler.removeCallbacks(it) }
                    isNetworkLost = false

                    if (first) {
                        // Reconnected after long disconnection
                        first = false
                        Log.e(TAG, "Reconnected after 25s → stopping stream")
                        this@LiveScreenShareActivity.runOnUiThread {
                            apiCallViewModel.stopStream("", liveID ?: "")
                            pusherViewModel.livestopstream(GetSet.getUserId(), liveID ?: "")
                            pusherViewModel.unSubscribeStreamGuest(liveID ?: "")
                        }
                    } else {
                        Log.e(TAG, "Reconnected before 25s → no cleanup")
                    }
                }
            }

            override fun onLost(network: Network) {
                super.onLost(network)
                Log.d("NetworkCallback", "Network lost")
                this@LiveScreenShareActivity.runOnUiThread {
                    Toast.makeText(applicationContext, "Network Disconnected", Toast.LENGTH_SHORT).show()
                }
                isNetworkLost = true
                networkLossRunnable = Runnable {
                    if (isNetworkLost) {
                        Log.d("NetworkCallback", "Disconnected for 25s → first=true")
                        first = true
                    }
                }
                handler.postDelayed(networkLossRunnable!!, 25_000)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                super.onCapabilitiesChanged(network, networkCapabilities)
                if (!networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) ||
                    !networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    Log.d("NetworkCallback", "Low network signal strength detected")
                    this@LiveScreenShareActivity.runOnUiThread {
                        Toast.makeText(applicationContext, getString(R.string.poor_network), Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
        val requestBuilder = NetworkRequest.Builder()
        connectivityManager.registerNetworkCallback(requestBuilder.build(), networkCallback!!)
    }


    private var binding: ActivityLiveScreenShareBinding? = null
    private var seatLayoutConfig: LiveAudioRoomLayoutConfig? = null

    // Variable to track speaker state
    var isSpeakerOn = true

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

        /** Smaller text/avatars in PiP comment list (1f = full size). */
        private const val PIP_COMMENT_UI_SCALE = 0.72f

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
        var inviteApiLink: String? = ""
        var inviteSocketLink: String? = ""
        private val gemsList: MutableList<GemsStoreResponse.GemsList> = mutableListOf()

        // ─── PiP-X resume support (Android 12+) ─────────────────────────────────
        // On Android 12+ the system finishes this activity when the user taps X on
        // the PiP window (there is no API to intercept it). To preserve the
        // Android 11 UX (resume should reopen this screen, not MainActivity), we
        // persist the launch extras while the live is active and let MainActivity
        // redirect back here on the next resume.
        private const val PREF_LIVE_ACTIVE = "live_screenshare_active"
        private const val PREF_LIVE_HOST = "live_screenshare_host"
        private const val PREF_LIVE_ID = "live_screenshare_liveID"
        private const val PREF_LIVE_MIC = "live_screenshare_enableMic"
        private const val PREF_LIVE_INVITE = "live_screenshare_invite"

        @JvmStatic
        fun saveActiveLiveState(
            host: Boolean,
            liveID: String?,
            enableMic: Boolean,
            inviteLink: String?
        ) {
            SharedPref.putBoolean(PREF_LIVE_ACTIVE, true)
            SharedPref.putBoolean(PREF_LIVE_HOST, host)
            SharedPref.putString(PREF_LIVE_ID, liveID ?: "")
            SharedPref.putBoolean(PREF_LIVE_MIC, enableMic)
            SharedPref.putString(PREF_LIVE_INVITE, inviteLink ?: "")
        }

        @JvmStatic
        fun clearActiveLiveState() {
            SharedPref.putBoolean(PREF_LIVE_ACTIVE, false)
            SharedPref.putString(PREF_LIVE_ID, "")
            SharedPref.putString(PREF_LIVE_INVITE, "")
        }

        @JvmStatic
        fun isLiveActive(): Boolean = SharedPref.getBoolean(PREF_LIVE_ACTIVE, false)

        @JvmStatic
        fun buildResumeIntent(context: Context): Intent {
            return Intent(context, LiveScreenShareActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra("host", SharedPref.getBoolean(PREF_LIVE_HOST, true))
                putExtra("liveID", SharedPref.getString(PREF_LIVE_ID, ""))
                putExtra("enableMic", SharedPref.getBoolean(PREF_LIVE_MIC, false))
                putExtra(StreamConstants.TAG_INVITE_LINK, SharedPref.getString(PREF_LIVE_INVITE, ""))
            }
        }

        /**
         * True while a LiveScreenShareActivity instance is between onStart() and
         * onStop(). Exposed to Java via [isLiveScreenShareInForeground] (JvmStatic).
         */
        @Volatile
        internal var liveScreenShareInForeground: Boolean = false
            private set

        internal fun setLiveScreenShareInForeground(value: Boolean) {
            liveScreenShareInForeground = value
        }

        @JvmStatic
        fun isLiveScreenShareInForeground(): Boolean = liveScreenShareInForeground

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


    var TAG: String = "LiveScreenShareActivity"
    private var previousItemCount = 0

    var tempGiftList = mutableListOf<Gift>()

    var gemsRecycler: RecyclerView? = null


    private var pipSizeHandler: Handler? = null
    private var pipSizeRunnable: Runnable? = null
    private var pipSavedRootBackground: Drawable? = null
    private var hasNavigatedToMain = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /* timeoutRunnable = Runnable {
             val lastStreamId = SharedPref.getString("lastStreamId", "")
             if (!TextUtils.isEmpty(lastStreamId)) {
                 pushStreamLeft(lastStreamId)
             }
         }*/

        binding = ActivityLiveScreenShareBinding.inflate(layoutInflater)
        setContentView(binding!!.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) { //uncomment
            setPictureInPictureParams(buildPipParams())
        }
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        rechargeDialog = RechargeDialog(this@LiveScreenShareActivity,
            gemsList
        )
        val isHost = getIntent().getBooleanExtra("host", false)
        liveID = getIntent().getStringExtra("liveID")
        val enableMic = getIntent().getBooleanExtra("enableMic", false)
        inviteApiLink = getIntent().getStringExtra(StreamConstants.TAG_INVITE_LINK);
        micEnabled = enableMic
        // Persist current live so MainActivity can bounce back here if Android 12+
        // finishes us on PiP-X dismissal.
        saveActiveLiveState(isHost, liveID, enableMic, inviteApiLink)
        Log.e(TAG, "onCreate_enableMic: "+enableMic )
        menuBinding = BottomSheetPkAudioMenuBinding.inflate(layoutInflater)
        binding?.liveBottomMenuBar?.btnRoomSeat?.visibility = View.GONE // for cohost need to hide the line

        pusherViewModel = ViewModelProvider(this)[PusherViewModel::class.java]
        val apiInterface = com.cashgate.chobi.utils.api.ApiClient.getClient(applicationContext).create(ApiInterface::class.java)
        apiInterfaceforProfile = com.cashgate.chobi.utils.api.ApiClient.getClient(applicationContext).create(com.cashgate.chobi.utils.api.ApiInterface::class.java)

        apiCallViewModel = ViewModelProvider(this, StreamViewModelFactory(apiInterface, apiInterfaceforProfile!!))[ApiCallViewModel::class.java]

        // Initialize Pusher
        pusherViewModel.initPusher()
        initNetworkCallback()
        pusherViewModel.subscribePrivateChannel(liveID ?: "", isHost, "" , "games")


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
                pusherViewModel.sendUserRemoveResponseViaPusherScreenShare(userID,name?:"",liveID?:"","user_removes")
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
                    App.hideKeyboardActivity(this@LiveScreenShareActivity)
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
                    App.hideKeyboardActivity(this@LiveScreenShareActivity)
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
                    App.hideKeyboardActivity(this@LiveScreenShareActivity)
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
        ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(isSpeakerOn)
        screenCaptureConfig.captureAudio = enableMic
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


        pusherViewModel.cohostRequestResult.observe(this@LiveScreenShareActivity) { cohostRequest ->
            currentCohostRequests = cohostRequest
            RoomRequestListDialog(this@LiveScreenShareActivity, currentCohostRequests?:emptyList())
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
                    this@LiveScreenShareActivity,
                    pusherViewModel,
                    currentCohostRequests?:emptyList()
                )
                dialog.setRoomRequestType(RoomRequestType.REQUEST_TAKE_SEAT)
                dialog.show()
            }

            //   this?.btnAudioOutputButton?.open()

            this?.liveMenu?.setOnClickListener {
                bottomSheetMenuDialog = BottomSheetDialog(
                    this@LiveScreenShareActivity,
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
            Log.d(TAG, "onCreateeee: ")
            navigateToMainSafely()
        }

        binding?.header?.imgClose?.setOnClickListener {
            closeConfirmDialog(getString(R.string.stop_publish_description))
        }


        menuBinding.apply {
            // UI requirement:
            // - micEnabled == true  -> switchAudio should look OFF
            // - micEnabled == false -> switchAudio should look ON
            this.switchAudio.isChecked = !micEnabled
            this.switchAudio2.isChecked = true
            this.switchAudio.setOnClickListener {
                // Keep behavior the same, only invert UI meaning.
                val newEnabled = !micEnabled
                micEnabled = newEnabled
                // reflect inverted UI
                this.switchAudio.isChecked = !micEnabled

                ZEGOSDKManager.getInstance().expressService.openMicrophone(newEnabled)
                screenCaptureConfig.captureAudio = newEnabled
                if (::engine.isInitialized) {
                    engine.updateScreenCaptureConfig(screenCaptureConfig)
                    if (newEnabled) {
                        startMicPublish()
                    } else {
                        stopMicPublish()
                        ZEGOSDKManager.getInstance().expressService.openMicrophone(false)
                    }
                }
            }
            this.switchAudio2.setOnClickListener {
                isSpeakerOn = !isSpeakerOn
                ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(isSpeakerOn)
            }

            this.zegoViocelay.setOnClickListener {
                bottomSheetMenuDialog?.dismiss()
                VoiceEffectDialogUtil.showVoiceEffectBottomSheet(this@LiveScreenShareActivity) { preset ->
                    currentVoicePreset = preset
                    try {
                        if (::engine.isInitialized) {
                            engine.setVoiceChangerPreset(preset)
                        }
                    } catch (_: Throwable) {
                        // ignore
                    }
                }
            }
            this.blockUserLay.setOnClickListener {
                showBlockedUsersBottomSheet()
            }
        }

        //screen share
        binding?.btnPauseLive?.setOnClickListener { v ->
            closeConfirmDialog(getString(R.string.stop_publish_description))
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
                this@LiveScreenShareActivity,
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
                this@LiveScreenShareActivity,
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
                    // finish().  //must check LiveId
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
        //screen share
        getAppIDAndUserIDAndAppSign()
        initEngineAndUser()
        prepareScreenCapture()
        requestPermission()
        setEngineEventHandler()
        setVideoConfig()
        engine.startScreenCapture(screenCaptureConfig)
        loginRoom()
        engine.startPublishingStream(liveID, ZegoPublishChannel.AUX)
        // Publish mic audio as a separate stream only if mic is enabled.
        startMicPublish()
        Log.d(TAG, "onCreate_liveID: "+liveID)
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
                        ToastUtil.show(this@LiveScreenShareActivity, "Cannot find available seat")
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


    fun getstreamLink(){
        // TODO -> app link
        Log.e(TAG, "Invitelink : $inviteApiLink")
        val shortLinkTask = getStreamShareLink(inviteApiLink!!)
        shortLinkTask.addOnCompleteListener(this) { task ->
            Log.e(TAG, "publishTask response ${task.isSuccessful} streamlink $inviteApiLink")
            if (task.isSuccessful) {
                val shortLink = task.result?.shortLink
                inviteApiLink = shortLink.toString()
                inviteSocketLink = "${GetSet.getUserName()} ${getString(R.string.stream_share_description)} $shortLink"
                Log.e(TAG, "onComplete:sendChat ::::::::${inviteApiLink}::::$inviteSocketLink")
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

    override fun onPause() {
        super.onPause()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode) {
            return // Don't stop stream, PiP is active
        }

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
                navigateToMainSafely()
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                navigateToMainSafely()
            }
        })
    }

    private fun navigateToMainSafely() {
      //  if (pipClosedByUser) return
        if (hasNavigatedToMain || isFinishing || isDestroyed) return
        hasNavigatedToMain = true
        // User intentionally ended the stream: stop the redirect-from-MainActivity.
        clearActiveLiveState()
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val broughtExistingMainToFront = activityManager?.appTasks?.any { task ->
            val info = task.taskInfo
            val hasMainInTask =
                info.baseIntent?.component?.className == MainActivity::class.java.name ||
                        info.baseActivity?.className == MainActivity::class.java.name ||
                        info.topActivity?.className == MainActivity::class.java.name
            if (hasMainInTask) {
                task.moveToFront()
            }
            hasMainInTask
        } == true

        if (!broughtExistingMainToFront) {
            val intent = Intent(this@LiveScreenShareActivity, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        }
        // finishAndRemoveTask() (instead of finish()) tears down the entire
        // LiveScreenShareActivity task. Without this, the live task lingers in
        // Recents as a second Chobi card next to MainActivity after the stream
        // ends. Falls back to finish() on very old API levels.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            finishAndRemoveTask()
        } else {
            finish()
        }
    }

    private fun closeConfirmDialog(message: String) {
        val builder = AlertDialog.Builder(this@LiveScreenShareActivity)
        builder.setMessage(message)
        builder.setPositiveButton(getString(R.string.okay)) { dialog, _ ->

            //logout screen share
            engine.stopScreenCapture()
            engine.stopPublishingStream(ZegoPublishChannel.AUX)
            stopMicPublish()
            engine.logoutRoom(liveID)

            apiCallViewModel.stopStream("", liveID ?: "")
            pusherViewModel.livestopstream(GetSet.getUserId(), liveID ?: "")
            pusherViewModel.unSubscribeStreamGuest(liveID ?: "")
            pusherViewModel.emitHostLeaveScreenShare(liveID ?: "")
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
        blockedUsersAdapter = StartLiveFragment.BlockedUsersAdapter(
            blockedList,
            { user ->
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
                            pusherViewModel.sendBlockComment(
                                "block",
                                "1",
                                user.userId ?: "",
                                liveID ?: "",
                                GetSet.getUserId(),
                                liveID ?: ""
                            )
                            alertDialog.dismiss()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }

                alertDialog.show()
            },
        )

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
                this@LiveScreenShareActivity,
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
                val rechargeDialog = RechargeDialog(this@LiveScreenShareActivity, gemsList)
                rechargeDialog.show()
            }
        }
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

                        /*if (giftDialogForMulti != null && giftDialogForMulti.isVisible()) {
                            giftDialogForMulti.dismiss()
                        }*/

                    } else {
                        Toast.makeText(
                            applicationContext,
                            response.body()?.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<CommonResponse>, t: Throwable) {
                    Toast.makeText(applicationContext, t.message, Toast.LENGTH_SHORT).show()
                }
            })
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
            this@LiveScreenShareActivity,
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

    private fun joinOverlayDpToPx(dp: Float): Int =
        (dp * resources.displayMetrics.density + 0.5f).toInt()

    private fun setJoinOverlayViewDpSize(v: View?, wDp: Float, hDp: Float) {
        v ?: return
        val lp = v.layoutParams ?: return
        lp.width = joinOverlayDpToPx(wDp)
        lp.height = joinOverlayDpToPx(hDp)
        v.layoutParams = lp
    }

    /**
     * Fixed join strip above the list: smaller text + hand/avatar images in PiP; restore XML defaults in fullscreen.
     */
    private fun applyUserJoinOverlayTextSizesForPip() {
        val joinedBlock = binding?.itemLayJoined ?: return
        val txtLabel = joinedBlock.txtJoinedText
        val txtName = joinedBlock.txtJoined
        val defaultSmallPx = resources.getDimension(R.dimen.text_small)
        val inPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode
        if (inPip) {
            txtLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            txtName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
        } else {
            txtLabel.setTextSize(TypedValue.COMPLEX_UNIT_PX, defaultSmallPx)
            txtName.setTextSize(TypedValue.COMPLEX_UNIT_PX, defaultSmallPx)
        }

        val hand = joinedBlock.joinedHandContainer
        val avatarWrap = joinedBlock.joinedAvatarContainer
        val imgViewer = joinedBlock.imgViewer
        val imgLay = joinedBlock.joinedAvatarContainer.findViewById<View>(R.id.img_lay)
        if (inPip) {
            setJoinOverlayViewDpSize(hand, 26f, 18f)
            (hand as? ViewGroup)?.getChildAt(0)?.let { setJoinOverlayViewDpSize(it, 14f, 14f) }
            setJoinOverlayViewDpSize(avatarWrap, 40f, 40f)
            setJoinOverlayViewDpSize(imgViewer, 28f, 28f)
            setJoinOverlayViewDpSize(imgLay, 38f, 38f)
        } else {
            setJoinOverlayViewDpSize(hand, 42f, 24f)
            (hand as? ViewGroup)?.getChildAt(0)?.let { setJoinOverlayViewDpSize(it, 24f, 24f) }
            setJoinOverlayViewDpSize(avatarWrap, 56f, 56f)
            setJoinOverlayViewDpSize(imgViewer, 40f, 40f)
            setJoinOverlayViewDpSize(imgLay, 54f, 54f)
        }
    }

    fun userJoinCommon(map: HashMap<String?, String?>) {
        Log.e(TAG, "userjoined : ${Gson().toJson(map)}")
        binding?.userJoin?.visibility = View.VISIBLE
        applyUserJoinOverlayTextSizesForPip()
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
                                this@LiveScreenShareActivity,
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
            this?.txtJoined?.text = if (displayName.isNotEmpty()) "@$displayName" else ""

            val avatarUrl = map[Constants.TAG_USER_IMAGE]?.trim().orEmpty()
            if (avatarUrl.isNotEmpty()) {
                this?.joinedHandContainer?.visibility = View.GONE
                this?.joinedAvatarContainer?.visibility = View.VISIBLE
                this?.imgViewer?.let { iv ->
                    Glide.with(this@LiveScreenShareActivity).load(avatarUrl).into(iv)
                }
            } else {
                this?.joinedHandContainer?.visibility = View.VISIBLE
                this?.joinedAvatarContainer?.visibility = View.GONE
            }

            this?.itemLay?.visibility = View.VISIBLE

            if (map["verified_user"] == "1") {
                this?.txtJoined?.setCompoundDrawablesWithIntrinsicBounds(
                    0,
                    0,
                    R.drawable.ic_verified,
                    0
                )
            } else {
                this?.txtJoined?.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            }

            txtName?.setOnClickListener { view ->
                App.preventMultipleClick(view)
                getProfile(map[Constants.TAG_USER_ID] ?: "")
            }

            // Match PkLiveStreamingActivity: apply text_color gradient after @name is set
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
                            pusherViewModel.sendGiftPusherScreenShare(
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
                                "",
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
                                        pusherViewModel.sendGiftPusherScreenShare(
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
                                target: com.bumptech.glide.request.target.Target<Drawable>?,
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
                        getStorageDirectory(this@LiveScreenShareActivity) + "/Chobi/Gift/Animated/$fileName"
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
                            this@LiveScreenShareActivity,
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
                        getStorageDirectory(this@LiveScreenShareActivity) + "/Chobi/Gift/Audio/$audioFileName"
                    val audioFile = File(audioPath)

                    val videoFileName = giftListItems[0].videoPath.substringAfterLast("/")
                    val videoPath =
                        getStorageDirectory(this@LiveScreenShareActivity) + "/Chobi/Gift/Animated/$videoFileName"
                    val videoFile = File(videoPath)

                    if (audioFile.exists() && videoFile.exists()) {
                        val mediaPlayer = MediaPlayer()
                        try {
                            mediaPlayer?.setDataSource(
                                this@LiveScreenShareActivity,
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
                            this@LiveScreenShareActivity,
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
                            this@LiveScreenShareActivity,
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
                    val parser = SVGAParser(this@LiveScreenShareActivity)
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
                getStorageDirectory(this@LiveScreenShareActivity) + "/Chobi/Gift/Animated/$fileName"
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
                getStorageDirectory(this@LiveScreenShareActivity) + "/Chobi/Gift/Animated/" + fileName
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
                            this@LiveScreenShareActivity,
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
                null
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

    //screen share

    fun getAppIDAndUserIDAndAppSign() {
        appID = KeyCenter.getInstance().appID
        userID = UserIDHelper.getInstance().userID
        appSign = KeyCenter.getInstance().appSign
    }


    fun initEngineAndUser() {
        val profile = ZegoEngineProfile().apply {
            appID = this@LiveScreenShareActivity.appID!!
            appSign = this@LiveScreenShareActivity.appSign
            scenario = ZegoScenario.BROADCAST
            application = this.application
        }

        engine = ZegoExpressEngine.createEngine(profile, null)
        user = ZegoUser(GetSet.getUserId())

        // Start with natural voice for each new screen-share session.
        // If user selected an effect BEFORE entering this screen, consume it once (no persistence).
        // Otherwise default to NONE (natural voice).
        try {
            val pending = VoiceEffectDialogUtil.consumePendingPreset()
            currentVoicePreset = pending
            engine.setVoiceChangerPreset(currentVoicePreset)
        } catch (_: Throwable) {
            // ignore
        }
    }

    fun prepareScreenCapture() {
        engine.enableHardwareEncoder(true)
        engine.setVideoSource(
            ZegoVideoSourceType.SCREEN_CAPTURE,
            ZegoPublishChannel.AUX
        )
        engine.setAudioSource(
            ZegoAudioSourceType.SCREEN_CAPTURE,
            ZegoPublishChannel.AUX
        )
    }

    private fun startMicPublish() {
        if (!micEnabled) return
        startMicForegroundServiceIfNeeded()
        val sid = liveID ?: return
        micStreamID = "${sid}_call"
        //  micStreamID = "${sid}_mic"
        // Use the same engine path as LiveAudioRoomActivity (ZEGOSDKManager.expressService)
        // so mic keeps working when host is minimized/backgrounded.
        try {
            ZegoExpressEngine.getEngine().setVoiceChangerPreset(currentVoicePreset)
        } catch (_: Throwable) {
            // ignore
        }
        ZEGOSDKManager.getInstance().expressService.openMicrophone(true)
        ZEGOSDKManager.getInstance().expressService.startPublishingStream(micStreamID)
    }

    private fun stopMicPublish() {
        // Stops MAIN channel publish
        try {
            ZEGOSDKManager.getInstance().expressService.stopPublishingStream()
        } catch (_: Throwable) {
            // ignore
        }
        stopMicForegroundServiceIfNeeded()
    }

    //minimize app start audio hearing
    private fun startMicForegroundServiceIfNeeded() {
        if (micFgServiceStarted) return
        try {
            val intent = Intent(this, ScreenShareMicForegroundService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
            micFgServiceStarted = true
        } catch (_: Throwable) {
            // ignore
        }
    }

    private fun stopMicForegroundServiceIfNeeded() {
        if (!micFgServiceStarted) return
        try {
            stopService(Intent(this, ScreenShareMicForegroundService::class.java))
        } catch (_: Throwable) {
            // ignore
        } finally {
            micFgServiceStarted = false
        }
    }

    fun loginRoom() {
        engine.loginRoom(liveID, user)
    }

    fun setVideoConfig() {
        val videoConfig = engine.getVideoConfig(ZegoPublishChannel.AUX)
        // videoConfig.encodeHeight = encodeResolutionHeight.text.toString().toInt()
        //  videoConfig.encodeWidth = encodeResolutionWidth.text.toString().toInt()
        //  videoConfig.fps = frameRateEdit.text.toString().toInt()
        //  videoConfig.bitrate = bitrateEdit.text.toString().toInt()

        engine.setVideoConfig(videoConfig, ZegoPublishChannel.AUX)
    }

    fun requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(
                arrayOf(
                    "android.permission.RECORD_AUDIO",
                    "android.permission.FOREGROUND_SERVICE"
                ),
                101
            )
        }
    }

    fun setEngineEventHandler() {
        // IMPORTANT:
        // Never call engine.setEventHandler(...) here. The app uses a global aggregator
        // (SimpleExpressEventHandler) so multiple screens can receive callbacks.
        // Overriding the engine handler will break LiveScreenShareRoomFragment callbacks
        // (exactly the “one direction works” issue you reported).
        if (screenShareEventHandler != null) return

        screenShareEventHandler = object :
            com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler() {
            override fun onRoomStateChanged(
                roomID: String,
                reason: ZegoRoomStateChangedReason,
                errorCode: Int,
                extendedData: JSONObject
            ) {
                super.onRoomStateChanged(roomID, reason, errorCode, extendedData)
            }

            override fun onScreenCaptureExceptionOccurred(exceptionType: ZegoScreenCaptureExceptionType) {
                super.onScreenCaptureExceptionOccurred(exceptionType)
                AppLogger.getInstance().receiveCallback("screen capture exception occurred: %s", exceptionType)
                Toast.makeText(applicationContext, getString(R.string.cannot_start), Toast.LENGTH_SHORT).show()
                //logout screen share
                try {
                    engine.stopScreenCapture()
                } catch (_: Throwable) {
                }
                try {
                    engine.stopPublishingStream(ZegoPublishChannel.AUX)
                } catch (_: Throwable) {
                }
                stopMicPublish()
                try {
                    engine.logoutRoom(liveID)
                } catch (_: Throwable) {
                }
                apiCallViewModel.stopStream("", liveID ?: "")
                pusherViewModel.livestopstream(GetSet.getUserId(), liveID ?: "")
                pusherViewModel.unSubscribeStreamGuest(liveID ?: "")
                pusherViewModel.emitHostLeaveScreenShare(liveID ?: "")
            }
        }

        ZEGOSDKManager.getInstance().expressService.addEventHandler(screenShareEventHandler, true)
    }


    //For PIP view
    private fun startPipSizeKeeper() {  //uncomment
        pipSizeHandler = Handler(Looper.getMainLooper())
        pipSizeRunnable = object : Runnable {
            override fun run() {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        try {
                            setPictureInPictureParams(buildPipParams())
                        } catch (_: Throwable) {}
                    }
                    pipSizeHandler?.postDelayed(this, 500) // refresh every 500ms
                }
            }
        }
        pipSizeHandler?.postDelayed(pipSizeRunnable!!, 500)
    }

    private fun stopPipSizeKeeper() {
        pipSizeRunnable?.let { pipSizeHandler?.removeCallbacks(it) }
        pipSizeHandler = null
        pipSizeRunnable = null
    }


    private fun pipShellAspectRatio(): Rational = Rational(4, 3)

    private fun pipSourceRectHintForAspect(): Rect? {
        val root = binding?.root ?: return null
        val w = root.width
        val h = root.height
        if (w <= 0 || h <= 0) return null
        val ratio = pipShellAspectRatio()
        val ar = ratio.numerator.toDouble() / ratio.denominator.toDouble()
        var boxW = w
        var boxH = ((boxW / ar).toInt()).coerceAtLeast(1)
        if (boxH > h) {
            boxH = h
            boxW = ((h * ar).toInt()).coerceAtLeast(1)
        }
        val loc = IntArray(2)
        root.getLocationOnScreen(loc)
        val left = loc[0] + (w - boxW) / 2
        val top = loc[1] + (h - boxH) / 2
        return Rect(left, top, left + boxW, top + boxH)
    }

    private fun buildPipParams(): PictureInPictureParams {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val aspect = pipShellAspectRatio()
            val builder = PictureInPictureParams.Builder().setAspectRatio(aspect)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                builder.setExpandedAspectRatio(aspect)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Auto-enter PiP on minimize for Android 12+ (smooth transition).
                builder.setAutoEnterEnabled(true)
                builder.setSeamlessResizeEnabled(true)
            }
            if (!isInPictureInPictureMode) {
                val hint = pipSourceRectHintForAspect()
                if (hint != null && !hint.isEmpty) {
                    builder.setSourceRectHint(hint)
                }
            }
            builder.build()
        } else {
            PictureInPictureParams.Builder().build()
        }
    }

    private fun pipCornerRadiusPx(): Float = 14f * resources.displayMetrics.density

    private fun applyPipWindowShape() {
        val root = binding?.root ?: return
        if (pipSavedRootBackground == null) {
            pipSavedRootBackground = root.background
        }
        root.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = pipCornerRadiusPx()
            setColor(Color.BLACK)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            root.clipToOutline = true
            root.outlineProvider = ViewOutlineProvider.BACKGROUND
        }
    }

    private fun clearPipWindowShape() {
        val root = binding?.root ?: return
        root.background = pipSavedRootBackground
        pipSavedRootBackground = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            root.clipToOutline = false
        }
    }


    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode) {
                return
            }
            // Update params just before entering PiP
            setPictureInPictureParams(buildPipParams())
            enterPictureInPictureMode(buildPipParams())
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)

        wasInPipMode = isInPictureInPictureMode

        if (!isInPictureInPictureMode && isFinishing) {
            pipClosedByUser = true
            return  // Nothing else to restore — activity is going away
        }

        if (isInPictureInPictureMode) {
            // Start size keeper to prevent Android from shrinking PiP
            startPipSizeKeeper()
            applyPipWindowShape()

            // Hide all UI
            binding?.liveBottomMenuBar?.root?.visibility = View.GONE
            binding?.header?.root?.visibility = View.GONE
            binding?.bubbleView?.visibility = View.GONE
            binding?.svgaImage?.visibility = View.GONE
            binding?.webView?.visibility = View.GONE
            binding?.giftPlayerLay?.visibility = View.GONE
            binding?.galaxyGiftLay?.visibility = View.GONE
            binding?.seatContainer?.visibility = View.GONE
            binding?.userJoin?.visibility = View.GONE
            binding?.btnPauseLive?.visibility = View.GONE
            binding?.textLevell?.visibility = View.GONE
            binding?.overlayView?.visibility = View.GONE
            binding?.imageBackground?.visibility = View.GONE
            binding?.layoutViewers?.visibility = View.GONE
            binding?.pauseLay?.visibility = View.GONE
            binding?.newBar?.visibility = View.GONE

            binding?.liveMessageView?.setBackgroundColor(Color.parseColor("#CC000000"))
            binding?.liveMessageView?.visibility = View.VISIBLE
            binding?.liveMessageView?.setPadding(8, 8, 8, 8)

            if (commentList.isNotEmpty()) {
                binding?.liveMessageView?.scrollToPosition(commentList.size - 1)
            }
            commentsAdapter.setPipUiScale(PIP_COMMENT_UI_SCALE)
            applyUserJoinOverlayTextSizesForPip()

        } else {
            // Stop size keeper when exiting PiP
            stopPipSizeKeeper()
            commentsAdapter.setPipUiScale(1f)
            clearPipWindowShape()
            // Restore all UI
            binding?.liveBottomMenuBar?.root?.visibility = View.VISIBLE
            binding?.header?.root?.visibility = View.VISIBLE
            binding?.liveMessageView?.visibility = View.VISIBLE
            binding?.seatContainer?.visibility = View.GONE
            binding?.btnPauseLive?.visibility = View.INVISIBLE
            binding?.textLevell?.visibility = View.VISIBLE
            binding?.imageBackground?.visibility = View.VISIBLE
            binding?.layoutViewers?.visibility = View.VISIBLE
            binding?.pauseLay?.visibility = View.VISIBLE
            binding?.newBar?.visibility = View.VISIBLE
            binding?.liveMessageView?.setBackgroundColor(Color.TRANSPARENT)
            binding?.liveMessageView?.setPadding(0, 0, 0, 0)
            applyUserJoinOverlayTextSizesForPip()

            // Force comment rows (notably the multi-line welcome message) to be
            // re-bound AFTER the RecyclerView has been re-measured at full width.
            // setPipUiScale(1f) above already calls notifyDataSetChanged(), but at
            // that moment the view tree hasn't laid out yet, so wrap_content
            // TextViews re-bind with the still-narrow PiP width.
            binding?.liveMessageView?.let { rv ->
                rv.post {
                    rv.adapter?.notifyDataSetChanged()
                    if (commentList.isNotEmpty()) {
                        rv.scrollToPosition(commentList.size - 1)
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        setLiveScreenShareInForeground(true)
    }

    override fun onStop() {
        super.onStop()
        setLiveScreenShareInForeground(false)
        if (wasInPipMode && isFinishing) {
            pipClosedByUser = true
            timeoutRunnable?.let { handler.removeCallbacks(it) }
            Log.d(TAG, "onStop: PiP close detected on Android 12/13+, skipping navigateToMain")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!pipClosedByUser) {
            // your existing stream/engine cleanup if needed on natural destroy
        }
        stopPipSizeKeeper() //uncomment
        networkCallback?.let {
            connectivityManager.unregisterNetworkCallback(it)
        }
        screenShareEventHandler?.let {
            try {
                ZEGOSDKManager.getInstance().expressService.removeEventHandler(it)
            } catch (_: Throwable) {
            }
        }
        screenShareEventHandler = null
    }
}

