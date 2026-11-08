package com.example.leobank.data.model

data class CardEntity(
    val cardId: String = "",
    val cardHolderName: String = "",
    val cardNumber: String = "",
    val cvv: String = "",
    val expireDate: String = "",
    val balance: Double = 0.0,
    val isBlocked: Boolean = false,
    val userId: String = ""
)