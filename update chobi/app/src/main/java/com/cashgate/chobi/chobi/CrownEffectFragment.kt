package com.cashgate.chobi.chobi

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.CrownEntranceActivity.EffectAdapter
import com.cashgate.chobi.model.ItemListingResponse
import com.cashgate.chobi.model.GetSet
import androidx.fragment.app.FragmentActivity

class CrownEffectFragment : Fragment() {
    private var tabType = 0
    private var recyclerView: RecyclerView? = null
    private var btnShowMore: TextView? = null
    private var fragmentRoot: View? = null
    private var effectAdapter: EffectAdapter? = null
    private var isExpanded = false
    private var fullList = mutableListOf<Any>()
    private var isPurchasedOnly = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (getArguments() != null) {
            tabType = requireArguments().getInt("tab_type")
            isPurchasedOnly = requireArguments().getBoolean("is_purchased", false)
        }
        savedInstanceState?.let { isExpanded = it.getBoolean(KEY_EXPANDED, false) }
    }

    override fun onSaveInstanceState(outState: android.os.Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_EXPANDED, isExpanded)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crown_effect, container, false)
        fragmentRoot = view.findViewById<View>(R.id.fragmentRoot)
        recyclerView = view.findViewById<RecyclerView>(R.id.recyclerView)
        btnShowMore = view.findViewById<TextView>(R.id.btnShowMore)
        
        setupRecyclerView(null)
        observeViewModel()
        
        updateTheme()
        return view
    }

    private fun observeViewModel() {
        val act = activity as? FragmentActivity
        val apiViewModel = if (act is CrownEntranceActivity) act.apiViewModel else if (act is PurchasedPremiumActivity) act.apiViewModel else null
        
        if (apiViewModel == null) return

        val liveDataToObserve = if (isPurchasedOnly) apiViewModel.purchasedItems else apiViewModel.itemListings
        
        liveDataToObserve.observe(viewLifecycleOwner) { response ->
            if (response == null) return@observe
            val list = ArrayList<Any>()
            val BASE_URL = "https://d2bocnify50str.cloudfront.net/"

            when (tabType) {
                0 -> { // Crown (Frames)
                    val excludePurchased = (act as? CrownEntranceActivity)?.apiViewModel
                    response.frames?.forEach { frame ->
                        if (isPurchasedOnly || excludePurchased == null || !excludePurchased.isRecentlyPurchased(frame.id.orEmpty())) {
                            frame.fullImageUrl = BASE_URL + (response.framePath ?: "")
                            list.add(frame)
                        }
                    }
                }
                1 -> { // Entrance
                    val excludePurchased = (act as? CrownEntranceActivity)?.apiViewModel
                    response.entranceEffects?.forEach { effect ->
                        if (isPurchasedOnly || excludePurchased == null || !excludePurchased.isRecentlyPurchased(effect.id.orEmpty())) {
                            effect.fullVideoUrl = BASE_URL + (response.entranceEffectPath ?: "") + (effect.entranceEffectVideo ?: "")
                            effect.fullImageUrl = BASE_URL + (response.entranceEffectPath ?: "") + (effect.entranceEffectIcon ?: "")
                            list.add(effect)
                        }
                    }
                }
                2 -> { // Colors
                    response.premiumColor?.forEach { list.add(it) }
                }
                3 -> { // Verify
                    response.verifiedBadges?.forEach { badge ->
                        badge.fullImageUrl = BASE_URL + (response.verifiedPath ?: "") + (badge.verifytickIcon ?: "")
                        list.add(badge)
                    }
                }
            }
            setupRecyclerView(list)
        }
    }

    private fun setupRecyclerView(apiList: ArrayList<Any>?) {
        val list = apiList ?: ArrayList<Any>()
        var spanCount = 3

        spanCount = when(tabType) {
            0 -> 3
            1 -> 2
            2 -> 3
            3 -> 1
            else -> 3
        }

        fullList.clear()
        fullList.addAll(list)

        recyclerView!!.setLayoutManager(GridLayoutManager(getContext(), spanCount))
        
        val maxInitialItems = if (tabType == 0) 12 else if (tabType == 1) 4 else 100
        val shouldSupportShowMore = (tabType == 0 || tabType == 1)
        val initialList: MutableList<Any> = if (shouldSupportShowMore && fullList.size > maxInitialItems && !isExpanded) ArrayList(fullList.take(maxInitialItems)) else ArrayList(fullList)
        
        effectAdapter = EffectAdapter(initialList, tabType, isPurchasedOnly)
        recyclerView!!.setAdapter(effectAdapter)

        if (shouldSupportShowMore && fullList.size > maxInitialItems) {
            btnShowMore?.visibility = View.VISIBLE
            btnShowMore?.text = if (isExpanded) getString(R.string.show_less) else getString(R.string.show_more)
            val icon = if (isExpanded) R.drawable.ic_chevron_up_red else R.drawable.ic_chevron_down_red
            btnShowMore?.setCompoundDrawablesWithIntrinsicBounds(0, 0, icon, 0)
            
            btnShowMore?.setOnClickListener {
                isExpanded = !isExpanded
                btnShowMore?.text = if (isExpanded) getString(R.string.show_less) else getString(R.string.show_more)
                val newIcon = if (isExpanded) R.drawable.ic_chevron_up_red else R.drawable.ic_chevron_down_red
                btnShowMore?.setCompoundDrawablesWithIntrinsicBounds(0, 0, newIcon, 0)
                
                if (isExpanded) {
                    effectAdapter?.updateData(fullList)
                } else {
                    effectAdapter?.updateData(fullList.take(maxInitialItems))
                }
            }
        } else {
            btnShowMore?.visibility = View.GONE
        }
    }

    companion object {
        private const val KEY_EXPANDED = "crown_effect_expanded"

        fun newInstance(tabType: Int, isPurchased: Boolean = false): CrownEffectFragment {
            val fragment = CrownEffectFragment()
            val args = Bundle()
            args.putInt("tab_type", tabType)
            args.putBoolean("is_purchased", isPurchased)
            fragment.setArguments(args)
            return fragment
        }
    }

    fun updateTheme() {
        val act = activity as? FragmentActivity
        val isDark = if (act is CrownEntranceActivity) act.isDarkMode else if (act is PurchasedPremiumActivity) act.isDarkMode else true
        if (isDark) {
            fragmentRoot?.setBackgroundColor(Color.parseColor("#1A1A1A"))
        } else {
            fragmentRoot?.setBackgroundColor(Color.WHITE)
        }
        effectAdapter?.notifyDataSetChanged()
    }
}
