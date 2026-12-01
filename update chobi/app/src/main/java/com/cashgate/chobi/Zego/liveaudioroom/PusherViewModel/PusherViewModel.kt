package com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.LocaleHelper
import com.cashgate.chobi.Zego.pkbattle.activity.PkLiveStreamingActivity
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.addon.livestream.external.utils.Constants
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.StreamDetails
import com.cashgate.chobi.utils.AdminData
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.pusher.client.Pusher
import com.pusher.client.PusherOptions
import com.pusher.client.channel.PrivateChannel
import com.pusher.client.channel.PrivateChannelEventListener
import com.pusher.client.channel.PusherEvent
import com.pusher.client.connection.ConnectionEventListener
import com.pusher.client.connection.ConnectionState
import com.pusher.client.connection.ConnectionStateChange
import com.pusher.client.util.HttpChannelAuthorizer
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.text.equals
/**
 * A generic class that holds a value and exposes whether it has been handled.
 * Includes a timestamp to allow handlers to discard "stale" events (e.g. received while backgrounded).
 */
class Event<out T>(private val content: T) {
    private val timestamp = System.currentTimeMillis()
    var hasBeenHandled = false
        private set

    /**
     * Returns the content and prevents its use again.
     */
    fun getContentIfNotHandled(): T? {
        return if (hasBeenHandled) {
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    /**
     * Returns the content only if it was received within the last [maxAgeMillis].
     */
    fun getContentIfFresh(maxAgeMillis: Long = 2000L): T? {
        val now = System.currentTimeMillis()
        return if (hasBeenHandled || (now - timestamp > maxAgeMillis)) {
            hasBeenHandled = true // Mark as handled if stale
            null
        } else {
            hasBeenHandled = true
            content
        }
    }

    /**
     * Returns the content, even if it's already been handled.
     */
    fun peekContent(): T = content

    fun getTimestamp(): Long = timestamp
}

class PusherViewModel(application: Application) : AndroidViewModel(application) {

    private val _connectionState = MutableLiveData<String>()
    val connectionState: LiveData<String> = _connectionState

    var TAG = "PusherViewModel"

    private val _privateEventsUserJoin = MutableLiveData<Event<HashMap<String?, String?>>>()
    val privateEventsUserJoin: LiveData<Event<HashMap<String?, String?>>> = _privateEventsUserJoin

    private val _giftInfo = MutableLiveData<Event<GiftInfo>>()
    val giftInfo: LiveData<Event<GiftInfo>> get() = _giftInfo

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage

    private val _privateEventsComment = MutableLiveData<Event<HashMap<String?, String?>>>()
    val privateEventsComment: LiveData<Event<HashMap<String?, String?>>> = _privateEventsComment

    private val _entranceEffectInfo = MutableLiveData<Event<String>>()
    val entranceEffectInfo: LiveData<Event<String>> get() = _entranceEffectInfo

    private val _privateEventsEnd = MutableLiveData<Event<String>>()
    val privateEventsEnd:LiveData<Event<String>> = _privateEventsEnd

    private val _cohost_rejected = MutableLiveData<Event<String>>()
    val cohost_rejected:LiveData<Event<String>> = _cohost_rejected

    private lateinit var pusher: Pusher

    var  isUserJoined = false

    private val _streamDetails = MutableLiveData<StreamDetails?>()
    val streamDetailsViewersInfo: LiveData<StreamDetails?> = _streamDetails

    private val _updated_gem = MutableLiveData<String?>()
    val updated_gem: LiveData<String?> = _updated_gem

    private val _bloack = MutableLiveData<Event<String?>>()
    val bloack: LiveData<Event<String?>> = _bloack

    private lateinit var pusherService: PkLiveStreamingActivity.PusherService
    private var privateChannel: PrivateChannel? = null
    private var privateUserChannel: PrivateChannel? = null


    private val _cohostRequestResult = MutableLiveData<MutableList<CohostRequest>>(mutableListOf())
    val cohostRequestResult: LiveData<MutableList<CohostRequest>> = _cohostRequestResult

    private val _coHostAccepted = MutableLiveData<Event<CoHostAccepted>>()
    val coHostAccepted: LiveData<Event<CoHostAccepted>> = _coHostAccepted

    private val _galaxyArrayLiveData = MutableLiveData<Event<JSONArray>>()
    val galaxyArrayLiveData: LiveData<Event<JSONArray>> get() = _galaxyArrayLiveData
    // Internal JSON array to hold data
    private var galaxyArray = JSONArray()


    fun initPusher() {
        val context = getApplication<Application>().applicationContext

        val channelAuthorizer = HttpChannelAuthorizer(Constants.PUSHER_AUTH_URL)

        val options = PusherOptions()
            .setCluster("ap2")
            .setChannelAuthorizer(channelAuthorizer)

        pusher = Pusher(Constants.PUSHER_KEY, options)

        val httpClient = OkHttpClient.Builder()
            .addNetworkInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .addNetworkInterceptor { chain ->
                val original: Request = chain.request()
                val request = original.newBuilder()
                    .addHeader(com.cashgate.chobi.utils.Constants.TAG_AUTHORIZATION, GetSet.getAuthToken() ?: "")
                    .addHeader("Connection", "close")
                    .addHeader(Constants.TAG_USER_ID, GetSet.getUserId() ?: "")
                    .build()

                Timber.tag("PusherVM").i("AuthToken: %s", GetSet.getAuthToken())
                chain.proceed(request)
            }
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(Constants.PUSHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(httpClient)
            .build()

        pusherService = retrofit.create(PkLiveStreamingActivity.PusherService::class.java)

        connectPusher()
    }




    private fun connectPusher() {
        pusher.connect(object : ConnectionEventListener {
            override fun onConnectionStateChange(change: ConnectionStateChange) {
                _connectionState.postValue(change.currentState.name)
            }

            override fun onError(message: String?, code: String?, e: Exception?) {
                _errorMessage.postValue("Error: $code ::: $message ::: $e")
            }
        }, ConnectionState.ALL)
    }



    /** 🔹 Subscribe to a private channel */
    fun subscribePrivateChannel(liveID: String, isHost: Boolean, publisherName: String? , type : String?) {
        privateChannel = pusher.subscribePrivate("private-$liveID", object : PrivateChannelEventListener {
            override fun onEvent(event: com.pusher.client.channel.PusherEvent?) {
                Log.i("Pusher", "Received event: ${event?.data}")
                // _privateEvents.postValue(event?.data)
            }

            override fun onAuthenticationFailure(message: String?, e: Exception?) {
                Log.e("Pusher", "Authentication failure: $message ::: $e")
                _errorMessage.postValue("Auth failure: $message")
            }

            override fun onSubscriptionSucceeded(channelName: String?) {
                Log.i("PusherVM", "Subscribed to private channel: $channelName")
                val currentLanguage = Locale.getDefault().language
                val localizedContext = LocaleHelper.getLocalizedContext(getApplication(), currentLanguage)
                val welcomeMessage = localizedContext.getString(R.string.live_welcome_msg)

                // Example: expose a welcome event
                val map: HashMap<String?, String?> = hashMapOf(
                    Constants.TAG_USER_ID to (GetSet.getUserId() ?: ""),
                    Constants.TAG_USER_NAME to "Chobi",
                    Constants.TAG_USER_IMAGE to "",
                    Constants.TAG_MESSAGE to welcomeMessage,
                    Constants.TAG_TYPE to "welcome",
                    Constants.TAG_VISIBILITY to Constants.TAG_TRUE
                )
                _privateEventsComment.postValue(Event(map))

                if (!isHost) {
                    // TODO: Call your methods here e.g. subscribeStream(), sendUserJoined()
                    if(type.equals("games")){
                        subscribeStreamScreenshare(liveID,publisherName!!)
                    }else{
                        subscribeStream(liveID,publisherName!!)
                    }
                    sendUserJoined(liveID , type!!)
                }
            }
        })

        // Own user bind channel
        privateUserChannel = pusher.subscribePrivate(
            "private-${GetSet.getUserId()}",
            object : PrivateChannelEventListener {
                override fun onEvent(event: PusherEvent) {
                    Log.i("Pusher", "Received event: ${event.data}")
                }

                override fun onAuthenticationFailure(message: String?, e: Exception?) {
                    Log.e("Pusher", "Authentication failure: $message")
                    e?.printStackTrace()
                }

                override fun onSubscriptionSucceeded(channelName: String?) {
                    Log.i(TAG, "Subscribed to private channel: $channelName")
                }
            }
        )



        privateChannel?.bind("live_announcement", object : PrivateChannelEventListener {
            override fun onAuthenticationFailure(message: String?, e: Exception?) {
                Log.e(TAG, "pusher live_announcement onAuthenticationFailure: $message ::: ${e?.message}")
            }

            override fun onSubscriptionSucceeded(channelName: String?) {
                Log.e(TAG, "pusher live_announcement onSubscriptionSucceeded: $channelName")
            }

            override fun onEvent(event: PusherEvent?) {
                // Log.e(TAG_ZEGO_PUSHER, "pusher live_announcement onEvent: ${event?.data}")

                try {
                    val data = JSONObject(event?.data ?: return)
                    val type = data.optString("type")

                    when (type) {
                        "galaxy_gift" -> {
                            val giftCount = data.optInt("gift_count")
                            repeat(giftCount) {
                                galaxyArray.put(data)
                            }
                        }
                        else -> galaxyArray.put(data)
                    }

                    // ✅ Notify observers about the new array
                    _galaxyArrayLiveData.postValue(Event(galaxyArray))

                    // ✅ Clear local array to avoid indefinite growth and duplicate reprocessing
                    galaxyArray = JSONArray()


                } catch (e: JSONException) {
                    Log.e(TAG, "pusher galaxyGift onEvent error: ${e.message}")
                    e.printStackTrace()
                }
            }
        })

        privateChannel?.bind("msgReceived", object : PrivateChannelEventListener {
            override fun onAuthenticationFailure(message: String?, e: Exception?) {
                // Handle auth failure if needed
            }

            override fun onSubscriptionSucceeded(channelName: String?) {
                // Handle subscription success if needed
            }

            override fun onEvent(event: PusherEvent?) {
                val eventData = event?.data
                Log.i(TAG, "Received event:2 ${event?.data}")
                try {
                    Log.i(TAG, "Received event:2 ${event?.data}")
                    val data = JSONObject(eventData ?: return)
                    Log.e(TAG, "Pusher MsgReceived: onEvent :  ${event?.data}")

                    if (data.has("entrance_effect")) {
                        val effectWrapper = data.getJSONObject("entrance_effect")
                        val effectUrl = effectWrapper.optString("entrance_effect_id")
                        _entranceEffectInfo.postValue(Event(effectUrl))
                    }

                    val msgData = data.optJSONObject("msg_data")
                    val type = data.optString(Constants.TAG_TYPE)
                        .ifEmpty { msgData?.optString(Constants.TAG_TYPE).orEmpty() }
                    val streamName = data.optString(Constants.TAG_STREAM_NAME)
                        .ifEmpty { msgData?.optString(Constants.TAG_STREAM_NAME).orEmpty() }

                    when (type) {
                        // Same shape as socket PK flow: fields may live under msg_data
                        StreamConstants.TAG_STREAM_JOINED -> {
                            val payload = msgData ?: data
                            val streamJoined = payload.optString(Constants.TAG_STREAM_NAME)
                                .ifEmpty { data.optString(Constants.TAG_STREAM_NAME) }
                                .trim()
                            val liveTrimmed = liveID.trim()
                            if (streamJoined.isEmpty() || streamJoined == liveTrimmed) {
                                fun field(key: String): String {
                                    val v = payload.optString(key)
                                    return if (v.isNotEmpty()) v else data.optString(key)
                                }
                                val userName = field(Constants.TAG_USER_NAME)
                                    .ifEmpty { field("username") }
                                    .ifEmpty { field("display_name") }
                                    .ifEmpty { field(Constants.TAG_NAME) }
                                val userImage = field(Constants.TAG_USER_IMAGE)
                                    .ifEmpty { field("profile_image") }
                                    .ifEmpty { field("profile_pic") }
                                val map = HashMap<String?, String?>()
                                map[Constants.TAG_USER_ID] = field(Constants.TAG_USER_ID)
                                map[Constants.TAG_USER_NAME] = userName
                              //  map[Constants.TAG_USER_IMAGE] = userImage
                                map[Constants.TAG_MESSAGE] = field(Constants.TAG_MESSAGE)
                                map[Constants.TAG_TYPE] = field(Constants.TAG_TYPE)
                                    .ifEmpty { StreamConstants.TAG_STREAM_JOINED }
                                map["verified_user"] = field("verified_user")
                                map["user_level"] = field("user_level")
                                map["last_gifted_date"] = field("last_gifted_date")
                                map["text_color"] = field("text_color")
                                Log.i("Pushernew", "Received event: ${liveID}")
                                Log.e(TAG, "onEvent_joined: $map raw=${event?.data}")
                                _privateEventsUserJoin.postValue(Event(map))
                            }
                        }

                        Constants.TAG_TEXT->{
                            val map = HashMap<String?, String?>().apply {
                                put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID))
                                put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME))
                                put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE))
                                put(Constants.TAG_MESSAGE, data.optString(Constants.TAG_MESSAGE))
                                put(Constants.TAG_TYPE, Constants.TAG_TEXT)
                                put("user_level", data.optString("user_level"))
                                put("text_color", data.optString("text_color"))
                                Log.d(TAG, "runnnn: ${data.optString("text_color")}")
                                put("last_gifted_date", data.optString("last_gifted_date"))
                                put(Constants.TAG_VISIBILITY, Constants.TAG_TRUE)
                                put("verified_user", data.optString("verified_user"))
                                put("crown_url", data.optString("crown_url"))
                            }
                            if (!data.optString(Constants.TAG_USER_ID).equals(GetSet.getUserId(), ignoreCase = true)) {
                                _privateEventsComment.postValue(Event(map))
                            }
                        }

                        Constants.TAG_GIFT -> {
                            val map = HashMap<String?, String?>().apply {
                                put(Constants.TAG_USER_IMAGE, data.optString(Constants.TAG_USER_IMAGE))
                                put(Constants.TAG_USER_ID, data.optString(Constants.TAG_USER_ID))
                                put(Constants.TAG_USER_NAME, data.optString(Constants.TAG_USER_NAME))
                                put(StreamConstants.TAG_STREAM_NAME, streamName)
                                put(Constants.TAG_GIFT_TITLE, data.optString(Constants.TAG_GIFT_TITLE))
                                put(Constants.TAG_GIFT_ICON, data.optString(Constants.TAG_GIFT_ICON))
                                put(Constants.TAG_TYPE, data.optString(Constants.TAG_TYPE))
                                put("selected_user_name", data.optString("receiver_name"))
                                put(Constants.TAG_GIFT_TO, data.optString(Constants.TAG_GIFT_TO))
                                put("gift_totalearning", "${data.optString("gift_totalearning")}")
                                put("gift_count", data.optString("gift_count"))
                                put("verified_user", data.optString("verified_user"))
                                put("user_level", data.optString("user_level"))
                                put("text_color", data.optString("text_color"))
                                Log.d(TAG, "run_textColor: ${data.optString("text_color")}")
                                put("last_gifted_date", data.optString("last_gifted_date"))
                                put("crown_url", data.optString("crown_url"))
                            }
                            _privateEventsComment.postValue(Event(map))
                            val iconType = data.optString("icon_type")
                            val tcount = data.optString("gift_count").toInt()
                            Log.e(TAG, "onEvent: "+map)
                            _giftInfo.postValue(Event(GiftInfo(iconType, tcount,data)))
                        }
                        "livestopstream"->{
                            val host_id = data.getString("host_id")
                            _privateEventsEnd.postValue(Event(host_id))

                        }

                        "audio_room"->{
                            val response_type = data.getString("response_type")
                            Log.e(TAG, "onEvent: "+response_type)
                            when (response_type) {
                                "leave" ->{
                                    val user_id = data.getString("user_id")
                                    _privateEventsEnd.postValue(Event(user_id))
                                }
                                "user_removes"->{
                                    Log.e(TAG, "onEvent: "+response_type)
                                    val gson = Gson()
                                    val cohostRequest = gson.fromJson(data.toString(), CoHostAccepted::class.java)
                                    Log.e(TAG, "onEvent:2 " + cohostRequest)
                                    _coHostAccepted.postValue(Event(cohostRequest))
                                }
                            }
                        }
                        "games"->{
                            val response_type = data.getString("response_type")
                            Log.e(TAG, "onEvent: "+response_type)
                            when (response_type) {
                                "leave" ->{
                                    val user_id = data.getString("user_id")
                                    _privateEventsEnd.postValue(Event(user_id))
                                }
                                "user_removes"->{
                                    Log.e(TAG, "onEvent: "+response_type)
                                    val gson = Gson()
                                    val cohostRequest = gson.fromJson(data.toString(), CoHostAccepted::class.java)
                                    Log.e(TAG, "onEvent:2 " + cohostRequest)
                                    _coHostAccepted.postValue(Event(cohostRequest))
                                }
                            }
                        }
                    }

                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
        })




