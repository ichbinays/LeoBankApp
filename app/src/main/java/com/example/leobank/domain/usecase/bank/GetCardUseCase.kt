package com.example.leobank.domain.usecase.bank

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.repository.BankRepository
import javax.inject.Inject

class GetCardUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {
    suspend operator fun invoke(): Result<CardInfo> {
        return bankRepository.getCard()
    }
}
