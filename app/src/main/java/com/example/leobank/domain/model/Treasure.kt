package com.example.leobank.domain.model

data class Treasure(
    val id: String = "",
    val name: String = "",
    val targetAmount: Double = 0.0,
    val currentAmount: Double = 0.0,
    val colorHex: String = "#FFA500", // e.g. #FFA500 (orange), #FF3B30 (red), #AF52DE (purple), #34C759 (green), #5856D6 (blue)
    val createdAt: String = "",
    val balanceRounding: Double = 0.0,
    val expenseRounding: Double = 0.0,
    val expensePercentage: Double = 0.0,
    val regularPayment: Double = 0.0,
    val earnedInterest: Double = 0.0
)
