package com.example.leobank.data.repository

import com.example.leobank.data.model.CardEntity
import com.example.leobank.domain.model.SavingsInfo
import com.example.leobank.domain.repository.SavingsRepository
import com.example.leobank.domain.repository.SessionRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class SavingsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val sessionRepository: SessionRepository
) : SavingsRepository {

    override suspend fun getSavingsInfo(): Result<SavingsInfo> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            val snapshot = if (currentUserId.isNotEmpty()) {
                firestore.collection("cards")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()
            } else null

            val cardEntity = snapshot?.documents?.firstNotNullOfOrNull { it.toObject(CardEntity::class.java) }
            val savingsBalance = cardEntity?.savingsBalance ?: 0.0
            Result.success(
                SavingsInfo(
                    totalSavings = savingsBalance,
                    currency = "₼",
                    depositsCount = if (savingsBalance > 0) 1 else 0,
                    treasuresCount = 0
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
