package com.example.leobank.domain.repository

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

interface BankRepository {
    suspend fun getCard(): Result<CardInfo>
    suspend fun getTransactions(): Result<List<Transaction>>
    fun getCardFlow(): Flow<CardInfo>
    fun getTransactionsFlow(): Flow<List<Transaction>>
    suspend fun topUpBalance(amount: BigDecimal, sourceDescription: String = ""): Result<CardInfo>
    suspend fun transferMoney(recipientCardNumber: String, amount: BigDecimal, comment: String = ""): Result<CardInfo>
    suspend fun setCardBlocked(isBlocked: Boolean): Result<CardInfo>
}
