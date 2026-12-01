package com.cashgate.chobi.Zego.Screenshare

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.graphics.SurfaceTexture
import android.view.SurfaceView
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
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
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.ChooseLiveTypeActivity
import com.cashgate.chobi.Zego.Model.GiftList
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.AudioFileDownloaderTask
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.CommentsAdapter
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.FileDownloaderTask
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.RechargeDialog
import com.cashgate.chobi.Zego.liveaudioroom.NetworkChangeCallback
import com.cashgate.chobi.Zego.liveaudioroom.NetworkChangeListener
import com.cashgate.chobi.Zego.liveaudioroom.ProfileDialogHelper
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.ApiCallViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.KeyboardUtils
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.PusherViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StreamViewModelFactory
import com.cashgate.chobi.Zego.pkbattle.Adapter.ColorsAdapter
import com.cashgate.chobi.Zego.pkbattle.activity.LeaderBoardActivity
import com.cashgate.chobi.Zego.pkbattle.activity.onCoHostClicked
import com.cashgate.chobi.Zego.pkbattle.callbacks.JoinCoHost
import com.cashgate.chobi.Zego.pkbattle.components.audioroom.LiveAudioRoomSeatContainer
import com.cashgate.chobi.Zego.pkbattle.components.audioroom.TakeSeatButton
import com.cashgate.chobi.Zego.pkbattle.dialogs.LiveViewersListBtmsheet
import com.cashgate.chobi.Zego.pkbattle.fragments.VoiceEffectDialogUtil
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager.LiveAudioRoomListener
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestExtendedData
import com.cashgate.chobi.Zego.pkbattle.internal.business.RoomRequestType
import com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom.LiveAudioRoomLayoutConfig
import com.cashgate.chobi.Zego.pkbattle.internal.business.audioroom.LiveAudioRoomSeat
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKCallBack
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.express.IExpressEngineEventHandler
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.zim.IZIMEventHandler
import com.cashgate.chobi.Zego.pkbattle.internal.utils.ToastUtil
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.chobi.purchase.WalletActivity
import com.cashgate.chobi.databinding.BottomSheetPkAudioMenuBinding
import com.cashgate.chobi.databinding.FragmentLiveScreenShareRoomBinding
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
import com.cashgate.chobi.utils.TransparentProgressDialog
import com.cashgate.chobi.utils.Util
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.opensource.svgaplayer.SVGACallback
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.ZegoMediaPlayer
import im.zego.zegoexpress.callback.IZegoMediaPlayerEventHandler
import im.zego.zegoexpress.constants.ZegoAlphaLayoutType
import im.zego.zegoexpress.constants.ZegoMediaPlayerState
import im.zego.zegoexpress.constants.ZegoMultimediaLoadType
import im.zego.zegoexpress.constants.ZegoRoomState
import im.zego.zegoexpress.constants.ZegoRoomStateChangedReason
import im.zego.zegoexpress.constants.ZegoScenario
import im.zego.zegoexpress.constants.ZegoStreamResourceMode
import im.zego.zegoexpress.constants.ZegoUpdateType
import im.zego.zegoexpress.constants.ZegoViewMode
import im.zego.zegoexpress.entity.ZegoCanvas
import im.zego.zegoexpress.entity.ZegoEngineProfile
import im.zego.zegoexpress.entity.ZegoMediaPlayerResource
import im.zego.zegoexpress.entity.ZegoPlayerConfig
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
import kotlin.collections.component1
import kotlin.collections.component2

class LiveScreenShareRoomFragment : Fragment(),NetworkChangeCallback {

    private var _binding: FragmentLiveScreenShareRoomBinding? = null
    private val binding get() = _binding

    private var selectedMutualId: ArrayList<String> = ArrayList()

    private var seatLayoutConfig: LiveAudioRoomLayoutConfig? = null

    private var  commentEditDialog:BottomSheetDialog? =  null

    private val TAG: String = "LiveScreenShareRoomFragment"

    private var ITEM_LIMIT = 8

    var tempGiftList = mutableListOf<Gift>()


    private val VIEW_TYPE_BANNER = 2

    var   liveEndDialog : AlertDialog?= null

    var endingLayout:View?=null

    var edtMessageNew: EditText?= null
    private var first = false
    private var networkJob: Job? = null



    var bottomSheetMenuDialog : BottomSheetDialog? =null
    private lateinit var menuBinding: BottomSheetPkAudioMenuBinding

    var isWelcomeMessageAdded = false

    var isSpeakerOn = false

    private lateinit var slideInAnimation: TranslateAnimation
    private lateinit var slideOutAnimation: TranslateAnimation


    var commentList = arrayListOf<HashMap<String?, String?>>()

    private var isCommentsScrolled = false
    private lateinit var commentsAdapter: CommentsAdapter
    private var previousItemCount = 0

    val giftLists = ArrayList<GiftList>()
    val giftListItems = ArrayList<GiftList>()
    var  loopcount = 0

    var  count = 0
    val guestRequestedUsers = mutableListOf<String>()

    private lateinit var giftMediaPlayer: ZegoMediaPlayer
    private lateinit var giftSurfaceView: SurfaceView

    var   remainingGiftCount = 0
    private lateinit var apiCallViewModel: ApiCallViewModel
    private var apiInterfaceforProfile: com.cashgate.chobi.utils.api.ApiInterface ?=null
    private var apiInterface: ApiInterface? = null

    var joinCoHost: JoinCoHost? = null

    private lateinit var networkListener: NetworkChangeListener


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            arguments?.let {
                isHost = it.getBoolean("host", false)
                roomID = it.getString("liveID")
                publisherName = it.getString("publisher_name")        // 👈 add this
                streamType = it.getString("type")                     // 👈 add this
                streamTitle = it.getString("title")
                inviteLink = it.getString("invite_link")
                token = it.getString("token")
                hostId = it.getString("hostId")
                hostName = it.getString("hostName")
                hostImage = it.getString("hostImage")
                followStatus = it.getString("follow_sts")
                hostLevel = it.getString("host_level")
                lastGiftedDate = it.getString("last_gifted_date")
                profileVerified = it.getString("profile_verified")
                mainStreamName = it.getString("main_stream_name")
                from = it.getString("from")
                crown_url = it.getString("crown_url")
                fragmentIndex = it.getInt("fragment_index", -1)       // default -1 if missing
            }

