package com.cashgate.chobi.chobi

import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.cashgate.chobi.CommonFun
import com.cashgate.chobi.R
import com.cashgate.chobi.databinding.ActivityTransactionDetailsBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.model.purchase_history.Results
import com.cashgate.chobi.utils.AppUtils

class TransactionDetailsActivity: BaseActivity() {


    private lateinit var binding: ActivityTransactionDetailsBinding

    var transactionDetails: Results ?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        binding = ActivityTransactionDetailsBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        CommonFun.changesStatusBarColor(this,true)

        binding.backBtn.scaleX = if(LocaleManager.isRTL()) -1f else 1f

        setValues()
        setClickListeners()
    }

    override fun onNetworkChanged(isConnected: Boolean) {

    }


    private fun setValues(){


        transactionDetails = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("data", Results::class.java)
        } else {
            intent.getParcelableExtra<Results>("data")
        }

        transactionDetails?.let {details ->
            binding.txtPurchasedCoins.text = details.transactionMessage
            binding.txtStatus.text = details.status
            binding.txtPaymentMethod.text = details.payment_method
            binding.txtTransactionId.text = details.invoice_id
            binding.txtDateTime.text =
                AppUtils.getDateAndTimeFromUTC(this, details.transactionOn)
            binding.countDisplay.text = details.transactionAmount
        }



    }

    private fun setClickListeners(){
        binding.btnDownloadInvoice.setOnClickListener {
            transactionDetails?.let { details ->
                details.invoice_url?.let { it1 ->
                    openPdfFromUrl(

                        it1
                    )
                }
            }
        }

        binding.backBtn.setOnClickListener {
            finish()
        }
    }

    private fun openPdfFromUrl(pdfUrl: String) {
        val safeUrl = pdfUrl.trim()
        if (safeUrl.isEmpty()) {
            CommonFun.showToast(this, getString(R.string.something_went_wrong))
            return
        }

        val uri = Uri.parse(safeUrl)
        if (uri.scheme.isNullOrEmpty()) {
            CommonFun.showToast(this, getString(R.string.something_went_wrong))
            return
        }

        val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                // Fallback: try browser if no app can handle it
                val browserIntent = Intent(Intent.ACTION_VIEW, uri)
                if (browserIntent.resolveActivity(packageManager) != null) {
                    startActivity(browserIntent)
                } else {
                    CommonFun.showToast(this, getString(R.string.no_app_found_to_open))
                }
            }
        } catch (e: ActivityNotFoundException) {
            CommonFun.showToast(this, getString(R.string.no_app_found_to_open))
        } catch (t: Throwable) {
            CommonFun.showToast(this, getString(R.string.something_went_wrong))
        }
    }


}