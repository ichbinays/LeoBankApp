package com.example.leobank.domain.model

data class CardInfo(
    val balance: Double,
    val currency: String = "₼",
    val cardNumberMasked: String,
    val cardType: String = "VISA"
)
