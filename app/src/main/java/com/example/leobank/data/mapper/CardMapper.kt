package com.example.leobank.data.mapper

import com.example.leobank.data.model.CardEntity
import com.example.leobank.domain.model.CardInfo

fun CardEntity.toDomain(): CardInfo {
    val rawNumber = cardNumber.ifEmpty { "4098 5844 7831 1465" }
    val maskedNumber = if (rawNumber.length >= 4) {
        "•••• " + rawNumber.takeLast(4)
    } else {
        "•••• 7865"
    }
    return CardInfo(
        cardId = cardId.ifEmpty { "card1" },
        cardHolderName = cardHolderName.ifEmpty { "AYSUN AGHAZADE" },
        cardNumber = rawNumber,
        cardNumberMasked = maskedNumber,
        cvv = cvv.ifEmpty { "409" },
        expireDate = expireDate.ifEmpty { "12/28" },
        balance = balance.toBigDecimal(),
        cashbackBalance = cashbackBalance.toBigDecimal(),
        savingsBalance = savingsBalance.toBigDecimal(),
        isBlocked = isBlocked,
        currency = "₼",
        cardType = "VISA"
    )
}
