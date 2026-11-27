package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.repository.SavingsRepository
import javax.inject.Inject

class GetTreasureByIdUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(id: String): Result<Treasure?> {
        return savingsRepository.getTreasureById(id)
    }
}
