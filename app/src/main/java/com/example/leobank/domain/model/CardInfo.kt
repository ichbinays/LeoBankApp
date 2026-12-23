package com.example.leobank.domain.model

import java.math.BigDecimal

data class CardInfo(
    val cardId: String = "",
    val cardHolderName: String = "",
    val cardNumber: String = "",
    val cardNumberMasked: String = "",
    val cvv: String = "",
    val expireDate: String = "",
    val balance: BigDecimal = BigDecimal.ZERO,
    val cashbackBalance: BigDecimal = BigDecimal.ZERO,
    val savingsBalance: BigDecimal = BigDecimal.ZERO,
    val isBlocked: Boolean = false,
    val currency: String = "₼",
    val cardType: String = "VISA"
)
