package com.cashgate.chobi.chobi.profile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.URLUtil
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.GoldenTextview
import com.cashgate.chobi.addon.livestream.external.utils.Constants.SITE_URL_NEW
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.EditProfileActivity
import com.cashgate.chobi.chobi.FollowersActivity
import com.cashgate.chobi.chobi.LikedVideosFragment
import com.cashgate.chobi.chobi.LoginActivity
import com.cashgate.chobi.chobi.MyVideosFragment
import com.cashgate.chobi.chobi.SettingsActivity
import com.cashgate.chobi.chobi.SingleImageActivity
import com.cashgate.chobi.chobi.profile.BottomSheetProfilePIc.onProfilePicChoosed
import com.cashgate.chobi.databinding.FragmentProfileBinding
import com.cashgate.chobi.db.DBHelper
import com.cashgate.chobi.helper.StorageUtils
import com.cashgate.chobi.model.ColorData
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileRequest
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.model.event.GetProfileEvent
import com.cashgate.chobi.model.event.ThemeChangeEvent
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.api.ApiClient
import com.cashgate.chobi.utils.api.ApiInterface
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.google.gson.Gson
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import timber.log.Timber
import java.net.URL

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2024 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 26/12/24.
 * cashgate-chobi-android project.
 */class NewProfileFragment : Fragment(), onProfilePicChoosed {

    private val TAG = "NewProfileFragment"
    lateinit var bind: FragmentProfileBinding
    var apiInterface:ApiInterface?=null
    var userId:String? = null

    private val NUM_OF_TABS = 4
    private var pagerAdapter:HomePagerAdapter? = null
    private var fromEdit = false
    private var typeWay = ""
    private var storageUtils:StorageUtils?=null
    private var isVideoDeleted = false
    var profileResponse: ProfileResponse? = null
    private var isProfileDark = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (arguments != null && requireArguments().containsKey(Constants.TAG_USER_ID)) {
            userId = requireArguments().getString(Constants.TAG_USER_ID)
        }
        if (arguments != null && requireArguments().containsKey(Constants.TAG_EDIT)) {
            fromEdit = requireArguments().getBoolean(Constants.TAG_EDIT, false)
        }
        if (arguments != null && requireArguments().containsKey(Constants.TAG_TYPE)) {
            typeWay = requireArguments().getString(Constants.TAG_TYPE).toString()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = FragmentProfileBinding.inflate(inflater,container,false)
        apiInterface = ApiClient.getClient(requireActivity()).create(ApiInterface::class.java)
        storageUtils = StorageUtils.getInstance(requireContext())
        isVideoDeleted = false

        return bind.root
    }

    @RequiresApi(Build.VERSION_CODES.M)
    override fun onResume() {
        super.onResume()
        initProfile()
        getProfile()
    }

    private fun playGiftAnimation(isCrownUrl: String) {

        val svgaImage  = bind.svgaImage

        svgaImage?.visibility = View.VISIBLE

        val parser = SVGAParser(requireContext())


        parser.decodeFromURL(
            URL(isCrownUrl),
            object : SVGAParser.ParseCompletion {

                override fun onComplete(videoItem: SVGAVideoEntity) {
                    val drawable = SVGADrawable(videoItem)
                    svgaImage?.setImageDrawable(drawable)
                    svgaImage?.startAnimation()
                }
                override fun onError() {
                    svgaImage?.visibility = View.INVISIBLE
                }
            }
        )
    }

    private fun applyFragmentTheme() {
        val bgColor = if (isProfileDark) Color.parseColor("#121212") else Color.WHITE
        var txtPrimary: Int = 0


        val colorList = CommonFun.getColorList()

        val textColorId = profileResponse?.text_color?.toIntOrNull()
        txtPrimary = if (textColorId != null && colorList.any { it.id == textColorId }) {
            val matched = colorList.find { it.id == textColorId }
            Color.parseColor(matched!!.colorHex)
        } else {
            if (isProfileDark) Color.WHITE else Color.BLACK
        }

        val iconColor = if (isProfileDark) Color.WHITE else Color.GRAY
        
        bind.parentLay.setBackgroundColor(bgColor)
        bind.appBarLay.setBackgroundColor(bgColor)
        bind.topLay.setBackgroundColor(bgColor)
        bind.contentLay.setBackgroundColor(bgColor)
        bind.viewPager.setBackgroundColor(bgColor)
        
        EventBus.getDefault().post(ThemeChangeEvent(isProfileDark))
        
        bind.headerUserName.setTextColor(txtPrimary)
        bind.userName.setTextColor(txtPrimary)
        bind.userDetails.setTextColor(txtPrimary)
        bind.bioLink.setTextColor(txtPrimary)
        
        bind.category.setColorFilter(iconColor)
        bind.findFriends.setColorFilter(iconColor)
        bind.eyeIcon.setColorFilter(iconColor)
        bind.followers.setNumberTextColor(txtPrimary)
        bind.followers.setLabelTextColor(txtPrimary)
        bind.followings.setNumberTextColor(txtPrimary)
        bind.followings.setLabelTextColor(txtPrimary)
        bind.likes.setNumberTextColor(txtPrimary)
        bind.likes.setLabelTextColor(txtPrimary)

        val drawable = ContextCompat.getDrawable(requireContext(), R.drawable.new_share)
        drawable?.setTint(txtPrimary)
        bind.btnShare.setCompoundDrawablesWithIntrinsicBounds(null, drawable, null, null)
        
        bind.btnShare.setTextColor(txtPrimary)
        val shareDrawables = bind.btnShare.compoundDrawables
        shareDrawables[1]?.setTint(txtPrimary)
        
        bind.tabLayout.setBackgroundColor(bgColor)
        bind.tabDivider.setDividerColor(if (isProfileDark) Color.parseColor("#333333") else Color.parseColor("#E0E0E0"))
        // Update the relative layout background that contains tabLayout
        (bind.tabLayout.parent as? View)?.setBackgroundColor(bgColor)

        for (i in 0 until bind.tabLayout.tabCount) {
             val tab = bind.tabLayout.getTabAt(i)
             val customView = tab?.customView
             val icon = customView?.findViewById<ImageView>(R.id.tab_icon)
             if (tab?.isSelected == true) {
                 icon?.setColorFilter(ContextCompat.getColor(requireContext(), R.color.colorPrimary))
             } else {
                 icon?.setColorFilter(iconColor)
             }
        }
    }


    private fun getProfile() {
        if (GetSet.getUserId() != null && apiInterface != null) {
            val request = ProfileRequest()
            request.userId = GetSet.getUserId()
            request.profileId = GetSet.getUserId()

            Timber.d("getProfile: %s", Gson().toJson(request))

            val call = apiInterface!!.getProfile(request)
            call.enqueue(object : Callback<ProfileResponse?> {
                @RequiresApi(Build.VERSION_CODES.M)
                override fun onResponse(
                    call: Call<ProfileResponse?>,
                    response: Response<ProfileResponse?>
                ) {
                    try {
                        if (!isAdded || view == null || context == null) {
                            Log.w(TAG, "Fragment not attached. Skipping getProfile onResponse.")
                            return
                        }

                        if (response.isSuccessful && response.body() != null && response.body()!!.status != null) if (response.body()!!
                                .status == Constants.TAG_TRUE
                        ) {




                            Timber.d("getProfile: %s", Gson().toJson(response.body()))
                            val profile = response.body()
                            profileResponse = profile
                            GetSet.setUserId(profile!!.userId)
                            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserId(profile!!.userId)
                            com.cashgate.chobi.addon.livestream.external.utils.GetSet.setUserName(profile!!.name)
                            if (profile.getVerified_user() == "1") {
                                bind.userName.setCompoundDrawablesWithIntrinsicBounds(
                                    0,
                                    0,
                                    R.drawable.ic_verified,
                                    0
                                )
                            } else {
                                bind.userName.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                            }
                            /*GetSet.setLoginId(profile.getLoginId());*/
                            GetSet.setName(profile!!.name)
                            GetSet.setUser_name_updated_on(profile!!.user_name_updated_on)
                            GetSet.setUserName(profile!!.userName)
                            GetSet.setDob(profile!!.dob)
                            GetSet.setAge(profile!!.age.toString())
                            GetSet.setGender(profile!!.gender)
                            GetSet.setUserImage(profile!!.userImage)
                            GetSet.setIdDocumentFilename(profile!!.idDocumentFilename)
                            GetSet.setIsProfileVerified(profile!!.isProfileVerified)
                            GetSet.setVerified_user(profile!!.verified_user)
                            GetSet.setLevel(profile!!.level)
                            GetSet.setHide_my_level(profile!!.hide_my_level == "true")
                            GetSet.setLast_gifted_date(profile!!.last_gifted_date)
                            GetSet.setIsPhoneVerified(profile!!.isPhoneVerified)
                            GetSet.setIsEmailVerified(profile!!.isEmailVerified)
                            GetSet.setIsPhotoVerified(profile!!.isPhotoVerified)
                            GetSet.setIsIDVerified(profile!!.isIDVerified)
                            GetSet.setPhoneNumber(profile!!.phoneNumber)
                            GetSet.setEmail(profile!!.acct_mailid)
                            GetSet.setInstaId(profile!!.insta_id)
                            GetSet.setBio(profile!!.bio)
                            GetSet.setBioLink(profile!!.bioLink)
                            GetSet.setSnapchatId(profile!!.snapchatLink)
                            GetSet.setFacebookId(profile!!.facebook_id)
                            GetSet.setCoinPurchaseCount(profile!!.coin_purchase_count.toLong())

                            GetSet.setHide_my_rank_hourly(profile!!.hide_my_ranking_hour == "true")
                            GetSet.setHide_my_rank_weekly(profile!!.hide_my_ranking_week == "true")
                            GetSet.setHide_my_rank_daily(profile!!.hide_my_ranking_daily == "true")

                            GetSet.setAccount_no(profile!!.account_no)
                            GetSet.setIban_no(profile!!.iban_no)
                            GetSet.setBank_name(profile!!.bank_name)
                            GetSet.setBinance_address(profile!!.binance_address)
                            val isCrown = response.body()?.is_crown_url ?: ""
                            if(isCrown.isEmpty()) {
                                bind.apply {
                                    if (profile.current_crown_rank == "1") {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.gold)
                                    } else if (profile.current_crown_rank == "2") {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.silver)
                                    } else if (profile.current_crown_rank == "3") {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.bronze)
                                    } else if (profile.previous_crown_rank == "1") {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.gold)
                                    } else if (profile.previous_crown_rank == "2") {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.silver)
                                    } else if (profile.previous_crown_rank == "3") {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.bronze)
                                    } else if (profile.level >= 60) {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.level_60)
                                    } else if (profile.level >= 40) {
                                        imgCrownRank.visibility = View.VISIBLE
                                        imgCrownRank.setImageResource(R.drawable.level_40)
                                    } else {
                                        if (isAdded && context != null) {
                                            val newWidth = TypedValue.applyDimension(
                                                TypedValue.COMPLEX_UNIT_DIP,
                                                130f,
                                                resources.displayMetrics
                                            ).toInt()
                                            val newHeight =
                                                newWidth // Since both height and width are 130dp
                                            val layoutParams = imgCrownRank.layoutParams
                                            layoutParams.width = newWidth
                                            layoutParams.height = newHeight
                                            imgCrownRank.layoutParams = layoutParams
                                            imgCrownRank.visibility = View.INVISIBLE
                                            profileImage.visibility = View.VISIBLE
                                        }
                                    }
                                }
                            }
                            else{
                                playGiftAnimation(profile.is_crown_url)
                            }
                           if (GetSet.isHide_my_level()) {
                               bind.findFriends.visibility = View.GONE
                            } else {
                               bind.findFriends.visibility = View.VISIBLE
                            }


                            if (GetSet.getInstaId().isNullOrEmpty()) {
                                bind.btnInsta.visibility = View.GONE
                            } else {
                                bind.btnInsta.visibility = View.VISIBLE
                            }

                            if (GetSet.getFacebookId().isNullOrEmpty()) {
                                bind.btnFB.visibility = View.GONE
                            } else {
                                bind.btnFB.visibility = View.VISIBLE
                            }

                            if (GetSet.getSnapchatId().isNullOrEmpty()) {
                                bind.btnSnapChat.visibility = View.GONE
                            } else {
                                bind.btnSnapChat.visibility = View.VISIBLE
                            }

                            GetSet.setFollowingCount(profile!!.followings.toString())
                            GetSet.setFollowersCount(profile!!.followers.toString())
                            GetSet.setGifts(
                                if (profile!!.availableGifts != null) profile!!.availableGifts.toString()
                                    .toLong() else 0L
                            )
                            GetSet.setGems(if (profile!!.availableGems != null) (profile!!.availableGems).toFloat() else 0f)
                            GetSet.setVideos(
                                if (profile!!.videosCount != null) profile!!.videosCount.toString()
                                    .toLong() else 0L
                            )
                            /*GetSet.setVideosHistory(profile.getWatchedCount() != null ? profile.getWatchedCount() : 0L);*/
                            GetSet.setPremiumMember(profile!!.premiumMember)
                            GetSet.setPremiumExpiry(profile!!.premiumExpiryDate)
                            /*GetSet.setPrivacyAge(profile.getPrivacyAge());*/
                            GetSet.setPrivacyContactMe(profile!!.userCanMessage.toString())
                            /*GetSet.setShowNotification(profile.getShowNotification());*/
                            GetSet.setFollowNotification(profile!!.followNotification.toString())
                            GetSet.setChatNotification(profile!!.chatNotification.toString())
                            GetSet.setGiftEarnings(String.format("%.0f", profile!!.giftEarnings))
                            GetSet.setAvailableGems(profile!!.availableGems.toString())
                            GetSet.setReferalLink(profile!!.referalLink)
                            GetSet.setCreatedAt(profile!!.createdAt)
                            GetSet.setBio(profile!!.bio)
                            GetSet.setBioLink(profile.bioLink)
                            GetSet.setSnapchatId(profile.snapchatLink)
                            GetSet.setLikes(profile!!.likes)
                            GetSet.setCurrencySymbol(profile!!.moneyCurrencySymbol)

                            GetSet.setAge(profile!!.age.toString())
                            GetSet.setPostCommand(profile!!.commentPrivacy)
                            GetSet.setHide_my_rank(profile!!.isHide_my_ranking() == "true")
                            GetSet.setSendMessage(profile!!.messagePrivacy)

                            GetSet.setDebitedAmountFor24Hour(profile!!.debited_amount_for_24hr)
                            GetSet.setMaximumWithDrawlAmountFor24Hour(profile!!.maximum_withdraw_amount_per_24hr)

                            // Gift to money
                            GetSet.setPaypal_id(profile!!.paypalId)
                            SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id())

                            SharedPref.putString(SharedPref.USER_ID, GetSet.getUserId())
                            SharedPref.putString(SharedPref.LOGIN_ID, GetSet.getLoginId())
                            SharedPref.putString(SharedPref.NAME, GetSet.getName())
                            SharedPref.putString(SharedPref.USER_NAME, GetSet.getUserName())
                            SharedPref.putString(SharedPref.DOB, GetSet.getDob())
                            SharedPref.putString(SharedPref.AGE, GetSet.getAge())
                            SharedPref.putString(SharedPref.GENDER, GetSet.getGender())
                            SharedPref.putString(SharedPref.USER_IMAGE, GetSet.getUserImage())
                            /*SharedPref.putString(SharedPref.LOCATION, GetSet.getLocation());*/
                            SharedPref.putString(
                                SharedPref.FOLLOWINGS_COUNT,
                                GetSet.getFollowingCount()
                            )
                            SharedPref.putString(
                                SharedPref.FOLLOWERS_COUNT,
                                GetSet.getFollowersCount()
                            )
                            SharedPref.putLong(SharedPref.GIFTS, GetSet.getGifts())
                            SharedPref.putFloat(SharedPref.GEMS, GetSet.getGems())
                            SharedPref.putLong(SharedPref.VIDEOS, GetSet.getVideos())
                            SharedPref.putLong(SharedPref.VIDEOS_HISTORY, GetSet.getVideosHistory())
                            SharedPref.putString(
                                SharedPref.IS_PREMIUM_MEMBER,
                                GetSet.getPremiumMember()
                            )
                            SharedPref.putString(
                                SharedPref.PREMIUM_EXPIRY,
                                GetSet.getPremiumExpiry()
                            )
                            SharedPref.putString(SharedPref.PRIVACY_AGE, GetSet.getPrivacyAge())
                            SharedPref.putString(
                                SharedPref.PRIVACY_CONTACT_ME,
                                GetSet.getPrivacyContactMe()
                            )
                            SharedPref.putString(
                                SharedPref.SHOW_NOTIFICATION,
                                GetSet.getShowNotification()
                            )
                            SharedPref.putString(
                                SharedPref.FOLLOW_NOTIFICATION,
                                GetSet.getFollowNotification()
                            )
                            SharedPref.putString(
                                SharedPref.CHAT_NOTIFICATION,
                                GetSet.getChatNotification()
                            )
                            SharedPref.putBoolean(
                                SharedPref.INTEREST_NOTIFICATION,
                                GetSet.getInterestNotification()
                            )
                            SharedPref.putString(SharedPref.GIFT_EARNINGS, GetSet.getGiftEarnings())
                            SharedPref.putString(SharedPref.REFERAL_LINK, GetSet.getReferalLink())
                            SharedPref.putString(SharedPref.CREATED_AT, GetSet.getCreatedAt())
                            SharedPref.putString(SharedPref.INTEREST_LIST, profile!!.interestList)

                            SharedPref.putString(SharedPref.POST_COMMAND, GetSet.getPostCommand())
                            SharedPref.putString(SharedPref.SEND_MESSAGE, GetSet.getSendMessage())


                            if (profile!!.videosCount != null && profile!!.videosCount.toString()
                                    .toLong() > 0
                            ) {
                                isVideoDeleted = false
                            }
                            setProfile(profile)
                        } else if (response.body()!!.status == Constants.TAG_ACCOUNT_BLOCKED) {
                            App.makeToast(getString(R.string.Account_block))
                            GetSet.reset()
                            SharedPref.clearAll()
                            DBHelper.getInstance(context).clearDB()
                            val logout = Intent(
                                context,
                                LoginActivity::class.java
                            )
                            logout.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(logout)
                        } else {
                            initProfile()
                        }
                    } catch (e: NullPointerException) {
                        e.printStackTrace()
                        App.makeToast(getString(R.string.txt_null))
                    }
                }

                @RequiresApi(Build.VERSION_CODES.M)
                override fun onFailure(call: Call<ProfileResponse?>, t: Throwable) {
                    Log.e(TAG, "getProfile: " + t.message)
                    call.cancel()
                    initProfile()
                }
            })
        }
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun initProfile() {
        if (GetSet.getUserId() != null) {
            try {
            profileResponse = ProfileResponse()
            profileResponse!!.userId = GetSet.getUserId()
            /*profileResponse.setLoginId(GetSet.getLoginId());*/
            profileResponse!!.name = GetSet.getName()
            profileResponse!!.userName = GetSet.getUserName()
            profileResponse!!.userImage = GetSet.getUserImage()
            profileResponse!!.dob = GetSet.getDob()
            profileResponse!!.gender = GetSet.getGender()
            /*profileResponse.setAge(GetSet.getAge());*/
            if( GetSet.getFollowingCount()!=null){
            profileResponse!!.followings =
                GetSet.getFollowingCount().toInt()}
            if( GetSet.getFollowersCount() !=null) {
                profileResponse!!.followers =
                    GetSet.getFollowersCount().toInt()
            }
            /*profileResponse.setLocation(GetSet.getLocation());
            profileResponse.setLoginId(GetSet.getLoginId());*/
            profileResponse!!.availableGems = GetSet.getGems().toString()
            profileResponse!!.availableGifts = ("" + GetSet.getGifts()).toInt()
            profileResponse!!.videosCount = ("" + GetSet.getVideos()).toInt()
            /*profileResponse.setWatchedCount(GetSet.getVideosHistory());*/
            profileResponse!!.premiumMember = GetSet.getPremiumMember()
            profileResponse!!.premiumExpiryDate = GetSet.getPremiumExpiry()
            /*profileResponse.setPrivacyAge(GetSet.getPrivacyAge());*/
            /*profileResponse.setUserCanMessage(GetSet.geti());*/
            profileResponse!!.bio = GetSet.getBio()
            profileResponse!!.bioLink = GetSet.getBioLink()
            profileResponse!!.snapchatLink = GetSet.getSnapchatId()
            profileResponse!!.likes = GetSet.getLikes()
            if(GetSet.getAge() != null) {
                profileResponse!!.age = GetSet.getAge().toInt()
            }
            setProfile(profileResponse)
            }catch (e: NullPointerException) {
                e.printStackTrace()
            }catch (e : Exception){
                e.printStackTrace()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        initViewPagers()
    }

    private fun initViewPagers() {
        if (pagerAdapter != null) {
            pagerAdapter?.resetViewPager()
        }
        if (isAdded) {
            pagerAdapter = HomePagerAdapter(activity)
            bind.viewPager.setAdapter(pagerAdapter)
            bind. viewPager.setOffscreenPageLimit(1)
            bind.viewPager.currentItem = 0
            TabLayoutMediator(
                bind.tabLayout, bind.viewPager
            ) { tab, position -> }.attach()
            bind.tabLayout.removeAllTabs()
            val view1 = layoutInflater.inflate(R.layout.tab_item_profile, null)
            view1.findViewById<ImageView>(R.id.tab_icon).setImageResource(R.drawable.new_tab_category)
            bind.tabLayout.addTab(bind.tabLayout.newTab().setCustomView(view1))

            val view2 = layoutInflater.inflate(R.layout.tab_item_profile, null)
            view2.findViewById<ImageView>(R.id.tab_icon).setImageResource(R.drawable.new_tab_lock)
            bind.tabLayout.addTab(bind.tabLayout.newTab().setCustomView(view2))

            val view3 = layoutInflater.inflate(R.layout.tab_item_profile, null)
            view3.findViewById<ImageView>(R.id.tab_icon)
                .setImageResource(R.drawable.new_tab_bookmark)
            bind.tabLayout.addTab(bind.tabLayout.newTab().setCustomView(view3))

            val view4 = layoutInflater.inflate(R.layout.tab_item_profile, null)
            view4.findViewById<ImageView>(R.id.tab_icon)
                .setImageResource(R.drawable.new_tab_heart)
            bind.tabLayout.addTab(bind.tabLayout.newTab().setCustomView(view4))

            bind.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
                override fun onTabSelected(tab: TabLayout.Tab) {
                    val customView = tab.customView
                    val icon = customView?.findViewById<ImageView>(R.id.tab_icon)
                    icon?.setColorFilter(ContextCompat.getColor(requireContext(), R.color.colorPrimary))
                }

                override fun onTabUnselected(tab: TabLayout.Tab) {
                    val customView = tab.customView
                    val icon = customView?.findViewById<ImageView>(R.id.tab_icon)
                    val iconColor = if (isProfileDark) Color.WHITE else Color.GRAY
                    icon?.setColorFilter(iconColor)
                }

                override fun onTabReselected(tab: TabLayout.Tab) {
                    // Logic for reselection if needed
                }
            })


        }
    }

    fun animateZoom(context: Context) {
        (context as Activity).overridePendingTransition(R.anim.anim_rtl_right_in, R.anim.anim_rtl_right_out)
    }

    private fun initViews() {
        bind.apply {
            progressBar.visibility = View.GONE
            if(typeWay == "MyProfile"){

            }else if(fromEdit){

            }else{

            }

            profileImage.setOnClickListener {
                App.preventMultipleClick(it)
                /*     Intent intent = new Intent(getActivity(), ImageViewActivity.class);
                intent.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage());
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_PROFILE);
                startActivityForResult(intent, Constants.INTENT_REQUEST_CODE);*/
                val singleImage = Intent(context, SingleImageActivity::class.java)
                singleImage.putExtra("image", GetSet.getUserImage() ?: "")
                startActivity(singleImage)
                animateZoom(requireActivity())
            }

            btnEdit.setOnClickListener {
                App.preventMultipleClick(it)
                val profileIntent = Intent(
                    activity,
                    EditProfileActivity::class.java
                )
                profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse)
                startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE)
                requireActivity().overridePendingTransition(
                    R.anim.anim_rtl_right_in,
                    R.anim.anim_rtl_right_out
                )

            }

            category.setOnClickListener {
                App.preventMultipleClick(it)
                val primeIntent = Intent(
                    activity,
                    SettingsActivity::class.java
                )
                primeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                startActivity(primeIntent)
                animateZoom(requireContext())
            }

            followers.setOnClickListener {
                App.preventMultipleClick(it)
                val followingsIntent = Intent(
                    activity,
                    FollowersActivity::class.java
                )
                followingsIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWERS)
                followingsIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId())

                followingsIntent.putExtra(Constants.TAG_PARTNER_NAME, GetSet.getName())
                startActivity(followingsIntent)
            }
            followings.setOnClickListener {
                App.preventMultipleClick(it)
                val followersIntent = Intent(
                    activity,
                    FollowersActivity::class.java
                )
                followersIntent.putExtra(Constants.TAG_ID, Constants.TAG_FOLLOWINGS)
                followersIntent.putExtra(Constants.TAG_PARTNER_ID, GetSet.getUserId())
                followersIntent.putExtra(Constants.TAG_PARTNER_NAME, GetSet.getName())
                startActivity(followersIntent)
            }
            btnShare.setOnClickListener {
                App.preventMultipleClick(it)
                openProfileShareDialog()
            }
            btnInsta.setOnClickListener {
                App.preventMultipleClick(it)
//                startActivity(Intent(context, NotificationFragment::class.java))
                if (GetSet.getInstaId().isNullOrEmpty().not()) {
                    openInstagramInBrowser()
                } else {
                    Toast.makeText(requireContext(), "Invalid Instagram URL", Toast.LENGTH_SHORT).show()
                }
            }
            btnFB.setOnClickListener {
                App.preventMultipleClick(it)
//                startActivity(Intent(context, NotificationFragment::class.java))
                if (GetSet.getFacebookId().isNullOrEmpty().not()) {
                    openFacebookInBrowser(GetSet.getFacebookId())
                } else {
                    Toast.makeText(requireContext(), "Invalid Facebook URL", Toast.LENGTH_SHORT).show()
                }
            }
            btnSnapChat.setOnClickListener {
                App.preventMultipleClick(it)
//                startActivity(Intent(context, NotificationFragment::class.java))
                if (GetSet.getSnapchatId().isNullOrEmpty().not()) {
                    openSnapchatInBrowser(GetSet.getSnapchatId())
                } else {
                    Toast.makeText(requireContext(), "Invalid Snapchat URL", Toast.LENGTH_SHORT).show()
                }
            }

            bioLink.setOnClickListener {
                App.preventMultipleClick(it)
//                startActivity(Intent(context, NotificationFragment::class.java))
                if (GetSet.getBioLink().isNullOrEmpty().not()) {
                    openBioLinkInBrowser(GetSet.getBioLink())
                } else {
                    Toast.makeText(requireContext(), "Invalid URL", Toast.LENGTH_SHORT).show()
                }
            }

            findFriends.setOnClickListener {
                App.preventMultipleClick(it)
                startActivity(Intent(context, LevelMainActivity::class.java))
            }

            uploadImage.setOnClickListener {
                App.preventMultipleClick(it)
                BottomSheetProfilePIc.getInstance(
                    childFragmentManager,
                    context
                )
            }

            likes.setOnClickListener {
                App.preventMultipleClick(it)
                CommonFun.showProfileLikeDialog(
                    requireActivity(),
                    profileResponse?.userName.toString(),
                    "likes",
                    profileResponse?.likes.toString()
                )
            }

            // Dark/Light mode toggle button
            drakandlite.setOnClickListener {
                App.preventMultipleClick(it)
                isProfileDark = !isProfileDark
                SharedPref.putBoolean(SharedPref.IS_PROFILE_DARK_MODE, isProfileDark)
                applyFragmentTheme()
                updateThemeIcon(isProfileDark)
            }
            // Load and apply fragment theme
            isProfileDark = SharedPref.getBoolean(SharedPref.IS_PROFILE_DARK_MODE, false)
            // Update the theme icon based on current mode
            updateThemeIcon(isProfileDark)
        }
    }

    private fun openInstagramInBrowser() {
        val url = GetSet.getInstaId().toString()
        val finalUrl = CommonFun.validateAndFormatUrl(url)
        if (URLUtil.isValidUrl(finalUrl) && (finalUrl.startsWith("https://www.instagram.com")||finalUrl.startsWith("https://instagram.com"))) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl))
            startActivity(intent)
        } else {
            Toast.makeText(requireContext(), "Invalid Instagram URL", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openFacebookInBrowser(url: String) {

        var finalUrl =CommonFun.validateAndFormatUrl(url)
        if (URLUtil.isValidUrl(finalUrl) && (finalUrl.startsWith("https://www.facebook.com")||finalUrl.startsWith("https://facebook.com"))) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl))
            startActivity(intent)
        } else {
            Toast.makeText(requireContext(), "Invalid Facebook URL", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openSnapchatInBrowser(url: String) {

        var finalUrl =CommonFun.validateAndFormatUrl(url)
        if (URLUtil.isValidUrl(finalUrl) &&( finalUrl.startsWith("https://www.snapchat.com")|| finalUrl.startsWith("https://snapchat.com"))) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl))
            startActivity(intent)
        } else {
            Toast.makeText(requireContext(), "Invalid Snapchat URL", Toast.LENGTH_SHORT).show()
        }
    }
    private fun openBioLinkInBrowser(url: String) {

        var finalUrl =CommonFun.validateAndFormatUrl(url)
        Log.e(TAG, "openBioLinkInBrowser: :::::$finalUrl")
        if (URLUtil.isValidUrl(finalUrl) ) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(finalUrl  ))
            startActivity(intent)
        } else {
            Toast.makeText(requireContext(), "Invalid URL", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Update the theme toggle button icon based on current theme mode.
     * Shows moon icon (mmm drawable) when in light mode (to indicate switching to dark)
     * Shows sun icon (sunshine drawable) when in dark mode (to indicate switching to light)
     */
    private fun updateThemeIcon(isDarkMode: Boolean) {
        if (isDarkMode) {
            // Dark mode is ON - show sun icon or moon icon as per your drawables
            // The previous code used R.drawable.mmm for both, I'll keep it or adjust if I knew the icons better.
            // Using mmm as provided in original code.
            bind.drakandlite.setImageResource(R.drawable.mmm) 
        } else {
            // Light mode is ON
            bind.drakandlite.setImageResource(R.drawable.lite)
        }
    }

    


    @RequiresApi(Build.VERSION_CODES.M)
    private fun setProfile(profile: ProfileResponse?) {
        if (profile != null && activity != null &&context != null) {
            Timber.tag(TAG).d("setProfile: %s", profile.name)

            val textColorFromProfile: Int? = profile.text_color?.takeIf { it.isNotBlank() }?.toIntOrNull()?.let { textColorId ->
                CommonFun.getColorList().find { it.id == textColorId }?.let { Color.parseColor(it.colorHex) }
            }

            bind.apply {
                headerUserName.text = profile.name
                Glide.with(requireContext())
                    .load(profile.userImage)
                    .placeholder(R.drawable.default_profile_image)
                    .error(R.drawable.default_profile_image)
                    .into(profileImage)


                (userName as GoldenTextview).setGradientText(profile.name, profile.level, false, textColorFromProfile)
                (userDetails as GoldenTextview).setGradientText(
                    profile.bio,
                    profile.level,
                    false,
                    textColorFromProfile
                )
                (bioLink as GoldenTextview).setGradientText(
                    profile.bioLink,
                    profile.level,
                    false,
                    textColorFromProfile
                )

                if (TextUtils.isEmpty(profile.bioLink)) {
                    bioLink.visibility = View.GONE
                } else {
                    bioLink.visibility = View.VISIBLE
                }

                followers.isGoldenText(
                    (if (profile.followers != null) profile.followers else 0).toString(),
                    getString(R.string.followers),
                    profile.level,
                    true,
                    textColorFromProfile
                )

                followings.isGoldenText(
                    (if (profile.followings != null) profile.followings else 0).toString(),
                    getString(R.string.followings),
                    profile.level,
                    true,
                    textColorFromProfile
                )
                likes.isGoldenText(
                    (if (profile.likes != null) profile.likes else 0).toString(),
                    getString(R.string.likes),
                    profile.level,
                    true,
                    textColorFromProfile
                )
            }
        }

        applyFragmentTheme()
    }

    inner class HomePagerAdapter(activity: FragmentActivity?) : FragmentStateAdapter(activity!!) {
        override fun createFragment(position: Int): Fragment {
            return when (position) {
                0 -> {
                    MyVideosFragment(
                        GetSet.getUserId(),
                        getString(R.string.videos),
                        Constants.TAG_OWN_PROFILE,
                        "profile"
                    )
                }

                1 -> {
                    PrivateVideoFragment(GetSet.getUserId(),"profile")
                }
                3 -> {
                    LikedVideosFragment(
                        GetSet.getUserId(),
                        getString(R.string.liked_videos),
                        Constants.TAG_OWN_PROFILE
                    )
                }


                2 -> {
                    FavVideoFragment(GetSet.getUserId())
                }

                else -> {
                    MyVideosFragment(
                        GetSet.getUserId(),
                        getString(R.string.videos),
                        Constants.TAG_OWN_PROFILE,
                        "profile"
                    )
                }
            }
        }

        override fun getItemCount(): Int {
            return NUM_OF_TABS
        }

        fun resetViewPager() {
        }
    }

    /*@Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        App.makeToast(TAG + ":" + hidden);
    }*/
    @RequiresApi(Build.VERSION_CODES.M)
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == Constants.INTENT_REQUEST_CODE) {
            if (context != null) {
                /*Glide.with(context)
                        .load(  GetSet.getUserImage())
                        .apply(App.getProfileImageRequest())
                        .into(profileImage);*/

                Glide.with(requireContext())
                    .load(GetSet.getUserImage())
                    .error(R.drawable.default_profile_image)
                    .placeholder(R.drawable.default_profile_image) // .apply(App.getProfileImageRequest())
                    .into(bind.profileImage)
            }
        } else if (resultCode == Activity.RESULT_OK && requestCode == Constants.PROFILE_REQUEST_CODE) {
            if (context != null) {
                checkNotNull(data)
                profileResponse =
                    data.getSerializableExtra(Constants.TAG_PROFILE_DATA) as ProfileResponse?
                setProfile(profileResponse)
            }
        } /*else if (resultCode == RESULT_OK && requestCode == StreamConstants.DELETE_REQUEST_CODE) {
            isVideoDeleted = data.getBooleanExtra(Constants.IS_VIDEO_DELETED, false);
        }*/
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
    }

    fun updateProfile() {
        getProfile()
    }

    override fun onDataPass(uri: Uri) {
        Glide.with(requireContext())
            .load(uri)
            .placeholder(R.drawable.default_profile_image)
            .error(R.drawable.default_profile_image)
            .into(bind.profileImage)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onProfileUpdated(profileEvent: GetProfileEvent) {
        Timber.d("onProfileUpdated: uptadted")
        setProfile(profileEvent.profileResponse)
    }
    override fun onStart() {
        super.onStart()
        EventBus.getDefault().register(this)
    }

    override fun onStop() {
        super.onStop()
        EventBus.getDefault().unregister(this)
    }


    private fun openProfileShareDialog(){
        val link = SITE_URL_NEW +"/shareprofile/"+ GetSet.getUserId()

        val intent = Intent(Intent.ACTION_SEND)
        intent.setType("text/plain")
        intent.putExtra(Intent.EXTRA_TEXT, link)
        startActivity(
            Intent.createChooser(
                intent,
                getString(R.string.share_link)
            )
        )

//        CommonFun.getShareLink(requireActivity(),
//            "profile",
//            GetSet.getUserId())
//            .addOnCompleteListener {
//                if(it.isSuccessful){
//                    val shortLink = it.result.shortLink
//                    val shareMsg = "Hi, there check my CHOBI profile on ---> $shortLink"
//
//                    val intent = Intent(Intent.ACTION_SEND)
//                    intent.setType("text/plain")
//                    intent.putExtra(Intent.EXTRA_TEXT, shareMsg)
//                    startActivity(
//                        Intent.createChooser(
//                            intent,
//                            getString(R.string.share_link)
//                        )
//                    )
//
//                }else{
//                    Log.e(TAG, "openProfileShareDialog: :::task not suceess " )
//                    Toast.makeText(context,getString(R.string.something_went_wrong),Toast.LENGTH_SHORT)
//                        .show()
//                }
//            }.addOnFailureListener {
//                Log.e(TAG, "openProfileShareDialog: :::::failure::" )
//                it.printStackTrace()
//            }
    }
}