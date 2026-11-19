package com.example.leobank.data.mapper

import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.domain.model.Transaction

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        title = title,
        category = category,
        amount = amount,
        currency = "₼",
        cardId = cardId,
        iconName = iconName,
        isIncome = isIncome,
        isDeclined = isDeclined,
        timestampMillis = timestamp?.toDate()?.time,
        userId = userId
    )
}
