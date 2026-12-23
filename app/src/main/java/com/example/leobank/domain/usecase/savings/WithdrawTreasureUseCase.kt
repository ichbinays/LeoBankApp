package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.repository.SavingsRepository
import java.math.BigDecimal
import javax.inject.Inject

class WithdrawTreasureUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(treasureId: String, amount: BigDecimal): Result<Boolean> {
        return savingsRepository.withdrawTreasure(treasureId, amount)
    }
}
