package com.example.leobank.domain.repository

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction

interface BankRepository {
    suspend fun getCard(): Result<CardInfo>
    suspend fun getTransactions(): Result<List<Transaction>>
}
