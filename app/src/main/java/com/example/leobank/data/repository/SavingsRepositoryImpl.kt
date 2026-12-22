package com.example.leobank.data.repository

import android.content.Context
import com.example.leobank.R
import com.example.leobank.data.model.CardEntity
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.data.model.TreasureEntity
import com.example.leobank.domain.model.SavingsInfo
import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.model.TreasureTransaction
import com.example.leobank.domain.model.TreasureTransactionType
import com.example.leobank.domain.repository.SavingsRepository
import com.example.leobank.domain.repository.SessionRepository
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SavingsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val sessionRepository: SessionRepository,
    @ApplicationContext private val context: Context
) : SavingsRepository, com.example.leobank.domain.repository.TreasureRepository {

    override suspend fun canCreateTreasure(): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun createTreasure(
        name: String,
        targetAmount: Double,
        colorHex: String,
        initialAmount: Double
    ): Result<Treasure> {
        return createTreasure(
            name = name,
            targetAmount = targetAmount,
            balanceRounding = 0.0,
            expenseRounding = 0.0,
            expensePercentage = 0.0,
            regularPayment = 0.0,
            initialDeposit = initialAmount
        )
    }

    private val localTreasures = mutableListOf<Treasure>()
    private val localTreasureTransactions = mutableMapOf<String, MutableList<TreasureTransaction>>()
    private val colors = listOf("#FF9500", "#FF3B30", "#AF52DE", "#30B0C7", "#34C759", "#FFCC00", "#E040FB", "#00E676")

    override suspend fun getTreasureTransactions(treasureId: String): Result<List<TreasureTransaction>> {
        val txs = localTreasureTransactions[treasureId]
        if (!txs.isNullOrEmpty()) {
            return Result.success(txs)
        }

        val treasure = localTreasures.find { it.id == treasureId } ?: return Result.success(emptyList())

        if (treasure.currentAmount > 0.0) {
            val list = mutableListOf<TreasureTransaction>()
            val now = System.currentTimeMillis()

            if (treasure.earnedInterest > 0.0) {
                list.add(
                    TreasureTransaction(
                        id = UUID.randomUUID().toString(),
                        treasureId = treasureId,
                        titleResId = R.string.treasure_tx_interest,
                        amount = treasure.earnedInterest,
                        timestampMillis = now - 5 * 86400000L,
                        type = TreasureTransactionType.INTEREST
                    )
                )
            }

            val depositAmount = (treasure.currentAmount - treasure.earnedInterest).coerceAtLeast(0.0)
            if (depositAmount > 0.0) {
                list.add(
                    TreasureTransaction(
                        id = UUID.randomUUID().toString(),
                        treasureId = treasureId,
                        titleResId = R.string.treasure_tx_topup,
                        amount = depositAmount,
                        timestampMillis = now - 15 * 86400000L,
                        type = TreasureTransactionType.TOP_UP
                    )
                )
            }

            localTreasureTransactions[treasureId] = list
            return Result.success(list)
        }

        return Result.success(emptyList())
    }

    override suspend fun getSavingsInfo(): Result<SavingsInfo> {
        return try {
            val treasuresResult = getTreasures()
            val treasures = treasuresResult.getOrDefault(localTreasures)

            val currentUserId = sessionRepository.getUserId()
            val snapshot = if (currentUserId.isNotEmpty()) {
                try {
                    firestore.collection("cards")
                        .whereEqualTo("userId", currentUserId)
                        .get()
                        .await()
                } catch (e: Exception) {
                    null
                }
            } else null

            val cardEntity = snapshot?.documents?.firstNotNullOfOrNull { it.toObject(CardEntity::class.java) }
            val cardSavingsBalance = cardEntity?.savingsBalance ?: 0.0

            val treasuresTotalSum = treasures.sumOf { it.currentAmount }
            val totalSavings = cardSavingsBalance + treasuresTotalSum

            Result.success(
                SavingsInfo(
                    totalSavings = totalSavings,
                    currency = "₼",
                    depositsCount = if (cardSavingsBalance > 0) 1 else 0,
                    treasuresCount = treasures.size,
                    treasures = treasures
                )
            )
        } catch (e: Exception) {
            val totalSavings = localTreasures.sumOf { it.currentAmount }
            Result.success(
                SavingsInfo(
                    totalSavings = totalSavings,
                    currency = "₼",
                    depositsCount = 0,
                    treasuresCount = localTreasures.size,
                    treasures = localTreasures.toList()
                )
            )
        }
    }

    override suspend fun getTreasures(): Result<List<Treasure>> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            if (currentUserId.isNotEmpty()) {
                val snapshot = firestore.collection("treasures")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()

                val firestoreTreasures = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(TreasureEntity::class.java)?.toDomain()
                }

                if (firestoreTreasures.isNotEmpty()) {
                    localTreasures.clear()
                    localTreasures.addAll(firestoreTreasures)
                }
            }
            Result.success(localTreasures.toList())
        } catch (e: Exception) {
            Result.success(localTreasures.toList())
        }
    }

    override suspend fun getTreasureById(id: String): Result<Treasure?> {
        val foundLocal = localTreasures.find { it.id == id }
        if (foundLocal != null) {
            return Result.success(foundLocal)
        }
        return try {
            val doc = firestore.collection("treasures").document(id).get().await()
            val entity = doc.toObject(TreasureEntity::class.java)
            val domain = entity?.toDomain()
            if (domain != null) {
                if (localTreasures.none { it.id == domain.id }) {
                    localTreasures.add(domain)
                }
            }
            Result.success(domain)
        } catch (e: Exception) {
            Result.success(localTreasures.find { it.id == id })
        }
    }

    override suspend fun createTreasure(
        name: String,
        targetAmount: Double,
        balanceRounding: Double,
        expenseRounding: Double,
        expensePercentage: Double,
        regularPayment: Double,
        initialDeposit: Double
    ): Result<Treasure> {
        return try {
            val currentUserId = sessionRepository.getUserId()
            val id = UUID.randomUUID().toString()
            val colorHex = colors[(localTreasures.size) % colors.size]
            val createdAtFormatted = getCurrentDateFormatted()

            val newTreasure = Treasure(
                id = id,
                name = name,
                targetAmount = targetAmount,
                currentAmount = initialDeposit,
                colorHex = colorHex,
                createdAt = createdAtFormatted,
                balanceRounding = balanceRounding,
                expenseRounding = expenseRounding,
                expensePercentage = expensePercentage,
                regularPayment = regularPayment,
                earnedInterest = 0.0
            )

            localTreasures.add(0, newTreasure)

            if (initialDeposit > 0.0) {
                val list = localTreasureTransactions.getOrPut(id) { mutableListOf() }
                list.add(
                    TreasureTransaction(
                        id = UUID.randomUUID().toString(),
                        treasureId = id,
                        titleResId = R.string.treasure_tx_topup,
                        amount = initialDeposit,
                        timestampMillis = System.currentTimeMillis(),
                        type = TreasureTransactionType.TOP_UP
                    )
                )
            }

            val entity = TreasureEntity(
                id = id,
                userId = currentUserId,
                name = name,
                targetAmount = targetAmount,
                currentAmount = initialDeposit,
                colorHex = colorHex,
                createdAt = createdAtFormatted,
                balanceRounding = balanceRounding,
                expenseRounding = expenseRounding,
                expensePercentage = expensePercentage,
                regularPayment = regularPayment,
                earnedInterest = 0.0
            )

            if (currentUserId.isNotEmpty()) {
                try {
                    firestore.collection("treasures").document(id).set(entity).await()

                    if (initialDeposit > 0) {
                        recordTransactionAndDeductBalance(
                            currentUserId = currentUserId,
                            amount = initialDeposit,
                            title = context.getString(R.string.tx_title_treasure_topup_format, name),
                            isIncome = false
                        )
                    }
                } catch (_: Exception) {
                }
            }

            Result.success(newTreasure)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun topUpTreasure(treasureId: String, amount: Double): Result<Boolean> {
        return try {
            val index = localTreasures.indexOfFirst { it.id == treasureId }
            if (index != -1) {
                val old = localTreasures[index]
                val updated = old.copy(currentAmount = old.currentAmount + amount)
                localTreasures[index] = updated

                val list = localTreasureTransactions.getOrPut(treasureId) { mutableListOf() }
                list.add(0,
                    TreasureTransaction(
                        id = UUID.randomUUID().toString(),
                        treasureId = treasureId,
                        titleResId = R.string.treasure_tx_topup,
                        amount = amount,
                        timestampMillis = System.currentTimeMillis(),
                        type = TreasureTransactionType.TOP_UP
                    )
                )

                val currentUserId = sessionRepository.getUserId()
                if (currentUserId.isNotEmpty()) {
                    try {
                        firestore.collection("treasures").document(treasureId)
                            .update("currentAmount", updated.currentAmount)
                            .await()

                        recordTransactionAndDeductBalance(
                            currentUserId = currentUserId,
                            amount = amount,
                            title = context.getString(R.string.tx_title_treasure_topup_format, old.name),
                            isIncome = false
                        )
                    } catch (_: Exception) {}
                }
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun withdrawTreasure(treasureId: String, amount: Double): Result<Boolean> {
        return try {
            val index = localTreasures.indexOfFirst { it.id == treasureId }
            if (index != -1) {
                val old = localTreasures[index]
                val updatedAmount = (old.currentAmount - amount).coerceAtLeast(0.0)
                val updated = old.copy(currentAmount = updatedAmount)
                localTreasures[index] = updated

                val list = localTreasureTransactions.getOrPut(treasureId) { mutableListOf() }
                list.add(0,
                    TreasureTransaction(
                        id = UUID.randomUUID().toString(),
                        treasureId = treasureId,
                        titleResId = R.string.treasure_tx_withdrawal,
                        amount = amount,
                        timestampMillis = System.currentTimeMillis(),
                        type = TreasureTransactionType.WITHDRAWAL
                    )
                )

                val currentUserId = sessionRepository.getUserId()
                if (currentUserId.isNotEmpty()) {
                    try {
                        firestore.collection("treasures").document(treasureId)
                            .update("currentAmount", updatedAmount)
                            .await()

                        recordTransactionAndAddBalance(
                            currentUserId = currentUserId,
                            amount = amount,
                            title = context.getString(R.string.tx_title_treasure_withdraw_format, old.name)
                        )
                    } catch (_: Exception) {}
                }
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun breakTreasure(treasureId: String): Result<Boolean> {
        return try {
            val index = localTreasures.indexOfFirst { it.id == treasureId }
            if (index != -1) {
                val treasure = localTreasures.removeAt(index)
                val currentUserId = sessionRepository.getUserId()

                if (currentUserId.isNotEmpty()) {
                    try {
                        firestore.collection("treasures").document(treasureId).delete().await()

                        if (treasure.currentAmount > 0) {
                            recordTransactionAndAddBalance(
                                currentUserId = currentUserId,
                                amount = treasure.currentAmount,
                                title = context.getString(R.string.tx_title_treasure_break_format, treasure.name)
                            )
                        }
                    } catch (_: Exception) {}
                }
            }
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun recordTransactionAndDeductBalance(
        currentUserId: String,
        amount: Double,
        title: String,
        isIncome: Boolean
    ) {
        val cardSnapshot = firestore.collection("cards")
            .whereEqualTo("userId", currentUserId)
            .get()
            .await()

        val cardDoc = cardSnapshot.documents.firstOrNull() ?: return
        val cardRef = cardDoc.reference
        val cardEntity = cardDoc.toObject(CardEntity::class.java) ?: return

        val txId = UUID.randomUUID().toString()
        val txRef = firestore.collection("transactions").document(txId)
        val txEntity = TransactionEntity(
            id = txId,
            amount = amount,
            cardId = cardEntity.cardId,
            category = context.getString(R.string.category_treasure),
            iconName = "ic_treasure",
            isIncome = isIncome,
            isDeclined = false,
            timestamp = Timestamp.now(),
            title = title,
            userId = currentUserId
        )

        firestore.runTransaction { tx ->
            val snap = tx.get(cardRef)
            val currentBalance = snap.getDouble("balance") ?: cardEntity.balance
            val newBalance = (currentBalance - amount).coerceAtLeast(0.0)
            tx.update(cardRef, "balance", newBalance)
            tx.set(txRef, txEntity)
        }.await()
    }

    private suspend fun recordTransactionAndAddBalance(
        currentUserId: String,
        amount: Double,
        title: String
    ) {
        val cardSnapshot = firestore.collection("cards")
            .whereEqualTo("userId", currentUserId)
            .get()
            .await()

        val cardDoc = cardSnapshot.documents.firstOrNull() ?: return
        val cardRef = cardDoc.reference
        val cardEntity = cardDoc.toObject(CardEntity::class.java) ?: return

        val txId = UUID.randomUUID().toString()
        val txRef = firestore.collection("transactions").document(txId)
        val txEntity = TransactionEntity(
            id = txId,
            amount = amount,
            cardId = cardEntity.cardId,
            category = context.getString(R.string.category_treasure),
            iconName = "ic_treasure",
            isIncome = true,
            isDeclined = false,
            timestamp = Timestamp.now(),
            title = title,
            userId = currentUserId
        )

        firestore.runTransaction { tx ->
            val snap = tx.get(cardRef)
            val currentBalance = snap.getDouble("balance") ?: cardEntity.balance
            val newBalance = currentBalance + amount
            tx.update(cardRef, "balance", newBalance)
            tx.set(txRef, txEntity)
        }.await()
    }

    private fun TreasureEntity.toDomain(): Treasure {
        return Treasure(
            id = id,
            name = name,
            targetAmount = targetAmount,
            currentAmount = currentAmount,
            colorHex = colorHex,
            createdAt = createdAt,
            balanceRounding = balanceRounding,
            expenseRounding = expenseRounding,
            expensePercentage = expensePercentage,
            regularPayment = regularPayment,
            earnedInterest = earnedInterest
        )
    }

    private fun getCurrentDateFormatted(): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return dateFormat.format(Date())
    }
}
