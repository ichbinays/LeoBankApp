package com.example.leobank.domain.usecase.bank

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.repository.BankRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCardFlowUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {
    operator fun invoke(): Flow<CardInfo> {
        return bankRepository.getCardFlow()
    }
}
