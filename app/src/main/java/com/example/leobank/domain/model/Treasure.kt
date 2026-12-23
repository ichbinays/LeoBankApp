package com.example.leobank.domain.model

import java.math.BigDecimal

data class Treasure(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val targetAmount: BigDecimal = BigDecimal.ZERO,
    val currentAmount: BigDecimal = BigDecimal.ZERO,
    val colorHex: String = "#FFA500",
    val createdAt: String = "",
    val balanceRounding: BigDecimal = BigDecimal.ZERO,
    val expenseRounding: BigDecimal = BigDecimal.ZERO,
    val expensePercentage: Double = 0.0,
    val regularPayment: BigDecimal = BigDecimal.ZERO,
    val earnedInterest: BigDecimal = BigDecimal.ZERO
)
