package com.cashgate.chobi.chobi.purchase

//import androidx.activity.enableEdgeToEdge
import android.app.Activity
import android.content.Intent
import android.icu.util.TimeZone
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.AlertBtmsheet
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.chobi.EditProfileActivity
import com.cashgate.chobi.chobi.PayoutActivity
import com.cashgate.chobi.databinding.ActivityWithdrawalBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.model.CommonResponse
import com.cashgate.chobi.model.ConvertGiftRequest
import com.cashgate.chobi.model.ConvertGiftResponse
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.AdminData
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.api.ApiClient
import com.cashgate.chobi.utils.api.ApiInterface
import com.google.gson.Gson
import org.json.JSONException
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import timber.log.Timber

class WithdrawalActivity : BaseActivity() {

    companion object {
        private const val TAG = "WithdrawalActivity"
    }

    lateinit var bind: ActivityWithdrawalBinding
    var profileResponse: ProfileResponse? = null
    var maxValueForMoney: Double = 0.0
    var minValue: Double = 0.0
    var remainingBalance: Double = 0.0
    var selectedPaymentMethod = "";
    lateinit var api: ApiInterface



    override fun onResume() {
        super.onResume()
        setValues()
    }

    override fun onNetworkChanged(isConnected: Boolean) {}

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = ActivityWithdrawalBinding.inflate(layoutInflater)
        api = ApiClient.getClient(this).create(ApiInterface::class.java)
        CommonFun.changesStatusBarColor(this, true)

        setContentView(bind.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }




        profileResponse = intent.getSerializableExtra("data") as? ProfileResponse
//        setValues()
        bind.backBtn.scaleX = if (LocaleManager.isRTL()) -1f else 1f

        bind.backBtn.setOnClickListener {
            finish()
        }

        bind.payPalLay.setOnClickListener {
            selectedPaymentMethod = "payPal"
            updateSelectedPaymentMethodUI(selectedPaymentMethod)

            Intent(this@WithdrawalActivity, NewPaymentOptionScreen::class.java)
                .apply {
                    putExtra("data", profileResponse)
                    putExtra("selectedPaymentMethod", "payPal")
                    startActivity(this)
                }
        }

        bind.binanceLay.setOnClickListener {
            selectedPaymentMethod = "crypto"
            updateSelectedPaymentMethodUI(selectedPaymentMethod)
            Intent(this@WithdrawalActivity, NewPaymentOptionScreen::class.java)
                .apply {
                    putExtra("data", profileResponse)
                    putExtra("selectedPaymentMethod", "crypto")
                    startActivity(this)
                }
        }

        bind.payoneerLay.setOnClickListener {
            selectedPaymentMethod = "payoneer"
            updateSelectedPaymentMethodUI(selectedPaymentMethod)
            Intent(this@WithdrawalActivity, NewPaymentOptionScreen::class.java)
                .apply {
                    putExtra("data", profileResponse)
                    putExtra("selectedPaymentMethod", "payoneer")
                    startActivity(this)
                }
        }

