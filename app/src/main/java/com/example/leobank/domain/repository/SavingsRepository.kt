package com.example.leobank.domain.repository

import com.example.leobank.domain.model.SavingsInfo
import com.example.leobank.domain.model.Treasure
import java.math.BigDecimal

interface SavingsRepository {
    suspend fun getSavingsInfo(): Result<SavingsInfo>
    suspend fun getTreasures(): Result<List<Treasure>>
    suspend fun getTreasureById(id: String): Result<Treasure?>
    suspend fun createTreasure(
        name: String,
        targetAmount: BigDecimal,
        balanceRounding: BigDecimal,
        expenseRounding: BigDecimal,
        expensePercentage: Double,
        regularPayment: BigDecimal,
        initialDeposit: BigDecimal
    ): Result<Treasure>
    suspend fun topUpTreasure(treasureId: String, amount: BigDecimal): Result<Boolean>
    suspend fun withdrawTreasure(treasureId: String, amount: BigDecimal): Result<Boolean>
    suspend fun breakTreasure(treasureId: String): Result<Boolean>
}
