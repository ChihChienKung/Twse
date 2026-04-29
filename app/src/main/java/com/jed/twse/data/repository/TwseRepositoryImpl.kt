package com.jed.twse.data.repository

import com.jed.twse.data.api.TwseService
import com.jed.twse.data.api.model.BwibbuAllResponse
import com.jed.twse.data.api.model.StockDayAllResponse
import com.jed.twse.data.api.model.StockDayAvgAllResponse
import com.jed.twse.data.api.model.StockInfo
import com.jed.twse.util.toMoneyFormat
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class TwseRepositoryImpl @Inject constructor(
    private val apiService: TwseService
) : TwseRepository {

    override fun getBwibbuAll(): Flow<List<BwibbuAllResponse>> = flow {
        emit(apiService.getBwibbuAll())
    }

    override fun getStockDayAvgAll(): Flow<List<StockDayAvgAllResponse>> = flow {
        emit(apiService.getStockDayAvgAll())
    }

    override fun getStockDayAll(): Flow<List<StockDayAllResponse>> = flow {
        emit(apiService.getStockDayAll())
    }

    override fun getStockInfo(): Flow<List<StockInfo>> = combine(
        getStockDayAll(),
        getStockDayAvgAll()
    ) { stocksDayAll, stockDayAvgAll ->
        val stockDayAvgAll = stockDayAvgAll.associateBy { it.Code }
        stocksDayAll.mapNotNull { stockDay ->
            val stockDayAvg = stockDayAvgAll[stockDay.Code]
            if (stockDayAvg != null) {
                StockInfo(
                    Code = stockDay.Code,
                    Name = stockDay.Name,
                    Change = stockDay.Change,
                    MonthlyAveragePrice = stockDayAvg.MonthlyAveragePrice,
                    HighestPrice = stockDay.HighestPrice,
                    LowestPrice = stockDay.LowestPrice,
                    OpeningPrice = stockDay.OpeningPrice,
                    ClosingPrice = stockDay.ClosingPrice,
                    TradeValue = stockDay.TradeValue.toMoneyFormat(),
                    TradeVolume = stockDay.TradeVolume,
                    Transaction = stockDay.Transaction,
                )
            } else {
                null
            }
        }
    }

}