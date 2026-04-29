package com.jed.twse.util

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed class StringEx {
    data class DynamicString(val value: String) : StringEx()

    class StringResource(@StringRes val resId: Int, vararg val args: Any) : StringEx()

    @Composable
    fun asString(): String {
        return when (this) {
            is DynamicString -> value
            is StringResource -> stringResource(resId, *args)
        }
    }
}