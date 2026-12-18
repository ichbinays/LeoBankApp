package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.repository.SavingsRepository
import javax.inject.Inject

class GetTreasuresUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(): Result<List<Treasure>> {
        return savingsRepository.getTreasures()
    }
}
