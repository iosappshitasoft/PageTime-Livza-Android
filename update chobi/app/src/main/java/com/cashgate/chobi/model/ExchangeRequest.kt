package com.cashgate.chobi.model

data class ExchangeRequest(
    val user_id: String,
    val exchange_coin: Double,
    val exchange_amount: Double
)

