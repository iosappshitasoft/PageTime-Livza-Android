package com.cashgate.chobi.Zego.liveaudioroom

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.LiveStreamAdapter
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModelFactory
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.databinding.ActivityAudioRoomListBinding

class AudioRoomListActivity : BaseActivity() {

    private lateinit var viewModel: StartLiveViewModel
    private var apiInterface: ApiInterface? = null
    private lateinit var binding: ActivityAudioRoomListBinding
    private lateinit var adapter: LiveStreamAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Use same layout as Fragment
        binding = ActivityAudioRoomListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // API + ViewModel
        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)

        viewModel = ViewModelProvider(
            this,
            StartLiveViewModelFactory(apiInterface!!)
        )[StartLiveViewModel::class.java]

        binding.swipeRefresh.isRefreshing = true

        // RecyclerView setup
        val layoutManager = GridLayoutManager(this, 2, RecyclerView.VERTICAL, false)
        binding.recyclerView.layoutManager = layoutManager

        adapter = LiveStreamAdapter(this, mutableListOf())
        binding.recyclerView.adapter = adapter

        // Observe ViewModel
        viewModel.streams.observe(this) { list ->
            if (list.isNotEmpty()) {
                adapter.updateLiveStream(list.toMutableList())
                binding.swipeRefresh.isRefreshing = false
                binding.nullLay.visibility = View.GONE
            } else {
                binding.swipeRefresh.isRefreshing = false
                binding.nullLay.visibility = View.VISIBLE
            }
        }

        // Pull-to-refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.getLiveStreams(0, "")
        }

        // Load initial data
        viewModel.getLiveStreams(0, "")

        binding.btnBack.setOnClickListener {
            finish()
        }

    }

    override fun onNetworkChanged(isConnected: Boolean) {
    }
}