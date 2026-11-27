package com.example.leobank.domain.usecase.bank

import com.example.leobank.domain.model.Transaction
import com.example.leobank.domain.repository.BankRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTransactionsFlowUseCase @Inject constructor(
    private val bankRepository: BankRepository
) {
    operator fun invoke(): Flow<List<Transaction>> {
        return bankRepository.getTransactionsFlow()
    }
}
