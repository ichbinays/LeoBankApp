package com.example.leobank.presentation.util

import androidx.annotation.StringRes
import com.example.leobank.R
import java.math.BigDecimal
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale

fun formatPrice(p: Double): String = when {
    p >= 1.0 -> String.format(Locale.US, "%,.2f", p)
    p >= 0.1 -> String.format(Locale.US, "%.4f", p)
    else -> String.format(Locale.US, "%.5f", p)
}

fun formatUsd(p: Double): String = "$" + formatPrice(p)

fun formatMoney(amount: BigDecimal): String = "$" + String.format(Locale.US, "%,.2f", amount)

fun formatPercent(v: Double): String = String.format(Locale.US, "%+.3f%%", v)

@StringRes
fun Throwable.userMessageRes(): Int {
    val msg = message.orEmpty()
    return when {
        this is UnknownHostException || this is ConnectException || this is SocketTimeoutException ||
                msg.contains("host", ignoreCase = true) || msg.contains("connect", ignoreCase = true) ->
            R.string.invest_error_network
        msg.contains("401", ignoreCase = true) || msg.contains("unauthorized", ignoreCase = true) ||
                msg.contains("403", ignoreCase = true) ->
            R.string.invest_error_auth
        msg.contains("404", ignoreCase = true) || msg.contains("500", ignoreCase = true) ||
                msg.contains("http", ignoreCase = true) ->
            R.string.invest_error_server
        else -> R.string.invest_error_general
    }
}
