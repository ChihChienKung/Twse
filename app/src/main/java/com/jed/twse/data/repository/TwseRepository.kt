package com.jed.twse.data.repository

import com.jed.twse.data.api.model.BwibbuAllResponse
import com.jed.twse.data.api.model.StockDayAllResponse
import com.jed.twse.data.api.model.StockDayAvgAllResponse
import com.jed.twse.data.api.model.StockInfo
import kotlinx.coroutines.flow.Flow

interface TwseRepository {
    fun getBwibbuAll(): Flow<List<BwibbuAllResponse>>
     fun getStockDayAvgAll(): Flow<List<StockDayAvgAllResponse>>
     fun getStockDayAll(): Flow<List<StockDayAllResponse>>
     fun getStockInfo(): Flow<List<StockInfo>>
}