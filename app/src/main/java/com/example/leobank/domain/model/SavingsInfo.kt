package com.example.leobank.domain.model

import java.math.BigDecimal

data class SavingsInfo(
    val totalSavings: BigDecimal = BigDecimal.ZERO,
    val currency: String = "₼",
    val depositsCount: Int = 0,
    val treasuresCount: Int = 0,
    val treasures: List<Treasure> = emptyList()
)
