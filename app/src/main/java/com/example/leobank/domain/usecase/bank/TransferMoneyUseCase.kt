package com.example.leobank.domain.usecase.bank

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.repository.BankRepository
import java.math.BigDecimal
import javax.inject.Inject

class TransferMoneyUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {
    suspend operator fun invoke(recipientCardNumber: String, amount: BigDecimal, comment: String = ""): Result<CardInfo> {
        return bankRepository.transferMoney(recipientCardNumber, amount, comment)
    }
}
