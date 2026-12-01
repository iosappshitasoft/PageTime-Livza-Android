package com.cashgate.chobi.Zego.pkbattle.dialogs

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.components.cohost.StreamersList
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.BtmsheetPkInviteHostListBinding
import com.cashgate.chobi.databinding.NewLiveUserlistContentBinding
import com.cashgate.chobi.model.GetSet
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAParser.ParseCompletion
import com.opensource.svgaplayer.SVGAVideoEntity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.MalformedURLException
import java.net.URL

/*

class PkHostInviteBottomSheet(@get:JvmName("getAdapterContext")val context: Context,
    val liveId:String,
    val invitedHostList:MutableList<String>,
    val onUserClicked:(StreamersList.Result)->Unit,
    val onInviteClicked:(StreamersList.Result)->Unit) :
    BottomSheetDialogFragment(){

        lateinit var bind : BtmsheetPkInviteHostListBinding;

        companion object{
            private const val TAG = "PkHostInviteBottomSheet"
            lateinit var dialog:PkHostInviteBottomSheet

            fun getInstance(context:Context,
                            fragmentManager:FragmentManager,
                            liveId:String,invitedHostList:MutableList<String>,
                            onUserClicked: (StreamersList.Result) -> Unit,
                            onInviteClicked: (StreamersList.Result) -> Unit):PkHostInviteBottomSheet{
                dialog = PkHostInviteBottomSheet(
                    context,
                    liveId,
                    invitedHostList,
                    onUserClicked,
                    onInviteClicked
                )
                dialog.show(fragmentManager,TAG)
                return dialog
            }

        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = BtmsheetPkInviteHostListBinding.inflate(inflater)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        apiInterface.getStreamersList(
            GetSet.getUserId(),
            liveId
        ).enqueue(
            object:Callback<StreamersList>{
                override fun onResponse(
                    call: Call<StreamersList>,
                    response: Response<StreamersList>
                ) {
                    Log.e(TAG, "onResponse: streamerslist:::"+Gson().toJson(response.body()) )
                    if(dialog?.isShowing == true) {
                        if (response.isSuccessful && response.body() != null) {

                            if (response.body()!!.status == "true") {
                                val list = response.body()!!.result
                                if (list.isNullOrEmpty().not()) {
                                    bind.nullTxt.visibility = View.GONE
                                    val layoutManager =
                                        LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                                    bind.userRecyclerview.layoutManager = layoutManager
                                    bind.userRecyclerview.setHasFixedSize(true)
                                    val adapter = UserListAdapter(
                                        context,
                                        list
                                    )
                                    bind.userRecyclerview.adapter = adapter
                                    adapter.notifyDataSetChanged()
                                } else {
                                    showNullTxt(getString(R.string.no_creators_found))
                                }
                            } else {
                                showNullTxt(getString(R.string.no_creators_found))
                            }
                        } else {
                            showNullTxt(getString(R.string.something_went_wrong))
                        }
                    }
                }

                override fun onFailure(call: Call<StreamersList>, t: Throwable) {
                    Log.e(TAG, "onFailure: :::::",t )

                    if(dialog?.isShowing == true) {
                        showNullTxt(getString(R.string.unable_to_reach_server))
                    }
                }

            }
        )
    }

    fun showNullTxt(msg:String){
        bind.nullLay.visibility = View.VISIBLE
        bind.nullTxt.apply {
            text = msg
            visibility = View.VISIBLE
        }
    }

    inner class UserListAdapter(val context: Context,
        val userList: List<StreamersList.Result>):RecyclerView.Adapter<UserVH>(){
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserVH {
            val bind = NewLiveUserlistContentBinding.inflate(layoutInflater,parent,false)
            return UserVH(bind)
        }

        override fun getItemCount(): Int =userList.size

        override fun onBindViewHolder(holder: UserVH, position: Int) {
            holder.onBind(userList[position])
        }


    }

    inner class UserVH(val bind:NewLiveUserlistContentBinding):RecyclerView.ViewHolder(bind.root){
        fun onBind(user:StreamersList.Result){
            bind.apply {
                Glide.with(context)
                    .load(user.hostImage)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(userImage)
                userName.text = user.hostName

                btnInvite.text = if(invitedHostList.contains(user.hostId)) getString(R.string.invite_sent)
                else getString(R.string.invite)

                btnInvite.setOnClickListener {
                    App.preventMultipleClick(it)
                    if(btnInvite.text.toString() == getString(R.string.invite_sent)){
                        Toast.makeText(context, getString(R.string.host_already_invited),Toast.LENGTH_SHORT)
                            .show()
                    }else {
                        onInviteClicked(user)
                    }
                    dismiss()
                }
                root.setOnClickListener {
                    App.preventMultipleClick(it)
                    onUserClicked(user)
//                    dismiss()
                }
            }
        }
    }

}
*/

class PkHostInviteBottomSheet : BottomSheetDialogFragment() {

