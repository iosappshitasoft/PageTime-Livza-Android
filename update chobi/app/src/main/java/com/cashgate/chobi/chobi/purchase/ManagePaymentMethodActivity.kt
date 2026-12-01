package com.cashgate.chobi.chobi.purchase

import android.content.Intent
import android.os.Bundle
import android.view.View
//import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.databinding.ActivityManagePaymentMethodBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.SharedPref

class ManagePaymentMethodActivity : BaseActivity() {

    lateinit var bind :ActivityManagePaymentMethodBinding
    var profileResponse:ProfileResponse? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityManagePaymentMethodBinding.inflate(layoutInflater)
        setContentView(bind.root)
        CommonFun.changesStatusBarColor(this,true)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bind.backBtn.setOnClickListener {
            finish()
        }

        profileResponse = intent.getSerializableExtra("data") as? ProfileResponse

        profileResponse?.let{ profile->

            bind.payPalLay.visibility = if(SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id()).isNullOrEmpty()) View.GONE else View.VISIBLE
            bind.binanceLay.visibility = if(GetSet.getBinance_address().isNullOrEmpty()) View.GONE else View.VISIBLE
            bind.payoneerLay.visibility = if(GetSet.getIban_no().isNullOrEmpty()) View.GONE else View.VISIBLE

            enableDisableWIthdrawBtn( (bind.payPalLay.visibility == View.VISIBLE
                &&
                bind.binanceLay.visibility == View.VISIBLE
                &&
                bind.payoneerLay.visibility == View.VISIBLE
            ))

            bind.paypalTV.text = GetSet.getPaypal_id().takeIf { it.isNullOrEmpty().not() } ?: ""
            bind.binanceTV.text = GetSet.getBinance_address().takeIf { it.isNullOrEmpty().not() } ?: ""
            bind.payoneerTV.text = GetSet.getIban_no().takeIf { it.isNullOrEmpty().not() } ?: ""

            bind.nullTxt.visibility = if(bind.payPalLay.visibility == View.VISIBLE
                ||
                bind.binanceLay.visibility == View.VISIBLE
                ||
                bind.payoneerLay.visibility == View.VISIBLE
            )View.GONE else View.VISIBLE

        }


        bind.backBtn.scaleX = if(LocaleManager.isRTL()) -1f else 1f

        bind.btnAddPayment.setOnClickListener {
            Intent(this@ManagePaymentMethodActivity,AddPayoutMethodActivity::class.java)
                .apply {
                    putExtra("data", profileResponse)
                    putExtra("for", "money")
                    startActivity(this)
                }
        }
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }


    private fun enableDisableWIthdrawBtn(b:Boolean){
        if(b.not()){
            bind.btnAddPayment.isEnabled = true
            bind.btnAddPayment.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary))
        }else{
            bind.btnAddPayment.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary50))
            bind.btnAddPayment.isEnabled = false
        }
    }
}