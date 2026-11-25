package com.example.leobank.data.mapper

import android.content.Context
import com.example.leobank.R
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.domain.model.Transaction

fun TransactionEntity.toDomain(context: Context? = null): Transaction {
    val domainTx = Transaction(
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
    return if (context != null) domainTx.getLocalizedTransaction(context) else domainTx
}

fun Transaction.getLocalizedTransaction(context: Context): Transaction {
    val localizedTitle = getLocalizedTitle(title, isIncome, iconName, context)
    val localizedCategory = getLocalizedCategory(category, isIncome, iconName, context)
    return this.copy(
        title = localizedTitle,
        category = localizedCategory
    )
}

private fun getLocalizedTitle(rawTitle: String, isIncome: Boolean, iconName: String, context: Context): String {
    val isTopUp = isIncome || iconName == "ic_topup" ||
            rawTitle.contains("Balansın artırılması") ||
            rawTitle.contains("Top-up") ||
            rawTitle.contains("Пополнение")

    val rawDetail = if (rawTitle.contains("(") && rawTitle.contains(")")) {
        rawTitle.substringAfter("(").substringBefore(")").trim()
    } else {
        ""
    }

    return if (isTopUp) {
        val localizedSource = when {
            rawDetail.isEmpty() ||
            rawDetail.contains("Başqa kartdan") ||
            rawDetail.contains("other card") ||
            rawDetail.contains("другой карты") -> context.getString(R.string.topup_source_other_card)

            else -> formatMaskOrDetail(rawDetail)
        }
        context.getString(R.string.tx_title_topup_format, localizedSource)
    } else {
        val formattedDetail = if (rawDetail.isEmpty()) {
            context.getString(R.string.tx_title_transfer_default)
        } else {
            formatMaskOrDetail(rawDetail)
        }
        context.getString(R.string.tx_title_transfer_format, formattedDetail)
    }
}

private fun formatMaskOrDetail(rawDetail: String): String {
    val hasLetters = rawDetail.any { it.isLetter() }
    val digitsOnly = rawDetail.filter { it.isDigit() }

    return if (!hasLetters && digitsOnly.length >= 3) {
        "•••• " + digitsOnly.takeLast(4)
    } else {
        rawDetail
    }
}

private fun getLocalizedCategory(rawCategory: String, isIncome: Boolean, iconName: String, context: Context): String {
    return if (isIncome || iconName == "ic_topup" || rawCategory.contains("Köçürmə")) {
        context.getString(R.string.tx_category_topup)
    } else {
        context.getString(R.string.tx_category_transfers)
    }
}
