package com.jed.twse.util

import java.text.DecimalFormat

fun String.toMoneyFormat(): String {
    return DecimalFormat("#,###").format(this.toBigDecimalOrNull() ?: 0)
}