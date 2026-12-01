package com.cashgate.chobi.chobi.notification

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import com.cashgate.chobi.R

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
 */class NotificationTitleSpinnerAdapter(
    @get:JvmName("getAdapterContext") val context:Context,
     val items:List<SpinnerItems>, private var selectedPosition: Int = 0
 ): ArrayAdapter<NotificationTitleSpinnerAdapter.SpinnerItems>(context,0,items) {

     var previouslySelected = 0
    fun setSelectedPosition(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()  // Refresh dropdown when selection changes
    }
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createView(position,convertView,parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createView(position, convertView, parent)
    }

    private fun createView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ):View{
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.content_notification_spinner_item, parent, false)
        val textView = view.findViewById<TextView>(R.id.filterTitle)
        val imageView = view.findViewById<ImageView>(R.id.placeHolderIV)
        val isSelectedIV = view.findViewById<ImageView>(R.id.isSelected)

        val item = items[position]
        textView.text = item.title

        if (item.resId != null) {
            imageView.setImageResource(item.resId)
            imageView.visibility = View.VISIBLE
        } else {
            imageView.visibility = View.GONE
        }

        if (selectedPosition == position) {
            isSelectedIV.visibility = View.VISIBLE
        } else {
            isSelectedIV.visibility = View.GONE
        }


        return view
    }


      data class SpinnerItems (
          var title:String,
          var resId:Int,
          var isSelected:Boolean = false
             )
}