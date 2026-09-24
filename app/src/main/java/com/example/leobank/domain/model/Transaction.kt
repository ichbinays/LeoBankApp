package com.example.leobank.domain.model

import androidx.compose.ui.graphics.Color

data class Transaction(
    val id: String,
    val title: String,
    val category: String,
    val amount: Double,
    val currency: String = "₼",
    val date: String,
    val isPromo: Boolean = false,
    val iconRes: Int? = null,
    val promoColor: Color? = null
)
