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
import android.view.WindowManager
import android.widget.Toast
import android.widget.ImageView
import android.widget.TextView
import android.widget.RadioButton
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
import com.cashgate.chobi.addon.livestream.external.utils.GetSet
import com.cashgate.chobi.model.ItemListingResponse
import com.google.android.material.tabs.TabItem
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import im.zego.zegoexpress.ZegoExpressEngine
import im.zego.zegoexpress.ZegoMediaPlayer
import im.zego.zegoexpress.callback.IZegoMediaPlayerLoadResourceCallback
import im.zego.zegoexpress.entity.ZegoCanvas
import java.net.URL

class PurchasedPremiumActivity : BaseFragmentActivity() {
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

        tvTitle?.setText(R.string.purchased_premium_effects)

        // Initialize ViewModel
        val apiInterfaceExternal = ApiClient.getClient().create(com.cashgate.chobi.addon.livestream.external.utils.ApiInterface::class.java)
        val apiInterfaceInternal = ApiClient.getClient().create(com.cashgate.chobi.utils.api.ApiInterface::class.java)
        val factory = StreamViewModelFactory(apiInterfaceExternal, apiInterfaceInternal)
        apiViewModel = androidx.lifecycle.ViewModelProvider(this, factory).get(ApiCallViewModel::class.java)

        // Fetch Data - Specific for Purchased Items
        apiViewModel.fetchPurchasedItems()

        btnBack!!.setOnClickListener { finish() }

        btnTheme!!.setOnClickListener {
            toggleTheme()
        }

        val pagerAdapter = EffectPagerAdapter(this)
        viewPager!!.setAdapter(pagerAdapter)
        viewPager!!.offscreenPageLimit = 3

        TabLayoutMediator(
            tabLayout!!,
            viewPager!!,
            TabConfigurationStrategy { tab: TabLayout.Tab?, position: Int ->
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
        
        updateThemeUI()

        // Observe Select Result
        apiViewModel.selectResult.observe(this) { response ->
            if (response != null) {
                if (response.status == "true") {
                    Toast.makeText(this, response.message ?: "Item equipped successfully!", Toast.LENGTH_SHORT).show()
                    // Reload data to show checkmark
                    apiViewModel.fetchPurchasedItems()
                } else {
                    Toast.makeText(this, response.message ?: "Failed to equip item", Toast.LENGTH_SHORT).show()
                }
                apiViewModel.resetSelectResult()
            }
        }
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
            btnTheme?.setText(R.string.light)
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
            btnTheme?.setText(R.string.dark)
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
    fun showFrameEquipDialog(model: ItemListingResponse.Frame) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = layoutInflater.inflate(R.layout.dialog_pay_effect, null)
        dialog.setContentView(view)

        dialog.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            val params = it.attributes
            params.width = (resources.displayMetrics.widthPixels * 0.85).toInt()
            it.attributes = params
        }

        val txDialogPreview = view.findViewById<TextureView>(R.id.txDialogPreview)
        val svgaDialogPreview = view.findViewById<SVGAImageView>(R.id.svgaDialogPreview)
        val tvDialogName = view.findViewById<TextView>(R.id.tvDialogName)
        val btnPay = view.findViewById<TextView>(R.id.btnPay)

        tvDialogName.text = model.frameTitle ?: ""
        btnPay.text = if (model.isSelected) getString(R.string.selected) else getString(R.string.select)
        btnPay.isEnabled = !model.isSelected

        txDialogPreview.visibility = View.GONE
        svgaDialogPreview.visibility = View.VISIBLE

        Log.e("playGiftAnimation", "playGiftAnimation: "+ model.fullImageUrl+model.frameIconSvg)

        playGiftAnimation(model.fullImageUrl+model.frameIconSvg, svgaDialogPreview, this)

        btnPay.setOnClickListener {
            dialog.dismiss()
            equipItem(model)
        }
        dialog.show()
    }

    fun playGiftAnimation(
        isCrownUrl: String?,
        svgaImage: SVGAImageView?,
        context: Context
    ) {
        Log.e("playGiftAnimation", "playGiftAnimation: "+ isCrownUrl)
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

    fun showEquipDialog(model: ItemListingResponse.EntranceEffect) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = layoutInflater.inflate(R.layout.dialog_pay_effect, null)
        dialog.setContentView(view)

        dialog.window?.let {
            it.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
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
        btnPay.text = if (model.isSelected) getString(R.string.selected) else getString(R.string.select)
        btnPay.isEnabled = !model.isSelected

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
            player.stop()
            ZegoExpressEngine.getEngine().destroyMediaPlayer(player)
            dialog.dismiss()
            equipItem(model)
        }

        dialog.setOnDismissListener {
            player.stop()
            ZegoExpressEngine.getEngine().destroyMediaPlayer(player)
        }

        dialog.show()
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

    fun equipItem(model: Any) {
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

        val colorIndex = if (model is ItemListingResponse.PremiumColor) {
            findColorIndex(model)
        } else null

        if (type.isNotEmpty() && !itemId.isNullOrEmpty()) {
            apiViewModel.selectItem(itemId, type, colorIndex)
        } else {
            Toast.makeText(this, getString(R.string.equip_not_supported), Toast.LENGTH_SHORT).show()
        }
    }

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
                return CrownEffectFragment.newInstance(tabType, true)
            }
            return CrownEffectFragment.newInstance(position, true)
        }

        override fun getItemCount(): Int {
            return if (com.cashgate.chobi.model.GetSet.getLevel() >= 60) 3 else 4
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {
    }
}
