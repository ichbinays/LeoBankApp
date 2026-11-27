package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.repository.SavingsRepository
import javax.inject.Inject

class TopUpTreasureUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(treasureId: String, amount: Double): Result<Boolean> {
        return savingsRepository.topUpTreasure(treasureId, amount)
    }
}
