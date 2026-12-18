package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.repository.SavingsRepository
import javax.inject.Inject

class CreateTreasureUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(
        name: String,
        targetAmount: Double,
        balanceRounding: Double = 0.0,
        expenseRounding: Double = 0.0,
        expensePercentage: Double = 0.0,
        regularPayment: Double = 0.0,
        initialDeposit: Double = 0.0
    ): Result<Treasure> {
        return savingsRepository.createTreasure(
            name = name,
            targetAmount = targetAmount,
            balanceRounding = balanceRounding,
            expenseRounding = expenseRounding,
            expensePercentage = expensePercentage,
            regularPayment = regularPayment,
            initialDeposit = initialDeposit
        )
    }
}