    private lateinit var bind: BtmsheetPkInviteHostListBinding
    private lateinit var liveId: String
    private lateinit var invitedHostList: MutableList<String>
    private var onUserClicked: ((StreamersList.Result) -> Unit)? = null
    private var onInviteClicked: ((StreamersList.Result) -> Unit)? = null

    companion object {
        private const val TAG = "PkHostInviteBottomSheet"
        private const val ARG_LIVE_ID = "arg_live_id"
        private const val ARG_INVITED_LIST = "arg_invited_list"

        fun getInstance(
            liveId: String,
            invitedHostList: List<String>
        ): PkHostInviteBottomSheet {
            return PkHostInviteBottomSheet().apply {
                arguments = Bundle().apply {
                    putString(ARG_LIVE_ID, liveId)
                    putStringArrayList(ARG_INVITED_LIST, ArrayList(invitedHostList))
                }
            }
        }
    }

    fun setListeners(
        onUserClicked: (StreamersList.Result) -> Unit,
        onInviteClicked: (StreamersList.Result) -> Unit
    ) {
        this.onUserClicked = onUserClicked
        this.onInviteClicked = onInviteClicked
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)

        arguments?.let {
            liveId = it.getString(ARG_LIVE_ID, "") ?: ""
            invitedHostList = it.getStringArrayList(ARG_INVITED_LIST)?.toMutableList() ?: mutableListOf()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = BtmsheetPkInviteHostListBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val apiInterface = ApiClient.getClient().create(ApiInterface::class.java)
        apiInterface.getStreamersList(
            GetSet.getUserId(),
            liveId
        ).enqueue(object : Callback<StreamersList> {
            override fun onResponse(call: Call<StreamersList>, response: Response<StreamersList>) {
                if (isAdded && response.isSuccessful && response.body()?.status == "true") {
                    val list = response.body()?.result
                    if (!list.isNullOrEmpty()) {
                        bind.nullTxt.visibility = View.GONE
                        bind.userRecyclerview.layoutManager =
                            LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
                        bind.userRecyclerview.setHasFixedSize(true)
                        val adapter = UserListAdapter(list)
                        bind.userRecyclerview.adapter = adapter
                    } else {
                        showNullTxt(getString(R.string.no_creators_found))
                    }
                } else {
                  /*  if (isAdded) {
                        showNullTxt(getString(R.string.something_went_wrong))
                    }*/
                }
            }

            override fun onFailure(call: Call<StreamersList>, t: Throwable) {
                if (isAdded) {
                    showNullTxt(getString(R.string.unable_to_reach_server))
                }
            }
        })
    }

    private fun showNullTxt(msg: String) {
        bind.nullLay.visibility = View.VISIBLE
        bind.nullTxt.apply {
            text = msg
            visibility = View.VISIBLE
        }
    }

    inner class UserListAdapter(private val userList: List<StreamersList.Result>) :
        RecyclerView.Adapter<UserVH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserVH {
            val itemBinding = NewLiveUserlistContentBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return UserVH(itemBinding)
        }

        override fun getItemCount(): Int = userList.size

        override fun onBindViewHolder(holder: UserVH, position: Int) {
            holder.bind(userList[position])
        }
    }

    inner class UserVH(private val itemBind: NewLiveUserlistContentBinding) :
        RecyclerView.ViewHolder(itemBind.root) {
        fun bind(user: StreamersList.Result) {
            itemBind.apply {
                Glide.with(requireContext())
                    .load(user.hostImage)
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(userImage)

                playGiftAnimation(user.crown_url,svgaImage)

                userName.text = user.hostName

                btnInvite.text = if (invitedHostList.contains(user.hostId)) {
                    getString(R.string.invite_sent)
                } else {
                    getString(R.string.invite)
                }

                btnInvite.setOnClickListener {
                    App.preventMultipleClick(it)
                    if (btnInvite.text == getString(R.string.invite_sent)) {
                        Toast.makeText(
                            requireContext(),
                            getString(R.string.host_already_invited),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        onInviteClicked?.invoke(user)
                    }
                    dismiss()
                }

                root.setOnClickListener {
                    App.preventMultipleClick(it)
                    onUserClicked?.invoke(user)
                }
            }
        }
    }


    private fun playGiftAnimation(isCrownUrl: String?, svgaImageView2: SVGAImageView) {
        Log.e("playGiftAnimation_1", "playGiftAnimation: " + isCrownUrl)
        svgaImageView2.setVisibility(View.VISIBLE)
        val parser = SVGAParser(requireActivity())
        try {
            parser.decodeFromURL(
                URL(isCrownUrl),
                object : ParseCompletion {
                    override fun onComplete(videoItem: SVGAVideoEntity) {
                        val drawable = SVGADrawable(videoItem)
                        svgaImageView2.setImageDrawable(drawable)
                        svgaImageView2.startAnimation()
                    }

                    override fun onError() {
                        svgaImageView2.setVisibility(View.INVISIBLE)
                    }
                },
                null // ✅ REQUIRED third argument
            )
        } catch (e: MalformedURLException) {
            e.printStackTrace()
            svgaImageView2.setVisibility(View.INVISIBLE)
        }
    }
}
