package com.jed.twse.data.api.model

data class StockInfo (
    val Code: String,
    val Name: String,
    val Change: String,
    val MonthlyAveragePrice: String,
    val HighestPrice: String,
    val LowestPrice: String,
    val OpeningPrice: String,
    val ClosingPrice: String,
    val TradeValue: String,
    val TradeVolume: String,
    val Transaction: String
)