package com.cashgate.chobi.model.payfort

import com.google.gson.annotations.SerializedName


data class PayFortCreateSDKToken (

  @SerializedName("status"           ) var status          : String?          = null,
  @SerializedName("saved_card_token"           ) var saved_card_token          : String?          = null,
  @SerializedName("payfort_response" ) var payfortResponse : PayfortResponse? = PayfortResponse()

)