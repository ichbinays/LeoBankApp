package com.example.leobank.domain.repository

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.model.TreasureTransaction

interface TreasureRepository {
    suspend fun canCreateTreasure(): Result<Unit>
    suspend fun createTreasure(
        name: String,
        targetAmount: Double,
        colorHex: String,
        initialAmount: Double
    ): Result<Treasure>
    suspend fun getTreasureTransactions(treasureId: String): Result<List<TreasureTransaction>>
}
