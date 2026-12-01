package com.cashgate.chobi.Zego.liveaudioroom.Adapter

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.RelativeLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.PrimeActivity
import com.cashgate.chobi.databinding.ItemGemsStoreBinding
import com.cashgate.chobi.databinding.LayoutPrimeBannerBinding
import com.cashgate.chobi.databinding.LayoutRenewalBannerBinding
import com.cashgate.chobi.model.GemsStoreResponse
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.AppUtils
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.PaymentBottomSheetUtility
import com.facebook.shimmer.ShimmerFrameLayout

//import com.facebook.shimmer.ShimmerFrameLayout

class GemsAdapter(
    private val context: Activity,
    private var gemsList: List<GemsStoreResponse.GemsList>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var showLoading = false
    private val typefaceLight: Typeface?
    private val typefaceRegular: Typeface?

    companion object {
        const val VIEW_TYPE_ITEM = 0
        const val VIEW_TYPE_FOOTER = 1
        const val VIEW_TYPE_BANNER = 2
        const val VIEW_TYPE_PLACEHOLDER = 3
    }

    init {
        typefaceLight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.resources.getFont(R.font.font_light)
        } else {
            ResourcesCompat.getFont(context, R.font.font_light)
        }
        typefaceRegular = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.resources.getFont(R.font.font_regular)
        } else {
            ResourcesCompat.getFont(context, R.font.font_regular)
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val itemView = LayoutInflater.from(context)
            .inflate(R.layout.item_gems_store, parent, false)
        return MyViewHolder(itemView, ItemGemsStoreBinding.bind(itemView))
    }


    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MyViewHolder -> {
                val gems = gemsList[position]
                if(gems.gemCount != null) {
                    holder.txtGemsCount.text = gems.gemCount.toString()
                    holder.txtPrice.text = gems.gemPrice
                    Glide.with(context)
                        .load(gems.gemIcon)
                        .apply(
                            RequestOptions()
                                .placeholder(R.drawable.diamond)
                                .error(R.drawable.diamond)
                                .dontAnimate()
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                        )
                        .into(holder.giftImage)
                }
            }

            is PrimeViewHolder -> {
                if (GetSet.getPremiumMember() != null &&
                    GetSet.getPremiumMember() == Constants.TAG_TRUE
                ) {
                    holder.btnSubscribe.visibility = View.GONE
                    holder.premiumLay.visibility = View.GONE
                    holder.subscribeLay.visibility = View.GONE
                } else {
                    holder.premiumLay.visibility = View.GONE
                    holder.btnSubscribe.visibility = View.GONE
                    holder.subscribeLay.visibility = View.GONE
                }
                holder.txtPrimeTitle.text = AppUtils.getPrimeTitle(context)
                holder.txtPrice.text = AppUtils.getPrimeContent(context)
            }

            is RenewalViewHolder -> {
                holder.renewalLay.visibility = View.GONE
            }

            is FooterViewHolder -> {
                holder.progressBar.isIndeterminate = true
                holder.progressBar.visibility = View.VISIBLE
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when {
            showLoading && isPositionFooter(position) -> VIEW_TYPE_FOOTER
            gemsList.isEmpty() || position >= gemsList.size || gemsList[position] == null -> VIEW_TYPE_PLACEHOLDER
            gemsList[position].viewType == VIEW_TYPE_BANNER -> VIEW_TYPE_BANNER
            else -> VIEW_TYPE_ITEM
        }
    }

    override fun getItemCount(): Int {
        return gemsList.size -1
    }

    fun isPositionFooter(position: Int): Boolean {
        return position == itemCount - 1 && showLoading
    }

    fun showLoading(value: Boolean) {
        showLoading = value
        notifyDataSetChanged()
    }

    inner class MyViewHolder(view: View, bind: ItemGemsStoreBinding) :
        RecyclerView.ViewHolder(view) {
        val giftImage = bind.giftImage
        val txtGemsCount = bind.txtGemsCount
        val txtPrice = bind.txtPrice
        val itemLay = bind.itemLay

        init {
            txtGemsCount.typeface = typefaceRegular
            txtPrice.typeface = typefaceRegular
            bind.itemLay.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION && position < gemsList.size) {
                    val item = gemsList[position]
                    val sku = item.gemTitle
                    Log.e("Gemes",sku )
                    if (!sku.isNullOrEmpty() && context !=null) {
                        val payment = PaymentBottomSheetUtility(context)
                        payment.setPurchaseSku(sku)
                        Handler(Looper.getMainLooper()).postDelayed({
                            payment.initBilling(true)
                            Log.e("Gemes", "Billing initialized after delay")
                        }, 1000) // delay 2 seconds
                    }
                }
            }
        }
    }

    inner class PlaceHolder(view: View) : RecyclerView.ViewHolder(view) {
        val shimmerLayout: ShimmerFrameLayout = view.findViewById(R.id.shimmerLayout)
    }

    inner class FooterViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val progressBar: ProgressBar = view.findViewById(R.id.progressBar)
    }

    inner class PrimeViewHolder(view: View, bind: LayoutPrimeBannerBinding) :
        RecyclerView.ViewHolder(view) {
        val txtPrice = bind.txtPrice
        val btnSubscribe = bind.btnSubscribe
        val subscribeLay = bind.subscribeLay
        val premiumLay = bind.premiumLay
        val primeBgLay = bind.primeBgLay
        val txtPrimeTitle = bind.txtPrimeTitle

        init {
            txtPrimeTitle.typeface = typefaceLight
            txtPrice.typeface = typefaceLight
            btnSubscribe.typeface = typefaceLight

            bind.subscribeLay.setOnClickListener {
                if (GetSet.getPremiumMember() != null &&
                    GetSet.getPremiumMember() != Constants.TAG_TRUE
                ) {
                    context.startActivity(Intent(context, PrimeActivity::class.java))
                }
            }
        }
    }

    inner class RenewalViewHolder(view: View, bind: LayoutRenewalBannerBinding) :
        RecyclerView.ViewHolder(view) {
        val btnRenewal = bind.btnRenewal
        val renewalBgLay = bind.renewalBgLay
        val renewalLay = bind.renewalLay
        val txtRenewalTitle = bind.txtRenewalTitle
        val txtRenewalDes = bind.txtRenewalDes

        init {
            val params = RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(5, 10, 5, 30)
            renewalLay.layoutParams = params

            txtRenewalTitle.typeface = typefaceLight
            txtRenewalDes.typeface = typefaceLight
            btnRenewal.typeface = typefaceLight

            btnRenewal.setOnClickListener {
                if (GetSet.getPremiumMember() != null &&
                    GetSet.getPremiumMember() != Constants.TAG_TRUE
                ) {
                    context.startActivity(Intent(context, PrimeActivity::class.java))
                }
            }
        }
    }
}