            networkListener = NetworkChangeListener(requireContext(), this)
            networkListener.startListening()

        }

        joinCoHost = (if (context is JoinCoHost) {
            context
        } else {
            Log.e("JoinCoHost", "Host activity does not implement JoinCoHost")
            null // optional fallback
        }) as JoinCoHost?

        requireActivity().onBackPressedDispatcher.addCallback(requireActivity()){
            val userList = ZEGOLiveAudioRoomManager.getInstance().audioRoomSeatList
            val localUserId = ZEGOSDKManager.getInstance().expressService.getCurrentUser()?.userID
            val isJoined = userList.any { it.user?.userID == localUserId } // safe call
            if(isJoined){
                closeConfirmDialog(requireActivity().getString(R.string.really_want_exit))
            }else {
                ZEGOSDKManager.getInstance().logoutRoom(null)
                Log.e(TAG, "onPause: "+1 )
                pusherViewModel.unSubscribeStreamScreenShare(GetSet.getUserId(), roomID ?: "")
                pusherViewModel.emitHostLeaveScreenShare(GetSet.getUserId())
                val newIntent = Intent(requireContext(), ChooseLiveTypeActivity::class.java)
                startActivity(newIntent)
                requireActivity().finish()
            }
        }



    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): ConstraintLayout? {
        _binding = FragmentLiveScreenShareRoomBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ZEGOLiveStreamingManager.getInstance().leave()
        binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.GONE  // cohost equest need to hide this line
        GetSet.setHostImage(hostImage?:"")

        playGiftAnimation(crown_url,binding?.header?.hadersvgaImage)

        rechargeDialog = RechargeDialog(requireActivity(), gemsList)

        if (TextUtils.isEmpty(roomID)) {
            requireActivity().finish()
            return
        }
        menuBinding = BottomSheetPkAudioMenuBinding.inflate(layoutInflater)

        binding?.webView!!.settings.apply {
            javaScriptEnabled = true
            builtInZoomControls = false
            setSupportZoom(false)
        }
        binding?.webView?.clearCache(true)
        binding?.webView?.setBackgroundColor(Color.TRANSPARENT)

        binding?.liveBottomMenuBar?.btnTakeSeatButton?.setOnClickListener {
            pusherViewModel.onSendRoomRequestScreenShare(roomID?:"",hostId?:"",hostName?:"",crown_url)
            binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.GONE
        }

//        binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.
        binding?.liveBottomMenuBar?.liveMenu?.visibility = View.GONE
        apiInterface = com.cashgate.chobi.utils.api.ApiClient.getClient(requireContext()).create(ApiInterface::class.java)
        apiInterfaceforProfile = com.cashgate.chobi.utils.api.ApiClient.getClient(requireContext()).create(com.cashgate.chobi.utils.api.ApiInterface::class.java)

        pusherViewModel = ViewModelProvider(this)[PusherViewModel::class.java]
        apiCallViewModel = ViewModelProvider(this, StreamViewModelFactory(apiInterface!!,apiInterfaceforProfile!!)
        )[ApiCallViewModel::class.java]
        // Initialize Pusher
        pusherViewModel.initPusher()
        pusherViewModel.subscribePrivateChannel(roomID ?: "", isHost,publisherName , "games")
        
        if (!isHost) {
            subscribeStream("single", "pusheronConnect")
        }

        apiCallViewModel.getFreeGems(0)
        apiCallViewModel.gemsList.observe(viewLifecycleOwner){
            gemsList.clear()
            gemsList.addAll(it)
            commentsAdapter.notifyDataSetChanged()
        }

        apiCallViewModel.stopStreamResult.observe(viewLifecycleOwner) { dataMap ->
            // dataMap is Map<String, String>
            dataMap.forEach { (key, value) ->
                Log.e("StopStream", "$key = $value")
            }
            val intent = Intent(requireActivity(), MainActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }

        apiCallViewModel.fetchStreamDetails(GetSet.getUserId(),roomID?:"")
        apiCallViewModel.fetchStreamInfo(roomID?:"","viewer","games")

        apiCallViewModel.streamInfo.observe(viewLifecycleOwner){
            if(isAdded){
                if(it !=null && it.totalGemEarning !=null) {
                    binding?.header?.tvDiamond?.text = Util.formatNumberToAbbreviation(it.totalGemEarning.toLong())
                }
            }
        }

        apiCallViewModel.streamDetails.observe(viewLifecycleOwner) { result ->
            if(!result.type.equals(Constants.TAG_LIVE)){
                showLiveEndDialog()
            }
        }

        pusherViewModel.bloack.observe(viewLifecycleOwner){ event ->
            event.getContentIfNotHandled()?.let {
                Toast.makeText(requireContext(), getString(R.string.you_have_been_removed_by_the_host), Toast.LENGTH_SHORT).show()
                val intent = Intent(requireActivity(), MainActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            }
        }

        pusherViewModel.galaxyArrayLiveData.observe(viewLifecycleOwner){ event ->
            event.getContentIfFresh(5000L)?.let {
                galaxyGiftAnimation(it)
            }
        }

        commentsAdapter = CommentsAdapter(requireContext(), commentList, hostId,
            object : CommentsAdapter.OnCommentClickListener {
                override fun onUserClicked(userId: String) {
                    getProfile(userId, true)
                }
            })
        val commentLayoutManager = CustomLayoutManager(requireContext())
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

        pusherViewModel.privateEventsComment.observe(viewLifecycleOwner){ event ->
            event.getContentIfNotHandled()?.let {
                addComment(it)
            }
        }


        pusherViewModel.coHostAccepted.observe(viewLifecycleOwner){ event ->
            val it = event.getContentIfNotHandled() ?: return@observe
            pusherViewModel.coHostAccepted.removeObservers(this)
            Log.e(TAG, "onViewCreated: "+it.response_type)
            Log.e(TAG, "onViewCreated:hii "+findAvailableSeatIndex())
            if(it.response_type.equals("cohost_rejected")){
                binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.VISIBLE
            }else if(it.response_type.equals("user_removes")){
                if(it.to_user_id.equals(GetSet.getUserId())) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.kick_out_speaker_success), Toast.LENGTH_SHORT
                    ).show()
                    val intent = Intent(requireActivity(), MainActivity::class.java)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
        }


        binding?.liveMessageView?.setOnTouchListener { v, event ->
            KeyboardUtils.hideSoftKeyboard(requireActivity()) // Hide the keyboard when the parent layout is touched
            false
        }

        pusherViewModel.privateEventsUserJoin.observe(viewLifecycleOwner){ event ->
            event.getContentIfNotHandled()?.let {
                userJoinCommon(it)
            }
        }

        pusherViewModel.entranceEffectInfo.observe(viewLifecycleOwner) { event ->
            event.getContentIfNotHandled()?.let { effectUrl ->
                val giftList = GiftList("mp4", effectUrl, "", effectUrl, "0", animation_duration)
                entranceEffect(giftList)
            }
        }


        binding?.header?.textViewViewerscount?.setOnClickListener { v ->
            App.preventMultipleClick(v)
            // nov29
            getStreamViewersInfo("viewers")
        }


        binding?.newBar.let {
            it?.visibility = View.VISIBLE
        }

        pusherViewModel.giftInfo.observe(viewLifecycleOwner) { event ->
            val it = event.getContentIfFresh(5000L) ?: return@observe
            val iconType = it.iconType
            val tcount = it.giftCount
            val data = it.data


            when (iconType) {
                "svga" -> {
                    App.hideKeyboardActivity(requireActivity())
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
                    App.hideKeyboardActivity(requireActivity())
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
                    App.hideKeyboardActivity(requireActivity())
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


        // binding.ZegoBottomMenuBar.visibility = View.VISIBLE

        binding?.header?.let {
            Glide.with(requireContext())
                .load(hostImage)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(it.userProfileImageNew)
        }

        Glide.with(requireContext())
            .load(hostImage)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(binding?.imageBackground!!)


        Glide.with(requireContext())
            .load(hostImage)
            .error(R.mipmap.ic_launcher)
            .into(binding?.endingLayout?.userProfileImageNew!!)

        binding?.header?.txtViewHeadingNew?.text = hostName

        binding?.header?.imgClose?.setOnClickListener {
            val userList = ZEGOLiveAudioRoomManager.getInstance().audioRoomSeatList
            val localUserId = ZEGOSDKManager.getInstance().expressService.getCurrentUser()?.userID
            val isJoined = userList.any { it.user?.userID == localUserId } // safe call
            if(isJoined){
                closeConfirmDialog(requireActivity().getString(R.string.really_want_exit))
            }else {
                ZEGOSDKManager.getInstance().logoutRoom(null)
                Log.e(TAG, "onPause: "+2 )
                pusherViewModel.unSubscribeStreamScreenShare(GetSet.getUserId(), roomID ?: "")
                val newIntent = Intent(requireContext(), MainActivity::class.java)
                startActivity(newIntent)
                requireActivity().finish()
            }
        }

        binding?.textLevell?.setOnClickListener { v ->
            App.preventMultipleClick(v)
            val from = "hour"
            LeaderBoardActivity.getInstance(
                parentFragmentManager,
                from,
                "",
                "",
                "",
                requireContext(),
                object : onCoHostClicked {
                    override fun onUserTapped(x: Float, y: Float) {}
                    override fun onCoHostClick(userId: String?, type: String?, userName: String?, v: View?) {
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "", true)
                        }
                    }
                    override fun onFirstItemSizeCalculated(width: Int, height: Int, viewtype: Int) {}
                    override fun onZoneTimeClicked(str: MutableMap<String, String>?) {}
                    override fun onLeaderBoardClick(stream: com.cashgate.chobi.Zego.Model.LeaderBoardUser.Stream?, type: String?, userId: String?) {
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "", true)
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
                parentFragmentManager,
                from,
                "",
                "",
                "",
                requireContext(),
                object : onCoHostClicked {
                    override fun onUserTapped(x: Float, y: Float) {}
                    override fun onCoHostClick(userId: String?, type: String?, userName: String?, v: View?) {
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "", true)
                        }
                    }
                    override fun onFirstItemSizeCalculated(width: Int, height: Int, viewtype: Int) {}
                    override fun onZoneTimeClicked(str: MutableMap<String, String>?) {}
                    override fun onLeaderBoardClick(stream: com.cashgate.chobi.Zego.Model.LeaderBoardUser.Stream?, type: String?, userId: String?) {
                        if (type?.trim()?.equals("profile", true) == true) {
                            getProfile(userId ?: "", true)
                        }
                    }
                    override fun onSendRequest(from: String?, name: String?, userId: String?, position: String?) {}
                },
                ""
            )
        }

        binding?.liveBottomMenuBar.apply {
            //mic fun
            this?.liveMenu?.setOnClickListener {
                bottomSheetMenuDialog = BottomSheetDialog(
                    requireContext(),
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
                openGiftDialog("",hostId?:"",publisherName)
            }
            this?.share?.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "")
                }
                startActivity(Intent.createChooser(intent, getString(R.string.share_link)))
            }

            this?.btnTakeSeatButton?.setTakeSeatListener(object : TakeSeatButton.TakeSeatListener {
                override fun onSeatRequestAccepted() {
                    // Seat accepted → TRUE case
                    // Example: show toast or update UI
                    joinCoHost?.onDataReceived(true)
                    Toast.makeText(requireActivity(), "Seat request accepted", Toast.LENGTH_SHORT).show()
                }

                override fun onSeatRequestRejected() {
                    // Seat rejected → handle rejection
                    joinCoHost?.onDataReceived(false)
                    Toast.makeText(requireActivity(), "Seat request rejected", Toast.LENGTH_SHORT).show()
                }
            })
        }


        pusherViewModel.updated_gem.observe(viewLifecycleOwner){
            updateGemFromPkChannel(it?:"")
        }

        pusherViewModel.privateEventsEnd.observe(viewLifecycleOwner){ event ->
            event.getContentIfNotHandled()?.let {
                if(it.equals(hostId)){
                    //initLiveEndDialog()
                    Log.e(TAG, "onViewCreatedprivateEventsEnd: "+it)
                    Log.e(TAG, "onViewCreatedprivateEventsEnd: "+hostId)
                    showLiveEndDialog()
                }
            }
        }

        pusherViewModel.streamDetailsViewersInfo.observe(viewLifecycleOwner){
            binding?.header?.textViewViewerscount?.text = it?.watchCount?.let { Util.formatNumberToAbbreviation(it.toLong()) } ?: "0"
            binding?.endingLayout?.txtViewCountTwo?.text = it?.watchCount?.let { Util.formatNumberToAbbreviation(it.toLong()) } ?: "0"
        }


        menuBinding.apply {
            this.switchAudio.isChecked = true
            this.switchAudio2.isChecked = true
            this.switchAudio.setOnClickListener {
                val microphoneOpen = ZEGOSDKManager.getInstance().expressService.isMicrophoneOpen()
                ZEGOSDKManager.getInstance().expressService.openMicrophone(!microphoneOpen)
            }
            this.switchAudio2.setOnClickListener {
                isSpeakerOn = !isSpeakerOn
                ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(isSpeakerOn)
            }
            this.blockUserLay.visibility = View.GONE

            this.zegoViocelay.setOnClickListener {
                bottomSheetMenuDialog?.dismiss()
                VoiceEffectDialogUtil.showVoiceEffectBottomSheet(requireContext())
            }
        }

        // two rows, four columns
        seatLayoutConfig = LiveAudioRoomLayoutConfig().apply {
            rowSpacing = Utils.dp2px(8f, resources.displayMetrics)
        }
        ZEGOLiveAudioRoomManager.getInstance().init(seatLayoutConfig)
        binding?.seatContainer?.setLayoutConfig(seatLayoutConfig)

        binding?.seatContainer?.setRoleCheckListener(object : LiveAudioRoomSeatContainer.RoleCheckListener {
            override fun onRoleChecked(userId: String, role: LiveAudioRoomSeatContainer.UserRole) {
                //viwer send the cohost and host send git fun
                getProfile(userId, true)
            }
        })



        ZEGOSDKManager.getInstance().expressService.openCamera(false)
        ZEGOSDKManager.getInstance().expressService.addEventHandler(object :
            IExpressEngineEventHandler() {
            override fun onRoomStreamUpdate(
                roomID: String?,
                updateType: ZegoUpdateType?,
                streamList: ArrayList<ZegoStream>,
                extendedData: JSONObject?
            ) {
                super.onRoomStreamUpdate(roomID, updateType, streamList, extendedData)
                for (zegoStream in streamList) {
                    Log.d(TAG, "Stream ADD detected ifff: ${zegoStream.streamID}")
                    if (updateType == ZegoUpdateType.ADD) {
                        Log.d(TAG, "Stream ADD detected: ${zegoStream.streamID}")
                        val config = ZegoPlayerConfig().apply {
                            resourceMode = ZegoStreamResourceMode.ONLY_RTC
                        }
                        ZEGOSDKManager.getInstance().expressService.startPlayingStream(
                            zegoStream.streamID,
                            config
                        )
                        // If this is the mic-only stream ("<liveID>_call"), play audio only.
                        if (zegoStream.streamID.endsWith("_call")) {
                            ZEGOSDKManager.getInstance().expressService.mutePlayStreamAudio(zegoStream.streamID, false)
                            // Ensure audio output route is speaker (viewer side).
                            ZEGOSDKManager.getInstance().expressService.setAudioRouteToSpeaker(true)
                        } else {
                            activity?.runOnUiThread {
                                playStreamOnTextureView(zegoStream.streamID)
                            }
                        }
                    } else {
                        ZEGOSDKManager.getInstance().expressService.stopPlayingStream(zegoStream.streamID)
                    }
                }
            }

            override fun onRoomStateChanged(roomID: String, reason: ZegoRoomStateChangedReason, errorCode: Int, extendedData: JSONObject) {
                Log.d(TAG, "Room state changed, reason: $reason, errorCode: $errorCode")
                // If errorCode != 0, something went wrong (network, disconnect, etc.)
                if (errorCode != 0) {
                    Toast.makeText(requireContext(), getString(R.string.poor_network), Toast.LENGTH_LONG).show()
                }
            }

        })

        val chatRoom = ZegoScenario.HIGH_QUALITY_CHATROOM
        Log.d(TAG, "onViewCreated_roomID: "+roomID)
        ZEGOSDKManager.getInstance().loginRoom(roomID, chatRoom, object : ZEGOSDKCallBack {
            override fun onResult(errorCode: Int, message: String?) {
                if (errorCode != 0) {
                    Log.e(TAG, "onRoomLoginResult: error: $errorCode")
                    if(isAdded)
                        requireActivity().finish()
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
                                }
                            })
                    }
                    //screen share
                    requestPermission()
                    initListenerAfterLoginRoom()
                }
            }
        })
    }
    private fun updateGemFromPkChannel(eventData: String) {
        try {
            val data = JSONObject(eventData)

            if (!data.isNull("user_id")) {
                val userId2 = data.optString("user_id")
                val earnedGem2 = data.optInt("earned_gem")

                Log.e("PrakashMani", "Gem Earned8::: $userId2")
                Log.e("PrakashMani", "Gem Earned8::: ${hostId}")

                if (userId2.equals(hostId, ignoreCase = true)) {
                    binding?.header?.tvDiamond?.text = Util.formatNumberToAbbreviation(earnedGem2.toLong())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun showGiftTest() {
        if (giftListItems.isEmpty()) return

        Log.e(TAG, "showGiftTest : giftListItems size ${Gson().toJson(giftListItems)}")

        val gift = giftListItems[0]

        when (gift.type) {
            "html" -> {
                // Match LiveAudioRoomFragment receiver path (file:// + loadUrl). loadDataWithBaseURL
                // breaks some HTML gifts (e.g. Big Gift) on screen-share receiver.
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
                        getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/$fileName"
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
                            requireContext(),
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
                        getStorageDirectory(requireContext()) + "/Chobi/Gift/Audio/$audioFileName"
                    val audioFile = File(audioPath)

                    val videoFileName = giftListItems[0].videoPath.substringAfterLast("/")
                    val videoPath =
                        getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/$videoFileName"
                    val videoFile = File(videoPath)

                    if (audioFile.exists() && videoFile.exists()) {
                        val mediaPlayer = MediaPlayer()
                        try {
                            mediaPlayer?.setDataSource(
                                requireContext(),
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
                            requireContext(),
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
                            requireContext(),
                            0,
                            giftListItems[0].loopCount,
                            "after"
                        ).execute(giftListItems[0].videoPath, videoFileNameDownload)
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
                    val parser = SVGAParser(requireActivity())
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
    private fun closeConfirmDialog(message: String) {
        val builder = AlertDialog.Builder(requireActivity())
        builder.setMessage(message)
        builder.setPositiveButton(getString(R.string.okay)) { dialog, _ ->
            ZEGOSDKManager.getInstance().logoutRoom(null)
            Log.e(TAG, "onPause: "+4 )
            pusherViewModel.unSubscribeStreamScreenShare(GetSet.getUserId(), roomID ?: "")
            pusherViewModel.emitHostLeaveScreenShare(GetSet.getUserId())
            val newIntent = Intent(requireContext(), MainActivity::class.java)
            startActivity(newIntent)
            requireActivity().finish()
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
                ResourcesCompat.getFont(requireActivity(), R.font.font_regular)
            }
        } catch (e: Exception) {
            // ignored
        }

        dialog.findViewById<TextView>(android.R.id.message)?.typeface = typeface
        dialog.findViewById<Button>(android.R.id.button1)?.typeface = typeface
        dialog.findViewById<Button>(android.R.id.button2)?.typeface = typeface
    }



    private fun getStreamViewersInfo(from: String) {
        LiveViewersListBtmsheet.getInstance(
            from,
            roomID ?:"",
            guestRequestedUsers,
            { viewer ->
                //getProfile(viewer.userId, "profile")
                null
            },
            { viewer ->
            },
            {
                openGiftDialog("", hostId?:"", publisherName)
                null
            }
        ).show(parentFragmentManager, "LiveViewersList")
    }

    private fun initListenerAfterLoginRoom() {
        val allUsers = ZEGOLiveAudioRoomManager.getInstance().getAudioRoomSeatList()
        for (seat in allUsers) {
            Log.d("ZegoHost", "Host ID: ${seat.getUser()?.userID}")
        }

        ZEGOSDKManager.getInstance().zimService.addEventHandler(object : IZIMEventHandler() {
            override fun onOutgoingRoomRequestAccepted(requestID: String?, extendedData: String?) {
                val data = RoomRequestExtendedData.parse(extendedData)
                if (data != null && data.roomRequestType == RoomRequestType.REQUEST_TAKE_SEAT) {
                    val seatIndex =
                        ZEGOLiveAudioRoomManager.getInstance().findFirstAvailableSeatIndex()
                    if (seatIndex != -1) {
                        ZEGOLiveAudioRoomManager.getInstance()
                            .takeSeat(seatIndex, object : ZIMRoomAttributesOperatedCallback {
                                override fun onRoomAttributesOperated(
                                    roomID: String?,
                                    errorKeys: ArrayList<String?>?,
                                    errorInfo: ZIMError?
                                ) {
                                }
                            })
                    } else {
                        ToastUtil.show(requireContext(), "Cannot find available seat")
                    }
                }
            }
            override fun onOutgoingRoomRequestRejected(requestID: String?, extendedData: String?) {
                val data = RoomRequestExtendedData.parse(extendedData)
                if (data != null && data.roomRequestType == RoomRequestType.REQUEST_TAKE_SEAT) {
                    ToastUtil.show(requireContext(), "Your seat request was rejected")
                } else {
                    ToastUtil.show(requireContext(), "Your request was rejected")
                }
                Log.d("Zego", "Room request rejected: $requestID with data: $extendedData")
                binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.VISIBLE
            }


            override fun onUserInfoUpdated(zim: ZIM?, info: ZIMUserFullInfo) {
                binding?.seatContainer?.onUserAvatarUpdated(
                    info.baseInfo.userID,
                    info.baseInfo.userAvatarUrl
                )
            }
        })

        ZEGOLiveAudioRoomManager.getInstance().removeSpeakerFromSeat(
            GetSet.getUserId(),
            object : ZIMRoomAttributesOperatedCallback {
                override fun onRoomAttributesOperated(
                    roomID: String,
                    errorKeys: ArrayList<String>?,
                    errorInfo: ZIMError?
                ) {
                    Log.d("SeatEvent", "Removed ${GetSet.getUserId()} from seat, error=${errorInfo?.code}")
                }
            }
        )


        ZEGOLiveAudioRoomManager.getInstance()
            .addLiveAudioRoomListener(object : LiveAudioRoomListener {
                override fun onHostChanged(hostUser: ZEGOSDKUser?) {
                    updateWidgets()
                }

                override fun onLockSeatStatusChanged(lock: Boolean) {
                    updateWidgets()
                    // binding?.liveBottomMenuBar?.btnRoomSeat?.checkRedPoint()
                    binding?.liveBottomMenuBar?.btnTakeSeatButton?.updateUI()
                    //binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.GONE
                }

                override fun onSeatChanged(changedSeats: MutableList<LiveAudioRoomSeat?>?) {
                    updateWidgets()
                }
            })

    }


    override fun onPause() {
        super.onPause()
        if (requireActivity().isFinishing) {
            ZEGOLiveAudioRoomManager.getInstance().leave()
        }
        Log.e(TAG, "onPause: "+5)
        pusherViewModel.unSubscribeStreamScreenShare(GetSet.getUserId(),liveID?:"")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun updateWidgets() {
        val myRoomSeatIndex = ZEGOLiveAudioRoomManager.getInstance().findMyRoomSeatIndex()
        val localUser = ZEGOSDKManager.getInstance().expressService.getCurrentUser()
        val hostUser = ZEGOLiveAudioRoomManager.getInstance().getHostUser()
        if (myRoomSeatIndex >= 0) {
            // speaker widget
            binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.GONE
            // binding?.liveBottomMenuBar?.btnRoomSeat?.visibility = View.GONE
            binding?.liveBottomMenuBar?.liveMenu?.visibility = View.VISIBLE
        } else {
            // audience widget
            if (ZEGOLiveAudioRoomManager.getInstance().isSeatLocked()) {
                binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.VISIBLE
            } else {
                binding?.liveBottomMenuBar?.btnTakeSeatButton?.visibility = View.GONE
            }
            //binding?.liveBottomMenuBar?.btnRoomSeat?.visibility = View.GONE
            binding?.liveBottomMenuBar?.liveMenu?.visibility = View.GONE
        }
    }

    private fun topBottomSheet() {
        val commentSentDialog = layoutInflater.inflate(R.layout.bottom_lay, null)
        commentEditDialog = BottomSheetDialog(requireContext(), R.style.DialogKeyBoardStyle)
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
                pusherViewModel.sendChat("", GetSet.getName(),GetSet.getName(),roomID?:"", GetSet.getUserId(),edtMessageNew?.text.toString(),
                    GetSet.Is_crown_url?:"")
            }
        }

        commentEditDialog?.show()
    }

    private fun addComment(map: HashMap<String?, String?>) {
        commentEditDialog?.let { dialog ->
            if (dialog.isShowing && isAdded) {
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

        com.cashgate.chobi.Zego.liveaudioroom.LiveAudioRoomActivity.Companion.isWelcomeMessageAdded = true
        commentList.add(map)

        if (isCommentsScrolled) {
            showNewItemsCount()
        } else {
            commentsAdapter.notifyItemInserted(commentList.size - 1)
            // Use post to ensure scrolling happens after layout
            binding?.liveMessageView?.post {
                if(commentList !=null &&  commentList.size !=null) {
                    binding?.liveMessageView?.smoothScrollToPosition(commentList.size - 1)
                }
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

    fun initLiveEndDialog() {
        val builder = AlertDialog.Builder(requireContext()) // 👈 no custom theme
        val inflater = LayoutInflater.from(requireContext())
        val layout = inflater.inflate(R.layout.pklayout_liveend, null)
        builder.setView(layout)
        builder.setCancelable(false)

        liveEndDialog = builder.create()

        liveEndDialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        liveEndDialog?.show()

        liveEndDialog?.window?.apply {
            setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
            setGravity(Gravity.CENTER)
        }

        val endBrowse: View = layout.findViewById(R.id.browse)
        val endImgClose: View = layout.findViewById(R.id.img_close)
        val endTxtName: TextView = layout.findViewById(R.id.txt_name)
        val sVGAImageView: SVGAImageView = layout.findViewById(R.id.svgaCommenterend)

        endTxtName.text = publisherName

        playGiftAnimation(crown_url,sVGAImageView)

        endImgClose.setOnClickListener {
            liveEndDialog?.dismiss()
            requireActivity().finish()
        }

        endBrowse.setOnClickListener {
            liveEndDialog?.dismiss()
        }
    }



    private fun showLiveEndDialog() {
        if (isAdded && activity != null) {
            requireActivity().runOnUiThread {
                if (!requireActivity().isFinishing) {
                    binding?.endingLayout?.txtName?.text = publisherName
                    binding?.endingLayoutContainer?.visibility = View.VISIBLE
                    binding?.endingLayout?.browse?.visibility = View.GONE
                    binding?.endingLayout?.imgClose?.setOnClickListener {
                        val newIntent = Intent(requireContext(), MainActivity::class.java)
                        startActivity(newIntent)
                        requireActivity().finish()
                    }
                    binding?.endingLayout?.browse?.setOnClickListener {
                        //liveEndDialog?.dismiss()
                    }
                }
            }
            Log.e(TAG, "onPause: "+6 )
            pusherViewModel.unSubscribeStreamScreenShare(GetSet.getUserId(),roomID?:"")
            ZEGOSDKManager.getInstance().logoutRoom(null)
        }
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
                    Glide.with(requireContext())
                        .load(Util.calculateTier(
                            requireContext(),
                            userLevelStr.toInt(),
                            map["last_gifted_date"],
                            false
                        ))
                        .into( this?.levelIV!!)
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
                    Glide.with(requireContext()).load(avatarUrl).into(iv)
                }
            } else {
                this?.joinedHandContainer?.visibility = View.VISIBLE
                this?.joinedAvatarContainer?.visibility = View.GONE
            }

            this?.itemLay?.visibility = View.VISIBLE

            if (map["verified_user"] == "1") {
                this?.txtJoined?.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0)
            } else {
                this?.txtJoined?.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
            }

            txtName?.setOnClickListener { view ->
                App.preventMultipleClick(view)
                getProfile(map[Constants.TAG_USER_ID] ?: "", true)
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
                val itemView = LayoutInflater.from(context).inflate(R.layout.item_gifts, parent, false)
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

                        if (com.cashgate.chobi.model.GetSet.getGems() >= totalPrice) {
                            holder.tvLottieCount.text = clickCount.toString()
                            handler.removeCallbacks(removeLayoutRunnable!!)
                            startTimer()
                        } else {
                            clickCount--
                            new_count = clickCount
                            touch_count--
                            pusherViewModel.sendGiftPusherScreenShare(giftPosition,touch_count,totalPrice,
                                selectedUserIdForGift?:"",selectedUserNameForGift?:"",hostId?:"",hostId?:"",
                                roomID?:"",icon_type?:"",svga_file?:"",html_video_file?:"",html_audio_file?:"",gift.giftId,
                                "","Audio",
                                GetSet.getName(),
                                GetSet.Is_crown_url?:""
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
                                Toast.makeText(holder.itemView.context,"please recharge in your wallet", Toast.LENGTH_SHORT).show()
                                rechargeDialog?.show()
                            } else {
                                handler = Handler()
                                removeLayoutRunnable = Runnable {
                                    if (new_count == clickCount || clickCount > new_count) {
                                        pusherViewModel.sendGiftPusherScreenShare(giftPosition,touch_count,totalPrice,
                                            selectedUserIdForGift?:"",selectedUserNameForGift?:"",hostId?:"",hostId?:"",
                                            roomID?:"",icon_type?:"",svga_file?:"",html_video_file?:"",html_audio_file?:"",gift.giftId,
                                            "","Audio",
                                            GetSet.getName(),
                                            GetSet.Is_crown_url?:""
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
        inner class MyViewHolder(view: View, bind: ItemGiftsBinding) : RecyclerView.ViewHolder(view) {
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


    @SuppressLint("InflateParams")
    fun openGiftDialog(from: String, gftId: String, publisherName: String?) {
        touch_count = 0
        gift_price = 0
        clickCount = 1
        new_count = 0
        finalGiftPosition = -1
        total_price = 0
        selectedUserNameForGift = publisherName?:""

        selectedUserIdForGift = gftId

        val bottomSheet = layoutInflater.inflate(R.layout.mls_layout_send_gift, null)
        bottomDialogForGift = BottomSheetDialog(requireContext(), R.style.BottomHashTagDialogNew).apply {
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

        val colorList = CommonFun.getColorList(requireContext())

        val selectedId = GetSet.getTextcolor()
            ?.takeIf { it.isNotBlank() }
            ?.toIntOrNull() ?: 0

        val defaultPosition = colorList.indexOfFirst { it.id == selectedId }.takeIf { it >= 0 } ?: 0

        val colorAdapter = ColorsAdapter(requireContext(), colorList,
            object : ColorsAdapter.OnColorSelectedListener {
                override fun onColorSelected(colorHex: String, colorId: Int) {
                    Log.d("ColorSelected", "Color HEX: $colorHex, colorid: $colorId")
                    callSetColorApi(colorHex, colorId)
                }
            }
        )

        recyclerViewColor.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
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

        if (isAdded) {
            bottomDialogForGift?.takeIf { !it.isShowing }?.show()
        }


        loadItems(from, gftId,recycler_gifts)

        // getFreeGems(currentPage)

        // Wallet Click
        walletlay.setOnClickListener {
            App.preventMultipleClick(walletlay)
            bottomDialogForGift?.dismiss()
            val giftIntent = Intent(requireContext(), WalletActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            startActivity(giftIntent)
        }

//        // Recharge Click
        rechargeLay.setOnClickListener {
            if (!GetSet.isIsProfileVerified() && GetSet.getCoinPurchaseCount() > 3) {
                //getProfile(GetSet.getUserId(), "recharge")
            } else {
                val rechargeDialog = RechargeDialog(requireActivity(), gemsList)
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

        loadGifts(start, end, from, gftId,recycler_gifts)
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

        val giftAdapter = GiftAdapter(requireContext(), tempGiftList)

        recycler_gifts.setHasFixedSize(true)
        recycler_gifts.layoutManager = GridLayoutManager(
            requireContext(),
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
                        finalGiftPosition =
                            giftPosition
                    }
                    break
                }
            }
        } else {
            row_index = -1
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
                        Log.e(TAG, "showGiftTest check fairy if: giftListItems size ${giftListItems.size}")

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


    fun getProfile(userid: String, bool: Boolean) {
        if(NetworkReceiver.isConnected()){
            if (isAdded) {
                TransparentProgressDialog.showProgressDialog(requireActivity())
            }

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
                    if(response.isSuccessful) {

                        if (bool) {
                            val dialogHelper = ProfileDialogHelper(
                                this@LiveScreenShareRoomFragment,
                                { mentionText ->
                                    topBottomSheet()
                                    edtMessageNew?.setText(mentionText)
                                    edtMessageNew?.setSelection(mentionText.length)
                                },
                                { profile ->
                                    Log.e(TAG, "onResponse: " + response.body()?.name)
                                    openGiftDialog("", profile, response.body()?.name)
                                }, { block, int ->
                                    pusherViewModel.sendBlockComment(
                                        block, int, response.body()?.userId ?: "", roomID ?: "",
                                        GetSet.getUserId(), roomID ?: ""
                                    )

                                }
                            )
                            dialogHelper.showProfileDialog(response.body()!!, "profile")
                        }
                        TransparentProgressDialog.hideProgress()
                    }
                }

                override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                    Log.e(TAG, "getProfile onFailure: ",t )
                    TransparentProgressDialog.hideProgress()
                }
            })
        }
    }


    private fun playGiftAnimation(
        isCrownUrl: String?,
        svgaImageView: SVGAImageView?
    ) {
        svgaImageView?.visibility = View.VISIBLE

        val parser = SVGAParser(requireActivity())

        try {
            parser.decodeFromURL(
                URL(isCrownUrl),
                object : SVGAParser.ParseCompletion {

                    override fun onComplete(videoItem: SVGAVideoEntity) {
                        val drawable = SVGADrawable(videoItem)
                        svgaImageView?.setImageDrawable(drawable)
                        svgaImageView?.stepToFrame(0, true)
                    }

                    override fun onError() {
                        Log.e(TAG, "playGiftAnimation SVGA onError: ")
                    }
                },
                null // ✅ required PlayCallback
            )
        } catch (e: MalformedURLException) {
            e.printStackTrace()
            svgaImageView?.visibility = View.INVISIBLE
        }
    }
    @SuppressLint("SetJavaScriptEnabled")
    private fun LoadMp4Gifts(position: Int, giftList: GiftList) {
        // Initialize MediaPlayer & SurfaceView (only once)
        if (!::giftMediaPlayer.isInitialized) {
            giftMediaPlayer = ZEGOSDKManager.getInstance().expressService.mediaPlayer
            giftSurfaceView = SurfaceView(requireContext()).apply {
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
            val path = getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/$fileName"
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
    override fun onNetworkAvailable() {
        if (first) {
            // Only stop stream if disconnection lasted >= 30s
            first = false
            Log.e(TAG, "Reconnected after 30s → stopping stream")
            apiCallViewModel.stopStream("", liveID ?: "")
            pusherViewModel.livestopstream(GetSet.getUserId(), liveID ?: "")
            Log.e(TAG, "onPause: "+7 )
            pusherViewModel.unSubscribeStreamGuest(liveID ?: "")
        } else {
            Log.e(TAG, "Reconnected before 30s → no cleanup")
        }
        // Always cancel pending timer
        networkJob?.cancel()
    }

    override fun onNetworkLost() {
        networkJob?.cancel()
        networkJob = lifecycleScope.launch {
            delay(30_000) // wait 30 sec
            // If still disconnected after 30s, mark for cleanup
            first = true
            Log.e(TAG, "No network for 30s → first=true (ready to stop stream on reconnect)")
        }
    }



    private fun entranceEffect(giftList: GiftList) {
        stopGiftPlayer()
        if (!::giftMediaPlayer.isInitialized) {
            try {
                giftMediaPlayer = ZEGOSDKManager.getInstance().expressService.mediaPlayer
                giftSurfaceView = SurfaceView(requireContext()).apply {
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
                getStorageDirectory(requireContext()) + "/Chobi/Gift/Animated/" + fileName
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
                    giftSurfaceView = SurfaceView(requireContext()).apply {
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
                    requireActivity().runOnUiThread {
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

    companion object {
        fun newInstance(bundle: Bundle): LiveScreenShareRoomFragment {
            return LiveScreenShareRoomFragment().apply {
                arguments = bundle
            }
        }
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

        var selectedUserNameForGift = ""

        private val gemsList: MutableList<GemsStoreResponse.GemsList> = mutableListOf()

        lateinit var tv_lottie_count: TextView
        lateinit var tv_gift_name: TextView
        lateinit var tv_send_gift: TextView
        lateinit var tv_gift_count: TextView
        lateinit var txtsendall: TextView


        var icon_type: String? = null
        var svga_file: String? = null
        var likes_count: String = "0"
        var html_video_file: String? = null
        var html_audio_file: String? = null

        private var animation_duration: Double = 5.0

        private var row_index = -1

        private var handler = Handler(Looper.getMainLooper())

        private var removeLayoutRunnable: Runnable? = null

        private var bottomDialogAccept: BottomSheetDialog? = null
        private var bottomDialogForGift: BottomSheetDialog? = null

        private var level_limit = 0

        private lateinit var pusherViewModel: PusherViewModel

        private var liveID: String? = ""

        private var isHost: Boolean = false
        private var roomID: String? = null
        private var publisherName: String? = null
        private var streamType: String? = null
        private var streamTitle: String? = null
        private var inviteLink: String? = null
        private var token: String? = null
        private var hostId: String? = null
        private var hostName: String? = null
        private var hostImage: String? = null
        private var followStatus: String? = null
        private var hostLevel: String? = null
        private var lastGiftedDate: String? = null
        private var profileVerified: String? = null
        private var mainStreamName: String? = null
        private var from: String? = null
        private var crown_url: String? = null
        private var fragmentIndex: Int = -1

        private var selectedUserIdForGift: String?=null
        private var    rechargeDialog: RechargeDialog?=null
    }

    private fun findAvailableSeatIndex(): Int? {
        val seatList = ZEGOLiveAudioRoomManager.getInstance().audioRoomSeatList
        Log.e(TAG, "findAvailableSeatIndex: "+ Gson().toJson(seatList))
        for (i in 1 until seatList.size) {
            if (seatList[i].user == null) {
                return i
            }
        }
        return null
    }

    fun galaxyGiftAnimation(galaxyArray2: JSONArray) {
        var galaxyArray: JSONArray = galaxyArray2
        requireActivity().runOnUiThread {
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

                            Glide.with(requireContext())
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

                            Glide.with(requireContext())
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
                            if (galaxyArray.length() > 0) {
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

    //Screen share code

    private fun requestPermission() {
        val permissions = arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.RECORD_AUDIO
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(requireContext(), permissions[0]) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(requireContext(), permissions[1]) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(permissions, 101)
            }
        }
    }

    // ✅ Get credentials
    /*private fun getAppIDAndUserIDAndAppSign() {
        appID = KeyCenter.getInstance().appID
        userID = UserIDHelper.getInstance().userID
        appSign = KeyCenter.getInstance().appSign
    }*/

    /**
     * Plays the incoming screen-share stream on the textureView.
     * Uses the existing ZEGOSDKManager engine — no secondary engine needed.
     * Waits for the TextureView surface to be ready before calling startPlayingStream.
     */
    private fun playStreamOnTextureView(streamId: String) {
        val tv = binding?.textureView ?: run {
            Log.e(TAG, "textureView is null, cannot play stream $streamId")
            return
        }

        // expressService wrapper signature: startPlayingStream(TextureView, streamID, ZegoViewMode)
        ZEGOSDKManager.getInstance().expressService.startPlayingStream(tv, streamId, ZegoViewMode.ASPECT_FILL)
        Log.d(TAG, "Playing stream: $streamId on textureView")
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
                        if (isAdded) {
                            Toast.makeText(
                                requireContext(),
                                response.body()?.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        bottomDialogForGift?.takeIf { it.isShowing }?.dismiss()

                    } else {
                        if (isAdded) {
                            Toast.makeText(
                                requireContext(),
                                response.body()?.message,
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onFailure(call: Call<CommonResponse>, t: Throwable) {
                    Log.e(TAG, "setColorCode onFailure: ", t)
                }
            })
    }

    private fun subscribeStream(from: String, reason: String) {
        pusherViewModel.subscribeStreamScreenshare(roomID ?: "", publisherName ?: "")
    }
}
