package com.cashgate.chobi.Zego.liveaudioroom

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.LabeledCountTextView
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.PusherViewModel
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.Constants
import com.cashgate.chobi.addon.livestream.external.utils.GetSet
import com.cashgate.chobi.chobi.ChatActivity
import com.cashgate.chobi.chobi.profile.OthersProfileActivity
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.FollowRequest
import com.cashgate.chobi.model.FollowResponse
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.DevicePref
import com.cashgate.chobi.utils.api.ApiClient.getClient
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.MalformedURLException
import java.net.URL


class ProfileDialogHelper {
    private val fragment: Fragment?
    private val context: Context
    private var userProfileDialog: BottomSheetDialog? = null
    private val kickvalue: String? = null

    private lateinit var pusherViewModel: PusherViewModel

    private var apiInterface: ApiInterface? = null

    // UI Elements
    private var userImg: ImageView? = null
    private var levelIV: ImageView? = null
    private var profile_crown: ImageView? = null
    private var moreImage: ImageView? = null
    private var followBtn: MaterialButton? = null
    private var switchLiveBtn: MaterialButton? = null
    private var GiftBtnnew: MaterialButton? = null
    private var userName: TextView? = null
    private var userId: TextView? = null
    private var bioLay: TextView? = null
    private var textlevel: TextView? = null
    private var bioLink: TextView? = null
    private var followersCount: LabeledCountTextView? = null
    private var followingCount: LabeledCountTextView? = null
    private var likesCount: LabeledCountTextView? = null
    private var postsCount: LabeledCountTextView? = null
    private var giftLay: RelativeLayout? = null
    private var MessageBtn: MaterialButton? = null
    private var mentionBtn: ImageButton? = null
    private var levelLay: CoordinatorLayout? = null
    private var sVGAImageView: SVGAImageView? = null

    private val mentionClickListener: OnMentionClickListener? // ✅ NEW
    private val blockUserClickListener: OnBlockUserClickListener? // ✅ NEW

    private val giftClickListener: OnGiftClickListener

    // Existing constructor for Fragment
    constructor(
        fragment: Fragment,
        mentionClickListener: OnMentionClickListener?,
        giftClickListener: OnGiftClickListener,
        blockUserClickListener: OnBlockUserClickListener?
    ) {
        this.fragment = fragment
        this.context = fragment.requireContext()
        this.mentionClickListener = mentionClickListener
        this.giftClickListener = giftClickListener
        this.blockUserClickListener = blockUserClickListener
    }

    // Existing constructor for Activity
    constructor(
        activity: Activity,
        mentionClickListener: OnMentionClickListener?,
        giftClickListener: OnGiftClickListener,
        blockUserClickListener: OnBlockUserClickListener?
    ) {
        this.fragment = null
        this.context = activity
        this.mentionClickListener = mentionClickListener
        this.giftClickListener = giftClickListener
        pusherViewModel = ViewModelProvider(activity as ViewModelStoreOwner)[PusherViewModel::class.java]
        this.blockUserClickListener = blockUserClickListener
    }


    fun showProfileDialog(profile: ProfileResponse, from: String?) {
        Log.d("ProfileDialogHelper", "initProfileDialog.." + profile + "--" + from)
        initProfileDialog(profile, from)
    }

    private fun initProfileDialog(profile: ProfileResponse, from: String?) {
        Log.d("ProfileDialogHelper", "initProfileDialog.." + profile + "--" + from)

        val sheetView = LayoutInflater.from(context).inflate(R.layout.bottomsheet_live_profile, null)
        apiInterface = getClient(context).create<ApiInterface>(ApiInterface::class.java)

        if (profile.getLevel() >= 40) {
            userProfileDialog = BottomSheetDialog(context, R.style.LiveProfileBottomDialog)
        } else {
            userProfileDialog = BottomSheetDialog(context, R.style.SimpleBottomDialog1)
        }

        userProfileDialog!!.setContentView(sheetView)

        val mBehavior =
            BottomSheetBehavior.from<View?>((sheetView.getParent() as android.view.View?)!!)
        val maxHeight =
            (DevicePref.getInstance(context).getInt(DevicePref.SCREEN_HEIGHT, 0) * 80) / 100
        mBehavior.setPeekHeight(maxHeight)
        sheetView.requestLayout()

        setupUIReferences()

        if ((profile.is_crown_url == null || profile.is_crown_url.isEmpty()) || !profile.text_color.isNullOrEmpty()) {
            applyLevelGradient(profile)
        }

        if (profile.getUserId() == GetSet.getUserId()) {
            followBtn!!.setVisibility(View.GONE)
            mentionBtn!!.setVisibility(View.GONE)
            MessageBtn!!.setVisibility(View.GONE)
        } else {
            mentionBtn!!.setVisibility(View.VISIBLE)
            followBtn!!.setVisibility(View.VISIBLE)
            MessageBtn!!.setVisibility(View.VISIBLE)
        }

        // Set profile data
        userName!!.setText(profile.getName())
        userId!!.setText(profile.getUserName())
        textlevel!!.setText("Lv." + profile.getLevel())
        followersCount!!.setNumber(profile.getFollowers().toString())
        followingCount!!.setNumber(profile.getFollowings().toString())
        likesCount!!.setNumber(profile.getLikes().toString())
        postsCount!!.setNumber(profile.getVideosCount().toString())

        if ("1" == profile.getVerified_user()) {
            userName!!.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_verified, 0)
        } else {
            userName!!.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
        }