        privateUserChannel?.bind("msgReceived",object : PrivateChannelEventListener{

            override fun onAuthenticationFailure(message: String?, e: Exception?) {
                Log.e(TAG, "Authentication failure: $message ::: $e")
                _errorMessage.postValue("Auth failure: $message")
            }

            override fun onEvent(event: PusherEvent?) {
                Log.i(TAG, "Received event: ${event?.data}")
                val eventData = event?.getData()
                try {
                    val data = JSONObject(eventData)
                    val type = data.getString("type")
                    val streamName = data.optString(Constants.TAG_STREAM_NAME)
                    Log.e(TAG, "onEvent: "+streamName )
                    Log.e(TAG, "onEvent: "+liveID )

                    if (streamName.equals(liveID)) {
                        when (type) {
                            "audio_room"->{
                                // Convert JSONObject → CohostRequest
                                val type = data.getString("response_type")
                                val gson = Gson()
                                if(type.equals("cohost_request")) {
                                    val cohostRequest = gson.fromJson(data.toString(), CohostRequest::class.java)
                                    Log.e(TAG, "onEvent: " + cohostRequest)
                                    addCohostRequest(cohostRequest)
                                }else{
                                    val cohostRequest = gson.fromJson(data.toString(), CoHostAccepted::class.java)
                                    Log.e(TAG, "onEvent:2 " + cohostRequest)
                                    _coHostAccepted.postValue(Event(cohostRequest))
                                }
                            }

                            "games"->{
                                // Convert JSONObject → CohostRequest
                                val type = data.getString("response_type")
                                val gson = Gson()
                                if(type.equals("cohost_request")) {
                                    val cohostRequest = gson.fromJson(data.toString(), CohostRequest::class.java)
                                    Log.e(TAG, "onEvent: " + cohostRequest)
                                    addCohostRequest(cohostRequest)
                                }else{
                                    val cohostRequest = gson.fromJson(data.toString(), CoHostAccepted::class.java)
                                    Log.e(TAG, "onEvent:2 " + cohostRequest)
                                    _coHostAccepted.postValue(Event(cohostRequest))
                                }
                            }
                        }
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }

            }

            override fun onSubscriptionSucceeded(channelName: String?) {

            }
        })

        privateChannel?.bind("viewersinfo",object : PrivateChannelEventListener{
            override fun onAuthenticationFailure(message: String?, e: java.lang.Exception?) {}

            override fun onSubscriptionSucceeded(channelName: String?) {}

            override fun onEvent(event: PusherEvent?) {
                var data: JSONObject? = null
                try {
                    data = JSONObject(event?.data)
                    val gson = Gson()
                    val tempDetails: StreamDetails = gson.fromJson(data.toString(), StreamDetails::class.java)
                    Log.e(TAG, "run: :::::::::_viewersinfo::: ${Gson().toJson(tempDetails)}")
                    Log.e(TAG, "run: :::::::::_viewersinfo::: ${ tempDetails.streamName}")
                    Log.e(TAG, "run: :::::::::_viewersinfo::: ${ liveID}")
                    val targetStreamId = tempDetails.streamName
                    if (targetStreamId != null && targetStreamId == liveID) {
                        _streamDetails.postValue(tempDetails)
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

        })

        privateUserChannel?.bind("blockuser", object : PrivateChannelEventListener {
            override fun onAuthenticationFailure(message: String, e: Exception?) {}
            override fun onSubscriptionSucceeded(channelName: String) {}
            override fun onEvent(event: PusherEvent) {
                try {
                    val data = JSONObject(event.data)
                    // Post the UI work to main thread after 3 seconds instead of blocking
                    Handler(Looper.getMainLooper()).postDelayed({
                        // If this is inside an Activity use:
                        if(type.equals("games")){
                            unSubscribeStreamScreenShare(com.cashgate.chobi.model.GetSet.getUserId(),liveID)
                        }else{
                            unSubscribeStream(com.cashgate.chobi.model.GetSet.getUserId(),liveID)
                        }
                        _bloack.postValue(Event(""))
                    }, 100L)
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
        })



        privateChannel?.bind("updated_gem", object : PrivateChannelEventListener {
            override fun onAuthenticationFailure(message: String?, e: java.lang.Exception?) {
                Log.e(TAG, "onAuthenticationFailure: :::::::::: $message")
                e?.printStackTrace()
            }

            override fun onSubscriptionSucceeded(channelName: String?) {
                Log.e(TAG, "onSubscriptionSucceeded: :::::::::: $channelName")
            }

            override fun onEvent(event: PusherEvent?) {
                Log.e(TAG, "Pusher::onEvent::updated_gem::: ${event?.data}")
                _updated_gem.postValue(event?.data)
            }
        })
    }
    private fun getStreamInfo(from: String, streamName: String) {
        val jsonObject = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$from")
            addProperty(Constants.TAG_USER_ID, GetSet.getUserId())
            addProperty(Constants.TAG_USER_NAME, GetSet.getUserName())
            addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage())
            addProperty(StreamConstants.TAG_STREAM_NAME, streamName)
            addProperty("from", if (from == "initial") "" else from)
        }

        Log.e(TAG, "pusher streaminfo param: $jsonObject")

        pusherService.getstreamInfo(jsonObject)
            .enqueue(object : Callback<HashMap<String, String>> {
                override fun onResponse(
                    call: Call<HashMap<String, String>>,
                    response: Response<HashMap<String, String>>
                ) {
                    Log.e(TAG, "pusher streaminfo onResponse: ${response.body()}")
                }

                override fun onFailure(
                    call: Call<HashMap<String, String>>,
                    t: Throwable
                ) {
                    Log.e(TAG, "pusher streaminfo failure: $t")
                }
            })

    }


    fun addCohostRequest(newRequest: CohostRequest) {
        val currentList = _cohostRequestResult.value ?: mutableListOf()
        currentList.add(newRequest)
        _cohostRequestResult.postValue(currentList)
    }

    private fun sendUserJoined(liveID: String , type : String) {
        if (isUserJoined) return

        val jsonObject = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$liveID")
            addProperty(Constants.TAG_TYPE, StreamConstants.TAG_STREAM_JOINED)
            addProperty(Constants.TAG_USER_ID, GetSet.getUserId())
            addProperty(Constants.TAG_USER_NAME, GetSet.getName())
            addProperty(Constants.TAG_USER_IMAGE, GetSet.getUserImage())
            addProperty(StreamConstants.TAG_STREAM_NAME, liveID)
            addProperty(StreamConstants.TAG_TIME, "")
            addProperty("verified_user", GetSet.getVerified_user())
            addProperty("version_type", true);
            if(type.equals("games")){
                addProperty("live_type", "single")
            }else{
                addProperty("live_type", "Audio")
            }
            addProperty("text_color",GetSet.getTextcolor());

            if (!GetSet.isHide_my_level()) {
                addProperty("user_level", GetSet.getLevel().toString())
            } else {
                addProperty("user_level", "-1")
            }
            addProperty("last_gifted_date", GetSet.getLast_gifted_date())
            addProperty("text_color", GetSet.getTextcolor())
        }

        Log.e(TAG, "sendUserJoined: "+jsonObject)

        pusherService.sendMessagePusher(jsonObject)
            .enqueue(object : Callback<HashMap<String, String>> {
                override fun onResponse(
                    call: Call<HashMap<String, String>>,
                    response: Response<HashMap<String, String>>
                ) {
                    isUserJoined = true
                }

                override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                    // Log.e(TAG, "pusher sendUserJoined failure: $t")
                }
            })
    }



    fun sendChat(followType: String, username: String?, publisherName: String, liveID: String, hostId: String,message: String ,crown_url : String) {
        val jsonObject = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$liveID")
            addProperty(Constants.TAG_USER_ID, GetSet.getUserId())
            addProperty(Constants.TAG_USER_NAME, username)
            addProperty(Constants.TAG_USER_IMAGE, GetSet.getUserImage())
            addProperty(StreamConstants.TAG_STREAM_NAME, liveID)
            addProperty(
                "user_level",
                if (!GetSet.isHide_my_level()) GetSet.getLevel().toString() else "-1"
            )
            addProperty("last_gifted_date", GetSet.getLast_gifted_date())
            addProperty("host_id", hostId)
            addProperty("verified_user", GetSet.getVerified_user())
            addProperty("text_color", GetSet.getTextcolor())
            addProperty("crown_url", crown_url)
        }

        val followedUserName = if (followType.equals("follow", ignoreCase = true) && username != null) {
            username
        } else {
            publisherName
        }


        if (followType.equals("follow", ignoreCase = true)) {
            jsonObject.addProperty(Constants.TAG_TYPE, followType)
            jsonObject.addProperty(Constants.TAG_MESSAGE, "${GetSet.getUserName()} followed $followedUserName")
        } else {
            jsonObject.addProperty(Constants.TAG_TYPE, Constants.TAG_TEXT)
            jsonObject.addProperty(Constants.TAG_MESSAGE, message)
        }

        // Create a Kotlin mutable map for local use / adding to UI
        val map: HashMap<String?, String?> = hashMapOf(
            Constants.TAG_USER_ID to GetSet.getUserId(),
            Constants.TAG_USER_NAME to username!!,
            Constants.TAG_USER_IMAGE to GetSet.getUserImage(),
            "text_color" to GetSet.getTextcolor(),
            "last_gifted_date" to GetSet.getLast_gifted_date(),
            StreamConstants.TAG_STREAM_NAME to liveID,
            Constants.TAG_MESSAGE to if (followType.equals("follow", true)) "${GetSet.getUserName()} followed $followedUserName" else message,
            Constants.TAG_TYPE to if (followType.equals("follow", true)) followType else Constants.TAG_TEXT,
            "verified_user" to GetSet.getVerified_user(),
            "crown_url" to crown_url,
            "user_level" to if (!GetSet.isHide_my_level()) GetSet.getLevel().toString() else "-1"
        )


        Log.e(TAG, "sendChat: "+map )

        // Call via ViewModel (assuming pusherService is inside PusherViewModel)
        pusherService.sendMessagePusher(jsonObject).enqueue(object : retrofit2.Callback<HashMap<String, String>> {
            override fun onResponse(
                call: retrofit2.Call<HashMap<String, String>>,
                response: retrofit2.Response<HashMap<String, String>>
            ) {
                if (response.isSuccessful && response.body() != null) {
                    val responseMap = response.body()!!
                    val status = responseMap["status"]
                    val message = responseMap["message"]

                    if (status.equals("true", true)) {
                        // Log.d(TAG, "Comment allowed")
                        _privateEventsComment.postValue(Event(map))
                    } else {
                        //Log.w(TAG, "Comment blocked: $message")
                    }
                } else {
                    //Log.e(TAG, "pusher sendChat: response unsuccessful or empty")
                }
            }

            override fun onFailure(call: retrofit2.Call<HashMap<String, String>>, t: Throwable) {
                //Log.e(TAG, "pusher sendChat failure: $t")
            }
        })
    }

