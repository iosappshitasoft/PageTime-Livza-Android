package com.cashgate.chobi.Zego.pkbattle.dialogs

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.addon.livestream.external.utils.ApiInterface
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.BtmsheetLiveViewersBinding
import com.cashgate.chobi.databinding.NewLiveUserlistContentBinding
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.AdminData
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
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

class LiveViewersListBtmsheet : BottomSheetDialogFragment() {

    private lateinit var bind: BtmsheetLiveViewersBinding

    // args
    private lateinit var from: String
    private lateinit var liveId: String
    private var invitedUsers: List<String> = emptyList()

    // callbacks
    private lateinit var onUserClicked: (StreamDetails.LiveViewers) -> Unit
    private lateinit var onInviteClicked: (StreamDetails.LiveViewers) -> Unit
    private lateinit var onGiftClicked: () -> Unit

    // retrofit call (so we can cancel later)
    private var viewersCall: Call<StreamDetails>? = null

    companion object {
        private const val TAG = "LiveViewersListBtmsheet"

        fun getInstance(
            from: String,
            liveId: String,
            invitedUsers: List<String>,
            onUserClicked: (StreamDetails.LiveViewers) -> Unit,
            onInviteClicked: (StreamDetails.LiveViewers) -> Unit,
            onGiftClicked: () -> Unit
        ): LiveViewersListBtmsheet {
            val fragment = LiveViewersListBtmsheet()
            fragment.arguments = Bundle().apply {
                putString("from", from)
                putString("liveId", liveId)
                putStringArrayList("invitedUsers", ArrayList(invitedUsers))
            }
            fragment.onUserClicked = onUserClicked
            fragment.onInviteClicked = onInviteClicked
            fragment.onGiftClicked = onGiftClicked
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)

        arguments?.let {
            from = it.getString("from", "")
            liveId = it.getString("liveId", "")
            invitedUsers = it.getStringArrayList("invitedUsers") ?: emptyList()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        bind = BtmsheetLiveViewersBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bind.title.text =
            if (from == "request") getString(R.string.go_live_together) else getString(R.string.top_viewers)

        bind.apply {
            giftLay.visibility = if (from == "request") View.GONE else View.VISIBLE
            userName.text = GetSet.getName()

            context?.let { ctx ->
                Glide.with(ctx)
                    .load(GetSet.getUserImage())
                    .placeholder(R.mipmap.ic_launcher)
                    .error(R.mipmap.ic_launcher)
                    .into(userImage)

                playGiftAnimation(GetSet.getIs_crown_url(),requireContext(),svgaImage)
            }

            btnGift.setOnClickListener {
                App.preventMultipleClick(it)
                onGiftClicked.invoke()
                dismiss()
            }
        }

        apiCall()
    }

    private fun apiCall() {
        bind.pbar.visibility = View.VISIBLE
        viewersCall = ApiClient.getClient().create(ApiInterface::class.java).getStreamViewersInfo(liveId, GetSet.getUserId())

        Log.e(TAG, "apiCall: "+liveId+"  "+ GetSet.getUserId())


        viewersCall?.enqueue(object : Callback<StreamDetails> {
            override fun onResponse(
                call: Call<StreamDetails>,
                response: Response<StreamDetails>
            ) {
                if (!isAdded) return  // fragment is gone → skip

                Log.e(TAG, "onResponse: :::liveViewers:::" + Gson().toJson(response.body()))
                if (response.isSuccessful) {
                    val viewerList = response.body()?.getLiveViewers()
                    if (!viewerList.isNullOrEmpty()) {
                        if (isAdded && view != null) {
                            val ctx = requireContext()
                            bind.recyclerview.layoutManager =
                                LinearLayoutManager(ctx, RecyclerView.VERTICAL, false)
                            bind.recyclerview.adapter = ViewersAdapter(viewerList)
                            bind.recyclerview.setHasFixedSize(true)
                        }
                        showNullLay(false)
                    } else {
                        showNullLay(true)
                    }
                } else {
                    showNullLay(true)
                }
            }

            override fun onFailure(call: Call<StreamDetails>, t: Throwable) {
                if (!isAdded) return
                Log.e(TAG, "onFailure: ::::::", t)
                showNullLay(true)
            }
        })
    }

    private fun showNullLay(isShow: Boolean) {
        bind.pbar.visibility = View.GONE
        bind.nullLay.visibility = if (isShow) View.VISIBLE else View.GONE
        bind.recyclerview.visibility = if (isShow) View.GONE else View.VISIBLE
    }

    override fun onDestroyView() {
        if (::bind.isInitialized) {
            bind.recyclerview.adapter = null
        }
        viewersCall?.cancel()
        viewersCall = null
        super.onDestroyView()
    }

    inner class ViewersAdapter(private val list: List<StreamDetails.LiveViewers>) :
        RecyclerView.Adapter<VH>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val itemBinding = NewLiveUserlistContentBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return VH(itemBinding)
        }

        override fun getItemCount(): Int = list.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            holder.onBind(list[position])
        }
    }

    inner class VH(private val bind: NewLiveUserlistContentBinding) :
        RecyclerView.ViewHolder(bind.root) {
        fun onBind(viewer: StreamDetails.LiveViewers) {
            bind.apply {
                context?.let { ctx ->
                    Glide.with(ctx)
                        .load(AdminData.mediaURL.plus(viewer.getUserImage()))
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(userImage)

                    playGiftAnimation(viewer.getIs_crown_url(), context, svgaImage)
                }

                userName.text = viewer.userName

                btnInvite.visibility = if (from == "request") View.VISIBLE else View.GONE

                if (from == "request") {
                    btnInvite.text =
                        if (invitedUsers.contains(viewer.getUserId()))
                            getString(R.string.invite_sent)
                        else getString(R.string.invite)
                }

                root.setOnClickListener {
                    App.preventMultipleClick(it)
                    onUserClicked.invoke(viewer)
                    dismiss()
                }

                btnInvite.setOnClickListener {
                    App.preventMultipleClick(it)
                    onInviteClicked.invoke(viewer)
                    dismiss()
                }
            }
        }
    }

    private fun playGiftAnimation(
        isCrownUrl: String?,
        context: Context?,
        svgaImageView: SVGAImageView
    ) {
        svgaImageView.setVisibility(View.VISIBLE)
        val parser = SVGAParser(context)
        try {
            parser.decodeFromURL(
                URL(isCrownUrl),
                object : ParseCompletion {
                    override fun onComplete(videoItem: SVGAVideoEntity) {
                        val drawable = SVGADrawable(videoItem)
                        svgaImageView.setImageDrawable(drawable)
                        svgaImageView.startAnimation()
                    }

                    override fun onError() {
                        svgaImageView.setVisibility(View.INVISIBLE)
                    }
                },
                null // ✅ REQUIRED third argument
            )
        } catch (e: MalformedURLException) {
            e.printStackTrace()
            svgaImageView.setVisibility(View.INVISIBLE)
        }
    }
}
