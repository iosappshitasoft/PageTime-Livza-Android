package com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.GemsAdapter.Companion.VIEW_TYPE_BANNER
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.addon.livestream.external.utils.GetSet
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.GemsStoreResponse
import com.cashgate.chobi.model.ItemListingResponse
import com.cashgate.chobi.model.StreamDetails
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ApiCallViewModel(
    private val apiInterface: ApiInterface,
    private val apiInterfaceforProfile: com.cashgate.chobi.utils.api.ApiInterface
) : ViewModel() {

    private val _stopStreamResult = MutableLiveData<Map<String, String>>()
    val stopStreamResult: LiveData<Map<String, String>> get() = _stopStreamResult

    private val _gemsList = MutableLiveData<MutableList<GemsStoreResponse.GemsList>>()
    val gemsList: LiveData<MutableList<GemsStoreResponse.GemsList>> get() = _gemsList

    private val _hasLoadMore = MutableLiveData<Boolean>(true)
    val hasLoadMore: LiveData<Boolean> get() = _hasLoadMore

    private val limit: Int = 10

    private var currentPage = 0

    fun stopStream(liveSummary: String, liveID: String) {
        val map = hashMapOf(
            StreamConstants.TAG_PUBLISHER_ID to GetSet.getUserId(),
            "TaskId" to "",
            StreamConstants.TAG_NAME to liveID
        )

        if (liveSummary == "live_summary") {
            //_stopStreamResult.postValue(Result.loading()) // custom loading state if you want
        }

        val call = apiInterface.stopStreamNew(map)
        call.enqueue(object : Callback<Map<String, String>> {
            override fun onResponse(
                call: Call<Map<String, String>>,
                response: Response<Map<String, String>>
            ) {
                ZEGOSDKManager.getInstance().logoutRoom(null)
                val body = response.body()
                Log.e("StreamViewModel", "stopStream: ${Gson().toJson(body)}")

                if (body != null) {
                    _stopStreamResult.postValue(body)
                } else {
                   // _stopStreamResult.postValue(Exception("Empty Response"))
                }
            }

            override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {
                //_stopStreamResult.postValue(Result.failure(t))
            }
        })
    }

    private val _streamDetails = MutableLiveData<StreamDetails>()
    val streamDetails: LiveData<StreamDetails> = _streamDetails

    fun fetchStreamDetails(userId: String, liveID: String) {
        apiInterfaceforProfile.getStreamDetails(userId, liveID).enqueue(object : Callback<StreamDetails> {
            override fun onResponse(call: Call<StreamDetails>, response: Response<StreamDetails>) {
                if (response.isSuccessful && response.body() != null) {
                    _streamDetails.postValue(response.body())
                } else {
                    //_streamDetails.postValue(Result.failure(Exception("API Error")))
                }
            }

            override fun onFailure(call: Call<StreamDetails>, t: Throwable) {
                //_streamDetails.postValue(Result.failure(t))
            }
        })
    }

    private val _streamInfo = MutableLiveData<com.cashgate.chobi.addon.livestream.external.model.StreamDetails>()
    val streamInfo: LiveData<com.cashgate.chobi.addon.livestream.external.model.StreamDetails> get() = _streamInfo

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    fun fetchStreamInfo(
        liveId: String,
        userType: String,
        pkLiveType: String
    ) {
        if (!NetworkReceiver.isConnected()) {
            _error.postValue("No Internet Connection")
            return
        }

        apiInterface.getStreamInfo(
            GetSet.getUserId(),
            liveId,
            userType,
            pkLiveType,
            liveId
        ).enqueue(object : Callback<com.cashgate.chobi.addon.livestream.external.model.StreamDetails> {



            override fun onResponse(
                call: Call<com.cashgate.chobi.addon.livestream.external.model.StreamDetails?>,
                response: Response<com.cashgate.chobi.addon.livestream.external.model.StreamDetails?>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    _streamInfo.postValue(response.body())
                } else {
                    _error.postValue("Invalid Response")
                }
            }

            override fun onFailure(call: Call<com.cashgate.chobi.addon.livestream.external.model.StreamDetails>, t: Throwable) {
                _error.postValue(t.localizedMessage ?: "Unknown Error")
            }
        })
    }


    fun getFreeGems(offset: Int) {
        if (NetworkReceiver.isConnected()) {
            val call = apiInterfaceforProfile.getGemsList(
                com.cashgate.chobi.model.GetSet.getUserId(),
                com.cashgate.chobi.utils.Constants.TAG_ANDROID,
                offset * limit,
                limit
            )

            call.enqueue(object : Callback<GemsStoreResponse> {
                override fun onResponse(
                    call: Call<GemsStoreResponse>,
                    response: Response<GemsStoreResponse>
                ) {
                    val list =
                        if (offset == 0) mutableListOf() else _gemsList.value ?: mutableListOf()

                    response.body()?.let { body ->
                        if (body.status == com.cashgate.chobi.utils.Constants.TAG_TRUE) {
                            if (offset == 0 && body.gemsList.size < 10) {
                                list.addAll(body.gemsList)

                                // Add banner
                                val bannerItem = GemsStoreResponse().GemsList().apply {
                                    viewType = VIEW_TYPE_BANNER
                                }
                                list.add(bannerItem)

                                _hasLoadMore.value = false
                            } else {
                                body.gemsList.forEachIndexed { index, gem ->
                                    list.add(gem)
                                    if ((index + 1) % 10 == 0) {
                                        val bannerItem = GemsStoreResponse().GemsList().apply {
                                            viewType = VIEW_TYPE_BANNER
                                        }
                                        list.add(bannerItem)
                                    }
                                }
                                _hasLoadMore.value = true
                            }
                        } else {
                            _hasLoadMore.value = false
                        }
                    }

                    _gemsList.value = list
                }

                override fun onFailure(call: Call<GemsStoreResponse>, t: Throwable) {
                    call.cancel()
                    if (currentPage != 0) currentPage--
                }
            })
        } else {
            if (currentPage != 0) currentPage--
        }
    }

    private val _itemListings = MutableLiveData<ItemListingResponse>()
    val itemListings: LiveData<ItemListingResponse> get() = _itemListings

    fun fetchItemListings() {
        if (NetworkReceiver.isConnected()) {
            apiInterfaceforProfile.getItemListings(com.cashgate.chobi.model.GetSet.getUserId()).enqueue(object : Callback<ItemListingResponse> {
                override fun onResponse(
                    call: Call<ItemListingResponse>,
                    response: Response<ItemListingResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        _itemListings.postValue(response.body())
                    }
                }

                override fun onFailure(call: Call<ItemListingResponse>, t: Throwable) {
                    // Handle failure if needed
                }
            })
        }
    }

    private val _purchaseResult = MutableLiveData<ItemListingResponse.PurchaseItemResponse?>()
    val purchaseResult: LiveData<ItemListingResponse.PurchaseItemResponse?> get() = _purchaseResult

    private val _recentlyPurchasedIds = mutableSetOf<String>()
    fun addRecentlyPurchased(itemId: String) { _recentlyPurchasedIds.add(itemId) }
    fun isRecentlyPurchased(itemId: String): Boolean = _recentlyPurchasedIds.contains(itemId)
    fun clearRecentlyPurchased() { _recentlyPurchasedIds.clear() }

    fun purchaseItem(itemId: String, coins: Int, type: String, duration: String, colorIndex: Int?) {
        if (NetworkReceiver.isConnected()) {
            val request = ItemListingResponse.PurchaseItemRequest(
                itemId = itemId,
                userId = com.cashgate.chobi.model.GetSet.getUserId(),
                coins = coins,
                type = type,
                duration = duration,
                colorIndex = colorIndex
            )
            Log.e("ApiCallViewModel", "purchaseItem:"+ Gson().toJson(request))
            apiInterfaceforProfile.purchaseItem(request).enqueue(object : Callback<ItemListingResponse.PurchaseItemResponse> {
                override fun onResponse(
                    call: Call<ItemListingResponse.PurchaseItemResponse>,
                    response: Response<ItemListingResponse.PurchaseItemResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()
                        if (body != null && "true" == body.status) {
                            addRecentlyPurchased(itemId)
                        }
                        _purchaseResult.postValue(body)
                    } else {
                        // Parse error body (e.g. 400 with {"status":"false","message":"Insufficient gems"})
                        var errorResponse: ItemListingResponse.PurchaseItemResponse? = null
                        try {
                            response.errorBody()?.string()?.let { errorJson ->
                                errorResponse = Gson().fromJson(errorJson, ItemListingResponse.PurchaseItemResponse::class.java)
                            }
                        } catch (e: Exception) {
                            Log.e("ApiCallViewModel", "purchaseItem errorBody parse: ${e.message}")
                        }
                        _purchaseResult.postValue(errorResponse ?: ItemListingResponse.PurchaseItemResponse("false", "Purchase failed!"))
                    }
                }

                override fun onFailure(call: Call<ItemListingResponse.PurchaseItemResponse>, t: Throwable) {
                    _purchaseResult.postValue(ItemListingResponse.PurchaseItemResponse("false", t.message ?: "Network error"))
                }
            })
        } else {
            _purchaseResult.postValue(null)
        }
    }

    fun resetPurchaseResult() {
        _purchaseResult.value = null
    }

    private val _purchasedItems = MutableLiveData<ItemListingResponse>()
    val purchasedItems: LiveData<ItemListingResponse> get() = _purchasedItems

    private val _selectResult = MutableLiveData<ItemListingResponse.SelectItemResponse?>()
    val selectResult: LiveData<ItemListingResponse.SelectItemResponse?> get() = _selectResult

    fun fetchPurchasedItems() {
        if (NetworkReceiver.isConnected()) {
            apiInterfaceforProfile.getPurchasedItems(com.cashgate.chobi.model.GetSet.getUserId()).enqueue(object : Callback<ItemListingResponse> {
                override fun onResponse(
                    call: Call<ItemListingResponse>,
                    response: Response<ItemListingResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        _purchasedItems.postValue(response.body())
                    }
                }

                override fun onFailure(call: Call<ItemListingResponse>, t: Throwable) {
                }
            })
        }
    }

    fun selectItem(itemId: String, type: String, colorIndex: Int? = null) {
        if (NetworkReceiver.isConnected()) {
            val request = ItemListingResponse.SelectItemRequest(
                itemId = itemId,
                userId = com.cashgate.chobi.model.GetSet.getUserId(),
                type = type,
                colorIndex = colorIndex
            )
            Log.e("ApiCallViewModel", "selectItem:"+ Gson().toJson(request))
            apiInterfaceforProfile.selectItem(request).enqueue(object : Callback<ItemListingResponse.SelectItemResponse> {
                override fun onResponse(
                    call: Call<ItemListingResponse.SelectItemResponse>,
                    response: Response<ItemListingResponse.SelectItemResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        _selectResult.postValue(response.body())
                    } else {
                        _selectResult.postValue(null)
                    }
                }

                override fun onFailure(call: Call<ItemListingResponse.SelectItemResponse>, t: Throwable) {
                    _selectResult.postValue(null)
                }
            })
        } else {
            _selectResult.postValue(null)
        }
    }

    fun resetSelectResult() {
        _selectResult.value = null
    }



}


class StreamViewModelFactory(
    private val apiInterface: ApiInterface,
    private val apiInterfaceforProfile: com.cashgate.chobi.utils.api.ApiInterface
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ApiCallViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ApiCallViewModel(apiInterface, apiInterfaceforProfile) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Failure(val throwable: Throwable) : Result<Nothing>()
    object Loading : Result<Nothing>()

    companion object {
        fun <T> success(data: T) = Success(data)
        fun failure(t: Throwable) = Failure(t)
        fun loading() = Loading
    }
}