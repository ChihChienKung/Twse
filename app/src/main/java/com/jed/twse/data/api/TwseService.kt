package com.jed.twse.data.api

import com.jed.twse.data.api.model.BwibbuAllResponse
import com.jed.twse.data.api.model.StockDayAllResponse
import com.jed.twse.data.api.model.StockDayAvgAllResponse
import retrofit2.http.GET

interface TwseService {
    @GET("exchangeReport/BWIBBU_ALL")
    suspend fun getBwibbuAll(): List<BwibbuAllResponse>

    @GET("exchangeReport/STOCK_DAY_AVG_ALL")
    suspend fun getStockDayAvgAll(): List<StockDayAvgAllResponse>

    @GET("exchangeReport/STOCK_DAY_ALL")
    suspend fun getStockDayAll(): List<StockDayAllResponse>
}