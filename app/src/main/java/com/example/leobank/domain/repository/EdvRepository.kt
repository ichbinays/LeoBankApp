package com.example.leobank.domain.repository

import com.example.leobank.domain.model.EdvInfo

interface EdvRepository {
    suspend fun getEdvInfo(): Result<EdvInfo>
    suspend fun startEdvProcess(): Result<Unit>
}
