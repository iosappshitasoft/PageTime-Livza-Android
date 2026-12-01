package com.cashgate.chobi.model.coin_exchange

import com.google.gson.annotations.SerializedName


data class ExchangesList (

  @SerializedName("coin_count" ) var coinCount : Double?    = null,
  @SerializedName("amount") var amount    : String? = null,
  var isSelected    : Boolean = false

)