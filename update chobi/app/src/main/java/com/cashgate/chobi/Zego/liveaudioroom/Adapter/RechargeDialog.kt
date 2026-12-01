package com.cashgate.chobi.Zego.liveaudioroom.Adapter

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.R
import com.cashgate.chobi.Zego.liveaudioroom.Adapter.GemsAdapter.Companion.VIEW_TYPE_BANNER
import com.cashgate.chobi.addon.livestream.external.helper.LocaleManager
import com.cashgate.chobi.model.GemsStoreResponse
import com.cashgate.chobi.model.GetSet
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton

class RechargeDialog(
    private val context: Activity,
    private val gemsList: List<GemsStoreResponse.GemsList>
) {

    private var bottomRecharge: BottomSheetDialog? = null

    fun show() {
        val bottomSheet = LayoutInflater.from(context).inflate(R.layout.recharge_dialog, null)
        bottomRecharge = BottomSheetDialog(context, R.style.SimpleBottomDialog1).apply {
            setContentView(bottomSheet)
            bottomSheet.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        }

        if (bottomRecharge?.isShowing == false) {
            bottomRecharge?.show()
        }

        val rechargeHeader: TextView = bottomSheet.findViewById(R.id.tv1)
        if (LocaleManager.isRTL()) {
            rechargeHeader.text = "تعبئة رصيد"
        } else {
            rechargeHeader.text = context.getString(R.string.recharge)
        }

        val gemsRecycler: RecyclerView = bottomSheet.findViewById(R.id.gemRV)
        val gemBalTV: TextView = bottomSheet.findViewById(R.id.gemBalTV)
        gemBalTV.text = "${context.getString(R.string.available_gems)} ${GetSet.getGems()} ${context.getString(R.string.coins)}"

        val mLayoutManager = GridLayoutManager(context, 2)
        gemsRecycler.layoutManager = mLayoutManager
        val gemsAdapter = GemsAdapter(context, gemsList)
        gemsRecycler.adapter = gemsAdapter
        gemsRecycler.setHasFixedSize(true)
        gemsAdapter.notifyDataSetChanged()

        val btnCustomRecharge: MaterialButton = bottomSheet.findViewById(R.id.getCoins)
        btnCustomRecharge.setOnClickListener {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://recharge.chobi.live/"))
            context.startActivity(browserIntent)
        }

        mLayoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int {
                return when {
                    gemsAdapter.isPositionFooter(position) -> mLayoutManager.spanCount
                    gemsAdapter.getItemViewType(position) == VIEW_TYPE_BANNER -> mLayoutManager.spanCount
                    else -> 1
                }
            }
        }
    }

    fun dismiss() {
        bottomRecharge?.dismiss()
    }
}
