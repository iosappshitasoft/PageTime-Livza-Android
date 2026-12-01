package com.cashgate.chobi.chobi

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Toast
import android.widget.ImageView
import android.widget.TextView
import android.widget.RadioButton
import android.widget.RelativeLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.google.android.material.tabs.TabLayout
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.material.tabs.TabLayoutMediator.TabConfigurationStrategy
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.ApiCallViewModel
import com.cashgate.chobi.Zego.liveaudioroom.PusherViewModel.StreamViewModelFactory
import com.cashgate.chobi.addon.livestream.external.utils.ApiClient
import com.cashgate.chobi.model.ItemListingResponse
import com.google.android.material.tabs.TabItem
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.callback.IZegoMediaPlayerLoadResourceCallback
import im.zego.zegoexpress.entity.ZegoCanvas
import java.net.URL

class CrownEntranceActivity : BaseFragmentActivity() {
    private var btnBack: ImageView? = null
    private var viewPager: ViewPager2? = null
    private var tabLayout: TabLayout? = null
    private var tvTitle: TextView? = null
    private var btnTheme: TextView? = null
    private var activityMainLayout: View? = null
    var isDarkMode = true
    var tabItem: TabItem?= null
    
    lateinit var apiViewModel: ApiCallViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crown_entrance)

        btnBack = findViewById<ImageView>(R.id.btnBack)
        viewPager = findViewById<ViewPager2>(R.id.viewPager)
        tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        tvTitle = findViewById<TextView>(R.id.tvTitle)
        btnTheme = findViewById<TextView>(R.id.btnTheme)
        activityMainLayout = findViewById<View>(R.id.activityMainLayout)
        tabItem = findViewById<TabItem>(R.id.colour)

        // Initialize ViewModel
        val apiInterfaceExternal = ApiClient.getClient().create(com.cashgate.chobi.addon.livestream.external.utils.ApiInterface::class.java)
        val apiInterfaceInternal = ApiClient.getClient().create(com.cashgate.chobi.utils.api.ApiInterface::class.java)
        val factory = StreamViewModelFactory(apiInterfaceExternal, apiInterfaceInternal)
        apiViewModel = androidx.lifecycle.ViewModelProvider(this, factory).get(ApiCallViewModel::class.java)

        // Fetch Data
        apiViewModel.fetchItemListings()



        btnBack!!.setOnClickListener(View.OnClickListener { v: View? -> finish() })

        btnTheme!!.setOnClickListener {
            toggleTheme()
        }

        val pagerAdapter = EffectPagerAdapter(this)
        viewPager!!.setAdapter(pagerAdapter)
        viewPager!!.offscreenPageLimit = 3 // Keep all fragments alive to avoid duplication on tab switch

        TabLayoutMediator(
            tabLayout!!,
            viewPager!!,
            TabConfigurationStrategy { tab: TabLayout.Tab?, position: Int ->
                // Icons are already set in XML TabItems, but we can re-set or sync here
                if (com.cashgate.chobi.model.GetSet.getLevel() >= 60) {
                    when (position) {
                        0 -> tab!!.setIcon(R.drawable.crown_line_1)
                        1 -> tab!!.setIcon(R.drawable.magic_wand)
                        2 -> tab!!.setIcon(R.drawable.tick_square)
                    }
                } else {
                    when (position) {
                        0 -> tab!!.setIcon(R.drawable.crown_line_1)
                        1 -> tab!!.setIcon(R.drawable.magic_wand)
                        2 -> tab!!.setIcon(R.drawable.color_swatch)
                        3 -> tab!!.setIcon(R.drawable.tick_square)
                    }
                }
            }).attach()
        
        // initialize theme
        updateThemeUI()

        // Observe Purchase Result
        apiViewModel.purchaseResult.observe(this) { response ->
            if (response != null) {
                if (response.status == "true") {
                    Toast.makeText(this, response.message ?: "Purchase successful!", Toast.LENGTH_SHORT).show()
                    apiViewModel.fetchItemListings() // Refresh list after successful purchase
                } else {
                    val errorMsg = response.message?.takeIf { it.isNotBlank() } ?: "Purchase failed!"
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
                }
                apiViewModel.resetPurchaseResult()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearRecentlyPurchased()
    }

    private fun toggleTheme() {
        isDarkMode = !isDarkMode
        updateThemeUI()
    }

    private fun updateThemeUI() {
        val tabDivider = findViewById<View>(R.id.tabDivider)
        if (isDarkMode) {
            activityMainLayout?.setBackgroundColor(Color.parseColor("#1A1A1A"))
            tvTitle?.setTextColor(Color.WHITE)
            btnTheme?.text = "Light"
            btnTheme?.setTextColor(Color.LTGRAY)
            btnTheme?.setBackgroundResource(R.drawable.bg_rounded_border_grey)
            btnBack?.setBackgroundResource(R.drawable.bg_circle_grey_transparent)
            btnBack?.setColorFilter(Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN)
            tabLayout?.setBackgroundColor(Color.parseColor("#1A1A1A"))
            tabLayout?.setTabTextColors(Color.parseColor("#8E8E93"), Color.parseColor("#FF4D67"))
            
            val states = arrayOf(intArrayOf(android.R.attr.state_selected), intArrayOf())
            val colors = intArrayOf(Color.parseColor("#FF4D67"), Color.parseColor("#8E8E93"))
            tabLayout?.tabIconTint = android.content.res.ColorStateList(states, colors)
            
            tabDivider?.setBackgroundColor(Color.parseColor("#33FFFFFF"))
        } else {
            activityMainLayout?.setBackgroundColor(Color.WHITE)
            tvTitle?.setTextColor(Color.BLACK)
            btnTheme?.text = "Dark"
            btnTheme?.setTextColor(Color.BLACK)
            btnTheme?.setBackgroundResource(R.drawable.bg_rounded_border_grey)
            btnBack?.setBackgroundResource(R.drawable.bg_circle_grey_light_back)
            btnBack?.setColorFilter(Color.BLACK, android.graphics.PorterDuff.Mode.SRC_IN)
            tabLayout?.setBackgroundColor(Color.WHITE)
            tabLayout?.setTabTextColors(Color.parseColor("#8E8E93"), Color.parseColor("#FF4D67"))
            
            val states = arrayOf(intArrayOf(android.R.attr.state_selected), intArrayOf())
            val colors = intArrayOf(Color.parseColor("#FF4D67"), Color.parseColor("#8E8E93"))
            tabLayout?.tabIconTint = android.content.res.ColorStateList(states, colors)
            
            tabDivider?.setBackgroundColor(Color.parseColor("#EAEAEA"))
        }
        
        supportFragmentManager.fragments.forEach { fragment ->
            if (fragment is CrownEffectFragment) {
                fragment.updateTheme()
            }
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {
    }

    fun showBuyBottomSheet(model: Any) {
        val bottomSheetDialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.layout_bottom_sheet_buy_effect, null)
        bottomSheetDialog.setContentView(view)

        // Make background transparent so our rounded corners show
        val parent = view.parent as View
        parent.setBackgroundColor(Color.TRANSPARENT)

        val tvSheetTitle = view.findViewById<TextView>(R.id.tvSheetTitle)
        
        var nameText = ""
        if (model is ItemListingResponse.Frame) nameText = model.frameTitle ?: ""
        else if (model is ItemListingResponse.EntranceEffect) nameText = model.entranceEffectTitle ?: ""
        else if (model is ItemListingResponse.PremiumColor) nameText = model.colourTitle ?: ""
        else if (model is ItemListingResponse.VerifyBadge) nameText = model.verifytickTitle ?: ""
        
        tvSheetTitle.text = nameText

        val rbDay = view.findViewById<RadioButton>(R.id.rbDay)
        val rbWeek = view.findViewById<RadioButton>(R.id.rbWeek)
        val rbMonth = view.findViewById<RadioButton>(R.id.rbMonth)

        val layDay = view.findViewById<View>(R.id.layDay)
        val layWeek = view.findViewById<View>(R.id.layWeek)
        val layMonth = view.findViewById<View>(R.id.layMonth)

        layDay.setOnClickListener {
            rbDay.isChecked = true
            rbWeek.isChecked = false
            rbMonth.isChecked = false
        }
        layWeek.setOnClickListener {
            rbDay.isChecked = false
            rbWeek.isChecked = true
            rbMonth.isChecked = false
        }
        layMonth.setOnClickListener {
            rbDay.isChecked = false
            rbWeek.isChecked = false
            rbMonth.isChecked = true
        }

        val tvDayCoins = view.findViewById<TextView>(R.id.tvDayCoins)
        val tvWeekCoins = view.findViewById<TextView>(R.id.tvWeekCoins)
        val tvMonthCoins = view.findViewById<TextView>(R.id.tvMonthCoins)

        val dayCoinsStr: String
        val weekCoinsStr: String
        val monthCoinsStr: String

        when (model) {
            is ItemListingResponse.Frame -> {
                dayCoinsStr = "${model.coins} coins"
                weekCoinsStr = "${model.oneWeekCoins} coins"
                monthCoinsStr = "${model.oneMonthCoins} coins"
            }
            is ItemListingResponse.EntranceEffect -> {
                dayCoinsStr = "${model.coins} coins"
                weekCoinsStr = "${model.oneWeekCoins} coins"
                monthCoinsStr = "${model.oneMonthCoins} coins"
            }
            is ItemListingResponse.PremiumColor -> {
                dayCoinsStr = "${model.coins} coins"
                weekCoinsStr = "${model.oneWeekCoins} coins"
                monthCoinsStr = "${model.oneMonthCoins} coins"
            }
            is ItemListingResponse.VerifyBadge -> {
                dayCoinsStr = "${model.coins} coins"
                weekCoinsStr = "${model.oneWeekCoins} coins"
                monthCoinsStr = "${model.oneMonthCoins} coins"
            }
            else -> {
                dayCoinsStr = "0 coins"
                weekCoinsStr = "0 coins"
                monthCoinsStr = "0 coins"
            }
        }

        tvDayCoins.text = dayCoinsStr
        tvWeekCoins.text = weekCoinsStr
        tvMonthCoins.text = monthCoinsStr

        val btnBuy = view.findViewById<View>(R.id.btnBuy)
        btnBuy.setOnClickListener {
            val itemId = when (model) {
                is ItemListingResponse.Frame -> model.id
                is ItemListingResponse.EntranceEffect -> model.id
                is ItemListingResponse.PremiumColor -> model.id
                is ItemListingResponse.VerifyBadge -> model.id
                else -> ""
            }
            
            val type = when (model) {
                is ItemListingResponse.Frame -> "frame"
                is ItemListingResponse.EntranceEffect -> "entrance_effect"
                is ItemListingResponse.PremiumColor -> "colours"
                is ItemListingResponse.VerifyBadge -> "verifytick"
                else -> ""
            }

            if (type.isNotEmpty() && !itemId.isNullOrEmpty()) {
                val duration = when {
                    rbDay.isChecked -> "day"
                    rbWeek.isChecked -> "week"
                    rbMonth.isChecked -> "month"
                    else -> "day"
                }

                val coins = when (model) {
                    is ItemListingResponse.Frame -> {
                        when (duration) {
                            "day" -> model.coins
                            "week" -> model.oneWeekCoins
                            "month" -> model.oneMonthCoins
                            else -> model.coins
                        }
                    }
                    is ItemListingResponse.EntranceEffect -> {
                        when (duration) {
                            "day" -> model.coins
                            "week" -> model.oneWeekCoins
                            "month" -> model.oneMonthCoins
                            else -> model.coins
                        }
                    }
                    is ItemListingResponse.PremiumColor -> {
                        when (duration) {
                            "day" -> model.coins
                            "week" -> model.oneWeekCoins
                            "month" -> model.oneMonthCoins
                            else -> model.coins
                        }
                    }
                    is ItemListingResponse.VerifyBadge -> {
                        when (duration) {
                            "day" -> model.coins
                            "week" -> model.oneWeekCoins
                            "month" -> model.oneMonthCoins
                            else -> model.coins
                        }
                    }
                    else -> 0
                }

                val colorIndex = if (model is ItemListingResponse.PremiumColor) {
                    findColorIndex(model)
                } else null

                apiViewModel.purchaseItem(itemId, coins, type, duration,colorIndex)
            } else {
                Toast.makeText(this, "Operation not supported for this item", Toast.LENGTH_SHORT).show()
            }
            
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    private fun findColorIndex(premiumColor: ItemListingResponse.PremiumColor): Int? {
        val colourCode = premiumColor.colourCode ?: return null
        if (colourCode.isEmpty()) return null
        val firstColor = normalizeHex(colourCode[0]) ?: return null
        return CommonFun.getColorList().indexOfFirst { colorData ->
            normalizeHex(colorData.colorHex) == firstColor
        }.takeIf { it >= 0 }
    }

    private fun normalizeHex(hex: String?): String? {
        if (hex.isNullOrBlank()) return null
        val s = hex.trim().uppercase()
        return if (s.startsWith("#")) s else "#$s"
    }

    fun showFramePayDialog(model: ItemListingResponse.Frame) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = layoutInflater.inflate(R.layout.dialog_pay_effect, null)
        dialog.setContentView(view)

        // Make background transparent for rounded corners
        dialog.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            // Make dialog width 85% of screen
            val params = it.attributes
            params.width = (resources.displayMetrics.widthPixels * 0.85).toInt()
            it.attributes = params
        }

        val txDialogPreview = view.findViewById<TextureView>(R.id.txDialogPreview)
        val svgaDialogPreview = view.findViewById<SVGAImageView>(R.id.svgaDialogPreview)
        val tvDialogName = view.findViewById<TextView>(R.id.tvDialogName)
        val btnPay = view.findViewById<TextView>(R.id.btnPay)

        tvDialogName.text = model.frameTitle ?: ""
        txDialogPreview.visibility = View.GONE
        svgaDialogPreview.visibility = View.VISIBLE

        playGiftAnimation(model.fullImageUrl+model.frameIconSvg, svgaDialogPreview, this)

        btnPay.setOnClickListener {
            dialog.dismiss()
            // Direct to Buy Bottom Sheet as requested
            showBuyBottomSheet(model)
        }
        dialog.show()
    }

    fun playGiftAnimation(
        isCrownUrl: String?,
        svgaImage: SVGAImageView?,
        context: Context
    ) {
        if (isCrownUrl.isNullOrBlank() || svgaImage == null) return
        svgaImage.visibility = View.VISIBLE
        try {
            val parser = SVGAParser(context)
            parser.decodeFromURL(
                URL(isCrownUrl),
                object : SVGAParser.ParseCompletion {
                    override fun onComplete(videoItem: SVGAVideoEntity) {
                        try {
                            val drawable = SVGADrawable(videoItem)
                            svgaImage.setImageDrawable(drawable)
                            svgaImage.startAnimation()
                        } catch (e: OutOfMemoryError) {
                        }
                    }
                    override fun onError() {
                        svgaImage.visibility = View.INVISIBLE
                    }
                }
            )
        } catch (e: Exception) {
            Log.e("SVGA", "Error loading SVGA: ${e.message}")
        }
    }

    fun showPayDialog(model: ItemListingResponse.EntranceEffect) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = layoutInflater.inflate(R.layout.dialog_pay_effect, null)
        dialog.setContentView(view)

        // Make background transparent for rounded corners
        dialog.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            // Make dialog width 85% of screen
            val params = it.attributes
            params.width = (resources.displayMetrics.widthPixels * 0.85).toInt()
            it.attributes = params
        }

        val txDialogPreview = view.findViewById<TextureView>(R.id.txDialogPreview)
        val svgaDialogPreview = view.findViewById<SVGAImageView>(R.id.svgaDialogPreview)
        val tvDialogName = view.findViewById<TextView>(R.id.tvDialogName)
        val btnPay = view.findViewById<TextView>(R.id.btnPay)

        tvDialogName.text = model.entranceEffectTitle ?: ""
        svgaDialogPreview.visibility = View.GONE
        txDialogPreview.visibility = View.VISIBLE

        // Setup ZegoMediaPlayer with loop for entrance effect preview
        val player = ZegoExpressEngine.getEngine().createMediaPlayer()
        val canvas = ZegoCanvas(txDialogPreview)
        player.setPlayerCanvas(canvas)
        player.enableRepeat(true)

        player.loadResource(model.fullVideoUrl, object : IZegoMediaPlayerLoadResourceCallback {
            override fun onLoadResourceCallback(errorCode: Int) {
                if (errorCode == 0) {
                    player.start()
                }
            }
        })

        btnPay.setOnClickListener {
            // Stop and release player immediately
            player.stop()
            ZegoExpressEngine.getEngine().destroyMediaPlayer(player)
            
            dialog.dismiss()
            // Direct to Buy Bottom Sheet as requested
            showBuyBottomSheet(model)
        }

        // Properly release player when dialog is dismissed via other ways (back button, tap outside)
        dialog.setOnDismissListener {
            player.stop()
            ZegoExpressEngine.getEngine().destroyMediaPlayer(player)
        }
        dialog.show()
    }

    // Pager Adapter
    private class EffectPagerAdapter(fragmentActivity: FragmentActivity) :
        FragmentStateAdapter(fragmentActivity) {
        override fun createFragment(position: Int): Fragment {
            if (com.cashgate.chobi.model.GetSet.getLevel() >= 60) {
                val tabType = when (position) {
                    0 -> 0
                    1 -> 1
                    2 -> 3
                    else -> 0
                }
                return CrownEffectFragment.newInstance(tabType, false)
            }
            return CrownEffectFragment.newInstance(position, false)
        }

        override fun getItemCount(): Int {
            return if (com.cashgate.chobi.model.GetSet.getLevel() >= 60) 3 else 4
        }
    }

    // Adapter class (referenced by Fragment)
    class EffectAdapter(private val list: MutableList<Any>, private val tabType: Int, private val isPurchasedOnly: Boolean = false) :
        RecyclerView.Adapter<RecyclerView.ViewHolder?>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.getContext())
            if (tabType == 0) {
                return CrownViewHolder(
                    inflater.inflate(
                        R.layout.item_crown_entrance,
                        parent,
                        false
                    )
                )
            } else if (tabType == 1) {
                return EntranceViewHolder(
                    inflater.inflate(
                        R.layout.item_entrance_effect,
                        parent,
                        false
                    )
                )
            } else if (tabType == 2) {
                return ColorViewHolder(inflater.inflate(R.layout.item_color_swatch, parent, false))
            } else {
                return VerifyViewHolder(inflater.inflate(R.layout.item_verify_card, parent, false))
            }
        }

        private val SELECTION_PAYLOAD = "selection"

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            onBindViewHolder(holder, position, mutableListOf<Any>())
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int, payloads: MutableList<Any>) {
            // When only selection changed, do partial update to avoid re-loading images/animations
            if (payloads.isNotEmpty() && payloads.contains(SELECTION_PAYLOAD)) {
                val anyModel = list[position]
                var isSelected = false
                if (anyModel is ItemListingResponse.Frame) isSelected = anyModel.isSelected
                else if (anyModel is ItemListingResponse.EntranceEffect) isSelected = anyModel.isSelected
                else if (anyModel is ItemListingResponse.PremiumColor) isSelected = anyModel.isSelected
                else if (anyModel is ItemListingResponse.VerifyBadge) isSelected = anyModel.isSelected
                when (holder) {
                    is CrownViewHolder -> holder.ivCheckMark.visibility = if (isSelected) View.VISIBLE else View.GONE
                    is EntranceViewHolder -> holder.ivCheckMark.visibility = if (isSelected) View.VISIBLE else View.GONE
                    is ColorViewHolder -> {
                        holder.ivCheckMark.visibility = if (isSelected) View.VISIBLE else View.GONE
                        holder.vColorStroke.visibility = if (isSelected) View.VISIBLE else View.GONE
                    }
                    is VerifyViewHolder -> { /* No select marking for Verify */ }
                }
                return
            }

            val anyModel = list[position]
            
            val act = holder.itemView.context as? FragmentActivity
            val isDark = if (act is CrownEntranceActivity) act.isDarkMode else if (act is PurchasedPremiumActivity) act.isDarkMode else true
            val textColor = if (isDark) Color.WHITE else Color.BLACK
            val descColor = if (isDark) Color.parseColor("#CCCCCC") else Color.parseColor("#808080")
            val bgRes = if (isDark) R.drawable.bg_item_crown_entrance else R.drawable.bg_item_crown_entrance_light
            
            var isSelected = false
            if (anyModel is ItemListingResponse.Frame) isSelected = anyModel.isSelected
            else if (anyModel is ItemListingResponse.EntranceEffect) isSelected = anyModel.isSelected
            else if (anyModel is ItemListingResponse.PremiumColor) isSelected = anyModel.isSelected
            else if (anyModel is ItemListingResponse.VerifyBadge) isSelected = anyModel.isSelected

            val nameColor = if (isDark) Color.WHITE else if (isSelected) Color.BLACK else Color.GRAY

            if (holder is CrownViewHolder && anyModel is ItemListingResponse.Frame) {
                val h = holder
                h.cardRoot.setBackgroundResource(bgRes)
                h.tvName.setTextColor(nameColor)
                h.tvCoinPrice.setTextColor(textColor)
                h.tvInrPrice.setTextColor(descColor)
                
                h.tvName.text = anyModel.frameTitle
                val (coins, price) = when (anyModel.purchasedDuration) {
                    "month" -> anyModel.oneMonthCoins to anyModel.oneMonthPrice
                    "week" -> anyModel.oneWeekCoins to anyModel.oneWeekPrice
                    else -> anyModel.coins to anyModel.framePrice
                }
                h.tvCoinPrice.text = coins.toString()
                h.tvInrPrice.text = "AED $price"

                Log.e("Good", "onBindViewHolder: "+anyModel.fullImageUrl)

                Glide.with(h.itemView.context)
                    .load(anyModel.fullImageUrl+(anyModel.frameIcon ?: ""))
                    .placeholder(R.mipmap.ic_launcher_round)
                    .into(h.svgaImage)


                //playGiftAnimation(anyModel.fullImageUrl, h.svgaImage, holder.itemView.context)
                h.ivCheckMark.visibility = if (isSelected) View.VISIBLE else View.GONE
                
                if (isPurchasedOnly) {
                    h.priceLay.visibility = View.GONE
                    h.tvInrPrice.visibility = View.GONE
                    h.itemView.setOnClickListener {
                        (act as? PurchasedPremiumActivity)?.showFrameEquipDialog(anyModel)
                    }
                } else {
                    h.priceLay.visibility = View.VISIBLE
                    h.tvInrPrice.visibility = View.VISIBLE
                    h.itemView.setOnClickListener {
                        (act as? CrownEntranceActivity)?.showFramePayDialog(anyModel)
                    }
                }
            }
            else if (holder is EntranceViewHolder && anyModel is ItemListingResponse.EntranceEffect) {
                holder.cardRoot.setBackgroundResource(bgRes)
                holder.tvName.setTextColor(nameColor)
                holder.tvInrPrice.setTextColor(descColor)
            
                holder.tvName.text = anyModel.entranceEffectTitle
                val (coins, price) = when (anyModel.purchasedDuration) {
                    "month" -> anyModel.oneMonthCoins to anyModel.oneMonthPrice
                    "week" -> anyModel.oneWeekCoins to anyModel.oneWeekPrice
                    else -> anyModel.coins to anyModel.price
                }
                holder.tvCoinPrice.text = coins.toString()
                holder.tvInrPrice.text = "AED $price"

                Glide.with(holder.itemView.context)
                    .load(anyModel.fullImageUrl) // Note: using icon URL for list view
                    .placeholder(R.mipmap.ic_launcher_round)
                    .into(holder.imageView)

                holder.ivCheckMark.visibility = if (isSelected) View.VISIBLE else View.GONE

                if (isPurchasedOnly) {
                    holder.priceLay.visibility = View.GONE
                    holder.tvInrPrice.visibility = View.GONE
                    holder.itemView.setOnClickListener {
                        if (anyModel.isSelected) {
                            Toast.makeText(holder.itemView.context, holder.itemView.context.getString(R.string.already_equipped), Toast.LENGTH_SHORT).show()
                        } else {
                            (act as? PurchasedPremiumActivity)?.showEquipDialog(anyModel) ?: Toast.makeText(holder.itemView.context, "Item equipped!", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    holder.priceLay.visibility = View.VISIBLE
                    holder.tvInrPrice.visibility = View.VISIBLE
                    holder.itemView.setOnClickListener {
                        (act as? CrownEntranceActivity)?.showPayDialog(anyModel)
                    }
                }
            } else if (holder is ColorViewHolder && anyModel is ItemListingResponse.PremiumColor) {
                val h = holder
                h.contentMain.setBackgroundResource(bgRes)
                h.tvColorName.text = anyModel.colourTitle
                h.tvColorName.setTextColor(nameColor)
                val colorCoins = when (anyModel.purchasedDuration) {
                    "month" -> anyModel.oneMonthCoins
                    "week" -> anyModel.oneWeekCoins
                    else -> anyModel.coins
                }
                h.tvCoinPrice.text = colorCoins.toString()
                h.tvCoinPrice.setTextColor(textColor)
                
                if (isPurchasedOnly) {
                    h.priceLay.visibility = View.GONE
                } else {
                    h.priceLay.visibility = View.VISIBLE
                }

                val sColor = if (!anyModel.colourCode.isNullOrEmpty()) anyModel.colourCode!![0] else "#000000"
                val eColor = if (anyModel.colourCode != null && anyModel.colourCode!!.size > 1) anyModel.colourCode!![1] else sColor
                val startInt = try { Color.parseColor(if (sColor.startsWith("#")) sColor else "#$sColor") } catch (e: Exception) { Color.BLACK }
                val endInt = try { Color.parseColor(if (eColor.startsWith("#")) eColor else "#$eColor") } catch (e: Exception) { Color.BLACK }
                
                val bg = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(startInt, endInt)
                )
                bg.setShape(GradientDrawable.OVAL)
                h.vColor.background = bg
                h.ivCheckMark.visibility = if (isSelected) View.VISIBLE else View.GONE
                h.vColorStroke.visibility = if (isSelected) View.VISIBLE else View.GONE
                h.itemView.setOnClickListener {
                    toggleSelection(position, holder.itemView.context)
                }
            } else if (holder is VerifyViewHolder && anyModel is ItemListingResponse.VerifyBadge) {
                val h = holder
                h.root.setBackgroundResource(bgRes)
                h.tvVerify.text = anyModel.verifytickTitle ?: "Verify tick"
                h.tvVerify.setTextColor(nameColor)
                val verifyCoins = when (anyModel.purchasedDuration) {
                    "month" -> anyModel.oneMonthCoins
                    "week" -> anyModel.oneWeekCoins
                    else -> anyModel.coins
                }
                h.tvCoinPrice.text = verifyCoins.toString()
                h.tvCoinPrice.setTextColor(textColor)

                if (isPurchasedOnly) {
                    h.priceLay.visibility = View.GONE
                } else {
                    h.priceLay.visibility = View.VISIBLE
                }

                
                Glide.with(h.itemView.context)
                    .load(anyModel.fullImageUrl)
                    .placeholder(R.drawable.ic_verify_tick_blue)
                    .into(h.ivVerifyTick)

                h.itemView.setOnClickListener {
                    toggleSelection(position, holder.itemView.context)
                }
            }
        }

        private fun toggleSelection(position: Int, context: Context) {
            var oldSelectedPos = -1
            list.forEachIndexed { idx, model ->
                if (model is ItemListingResponse.Frame) {
                    if (model.isSelected) oldSelectedPos = idx
                    model.isSelected = false
                } else if (model is ItemListingResponse.EntranceEffect) {
                    if (model.isSelected) oldSelectedPos = idx
                    model.isSelected = false
                } else if (model is ItemListingResponse.PremiumColor) {
                    if (model.isSelected) oldSelectedPos = idx
                    model.isSelected = false
                } else if (model is ItemListingResponse.VerifyBadge) {
                    if (model.isSelected) oldSelectedPos = idx
                    model.isSelected = false
                }
            }

            val current = list[position]
            if (current is ItemListingResponse.Frame) current.isSelected = true
            else if (current is ItemListingResponse.EntranceEffect) current.isSelected = true
            else if (current is ItemListingResponse.PremiumColor) current.isSelected = true
            else if (current is ItemListingResponse.VerifyBadge) current.isSelected = true

            // Use partial refresh to avoid re-loading images/animations on adjacent items
            if (oldSelectedPos >= 0) notifyItemChanged(oldSelectedPos, SELECTION_PAYLOAD)
            notifyItemChanged(position, SELECTION_PAYLOAD)
            
            if (isPurchasedOnly) {
                if (context is PurchasedPremiumActivity) {
                    context.equipItem(list[position])
                } else {
                    Toast.makeText(context, "Item equipped successfully!", Toast.LENGTH_SHORT).show()
                }
            } else if (context is CrownEntranceActivity) {
                context.showBuyBottomSheet(list[position])
            }
        }

        override fun getItemCount(): Int {
            return list.size
        }

        fun updateData(newData: List<Any>) {
            list.clear()
            list.addAll(newData)
            notifyDataSetChanged()
        }

        internal class CrownViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            var cardRoot: View
            var svgaImage: ImageView
            var ivCheckMark: ImageView
            var tvName: TextView
            var tvCoinPrice: TextView
            var tvInrPrice: TextView
            var priceLay: View

            init {
                cardRoot = v.findViewById<View>(R.id.cardRoot)
                svgaImage = v.findViewById<ImageView>(R.id.svgaImage)
                ivCheckMark = v.findViewById<ImageView>(R.id.ivCheckMark)
                tvName = v.findViewById<TextView>(R.id.tvName)
                tvCoinPrice = v.findViewById<TextView>(R.id.tvCoinPrice)
                tvInrPrice = v.findViewById<TextView>(R.id.tvInrPrice)
                priceLay = v.findViewById<View>(R.id.priceLay)
            }
        }

        class EntranceViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            val cardRoot: View = v.findViewById(R.id.cardRoot)
            val imageView: ImageView = v.findViewById(R.id.ivEffectPreview)
            val ivCheckMark: ImageView = v.findViewById(R.id.ivCheckMark)
            val tvName: TextView = v.findViewById(R.id.tvName)
            val tvCoinPrice: TextView = v.findViewById(R.id.tvCoinPrice)
            val tvInrPrice: TextView = v.findViewById(R.id.tvInrPrice)
            val priceLay: View = v.findViewById(R.id.priceLay)
        }

        internal class ColorViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            var cardRoot: View
            var vColor: View
            var vColorStroke: View
            var tvColorName: TextView
            var tvCoinPrice: TextView
            var ivCheckMark: ImageView
            var priceLay: View
            lateinit var contentMain: RelativeLayout

            init {
                cardRoot = v.findViewById<View>(R.id.cardRoot)
                vColor = v.findViewById<View>(R.id.vColor)
                vColorStroke = v.findViewById<View>(R.id.vColorStroke)
                tvColorName = v.findViewById<TextView>(R.id.tvColorName)
                tvCoinPrice = v.findViewById<TextView>(R.id.tvCoinPrice)
                ivCheckMark = v.findViewById<ImageView>(R.id.ivCheckMark)
                priceLay = v.findViewById<View>(R.id.priceLay)
                contentMain = v.findViewById<RelativeLayout>(R.id.contentMain)
            }
        }

        internal class VerifyViewHolder(v: View) : RecyclerView.ViewHolder(v) {
            var root: View
            var tvVerify: TextView
            var tvCoinPrice: TextView
            var ivVerifyTick: ImageView
            var priceLay: View

            init {
                root = v.findViewById<View>(R.id.root)
                tvVerify = v.findViewById<TextView>(R.id.tvVerify)
                tvCoinPrice = v.findViewById<TextView>(R.id.tvCoinPrice)
                ivVerifyTick = v.findViewById<ImageView>(R.id.ic_verify_tick)
                priceLay = v.findViewById<View>(R.id.priceLay)
            }
        }
    }
}