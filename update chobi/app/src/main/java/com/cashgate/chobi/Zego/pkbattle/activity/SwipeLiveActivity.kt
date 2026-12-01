package com.cashgate.chobi.Zego.pkbattle.activity

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.MotionEvent
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.ChooseLiveTypeActivity
import com.cashgate.chobi.Zego.callbacks.FragmentReloadCallback
import com.cashgate.chobi.Zego.pkbattle.Adapter.SwipeLiveAdapter
import com.cashgate.chobi.Zego.pkbattle.callbacks.JoinCoHost
import com.cashgate.chobi.Zego.pkbattle.callbacks.RemoveEndList
import com.cashgate.chobi.Zego.pkbattle.fragments.VerticalSlidePageTransformer
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.addon.livestream.StreamListFragment
import com.cashgate.chobi.addon.livestream.external.helper.NetworkReceiver
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamRequest
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamResponse
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.GetSet
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.databinding.ActivitySwipeLiveBinding
import com.cashgate.chobi.external.MediaPlayerUtils
import com.cashgate.chobi.utils.AppUtils
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.api.ApiClient
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class SwipeLiveActivity : BaseActivity(), JoinCoHost, RemoveEndList {

    val bind: ActivitySwipeLiveBinding by lazy { ActivitySwipeLiveBinding.inflate(layoutInflater) }
    var apiInterface: ApiInterface? = null
    var payload = false
    private var lastPosition = 0
    companion object {
        val streamLists = ArrayList<StreamDetails>()
        var drawerLayout: DrawerLayout? = null
        var hostId = ""
    }

    private val autoFinishHandler = Handler(Looper.getMainLooper())
    private val autoFinishRunnable = Runnable {
        if (!isFinishing) {
            finish()
        }
    }

    private var appUtils: AppUtils? = null
    private val fragmentList = mutableListOf<Fragment>()
    private lateinit var adapter: SwipeLiveAdapter
    private var isLoading = false
    private var currentPage = 0
    private val maxLimit = StreamConstants.MAX_LIMIT
    private lateinit var fragmentReloadCallback: FragmentReloadCallback
    var liveID = ""
    var hostId = ""
    var hostImage = ""


    // First, reorder the list to put the matching stream at position 0
    val reorderedList = mutableListOf<StreamDetails>()

    override fun onResume() {
        super.onResume()
        autoFinishHandler.removeCallbacks(autoFinishRunnable)
        App.setCurrentActivity(this)
        App.showFloatingIcon(applicationContext)
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(bind.root)
        apiInterface = ApiClient.getClient(this).create(ApiInterface::class.java)
        bind.progressLay.visibility = View.VISIBLE
        adapter = SwipeLiveAdapter(this@SwipeLiveActivity, bind.viewPager)
        bind.viewPager.adapter = adapter
        bind.viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL
        bind.viewPager.setPageTransformer(VerticalSlidePageTransformer())
        appUtils = AppUtils(this)
        try {
            appUtils?.pauseExternalAudio()
            if (MediaPlayerUtils.isPlaying()) {
                MediaPlayerUtils.pauseMediaPlayer()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        val slideFragment = StreamListFragment()
        fragmentReloadCallback = slideFragment

        supportFragmentManager.beginTransaction()
            .replace(R.id.right_drawer, slideFragment)
            .commit()

        autoFinishHandler.removeCallbacks(autoFinishRunnable)

        drawerLayout = bind.drawerMain
        bind.drawerMain.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                // Only call when right drawer (END) opens
                if (drawerView.id == R.id.right_drawer) {
                    fragmentReloadCallback.onDataReceived()
                }
            }
        })

        liveID = intent.getStringExtra(StreamConstants.TAG_STREAM_NAME).toString()
        hostId = intent.getStringExtra("hostId").toString()
        hostImage = intent.getStringExtra("hostImage").toString()

        if(hostImage.isNotEmpty()){
            Glide.with(applicationContext)
                .load(hostImage)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.streamHostImage)
        }


        val customHelper = CustomViewPagerHelper(bind.viewPager)
        customHelper.enforceScrollDelay()



        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (bind.drawerMain != null && isGestureNavigationEnabled(this@SwipeLiveActivity)) {
                    if (!bind.drawerMain.isDrawerOpen(GravityCompat.END)) {
                        if (ZEGOLiveStreamingManager.getInstance()
                                .isHost(GetSet.getUserId()) || ZEGOLiveStreamingManager.getInstance()
                                .isCoHost(GetSet.getUserId())
                        ) {
                            Log.e("Prakash Check", "handleOnBackPressed:ZEGOLive")
                            bind.drawerMain.setDrawerLockMode(
                                DrawerLayout.LOCK_MODE_LOCKED_CLOSED,
                                GravityCompat.END
                            )
                            // bind.drawerMain.openDrawer(GravityCompat.END)
                        } else {
                            Log.e("Prakash Check", "handleOnBackPressed: ")
                            bind.drawerMain.openDrawer(GravityCompat.END)
                        }
                    } else {
                        val currentLockMode = bind.drawerMain.getDrawerLockMode(GravityCompat.START)
                        if (currentLockMode != DrawerLayout.LOCK_MODE_LOCKED_OPEN) {
                            Log.e("Prakash Check", "LOCK_MODE_LOCKED_OPEN")
                            bind.drawerMain.closeDrawer(GravityCompat.END)
                        }else{
                            val intent = Intent(applicationContext, ChooseLiveTypeActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                } else {
                    val intent = Intent(applicationContext, ChooseLiveTypeActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        })

        
        bind.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                //newly added
                if (position != lastPosition) {
                    val previousFragment = adapter.getFragmentAt(lastPosition)
                    previousFragment?.unSubscribeStream(GetSet.getUserId())
                }
                lastPosition = position


                // Load more data if reached end
                if (position in reorderedList.indices) {
                    if (position - 1 < reorderedList.size) {
                        Glide.with(applicationContext)
                            .load(reorderedList[position].publisherImage)
                            .placeholder(R.mipmap.ic_launcher)
                            .error(R.mipmap.ic_launcher)
                            .into(bind.streamHostImage)
                    } else {
                        Log.e("GlideLoad", "Invalid position: $position for list size: ${reorderedList.size}")
                    }

                } else {
                    Log.e("GlideError", "Invalid position: $position for list size: ${reorderedList.size}")
                }
                if (!isLoading && position == fragmentList.size - 1) {
                    currentPage++
                    getLiveStreams(currentPage)
                }

                if (ZEGOLiveStreamingManager.getInstance().isHost(GetSet.getUserId()) || ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())
                ) {
                    bind.viewPager.isUserInputEnabled = false
                    bind.drawerMain.closeDrawer(GravityCompat.END) // to close the right drawer
                    bind.drawerMain.setDrawerLockMode(
                        DrawerLayout.LOCK_MODE_LOCKED_CLOSED,
                        GravityCompat.END
                    );
                } else {
                    bind.viewPager.isUserInputEnabled = true
                }
            }


            override fun onPageScrollStateChanged(state: Int) {
                super.onPageScrollStateChanged(state)

                if (ZEGOLiveStreamingManager.getInstance().isCoHost(GetSet.getUserId())) {
                    Log.e("Hiiiiiiii", "check onPageScrolled: :::::1")
                }

                when (state) {
                    ViewPager2.SCROLL_STATE_DRAGGING -> {
                        Log.d("ViewPager", "SCROLL_STATE_DRAGGING: payload = false")
                        //CoHost Swipe Stop fun in Prkash
                        if (ZEGOLiveStreamingManager.getInstance()
                                .isHost(GetSet.getUserId()) || ZEGOLiveStreamingManager.getInstance()
                                .isCoHost(GetSet.getUserId())
                        ) {
                            bind.viewPager.isUserInputEnabled = false
                            bind.drawerMain.closeDrawer(GravityCompat.END) // to close the right drawer
                        } else {
                            bind.viewPager.isUserInputEnabled = true
                        }
                    }

                    ViewPager2.SCROLL_STATE_IDLE -> {
                        // Scrolling stopped (settled)
                        Log.d("ViewPager", "SCROLL_STATE_IDLE")
                        lifecycleScope.launch {
                            delay(2000)
                            bind.progressLay.visibility = View.GONE
                            bind.viewPager.visibility = View.VISIBLE
                        }
                    }

                    ViewPager2.SCROLL_STATE_SETTLING -> {
                        // ViewPager is settling to final position
                        Log.d("ViewPager", "SCROLL_STATE_SETTLING")
                        lifecycleScope.launch {
                            bind.viewPager.visibility = View.GONE
                            bind.progressLay.visibility = View.VISIBLE
                            if (currentPage != 0 && streamLists.size != currentPage)
                                payload = false
                        }
                    }
                }
            }
        })
        getLiveStreams(currentPage)
    }



    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val edgeSize = 50 * resources.displayMetrics.density // px
            if (event.x < edgeSize) {
                Log.d("Gesture", "User started touch near left edge (maybe back gesture)")
                //bind.drawerMain.openDrawer(GravityCompat.START)
            } else if (event.x > (resources.displayMetrics.widthPixels - edgeSize)) {
                Log.d("Gesture", "User started touch near right edge")
            }
        }
        return super.dispatchTouchEvent(event)
    }

    fun getLiveStreams(offset: Int) {
        if (isLoading) return // prevent multiple calls
        isLoading = true
        if (NetworkReceiver.isConnected()) {
            val request = LiveStreamRequest().apply {
                userId = SharedPref.getString(SharedPref.USER_ID, "")
                profileId = SharedPref.getString(SharedPref.USER_ID, "")
                sortBy = StreamConstants.TAG_RECENT
                limit = maxLimit.toString()
                this.offset = (maxLimit * offset).toString()
                type = StreamConstants.TAG_LIVE
                side_bar = "false"
            }

            Log.e("=========", "getLiveStreamsParams: ${Gson().toJson(request)}")

            val call = apiInterface?.getCurrentStreams(request)
            call?.enqueue(object : Callback<LiveStreamResponse> {
                override fun onResponse(
                    call: Call<LiveStreamResponse>,
                    response: Response<LiveStreamResponse>
                ) {
                    isLoading = false

                    if (response.isSuccessful && response.body()?.status == Constants.TAG_TRUE) {
                        val data = response.body()
                        val json = GsonBuilder().setPrettyPrinting().create().toJson(data)
                        logLong("FULL_JSON", json)
                        if(offset == 0) {
                            reorderedList.clear()
                            Log.e("=========", "=========: ${offset}")
                        }
                        data?.result?.let {
                            if (it.isNotEmpty()) {
                                streamLists.addAll(it)
                                val startIndex = fragmentList.size
                                Log.e("liveID", "onResponse: " + liveID)
                                Log.e("liveID", "onResponse: " + hostId)
                                if (liveID.isNotEmpty() && hostId.isNotEmpty()) {
                                    val matchedIndex = it.indexOfFirst { stream ->
                                        stream.name == liveID && stream.publisherId == hostId && stream.streamblock == "false" && stream.streamkickout == "false"
                                    }
                                    it.forEachIndexed { index, stream ->
                                        if(matchedIndex <= index && stream.streamblock == "false" && stream.streamkickout == "false"){
                                            reorderedList.add(stream)
                                        }
                                    }
                                }else {
                                    // Add the rest, excluding the matched one
                                    for (stream in it) {
                                        if (!(stream.name == liveID && stream.publisherId == hostId) &&
                                            stream.streamblock == "false" &&
                                            stream.streamkickout == "false"
                                        ) {
                                            Log.e("=========", "getLiveStreamsParams: ${Gson().toJson(stream)}")
                                            reorderedList.add(stream)
                                        }
                                    }
                                }

                                adapter.updateLiveStream(reorderedList)
                                adapter.notifyItemRangeInserted(startIndex, it.size)
                            } else {
                                // No more data, you may disable pagination here
                            }
                        }
                    } else {
                        // Handle API error
                    }
                }

                override fun onFailure(call: Call<LiveStreamResponse>, t: Throwable) {
                    isLoading = false
                    t.printStackTrace()
                    Log.e("=========", "getLiveStreamsParams: ${t.message}")
                }
            })
        }
        else {
            // Handle no network case
            isLoading = false
        }
    }


    class CustomViewPagerHelper(private val viewPager2: ViewPager2) {
        private val minScrollDelay = 1000L // Minimum delay in milliseconds
        private var lastScrollTime = 0L
        fun enforceScrollDelay() {
            val recyclerView = viewPager2.getChildAt(0) as RecyclerView
            recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                    super.onScrollStateChanged(recyclerView, newState)
                    if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastScrollTime < minScrollDelay) {
                            recyclerView.stopScroll() // Prevents the scroll
                        } else {
                            lastScrollTime = currentTime
                        }
                    }
                }
            })
        }
    }


    fun isGestureNavigationEnabled(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val navMode = Settings.Secure.getInt(
                    context.contentResolver, "navigation_mode"
                )
                navMode == 2
            } catch (e: Settings.SettingNotFoundException) {
                false
            }
        } else false
    }

    override fun onDataReceived(success: Boolean) {
        if (success) {
            bind.drawerMain.setDrawerLockMode(
                DrawerLayout.LOCK_MODE_LOCKED_CLOSED,
                GravityCompat.END
            )
            bind.viewPager.isUserInputEnabled = false
            // bind.drawerMain.openDrawer(GravityCompat.END)
        } else {
            bind.drawerMain.setDrawerLockMode(
                DrawerLayout.LOCK_MODE_UNLOCKED,
                GravityCompat.END
            )
            bind.viewPager.isUserInputEnabled = true
        }
    }


    override fun onDataReceived(user_id: String) {
        bind.drawerMain.openDrawer(GravityCompat.END)
        bind.drawerMain.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_OPEN)
        // fragmentReloadCallback.onDataReceived() will be called automatically by drawer listener when drawer opens
    }

    fun logLong(tag: String, message: String) {
        if (message.length <= 4000) {
            Log.e(tag, message)
            return
        }

        var start = 0
        val chunkSize = 4000
        while (start < message.length) {
            val end = (start + chunkSize).coerceAtMost(message.length)
            Log.e(tag, message.substring(start, end))
            start = end
        }
    }

    override fun onStop() {
        super.onStop()
        // schedule finish after 30 sec
        autoFinishHandler.postDelayed(autoFinishRunnable, 30000)
    }

    override fun onDestroy() {
        super.onDestroy()
        autoFinishHandler.removeCallbacks(autoFinishRunnable)
    }
}
