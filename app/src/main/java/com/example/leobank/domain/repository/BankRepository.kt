package com.example.leobank.domain.repository

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction

interface BankRepository {
    suspend fun getCard(): Result<CardInfo>
    suspend fun getTransactions(): Result<List<Transaction>>
    suspend fun topUpBalance(amount: Double, sourceDescription: String = "Başqa kartdan"): Result<CardInfo>
    suspend fun transferMoney(recipientCardNumber: String, amount: Double, comment: String = ""): Result<CardInfo>
}
