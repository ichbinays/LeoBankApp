package com.example.leobank.data.model

import com.google.firebase.firestore.PropertyName

data class TreasureEntity(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val colorHex: String = "#FFA500",
    val createdAt: String = "",
    val balanceRounding: Double = 0.0,
    val expenseRounding: Double = 0.0,
    val expensePercentage: Double = 0.0,
    val regularPayment: Double = 0.0,
    val earnedInterest: Double = 0.0,
)
