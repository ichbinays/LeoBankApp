package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.model.TreasureTransaction
import com.example.leobank.domain.repository.TreasureRepository
import javax.inject.Inject

class GetTreasureTransactionsUseCase @Inject constructor(
    private val treasureRepository: TreasureRepository
) {
    suspend operator fun invoke(treasureId: String): Result<List<TreasureTransaction>> {
        return treasureRepository.getTreasureTransactions(treasureId)
    }
}
