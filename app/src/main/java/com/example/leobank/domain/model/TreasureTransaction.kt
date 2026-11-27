package com.example.leobank.domain.model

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
    val amount: Double = 0.0,
    val timestampMillis: Long = System.currentTimeMillis(),
    val type: TreasureTransactionType = TreasureTransactionType.TOP_UP
)
