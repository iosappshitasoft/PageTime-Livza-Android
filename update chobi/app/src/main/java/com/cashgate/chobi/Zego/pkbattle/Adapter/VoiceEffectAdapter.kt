package com.cashgate.chobi.Zego.pkbattle.Adapter

import android.graphics.PorterDuff
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.pkbattle.VoiceEffectItem

class VoiceEffectAdapter(
    private val items: List<VoiceEffectItem>,
    private val onItemClick: (VoiceEffectItem) -> Unit
) : RecyclerView.Adapter<VoiceEffectAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.imageEffect)
        val label: TextView = view.findViewById(R.id.textEffect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_voice_effect, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.icon.setImageResource(item.iconResId)
       // holder.icon.setColorFilter(ContextCompat.getColor(holder.itemView.context, android.R.color.white), PorterDuff.Mode.SRC_IN)

        holder.label.text = item.name
        holder.itemView.setOnClickListener {
            onItemClick(item)
        }
    }

    override fun getItemCount(): Int = items.size
}

