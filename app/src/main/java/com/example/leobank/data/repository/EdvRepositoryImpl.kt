package com.example.leobank.data.repository

import com.example.leobank.domain.model.EdvInfo
import com.example.leobank.domain.repository.EdvRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class EdvRepositoryImpl @Inject constructor() : EdvRepository {

    override suspend fun getEdvInfo(): Result<EdvInfo> {
        return try {
            delay(500)
            Result.success(
                EdvInfo(
                    totalBalance = 0.0,
                    pendingBalance = 0.0,
                    currency = "₼"
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun startEdvProcess(): Result<Unit> {
        return try {
            delay(1000)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
