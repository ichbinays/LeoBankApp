package com.example.leobank.domain.model

import java.math.BigDecimal

enum class TreasureTransactionType {
    TOP_UP,
    INTEREST,
    WITHDRAWAL
}

data class TreasureTransaction(
    val id: String = "",
    val treasureId: String = "",
    val titleResId: Int? = null,
    val title: String = "",
    val amount: BigDecimal = BigDecimal.ZERO,
    val timestampMillis: Long = System.currentTimeMillis(),
    val type: TreasureTransactionType = TreasureTransactionType.TOP_UP
)
