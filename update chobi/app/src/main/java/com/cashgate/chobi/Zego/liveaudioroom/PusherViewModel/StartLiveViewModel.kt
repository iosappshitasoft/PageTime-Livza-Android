package com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cashgate.chobi.Zego.Model.CreateStreamModel
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamRequest
import com.cashgate.chobi.addon.livestream.external.model.LiveStreamResponse
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class StartLiveViewModel(private val apiInterface: ApiInterface) : ViewModel() {

    private var isLoading = false

    private val _streams = MutableLiveData<List<StreamDetails>>() // Replace with your model type
    val streams: LiveData<List<StreamDetails>> = _streams

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val reorderedList = mutableListOf<StreamDetails>()
    private val streamLists = mutableListOf<StreamDetails>()

    var liveID: String = ""
    var hostId: String = ""
    var maxLimit: Int = 100

    private val _streamState = MutableLiveData<StreamUiState>()
    val streamState: LiveData<StreamUiState> get() = _streamState

    fun getStreamName(userId: String, mode: String,type:String) {
        _streamState.value = StreamUiState.Loading

        apiInterface.getLiveStreamName(userId, mode,type)
            .enqueue(object : Callback<CreateStreamModel> {
                override fun onResponse(
                    call: Call<CreateStreamModel>,
                    response: Response<CreateStreamModel>
                ) {
                    if (response.isSuccessful) {
                        Log.e("StartLiveVM", "onResponse: " + Gson().toJson(response.body()))
                        val body = response.body()
                        if (body?.status.toString() == Constants.TAG_TRUE) {
                            _streamState.value = StreamUiState.Success(
                                title = "",
                                streamName = body?.streamName.orEmpty(),
                                streamToken = body?.stream_token.orEmpty(),
                                inviteLink = body?.inviteLink.orEmpty(),
                                mode = mode
                            )
                        } else {
                            _streamState.value = StreamUiState.Error(body?.message.orEmpty())
                        }
                    } else {
                        _streamState.value = StreamUiState.Error("Something went wrong!")
                    }
                }

                override fun onFailure(call: Call<CreateStreamModel>, t: Throwable) {
                    Log.e("StartLiveVM", "onFailure: ", t)
                    _streamState.value = StreamUiState.Error(t.localizedMessage ?: "Unknown error")
                }
            })
    }


    fun getLiveStreams(offset: Int, streamId: String?) {
        val request = LiveStreamRequest().apply {
            userId = SharedPref.getString(SharedPref.USER_ID, "")
            profileId = SharedPref.getString(SharedPref.USER_ID, "")
            sortBy = StreamConstants.TAG_RECENT
            limit = maxLimit.toString()
            this.offset = (maxLimit * offset).toString()
            type = StreamConstants.TAG_LIVE
            stream_type = "audio"
        }

        Log.e("StartLiveViewModel", "getLiveStreams: "+ Gson().toJson(request) )

        apiInterface.getCurrentStreams(request).enqueue(object : Callback<LiveStreamResponse> {
            override fun onResponse(
                call: Call<LiveStreamResponse>,
                response: Response<LiveStreamResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == Constants.TAG_TRUE) {
                    val data = response.body()
                    if (offset == 0) {
                        streamLists.clear()
                        reorderedList.clear()
                    }

                    if (streamId?.isNotEmpty() == true) {
                        val matchedIndex =  data?.result?.indexOfFirst { stream ->
                            stream.name == streamId
                        }
                        data?.result?.forEachIndexed { index, stream ->
                            if (matchedIndex != null) {
                                if(matchedIndex <= index){
                                    streamLists.add(stream)
                                }
                            }
                        }
                    }else{
                        data?.result?.let { streams ->
                            if (streams.isNotEmpty()) {
                                streams.forEachIndexed { index, stream ->
                                    streamLists.add(stream)
                                }
                            }
                        }
                    }
                    _streams.postValue(streamLists.toList())
                } else {
                    // status "false" / HTTP error: do not keep stale items from a previous success (e.g. "No data found")
                    if (offset == 0) {
                        streamLists.clear()
                        reorderedList.clear()
                        _streams.postValue(emptyList())
                    } else {
                        _streams.postValue(streamLists.toList())
                    }
                    val msg = response.body()?.message?.takeIf { it.isNotBlank() }
                        ?: "Failed to load streams"
                    _errorMessage.postValue(msg)
                }
            }

            override fun onFailure(call: Call<LiveStreamResponse>, t: Throwable) {
                if (offset == 0) {
                    streamLists.clear()
                    reorderedList.clear()
                    _streams.postValue(emptyList())
                } else {
                    _streams.postValue(streamLists.toList())
                }
                Log.e("LiveStreamVM", "Error: ${t.message}")
                _errorMessage.postValue(t.message ?: "Unknown error")
            }
        })
    }


    fun getLiveStreamsGames(offset: Int, streamId: String?) {
        val request = LiveStreamRequest().apply {
            userId = SharedPref.getString(SharedPref.USER_ID, "")
            profileId = SharedPref.getString(SharedPref.USER_ID, "")
            sortBy = StreamConstants.TAG_RECENT
            limit = maxLimit.toString()
            this.offset = (maxLimit * offset).toString()
            type = StreamConstants.TAG_LIVE
            stream_type = "games"
        }

        Log.e("StartLiveViewModel", "getLiveStreams: "+ Gson().toJson(request) )

        apiInterface.getCurrentStreams(request).enqueue(object : Callback<LiveStreamResponse> {
            override fun onResponse(
                call: Call<LiveStreamResponse>,
                response: Response<LiveStreamResponse>
            ) {
                if (response.isSuccessful && response.body()?.status == Constants.TAG_TRUE) {
                    val data = response.body()
                    if (offset == 0) {
                        streamLists.clear()
                        reorderedList.clear()
                    }

                    if (streamId?.isNotEmpty() == true) {
                        val matchedIndex =  data?.result?.indexOfFirst { stream ->
                            stream.name == streamId
                        }
                        data?.result?.forEachIndexed { index, stream ->
                            if (matchedIndex != null) {
                                if(matchedIndex <= index){
                                    streamLists.add(stream)
                                }
                            }
                        }
                    }else{
                        data?.result?.let { streams ->
                            if (streams.isNotEmpty()) {
                                streams.forEachIndexed { index, stream ->
                                    streamLists.add(stream)
                                }
                            }
                        }
                    }
                    _streams.postValue(streamLists.toList())
                } else {
                    if (offset == 0) {
                        streamLists.clear()
                        reorderedList.clear()
                        _streams.postValue(emptyList())
                    } else {
                        _streams.postValue(streamLists.toList())
                    }
                    val msg = response.body()?.message?.takeIf { it.isNotBlank() }
                        ?: "Failed to load streams"
                    _errorMessage.postValue(msg)
                }
            }

            override fun onFailure(call: Call<LiveStreamResponse>, t: Throwable) {
                if (offset == 0) {
                    streamLists.clear()
                    reorderedList.clear()
                    _streams.postValue(emptyList())
                } else {
                    _streams.postValue(streamLists.toList())
                }
                Log.e("LiveStreamVM", "Error: ${t.message}")
                _errorMessage.postValue(t.message ?: "Unknown error")
            }
        })
    }




}

sealed class StreamUiState {
    object Loading : StreamUiState()
    data class Success(
        val title: String,
        val streamName: String,
        val streamToken: String,
        val inviteLink: String,
        val mode: String
    ) : StreamUiState()

    data class Error(val message: String) : StreamUiState()
}

class StartLiveViewModelFactory(
    private val apiInterface: ApiInterface
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StartLiveViewModel::class.java)) {
            return StartLiveViewModel(apiInterface) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
