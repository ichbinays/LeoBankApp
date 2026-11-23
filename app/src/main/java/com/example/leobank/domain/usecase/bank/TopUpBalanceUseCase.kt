package com.example.leobank.domain.usecase.bank

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.repository.BankRepository
import javax.inject.Inject

class TopUpBalanceUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {
    suspend operator fun invoke(amount: Double, sourceDescription: String = "Başqa kartdan"): Result<CardInfo> {
        return bankRepository.topUpBalance(amount, sourceDescription)
    }
}
