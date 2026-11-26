package com.example.leobank.domain.model

data class Transaction(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val amount: Double = 0.0,
    val currency: String = "₼",
    val cardId: String = "",
    val iconName: String = "",
    val isIncome: Boolean = false,
    val isDeclined: Boolean = false,
    val timestampMillis: Long? = null,
    val userId: String = "",
    val comment: String = ""
)
