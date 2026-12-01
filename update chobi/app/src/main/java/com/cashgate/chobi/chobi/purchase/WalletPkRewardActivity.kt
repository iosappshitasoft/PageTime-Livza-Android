package com.cashgate.chobi.chobi.purchase

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseFragmentActivity
import com.cashgate.chobi.chobi.TransactionDetailsActivity
import com.cashgate.chobi.chobi.adapters.PurchaseHistoryAdapter
import com.cashgate.chobi.chobi.adapters.PurchaseHistoryAdapter.OnTransactionItemClick
import com.cashgate.chobi.databinding.ActivityWalletPkRewardBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileRequest
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.model.purchase_history.PurchaseHistory
import com.cashgate.chobi.model.purchase_history.Results
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.TransparentProgressDialog
import com.cashgate.chobi.utils.Util
import com.cashgate.chobi.utils.api.ApiClient
import com.cashgate.chobi.utils.api.ApiInterface
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.TimeZone

class WalletPkRewardActivity : BaseFragmentActivity(), OnTransactionItemClick {

    companion object{
        private const val TAG = "WalletActivity"
    }
    lateinit var bind: ActivityWalletPkRewardBinding
    lateinit var api:ApiInterface
    var profileResponse:ProfileResponse?=null
    var historyAdapter:PurchaseHistoryAdapter?=null
    var purchaseHistoryList: List<Results> =ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityWalletPkRewardBinding.inflate(layoutInflater)
        setContentView(bind.root)
        CommonFun.setFullScreenActivity(this)
        api = ApiClient.getClient(this).create(ApiInterface::class.java)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }
        bind.backBtn.scaleX = if(LocaleManager.isRTL()) -1f else 1f
        bind.blur1.scaleX = if(LocaleManager.isRTL()) -1f else 1f
        bind.blur2.scaleX = if(LocaleManager.isRTL()) -1f else 1f

        /* if(AdminData.is_wallet == "0"){
             Toast.makeText(this,getString(R.string.wallet_service_under_maintenance),Toast.LENGTH_SHORT).show()
             finish()
         }*/

        Glide.with(this)
            .load(GetSet.getUserImage())
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(bind.userImage)

        getProfile()
        setPurchaseHistoryAdapter()
        getPurchaseHistory()
        initClickListeners()
    }

    private fun setPurchaseHistoryAdapter(){
        historyAdapter = PurchaseHistoryAdapter(this@WalletPkRewardActivity,true)
        historyAdapter?.setItems(purchaseHistoryList)
        historyAdapter?.setOnItemClickListener(this@WalletPkRewardActivity)
        bind.recyclerView.adapter = historyAdapter
    }

    private fun setFilterText(type:String){

        bind.filterTxt.text = when(type){
            "purchase"->getString(R.string.purchase_of_coins)
            "gifttomoney"->getString(R.string.withdrawal)
            "coinexchange"->getString(R.string.gift_to_coin)
            else-> getString(R.string.all)
        }

    }

    private fun getPurchaseHistory(type:String="all"){
        if(NetworkReceiver.isConnected()){
            setFilterText(type)
            api.getPurchaseHistory(
                GetSet.getUserId(),
                "game",
                TimeZone.getDefault().id
            ).enqueue(object:Callback<PurchaseHistory>{
                override fun onResponse(
                    call: Call<PurchaseHistory>,
                    response: Response<PurchaseHistory>
                ) {
                    if(response.isSuccessful){
                        Log.e(TAG, "onResponse:getPurchaseHistory "+Gson().toJson(response.body()) )
                        if(response.body()!=null&& response.body()?.status == Constants.TAG_TRUE){
                            response.body()?.let {
                                if(it.results.isNullOrEmpty().not()){
                                    purchaseHistoryList = it.results
                                    historyAdapter?.setItems(purchaseHistoryList)
                                }
                            }
                        }
                    }
                }
                override fun onFailure(call: Call<PurchaseHistory>, t: Throwable) {
                    Log.e(TAG, "onFailure: getPurchaseHistory::",t )
                }
            })
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }

    fun getProfile(){
        if(NetworkReceiver.isConnected()){
            // TransparentProgressDialog.showProgressDialog(this)
            if (!(this as Activity).isFinishing && !isDestroyed) {
                TransparentProgressDialog.showProgressDialog(this)
            }

            val request = ProfileRequest().apply {
                userId = GetSet.getUserId()
                profileId = GetSet.getUserId()
                lang = if(LocaleManager.isRTL())"ar" else "en"
            }
            Log.e(TAG, "getProfile: ::::Params:::"+ Gson().toJson(request) )
            api.getProfile(request)
                .enqueue(object:Callback<ProfileResponse>{
                    override fun onResponse(
                        call: Call<ProfileResponse>,
                        response: Response<ProfileResponse>
                    ) {
                        if(response.isSuccessful){
                            Log.e(TAG, "getProfile onResponse: ${Gson().toJson(response.body())}")
                            profileResponse = response.body()
                            if(profileResponse!=null && profileResponse?.status==Constants.TAG_TRUE){
                                setEarnings()
                            }
                        }
                        TransparentProgressDialog.hideProgress()
                    }

                    override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                        Log.e(TAG, "getProfile onFailure: ",t )
                        TransparentProgressDialog.hideProgress()
                    }

                })

        }
    }

    fun setEarnings(){
        val giftEarning:Double = Util.formatArToNumber(profileResponse?.coin_count_for_exchange.toString()).toDouble()

        if(giftEarning>0){
            /*  val priceValue = if(profileResponse?.moneyPriceValue.toString().length>5){
                  profileResponse?.moneyPriceValue?.let { Util.formatNumberToAbbreviation(it.toLong()) }
              }else{
                  profileResponse?.moneyPriceValue
              }
              val coinValue = if(profileResponse?.coin_count_for_exchange.toString().length>5){
                  profileResponse?.coin_count_for_exchange?.let { Util.formatNumberToAbbreviation(it.toLong()) }
              }else{
                  profileResponse?.coin_count_for_exchange
              }
              bind.amountTV.text = "${profileResponse?.moneyCurrencySymbol} ${priceValue}"
              bind.coinsTV.text = "${coinValue}"*/

            val priceValue = if(profileResponse?.game_earnings.toString().length>5){
                profileResponse?.game_earnings?.let { Util.formatNumberToAbbreviation(it.toLong()) }
            }else{
                profileResponse?.game_earnings
            }
            val coinValue = if(profileResponse?.lockin_cash.toString().length>5){
                profileResponse?.lockin_cash?.let { Util.formatNumberToAbbreviation(it.toLong()) }
            }else{
                profileResponse?.lockin_cash
            }

            bind.amountTV.text = "${priceValue}"
            /* bind.coinsTV.text = "${coinValue}"*/
            bind.coinsTV.text = "$ ${coinValue}"

            val rewardsText = getString(R.string.rewards_text, profileResponse?.coin_count_for_exchange.toString())
            val availableRedeemText = getString(R.string.available_redeem,  "${profileResponse?.game_earnings.toString()}")
            val craftedRewardText = getString(R.string.reward_crafted,  "$ ${profileResponse?.lockin_cash.toString()}")

            bind.txtRewardsEarned.text = rewardsText
            bind.txtAvailableamountforredeem.text = availableRedeemText
            bind.txtCraftedrewards.text = craftedRewardText


        }else{
            bind.amountTV.text = "$ 00"
            bind.coinsTV.text = "00"

            bind.txtRewardsEarned.text = "0"
            bind.txtAvailableamountforredeem.text = "$ 0"
            bind.txtCraftedrewards.text = "$ 0"
        }


        if(profileResponse?.withdraw_72hr.equals("1")){
            bind.txtCraftedrewards.visibility = View.VISIBLE
        }else{
            bind.txtCraftedrewards.visibility = View.GONE
        }
    }

    fun initClickListeners(){
        bind.backBtn.setOnClickListener{
            App.preventMultipleClick(it)
            onBackPressed()
        }

        bind.filterBtn.setOnClickListener {
            App.preventMultipleClick(it)
            BtmsheetTransactionFilter.getInstance(
                this@WalletPkRewardActivity,
                supportFragmentManager,
                onItemClicked = {type->
                    getPurchaseHistory(type)
                }
            )
        }

        bind.filterTxt.setOnClickListener {
            App.preventMultipleClick(it)
            BtmsheetTransactionFilter.getInstance(
                this@WalletPkRewardActivity,
                supportFragmentManager,
                onItemClicked = {type->
                    getPurchaseHistory(type)
                }
            )
        }

        bind.amountTV.setOnClickListener {
            if(bind.amountTV.text.toString() != "0" && bind.amountTV.text.toString() != "0.0" ) {
                App.preventMultipleClick(it)
                Intent(this@WalletPkRewardActivity, ExchangeGameCoinsActivity::class.java)
                    .apply {
                        putExtra("data", profileResponse)
                        startActivity(this)
                    }
            }else{
                Toast.makeText(this,getString(R.string.no_coins_available),Toast.LENGTH_SHORT).show()
            }
        }
        bind.coinsTV.setOnClickListener {
            App.preventMultipleClick(it)
            Intent(this@WalletPkRewardActivity,RewardsActivity::class.java)
                .apply {
                    putExtra("data",profileResponse)
                    startActivity(this)
                }
        }
    }

    override fun onItemClick(results: Results?) {
        Intent(this@WalletPkRewardActivity,TransactionDetailsActivity::class.java)
            .apply {
                putExtra("data",results)
                startActivity(this)
            }
    }

    override fun onResume() {
        super.onResume()
        // getProfile()
        Handler(Looper.getMainLooper()).postDelayed({
            getProfile()
        }, 2000) // Delay in milliseconds
    }
}