package com.cashgate.chobi.chobi.purchase

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.cashgate.chobi.R
import com.cashgate.chobi.chobi.App
import com.cashgate.chobi.databinding.BottomSheetAllTypesHistoryBinding
import com.cashgate.chobi.databinding.BtmsheetCustomExchangeBinding
import com.cashgate.chobi.databinding.BtmsheetCustomExchangeGameBinding
import com.cashgate.chobi.helper.LocaleManager
import com.cashgate.chobi.helper.NetworkReceiver
import com.cashgate.chobi.model.GetSet
import com.cashgate.chobi.model.ProfileResponse
import com.cashgate.chobi.model.coin_exchange.CoinExchange
import com.cashgate.chobi.utils.Constants
import com.cashgate.chobi.utils.Util
import com.cashgate.chobi.utils.api.ApiInterface
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import com.cashgate.chobi.utils.api.ApiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/*
┏━━━┓━━━━━━━━┏┓┏━┓━━━━━━┏┓━━━━━━━━
┃┏━┓┃━━━━━━━━┃┃┃┏┛━━━━━━┃┃━━━━━━━━
┃┃━┃┃┏━━┓┏━━┓┃┗┛┛━┏━━┓┏━┛┃┏━━┓┏━━┓
┃┗━┛┃┃┏┓┃┃┏┓┃┃┏┓┃━┃┏┓┃┃┏┓┃┃┏┓┃┃━━┫
┃┏━┓┃┃┗┛┃┃┗┛┃┃┃┃┗┓┃┗┛┃┃┗┛┃┃┃━┫┣━━┃
┗┛━┗┛┃┏━┛┃┏━┛┗┛┗━┛┗━━┛┗━━┛┗━━┛┗━━┛
━━━━━┃┃━━┃┃━━━━━━━━━━━━━━━━━━━━━━━
━━━━━┗┛━━┗┛━━━━━━━━━━━━━━━━━━━━━━━

 * Copyright © 2025 HitaSoft
 * All rights reserved.
 *
 * Created by Karthik Muru on 30/01/25.
 * cashgate-chobi-android project.
 */class BtmsheetCustomGameExchange(@get:JvmName("getAdapterContext")val context:Context,
                                    val from:String,
                                    val profile:ProfileResponse?,
                                    val onBtnExchangeClicked:(String,String)->Unit): BottomSheetDialogFragment(){
    lateinit var api:ApiInterface

    private var conversionJob: Job? = null
    private var inputText: StringBuilder = StringBuilder()
    lateinit var bind:BtmsheetCustomExchangeGameBinding
    companion object{
        private const val TAG = "BtmsheetCustomExchange"
        lateinit var dialog : BtmsheetCustomGameExchange

        fun getInstance(context: Context,
                        fm:FragmentManager,
                        from:String,
                        profile:ProfileResponse?,
                        onBtnExchangeClicked:(String,String)->Unit):BtmsheetCustomGameExchange{
            dialog = BtmsheetCustomGameExchange(context,from,profile,onBtnExchangeClicked)
            if(dialog.isVisible.not()){
                dialog.show(fm,TAG)
            }
            return dialog
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.Bottom_HashTagDialog)

    }


    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        bind = BtmsheetCustomExchangeGameBinding.inflate(layoutInflater)
        api = ApiClient.getClient(requireActivity()).create(ApiInterface::class.java)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.e(TAG, "onViewCreated: ::::"+Gson().toJson(profile) )
        bind.btnExchange.setBackgroundColor(ContextCompat.getColor(requireActivity(), R.color.colorPrimary50))
        bind.btnExchange.isEnabled = false



        bind.inputTV.hint = if(from == "money"){
            "0.02 - ${profile?.game_earnings}"
        }else{
            "1 - ${formatArToNumberForCrash(profile?.game_earnings.toString())}"
        }

        //bind.inputTV.hint =profile?.game_earnings.toString()

        bind.numPad.btnClear.scaleX = if(LocaleManager.isRTL()) -1f else 1f

        bind.rewardsTV.text = getString(R.string.from_live_rewards_s_s_coins,("${profile?.moneyCurrencySymbol}${profile?.moneyPriceValue}"),profile?.coin_count_for_exchange)

        bind.closeBtn.setOnClickListener {
            App.preventMultipleClick(it)
            dismiss()
        }

        // Number Buttons
        val numberButtons = mutableListOf(
            bind.numPad.btn0,
            bind.numPad.btn1,
            bind.numPad.btn2,
            bind.numPad.btn3,
            bind.numPad.btn4,
            bind.numPad.btn5,
            bind.numPad.btn6,
            bind.numPad.btn7,
            bind.numPad.btn8,
            bind.numPad.btn9,
        )
        if(from == "money"){
            bind.numPad.btnDot.visibility = View.VISIBLE
            numberButtons.add(bind.numPad.btnDot)
        }else{
            bind.numPad.btnDot.visibility = View.INVISIBLE
        }

        for (button in numberButtons) {
            button.setOnClickListener {
                val newInput = inputText.toString() + button.text.toString()
                val currentValue = newInput.toDoubleOrNull()

                if (currentValue != null && profile?.coin_count_for_exchange?.isNotEmpty() == true) {
                    val maxAmount = Util.formatArToNumberForCrash(profile.coin_count_for_exchange).toDouble()
                    if (currentValue in 1.0..maxAmount) {
                        inputText.append(button.text)
                        bind.inputTV.text = inputText.toString()
                        bind.inputTV.error = null
                    } else {
                        bind.inputTV.error = getString(R.string.amount_greater_than) + " 1.0 " +
                                getString(R.string.nd_less_than) + " " + maxAmount
                    }
                }
            }
        }


        bind.numPad.btnClear.setOnClickListener {
            if (inputText.isNotEmpty()) {
//                inputText.deleteCharAt(inputText.length - 1)
//                bind.inputTV.text = inputText.toString()
                inputText.clear()
                bind.totalPriceTV.text = "00"
                bind.inputTV.text = inputText.toString()
            }
        }

        bind.inputTV.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                try {
                    val inputStr = s.toString()

                    if (inputStr == ".") {
                        // Prevent user from starting with just "."
                        inputText.clear()
                        inputText.append("0.")
                        bind.inputTV.text = "0."
                        return
                    }

                    val currentValue = inputStr.toDoubleOrNull()
                    if (currentValue != null && profile?.coin_count_for_exchange?.isNotEmpty() == true) {
                        val maxAmount = Util.formatArToNumberForCrash(profile.coin_count_for_exchange).toDouble()
                        // Ensure value is within range
                        if (currentValue !in 1.0..maxAmount) {
                            bind.inputTV.error = getString(R.string.amount_greater_than) + " 1.0 " +
                                    getString(R.string.nd_less_than) + " " + maxAmount
                        } else {
                            bind.inputTV.error = null
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }


            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty()) {
                    bind.btnExchange.setBackgroundColor(
                        ContextCompat.getColor(requireActivity(), R.color.colorPrimary50)
                    )
                    bind.btnExchange.isEnabled = false
                    bind.totalPriceTV.text = "00"

                    // Hide progressbar if empty
                    bind.loadingOverlay.visibility = View.GONE
                } else {
                    bind.btnExchange.isEnabled = true
                    bind.btnExchange.setBackgroundColor(
                        ContextCompat.getColor(requireActivity(), R.color.colorPrimary)
                    )

                    // Cancel previous job if user keeps typing
                    conversionJob?.cancel()
                    conversionJob = lifecycleScope.launch {
                        // Show progressbar while waiting
                        bind.loadingOverlay.visibility = View.VISIBLE
                        // Call API
                        hitConverstionValueAPI()
                    }
                }
            }


        })

        bind.allTV.setOnClickListener {
            profile?.let {
                inputText.clear()
                inputText.append(
                    if(from == "coins"){
                        it.game_earnings
                    }else it.game_earnings
                )
                bind.inputTV.text = inputText.toString()
            }
        }

        bind.btnExchange.setOnClickListener {
            App.preventMultipleClick(it)
            onBtnExchangeClicked(
                inputText.toString(),
                bind.totalPriceTV.text.toString()
            )
            dismiss()
        }


    }

    private fun hitConverstionValueAPI() {
        if(NetworkReceiver.isConnected()){
            api.coinExchange(
                GetSet.getUserId(),
                "manual",
                inputText.toString(),
                 "","game"
            ).enqueue(object:Callback<CoinExchange>{
                override fun onResponse(
                    call: Call<CoinExchange>,
                    response: Response<CoinExchange>
                ) {
                    if(response.isSuccessful){
                        Log.e(TAG, "onResponse: hitConverstionValueAPI "+Gson().toJson(response.body()) )
                        val res = response.body()
                        res?.let {
                            if(it.status == Constants.TAG_TRUE){
                                bind.totalPriceTV.text = "${it.amount}"
                                // Hide progressbar after API response (better handle inside API callback)
                                bind.loadingOverlay.visibility = View.GONE
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<CoinExchange>, t: Throwable) {
                    Log.e(TAG, "onFailure: ::::",t )
                }

            })
        }
    }

    fun formatArToNumberForCrash(n: String?): String {
        return try {
            if (n.isNullOrEmpty() || n.equals("null", ignoreCase = true)) {
                "0" // Default fallback when n is invalid
            } else {
                val d = n.toDouble() // Use Double to handle decimals
                String.format(Locale("en", "US"), "%.0f", d) // Format without decimals
            }
        } catch (e: NumberFormatException) {
            e.printStackTrace()
            "0" // Return 0 if parsing fails
        }
    }

}