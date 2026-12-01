package com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.components.LetterIconView
import com.cashgate.chobi.Zego.pkbattle.components.audioroom.ZEGOLiveAudioRoomSeatView
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.basic.ZEGOSDKUser
import com.cashgate.chobi.Zego.pkbattle.internal.utils.Utils
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileRequest
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.api.ApiClient.getClient
import com.cashgate.chobi.utils.api.ApiInterface
import com.google.gson.Gson
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAParser.ParseCompletion
import com.opensource.svgaplayer.SVGAVideoEntity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.MalformedURLException
import java.net.URL
import java.util.Locale

/**
 * SpecialSeatView → A bigger version of ZEGOLiveAudioRoomSeatView
 * with Lottie animation (lootle) overlay in the center of the avatar.
 */
class SpecialSeatView : ZEGOLiveAudioRoomSeatView {
    private var seatIconBackground: ImageView? = null
    private var userCustomAvatarView: ImageView? = null
    private var letterIconView: LetterIconView? = null
    private var hostTagView: TextView? = null
    private var userNameView: TextView? = null
    private var lootleView: LottieAnimationView? = null // ⭐ new lootle animation
    private var apiInterface: ApiInterface? = null

    constructor(context: Context) : super(context) {
        initView()
        apiInterface = getClient(context).create<ApiInterface?>(ApiInterface::class.java)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        initView()
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr
    ) {
        initView()
    }

    protected fun initView() {
        // Clear default from parent
        removeAllViews()
        val displayMetrics = getContext().getResources().getDisplayMetrics()

        setOrientation(VERTICAL)
        clipChildren = false
        clipToPadding = false
        val dm = getContext().resources.displayMetrics
        
        // Make the seat container large enough for the frame (e.g. 160dp)
        // and keep the avatar in the center at 100dp.
        val seatSize = Utils.dp2px(160f, dm)
        val avatarSize = Utils.dp2px(100f, dm)

        // container
        val contentLayout = FrameLayout(context)
        contentLayout.clipChildren = false
        contentLayout.clipToPadding = false
        val contentLayoutParams = LayoutParams(seatSize, seatSize)
        contentLayoutParams.gravity = Gravity.CENTER_HORIZONTAL
        addView(contentLayout, contentLayoutParams)

        // seat background
        val avatarParams = FrameLayout.LayoutParams(avatarSize, avatarSize)
        seatIconBackground = ImageView(getContext())
        seatIconBackground?.setBackgroundResource(R.drawable.audioroom_icon_lock_seat)
        avatarParams.gravity = Gravity.CENTER
        contentLayout.addView(seatIconBackground, avatarParams)

        // letter icon
        letterIconView = LetterIconView(getContext())
        letterIconView?.setCircleBackgroundRadius(avatarParams.width / 2)
        contentLayout.addView(letterIconView, avatarParams)

        // avatar image
        userCustomAvatarView = ImageView(getContext())
        userCustomAvatarView?.setLayoutParams(avatarParams)
        contentLayout.addView(userCustomAvatarView)

        // --- LOOTLE ANIMATION (center overlay) ---
        lootleView = LottieAnimationView(getContext())
        lootleView?.setAnimation("mic-eidted.json") // put file in assets/
        lootleView?.setRepeatCount(LottieDrawable.INFINITE)
        lootleView?.setVisibility(GONE) // hidden by default
        val lootleParams = FrameLayout.LayoutParams(
            Utils.dp2px(50f, displayMetrics),
            Utils.dp2px(50f, displayMetrics)
        )
        lootleParams.gravity = Gravity.CENTER
        contentLayout.addView(lootleView, lootleParams)

        // --- SVGA AVATAR (centered frame overlay) ---
        svgaAvatar = SVGAImageView(context)
        svgaAvatar?.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        svgaAvatar?.isClickable = false
        svgaAvatar?.isFocusable = false
        svgaAvatar?.visibility = GONE
        val svgaSize = seatSize // Full container size
        val svgaParams = FrameLayout.LayoutParams(svgaSize, svgaSize)
        svgaParams.gravity = Gravity.CENTER

        // --- HOST TAG VIEW (TextView instead of ImageView) ---
        hostTagView = TextView(getContext())
        hostTagView?.setText("★ Host")
        hostTagView?.setTextColor(Color.WHITE)
        hostTagView?.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
        hostTagView?.setTypeface(null, Typeface.BOLD)
        hostTagView?.setGravity(Gravity.CENTER)

        // Set org rounded background
        hostTagView?.setBackgroundResource(R.drawable.bg_host_tag)

        // Initially hidden
        hostTagView?.setVisibility(GONE)

        // --- FIXED WIDTH & HEIGHT ---
        val hostTagWidth = Utils.dp2px(75f, displayMetrics)
        val hostTagHeight = Utils.dp2px(30f, displayMetrics)

        hostTagView?.setPadding(
            Utils.dp2px(1f, displayMetrics),
            0,
            Utils.dp2px(3f, displayMetrics),
            0
        )

        val hostTagParams = FrameLayout.LayoutParams(
            hostTagWidth,
            hostTagHeight
        )
        hostTagParams.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        hostTagParams.bottomMargin = Utils.dp2px(4f, displayMetrics)

        // Add to container
        contentLayout.addView(hostTagView, hostTagParams)

        // Add SVGA on top of everything (frame effect)
        contentLayout.addView(svgaAvatar, svgaParams)


        // username
        userNameView = TextView(getContext())
        userNameView?.setEllipsize(TextUtils.TruncateAt.END)
        userNameView?.setGravity(Gravity.CENTER)
        userNameView?.setSingleLine()
        userNameView?.setTextColor(Color.WHITE)
        userNameView?.setTypeface(null, Typeface.BOLD)
        userNameView?.setPadding(Utils.dp2px(4f, dm), 0, Utils.dp2px(4f, dm), 0)
        userNameView?.setTextSize(TypedValue.COMPLEX_UNIT_SP, USERNAME_TEXT_SP.toFloat())
        val userNameParams = LayoutParams(seatSize, Utils.dp2px(USERNAME_HEIGHT_DP.toFloat(), dm))
        addView(userNameView, userNameParams)
        //showLootle();
    }

