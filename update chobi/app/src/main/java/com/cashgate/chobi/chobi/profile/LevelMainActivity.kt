package com.cashgate.chobi.chobi.profile

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun.changesStatusBarColor
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.databinding.ActivityLevelMainBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.Util
import com.cashgate.chobi.utils.api.ApiInterface
import com.cashgate.chobi.utils.api.ApiClient
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LevelMainActivity : BaseActivity() {

    companion object{
        private const val TAG = "LevelMainActivity"
    }

    lateinit var levelPagerAdapter: LevelPagerAdapter

    lateinit var bind : ActivityLevelMainBinding
    lateinit var apiInterface: ApiInterface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityLevelMainBinding.inflate(layoutInflater)
        setContentView(bind.root)
        changesStatusBarColor(this, true)
        apiInterface = ApiClient.getClient(this).create(ApiInterface::class.java)

        bind.back.setOnClickListener{onBackPressed()}

        // Prevent ViewPager2 from trying to restore stale Fragment state
        bind.viewPager.isSaveEnabled = false

        bind.back.scaleX = if (LocaleManager.isRTL()) -1F else 1F

        getLevels()

        Glide.with(this@LevelMainActivity)
            .load(GetSet.getUserImage())
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(bind.profilePic)

    }

    fun getLevels(){
        showLoading()
        apiInterface.getLevels(GetSet.getUserId())
            .enqueue(object : Callback<LevelsModel> {
                override fun onResponse(call: Call<LevelsModel>, response: Response<LevelsModel>) {
                    hideLoading()
                    if (response.isSuccessful){
                        if (response.body()!=null){
                            val levels = response.body()
                            when (levels?.status){
                                Constants.TAG_TRUE ->{
                                    bind.myLevel.setText(Util.formatNumberToAbbreviation(levels.myCoins.toLong())+"")
                                    val tier = calculateTier(levels.level)
                                    Log.e(TAG, "onResponse: :::::"+tier+":::"+levels.level )
                                    setStepperView(tier,levels)
                                }else->{
                                Toast.makeText(this@LevelMainActivity,getString(R.string.something_went_wrong),Toast.LENGTH_SHORT).show()
                            }

                            }
                        }
                    }
                }

                override fun onFailure(call: Call<LevelsModel>, t: Throwable) {
                    t.printStackTrace()
                    Log.e(TAG, "onFailure: ::::::::getLevels:::"+t )
                    hideLoading()
                }

            })
    }

    private fun setStepperView(tier: Int, levels: LevelsModel) {
        Log.e(TAG, "onResponse: :::::"+tier+":::"+levels.level )

        // Clear any previous adapter to drop saved state
        if (bind.viewPager.adapter != null) {
            bind.viewPager.adapter = null
        }
        levelPagerAdapter = LevelPagerAdapter(this@LevelMainActivity,levels)
        levelPagerAdapter.stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        bind.viewPager.offscreenPageLimit = 6
        bind.viewPager.adapter = levelPagerAdapter
        bind.viewPager.setCurrentItem(tier-1,true)

        when (tier) {
            1->{
                bind.lvl1indicator.alpha = 1.0f
                bind.lvl2indicator.alpha = 0.5f
                bind.lvl3indicator.alpha = 0.5f
                bind.lvl4indicator.alpha = 0.5f
                bind.lvl5indicator.alpha = 0.5f
                bind.lvl6indicator.alpha = 0.5f
            }
            2->{
                bind.lvl1indicator.alpha = 1.0f
                bind.lvl2indicator.alpha = 1.0f
                bind.lvl3indicator.alpha = 0.5f
                bind.lvl4indicator.alpha = 0.5f
                bind.lvl5indicator.alpha = 0.5f
                bind.lvl6indicator.alpha = 0.5f
            }
            3->{
                bind.lvl1indicator.alpha = 1.0f
                bind.lvl2indicator.alpha = 1.0f
                bind.lvl3indicator.alpha = 1.0f
                bind.lvl4indicator.alpha = 0.5f
                bind.lvl5indicator.alpha = 0.5f
                bind.lvl6indicator.alpha = 0.5f
            }
            4->{
                bind.lvl1indicator.alpha = 1.0f
                bind.lvl2indicator.alpha = 1.0f
                bind.lvl3indicator.alpha = 1.0f
                bind.lvl4indicator.alpha = 1.0f
                bind.lvl5indicator.alpha = 0.5f
                bind.lvl6indicator.alpha = 0.5f
            }
            5->{
                bind.lvl1indicator.alpha = 1.0f
                bind.lvl2indicator.alpha = 1.0f
                bind.lvl3indicator.alpha = 1.0f
                bind.lvl4indicator.alpha = 1.0f
                bind.lvl5indicator.alpha = 1.0f
                bind.lvl6indicator.alpha = 0.5f
            }
            else ->{
                bind.lvl1indicator.alpha = 1.0f
                bind.lvl2indicator.alpha = 1.0f
                bind.lvl3indicator.alpha = 1.0f
                bind.lvl4indicator.alpha = 1.0f
                bind.lvl5indicator.alpha = 1.0f
                bind.lvl6indicator.alpha = 1.0f
            }
        }
    }

    fun calculateTier(level: Int): Int {
        return when (level) {
            in 1..9 -> 1
            in 10..19 -> 2
            in 20..29 -> 3
            in 30..39 -> 4
            in 40..49 -> 5
            in 50..60 -> 6
            else -> 6
        }
    }

    fun showLoading() {
        bind.progressBar.visibility = View.VISIBLE
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        )
    }

    fun hideLoading() {
        bind.progressBar.visibility = View.GONE
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
    }
    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }

}