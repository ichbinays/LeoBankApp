package com.example.leobank.data.repository

import com.example.leobank.data.mapper.toDomain
import com.example.leobank.data.model.CardEntity
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction
import com.example.leobank.domain.repository.BankRepository
import com.example.leobank.util.SessionManager
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class BankRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val sessionManager: SessionManager
) : BankRepository {

    override suspend fun getCard(): Result<CardInfo> {
        return try {
            val currentUserId = sessionManager.getUserId()

            val snapshot = try {
                val cacheResult = firestore.collection("cards").get(Source.CACHE).await()
                if (cacheResult.isEmpty) firestore.collection("cards").get(Source.SERVER).await() else cacheResult
            } catch (e: Exception) {
                firestore.collection("cards").get().await()
            }

            val allCards = snapshot.documents.mapNotNull { it.toObject(CardEntity::class.java) }

            val cardEntity = allCards.firstOrNull { it.userId == currentUserId }
                ?: if (currentUserId == "user_1" || currentUserId == "user_ays" || currentUserId.isEmpty()) {
                    allCards.firstOrNull { it.userId == "user_1" || it.userId == "user_ays" } ?: allCards.firstOrNull()
                } else {
                    allCards.firstOrNull { it.userId == "user_2" }
                }

            val cardInfo = cardEntity?.toDomain() ?: CardInfo(
                cardId = "card_user_2",
                cardHolderName = sessionManager.getUserName().ifEmpty { "JOHN DOE" },
                cardNumber = "4098 5844 2711 2110",
                cardNumberMasked = "•••• 2110",
                cvv = "543",
                expireDate = "05/28",
                balance = 0.0,
                cashbackBalance = 0.0,
                savingsBalance = 0.0
            )
            Result.success(cardInfo)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTransactions(): Result<List<Transaction>> {
        return try {
            val currentUserId = sessionManager.getUserId()

            val snapshot = try {
                val cacheResult = firestore.collection("transactions").get(Source.CACHE).await()
                if (cacheResult.isEmpty) firestore.collection("transactions").get(Source.SERVER).await() else cacheResult
            } catch (e: Exception) {
                firestore.collection("transactions").get().await()
            }

            val allTx = snapshot.documents
                .mapNotNull { it.toObject(TransactionEntity::class.java) }
                .sortedByDescending { it.timestamp?.toDate()?.time ?: 0L }

            val userTx = allTx.filter { it.userId == currentUserId }
            val finalTx = if (userTx.isNotEmpty()) {
                userTx
            } else if (currentUserId == "user_1" || currentUserId == "user_ays" || currentUserId.isEmpty()) {
                allTx.filter { it.userId == "user_1" || it.userId == "user_ays" || it.userId.isEmpty() }
            } else {
                allTx.filter { it.userId == "user_2" }
            }

            Result.success(finalTx.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
