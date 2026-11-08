package com.example.leobank.data.model

import com.google.firebase.Timestamp

data class TransactionEntity(
    val id: String = "",
    val amount: Double = 0.0,
    val cardId: String = "",
    val category: String = "",
    val iconName: String = "",
    val isIncome: Boolean = false,
    val isDeclined: Boolean = false,
    val timestamp: Timestamp? = null,
    val title: String = "",
    val userId: String = ""
)
