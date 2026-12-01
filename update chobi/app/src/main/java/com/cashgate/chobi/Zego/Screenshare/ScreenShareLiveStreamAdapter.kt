package com.cashgate.chobi.Zego.Screenshare

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.MediaMetadataRetriever
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.liveaudioroom.AudioSwipeLiveActivity
import com.cashgate.chobi.addon.livestream.external.avloading.AVLoadingIndicatorView2
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.Constants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.utils.Util

class ScreenShareLiveStreamAdapter(
    private val context: Context,
    private var streamLists: MutableList<StreamDetails>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val VIEW_TYPE_ITEM = 0
    private val VIEW_TYPE_FOOTER = 1
    private var showLoading = false
    private val retriever = MediaMetadataRetriever()

    override fun getItemViewType(position: Int): Int {
        return if (showLoading && isPositionFooter(position)) VIEW_TYPE_FOOTER else VIEW_TYPE_ITEM
    }

    override fun getItemCount(): Int {
        return streamLists.size + if (showLoading) 1 else 0
    }

    private fun isPositionFooter(position: Int) = position == itemCount - 1 && showLoading

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_ITEM) {
            val itemView = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_home_audio_addon, parent, false)
            MyViewHolder(itemView)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.livestreaming_progress, parent, false)
            LoadingViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val stream = streamLists[position]
            holder.txtTitle.text = stream.title
            Glide.with(context)
                .load(stream.publisherImage)
                .placeholder(R.mipmap.ic_launcher)
                .into(holder.imageThumbnail)

            holder.txtLive.visibility = if (stream.type == "live") View.VISIBLE else View.GONE
            holder.verified.visibility = if (stream.profile_verified == "1") View.VISIBLE else View.GONE
            holder.txtUserName.text = stream.postedBy
            holder.txtViewCount.text =
                Util.formatNumberToAbbreviation(stream.watchCount.toLongOrNull() ?: 0L)

            holder.parentLay.setOnClickListener {
                App.preventMultipleClick(it)
                handleStreamClick(stream, position)
            }
        }
    }

    /** New method to update the live stream list dynamically */
    fun updateLiveStream(newList: MutableList<StreamDetails>) {
        streamLists.clear()
        streamLists.addAll(newList)
        notifyDataSetChanged()
    }

    fun showLoading(show: Boolean) {
        showLoading = show
        notifyDataSetChanged()
    }

    inner class LoadingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val progress: AVLoadingIndicatorView2 = view.findViewById(R.id.progress)
        val progressLay: FrameLayout = view.findViewById(R.id.progressLay)
    }

    inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageThumbnail: ImageView = view.findViewById(R.id.imageThumbnail)
        val verified: ImageView = view.findViewById(R.id.verified)
        val txtViewCount: TextView = view.findViewById(R.id.txtViewCount)
        val txtLive: TextView = view.findViewById(R.id.txtLive)
        val txtTitle: TextView = view.findViewById(R.id.txtTitle)
        val txtUserName: TextView = view.findViewById(R.id.txtUserName)
        val parentLay: RelativeLayout = view.findViewById(R.id.parentLay)
    }

    private fun handleStreamClick(stream: StreamDetails, position: Int) {
        if(stream.streamblock == "false") {
            pauseExternalAudio(context)
            val intent = Intent(context, ScreenShareSwipeLiveActivity::class.java)
            intent.putExtra("STREAM_ID", stream.name) // 👈 pass streamId
            intent.putExtra("STREAMER_IMAGE", stream.publisherImage) // 👈 pass streamer image
            context.startActivity(intent)
            Log.d("TAG", "handleStreamClickkkk: ")
        }else{
            Toast.makeText(context, "Stream Blocked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun pauseExternalAudio(context: Context) {
        val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (manager.isMusicActive) {
            Constants.isExternalPlay = true
            val i = Intent("com.android.music.musicservicecommand")
            i.putExtra("command", "pause")
            context.sendBroadcast(i)
        }
    }
}