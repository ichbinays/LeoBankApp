package com.example.leobank.domain.repository

import com.example.leobank.domain.model.SavingsInfo

interface SavingsRepository {
    suspend fun getSavingsInfo(): Result<SavingsInfo>
}