        bind.btnWithdraw.isEnabled = true
        bind.btnWithdraw.setOnClickListener {
            App.preventMultipleClick(it)
            Log.e(TAG,"CLICKED");
            if (selectedPaymentMethod.isNullOrEmpty()) {
                Log.e(TAG,"CLICKED1");
                Toast.makeText(
                    this@WithdrawalActivity,
                    getString(R.string.select_a_payment_method_to_proceed),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (bind.AmountET.text.isNullOrEmpty()) {
                Log.e(TAG,"CLICKED2");
                Toast.makeText(
                    this@WithdrawalActivity,
                    (getString(R.string.please_enter_a_amount_to_proceed)),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (bind.AmountET.text.toString() == "0") {
                Log.e(TAG,"CLICKED3");
                Toast.makeText(
                    this@WithdrawalActivity,
                    (getString(R.string.amount_greater_than_zero)),
                    Toast.LENGTH_SHORT
                ).show()
            }/*else if (selectedPaymentMethod == "payoneer") {
                val enteredAmount = bind.AmountET.text.toString()
                // Check if enteredAmount is not empty and can be parsed to a float
                if (enteredAmount.isNotEmpty()) {
                    val amount = enteredAmount.toFloatOrNull()
                    if (amount != null && amount < 50) {
                        Toast.makeText(
                            this@WithdrawalActivity,
                            getString(R.string.payoneer_toast),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }else if (profileResponse?.min_max_withdraw == "1") {
                Log.e(TAG,"CLICKED4");
                if (bind.AmountET.text.toString().toDouble() > maxValueForMoney ||
                        bind.AmountET.text.toString().toDouble() < minValue
                    ) {
                        showAlertBottomsheet(
                            "validAmount_${
                                getString(R.string.amount_greater_than) + " " + minValue + " " + getString(
                                    R.string.nd_less_than1
                                ) + " " + maxValueForMoney
                            }"
                        )
                    }
            }else if (profileResponse?.min_max_withdraw == "0") {
                Log.e(TAG,"CLICKED5");
                val enteredAmount = bind.AmountET.text.toString().toDouble()
                var myAmount = 0.0
                if (profileResponse?.withdraw_72hr == "1") {
                    // 72 Hours Option Enabled in Admin panel
                    myAmount = profileResponse?.available_cash ?: 0.0
                } else {
                    // 72 Hours Option Disabled in Admin panel
                    myAmount = profileResponse?.moneyPriceValue ?: 0.0
                }

                if (enteredAmount <= 0 || enteredAmount > myAmount) {
                    showAlertBottomsheet(
                        "validAmount_${
                            getString(R.string.amount_greater_than_zero) + " " +
                                    getString(R.string.nd_less_than) + " " + myAmount
                        }"
                    )
                }
            }*/ /* else if (bind.AmountET.text.toString().toDouble() > maxValueForMoney
                ||
                bind.AmountET.text.toString().toDouble() < minValue
            ) {
                showAlertBottomsheet(
                    "validAmount_${
                        getString(R.string.amount_greater_than) + " " + minValue + " " + getString(
                            R.string.nd_less_than
                        ) + " " + maxValueForMoney
                    }"
                )
            } */else {
                Log.e(TAG,"CLICKED6");
                if (profileResponse?.min_max_withdraw == "1") {
                    Log.e(TAG,"CLICKED4");
                    if (bind.AmountET.text.toString().toDouble() > maxValueForMoney ||
                        bind.AmountET.text.toString().toDouble() < minValue
                    ) {
                        showAlertBottomsheet(
                            "validAmount_${
                                getString(R.string.amount_greater_than) + " " + minValue + " " + getString(
                                    R.string.nd_less_than1
                                ) + " " + maxValueForMoney
                            }"
                        )
                    }else {
                        if (selectedPaymentMethod == "payoneer") {
                            val enteredAmount = bind.AmountET.text.toString()
                            // Check if enteredAmount is not empty and can be parsed to a float
                            if (enteredAmount.isNotEmpty()) {
                                val amount = enteredAmount.toFloatOrNull()
                                if (amount != null && amount < 50) {
                                    Toast.makeText(
                                        this@WithdrawalActivity,
                                        getString(R.string.payoneer_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }else{
                                    if (GetSet.isIsProfileVerified().not()) {
                                        showAlertBottomsheet("verifyProfile")
                                        return@setOnClickListener
                                    }
                                    if (AdminData.withDrawl == "manual") {
                                        withdrawApi()
                                    } else {
                                        if (selectedPaymentMethod == "payPal") {
                                            NavigatePayPalPayout()
                                        } else {
                                            withdrawApi()
                                        }
                                    }
                                }
                            }
                        }else {
                            if (GetSet.isIsProfileVerified().not()) {
                                showAlertBottomsheet("verifyProfile")
                                return@setOnClickListener
                            }
                            if (AdminData.withDrawl == "manual") {
                                withdrawApi()
                            } else {
                                if (selectedPaymentMethod == "payPal") {
                                    NavigatePayPalPayout()
                                } else {
                                    withdrawApi()
                                }
                            }
                        }
                    }
                } else{
                    val enteredAmount = bind.AmountET.text.toString().toDouble()
                    var myAmount = 0.0
                    if (profileResponse?.withdraw_72hr == "1") {
                        // 72 Hours Option Enabled in Admin panel
                        myAmount = profileResponse?.available_cash ?: 0.0
                    } else {
                        // 72 Hours Option Disabled in Admin panel
                        myAmount = profileResponse?.moneyPriceValue ?: 0.0
                    }

                    if (enteredAmount <= 0 || enteredAmount > myAmount) {
                        showAlertBottomsheet(
                            "validAmount_${
                                getString(R.string.amount_greater_than_zero) + " " +
                                        getString(R.string.nd_less_than) + " " + myAmount
                            }"
                        )
                    }else{
                        if (selectedPaymentMethod == "payoneer") {
                            val enteredAmount = bind.AmountET.text.toString()
                            // Check if enteredAmount is not empty and can be parsed to a float
                            if (enteredAmount.isNotEmpty()) {
                                val amount = enteredAmount.toFloatOrNull()
                                if (amount != null && amount < 50) {
                                    Toast.makeText(
                                        this@WithdrawalActivity,
                                        getString(R.string.payoneer_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }else{
                                    if (GetSet.isIsProfileVerified().not()) {
                                        showAlertBottomsheet("verifyProfile")
                                        return@setOnClickListener
                                    }
                                    if (AdminData.withDrawl == "manual") {
                                        withdrawApi()
                                    } else {
                                        if (selectedPaymentMethod == "payPal") {
                                            NavigatePayPalPayout()
                                        } else {
                                            withdrawApi()
                                        }
                                    }
                                }
                            }
                        }else {
                            if (GetSet.isIsProfileVerified().not()) {
                                showAlertBottomsheet("verifyProfile")
                                return@setOnClickListener
                            }
                            if (AdminData.withDrawl == "manual") {
                                withdrawApi()
                            } else {
                                if (selectedPaymentMethod == "payPal") {
                                    NavigatePayPalPayout()
                                } else {
                                    withdrawApi()
                                }
                            }
                        }
                    }
                }

            }
        }

      /*  bind.btnWithdraw.setOnClickListener {
            App.preventMultipleClick(it)
            Log.e(TAG,"CLICKED");
            if (selectedPaymentMethod.isNullOrEmpty()) {
                Log.e(TAG,"CLICKED1");
                Toast.makeText(
                    this@WithdrawalActivity,
                    getString(R.string.select_a_payment_method_to_proceed),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (bind.AmountET.text.isNullOrEmpty()) {
                Log.e(TAG,"CLICKED2");
                Toast.makeText(
                    this@WithdrawalActivity,
                    (getString(R.string.please_enter_a_amount_to_proceed)),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (bind.AmountET.text.toString() == "0") {
                Log.e(TAG,"CLICKED3");
                Toast.makeText(
                    this@WithdrawalActivity,
                    (getString(R.string.amount_greater_than_zero)),
                    Toast.LENGTH_SHORT
                ).show()
            }else if (selectedPaymentMethod == "payoneer") {
                val enteredAmount = bind.AmountET.text.toString()
                // Check if enteredAmount is not empty and can be parsed to a float
                if (enteredAmount.isNotEmpty()) {
                    val amount = enteredAmount.toFloatOrNull()
                    if (amount != null && amount < 50) {
                        Toast.makeText(
                            this@WithdrawalActivity,
                            getString(R.string.payoneer_toast),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }else if (profileResponse?.min_max_withdraw == "1") {
                Log.e(TAG,"CLICKED4");
               if (bind.AmountET.text.toString().toDouble() > maxValueForMoney ||
                  bind.AmountET.text.toString().toDouble() < minValue
                ) {
                showAlertBottomsheet(
                    "validAmount_${
                        getString(R.string.amount_greater_than) + " " + minValue + " " + getString(
                            R.string.nd_less_than1
                        ) + " " + maxValueForMoney
                    }"
                )
                 }
           }else if (profileResponse?.min_max_withdraw == "0") {
                Log.e(TAG,"CLICKED5");
                val enteredAmount = bind.AmountET.text.toString().toDouble()
                if (enteredAmount <= 0 || enteredAmount > profileResponse?.moneyPriceValue!!) {
                    showAlertBottomsheet(
                        "validAmount_${
                            getString(R.string.amount_greater_than_zero) + " " +
                                    getString(R.string.nd_less_than) + " " + profileResponse?.moneyPriceValue
                        }"
                    )
                }
            } *//* else if (bind.AmountET.text.toString().toDouble() > maxValueForMoney
                ||
                bind.AmountET.text.toString().toDouble() < minValue
            ) {
                showAlertBottomsheet(
                    "validAmount_${
                        getString(R.string.amount_greater_than) + " " + minValue + " " + getString(
                            R.string.nd_less_than
                        ) + " " + maxValueForMoney
                    }"
                )
            } *//*else {
                Log.e(TAG,"CLICKED6");
                if (GetSet.isIsProfileVerified().not()) {
                    showAlertBottomsheet("verifyProfile")
                    return@setOnClickListener
                }
                if (AdminData.withDrawl == "manual") {
                    withdrawApi()
                } else {
                    if (selectedPaymentMethod == "payPal") {
                        NavigatePayPalPayout()
                    } else {
                        withdrawApi()
                    }
                }
            }
        }*/

        bind.allTV.setOnClickListener {
            App.preventMultipleClick(it)
            bind.AmountET.text.clear()
            bind.AmountET.setText("${remainingBalance}")
        }

        bind.addPaymentLay.setOnClickListener {
            App.preventMultipleClick(it)
            Intent(this@WithdrawalActivity, AddPayoutMethodActivity::class.java)
                .apply {
                    putExtra("data", profileResponse)
                    putExtra("for", "money")
                    startActivity(this)
                }
        }

        bind.AmountET.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

            }

            override fun onTextChanged(s: CharSequence?, p1: Int, p2: Int, p3: Int) {
                if (s?.isNotEmpty() == true) {
                    if (s.toString() == ".") {
                        bind.AmountET.setText("0.")
                        bind.AmountET.setSelection(bind.AmountET.text.length)
                    } else {
                        try {
                            if (s != null && s.isNotEmpty()) {
                                val currentValue: Double = s.toString().toDouble()

                                if(currentValue <= 0){
                                    bind.AmountET.error =
                                        getString(R.string.amount_greater_than) + " 0"
                                }

                                if(profileResponse?.min_max_withdraw == "1") {
                                    if (currentValue > maxValueForMoney || currentValue < minValue) {
                                        bind.AmountET.error =
                                            getString(R.string.amount_greater_than) + " " + minValue + " " + getString(
                                                R.string.nd_less_than
                                            ) + " " + maxValueForMoney
                                    } else {
                                        bind.AmountET.error = null
                                    }
                                }else {
                                    if(currentValue > maxValueForMoney){
                                        bind.AmountET.error = getString(R.string.amount_greater_than) + " 0 "  + getString(
                                            R.string.nd_less_than
                                        ) + " " + maxValueForMoney
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                } /*else {
                    bind.AmountET.error = getString(R.string.amount_greater_than) + " " + minValue + " " + getString(
                        R.string.nd_less_than
                    ) + " " + maxValueForMoney
                }*/
            }

            override fun afterTextChanged(p0: Editable?) {

            }
        })
    }

    private fun showAlertBottomsheet(from: String,msg:String="") {
        AlertBtmsheet.getInstance(
            this@WithdrawalActivity,
            supportFragmentManager,
            from,msg,
            onNegativeBtnClicked = {

            }, onPositiveBtnClicked = {
                Log.e(TAG,"test : " + from)
                when (from) {
                    "request sent" -> {
                        Log.e(TAG,"Positive button clicked");
                        /* val intent = Intent(this, MainActivity::class.java)
                         intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                         startActivity(intent)*/
                        val resultIntent = Intent()
                        setResult(Activity.RESULT_OK, resultIntent) // Send OK result to previous activity
                        finish()
                    }
                    "verifyProfile" -> {
                        val profileIntent = Intent(
                            this@WithdrawalActivity,
                            EditProfileActivity::class.java
                        )
                        profileIntent.putExtra(Constants.TAG_PROFILE_DATA, profileResponse)
                        startActivityForResult(profileIntent, Constants.PROFILE_REQUEST_CODE)
                        overridePendingTransition(
                            R.anim.anim_rtl_right_in,
                            R.anim.anim_rtl_right_out
                        )
                        Log.e(TAG,"Positive button clicked");
                        //finish()
                    }
                }
            }
        )
    }

    private fun updateSelectedPaymentMethodUI(selectedPaymentMethod: String) {

        val viewList = listOf(
            bind.paypalTV,
            bind.binanceTV,
            bind.payoneerTV
        )

        val view = when (selectedPaymentMethod) {
            "payPal" -> bind.paypalTV
            "crypto" -> bind.binanceTV
            else -> bind.payoneerTV
        }

        viewList.forEach { v ->
            v.setCompoundDrawablesWithIntrinsicBounds(
                0,
                0,
                if (v == view) R.drawable.checkcircleround else 0,
                0
            )
        }

    }

    private fun setValues() {
        minValue = AdminData.minimum_cash_withdraw_amount.toDouble()
        profileResponse?.let { profile ->

            // Assuming model.debitedAmountFor24hr, model.maximumWithdrawAmountPer24hr, model.moneyCurrencySymbol, model.moneyPriceValue, etc. exist
/*

            if (profile.min_max_withdraw == "1") {
                //MARK: Minimum & Maximum Option Enable in Admin panel..
                val dailyRemaining = profile.debited_amount_for_24hr
                val maxWithdraw = profile.maximum_withdraw_amount_per_24hr?.toDoubleOrNull() ?: 0.0


                val maxLimit = GetSet.getMaximumWithDrawlAmountFor24Hour().toDouble()
                val remainingAmount = maxLimit - GetSet.getDebitedAmountFor24Hour()
                val consumed = "${profile.moneyCurrencySymbol}$remainingAmount"

                val limit = "${profile.moneyCurrencySymbol}${GetSet.getMaximumWithDrawlAmountFor24Hour()}"
                bind.dailyLimitTV.text = getString(R.string.daily_withdrawal_limit_remain_total, consumed, limit)

                remainingBalance = maxWithdraw - profile.debited_amount_for_24hr
                maxValueForMoney = profile.moneyPriceValue ?: 0.0

                if (maxValueForMoney > remainingBalance) {
                    maxValueForMoney = remainingBalance
                }
                maxValueForMoney = if (maxWithdraw < maxValueForMoney) {
                    maxWithdraw
                } else {
                    profile.moneyPriceValue ?: 0.0
                }

            } else {
                //MARK: Minimum & Maximum Option Disable in Admin panel..
                if (profile.withdraw_72hr == "1") {
                    bind.dailyLimitTV.text = "${getString(R.string.daily_withdrawal_limit_remain_total_single)} ${profile.moneyCurrencySymbol}${profile.available_cash ?: 0.0}"
                    maxValueForMoney = profile.available_cash ?: 0.0
                } else {
                    bind.dailyLimitTV.text = "${getString(R.string.daily_withdrawal_limit_remain_total_single)} ${profile.moneyCurrencySymbol}${profile.moneyPriceValue ?: 0.0}"
                    maxValueForMoney = profile.moneyPriceValue ?: 0.0
                }
            }

*/

            if (profile.min_max_withdraw == "1") {
                // MARK: Minimum & Maximum Option Enable in Admin panel..
                val dailyRemaining = profile.debited_amount_for_24hr
                val maxWithdraw = profile.maximum_withdraw_amount_per_24hr?.toDoubleOrNull() ?: 0.0

                val maxLimit = GetSet.getMaximumWithDrawlAmountFor24Hour().toDouble()
                val remainingAmount = maxLimit - GetSet.getDebitedAmountFor24Hour()
                val consumed = "${profile.moneyCurrencySymbol}$remainingAmount"

                val limit = "${profile.moneyCurrencySymbol}${GetSet.getMaximumWithDrawlAmountFor24Hour()}"
                bind.dailyLimitTV.text =  consumed +"/"+ limit

                remainingBalance = maxWithdraw - profile.debited_amount_for_24hr
                maxValueForMoney = profile.moneyPriceValue ?: 0.0

                if (maxValueForMoney > remainingBalance) {
                    maxValueForMoney = remainingBalance
                }
                maxValueForMoney = if (maxWithdraw < maxValueForMoney) {
                    maxWithdraw
                } else {
                    profile.moneyPriceValue ?: 0.0
                }

                if (maxValueForMoney < minValue) {
                    bind.AmountET.hint = profile.moneyPriceValue.toString()
                    bind.AmountET.error = getString(R.string.not_ableto_withdraw)
                } else {
                    bind.AmountET.hint = "$minValue - $maxValueForMoney"
                }

            }
            else {
                // MARK: Minimum & Maximum Option Disable in Admin panel..
                if (profile.withdraw_72hr == "1") {
                    bind.dailyLimitTV.text = "${profile.moneyCurrencySymbol}${profile.available_cash ?: 0.0}"
                    maxValueForMoney = profile.available_cash ?: 0.0
                } else {
                    bind.dailyLimitTV.text = "${profile.moneyCurrencySymbol}${profile.moneyPriceValue ?: 0.0}"
                    maxValueForMoney = profile.moneyPriceValue ?: 0.0
                }
                remainingBalance = maxValueForMoney
                bind.AmountET.hint = "$maxValueForMoney"
            }

            /* val maxLimit = GetSet.getMaximumWithDrawlAmountFor24Hour().toDouble()
            val remainingAmount = maxLimit - GetSet.getDebitedAmountFor24Hour()

            val consumed = "${profile.moneyCurrencySymbol}$remainingAmount"
            val limit =
                "${profile.moneyCurrencySymbol}${GetSet.getMaximumWithDrawlAmountFor24Hour()}"
            bind.dailyLimitTV.text =
                (getString(R.string.daily_withdrawal_limit_remain_total_s_s, consumed, limit))

            val maxWithDrawl = GetSet.getMaximumWithDrawlAmountFor24Hour().toDouble()

            enableDisableWIthdrawBtn(GetSet.getDebitedAmountFor24Hour() < maxWithDrawl)

            maxValueForMoney =
                profile.moneyPriceValue - profile.pk_remaining_gift_earnings.toDouble()

            remainingBalance = maxWithDrawl - profile.debited_amount_for_24hr

            if (maxValueForMoney > remainingBalance) {
                maxValueForMoney = remainingBalance
            }
*/
            bind.currencyTV.text = profile.moneyCurrencySymbol + ""
            //bind.AmountET.hint = "$minValue - ${maxValueForMoney}"
           /* if (maxValueForMoney < minValue) {
                bind.AmountET.hint = profile.moneyPriceValue.toString()
                bind.AmountET.error = getString(R.string.not_ableto_withdraw)
            } else {
                bind.AmountET.hint = "$minValue - $maxValueForMoney"
            }*/

            bind.payPalLay.visibility =
                if (SharedPref.getString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id())
                        .isNullOrEmpty()
                ) View.GONE else View.VISIBLE
            bind.binanceLay.visibility =
                if (GetSet.getBinance_address().isNullOrEmpty()) View.GONE else View.VISIBLE
            bind.payoneerLay.visibility =
                if (GetSet.getIban_no().isNullOrEmpty()) View.GONE else View.VISIBLE

            bind.addPaymentLay.visibility = if (bind.payPalLay.visibility == View.VISIBLE
                &&
                bind.binanceLay.visibility == View.VISIBLE
                &&
                bind.payoneerLay.visibility == View.VISIBLE
            ) View.GONE else View.VISIBLE

            bind.paypalTV.text = /*GetSet.getPaypal_id().takeIf { it.isNullOrEmpty().not() } ?:*/ ""
            bind.binanceTV.text =
                    /*GetSet.getBinance_address().takeIf { it.isNullOrEmpty().not() } ?:*/ ""
            bind.payoneerTV.text = /*GetSet.getIban_no().takeIf { it.isNullOrEmpty().not() } ?:*/ ""

        }
    }

    private fun enableDisableWIthdrawBtn(b: Boolean) {
        if (b) {
            bind.btnWithdraw.isEnabled = true
            bind.btnWithdraw.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary))
        } else {
            bind.btnWithdraw.setBackgroundColor(
                ContextCompat.getColor(
                    this,
                    R.color.colorPrimary50
                )
            )
            bind.btnWithdraw.isEnabled = true
            bind.AmountET.error = getString(R.string.max_level_recharged)
            Toast.makeText(
                this@WithdrawalActivity,
                getString(R.string.max_level_recharged),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun withdrawApi() {

        val request = ConvertGiftRequest().apply {
            userId = GetSet.getUserId()
            payment_method = selectedPaymentMethod
            type = Constants.TAG_CASH
            payPalId = when (selectedPaymentMethod) {
                "crypto" -> GetSet.getBinance_address()
                "payoneer" -> GetSet.getIban_no()
                else -> GetSet.getPaypal_id()
            }
            amount = bind.AmountET.text.toString().toDouble()
            time_zone = TimeZone.getDefault().id
            game = ""
            device_id = App.getDeviceId(this@WithdrawalActivity)
        }
        Log.e("Checking","Enters into withdraw api function1"+request)

        api.convertGifts(request)
            .enqueue(object : Callback<ConvertGiftResponse> {
                override fun onResponse(
                    call: Call<ConvertGiftResponse>,
                    response: Response<ConvertGiftResponse>
                ) {
                    if (response.isSuccessful) {
                        response.body()?.let { res ->
                            Log.e(TAG, "onResponse: :::::withdraw  " + Gson().toJson(res))
                            if (res.status == Constants.TAG_TRUE) {
                                showAlertBottomsheet("request sent")
                            }else{
                                showAlertBottomsheet("response",res.message)
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<ConvertGiftResponse>, t: Throwable) {
                    Log.e(TAG, "onFailure: :::::::withdraw ", t)
                }

            })


    }

    private fun NavigatePayPalPayout() {
        if (AdminData.paypalConnectUrl != null && AdminData.paypalConnectUrl.isNotEmpty()) {
            startActivityForResult(
                Intent(
                    this,
                    PayoutActivity::class.java
                ).putExtra(Constants.TAG_URL, AdminData.paypalConnectUrl),
                123
            )
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 123 && resultCode == RESULT_OK && data != null) {
            var json =
                data.getStringExtra("json") // Replace "key_name" with the same key you used in the next activity

            // Use the result data here as needed
            if (json != null && json.length > 0) {
                json = json.replace("\\\"", "'")
                try {
//                        JSONObject jsonObject = new JSONObject(json.substring(json.indexOf("{"), json.lastIndexOf("}") + 1));
                    val jsonObject =
                        JSONObject(json.substring(json.indexOf("{"), json.lastIndexOf("}") + 1))
                    if (jsonObject.getString("status") == "true" && jsonObject.getBoolean("email_verified")) {
                        verifyPaypal(GetSet.getUserId(), jsonObject.getString("email"))
                    } else {
                        Toast.makeText(
                            this@WithdrawalActivity,
                            getString(R.string.storage_error),
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: JSONException) {
                    throw RuntimeException(e)
                }
            }
        }
    }

    private fun verifyPaypal(userId: String?, string: String) {
        val call: Call<CommonResponse> = api.payPalVerification(userId, string)
        call.enqueue(object : Callback<CommonResponse> {
            @RequiresApi(Build.VERSION_CODES.N)
            override fun onResponse(
                call: Call<CommonResponse>,
                response: Response<CommonResponse>
            ) {

                if (response.body()!!.status == Constants.TAG_TRUE) {
                    withdrawApi()
                    //Toast.makeText(ConvertGiftActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(
                        this@WithdrawalActivity, response.body()?.message.toString(), Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<CommonResponse>, t: Throwable) {
                Timber.d("onFailure: %s", t.message)
            }
        })
    }
}