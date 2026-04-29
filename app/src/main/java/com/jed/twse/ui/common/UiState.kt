package com.jed.twse.ui.common

import com.jed.twse.util.StringEx

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: StringEx) : UiState<Nothing>()
}