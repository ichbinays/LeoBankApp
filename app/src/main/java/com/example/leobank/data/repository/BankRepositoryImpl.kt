package com.example.leobank.data.repository

import com.example.leobank.data.mapper.toDomain
import com.example.leobank.data.model.CardEntity
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction
import com.example.leobank.domain.repository.BankRepository
import com.example.leobank.domain.repository.SessionRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class BankRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val sessionRepository: SessionRepository
) : BankRepository {

    override suspend fun getCard(): Result<CardInfo> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            if (currentUserId.isEmpty()) {
                return Result.failure(IllegalStateException("İstifadəçi daxil olmayıb"))
            }

            val snapshot = try {
                firestore.collection("cards")
                    .whereEqualTo("userId", currentUserId)
                    .get(Source.CACHE)
                    .await()
                    .takeIf { !it.isEmpty }
                    ?: firestore.collection("cards")
                        .whereEqualTo("userId", currentUserId)
                        .get(Source.SERVER)
                        .await()
            } catch (e: Exception) {
                firestore.collection("cards")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()
            }

            val cardEntity = snapshot.documents.firstNotNullOfOrNull { it.toObject(CardEntity::class.java) }

            if (cardEntity != null) {
                Result.success(cardEntity.toDomain())
            } else {
                val defaultCard = CardInfo(
                    cardId = "card_$currentUserId",
                    cardHolderName = sessionRepository.getUserName().ifEmpty { "İSTİFADƏÇİ" },
                    cardNumber = "•••• •••• •••• 0000",
                    cardNumberMasked = "•••• 0000",
                    cvv = "•••",
                    expireDate = "12/28",
                    balance = 0.0,
                    cashbackBalance = 0.0,
                    savingsBalance = 0.0
                )
                Result.success(defaultCard)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTransactions(): Result<List<Transaction>> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            if (currentUserId.isEmpty()) {
                return Result.success(emptyList())
            }

            val snapshot = try {
                firestore.collection("transactions")
                    .whereEqualTo("userId", currentUserId)
                    .get(Source.CACHE)
                    .await()
                    .takeIf { !it.isEmpty }
                    ?: firestore.collection("transactions")
                        .whereEqualTo("userId", currentUserId)
                        .get(Source.SERVER)
                        .await()
            } catch (e: Exception) {
                firestore.collection("transactions")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()
            }

            val userTx = snapshot.documents
                .mapNotNull { it.toObject(TransactionEntity::class.java) }
                .sortedByDescending { it.timestamp?.toDate()?.time ?: 0L }

            Result.success(userTx.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
