package com.example.leobank.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class TransactionEntity(
    val id: String = "",
    val amount: Double = 0.0,
    val cardId: String = "",
    val category: String = "",
    val iconName: String = "",
    @get:PropertyName("isIncome") @set:PropertyName("isIncome") var isIncome: Boolean = false,
    @get:PropertyName("isDeclined") @set:PropertyName("isDeclined") var isDeclined: Boolean = false,
    val timestamp: Timestamp? = null,
    val title: String = "",
    val userId: String = "",
    val comment: String = ""
)
