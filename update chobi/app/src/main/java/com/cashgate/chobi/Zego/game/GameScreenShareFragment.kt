package com.cashgate.chobi.Zego.game

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.Screenshare.ScreenShareLiveStreamAdapter
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.LiveStreamAdapter
import com.cashgate.chobi.Zego.liveaudioroom.AudioRoomListFragment
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StartLiveViewModelFactory
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.databinding.FragmentGameScreenShareBinding


private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class GameScreenShareFragment : Fragment() {

    private var param1: String? = null
    private var param2: String? = null


    private lateinit var viewModel: StartLiveViewModel
    private var apiInterface: ApiInterface? = null
    private var _binding: FragmentGameScreenShareBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: ScreenShareLiveStreamAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }

        requireActivity().onBackPressedDispatcher.addCallback(requireActivity()){
            val newIntent = Intent(requireContext(), MainActivity::class.java)
            startActivity(newIntent)
            requireActivity().finish()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGameScreenShareBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        viewModel = ViewModelProvider(
            this,
            StartLiveViewModelFactory(apiInterface!!)
        )[StartLiveViewModel::class.java]
        // RecyclerView setup
        val layoutManager = GridLayoutManager(requireContext(), 2, RecyclerView.VERTICAL, false)
        binding.recyclerView.layoutManager = layoutManager

        // Initialize adapter with empty list
        adapter = ScreenShareLiveStreamAdapter(requireContext(), mutableListOf())
        binding.recyclerView.adapter = adapter


        // Observe ViewModel
        viewModel.streams.observe(viewLifecycleOwner) { list ->
            binding.swipeRefresh.isRefreshing = false
            if (list.isNotEmpty()) {
                adapter.updateLiveStream(list.toMutableList())
                binding.recyclerView.visibility = View.VISIBLE
                binding.nullLay.visibility = View.GONE
            } else {
                adapter.updateLiveStream(mutableListOf())
                binding.recyclerView.visibility = View.GONE
                binding.nullLay.visibility = View.VISIBLE
            }
        }

        // Pull-to-refresh
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.getLiveStreamsGames(0, "")  // reload first page
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding == null) return
        binding.swipeRefresh.isRefreshing = true
        viewModel.getLiveStreamsGames(0, "")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            GameScreenShareFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

}