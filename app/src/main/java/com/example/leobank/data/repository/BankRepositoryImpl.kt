package com.example.leobank.data.repository

import android.content.Context
import com.example.leobank.data.mapper.toDomain
import com.example.leobank.data.model.CardEntity
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction
import com.example.leobank.domain.repository.BankRepository
import com.example.leobank.domain.repository.SessionRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class BankRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val sessionRepository: SessionRepository,
    @ApplicationContext private val context: Context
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
                    .get()
                    .await()
            } catch (e: Exception) {
                firestore.collection("cards")
                    .whereEqualTo("userId", currentUserId)
                    .get(Source.SERVER)
                    .await()
            }

            val cardEntity = snapshot.documents.firstNotNullOfOrNull { it.toObject(CardEntity::class.java) }

            if (cardEntity != null) {
                Result.success(cardEntity.toDomain())
            } else {
                val defaultCard = CardInfo(
                    cardId = "card_$currentUserId",
                    cardHolderName = sessionRepository.getUserName().ifEmpty { "İSTİFADƏÇİ" },
                    cardNumber = "4098 5844 7831 1465",
                    cardNumberMasked = "•••• 1465",
                    cvv = "409",
                    expireDate = "12/28",
                    balance = 0.0,
                    cashbackBalance = 0.0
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
                return Result.failure(IllegalStateException("İstifadəçi daxil olmayıb"))
            }

            val snapshot = try {
                firestore.collection("transactions")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()
            } catch (e: Exception) {
                firestore.collection("transactions")
                    .whereEqualTo("userId", currentUserId)
                    .get(Source.SERVER)
                    .await()
            }

            val txList = snapshot.documents.mapNotNull { doc ->
                doc.toObject(TransactionEntity::class.java)?.toDomain()
            }.sortedByDescending { it.timestampMillis }

            Result.success(txList)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCardFlow(): Flow<CardInfo> = callbackFlow {
        val currentUserId = sessionRepository.getUserId()
        if (currentUserId.isEmpty()) {
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("cards")
            .whereEqualTo("userId", currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val cardEntity = snapshot.documents.firstNotNullOfOrNull { it.toObject(CardEntity::class.java) }
                if (cardEntity != null) {
                    trySend(cardEntity.toDomain())
                } else {
                    val defaultCard = CardInfo(
                        cardId = "card_$currentUserId",
                        cardHolderName = sessionRepository.getUserName().ifEmpty { "İSTİFADƏÇİ" },
                        cardNumber = "4098 5844 7831 1465",
                        cardNumberMasked = "•••• 1465",
                        cvv = "409",
                        expireDate = "12/28",
                        balance = 0.0,
                        cashbackBalance = 0.0
                    )
                    trySend(defaultCard)
                }
            }

        awaitClose { listener.remove() }
    }

    override fun getTransactionsFlow(): Flow<List<Transaction>> = callbackFlow {
        val currentUserId = sessionRepository.getUserId()
        if (currentUserId.isEmpty()) {
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("transactions")
            .whereEqualTo("userId", currentUserId)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val txList = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(TransactionEntity::class.java)?.toDomain()
                }.sortedByDescending { it.timestampMillis }
                trySend(txList)
            }

        awaitClose { listener.remove() }
    }

    override suspend fun topUpBalance(amount: Double, sourceDescription: String): Result<CardInfo> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            if (currentUserId.isEmpty()) {
                return Result.failure(IllegalStateException("İstifadəçi daxil olmayıb"))
            }

            val querySnapshot = firestore.collection("cards")
                .whereEqualTo("userId", currentUserId)
                .get()
                .await()

            val docRef = if (!querySnapshot.isEmpty) {
                querySnapshot.documents.first().reference
            } else {
                firestore.collection("cards").document("card_$currentUserId")
            }

            val existingCard = if (!querySnapshot.isEmpty) {
                querySnapshot.documents.first().toObject(CardEntity::class.java)
            } else null

            if (existingCard?.isBlocked == true) {
                return Result.failure(IllegalStateException("Kartınız bloklanıb. Bloklanmış kartla əməliyyat edə bilməzsiniz."))
            }

            val currentBalance = existingCard?.balance ?: 0.0
            val newBalance = currentBalance + amount

            val updatedEntity = (existingCard ?: CardEntity(
                cardId = "card_$currentUserId",
                cardHolderName = sessionRepository.getUserName().ifEmpty { "İSTİFADƏÇİ" },
                cardNumber = "4098 5844 7831 1465",
                cvv = "409",
                expireDate = "12/28",
                userId = currentUserId
            )).copy(balance = newBalance)

            docRef.set(updatedEntity).await()

            val txId = UUID.randomUUID().toString()
            val txEntity = TransactionEntity(
                id = txId,
                amount = amount,
                cardId = updatedEntity.cardId,
                category = "Köçürmə",
                iconName = "ic_topup",
                isIncome = true,
                isDeclined = false,
                timestamp = Timestamp.now(),
                title = "Balansın artırılması ($sourceDescription)",
                userId = currentUserId
            )
            firestore.collection("transactions").document(txId).set(txEntity).await()

            Result.success(updatedEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun transferMoney(recipientCardNumber: String, amount: Double, comment: String): Result<CardInfo> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            if (currentUserId.isEmpty()) {
                return Result.failure(IllegalStateException("İstifadəçi daxil olmayıb"))
            }

            val querySnapshot = firestore.collection("cards")
                .whereEqualTo("userId", currentUserId)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                return Result.failure(IllegalStateException("Kart tapılmadı"))
            }

            val doc = querySnapshot.documents.first()
            val docRef = doc.reference
            val existingCard = doc.toObject(CardEntity::class.java)
                ?: return Result.failure(IllegalStateException("Kart xətası"))

            if (existingCard.isBlocked) {
                return Result.failure(IllegalStateException("Kartınız bloklanıb. Bloklanmış kartla əməliyyat edə bilməzsiniz."))
            }

            if (existingCard.balance < amount) {
                return Result.failure(IllegalStateException("Balansınızda kifayət qədər vəsait yoxdur"))
            }

            val newBalance = existingCard.balance - amount
            val updatedEntity = existingCard.copy(balance = newBalance)

            docRef.set(updatedEntity).await()

            val cleanDigits = recipientCardNumber.filter { it.isDigit() }
            val formattedRecipient = if (cleanDigits.length == 16 && recipientCardNumber.length <= 19) {
                "•••• " + cleanDigits.takeLast(4)
            } else {
                recipientCardNumber
            }

            val txId = UUID.randomUUID().toString()
            val txEntity = TransactionEntity(
                id = txId,
                amount = amount,
                cardId = updatedEntity.cardId,
                category = "Köçürmələr",
                iconName = "ic_transfer",
                isIncome = false,
                isDeclined = false,
                timestamp = Timestamp.now(),
                title = "Karta köçürmə ($formattedRecipient)",
                userId = currentUserId,
                comment = comment
            )
            firestore.collection("transactions").document(txId).set(txEntity).await()

            Result.success(updatedEntity.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun setCardBlocked(isBlocked: Boolean): Result<CardInfo> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            if (currentUserId.isEmpty()) {
                return Result.failure(IllegalStateException("İstifadəçi daxil olmayıb"))
            }

            val querySnapshot = firestore.collection("cards")
                .whereEqualTo("userId", currentUserId)
                .get()
                .await()

            val docRef = if (!querySnapshot.isEmpty) {
                querySnapshot.documents.first().reference
            } else {
                firestore.collection("cards").document("card_$currentUserId")
            }

            val existingEntity = if (!querySnapshot.isEmpty) {
                querySnapshot.documents.first().toObject(CardEntity::class.java)
            } else null

            val updatedEntity = (existingEntity ?: CardEntity(
                cardId = "card_$currentUserId",
                cardHolderName = sessionRepository.getUserName().ifEmpty { "İSTİFADƏÇİ" },
                cardNumber = "4098 5844 7831 1465",
                cvv = "409",
                expireDate = "12/28",
                userId = currentUserId
            )).copy(isBlocked = isBlocked)

            docRef.set(updatedEntity).await()
            Result.success(updatedEntity.toDomain())
        } catch (e: Exception) {
            getCard()
        }
    }
}
