package com.cashgate.chobi.Zego

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveAudioRoomManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.addon.livestream.PlayerActivity
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamRequest
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamResponse
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.databinding.FragmentChoosePkLiveListBinding
import com.cashgate.chobi.db.DBHelper
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.api.ApiClient
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.cashgate.chobi.addon.livestream.external.utils.Constants as AddonConstants

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"
private const val TAG = "ChoosePkLiveListFrag"

/**
 * Same API + pagination + list behavior as [com.cashgate.chobi.addon.livestream.StreamListFragment];
 * UI uses the same grid + [R.layout.item_home_audio_addon] as Audio/Game tabs.
 */
class ChoosePkLiveListFragment : Fragment() {

    private var param1: String? = null
    private var param2: String? = null

    private lateinit var apiInterface: ApiInterface
    private var _binding: FragmentChoosePkLiveListBinding? = null
    private val binding get() = _binding!!

    private val streamLists = mutableListOf<StreamDetails>()
    private val liveStreamApiCall = mutableListOf<Call<LiveStreamResponse>>()
    private lateinit var adapter: ChoosePkLiveStreamAdapter
    private lateinit var mLayoutManager: GridLayoutManager

    private var visibleItemCount = 0
    private var totalItemCount = 0
    private var firstVisibleItem = 0
    private var previousTotal = 0
    private val visibleThreshold = 10
    private var isScrolled = false
    private var isLoading = true
    private var currentPage = 0
    private var streamName: String? = null

