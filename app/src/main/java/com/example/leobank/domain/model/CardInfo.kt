package com.example.leobank.domain.model

data class CardInfo(
    val cardId: String = "",
    val cardHolderName: String = "",
    val cardNumber: String = "",
    val cardNumberMasked: String = "",
    val cvv: String = "",
    val expireDate: String = "",
    val balance: Double = 0.0,
    val cashbackBalance: Double = 0.0,
    val savingsBalance: Double = 0.0,
    val isBlocked: Boolean = false,
    val currency: String = "₼",
    val cardType: String = "VISA"
)
