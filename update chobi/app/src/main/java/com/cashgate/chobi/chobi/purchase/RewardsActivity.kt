package com.cashgate.chobi.chobi.purchase

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.addon.livestream.StreamListActivity
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseFragmentActivity
import com.cashgate.chobi.chobi.TransactionDetailsActivity
import com.cashgate.chobi.chobi.adapters.PurchaseHistoryAdapter
import com.cashgate.chobi.databinding.ActivityRewardsBinding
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
import com.permissionx.guolindev.PermissionX
import com.permissionx.guolindev.callback.ExplainReasonCallback
import com.permissionx.guolindev.callback.ForwardToSettingsCallback
import com.permissionx.guolindev.callback.RequestCallback
import com.permissionx.guolindev.request.ExplainScope
import com.permissionx.guolindev.request.ForwardScope
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.TimeZone


class RewardsActivity : BaseFragmentActivity(), PurchaseHistoryAdapter.OnTransactionItemClick {

    companion object{
        private const val TAG = "RewardsActivity"
    }
    private val REQUEST_CODE_EXCHANGE = 1001
    lateinit var bind: ActivityRewardsBinding
    lateinit var api:ApiInterface
    var profileResponse: ProfileResponse?=null
    var historyAdapter: PurchaseHistoryAdapter?=null
    var purchaseHistoryList: List<Results> =ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        bind = ActivityRewardsBinding.inflate(layoutInflater)
        setContentView(bind.root)
        api = ApiClient.getClient(this).create(ApiInterface::class.java)
        CommonFun.changesStatusBarColor(this,true)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setValues()
        initClickListener()
        bind.backBtn.scaleX = if(LocaleManager.isRTL()) -1f else 1f
        setPurchaseHistoryAdapter()
        getPurchaseHistory()
    }

    @SuppressLint("StringFormatMatches")
    private fun setValues(){

//        profileResponse =  intent.getSerializableExtra("data") as? ProfileResponse

           profileResponse?.let { profile->
            bind.amountTV.text = "${profile.moneyCurrencySymbol} ${profile.moneyPriceValue}"
            bind.coinsTV.text = "= ${profile.coin_count_for_exchange}"
            bind.gemsTV.text = "${getString(R.string.available_gems)} ${Util.formatNumberToAbbreviation(profile.availableGems.toString().toLong())}"

            val gems = profile.gem_restrict // This value will come from API

            val message = String.format(getString(R.string.winning_message), gems)

            bind.withdrawLimitTV.text = message
               /*val totalprice = if(profileResponse?.moneyPriceValue.toString().length>5){
                   profileResponse?.moneyPriceValue?.let { Util.formatNumberToAbbreviation(it.toLong()) }
               }else{
                   profileResponse?.moneyPriceValue
               }

               val redeemprice = if(profileResponse?.available_cash.toString().length>5){
                   profileResponse?.available_cash?.let { Util.formatNumberToAbbreviation(it.toLong()) }
               }else{
                   profileResponse?.available_cash
               }
*/
               val totalprice = profileResponse?.moneyPriceValue?.let {
                   if (it >= 1000) {
                       profileResponse?.moneyPriceValue?.let { Util.formatNumberToAbbreviation(it.toLong()) }
                   } else {
                       profileResponse?.moneyPriceValue
                   }
               }

               val redeemprice = profileResponse?.available_cash?.let {
                   if (it >= 1000) {
                       profileResponse?.available_cash?.let { Util.formatNumberToAbbreviation(it.toLong()) }
                   } else {
                       profileResponse?.available_cash
                   }
               }
             /*  bind.totalliverewards.text = "${profileResponse?.moneyCurrencySymbol} ${profileResponse?.moneyPriceValue.toString()}"
               bind.txtamounttoredeem.text = "${profileResponse?.moneyCurrencySymbol} ${profileResponse?.available_cash.toString()}"
*/
               bind.totalliverewards.text =   "$ ${totalprice}"
               bind.txtamounttoredeem.text =  "$ ${redeemprice}"


            if(profileResponse?.withdraw_72hr.equals("1")){
                   bind.txtCraftedrewards.visibility = View.VISIBLE
            }else{
                   bind.txtCraftedrewards.visibility = View.GONE
            }

            val craftedRewardText = getString(R.string.reward_crafted,  "$ ${profileResponse?.lockin_cash.toString()}")
            bind.txtCraftedrewards.text = craftedRewardText
        }
    }

    private fun setPurchaseHistoryAdapter(){
        historyAdapter = PurchaseHistoryAdapter(this@RewardsActivity,false)
        historyAdapter?.setItems(purchaseHistoryList)
        historyAdapter?.setOnItemClickListener(this@RewardsActivity)
        bind.recyclerView.adapter = historyAdapter
    }

    private fun getPurchaseHistory(type:String="all"){
        if(NetworkReceiver.isConnected()){
            api.getPurchaseHistory(
                GetSet.getUserId(),
                type,
                TimeZone.getDefault().id
            ).enqueue(object: Callback<PurchaseHistory> {
                override fun onResponse(
                    call: Call<PurchaseHistory>,
                    response: Response<PurchaseHistory>
                ) {
                    if(response.isSuccessful){
                        Log.e(TAG, "onResponse:getPurchaseHistory "+ Gson().toJson(response.body()) )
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

    private fun initClickListener(){
        bind.backBtn.setOnClickListener{
            App.preventMultipleClick(it)
            onBackPressed()
        }

        bind.btnExchange.setOnClickListener{
            App.preventMultipleClick(it)
          /*  Intent(this@RewardsActivity,ExchangeCoinsActivity::class.java)
                .apply {
                    putExtra("data",profileResponse)
                    putExtra("for","coins")
                    startActivity(this)
                }*/
            val intent = Intent(this@RewardsActivity, ExchangeCoinsActivity::class.java)
            intent.putExtra("data", profileResponse)
            intent.putExtra("for", "coins")
            startActivityForResult(intent, REQUEST_CODE_EXCHANGE)
        }

        bind.btnWithdraw.setOnClickListener{
            App.preventMultipleClick(it)
//            Toast.makeText(this,"Coming Soon!",Toast.LENGTH_SHORT).show()
          /*  Intent(this@RewardsActivity,WithdrawalActivity::class.java)
                .apply {
                    putExtra("data",profileResponse)
                    putExtra("for","money")
                    startActivity(this)
                }*/

            val intent = Intent(this@RewardsActivity, WithdrawalActivity::class.java)
            intent.putExtra("data", profileResponse)
            intent.putExtra("for", "money")
            startActivityForResult(intent, REQUEST_CODE_EXCHANGE)
        }

        bind.publishLiveTV.setOnClickListener {
            App.preventMultipleClick(it)
            val permissions =
                listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            requestPermissionIfNeeded(permissions,
                RequestCallback { allGranted, grantedList, deniedList ->
                    if (allGranted) {
                        val liveStreaming = Intent(
                            this@RewardsActivity,
                            StreamListActivity::class.java
                        )
                        liveStreaming.putExtra(Constants.TAG_USER_ID, GetSet.getUserId())
                        liveStreaming.putExtra(Constants.TAG_USER_NAME, GetSet.getName())
                        liveStreaming.putExtra(Constants.TAG_USER_IMAGE, GetSet.getUserImage())
                        liveStreaming.putExtra(Constants.TAG_TOKEN, GetSet.getAuthToken())
                        liveStreaming.putExtra(
                            Constants.TAG_STREAM_BASE_URL,
                            GetSet.getStreamBaseUrl()
                        )
                       startActivity(liveStreaming)
                    }
                })
        }
    }


    override fun onNetworkChanged(isConnected: Boolean) {

    }

    override fun onItemClick(results: Results?) {
        Intent(this@RewardsActivity, TransactionDetailsActivity::class.java)
            .apply {
                putExtra("data",results)
                startActivity(this)
            }
    }

    private fun requestPermissionIfNeeded(
        permissions: List<String>,
        requestCallback: RequestCallback
    ) {

        var allGranted = true
        for (permission in permissions) {
            if (ContextCompat.checkSelfPermission(
                    this@RewardsActivity,
                    permission
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                allGranted = false
            }
        }
        if (allGranted) {
            requestCallback.onResult(true, permissions, ArrayList())
            return
        }
        PermissionX.init(this@RewardsActivity).permissions(permissions).onExplainRequestReason(
            ExplainReasonCallback { scope: ExplainScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message =getString(R.string.permission_explain_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = getString(R.string.permission_explain_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = getString(R.string.permission_explain_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = getString(R.string.permission_explain_mic)
                        }
                    } else {
                        message = getString(R.string.permission_explain_camera_mic)
                    }
                }
                scope.showRequestReasonDialog(deniedList as List<String>, message, getString(R.string.ok))
            })
            .onForwardToSettings(ForwardToSettingsCallback { scope: ForwardScope, deniedList: List<String?> ->
                var message = ""
                if (permissions.size == 1) {
                    if (deniedList.contains(Manifest.permission.CAMERA)) {
                        message = getString(R.string.settings_camera)
                    } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                        message = getString(R.string.settings_mic)
                    }
                } else {
                    if (deniedList.size == 1) {
                        if (deniedList.contains(Manifest.permission.CAMERA)) {
                            message = getString(R.string.settings_camera)
                        } else if (deniedList.contains(Manifest.permission.RECORD_AUDIO)) {
                            message = getString(R.string.settings_mic)
                        }
                    } else {
                        message =  getString(R.string.settings_camera_mic)
                    }
                }
                scope.showForwardToSettingsDialog(
                    deniedList as List<String>, message, getString(R.string.settings),
                    getString(R.string.cancel)
                )
            }).request(RequestCallback { allGranted, grantedList, deniedList ->
                if (requestCallback != null) {
                    requestCallback.onResult(allGranted, grantedList, deniedList)
                }
            })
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
        getProfile()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_EXCHANGE && resultCode == Activity.RESULT_OK) {
            finish() // Finish this activity only if "request sent"
        }
    }

}