    private var selectedPlaybackPosition: Int? = null
    private lateinit var playbackLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        playbackLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && selectedPlaybackPosition != null) {
                val pos = selectedPlaybackPosition!!
                if (pos in streamLists.indices) {
                    streamLists.removeAt(pos)
                    adapter.notifyItemRemoved(pos)
                    adapter.notifyItemRangeChanged(pos, adapter.itemCount - pos)
                }
                selectedPlaybackPosition = null
            }
        }


        requireActivity().onBackPressedDispatcher.addCallback(requireActivity()){
            val newIntent = Intent(requireContext(), MainActivity::class.java)
            startActivity(newIntent)
            requireActivity().finish()
        }


    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChoosePkLiveListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        apiInterface = ApiClient.getClient(requireContext()).create(ApiInterface::class.java)

        binding.nullImage.setImageDrawable(
            ContextCompat.getDrawable(requireContext(), R.drawable.no_video)
        )
        binding.swipeRefresh.setColorSchemeColors(
            ContextCompat.getColor(requireContext(), R.color.colorPrimary),
            ContextCompat.getColor(requireContext(), R.color.colorPrimary)
        )

        adapter = ChoosePkLiveStreamAdapter(
            requireContext(),
            streamLists,
            onPlaybackClick = { stream, position ->
                selectedPlaybackPosition = position
                val intent = Intent(requireContext(), PlayerActivity::class.java).apply {
                    putExtra(StreamConstants.TAG_STREAM_DATA, stream)
                    putExtra(AddonConstants.TAG_FROM, StreamConstants.TAG_RECENT)
                }
                playbackLauncher.launch(intent)
            }
        )

        mLayoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerView.layoutManager = mLayoutManager
        binding.recyclerView.adapter = adapter
        mLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return if (adapter.isPositionFooter(position)) mLayoutManager.spanCount else 1
            }
        }

        // ViewPager2 + RecyclerView gesture conflict:
        // When user scrolls the grid vertically, ViewPager2 can steal the gesture and scrolling feels stuck.
        // Disallow parent intercept once we detect a vertical drag.
        binding.recyclerView.setOnTouchListener(object : View.OnTouchListener {
            private var startX = 0f
            private var startY = 0f
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = event.x
                        startY = event.y
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = kotlin.math.abs(event.x - startX)
                        val dy = kotlin.math.abs(event.y - startY)
                        if (dy > dx) {
                            v.parent?.requestDisallowInterceptTouchEvent(true)
                        } else {
                            // allow ViewPager swipe when user clearly drags horizontally
                            v.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                    }
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                }
                return false
            }
        })

        binding.swipeRefresh.setOnRefreshListener {
            reloadPkLiveFirstPage()
        }

        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                visibleItemCount = binding.recyclerView.childCount
                totalItemCount = mLayoutManager.itemCount
                firstVisibleItem = mLayoutManager.findFirstVisibleItemPosition()

                if (firstVisibleItem == 0) {
                    isScrolled = false
                }
                if (dy > 0) {
                    isScrolled = true
                    if (isLoading) {
                        if (totalItemCount > previousTotal) {
                            isLoading = false
                            previousTotal = totalItemCount
                            currentPage++
                        }
                    }
                    if (!isLoading && (totalItemCount - visibleItemCount) <= (firstVisibleItem + visibleThreshold)) {
                        isLoading = true
                        Log.i(TAG, "onScrolled load page: $currentPage")
                        getLiveStreams(currentPage)
                    }
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        if (_binding == null) return
        // Same as Audio/Game: every tab show (swipe or tap) = refresh visible + full first-page reload.
        reloadPkLiveFirstPage()
    }

    /** Clears list, resets paging, shows swipe refresh, fetches page 0 (pull-to-refresh and each onResume). */
    private fun reloadPkLiveFirstPage() {
        if (_binding == null) return
        binding.swipeRefresh.isRefreshing = true
        adapter.showLoading(false)
        streamLists.clear()
        adapter.notifyDataSetChanged()
        liveStreamApiCall.forEach { it.cancel() }
        liveStreamApiCall.clear()
        previousTotal = 0
        currentPage = 0
        totalItemCount = 0
        visibleItemCount = 0
        firstVisibleItem = 0
        isLoading = true
        getLiveStreams(currentPage)
    }

    private fun getLiveStreams(offset: Int) {
        if (!NetworkReceiver.isConnected()) {
            if (currentPage != 0) currentPage--
            if (_binding == null) return
            if (!binding.swipeRefresh.isRefreshing) {
                adapter.showLoading(false)
            } else {
                if (streamLists.isEmpty()) {
                    binding.nullLay.visibility = View.VISIBLE
                    binding.nullText.text = getString(R.string.no_internet_connection)
                }
                binding.swipeRefresh.isRefreshing = false
            }
            return
        }

        if (!isAdded || activity == null) return
        binding.nullLay.visibility = View.GONE
        if (!binding.swipeRefresh.isRefreshing) {
            adapter.showLoading(true)
        }

        val request = LiveStreamRequest().apply {
            setUserId(SharedPref.getString(SharedPref.USER_ID, ""))
            setProfileId(SharedPref.getString(SharedPref.USER_ID, ""))
            setSortBy(StreamConstants.TAG_RECENT)
            setLimit(StreamConstants.MAX_LIMIT.toString())
            setOffset((StreamConstants.MAX_LIMIT * offset).toString())
            setType(StreamConstants.TAG_LIVE)
        }

        Log.e(TAG, "getLiveStreamsParams: ${Gson().toJson(request)}")
        val call = apiInterface.getCurrentStreams(request)
        liveStreamApiCall.add(call)
        call.enqueue(object : Callback<LiveStreamResponse> {
            override fun onResponse(
                call: Call<LiveStreamResponse>,
                response: Response<LiveStreamResponse>
            ) {
                Log.e(TAG, "getLiveStreamsRes: ${Gson().toJson(response.body())}")
                if (!isAdded || activity == null) return
                try {
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null) {
                            if (body.status == AddonConstants.TAG_TRUE) {
                                binding.nullLay.visibility = View.GONE
                                val result = body.result
                                if (!result.isNullOrEmpty()) {
                                    val start = streamLists.size
                                    streamLists.addAll(result)
                                    streamName = result[0].name
                                    // Smooth pagination: insert range instead of notifyDataSetChanged.
                                    if (result.isNotEmpty()) {
                                        adapter.notifyItemRangeInserted(start, result.size)
                                    }
                                }
                            } else if (body.status == com.cashgate.chobi.utils.Constants.TAG_ACCOUNT_BLOCKED) {
                                App.makeToast(getString(R.string.Account_block))
                                com.cashgate.chobi.model.GetSet.reset()
                                SharedPref.clearAll()
                                DBHelper.getInstance(requireContext()).clearDB()
                                val logout = Intent(requireContext(), MainActivity::class.java).apply {
                                    addFlags(
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK or
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                    )
                                }
                                startActivity(logout)
                            }
                        }
                    }
                } catch (e: NullPointerException) {
                    e.printStackTrace()
                    App.makeToast(getString(R.string.txt_null))
                }

                if (!isAdded || _binding == null) return

                if (streamLists.isEmpty()) {
                    binding.nullImage.setImageResource(R.drawable.no_video)
                    binding.nullText.text = getString(R.string.no_videos)
                    binding.nullLay.visibility = View.VISIBLE
                } else {
                    binding.nullLay.visibility = View.GONE
                }

                if (binding.swipeRefresh.isRefreshing) {
                    binding.swipeRefresh.isRefreshing = false
                    isLoading = true
                }
                adapter.showLoading(false)
                // Avoid heavy notifyDataSetChanged(); range inserts already updated the list.
                // Only refresh UI when list is empty (null state) or after a full reload.
                if (offset == 0) {
                    adapter.notifyDataSetChanged()
                }
            }

            override fun onFailure(call: Call<LiveStreamResponse>, t: Throwable) {
                call.cancel()
                Log.e(TAG, "getLiveStreams: ${t.message}")
                if (currentPage != 0) currentPage--
                if (offset == 0 && _binding != null && isAdded) {
                    binding.swipeRefresh.isRefreshing = false
                    adapter.showLoading(false)
                    if (streamLists.isEmpty()) {
                        binding.nullLay.visibility = View.VISIBLE
                        binding.nullText.text = getString(R.string.no_videos)
                    }
                    adapter.notifyDataSetChanged()
                }
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ChoosePkLiveListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}

