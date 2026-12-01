package com.cashgate.chobi.model.payfort

import com.google.gson.annotations.SerializedName


data class PayfortResponse (

  @SerializedName("response_code"       ) var responseCode       : String? = null,
  @SerializedName("device_id"           ) var deviceId           : String? = null,
  @SerializedName("response_message"    ) var responseMessage    : String? = null,
  @SerializedName("service_command"     ) var serviceCommand     : String? = null,
  @SerializedName("sdk_token"           ) var sdkToken           : String? = null,
  @SerializedName("signature"           ) var signature          : String? = null,
  @SerializedName("merchant_identifier" ) var merchantIdentifier : String? = null,
  @SerializedName("access_code"         ) var accessCode         : String? = null,
  @SerializedName("language"            ) var language           : String? = null,
  @SerializedName("status"              ) var status             : String? = null

)