package com.jed.twse.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jed.twse.R
import com.jed.twse.data.api.model.StockInfo
import com.jed.twse.data.repository.TwseRepository
import com.jed.twse.ui.common.SortOrder
import com.jed.twse.ui.common.UiState
import com.jed.twse.util.StringEx
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class InfoViewModel @Inject constructor(
    private val repository: TwseRepository
) : ViewModel() {
    private val _sortOrder = MutableStateFlow(SortOrder.DESCENDING)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    val uiState: StateFlow<UiState<List<StockInfo>>> = combine(repository.getStockInfo(), sortOrder)
        { data, order ->
            when (order) {
                SortOrder.ASCENDING -> data.sortedBy { it.Code }
                SortOrder.DESCENDING -> data.sortedByDescending { it.Code }
            }
        }
        .map { data -> UiState.Success(data) as UiState<List<StockInfo>> }
        .catch { error ->
            val errorMessage = if (error.message != null) {
                StringEx.DynamicString(error.message!!)
            } else {
                StringEx.StringResource(R.string.unknownError)
            }
            emit(UiState.Error(errorMessage))
        }
        .flowOn(Dispatchers.IO)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UiState.Loading
        )

    fun updateSortOrder(newOrder: SortOrder) {
        _sortOrder.value = newOrder
    }
}
