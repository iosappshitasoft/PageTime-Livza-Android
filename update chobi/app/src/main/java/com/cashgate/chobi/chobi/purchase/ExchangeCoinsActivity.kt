package com.cashgate.chobi.chobi.purchase

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.icu.util.TimeZone
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseFragmentActivity
import com.cashgate.chobi.chobi.DialogCreditGems
import com.cashgate.chobi.chobi.adapters.CoinsExchangeAdapter
import com.cashgate.chobi.databinding.ActivityExchangeCoinsBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.helper.callback.OnOkCancelClickListener
import com.cashgate.chobi.model.ConvertGiftRequest
import com.cashgate.chobi.model.ConvertGiftResponse
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileRequest
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.model.coin_exchange.CoinExchange
import com.cashgate.chobi.model.coin_exchange.ExchangesList
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.TransparentProgressDialog
import com.cashgate.chobi.utils.Util
import com.cashgate.chobi.utils.api.ApiClient
import com.cashgate.chobi.utils.api.ApiInterface
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ExchangeCoinsActivity : BaseFragmentActivity(), CoinsExchangeAdapter.CoinExchangeClick {

    companion object{
        private const val TAG = "ExchangeCoinsActivity"
    }
    var selectedExchangeValue:ExchangesList?=null
    lateinit var bind: ActivityExchangeCoinsBinding
    lateinit var api:ApiInterface
    var profileResponse:ProfileResponse?=null
    var adapter: CoinsExchangeAdapter?=null
    var exchangeList: List<ExchangesList> = ArrayList()
    var from = "coins"

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        bind= ActivityExchangeCoinsBinding.inflate(layoutInflater)
        setContentView(bind.root)
        api = ApiClient.getClient(this).create(ApiInterface::class.java)
        from = intent.getStringExtra("for").toString()
        CommonFun.changesStatusBarColor(this@ExchangeCoinsActivity,true)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bind.backBtn.scaleX = if(LocaleManager.isRTL()) -1f else 1f

        bind.backBtn.setOnClickListener {
            App.preventMultipleClick(it)
            finish()
        }

        bind.btnCustom.setOnClickListener{
            App.preventMultipleClick(it)
            // Clear selection
            selectedExchangeValue = null

            // Refresh adapter to remove selection from UI
            adapter?.clearSelection()
            BtmsheetCustomExchange.getInstance(
                this@ExchangeCoinsActivity,
                supportFragmentManager,
                from,
                profileResponse,
                onBtnExchangeClicked = { coins, amount ->
                    val cleanedAmount = amount.replace("$", "").trim()
                //  showConfirmDialog(amount,coins)
                    showConfirmDialog(cleanedAmount,coins)
                }
            )
        }
        bind.btnExchange.setOnClickListener {
            App.preventMultipleClick(it)
            if(selectedExchangeValue == null) {
               /* BtmsheetCustomExchange.getInstance(
                    this@ExchangeCoinsActivity,
                    supportFragmentManager,
                    from,
                    profileResponse,
                    onBtnExchangeClicked = { coins, amount ->
                        showConfirmDialog(amount,coins)
                    }
                )*/
                it.setEnabled(true)
                Toast.makeText(this@ExchangeCoinsActivity,getString(R.string.kindly_select_any_one_of_package_forexchange),Toast.LENGTH_SHORT)
                    .show()
            }else{
                selectedExchangeValue?.let { it1 -> showConfirmDialog(it1.amount.toString(),it1.coinCount.toString()) }
            }
        }

        getCoinExchangeList()
        setAdapter()
        setValues()
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }

    private fun getCoinExchangeList(type:String="",coins:String="", amount:String=""){
        if(NetworkReceiver.isConnected()){
            api.coinExchange(
                GetSet.getUserId(),
                type,
                coins,
                amount,""
            ).enqueue(object:Callback<CoinExchange>{
                override fun onResponse(
                    call: Call<CoinExchange>,
                    response: Response<CoinExchange>
                ) {
                    if(response.isSuccessful){
                        Log.e(TAG, "onResponse: getCoinExchangeList  "+Gson().toJson(response.body()) )
                        val res = response.body()
                        if(res!=null && res.status == Constants.TAG_TRUE){
                            if(type.isNullOrEmpty()){
                                exchangeList = res.exchangesList
                                adapter?.setItems(exchangeList)
                            }
                        }

                    }
                }

                override fun onFailure(call: Call<CoinExchange>, t: Throwable) {
                    Log.e(TAG, "onFailure: getCoinExchangeList ",t )
                }

            })
        }
    }

    private fun setAdapter(){
        adapter = CoinsExchangeAdapter(this,"")
        adapter?.setItems(exchangeList)
        adapter?.setOnItemClickListener(this)
        bind.recyclerView.adapter = adapter
    }

    private fun setValues(){
        profileResponse =  intent.getSerializableExtra("data") as? ProfileResponse

        profileResponse?.let { profile->

            val amount =   getString(R.string.amount, profile.moneyCurrencySymbol, profile.moneyPriceValue.toString())
            bind.amountTV.text = amount
            bind.availableCoinsTV.text = getString(R.string.available_s_s_coins,amount,Util.formatArToNumber(profile.coin_count_for_exchange).toString())
        }
    }

    override fun onCoinExchangeClick(exchangesList: ExchangesList) {
        selectedExchangeValue = exchangesList
    }


    private var dialog: AlertDialog? = null

    @RequiresApi(Build.VERSION_CODES.N)
    private fun showConfirmDialog(
        exchangeAmount: String,
        exchangeCoin: String
    ) {
        val builder = AlertDialog.Builder(this@ExchangeCoinsActivity)
        builder.setMessage(getString(R.string.convert_gifts_to_gems_desc))
        builder.setCancelable(false)
        builder.setPositiveButton(
            getString(R.string.yes)
        ) { dialog, which ->
            if (AdminData.withDrawl.equals("manual", ignoreCase = true)) {
                convertGems( exchangeAmount, exchangeCoin)
            } else {
                convertGems( exchangeAmount, exchangeCoin)
            }
            dialog.dismiss()
        }
        builder.setNegativeButton(
            getString(R.string.no)
        ) { dialog, which ->
            bind.btnExchange.setEnabled(true)
            dialog.cancel() }
        dialog = builder.create()
        dialog?.show()
        var typeface: Typeface? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            resources.getFont(R.font.font_regular)
        } else {
            ResourcesCompat.getFont(this, R.font.font_regular)
        }
        val textView: TextView? = dialog?.findViewById(android.R.id.message)
        textView?.setTypeface(typeface)

        val btn1: Button? = dialog?.findViewById<Button>(android.R.id.button1)
        btn1?.setTypeface(typeface)

        val btn2: Button? = dialog?.findViewById<Button>(android.R.id.button2)
        btn2?.setTypeface(typeface)
    }


    @RequiresApi(Build.VERSION_CODES.N)
    fun convertGems(amount:String, coins: String){
        if(NetworkReceiver.isConnected()){
            TransparentProgressDialog.showProgressDialog(this)
            val request = ConvertGiftRequest().apply {
                userId = GetSet.getUserId()
                payment_method = ""
                type = Constants.TAG_GEMS
                exchange_amount = amount
                exchange_coin = coins
                game = ""
                time_zone = TimeZone.getDefault().id
                device_id = App.getDeviceId(this@ExchangeCoinsActivity)
            }
            Log.e("Checking", "Enters into withdraw api function3" + Gson().toJson(request))
            api.convertGifts(request)
                .enqueue(object :Callback<ConvertGiftResponse>{
                    override fun onResponse(
                        call: Call<ConvertGiftResponse>,
                        response: Response<ConvertGiftResponse>
                    ) {
                        if(response.isSuccessful){
                            Log.e(TAG, "onResponse:convertGems "+Gson().toJson(response.body()) )
                            val res = response.body()
                            res?.let {
                                if(it.status == Constants.TAG_TRUE){
                                    GetSet.setGems(it.totalGems)
                                    SharedPref.putFloat(SharedPref.GEMS,GetSet.getGems())
                                    showAlertDialog(getString(R.string.gems_purchase_response),true)
                                }else{
                                    Toast.makeText(this@ExchangeCoinsActivity,getString(R.string.recent_logged_in_device_only_allowed_for_coin_exchange),Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                        TransparentProgressDialog.hideProgress()
                    }

                    override fun onFailure(call: Call<ConvertGiftResponse>, t: Throwable) {
                        TransparentProgressDialog.hideProgress()
                        Log.e(TAG, "onFailure: convertGems::::",t)
                    }

                })
        }
    }

    private fun showAlertDialog(message: String, finishActivity: Boolean) {
       val alertDialog = DialogCreditGems()
        alertDialog.context = this@ExchangeCoinsActivity
        alertDialog.setCancelable(false)
        alertDialog.message = message
        alertDialog.setCallBack(object : OnOkCancelClickListener {
            override fun onOkClicked(o: Any) {
                alertDialog.dismissAllowingStateLoss()
                if (finishActivity) {
                   // finish()
                    val resultIntent = Intent()
                    setResult(Activity.RESULT_OK, resultIntent)
                    finish()
                }
            }

            override fun onCancelClicked(o: Any) {
                alertDialog.dismissAllowingStateLoss()
                if (finishActivity) {
                    finish()
                }
            }
        })
       // alertDialog.show(supportFragmentManager, TAG)
        /*if (!supportFragmentManager.isStateSaved) {
            alertDialog.show(supportFragmentManager, TAG)
        }*/

        if (!isFinishing && !isDestroyed) {
            alertDialog.show(supportFragmentManager, TAG)
        }
    }

    fun getProfile(){
        if(NetworkReceiver.isConnected()){
            TransparentProgressDialog.showProgressDialog(this)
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
                                setValues()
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

    override fun onResume() {
        super.onResume()
//        getProfile()
    }
}