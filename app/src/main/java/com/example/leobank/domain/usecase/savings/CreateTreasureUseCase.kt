package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.repository.SavingsRepository
import java.math.BigDecimal
import javax.inject.Inject

class CreateTreasureUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(
        name: String,
        targetAmount: BigDecimal,
        balanceRounding: BigDecimal = BigDecimal.ZERO,
        expenseRounding: BigDecimal = BigDecimal.ZERO,
        expensePercentage: Double = 0.0,
        regularPayment: BigDecimal = BigDecimal.ZERO,
        initialDeposit: BigDecimal = BigDecimal.ZERO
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
