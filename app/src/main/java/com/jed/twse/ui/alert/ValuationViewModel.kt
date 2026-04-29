package com.jed.twse.ui.alert

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jed.twse.R
import com.jed.twse.data.api.model.BwibbuAllResponse
import com.jed.twse.data.repository.TwseRepository
import com.jed.twse.ui.common.UiState
import com.jed.twse.util.StringEx
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ValuationViewModel @Inject constructor(
    private val repository: TwseRepository
) : ViewModel() {

    private val _stockCode = MutableStateFlow<String?>(null)
    val stockCode: StateFlow<String?> = _stockCode.asStateFlow()

    val uiState: StateFlow<UiState<BwibbuAllResponse>> = combine(repository.getBwibbuAll(), stockCode)
        { data, code ->
            data.find { it.Code == code }
        }
        .map { data ->
            if (data == null)
                UiState.Error(StringEx.StringResource(R.string.noData))
            else
                UiState.Success(data) as UiState<BwibbuAllResponse>
        }
        .catch { error ->
            val errorMessage = if (error.message != null) {
                StringEx.DynamicString(error.message!!)
            } else {
                StringEx.StringResource(R.string.unknownError)
            }
            emit(UiState.Error(errorMessage))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UiState.Loading
        )

    fun setStockCode(code: String?) {
        _stockCode.value = code
    }
}