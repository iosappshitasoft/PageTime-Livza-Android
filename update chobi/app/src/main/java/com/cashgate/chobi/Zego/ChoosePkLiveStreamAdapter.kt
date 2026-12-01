package com.cashgate.chobi.Zego

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.util.TypedValue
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
import com.bumptech.glide.request.RequestOptions
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.activity.SwipeLiveActivity
import com.cashgate.chobi.Zego.pkbattle.internal.ZEGOLiveStreamingManager
import com.cashgate.chobi.Zego.pkbattle.internal.sdk.ZEGOSDKManager
import com.cashgate.chobi.addon.livestream.external.avloading.AVLoadingIndicatorView2
import com.cashgate.chobi.addon.livestream.external.model.StreamDetails
import com.cashgate.chobi.addon.livestream.external.utils.Constants as AddonConstants
import com.cashgate.chobi.addon.livestream.external.utils.GetSet
import com.cashgate.chobi.addon.livestream.external.utils.StreamConstants
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.utils.Util

/**
 * [R.layout.item_home_audio_addon] (same shell as Audio/Game tabs) with item binding aligned to
 * [com.cashgate.chobi.addon.livestream.StreamListFragment.LiveStreamAdapter] behavior.
 */
class ChoosePkLiveStreamAdapter(
    private val context: Context,
    private val streamLists: MutableList<StreamDetails>,
    private val onPlaybackClick: (stream: StreamDetails, position: Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val viewTypeItem = 0
    private val viewTypeFooter = 1
    private var showLoading = false

    fun isPositionFooter(position: Int): Boolean =
        showLoading && position == itemCount - 1

    override fun getItemViewType(position: Int): Int {
        return if (showLoading && isPositionFooter(position)) viewTypeFooter else viewTypeItem
    }

    override fun getItemCount(): Int {
        return streamLists.size + if (showLoading) 1 else 0
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == viewTypeItem) {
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

            val guestImg = stream.guest_image
            val guestBy = stream.guest_by
            if (guestImg.isNullOrEmpty() && guestBy.isNullOrEmpty()) {
                Glide.with(context)
                    .load(stream.publisherImage)
                    .apply(RequestOptions().placeholder(R.mipmap.ic_launcher))
                    .into(holder.imageThumbnail)
                holder.txtUserName.text = stream.postedBy
            } else {
                Glide.with(context)
                    .load(guestImg)
                    .apply(RequestOptions().placeholder(R.mipmap.ic_launcher))
                    .into(holder.imageThumbnail)
                holder.txtUserName.text = guestBy
            }

            try {
                if (stream.type != null) {
                    if (stream.type == StreamConstants.TAG_LIVE) {
                        holder.txtLive.visibility = View.VISIBLE
                        if (!stream.mode.isNullOrEmpty() && stream.mode.equals("private", ignoreCase = true)) {
                            val newSize = 10f
                            holder.txtLive.setTextSize(TypedValue.COMPLEX_UNIT_SP, newSize)
                            val st = stream.streamType ?: "single"
                            holder.txtLive.text =
                                if (st == "single") "Pri Live" else "Pri $st"
                        } else {
                            val st = stream.streamType ?: "single"
                            holder.txtLive.text =
                                if (st == "single") "Live" else st
                        }
                    } else {
                        holder.txtLive.visibility = View.GONE
                    }
                }
            } catch (_: Exception) {
            }

            holder.verified.visibility =
                if (stream.profile_verified == "1") View.VISIBLE else View.GONE
            holder.txtViewCount.text =
                Util.formatNumberToAbbreviation(stream.watchCount.toLongOrNull() ?: 0L)

            holder.parentLay.setOnClickListener {
                App.preventMultipleClick(it)
                handleStreamClick(stream, position)
            }
        }
    }

    fun showLoading(show: Boolean) {
        if (showLoading == show) return
        val hadFooter = showLoading
        showLoading = show
        if (!hadFooter && showLoading) {
            // add footer
            notifyItemInserted(itemCount - 1)
        } else if (hadFooter && !showLoading) {
            // remove footer (last item)
            notifyItemRemoved(itemCount)
        }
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
        if (stream.streamblock != "false") {
            Toast.makeText(context, context.getString(R.string.stream_block_alert), Toast.LENGTH_SHORT)
                .show()
            return
        }
        if (stream.streamkickout != "false") {
            Toast.makeText(
                context,
                context.getString(R.string.stream_kickOut_aleart),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (stream.type == StreamConstants.TAG_LIVE) {
            openPkSwipeLive(stream)
        } else {
            pauseExternalAudio(context)
            onPlaybackClick(stream, position)
        }
    }

    private fun openPkSwipeLive(stream: StreamDetails) {
        pauseExternalAudio(context)
        ZEGOLiveStreamingManager.getInstance().init()
        val uid = GetSet.getUserId()
        val name = GetSet.getUserName()
        if (!uid.isNullOrEmpty()) {
            ZEGOSDKManager.getInstance().connectUser(uid, name ?: "") { _, _ -> }
        }

        val type = stream.streamType
        val intent = Intent(context, SwipeLiveActivity::class.java).apply {
            putExtra("from", "viewer")
            putExtra("type", type)
            putExtra("publisherName", stream.postedBy)
            putExtra(StreamConstants.TAG_TITLE, stream.title)
            putExtra(StreamConstants.TAG_STREAM_NAME, stream.name)
            putExtra(StreamConstants.TAG_INVITE_LINK, stream.inviteLink)
            putExtra(StreamConstants.TAG_STREAM_TOKEN, "")
            putExtra("hostId", stream.publisherId)
            putExtra("hostName", stream.postedBy)
            putExtra("hostImage", stream.publisherImage)
            putExtra("host", false)
            putExtra("liveID", stream.name)
            putExtra("follow_sts", stream.follow)
            putExtra("host_level", stream.user_level)
            putExtra("last_gifted_date", stream.last_gifted_date)
            putExtra("profile_verified", stream.profile_verified)
            putExtra("main_stream_name", stream.mainStreamName)
        }
        context.startActivity(intent)
        (context as? Activity)?.finish()
    }

    private fun pauseExternalAudio(context: Context) {
        val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (manager.isMusicActive) {
            AddonConstants.isExternalPlay = true
            val i = Intent("com.android.music.musicservicecommand")
            i.putExtra("command", "pause")
            context.sendBroadcast(i)
        }
    }
}
