package com.cashgate.chobi.Zego.liveaudioroom

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.StartLiveFragment
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.AudioSwipeLiveAdapter
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.PusherViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModelFactory
import com.cashgate.chobi.Zego.pkbattle.activity.StartLiveActivity
import com.cashgate.chobi.Zego.pkbattle.callbacks.JoinCoHost
import com.cashgate.chobi.Zego.pkbattle.fragments.VerticalSlidePageTransformer
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.GetSet
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.chobi.BlockedUser
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.databinding.ActivitySwipeLiveBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import im.zego.zim.callback.ZIMRoomAttributesOperatedCallback
import im.zego.zim.entity.ZIMError
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class AudioSwipeLiveActivity : BaseActivity(), JoinCoHost {

    private lateinit var binding: ActivitySwipeLiveBinding
    private lateinit var viewModel: StartLiveViewModel
    private lateinit var pusherViewModel: PusherViewModel
    var apiInterface: ApiInterface? = null
    private var currentStreams: List<StreamDetails> = emptyList()
    private var lastPosition: Int = -1

    private var blockedUsersAdapter: StartLiveFragment.BlockedUsersAdapter? = null


    companion object {
        var viewPager: ViewPager2? = null
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inflate binding
        binding = ActivitySwipeLiveBinding.inflate(layoutInflater)
        setContentView(binding.root)
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        viewModel = ViewModelProvider(
            this,
            StartLiveViewModelFactory(apiInterface!!)
        )[StartLiveViewModel::class.java]
        pusherViewModel = ViewModelProvider(this)[PusherViewModel::class.java]



        binding.drawerMain.setDrawerLockMode(
            DrawerLayout.LOCK_MODE_LOCKED_CLOSED,
            findViewById(R.id.right_drawer)
        )

        // Initialize Pusher
        pusherViewModel.initPusher()

        val streamId = intent.getStringExtra("STREAM_ID")
        val streamer_image = intent.getStringExtra("STREAMER_IMAGE")


        streamer_image.let {
            Glide.with(applicationContext)
                .load(streamer_image)
                .placeholder(R.mipmap.ic_launcher)
                .into(binding.streamHostImage)
        }


        viewModel.getLiveStreams(0, streamId)


        // Handle insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewPager = binding.viewPager

        binding.progressLay.visibility = View.VISIBLE
        val adapter = AudioSwipeLiveAdapter(this@AudioSwipeLiveActivity, binding.viewPager)
        binding.viewPager.adapter = adapter
        binding.viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL
        binding.viewPager.setPageTransformer(VerticalSlidePageTransformer())
        // Observe streams
        viewModel.streams.observe(this) { list ->
            currentStreams = list.filter { it.streamblock == "false" }
            adapter.updateLiveStream(currentStreams)
        }



        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (lastPosition != -1 && position != lastPosition) {
                    pusherViewModel.unSubscribeStream(
                        GetSet.getUserId(),
                        currentStreams[lastPosition].name
                    )
                    pusherViewModel.emitHostLeave(GetSet.getUserId())
                }
                lastPosition = position
            }

            override fun onPageScrollStateChanged(state: Int) {
                super.onPageScrollStateChanged(state)

                when (state) {

                    ViewPager2.SCROLL_STATE_DRAGGING -> {
                        //CoHost Swipe Stop fun in Prkash
                        val userList = ZEGOLiveAudioRoomManager.getInstance().audioRoomSeatList
                        val localUserId =
                            ZEGOSDKManager.getInstance().expressService.getCurrentUser()?.userID
                        val isJoined = userList.any { it.user?.userID == localUserId } // safe call
                        Log.e(
                            "ViewPager",
                            "SCROLL_STATE_DRAGGING: payload = false" + Gson().toJson(userList)
                        )
                        binding.viewPager.isUserInputEnabled = !isJoined
                    }

                    ViewPager2.SCROLL_STATE_IDLE -> {
                        // Scrolling stopped (settled)
                        Log.d("ViewPager", "SCROLL_STATE_IDLE")
                        lifecycleScope.launch {
                            delay(2000)
                            binding.progressLay.visibility = View.GONE
                            binding.viewPager.visibility = View.VISIBLE
                        }
                    }
                }
            }
        })

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val pager = binding.viewPager
                val count = pager.adapter?.itemCount ?: 0
                if (count == 0 || pager.currentItem == 0) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                } else {
                    pager.currentItem = pager.currentItem - 1
                }
            }
        })
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }

    override fun onDataReceived(success: Boolean) {
        if (success) {
            binding.viewPager.isUserInputEnabled = false
        } else {
            binding.viewPager.isUserInputEnabled = true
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
                blockedList.remove(user)
                blockedUsersAdapter?.notifyDataSetChanged()

                val alertDialog = AlertDialog.Builder(this)
                    .setTitle(getString(R.string.user_unblc))
                    .setMessage(getString(R.string.are_you_sure_wantto_unblock))
                    .setNegativeButton(getString(R.string.cancel), null)
                    .setPositiveButton(getString(R.string.yes), null) // handle click later
                    .create()

                alertDialog.setOnShowListener {
                    val yesButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    yesButton.setOnClickListener {
                        try {
                            dialog.dismiss()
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

        apiInterface!!.getBlockedUsers(GetSet.getUserId(), offset, limit)
            .enqueue(object : Callback<BlockedUser> {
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
                    Toast.makeText(
                        applicationContext,
                        t.localizedMessage ?: "Something went wrong",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }


}

