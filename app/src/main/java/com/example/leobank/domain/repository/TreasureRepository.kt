package com.example.leobank.domain.repository

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.model.TreasureTransaction
import java.math.BigDecimal

interface TreasureRepository {
    suspend fun canCreateTreasure(): Result<Unit>
    suspend fun createTreasure(
        name: String,
        targetAmount: BigDecimal,
        colorHex: String,
        initialAmount: BigDecimal
    ): Result<Treasure>
    suspend fun getTreasureTransactions(treasureId: String): Result<List<TreasureTransaction>>
}
