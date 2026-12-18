package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.repository.TreasureRepository
import javax.inject.Inject

class CanCreateTreasureUseCase @Inject constructor(
    private val treasureRepository: TreasureRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return treasureRepository.canCreateTreasure()
    }
}
