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
        userId = userId,
        comment = comment
    )
    return if (context != null) domainTx.getLocalizedTransaction(context) else domainTx
}

fun Transaction.getLocalizedTransaction(context: Context): Transaction {
    val localizedTitle = getLocalizedTitle(title, isIncome, iconName, context)
    val localizedCategory = getLocalizedCategory(category, iconName, context)
    return this.copy(
        title = localizedTitle,
        category = localizedCategory
    )
}

private fun getLocalizedTitle(rawTitle: String, isIncome: Boolean, iconName: String, context: Context): String {
    if (iconName == "ic_treasure" || rawTitle.contains("«")) {
        val treasureName = if (rawTitle.contains("«") && rawTitle.contains("»")) {
            rawTitle.substringAfter("«").substringBefore("»").trim()
        } else ""

        if (treasureName.isNotEmpty()) {
            return when {
                rawTitle.contains("sındırıldı") || rawTitle.contains("broken") || rawTitle.contains("разбита") ->
                    context.getString(R.string.tx_title_treasure_break_format, treasureName)
                isIncome ->
                    context.getString(R.string.tx_title_treasure_withdraw_format, treasureName)
                else ->
                    context.getString(R.string.tx_title_treasure_topup_format, treasureName)
            }
        }
    }

    if (iconName == "ic_transfer") {
        val rawDetail = if (rawTitle.contains("(") && rawTitle.contains(")")) {
            rawTitle.substringAfter("(").substringBefore(")").trim()
        } else ""

        val cardMask = formatSixFourMask(rawDetail)

        return if (isIncome) {
            context.getString(R.string.tx_title_income_transfer_format, cardMask.ifEmpty { rawDetail })
        } else {
            if (cardMask.isNotEmpty()) {
                context.getString(R.string.tx_title_transfer_format, cardMask)
            } else {
                context.getString(R.string.tx_title_transfer_default)
            }
        }
    }

    if (iconName == "ic_topup") {
        val rawDetail = if (rawTitle.contains("(") && rawTitle.contains(")")) {
            rawTitle.substringAfter("(").substringBefore(")").trim()
        } else ""

        val cardMask = formatSixFourMask(rawDetail)
        val localizedSource = if (cardMask.isNotEmpty()) cardMask else context.getString(R.string.topup_source_other_card)
        return context.getString(R.string.tx_title_topup_format, localizedSource)
    }

    return rawTitle
}

private fun formatSixFourMask(rawDetail: String): String {
    val digitsOnly = rawDetail.filter { it.isDigit() }
    return if (digitsOnly.length >= 10) {
        val first6 = digitsOnly.take(6)
        val last4 = digitsOnly.takeLast(4)
        "$first6****$last4"
    } else if (digitsOnly.length >= 4 && (rawDetail.contains("*") || rawDetail.startsWith("••••"))) {
        val last4 = digitsOnly.takeLast(4)
        "552209****$last4"
    } else {
        rawDetail
    }
}

private fun getLocalizedCategory(rawCategory: String, iconName: String, context: Context): String {
    return when (iconName) {
        "ic_transfer" -> context.getString(R.string.tx_subtitle_card_transfer)
        "ic_topup" -> context.getString(R.string.tx_subtitle_topup)
        "ic_treasure" -> context.getString(R.string.category_treasure)
        else -> rawCategory
    }
}
