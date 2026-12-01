package com.cashgate.chobi.Zego.pkbattle.Adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.game.GameItem
import com.cashgate.chobi.Zego.pkbattle.VoiceEffectItem

class GameAdapter(
    private val items: List<GameItem>?,
    private val onItemClick: (GameItem) -> Unit
) : RecyclerView.Adapter<GameAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.imageEffect)
        val label: TextView = view.findViewById(R.id.textEffect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_game_list, parent, false)


        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items!![position]

        Glide.with(holder.itemView.context)
            .load(item.preview_url)
            .thumbnail(0.5f)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .circleCrop()
            .into(holder.icon)

        holder.label.text = item.name

        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items?.size?:0
}

