package com.cashgate.chobi.chobi.notification

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.ChooseLiveTypeActivity
//import com.cashgate.chobi.Security.SecurityUtils
import com.cashgate.chobi.Zego.pkbattle.activity.StartLiveActivity
import com.cashgate.chobi.chobi.AlertBtmsheet
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.ChatFragment
import com.cashgate.chobi.chobi.MainActivity
import com.cashgate.chobi.chobi.SingleVideoActivity
import com.cashgate.chobi.chobi.profile.OthersProfileActivity
import com.cashgate.chobi.databinding.ActivityNotificationBinding
import com.cashgate.chobi.db.DBHelper
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.FollowRequest
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.NotificationResponse
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.api.ApiClient
import com.cashgate.chobi.utils.api.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificationFragment : Fragment() {
    var previousTotal =0
    var currentPage =0
    var totalItemCount =0
    var visibleItemCount =0
    var firstVisibleItem =0
    lateinit var bind:ActivityNotificationBinding
    var api:ApiInterface?=null
    var list:MutableList<NotificationResponse.Result> = ArrayList()
    var notificationAdapter:NotificationAdapter?=null
    companion object{
        private const val TAG = "NotificationFragment"

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = ActivityNotificationBinding.inflate(layoutInflater)
        api = ApiClient.getClient(context).create(ApiInterface::class.java)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val filterItems = listOf(
            NotificationTitleSpinnerAdapter.SpinnerItems(getString(R.string.all_activity),R.drawable.new_activity,false),
            NotificationTitleSpinnerAdapter.SpinnerItems(getString(R.string.likes),R.drawable.new_heart,false),
            NotificationTitleSpinnerAdapter.SpinnerItems(getString(R.string.comments),R.drawable.new_chat,false),
            NotificationTitleSpinnerAdapter.SpinnerItems(getString(R.string.mentions_tags),R.drawable.new_profile,false),
            NotificationTitleSpinnerAdapter.SpinnerItems(getString(R.string.followers),R.drawable.new_user,false),
        )
        bind.recyclerView.layoutManager = LinearLayoutManager(context,RecyclerView.VERTICAL,false)
        notificationAdapter = NotificationAdapter(requireContext(), onItemClick = {from,position,data->
            handleItemClick(from,data,position)
        })
        bind.recyclerView.adapter = notificationAdapter
        swipeRefresh(true)

        val adapter = NotificationTitleSpinnerAdapter(
            requireActivity(),
            filterItems
        )

        bind.title.adapter = adapter

        bind.titleTV.setOnClickListener {
            bind.title.performClick()
        }

        bind.refresh.setOnRefreshListener {
            swipeRefresh(true)
        }

        bind.btnMessage.setOnClickListener {
            val intent = Intent(requireContext(), ChatFragment::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }

        bind.btnLive.setOnClickListener {
            if(AdminData.is_livestream == "1") {
                /*val intent = Intent(requireContext(), StartLiveActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                startActivity(intent)*/
                val intent = Intent(requireContext(), ChooseLiveTypeActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                startActivity(intent)
            }else{
                Toast.makeText(requireContext(),getString(R.string.live_stream_service_unavailable),
                    Toast.LENGTH_SHORT).show()
            }
        }

        bind.title.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                adapter.setSelectedPosition(p2)
                bind.titleTV.text = filterItems[p2].title
               val filter =  when( filterItems[p2].title){
                   getString(R.string.all_activity) -> "all"
                   getString(R.string.likes) -> "like"
                   getString(R.string.comments) -> "comment"
                   getString(R.string.mentions_tags) -> "mention"
                   getString(R.string.followers) -> "follow"
                    else->"all"

                }
                filterList(filter)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {

            }


        }
    }

    private fun filterList(filter: String) {
        val filteredList = if (filter == "all") {
            list
        } else {
            list.filter { it.type == filter }
        }
        notificationAdapter?.addNotifications(filteredList)
        notificationAdapter?.notifyDataSetChanged()
    }

    private fun handleItemClick(from: String, data: NotificationResponse.Result, position: Int) {
        when (from) {
            "profile" -> {
                val profile = Intent(
                    context,
                    OthersProfileActivity::class.java
                )
                profile.putExtra(
                    Constants.TAG_USER_ID,
                    data.userId
                )
                profile.putExtra(
                    Constants.TAG_USER_IMAGE,
                    data.userImage
                )
                startActivity(profile)
            }

            "post" -> {
                val intent = Intent(
                    context,
                    SingleVideoActivity::class.java
                )
                intent.putExtra(
                    Constants.TAG_VIDEO_ID,
                    data.videoId
                )
                intent.putExtra(
                    Constants.TAG_VIDEO_THUMBANIL,
                    data.videoThumbnail
                )
                intent.putExtra(Constants.TAG_COMMENT_OPEN, Constants.TAG_COMMENT_OPEN)
                intent.putExtra(Constants.TAG_FROM, Constants.TAG_NOTIFICATION_PAGE)
                startActivityForResult(intent, Constants.NOTIFICATION_ACTIVITY)

            }

            "follow" -> {
                followUnfollowApi(data,position)
            }

            else->{
                AlertBtmsheet.getInstance(
                    requireContext(),
                    parentFragmentManager,
                    "deletedPost",
                    "",
                    onNegativeBtnClicked = {

                    }, onPositiveBtnClicked = {

                    }
                )
            }
        }
    }

    private fun followUnfollowApi(data: NotificationResponse.Result,position: Int) {
        if(NetworkReceiver.isConnected()){
            val request = FollowRequest().apply {
                userId = data.userId
                user_name = data.userName
                followerId = GetSet.getUserId()
                type = if(data.follow == "false") Constants.TAG_FOLLOW_USER else Constants.TAG_UNFOLLOW_USER
            }

            api?.followUser(request)
                ?.enqueue(object:Callback<Map<String,String>>{
                    override fun onResponse(
                        call: Call<Map<String, String>>,
                        response: Response<Map<String, String>>
                    ) {
                        if(response.isSuccessful){
                            response.body()?.let {
                                Log.e(TAG,"NotificationFragment");
                                if(it.get("status") == "true"){
                                  //  list[position].follow = if(request.type == Constants.TAG_FOLLOW_USER) "true" else "false"
                                    if (position in list.indices) {
                                        list[position].follow = if (request.type == Constants.TAG_FOLLOW_USER) "true" else "false"
                                    } else {
                                        Log.w("NotificationFragment", "Invalid index: $position, list size: ${list.size}")
                                    }
                                }
                            }
                        }
                    }

                    override fun onFailure(call: Call<Map<String, String>>, t: Throwable) {

                    }

                })
        }
    }

    private fun swipeRefresh(refresh:Boolean){
        if (isAdded) {
            bind.titleTV.text = getString(R.string.all_activity)
            bind.title.setSelection(0)
            bind.refresh.isRefreshing = refresh
            if (refresh) {
                previousTotal = 0
                currentPage = 0
                totalItemCount = 0
                visibleItemCount = 0
                firstVisibleItem = 0
                getNotification(currentPage)
            }
        }
    }

    private fun getNotification(currentPage:Int) {
        if(NetworkReceiver.isConnected()){
            val map = hashMapOf(
                Constants.TAG_USER_ID to GetSet.getUserId(),
                 Constants.TAG_TOKEN to GetSet.getAuthToken(),
                Constants.TAG_LIMIT to "10" ,
                Constants.TAG_OFFSET to currentPage.toString() ,
                Constants.TAG_LANGUAGE_CODE to if(LocaleManager.isRTL()) {
                    "ar"
                }else {
                    "en"
                }
            )

            api?.getNotifications(map)
                ?.enqueue(object:Callback<NotificationResponse>{
                    override fun onResponse(
                        call: Call<NotificationResponse>,
                        response: Response<NotificationResponse>
                    ) {
                        if(response.isSuccessful){
                            val res = response.body()

                            res?.let {
                                if(it.status == Constants.TAG_TRUE){

                                    if(bind.refresh.isRefreshing || currentPage==0){
                                        list.clear()
                                    }
                                    list.addAll(it.result)
                                    notificationAdapter?.addNotifications(list)
                                    if(bind.refresh.isRefreshing){
                                        swipeRefresh(false)
                                    }else{

                                    }
                                    setNullLay()
                                    notificationAdapter?.notifyDataSetChanged()
                                }else if(it.status == Constants.TAG_ACCOUNT_BLOCKED){
                                    App.makeToast(getString(R.string.Account_block))
                                    GetSet.reset()
                                    SharedPref.clearAll()
                                    DBHelper.getInstance(context).clearDB()
                                    Intent(context,MainActivity::class.java)
                                        .apply {
                                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
                                            startActivity(this)
                                        }
                                }else{
                                    swipeRefresh(false)
                                    setNullLay()
                                }
                            }

                        }else{
                            swipeRefresh(false)
                            setNullLay()
                        }
                    }

                    override fun onFailure(call: Call<NotificationResponse>, t: Throwable) {
                        Log.e(TAG, "onFailure: getNotification::",t )
                        swipeRefresh(false)
                        setNullLay()
                    }

                })
        }
    }

    private fun setNullLay(){
        if(list.isNullOrEmpty()){
            bind.apply {
                nullLay.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            }
        }else{
            bind.apply {
                nullLay.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }
        }
    }
}