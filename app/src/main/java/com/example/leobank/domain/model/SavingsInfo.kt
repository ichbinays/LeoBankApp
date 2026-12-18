package com.example.leobank.domain.model

data class SavingsInfo(
    val totalSavings: Double = 0.0,
    val currency: String = "₼",
    val depositsCount: Int = 0,
    val treasuresCount: Int = 0,
    val treasures: List<Treasure> = emptyList()
)
