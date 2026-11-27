package com.example.leobank.domain.repository

import com.example.leobank.domain.model.SavingsInfo
import com.example.leobank.domain.model.Treasure

interface SavingsRepository {
    suspend fun getSavingsInfo(): Result<SavingsInfo>
    suspend fun getTreasures(): Result<List<Treasure>>
    suspend fun getTreasureById(id: String): Result<Treasure?>
    suspend fun createTreasure(
        name: String,
        targetAmount: Double,
        balanceRounding: Double,
        expenseRounding: Double,
        expensePercentage: Double,
        regularPayment: Double,
        initialDeposit: Double
    ): Result<Treasure>
    suspend fun topUpTreasure(treasureId: String, amount: Double): Result<Boolean>
    suspend fun withdrawTreasure(treasureId: String, amount: Double): Result<Boolean>
    suspend fun breakTreasure(treasureId: String): Result<Boolean>
}
