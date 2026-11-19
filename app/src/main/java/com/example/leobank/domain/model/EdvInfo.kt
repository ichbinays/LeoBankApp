package com.example.leobank.domain.model

data class EdvInfo(
    val totalBalance: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val currency: String = "₼"
)
