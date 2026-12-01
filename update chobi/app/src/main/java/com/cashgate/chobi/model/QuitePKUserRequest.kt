package com.cashgate.chobi.model

import com.google.gson.annotations.SerializedName


data class QuitePKUserRequest(
    @SerializedName("main_stream_name")
    var mainStreamName: String,
    @SerializedName("stream_id")
    var streamId: String
)