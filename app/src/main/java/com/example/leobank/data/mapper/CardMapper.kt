package com.example.leobank.data.mapper

import com.example.leobank.data.model.CardEntity
import com.example.leobank.domain.model.CardInfo

fun CardEntity.toDomain(): CardInfo {
    val maskedNumber = if (cardNumber.length >= 4) {
        "•••• " + cardNumber.takeLast(4)
    } else {
        "•••• 8888"
    }
    return CardInfo(
        cardId = cardId,
        cardHolderName = cardHolderName.ifEmpty { "Ays" },
        cardNumber = cardNumber.ifEmpty { "4091 8888 8888 8888" },
        cardNumberMasked = maskedNumber,
        cvv = cvv.ifEmpty { "409" },
        expireDate = expireDate.ifEmpty { "12/28" },
        balance = balance,
        cashbackBalance = cashbackBalance,
        savingsBalance = savingsBalance,
        isBlocked = isBlocked,
        currency = "₼",
        cardType = "VISA"
    )
}
