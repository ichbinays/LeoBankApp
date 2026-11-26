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
    val localizedCategory = getLocalizedCategory(category, isIncome, iconName, context)
    return this.copy(
        title = localizedTitle,
        category = localizedCategory
    )
}

private fun getLocalizedTitle(rawTitle: String, isIncome: Boolean, iconName: String, context: Context): String {
    val isTransfer = iconName == "ic_transfer" ||
            rawTitle.contains("Karta köçürmə") ||
            rawTitle.contains("Card transfer") ||
            rawTitle.contains("Перевод") ||
            rawTitle.contains("tərəfindən köçürmə")

    if (isTransfer) {
        val rawDetail = if (rawTitle.contains("(") && rawTitle.contains(")")) {
            rawTitle.substringAfter("(").substringBefore(")").trim()
        } else if (rawTitle.contains("tərəfindən köçürmə")) {
            rawTitle.substringBefore("tərəfindən köçürmə").trim()
        } else if (rawTitle.contains("Transfer from")) {
            rawTitle.substringAfter("Transfer from").trim()
        } else if (rawTitle.contains("Перевод от")) {
            rawTitle.substringAfter("Перевод от").trim()
        } else {
            rawTitle.replace("Karta köçürmə", "").replace("Card transfer", "").replace("Перевод на карту", "").trim()
        }

        val cardMask = formatSixFourMask(rawDetail)

        return if (isIncome) {
            context.getString(R.string.tx_title_income_transfer_format, cardMask.ifEmpty { rawDetail })
        } else {
            if (cardMask.isNotEmpty()) cardMask else rawTitle
        }
    }

    if (isIncome && (iconName == "ic_topup" || rawTitle.contains("Balansın artırılması") || rawTitle.contains("Top-up") || rawTitle.contains("Пополнение"))) {
        val rawDetail = if (rawTitle.contains("(") && rawTitle.contains(")")) {
            rawTitle.substringAfter("(").substringBefore(")").trim()
        } else ""

        val localizedSource = when {
            rawDetail.isEmpty() ||
            rawDetail.contains("Başqa kartdan") ||
            rawDetail.contains("other card") ||
            rawDetail.contains("другой карты") -> context.getString(R.string.topup_source_other_card)

            else -> formatSixFourMask(rawDetail)
        }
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

private fun getLocalizedCategory(rawCategory: String, isIncome: Boolean, iconName: String, context: Context): String {
    if (iconName == "ic_transfer" || rawCategory.contains("Köçürmələr") || rawCategory.contains("Transfers") || rawCategory.contains("Переводы")) {
        return context.getString(R.string.tx_subtitle_card_transfer)
    }

    if (iconName == "ic_topup" || rawCategory.contains("Köçürmə") || rawCategory.contains("Top-up") || rawCategory.contains("Пополнение")) {
        return context.getString(R.string.tx_subtitle_topup)
    }

    return when {
        rawCategory.contains("Ərzaq") || rawCategory.contains("Supermarket") || rawCategory.contains("Groceries") || rawCategory.contains("Продукты") ->
            context.getString(R.string.tx_category_groceries)
        rawCategory.contains("Kitab") || rawCategory.contains("dəftərxana") || rawCategory.contains("Books") || rawCategory.contains("Книги") ->
            context.getString(R.string.tx_category_books)
        rawCategory.contains("Restoran") || rawCategory.contains("Kafe") || rawCategory.contains("Restaurants") || rawCategory.contains("Рестораны") ->
            context.getString(R.string.tx_category_restaurants_cafes)
        rawCategory.contains("Nəqliyyat") || rawCategory.contains("Taksi") || rawCategory.contains("Transport") || rawCategory.contains("Транспорт") ->
            context.getString(R.string.tx_category_transport_taxi)
        rawCategory.contains("Geyim") || rawCategory.contains("ayaqqabı") || rawCategory.contains("Clothing") || rawCategory.contains("Одежда") ->
            context.getString(R.string.tx_category_clothing)
        rawCategory.contains("Mobil") || rawCategory.contains("Mobile") || rawCategory.contains("Мобильные") ->
            context.getString(R.string.tx_category_mobile_payments)
        rawCategory.contains("Kommunal") || rawCategory.contains("Utilities") || rawCategory.contains("Коммунальные") ->
            context.getString(R.string.tx_category_utilities)
        rawCategory.contains("Xidmət") || rawCategory.contains("Services") || rawCategory.contains("Услуги") ->
            context.getString(R.string.tx_category_services)
        else -> rawCategory
    }
}