    // User updates
    override fun onUserUpdate(audioRoomUser: ZEGOSDKUser?) {
        if (audioRoomUser != null) {
            addUserToSeat(audioRoomUser)
        } else {
            removeUserFromSeat()
        }
    }

    private fun removeUserFromSeat() {
        letterIconView?.setLetter("")
        userNameView?.setText("")
        userCustomAvatarView?.setImageDrawable(null)
        svgaAvatar?.visibility = GONE
        hideLootle()
    }

    private fun addUserToSeat(audioRoomUser: ZEGOSDKUser) {
        letterIconView?.setLetter(audioRoomUser.userName.uppercase(Locale.getDefault()))
        userNameView?.setText(audioRoomUser.userName)
        val userAvatarUrl = ZEGOLiveAudioRoomManager.getInstance().getUserAvatar(audioRoomUser.userID)
        onUserAvatarUpdated(userAvatarUrl, audioRoomUser.userID)
        getProfile(audioRoomUser.userID)
    }

    override fun onLockChanged(lock: Boolean) {
        if (lock) {
            seatIconBackground?.setBackgroundResource(R.drawable.audioroom_icon_lock_seat)
        } else {
            seatIconBackground?.setBackgroundResource(R.drawable.audioroom_icon_seat)
        }
    }

    override fun onUserAvatarUpdated(url: String?, userID: String?) {
        if (TextUtils.isEmpty(url)) {
            userCustomAvatarView?.setImageDrawable(null)
            //getProfile(userID)
        } else {
//            val requestOptions = RequestOptions().circleCrop()
//            Glide.with(getContext()).load(GetSet.getHostImage()).apply(requestOptions).into(userCustomAvatarView!!)

        }

   //     getProfile(userID)

        val requestOptions = RequestOptions().circleCrop()
        val iv = userCustomAvatarView ?: return
        if (!iv.isAttachedToWindow) return
        try {
            Glide.with(iv).load(GetSet.getHostImage()).apply(requestOptions).into(iv)
        } catch (_: IllegalArgumentException) {
            context?.applicationContext?.let { appCtx ->
                Glide.with(appCtx).load(GetSet.getHostImage()).apply(requestOptions).into(iv)
            }
        }
    }

    private fun getProfile(userId: String?) {
        if (userId != null && apiInterface != null) {
            val request = ProfileRequest()
            request.setUserId(GetSet.getUserId())
            request.setProfileId(userId)

            Log.d("getProfile", "getProfile: " + Gson().toJson(request))
            val call = apiInterface?.getProfile(request)
            call?.enqueue(object : Callback<ProfileResponse?> {
                override fun onResponse(
                    call: Call<ProfileResponse?>,
                    response: Response<ProfileResponse?>
                ) {
                    try {
                        if (response.isSuccessful() && response.body()?.getStatus() != null && response.body()?.getStatus() == Constants.TAG_TRUE) {
                            val profile: ProfileResponse = response.body()!!
                           playGiftAnimation2(context, svgaAvatar,profile.is_crown_url)
                        }
                    } catch (e: NullPointerException) {
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ProfileResponse?>, t: Throwable) {
                    call.cancel()
                }
            })
        }
    }

    override fun showHostTag() {
        hostTagView?.setVisibility(VISIBLE)
    }

    override fun hideHostTag() {
        hostTagView?.setVisibility(GONE)
    }

    // ⭐ Lootle controls
    fun showLootle() {
        if (lootleView != null) {
            lootleView?.setVisibility(VISIBLE)
            lootleView?.playAnimation()
        }
    }

    fun hideLootle() {
        if (lootleView != null) {
            lootleView?.cancelAnimation()
            lootleView?.setVisibility(GONE)
        }
    }

    companion object {
        // ✅ Control sizes here
        private const val SEAT_SIZE_DP = 100 // overall seat container
        private const val AVATAR_SIZE_DP = 100 // avatar inside
        private const val USERNAME_HEIGHT_DP = 18 // username row height
        private const val USERNAME_TEXT_SP = 12 // font size
    }

    fun playGiftAnimation2(context: Context?, svgaImage: SVGAImageView,crown_url: String) {
        Log.e("svgaImage", "playGiftAnimation2: " + crown_url)
        if (!crown_url.isEmpty()) {
            svgaImage.setVisibility(VISIBLE)
            val parser = SVGAParser(context)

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
                            svgaImage.setVisibility(INVISIBLE)
                        }
                    },
                    null // ✅ REQUIRED third argument
                )
            } catch (e: MalformedURLException) {
                e.printStackTrace()
                svgaImage.setVisibility(INVISIBLE)
            }
        }
    }
}
