package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.repository.SavingsRepository
import javax.inject.Inject

class BreakTreasureUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(treasureId: String): Result<Boolean> {
        return savingsRepository.breakTreasure(treasureId)
    }
}
