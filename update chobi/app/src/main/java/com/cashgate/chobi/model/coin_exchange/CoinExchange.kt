package com.cashgate.chobi.model.coin_exchange

import com.google.gson.annotations.SerializedName


data class CoinExchange (

  @SerializedName("status"         ) var status        : String?                  = null,
  @SerializedName("exchanges_list" ) var exchangesList : ArrayList<ExchangesList> = arrayListOf(),
  @SerializedName("coins" ) var coinCount : String?    = null,
  @SerializedName("amount") var amount    : String? = null,

)