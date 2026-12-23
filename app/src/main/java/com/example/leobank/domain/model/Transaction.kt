package com.example.leobank.domain.model

import java.math.BigDecimal

data class Transaction(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val amount: BigDecimal = BigDecimal.ZERO,
    val currency: String = "₼",
    val cardId: String = "",
    val iconName: String = "",
    val isIncome: Boolean = false,
    val isDeclined: Boolean = false,
    val timestampMillis: Long? = null,
    val userId: String = "",
    val comment: String = ""
)
