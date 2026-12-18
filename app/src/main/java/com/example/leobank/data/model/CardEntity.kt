package com.example.leobank.data.model

import com.google.firebase.firestore.PropertyName

data class CardEntity(
    val cardId: String = "",
    val cardHolderName: String = "",
    val cardNumber: String = "",
    val cvv: String = "",
    val expireDate: String = "",
    val balance: Double = 0.0,
    val cashbackBalance: Double = 0.0,
    val savingsBalance: Double = 0.0,
    @get:PropertyName("isBlocked") @set:PropertyName("isBlocked") var isBlocked: Boolean = false,
    val userId: String = ""
)
