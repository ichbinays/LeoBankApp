package com.example.leobank.domain.usecase.bank

import com.example.leobank.domain.model.Transaction
import com.example.leobank.domain.repository.BankRepository
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {
    suspend operator fun invoke(): Result<List<Transaction>> {
        return bankRepository.getTransactions()
    }
}