        bioLay!!.setText(profile.getBio() + " ")
        if (profile.getBioLink() == null || profile.getBioLink().isEmpty()) {
            bioLink!!.setVisibility(View.GONE)
        } else {
            bioLink!!.setVisibility(View.VISIBLE)
            bioLink!!.setText(profile.getBioLink())
        }

        Glide.with(context)
            .load(profile.getUserImage())
            .error(R.mipmap.ic_launcher)
            .into(userImg!!)

        playGiftAnimation(profile.is_crown_url, sVGAImageView, context)

        handleButtons(profile, from)

        if (!userProfileDialog!!.isShowing()) {
            try {
                userProfileDialog!!.show()
            } catch (e: WindowManager.BadTokenException) {
                Log.d("ProfileDialogHelper", "initProfileDialog_catchError: " + e.message)
            }
        }

        val optionsDialog = BottomSheetDialog(context, R.style.SimpleBottomDialog1)
        val optionsView = LayoutInflater.from(context).inflate(R.layout.bottomsheet_options, null)
        optionsDialog.setContentView(optionsView)

        // Get option buttons
        val turnOffComments = optionsView.findViewById<TextView>(R.id.turnOffCommentsBtn)
        val blockBtn = optionsView.findViewById<TextView>(R.id.blockBtn)
        val cancelBtn = optionsView.findViewById<TextView>(R.id.optionsCancelBtn)
        val kickOutBtn = optionsView.findViewById<TextView>(R.id.kickOutBtn)
        val moderatorBtn = optionsView.findViewById<TextView>(R.id.moderatorBtn)

        moderatorBtn.visibility = View.GONE
        turnOffComments.visibility = View.GONE
        kickOutBtn.visibility = View.GONE

        if (profile.streamBlock.equals("true")) {
            blockBtn.setText(context.getString(R.string.unblock))
        } else {
            blockBtn.setText(context.getString(R.string.block))
        }

        blockBtn.setOnClickListener {
            optionsDialog.dismiss()

            var title = ""
            var message = ""

            if (profile.streamBlock == "true") {
                title = context.getString(R.string.user_unblc)
                message = context.getString(R.string.are_you_sure_wantto_unblock)
            } else {
                title = context.getString(R.string.user_blc)
                message = context.getString(R.string.are_you_sure_wantto_block)
            }

            AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(context.getString(R.string.cancel), null)
                .setPositiveButton(context.getString(R.string.yes)) { dlg, _ ->
                    dismissProfileDialog()
                    // ✅ Perform block/unblock
                    if (profile.streamBlock == "true") {
                        blockUserClickListener?.onBlockUserClickListener("block", "1")
//                        pusherViewModel.sendBlockComment("block", "1",profile.getUserId(),"",
//                            GetSet.getUserId(),"")
                        blockBtn.text = context.getString(R.string.unblock)
                    } else {
                        blockUserClickListener?.onBlockUserClickListener("block", "0")
//                        pusherViewModel.sendBlockComment("block", "0",profile.getUserId(),"",
//                            GetSet.getUserId(),"")
                        blockBtn.text = context.getString(R.string.block)
                    }
                }
                .show()
        }


        // Example: set click listener
        cancelBtn.setOnClickListener {
            optionsDialog.dismiss()
        }

        if(fragment == null){
            moreImage?.visibility = View.GONE
        }else{
            moreImage?.visibility = View.GONE
        }