    fun subscribeStream(liveID: String, publisherName: String) {
        val jsonObject = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$liveID")
            addProperty("text_color", com.cashgate.chobi.model.GetSet.getTextcolor())
        }

        jsonObject.addProperty(Constants.USER_TYPE, "viewer")
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID)



        jsonObject.addProperty(
            "opponent_channel_name",
            if (ZEGOLiveStreamingManager.getInstance().pkBattleInfo != null)
                "private-"
            else ""
        )

        jsonObject.addProperty(
            "live_type",
            if (ZEGOLiveStreamingManager.getInstance().pkBattleInfo != null)
                "Audio"
            else ""
        )

        ZEGOLiveStreamingManager.getInstance().pkBattleInfo?.let {
            if (it.pkAcceptedUsersList.size == 3) {
                jsonObject.addProperty("host_count", "3")
            }
        }

        jsonObject.addProperty(
            "opponent_stream_name",
            if (ZEGOLiveStreamingManager.getInstance().pkBattleInfo != null)
                ""
            else ""
        )
        jsonObject.addProperty(Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId())
        jsonObject.addProperty("publisher_name", publisherName)
        jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getName())
        jsonObject.addProperty(
            Constants.TAG_USER_IMAGE,
            GetSet.getUserImage().replace(AdminData.mediaURL, "")
        )
        pusherService.subscribeStream(jsonObject)
            .enqueue(object : Callback<HashMap<String, String>> {
                override fun onResponse(
                    call: Call<HashMap<String, String>>,
                    response: Response<HashMap<String, String>>
                ) {
                    //Log.e(TAG, "pusher subscribe onResponse: ${response.body()}")
                }

                override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                    // Log.e(TAG, "pusher subscribe failure: $t")
                }
            })

    }


    fun subscribeStreamScreenshare(liveID: String, publisherName: String) {
        val jsonObject = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$liveID")
            addProperty("text_color", com.cashgate.chobi.model.GetSet.getTextcolor())
        }

        jsonObject.addProperty(Constants.USER_TYPE, "viewer")
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID)



        jsonObject.addProperty(
            "opponent_channel_name",
            if (ZEGOLiveStreamingManager.getInstance().pkBattleInfo != null)
                "private-"
            else ""
        )

        jsonObject.addProperty(
            "live_type",
            if (ZEGOLiveStreamingManager.getInstance().pkBattleInfo != null)
                "single"
            else ""
        )

        ZEGOLiveStreamingManager.getInstance().pkBattleInfo?.let {
            if (it.pkAcceptedUsersList.size == 3) {
                jsonObject.addProperty("host_count", "3")
            }
        }

        jsonObject.addProperty(
            "opponent_stream_name",
            if (ZEGOLiveStreamingManager.getInstance().pkBattleInfo != null)
                ""
            else ""
        )
        jsonObject.addProperty(Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId())
        jsonObject.addProperty("publisher_name", publisherName)
        jsonObject.addProperty(Constants.TAG_USER_NAME, GetSet.getName())
        jsonObject.addProperty(
            Constants.TAG_USER_IMAGE,
            GetSet.getUserImage().replace(AdminData.mediaURL, "")
        )
        pusherService.subscribeStream(jsonObject)
            .enqueue(object : Callback<HashMap<String, String>> {
                override fun onResponse(
                    call: Call<HashMap<String, String>>,
                    response: Response<HashMap<String, String>>
                ) {
                     Log.e(TAG, "pusher subscribe onResponse: " + response.body());
                    //Log.e(TAG, "pusher subscribe onResponse: ${response.body()}")
                }

                override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                    // Log.e(TAG, "pusher subscribe failure: $t")
                }
            })

    }

    fun sendGiftPusher(
        giftPosition: Int,
        touchCount: Int,
        totalPrice: Int,
        selectedUserIdForGift: String,
        selectedUserNameForGift: String,
        hostId: String,
        otherUserID: String,
        battleID: String,
        iconType: String,
        svgaFile: String,
        htmlVideoFile: String,
        htmlAudioFile: String,
        pkGift: String,
        selectedTextColor: String?,
        type: String,
        username: String?,
        crown_url: String
    ) {
        var isViewerGift = false
        val gift = AdminData.live_giftList[giftPosition]
        val eventData = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty(Constants.TAG_GIFT_FROM, GetSet.getUserId())
            addProperty(Constants.TAG_GIFT_TO, selectedUserIdForGift)
            addProperty("host_id", hostId)
            addProperty("stream_name", battleID)
            addProperty(Constants.TAG_GEMS_COUNT, totalPrice)
            addProperty(Constants.TAG_GIFT_ID, gift.giftId)
            addProperty("gift_count", touchCount)
            addProperty("battle_id", "")
            addProperty("gems_earnings", totalPrice)
            addProperty(Constants.TAG_GIFT_TITLE, gift.giftTitle)
            addProperty(Constants.TAG_GIFT_ICON, gift.giftIcon)
            addProperty("pk_gift", "0")
            addProperty("verified_user", GetSet.getVerified_user())
            addProperty("text_color", GetSet.getTextcolor())
            addProperty("user_level", if (!GetSet.isHide_my_level()) GetSet.getLevel().toString() else "-1")
            addProperty("channel_name", "private-$battleID")
            addProperty("last_gifted_date", GetSet.getLast_gifted_date())
            addProperty("live_type", "audio_room")
            addProperty("icon_type", gift.iconType)
            addProperty(Constants.TAG_TYPE, Constants.TAG_GIFT)
            addProperty(
                "opponent_channel_name", "private-"
            )
            addProperty("gift_totalearning", 1)
            addProperty("crown_url", crown_url)
            addProperty(
                "gift_to_user_type",
                when {
                    hostId.equals(selectedUserIdForGift, ignoreCase = true) -> "host"
                    ZEGOLiveStreamingManager.getInstance().isCoHost(selectedUserIdForGift) -> "cohost"
                    else -> {
                        isViewerGift = true
                        "viewer"
                    }
                }
            )

            addProperty(Constants.TAG_USER_ID, GetSet.getUserId())
            addProperty(Constants.TAG_USER_NAME, username)
            addProperty(Constants.TAG_USER_IMAGE, GetSet.getUserImage())
            addProperty("receiver_name", selectedUserNameForGift)
            addProperty("svgatype_url", "")

            when (iconType) {
                "svga" -> addProperty("svgatype_url", svgaFile)
                "html" -> {
                    addProperty("gft_html_icon", htmlVideoFile)
                    addProperty("gft_html_wav", htmlAudioFile)
                }
                else -> {
                    addProperty("gft_mp4_url", htmlVideoFile)
                    addProperty("giftdirection", htmlAudioFile)
                }
            }
        }

        Log.e(TAG, "Pusher sendGift onEvent" + pusher.getConnection().getSocketId() + ":::::" + gift.getGiftIcon() + " ::::: " + eventData)

        pusherService.sendGiftPusher(eventData).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                if (!isViewerGift) {
                    // TODO: handle battleBoostGemsPusher logic
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                Log.e(TAG, "sendGiftPusher failure: ${t.message}")
            }
        })
    }


    //Screenshare Games
    fun sendGiftPusherScreenShare(
        giftPosition: Int,
        touchCount: Int,
        totalPrice: Int,
        selectedUserIdForGift: String,
        selectedUserNameForGift: String,
        hostId: String,
        otherUserID: String,
        battleID: String,
        iconType: String,
        svgaFile: String,
        htmlVideoFile: String,
        htmlAudioFile: String,
        pkGift: String,
        selectedTextColor: String?,
        type: String,
        username: String?,
        crown_url: String
    ) {
        var isViewerGift = false
        val gift = AdminData.live_giftList[giftPosition]
        val eventData = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty(Constants.TAG_GIFT_FROM, GetSet.getUserId())
            addProperty(Constants.TAG_GIFT_TO, selectedUserIdForGift)
            addProperty("host_id", hostId)
            addProperty("stream_name", battleID)
            addProperty(Constants.TAG_GEMS_COUNT, totalPrice)
            addProperty(Constants.TAG_GIFT_ID, gift.giftId)
            addProperty("gift_count", touchCount)
            addProperty("battle_id", "")
            addProperty("gems_earnings", totalPrice)
            addProperty(Constants.TAG_GIFT_TITLE, gift.giftTitle)
            addProperty(Constants.TAG_GIFT_ICON, gift.giftIcon)
            addProperty("pk_gift", "0")
            addProperty("verified_user", GetSet.getVerified_user())
            addProperty("text_color", GetSet.getTextcolor())
            addProperty("user_level", if (!GetSet.isHide_my_level()) GetSet.getLevel().toString() else "-1")
            addProperty("channel_name", "private-$battleID")
            addProperty("last_gifted_date", GetSet.getLast_gifted_date())
            addProperty("live_type", "single")
            addProperty("icon_type", gift.iconType)
            addProperty(Constants.TAG_TYPE, Constants.TAG_GIFT)
            addProperty(
                "opponent_channel_name", "private-"
            )
            addProperty("gift_totalearning", 1)
            addProperty("crown_url", crown_url)
            addProperty(
                "gift_to_user_type",
                when {
                    hostId.equals(selectedUserIdForGift, ignoreCase = true) -> "host"
                    ZEGOLiveStreamingManager.getInstance().isCoHost(selectedUserIdForGift) -> "cohost"
                    else -> {
                        isViewerGift = true
                        "viewer"
                    }
                }
            )

            addProperty(Constants.TAG_USER_ID, GetSet.getUserId())
            addProperty(Constants.TAG_USER_NAME, username)
            addProperty(Constants.TAG_USER_IMAGE, GetSet.getUserImage())
            addProperty("receiver_name", selectedUserNameForGift)
            addProperty("svgatype_url", "")

            when (iconType) {
                "svga" -> addProperty("svgatype_url", svgaFile)
                "html" -> {
                    addProperty("gft_html_icon", htmlVideoFile)
                    addProperty("gft_html_wav", htmlAudioFile)
                }
                else -> {
                    addProperty("gft_mp4_url", htmlVideoFile)
                    addProperty("giftdirection", htmlAudioFile)
                }
            }
        }

        Log.e(TAG, "Pusher sendGift onEvent" + pusher.getConnection().getSocketId() + ":::::" + gift.getGiftIcon() + " ::::: " + eventData)

        pusherService.sendGiftPusher(eventData).enqueue(object : Callback<JsonObject> {
            override fun onResponse(call: Call<JsonObject>, response: Response<JsonObject>) {
                if (!isViewerGift) {
                    // TODO: handle battleBoostGemsPusher logic
                }
            }

            override fun onFailure(call: Call<JsonObject>, t: Throwable) {
                Log.e(TAG, "sendGiftPusher failure: ${t.message}")
            }
        })
    }

    fun livestopstream(hostId: String, liveID: String) {
        val jsonObject = JsonObject()
        try {
            val socketId = pusher.connection.socketId
            jsonObject.addProperty("socket_id", socketId)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting socket ID", e)
            return // Abort if socket ID is not available
        }

        jsonObject.addProperty("channel_name", "private-$liveID")
        jsonObject.addProperty(Constants.TAG_TYPE, "livestopstream")
        jsonObject.addProperty(Constants.TAG_USER_ID, com.cashgate.chobi.model.GetSet.getUserId())
        jsonObject.addProperty(Constants.TAG_USER_NAME, com.cashgate.chobi.model.GetSet.getName())
        jsonObject.addProperty(Constants.TAG_USER_IMAGE, com.cashgate.chobi.model.GetSet.getUserImage())
        jsonObject.addProperty(StreamConstants.TAG_STREAM_NAME, liveID)
        jsonObject.addProperty("host_id", hostId)

        Log.e(TAG, "pusher live stop params: $jsonObject")

        pusherService.sendMessagePusher(jsonObject)
            .enqueue(object : Callback<HashMap<String, String>> {
                override fun onResponse(
                    call: Call<HashMap<String, String>>,
                    response: Response<HashMap<String, String>>
                ) {
                    Log.e(TAG, "pusher live stop onResponse: ${response.body()}")
                }

                override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                    Log.e(TAG, "pusher live stop failure: ", t)
                }
            })
    }

    fun unSubscribeStreamGuest(liveID: String) {
        val jsonObject = JsonObject().apply {
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$liveID")
            addProperty("opponent_channel_name", "private-")
            addProperty(Constants.TAG_USER_ID, GetSet.getUserId())
            addProperty(StreamConstants.TAG_STREAM_NAME, "")
        }

        Log.e(TAG, "pusher unSubscribeStreamGuest params: $jsonObject")

        pusherService.unsubscribeStream(jsonObject)
            .enqueue(object : Callback<HashMap<String, String>> {
                override fun onResponse(
                    call: Call<HashMap<String, String>>,
                    response: Response<HashMap<String, String>>
                ) {
                    Log.e(TAG, "pusher unSubscribeStreamGuest onResponse: ${response.body()}")
                }

                override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                    Log.e(TAG, "pusher unSubscribeStreamGuest failure: $t")
                }
            })
    }

    fun unSubscribeStream(userId: String,liveID: String) {
        try {
            val jsonObject = JsonObject().apply {
                addProperty("socket_id", pusher.connection.socketId)
                addProperty("channel_name", "private-$liveID")
                addProperty("opponent_channel_name", "private-")
                addProperty(Constants.TAG_USER_ID, userId)
                addProperty(StreamConstants.TAG_STREAM_NAME, liveID)
                addProperty(
                    "live_type",
                    ""
                )
                addProperty(
                    "opponent_stream_name",
                    ""
                )
            }

            Log.e(TAG, "pusher unSubscribeStream: params $jsonObject")

            pusherService.unsubscribeStream(jsonObject)
                .enqueue(object : Callback<HashMap<String, String>> {
                    override fun onResponse(
                        call: Call<HashMap<String, String>>,
                        response: Response<HashMap<String, String>>
                    ) {
                        Log.e(TAG, "pusher unsubscribe onResponse: ${response.body()}")
                    }

                    override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                        Log.e(TAG, "pusher unsubscribe failure: $t")
                    }
                })
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    fun unSubscribeStreamScreenShare(userId: String,liveID: String) {
        try {
            val jsonObject = JsonObject().apply {
                addProperty("socket_id", pusher.connection.socketId)
                addProperty("channel_name", "private-$liveID")
                addProperty("opponent_channel_name", "private-")
                addProperty(Constants.TAG_USER_ID, userId)
                addProperty(StreamConstants.TAG_STREAM_NAME, liveID)
                addProperty(
                    "live_type",
                    "single"
                )
                addProperty(
                    "opponent_stream_name",
                    ""
                )
            }

            Log.e(TAG, "pusher unSubscribeStream: params $jsonObject")

            pusherService.unsubscribeStream(jsonObject)
                .enqueue(object : Callback<HashMap<String, String>> {
                    override fun onResponse(
                        call: Call<HashMap<String, String>>,
                        response: Response<HashMap<String, String>>
                    ) {
                        Log.e(TAG, "pusher unsubscribe onResponse: ${response.body()}")
                    }

                    override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                        Log.e(TAG, "pusher unsubscribe failure: $t")
                    }
                })
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }


    fun onSendRoomRequest(liveID: String, hostId: String, hostName: String, crown_url: String?) {
        val params = JsonObject().apply {
            addProperty("to_user_id", hostId)
            addProperty("host_id", hostId)
            addProperty("host_name", hostName)
            addProperty("stream_name", liveID)
            addProperty("user_type", "viewer")
            addProperty("user_id", GetSet.getUserId())
            addProperty("user_name", GetSet.getName())
            addProperty("user_image", GetSet.getUserImage())
            addProperty("verified_user", GetSet.getVerified_user())
            addProperty("user_level", if (!GetSet.isHide_my_level()) GetSet.getLevel().toString() else "-1")
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$hostId")
            addProperty("response_type", "cohost_request")
            addProperty("type", "audio_room")
            addProperty("crown_url", crown_url)
        }

        Log.e(TAG, "onSendRoomRequest: "+params)

        pusherService.sendMessagePusher(params).enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                Log.e(TAG, "pusher unsubscribe onResponse: ${response.body()}")
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                Log.e(TAG, "pusher unsubscribe failure: $t")
            }
        })
    }


    fun onSendRoomRequestScreenShare(liveID: String, hostId: String, hostName: String, crown_url: String?) {
        val params = JsonObject().apply {
            addProperty("to_user_id", hostId)
            addProperty("host_id", hostId)
            addProperty("host_name", hostName)
            addProperty("stream_name", liveID)
            addProperty("user_type", "viewer")
            addProperty("user_id", GetSet.getUserId())
            addProperty("user_name", GetSet.getName())
            addProperty("user_image", GetSet.getUserImage())
            addProperty("verified_user", GetSet.getVerified_user())
            addProperty("user_level", if (!GetSet.isHide_my_level()) GetSet.getLevel().toString() else "-1")
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$hostId")
            addProperty("response_type", "cohost_request")
            addProperty("type", "games")
            addProperty("crown_url", crown_url)
        }

        Log.e(TAG, "onSendRoomRequest: "+params)

        pusherService.sendMessagePusher(params).enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                Log.e(TAG, "pusher unsubscribe onResponse: ${response.body()}")
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                Log.e(TAG, "pusher unsubscribe failure: $t")
            }
        })
    }

    fun removeCohostRequestByUserId(userId: String) {
        val current = _cohostRequestResult.value ?: return
        val updated = current.filterNot { it.user_id == userId }.toMutableList()
        _cohostRequestResult.value = updated
    }


    fun sendCohostResponse(
        liveID: String,
        toUserId: String,
        toUserName: String,
        responseType: String // pass "cohost_accepted" or "cohost_rejected"
    ) {
        val params = JsonObject().apply {
            addProperty("to_user_id", toUserId)
            addProperty("to_user_name", toUserName)
            addProperty("host_id", GetSet.getUserId())
            addProperty("host_name", GetSet.getName())
            addProperty("stream_name", liveID)
            addProperty("user_type", "host")
            addProperty("user_type", "host")
            addProperty("type", "audio_room")
            addProperty("response_type", responseType) // dynamic value
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$toUserId")
        }
        Log.e(TAG, "sendCohostResponse: "+params)

        pusherService.sendMessagePusher(params).enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                Log.e("TAG", "Cohost $responseType response: ${response.body()}")
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                Log.e("TAG", "Cohost $responseType failure: $t")
            }
        })
    }


    fun sendBlockComment(from: String, type: String, BlockUserId: String, streamNameNew: String,hostId: String,liveID: String) {
        val eventData = JsonObject().apply {
            addProperty("blocked_userid", BlockUserId)
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("stream_name", streamNameNew)
            // july 8 for moderator concept , need to send publisher_id
            addProperty("user_id", hostId)
            addProperty("channel_name", "private-$liveID")
            addProperty("type", "stream")
            // 1 = block = true ; 0 = unblock = false
            // Note: original Java inverted logic, keep same behavior:
            addProperty("block",  if(type.equals("1",true)) "false" else "true")
        }

        Log.e(TAG, "print Block User pusher params --> $eventData")

        val call: retrofit2.Call<HashMap<String, String>> = pusherService.sendBlockPusher(eventData)
        call.enqueue(object : retrofit2.Callback<HashMap<String, String>> {
            override fun onResponse(
                call: retrofit2.Call<HashMap<String, String>>,
                response: retrofit2.Response<HashMap<String, String>>
            ) {
                Log.e("Pusher success", com.google.gson.Gson().toJson(response.body()))
            }

            override fun onFailure(call: retrofit2.Call<HashMap<String, String>>, t: Throwable) {
                Log.e("Pusher onFailure", t.message ?: "unknown error")
            }
        })
    }

    fun sendUserRemoveResponseViaPusher(toUserId: String, toUserName: String,liveID: String,type: String) {
        val params = JsonObject().apply {
            addProperty("to_user_id", toUserId)
            addProperty("to_user_name", toUserName)
            addProperty("host_id", GetSet.getUserId())
            addProperty("host_name", GetSet.getName())
            addProperty("stream_name", liveID)
            addProperty("user_type", "host")
            addProperty("type", "audio_room")
            addProperty("response_type", type)
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$liveID")
        }

        Log.e(TAG, "sendUserRemoveResponseViaPusher: "+ params)

        pusherService.sendMessagePusher(params).enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                //Log.e("TAG", "Cohost $responseType response: ${response.body()}")
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                //Log.e("TAG", "Cohost $responseType failure: $t")
            }
        })
    }



    fun sendUserRemoveResponseViaPusherScreenShare(toUserId: String, toUserName: String,liveID: String,type: String) {
        val params = JsonObject().apply {
            addProperty("to_user_id", toUserId)
            addProperty("to_user_name", toUserName)
            addProperty("host_id", GetSet.getUserId())
            addProperty("host_name", GetSet.getName())
            addProperty("stream_name", liveID)
            addProperty("user_type", "host")
            addProperty("type", "games")
            addProperty("response_type", type)
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name", "private-$liveID")
        }

        Log.e(TAG, "sendUserRemoveResponseViaPusher: "+ params)

        pusherService.sendMessagePusher(params).enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                //Log.e("TAG", "Cohost $responseType response: ${response.body()}")
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                //Log.e("TAG", "Cohost $responseType failure: $t")
            }
        })
    }

    fun emitHostLeave(liveID: String) {
        val params = JsonObject().apply {
            addProperty("user_id", GetSet.getUserId())
            addProperty("stream_name", liveID)
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name","private-$liveID")
            addProperty("type", "audio_room")
            addProperty("response_type", "leave")
        }

        Log.e(TAG, "sendUserRemoveResponseViaPusher: "+ params)

        pusherService.sendMessagePusher(params).enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                //Log.e("TAG", "Cohost $responseType response: ${response.body()}")
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                //Log.e("TAG", "Cohost $responseType failure: $t")
            }
        })
    }

    fun emitHostLeaveScreenShare(liveID: String) {
        val params = JsonObject().apply {
            addProperty("user_id", GetSet.getUserId())
            addProperty("stream_name", liveID)
            addProperty("socket_id", pusher.connection.socketId)
            addProperty("channel_name","private-$liveID")
            addProperty("type", "games")
            addProperty("response_type", "leave")
        }

        Log.e(TAG, "sendUserRemoveResponseViaPusher: "+ params)

        pusherService.sendMessagePusher(params).enqueue(object : Callback<HashMap<String, String>> {
            override fun onResponse(
                call: Call<HashMap<String, String>>,
                response: Response<HashMap<String, String>>
            ) {
                //Log.e("TAG", "Cohost $responseType response: ${response.body()}")
            }

            override fun onFailure(call: Call<HashMap<String, String>>, t: Throwable) {
                //Log.e("TAG", "Cohost $responseType failure: $t")
            }
        })
    }


    override fun onCleared() {
        super.onCleared()
        if (::pusher.isInitialized) {
            privateChannel?.let { pusher.unsubscribe(it.name) }
            pusher.disconnect()
        }
    }
}

// 1️⃣ Define a data class to hold both values
data class GiftInfo(
    val iconType: String,
    val giftCount: Int,
    var data :JSONObject
)

data class CohostRequest(
    val host_id: String,
    val host_name: String,
    val stream_name: String,
    val user_type: String,
    val user_id: String,
    val user_name: String,
    val user_image: String,
    val verified_user: String,
    val user_level: String,
    val socket_id: String,
    val channel_name: String,
    val response_type: String
)

data class CoHostAccepted(
    val to_user_id: String,
    val to_user_name: String,
    val host_id: String,
    val host_name: String,
    val stream_name: String,
    val user_type: String,
    val type: String,
    val response_type: String,
    val socket_id: String,
    val channel_name: String,
    val seat_index: Int
)

