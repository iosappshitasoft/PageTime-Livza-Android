package com.cashgate.chobi.Zego.Screenshare

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.Zego.Screenshare.ScreenShareLiveStreamAdapter
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModelFactory
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.databinding.ActivityGameScreenShareBinding

class GameScreenShareActivity : BaseActivity() {

    private lateinit var viewModel: StartLiveViewModel
    private var apiInterface: ApiInterface? = null
    private lateinit var binding: ActivityGameScreenShareBinding
    private lateinit var adapter: ScreenShareLiveStreamAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Use same binding as Fragment
        binding = ActivityGameScreenShareBinding.inflate(layoutInflater)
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

        adapter = ScreenShareLiveStreamAdapter(this, mutableListOf())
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
            viewModel.getLiveStreamsGames(0, "")
        }

        // Load initial data
        viewModel.getLiveStreamsGames(0, "")


        binding.btnBack.setOnClickListener {
            finish()
        }

    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }
}