        moreImage?.setOnClickListener {
            optionsDialog.show()
        }
    }

    private fun setupUIReferences() {
        userImg = userProfileDialog!!.findViewById<ImageView?>(R.id.userImg)
        profile_crown = userProfileDialog!!.findViewById<ImageView?>(R.id.profile_crown)
        textlevel = userProfileDialog!!.findViewById<TextView?>(R.id.textlevel)
        levelIV = userProfileDialog!!.findViewById<ImageView?>(R.id.levelIV)
        levelLay = userProfileDialog!!.findViewById<CoordinatorLayout?>(R.id.levelLay)

        userName = userProfileDialog!!.findViewById<TextView?>(R.id.userName)
        userId = userProfileDialog!!.findViewById<TextView?>(R.id.userId)
        bioLay = userProfileDialog!!.findViewById<TextView?>(R.id.bioLay)
        bioLink = userProfileDialog!!.findViewById<TextView?>(R.id.bioLink)

        followersCount =
            userProfileDialog!!.findViewById<LabeledCountTextView?>(R.id.followersCount)
        followingCount =
            userProfileDialog!!.findViewById<LabeledCountTextView?>(R.id.followingCount)
        likesCount = userProfileDialog!!.findViewById<LabeledCountTextView?>(R.id.likes)
        postsCount = userProfileDialog!!.findViewById<LabeledCountTextView?>(R.id.postsCount)
        followBtn = userProfileDialog!!.findViewById<MaterialButton?>(R.id.followBtn)
        switchLiveBtn = userProfileDialog!!.findViewById<MaterialButton?>(R.id.switchLiveBtn)
        GiftBtnnew = userProfileDialog!!.findViewById<MaterialButton?>(R.id.GiftBtnnew)
        giftLay = userProfileDialog!!.findViewById<RelativeLayout?>(R.id.giftLay)
        MessageBtn = userProfileDialog!!.findViewById<MaterialButton?>(R.id.MessageBtn)
        moreImage = userProfileDialog!!.findViewById<ImageView?>(R.id.moreImage)
        mentionBtn = userProfileDialog!!.findViewById<ImageButton?>(R.id.mentionBtn)
        sVGAImageView = userProfileDialog!!.findViewById<SVGAImageView?>(R.id.svgaCommenter)
    }

    private fun applyLevelGradient(profile: ProfileResponse) {
        val colors = if (!profile.text_color.isNullOrEmpty()) {
            CommonFun.getTextColorGradient(profile.text_color)
        } else if (profile.level >= 40) {
            intArrayOf(android.graphics.Color.parseColor("#D29F2C"), android.graphics.Color.parseColor("#EBD355"))
        } else {
            intArrayOf(android.graphics.Color.WHITE, android.graphics.Color.WHITE)
        }

        if (profile.level >= 40 || !profile.text_color.isNullOrEmpty()) {
            profile_crown!!.setVisibility(View.VISIBLE)

            val paint = followersCount!!.getPaint()
            val width = paint.measureText(followersCount!!.getText().toString())

            val textShader: Shader = LinearGradient(
                0f, 0f, width, followersCount!!.getTextSize(),
                colors, null, Shader.TileMode.REPEAT
            )

            followersCount!!.setShader(textShader)
            followingCount!!.setShader(textShader)
            userName!!.getPaint().setShader(textShader)
            textlevel!!.getPaint().setShader(textShader)
            likesCount!!.setShader(textShader)
            userId!!.getPaint().setShader(textShader)
            bioLay!!.getPaint().setShader(textShader)
            bioLink!!.getPaint().setShader(textShader)
            postsCount!!.setShader(textShader)

            if (profile.getLevel() >= 60) {
                Glide.with(context).load(R.drawable.level_60).error(R.mipmap.ic_launcher).into(
                    profile_crown!!
                )
            } else {
                Glide.with(context).load(R.drawable.level_40).error(R.mipmap.ic_launcher).into(
                    profile_crown!!
                )
            }
        }
    }

    private fun handleButtons(profile: ProfileResponse, from: String?) {
        // Follow button
        followBtn!!.setText(if ("false" == profile.getFollow()) "Follow" else "Unfollow")
        followBtn!!.setOnClickListener(View.OnClickListener { v: View? ->
            if ("true" == profile.getBlockedByMe()) {
                Toast.makeText(context, "Unblock user first", Toast.LENGTH_SHORT).show()
            } else {
                // Call follow/unfollow logic here
                followUnFollowUser(profile.getUserId(), profile, userProfileDialog!!, from)
            }
        })

        // Mention button
        mentionBtn!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (profile.getUserId() != com.cashgate.chobi.model.GetSet.getUserId()) {
                if (userProfileDialog != null && userProfileDialog!!.isShowing()) {
                    val mentionTxt =
                        String.format(context.getString(R.string.mention), profile.getName())
                    if (mentionClickListener != null) {
                        mentionClickListener.onMentionClicked(mentionTxt) // ✅ Call back
                    }
                    userProfileDialog!!.dismiss()
                }
            }
        })

        // Message button
        MessageBtn!!.setOnClickListener(View.OnClickListener { v: View? ->
            val chatIntent = Intent(context, ChatActivity::class.java)
            chatIntent.putExtra(Constants.TAG_PARTNER_ID, profile.getUserId())
            chatIntent.putExtra(Constants.TAG_PARTNER_NAME, profile.getName())
            chatIntent.putExtra(Constants.TAG_PARTNER_IMAGE, profile.getUserImage())
            context.startActivity(chatIntent)
        })

        // Gift button
        GiftBtnnew!!.setOnClickListener(View.OnClickListener { v: View? -> openGift(profile) })
        giftLay!!.setOnClickListener(View.OnClickListener { v: View? -> openGift(profile) })

        // User image click
        userImg!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (ZEGOLiveStreamingManager.getInstance()
                    .isAudience(com.cashgate.chobi.model.GetSet.getUserId())
            ) {
                val profile1 = Intent(context, OthersProfileActivity::class.java)
                profile1.putExtra(Constants.TAG_USER_ID, profile.getUserId())
                profile1.putExtra(Constants.TAG_USER_IMAGE, profile.getUserImage())
                context.startActivity(profile1)
            }
        })

        // Switch live
        switchLiveBtn!!.setOnClickListener(View.OnClickListener { v: View? -> })
    }

    private fun openGift(profile: ProfileResponse) {
        Handler(Looper.getMainLooper()).postDelayed(Runnable {
            // Handle gift logic here
            if (userProfileDialog != null && userProfileDialog!!.isShowing()) {
                giftClickListener.onGiftClicked(profile.getUserId())
                userProfileDialog!!.dismiss()
            }
        }, 500)
    }

    fun dismissProfileDialog() {
        if (userProfileDialog != null && userProfileDialog!!.isShowing()) {
            userProfileDialog!!.dismiss()
        }
    }

    private fun followUnFollowUser(
        partnerId: String?,
        profileResponse: ProfileResponse,
        bottomDialog: BottomSheetDialog,
        from: String?
    ) {
        if (NetworkReceiver.isConnected()) {
            val followRequest = FollowRequest()
            followRequest.setUserId(partnerId)
            followRequest.setFollowerId(GetSet.getUserId())
            if (profileResponse.getFollow() == Constants.TAG_TRUE) {
                followRequest.setType(Constants.TAG_UNFOLLOW_USER)
            } else {
                followRequest.setType(Constants.TAG_FOLLOW_USER)
            }
            val call = apiInterface!!.followUser(followRequest)
            call.enqueue(object : Callback<FollowResponse?> {
                override fun onResponse(
                    call: Call<FollowResponse?>,
                    response: Response<FollowResponse?>
                ) {
                    try {
                        val followResponse = response.body()
                        Log.e(
                            "ProfileDialogHelper",
                            "FollowUnFollowResponse" + Gson().toJson(profileResponse)
                        )
                        if (followResponse!!.getStatus() == Constants.TAG_TRUE) {
                            if (bottomDialog.isShowing()) {
                                bottomDialog.dismiss()
                            }
                        }
                    } catch (e: NullPointerException) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<FollowResponse?>, t: Throwable) {
                    call.cancel()
                    if (bottomDialog.isShowing()) {
                        bottomDialog.dismiss()
                    }
                }
            })
        }
    }
    // Lambda-friendly functional interfaces
    fun interface OnMentionClickListener {
        fun onMentionClicked(mentionText: String)
    }

    fun interface OnGiftClickListener {
        fun onGiftClicked(userId: String)
    }

    fun interface OnBlockUserClickListener {
        fun onBlockUserClickListener(block: String,int: String)
    }

    private fun playGiftAnimation(
        isCrownUrl: String,
        svgaImageView: SVGAImageView?,
        context: Context
    ) {
        svgaImageView?.visibility = View.VISIBLE

        val parser = SVGAParser(context)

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

}


