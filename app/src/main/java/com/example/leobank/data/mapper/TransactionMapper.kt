package com.example.leobank.data.mapper

import android.content.Context
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.domain.model.Transaction
import com.example.leobank.util.getLocalizedTransaction

fun TransactionEntity.toDomain(context: Context? = null): Transaction {
    val domainTx = Transaction(
        id = id,
        title = title,
        category = category,
        amount = amount.toBigDecimal(),
        currency = "₼",
        cardId = cardId,
        iconName = iconName,
        isIncome = isIncome,
        isDeclined = isDeclined,
        timestampMillis = timestamp?.toDate()?.time,
        userId = userId,
        comment = comment
    )
    return if (context != null) domainTx.getLocalizedTransaction(context) else domainTx
}
