package com.cashgate.chobi.chobi.notification

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.NotificationContentFollowBinding
import com.cashgate.chobi.databinding.NotificationContentLikeCommentBinding
import com.cashgate.chobi.databinding.NotificationDateHeaderBinding
import com.cashgate.chobi.model.NotificationResponse
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import java.net.URL
import java.util.ArrayList

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2025 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 10/02/25.
 * cashgate-chobi-android project.
 */class NotificationAdapter(
     @get:JvmName("getAdapterContext")val context:Context,
     val onItemClick:(String,Int,NotificationResponse.Result)->Unit
 ):RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    var notifications: MutableList<Any> = ArrayList()

     companion object{
         val VIEW_TYPE_DATE = 0
         val VIEW_TYPE_FOLLOW = 1
         val VIEW_TYPE_LIKE = 2
         val VIEW_TYPE_COMMENT = 3
         val VIEW_TYPE_MENTION = 4
         val VIEW_TYPE_GIFT = 5
     }

    fun addNotifications(notifications:List<NotificationResponse.Result>){
        this.notifications.clear()
        this.notifications.addAll( groupByDate(notifications))

    }

    fun groupByDate(notifications: List<NotificationResponse.Result>): List<Any> {
        val groupedMap = notifications.groupBy { it.time.substring(0, 10) } // Extract YYYY-MM-DD
        val groupedList = mutableListOf<Any>()

        groupedMap.forEach { (date, items) ->
            groupedList.add(date) // Add date as a separate item
            groupedList.addAll(items) // Add the notifications of that date
        }

        return groupedList
    }


    override fun getItemViewType(position: Int): Int {
        return if(notifications[position] is String){
            VIEW_TYPE_DATE
        }else {
            val notification = notifications[position] as NotificationResponse.Result
            when (notification.type ) {
                "like" -> VIEW_TYPE_LIKE
                "comment" -> VIEW_TYPE_COMMENT
                "follow" -> VIEW_TYPE_FOLLOW
                "mention" -> VIEW_TYPE_MENTION
                "gift" -> VIEW_TYPE_GIFT
                else -> {
                    VIEW_TYPE_LIKE
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        when (viewType) {
            VIEW_TYPE_DATE -> {
                val bind = NotificationDateHeaderBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
                return DateViewHolder(bind)
            }

            VIEW_TYPE_FOLLOW -> {
                val bind = NotificationContentFollowBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
                return FollowVH(bind)
            }

            VIEW_TYPE_COMMENT -> {
                val bind = NotificationContentLikeCommentBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
                return CommentVH(bind)
            }
            VIEW_TYPE_GIFT -> {
                val bind = NotificationContentLikeCommentBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
                return GiftVH(bind)
            }
            VIEW_TYPE_MENTION -> {
                val bind = NotificationContentLikeCommentBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
                return MentionVH(bind)
            }
            else-> {
                val bind = NotificationContentLikeCommentBinding.inflate(
                    LayoutInflater.from(context),
                    parent,
                    false
                )
                return LikeVH(bind)
            }
        }
    }

    override fun getItemCount(): Int = notifications.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val  data = notifications[position]
        when(holder){
            is DateViewHolder-> holder.onBind(data as String)
            is LikeVH-> holder.onBind(data as NotificationResponse.Result)
            is CommentVH-> holder.onBind(data as NotificationResponse.Result)
            is FollowVH-> holder.onBind(data as NotificationResponse.Result)
            is MentionVH-> holder.onBind(data as NotificationResponse.Result)
            is GiftVH-> holder.onBind(data as NotificationResponse.Result)
        }


    }

    inner class DateViewHolder(val bind:NotificationDateHeaderBinding):RecyclerView.ViewHolder(bind.root){
        fun onBind(date:String){
                bind.dateTV.text = CommonFun.getRelativeTime(context,date)
        }
    }

    inner class LikeVH(val bind: NotificationContentLikeCommentBinding) :
        RecyclerView.ViewHolder(bind.root) {
        fun onBind(data: NotificationResponse.Result) {
            bind.userNameTV.text = data.userName
            bind.contentTV.text = data.message
            Glide.with(context)
                .load(data.userImage)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.userImage)

            playGiftAnimation(data.is_crown_url,bind.root.context,bind.svgaImage)

            Glide.with(context)
                .load(data.videoThumbnail)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.thumbnail)

            bind.userImage.setOnClickListener {
                App.preventMultipleClick(it)
                if (data.deleted_status == "0") {
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                } else {
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.userNameTV.setOnClickListener {
                App.preventMultipleClick(it)
                if (data.deleted_status == "0") {
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                } else {
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.thumbnail.setOnClickListener {
                App.preventMultipleClick(it)
                if (data.deleted_status == "0") {
                    otherProfileClick(data, "post", absoluteAdapterPosition)
                } else {
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
        }
    }
    inner class CommentVH(val bind:NotificationContentLikeCommentBinding):RecyclerView.ViewHolder(bind.root){
        fun onBind(data: NotificationResponse.Result){
            bind.userNameTV.text = data.userName
            bind.contentTV.text = data.message
            Glide.with(context)
                .load(data.userImage)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.userImage)
            Glide.with(context)
                .load(data.videoThumbnail)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.thumbnail)
            playGiftAnimation(data.is_crown_url,bind.root.context,bind.svgaImage)


            bind.userImage.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.userNameTV.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.thumbnail.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "post", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
        }
    }
    inner class GiftVH(val bind:NotificationContentLikeCommentBinding):RecyclerView.ViewHolder(bind.root){
        fun onBind(data: NotificationResponse.Result){
            bind.userNameTV.text = data.userName
            bind.contentTV.text = data.message
            Glide.with(context)
                .load(data.userImage)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.userImage)
            Glide.with(context)
                .load(data.videoThumbnail)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.thumbnail)


            playGiftAnimation(data.is_crown_url,bind.root.context,bind.svgaImage)
            bind.userImage.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.userNameTV.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.thumbnail.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "post", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
        }
    }
    inner class MentionVH(val bind:NotificationContentLikeCommentBinding):RecyclerView.ViewHolder(bind.root){
        fun onBind(data: NotificationResponse.Result){
            bind.userNameTV.text = data.userName
            bind.contentTV.text = data.message
            Glide.with(context)
                .load(data.userImage)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.userImage)
            Glide.with(context)
                .load(data.videoThumbnail)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.thumbnail)

            playGiftAnimation(data.is_crown_url,bind.root.context,bind.svgaImage)
            bind.userImage.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.userNameTV.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.thumbnail.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "post", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
        }
    }

    inner class FollowVH(val bind:NotificationContentFollowBinding):RecyclerView.ViewHolder(bind.root){
        fun onBind(data: NotificationResponse.Result){
            bind.userNameTV.text = data.userName
            bind.contentTV.text = data.message
            Glide.with(context)
                .load(data.userImage)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(bind.userImage)

            bind.follow.visibility = if(data.follow == "false") View.VISIBLE else View.GONE
            playGiftAnimation(data.is_crown_url,bind.root.context,bind.svgaImage)
            bind.userImage.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.userNameTV.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    otherProfileClick(data, "profile", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
            bind.follow.setOnClickListener {
                App.preventMultipleClick(it)
                if(data.deleted_status == "0"){
                    bind.follow.visibility = View.GONE
//                    data.follow = "true"
                    otherProfileClick(data, "follow", absoluteAdapterPosition)
                }else{
                    postDeleted(data, absoluteAdapterPosition)
                }
            }
        }
    }

    private fun postDeleted(data: NotificationResponse.Result,position: Int) {
        onItemClick("delete",position,data)
    }

    private fun otherProfileClick(
        data: NotificationResponse.Result,
        from: String,
        position: Int
    ) {
        onItemClick(from,position,data)
    }



    private fun playGiftAnimation(isCrownUrl: String, context: Context, svgaImage: SVGAImageView) {

        if(isCrownUrl.isEmpty())
            return

        svgaImage?.visibility = View.VISIBLE

        val parser = SVGAParser(context)


        parser.decodeFromURL(
            URL(isCrownUrl),
            object : SVGAParser.ParseCompletion {

                override fun onComplete(videoItem: SVGAVideoEntity) {
                    val drawable = SVGADrawable(videoItem)
                    svgaImage?.setImageDrawable(drawable)
                    svgaImage?.startAnimation()
                }
                override fun onError() {
                    svgaImage?.visibility = View.INVISIBLE
                }
            }
        )
    }

}