package com.example.leobank.domain.model

data class DepositOption(
    val months: Int,
    val durationText: String,
    val rateEndTerm: String,
    val rateMonthly: String,
    val isTaxFree: Boolean = false
) {
    fun rate(isMonthly: Boolean): String = if (isMonthly) rateMonthly else rateEndTerm
}
