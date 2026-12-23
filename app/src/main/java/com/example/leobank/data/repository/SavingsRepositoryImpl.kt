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
import java.math.BigDecimal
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
        targetAmount: BigDecimal,
        colorHex: String,
        initialAmount: BigDecimal
    ): Result<Treasure> {
        return createTreasure(
            name = name,
            targetAmount = targetAmount,
            balanceRounding = BigDecimal.ZERO,
            expenseRounding = BigDecimal.ZERO,
            expensePercentage = 0.0,
            regularPayment = BigDecimal.ZERO,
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

        if (treasure.currentAmount > BigDecimal.ZERO) {
            val list = mutableListOf<TreasureTransaction>()
            val now = System.currentTimeMillis()

            if (treasure.earnedInterest > BigDecimal.ZERO) {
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

            val depositAmount = treasure.currentAmount.subtract(treasure.earnedInterest).max(BigDecimal.ZERO)
            if (depositAmount > BigDecimal.ZERO) {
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
            val cardSavingsBalance = cardEntity?.savingsBalance?.toBigDecimal() ?: BigDecimal.ZERO

            val treasuresTotalSum = treasures.fold(BigDecimal.ZERO) { acc, t -> acc.add(t.currentAmount) }
            val totalSavings = cardSavingsBalance.add(treasuresTotalSum)

            Result.success(
                SavingsInfo(
                    totalSavings = totalSavings,
                    currency = "₼",
                    depositsCount = if (cardSavingsBalance > BigDecimal.ZERO) 1 else 0,
                    treasuresCount = treasures.size,
                    treasures = treasures
                )
            )
        } catch (e: Exception) {
            val totalSavings = localTreasures.fold(BigDecimal.ZERO) { acc, t -> acc.add(t.currentAmount) }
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
        targetAmount: BigDecimal,
        balanceRounding: BigDecimal,
        expenseRounding: BigDecimal,
        expensePercentage: Double,
        regularPayment: BigDecimal,
        initialDeposit: BigDecimal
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
                earnedInterest = BigDecimal.ZERO
            )

            val entity = TreasureEntity(
                id = id,
                userId = currentUserId,
                name = name,
                targetAmount = targetAmount.toDouble(),
                currentAmount = initialDeposit.toDouble(),
                colorHex = colorHex,
                createdAt = createdAtFormatted,
                balanceRounding = balanceRounding.toDouble(),
                expenseRounding = expenseRounding.toDouble(),
                expensePercentage = expensePercentage,
                regularPayment = regularPayment.toDouble(),
                earnedInterest = 0.0
            )

            if (currentUserId.isNotEmpty()) {
                val treasureRef = firestore.collection("treasures").document(id)

                if (initialDeposit > BigDecimal.ZERO) {
                    val cardSnapshot = firestore.collection("cards")
                        .whereEqualTo("userId", currentUserId)
                        .get()
                        .await()
                    val cardDoc = cardSnapshot.documents.firstOrNull()
                        ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))
                    val cardRef = cardDoc.reference

                    val txId = UUID.randomUUID().toString()
                    val txRef = firestore.collection("transactions").document(txId)
                    val title = context.getString(R.string.tx_title_treasure_topup_format, name)

                    firestore.runTransaction { tx ->
                        val cardSnap = tx.get(cardRef)
                        val currentCard = cardSnap.toObject(CardEntity::class.java)
                            ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))
                        val currentBalance = currentCard.balance.toBigDecimal()

                        if (currentBalance < initialDeposit) {
                            throw IllegalStateException(context.getString(R.string.error_insufficient_funds))
                        }

                        val newBalance = currentBalance.subtract(initialDeposit)

                        val txEntity = TransactionEntity(
                            id = txId,
                            amount = initialDeposit.toDouble(),
                            cardId = currentCard.cardId,
                            category = context.getString(R.string.category_treasure),
                            iconName = "ic_treasure",
                            isIncome = false,
                            isDeclined = false,
                            timestamp = Timestamp.now(),
                            title = title,
                            userId = currentUserId
                        )

                        tx.update(cardRef, "balance", newBalance.toDouble())
                        tx.set(txRef, txEntity)
                        tx.set(treasureRef, entity)
                    }.await()
                } else {
                    firestore.runTransaction { tx ->
                        tx.set(treasureRef, entity)
                    }.await()
                }
            }

            localTreasures.add(0, newTreasure)
            if (initialDeposit > BigDecimal.ZERO) {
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

            Result.success(newTreasure)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun topUpTreasure(treasureId: String, amount: BigDecimal): Result<Boolean> {
        return try {
            if (amount <= BigDecimal.ZERO) {
                return Result.failure(IllegalArgumentException("Amount must be greater than zero"))
            }

            val currentUserId = sessionRepository.getUserId()

            if (currentUserId.isNotEmpty()) {
                val cardSnapshot = firestore.collection("cards")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()
                val cardDoc = cardSnapshot.documents.firstOrNull()
                    ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))
                val cardRef = cardDoc.reference

                val treasureRef = firestore.collection("treasures").document(treasureId)
                val txId = UUID.randomUUID().toString()
                val txRef = firestore.collection("transactions").document(txId)

                firestore.runTransaction { tx ->
                    val treasureSnap = tx.get(treasureRef)
                    val cardSnap = tx.get(cardRef)

                    val currentTreasure = treasureSnap.toObject(TreasureEntity::class.java)
                        ?: throw IllegalStateException("Treasure not found")
                    val currentCard = cardSnap.toObject(CardEntity::class.java)
                        ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))

                    val currentCardBalance = currentCard.balance.toBigDecimal()
                    if (currentCardBalance < amount) {
                        throw IllegalStateException(context.getString(R.string.error_insufficient_funds))
                    }

                    val newTreasureAmount = currentTreasure.currentAmount.toBigDecimal().add(amount)
                    val newCardBalance = currentCardBalance.subtract(amount)

                    val txEntity = TransactionEntity(
                        id = txId,
                        amount = amount.toDouble(),
                        cardId = currentCard.cardId,
                        category = context.getString(R.string.category_treasure),
                        iconName = "ic_treasure",
                        isIncome = false,
                        isDeclined = false,
                        timestamp = Timestamp.now(),
                        title = context.getString(R.string.tx_title_treasure_topup_format, currentTreasure.name),
                        userId = currentUserId
                    )

                    tx.update(treasureRef, "currentAmount", newTreasureAmount.toDouble())
                    tx.update(cardRef, "balance", newCardBalance.toDouble())
                    tx.set(txRef, txEntity)
                }.await()
            }

            val index = localTreasures.indexOfFirst { it.id == treasureId }
            if (index != -1) {
                val old = localTreasures[index]
                val updated = old.copy(currentAmount = old.currentAmount.add(amount))
                localTreasures[index] = updated
            }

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

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun withdrawTreasure(treasureId: String, amount: BigDecimal): Result<Boolean> {
        return try {
            if (amount <= BigDecimal.ZERO) {
                return Result.failure(IllegalArgumentException("Amount must be greater than zero"))
            }

            val currentUserId = sessionRepository.getUserId()

            if (currentUserId.isNotEmpty()) {
                val cardSnapshot = firestore.collection("cards")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()
                val cardDoc = cardSnapshot.documents.firstOrNull()
                    ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))
                val cardRef = cardDoc.reference

                val treasureRef = firestore.collection("treasures").document(treasureId)
                val txId = UUID.randomUUID().toString()
                val txRef = firestore.collection("transactions").document(txId)

                firestore.runTransaction { tx ->
                    val treasureSnap = tx.get(treasureRef)
                    val cardSnap = tx.get(cardRef)

                    val currentTreasure = treasureSnap.toObject(TreasureEntity::class.java)
                        ?: throw IllegalStateException("Treasure not found")
                    val currentCard = cardSnap.toObject(CardEntity::class.java)
                        ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))

                    val currentTreasureAmount = currentTreasure.currentAmount.toBigDecimal()
                    if (currentTreasureAmount < amount) {
                        throw IllegalStateException("Insufficient treasure balance")
                    }

                    val newTreasureAmount = currentTreasureAmount.subtract(amount)
                    val newCardBalance = currentCard.balance.toBigDecimal().add(amount)

                    val txEntity = TransactionEntity(
                        id = txId,
                        amount = amount.toDouble(),
                        cardId = currentCard.cardId,
                        category = context.getString(R.string.category_treasure),
                        iconName = "ic_treasure",
                        isIncome = true,
                        isDeclined = false,
                        timestamp = Timestamp.now(),
                        title = context.getString(R.string.tx_title_treasure_withdraw_format, currentTreasure.name),
                        userId = currentUserId
                    )

                    tx.update(treasureRef, "currentAmount", newTreasureAmount.toDouble())
                    tx.update(cardRef, "balance", newCardBalance.toDouble())
                    tx.set(txRef, txEntity)
                }.await()
            }

            val index = localTreasures.indexOfFirst { it.id == treasureId }
            if (index != -1) {
                val old = localTreasures[index]
                val updatedAmount = old.currentAmount.subtract(amount).max(BigDecimal.ZERO)
                val updated = old.copy(currentAmount = updatedAmount)
                localTreasures[index] = updated
            }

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

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun breakTreasure(treasureId: String): Result<Boolean> {
        return try {
            val currentUserId = sessionRepository.getUserId()

            if (currentUserId.isNotEmpty()) {
                val cardSnapshot = firestore.collection("cards")
                    .whereEqualTo("userId", currentUserId)
                    .get()
                    .await()
                val cardDoc = cardSnapshot.documents.firstOrNull()
                    ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))
                val cardRef = cardDoc.reference

                val treasureRef = firestore.collection("treasures").document(treasureId)

                firestore.runTransaction { tx ->
                    val treasureSnap = tx.get(treasureRef)
                    val cardSnap = tx.get(cardRef)

                    val currentTreasure = treasureSnap.toObject(TreasureEntity::class.java)
                        ?: throw IllegalStateException("Treasure not found")
                    val currentCard = cardSnap.toObject(CardEntity::class.java)
                        ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))

                    val treasureAmount = currentTreasure.currentAmount.toBigDecimal()

                    tx.delete(treasureRef)

                    if (treasureAmount > BigDecimal.ZERO) {
                        val txId = UUID.randomUUID().toString()
                        val txRef = firestore.collection("transactions").document(txId)
                        val newCardBalance = currentCard.balance.toBigDecimal().add(treasureAmount)

                        val txEntity = TransactionEntity(
                            id = txId,
                            amount = treasureAmount.toDouble(),
                            cardId = currentCard.cardId,
                            category = context.getString(R.string.category_treasure),
                            iconName = "ic_treasure",
                            isIncome = true,
                            isDeclined = false,
                            timestamp = Timestamp.now(),
                            title = context.getString(R.string.tx_title_treasure_break_format, currentTreasure.name),
                            userId = currentUserId
                        )

                        tx.update(cardRef, "balance", newCardBalance.toDouble())
                        tx.set(txRef, txEntity)
                    }
                }.await()
            }

            val index = localTreasures.indexOfFirst { it.id == treasureId }
            if (index != -1) {
                localTreasures.removeAt(index)
            }
            localTreasureTransactions.remove(treasureId)

            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun TreasureEntity.toDomain(): Treasure {
        return Treasure(
            id = id,
            name = name,
            targetAmount = targetAmount.toBigDecimal(),
            currentAmount = currentAmount.toBigDecimal(),
            colorHex = colorHex,
            createdAt = createdAt,
            balanceRounding = balanceRounding.toBigDecimal(),
            expenseRounding = expenseRounding.toBigDecimal(),
            expensePercentage = expensePercentage,
            regularPayment = regularPayment.toBigDecimal(),
            earnedInterest = earnedInterest.toBigDecimal()
        )
    }

    private fun getCurrentDateFormatted(): String {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        return dateFormat.format(Date())
    }
}
