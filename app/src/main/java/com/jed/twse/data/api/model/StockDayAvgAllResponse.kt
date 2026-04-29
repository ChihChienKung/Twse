package com.jed.twse.data.api.model

data class StockDayAvgAllResponse(
    val ClosingPrice: String,
    val Code: String,
    val Date: String,
    val MonthlyAveragePrice: String,
    val Name: String
)