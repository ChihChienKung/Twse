package com.jed.twse.data.api.model

data class StockDayAllResponse(
    val Change: String,
    val ClosingPrice: String,
    val Code: String,
    val Date: String,
    val HighestPrice: String,
    val LowestPrice: String,
    val Name: String,
    val OpeningPrice: String,
    val TradeValue: String,
    val TradeVolume: String,
    val Transaction: String
)