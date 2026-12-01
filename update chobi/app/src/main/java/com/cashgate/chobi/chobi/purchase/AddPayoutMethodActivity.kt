package com.cashgate.chobi.chobi.purchase

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.chobi.BaseActivity
import com.cashgate.chobi.chobi.joysdk.JoyGameWebFragment
import com.cashgate.chobi.databinding.ActivityAddPayoutMethodBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileRequest
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.SharedPref
import com.cashgate.chobi.utils.TransparentProgressDialog
import com.cashgate.chobi.utils.api.ApiClient
import com.cashgate.chobi.utils.api.ApiInterface
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class AddPayoutMethodActivity : BaseActivity(), PayoutMethodBottomSheet.PayoutBottomSheetListener {
    lateinit var bind:ActivityAddPayoutMethodBinding
    private var profileResponse:ProfileResponse?=null
    private lateinit var apiInterface: ApiInterface
    private var pendingPayPalCallback: ((String) -> Unit)? = null

    private val payPalActivityResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val email = result.data?.getStringExtra("email")
            if (!email.isNullOrBlank()) {
                pendingPayPalCallback?.invoke(email)
            }
        }
        pendingPayPalCallback = null
    }

    enum class PayoutType {
        PAYPAL, BINANCE, BANK
    }


    override fun onNetworkChanged(isConnected: Boolean) {}

    private fun setValues() {
        profileResponse = intent.getSerializableExtra("data") as? ProfileResponse
        updatePayoutTexts()
    }

    private fun fetchProfileForDisplay() {
        val userId = GetSet.getUserId() ?: return
        val request = ProfileRequest().apply {
            this.userId = userId
            profileId = userId
        }
        apiInterface.getProfile(request).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                response.body()?.let { profile ->
                    if (profile.status != null && profile.status.equals(Constants.TAG_TRUE, ignoreCase = true)) {
                        updateLocalPayout(profile)
                    }
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                // ignore UI refresh failures
            }
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        bind = ActivityAddPayoutMethodBinding.inflate(layoutInflater)
        setContentView(bind.root)
        apiInterface = ApiClient.getClient(this).create(ApiInterface::class.java)
        CommonFun.changesStatusBarColor(this,true)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setValues()
        fetchProfileForDisplay()

        bind.backBtn.scaleX = if(LocaleManager.isRTL()) -1f else 1f

        bind.backBtn.setOnClickListener {
            finish()
        }

        bind.payPalLay.setOnClickListener {
            App.preventMultipleClick(it)
            showPayoutSheet(PayoutType.PAYPAL)
        }
        bind.binanceLay.setOnClickListener {
            App.preventMultipleClick(it)
            showPayoutSheet(PayoutType.BINANCE)
        }
        bind.payoneerLay.setOnClickListener {
            App.preventMultipleClick(it)
            showPayoutSheet(PayoutType.BANK)
        }
    }

    private fun showPayoutSheet(type: PayoutType) {
        val sheet = PayoutMethodBottomSheet.newInstance(
            type,
            GetSet.getPaypal_id(),
            GetSet.getBinance_address(),
            GetSet.getAccount_no(),
            GetSet.getIban_no(),
            GetSet.getBank_name(),
            GetSet.getBank_address()
        )
        sheet.setListener(this)
        sheet.show(supportFragmentManager, "payout_sheet")
    }



    private fun openPayPalWeb() {
        val intent = Intent(this, JoyGameWebFragment::class.java)
        payPalActivityResultLauncher.launch(intent)
    }

    private fun handleSave(
        type: PayoutType,
        paypalId: String?,
        binance: String?,
        accountName: String?,
        ibanNumber: String?,
        bankName: String?,
        bankAddress: String?
    ) {
        when(type) {
            PayoutType.PAYPAL -> {
                val id = paypalId?.trim().orEmpty()
                if (id.isEmpty()) {
                    App.makeToast(getString(R.string.invalid_paypal_id))
                    return
                }
                val request = buildBaseProfileRequest().apply {
                    payPalId = id
                    binance_address = GetSet.getBinance_address()
                    account_no = GetSet.getAccount_no()
                    iban_no = GetSet.getIban_no()
                    bank_name = GetSet.getBank_name()
                    bank_address = GetSet.getBank_address()
                }
                submitPayoutUpdate(request) { profile ->
                    App.makeToast(getString(R.string.profile_updated_successfully))
                    updateLocalPayout(profile)
                }
            }
            PayoutType.BINANCE -> {
                val address = binance?.trim().orEmpty()
                if (address.isEmpty()) {
                    App.makeToast(getString(R.string.enter_your_binance_address))
                    return
                }
                val request = buildBaseProfileRequest().apply {
                    binance_address = address
                    payPalId = GetSet.getPaypal_id()
                    account_no = GetSet.getAccount_no()
                    iban_no = GetSet.getIban_no()
                    bank_name = GetSet.getBank_name()
                    bank_address = GetSet.getBank_address()
                }
                submitPayoutUpdate(request) { profile ->
                    App.makeToast(getString(R.string.profile_updated_successfully))
                    updateLocalPayout(profile)
                }
            }
            PayoutType.BANK -> {
                val acct = accountName?.trim().orEmpty()
                val iban = ibanNumber?.trim().orEmpty()
                val bank = bankName?.trim().orEmpty()
                val address = bankAddress?.trim().orEmpty()

                when {
                    acct.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_account_name))
                        return
                    }
                    iban.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_iban_number))
                        return
                    }
                    bank.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_bank_name))
                        return
                    }
                    address.isEmpty() -> {
                        App.makeToast(getString(R.string.enter_your_bank_address))
                        return
                    }
                }

                val request = buildBaseProfileRequest().apply {
                    account_no = acct
                    iban_no = iban
                    bank_name = bank
                    bank_address = address
                    payPalId = GetSet.getPaypal_id()
                    binance_address = GetSet.getBinance_address()
                }
                submitPayoutUpdate(request) { profile ->
                    App.makeToast(getString(R.string.profile_updated_successfully))
                    updateLocalPayout(profile)
                }
            }
        }
    }

    private fun buildBaseProfileRequest(): ProfileRequest {
        return ProfileRequest().apply {
            userId = GetSet.getUserId() ?: ""
            profileId = GetSet.getUserId() ?: ""
            name = GetSet.getName() ?: ""
            user_name = GetSet.getUserName()
            email = GetSet.getEmail()
            bio = GetSet.getBio()
            facebook_id = GetSet.getFacebookId()
            insta_id = GetSet.getInstaId()
            bioLink = GetSet.getBioLink()
            snapchatLink = GetSet.getSnapchatId()
            phoneNumber = GetSet.getPhoneNumber()
        }
    }

    override fun onPayoutSubmitted(
        type: PayoutType,
        paypalId: String?,
        binance: String?,
        accountName: String?,
        ibanNumber: String?,
        bankName: String?,
        bankAddress: String?
    ) {
        handleSave(type, paypalId, binance, accountName, ibanNumber, bankName, bankAddress)
    }

    override fun onPayPalRequested(setEmail: (String) -> Unit) {
        pendingPayPalCallback = setEmail
        openPayPalWeb()
    }

    private fun submitPayoutUpdate(request: ProfileRequest, onSuccess: (ProfileResponse) -> Unit) {
        if (!NetworkReceiver.isConnected()) {
            App.makeToast(getString(R.string.no_internet_connection))
            return
        }
        TransparentProgressDialog.showProgressDialog(this)
        apiInterface.getProfile(request).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                TransparentProgressDialog.hideProgress()
                val profile = response.body()
                if (profile != null && profile.status != null && profile.status.equals(Constants.TAG_TRUE, ignoreCase = true)) {
                    onSuccess(profile)
                    App.makeToast(getString(R.string.profile_updated_successfully))
                } else {
                    fetchProfileForDisplay()
                    App.makeToast(getString(R.string.profile_updated_successfully))
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                TransparentProgressDialog.hideProgress()
                App.makeToast(getString(R.string.something_wrong))
            }
        })
    }

    private fun updateLocalPayout(profile: ProfileResponse) {
        profileResponse = profile
        profile.paypalId?.let { GetSet.setPaypal_id(it) }
        profile.account_no?.let { GetSet.setAccount_no(it) }
        profile.iban_no?.let { GetSet.setIban_no(it) }
        profile.bank_name?.let { GetSet.setBank_name(it) }
        profile.bank_address?.let { GetSet.setBank_address(it) }
        profile.binance_address?.let { GetSet.setBinance_address(it) }
        SharedPref.putString(SharedPref.PAYPAL_ID, GetSet.getPaypal_id())
        updatePayoutTexts()
    }

    private fun updatePayoutTexts() {
        bind.payPalTV.text = GetSet.getPaypal_id().takeIf { !it.isNullOrEmpty() } ?: ""
        bind.binanceTV.text = GetSet.getBinance_address().takeIf { !it.isNullOrEmpty() } ?: ""
        bind.payoneerTV.text = GetSet.getIban_no().takeIf { !it.isNullOrEmpty() } ?: ""
    }
}