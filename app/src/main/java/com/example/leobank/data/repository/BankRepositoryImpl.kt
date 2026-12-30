package com.example.leobank.data.repository

import android.content.Context
import com.example.leobank.R
import com.example.leobank.data.mapper.toDomain
import com.example.leobank.data.model.CardEntity
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.data.util.CardGenerator
import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction
import com.example.leobank.domain.repository.BankRepository
import com.example.leobank.domain.repository.SessionRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.math.BigDecimal
import java.util.UUID
import javax.inject.Inject

class BankRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val sessionRepository: SessionRepository,
    private val firebaseAuth: FirebaseAuth,
    @ApplicationContext private val context: Context
) : BankRepository {

    private data class CardLink(val ownerId: String, val cardId: String, val userId: String)

    private var cachedLink: CardLink? = null

    private suspend fun resolveLink(): CardLink {
        val ownerId = sessionRepository.getUserId().ifEmpty { firebaseAuth.currentUser?.uid.orEmpty() }
        check(ownerId.isNotEmpty()) { context.getString(R.string.error_not_authenticated) }

        cachedLink?.takeIf { it.ownerId == ownerId }?.let { return it }

        val linkDoc = firestore.collection(COL_ACCOUNT_LINKS).document(ownerId).get().await()
        val link = CardLink(
            ownerId = ownerId,
            cardId = linkDoc.getString(FIELD_CARD_ID)?.takeIf { it.isNotEmpty() } ?: "$CARD_ID_PREFIX$ownerId",
            userId = linkDoc.getString(FIELD_USER_ID)?.takeIf { it.isNotEmpty() } ?: ownerId
        )
        cachedLink = link
        return link
    }

    private fun cardRef(link: CardLink): DocumentReference =
        firestore.collection(COL_CARDS).document(link.cardId)

    private suspend fun loadOrCreateCard(link: CardLink): CardEntity {
        val ref = cardRef(link)
        val session = sessionRepository.getUserSession()
        val holder = session.cardHolderName
            .ifEmpty { session.userName }
            .ifEmpty { firebaseAuth.currentUser?.displayName.orEmpty() }
            .ifEmpty { context.getString(R.string.default_card_holder) }

        return firestore.runTransaction { tx ->
            val snap = tx.get(ref)
            snap.toCardEntity() ?: CardEntity(
                cardId = link.cardId,
                cardHolderName = holder,
                cardNumber = CardGenerator.number(),
                cvv = CardGenerator.cvv(),
                expireDate = CardGenerator.expiry(),
                balance = 0.0,
                userId = link.userId
            ).also { tx.set(ref, it) }
        }.await()
    }

    private fun DocumentSnapshot.toCardEntity(): CardEntity? {
        if (!exists()) return null
        val entity = toObject(CardEntity::class.java) ?: CardEntity()
        fun number(field: String, fallback: Double) =
            (get(field) as? Number)?.toDouble() ?: getString(field)?.toDoubleOrNull() ?: fallback
        fun text(field: String, fallback: String) =
            getString(field)?.takeIf { it.isNotEmpty() } ?: fallback

        return entity.copy(
            cardId = text(FIELD_CARD_ID, id),
            cardHolderName = text("cardHolderName", entity.cardHolderName),
            cardNumber = text("cardNumber", entity.cardNumber),
            cvv = text("cvv", entity.cvv),
            expireDate = text("expireDate", entity.expireDate),
            balance = number("balance", entity.balance),
            cashbackBalance = number("cashbackBalance", entity.cashbackBalance),
            savingsBalance = number("savingsBalance", entity.savingsBalance),
            userId = text(FIELD_USER_ID, entity.userId)
        )
    }

    override suspend fun getCard(): Result<CardInfo> = safeCall {
        loadOrCreateCard(resolveLink()).toDomain()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getCardFlow(): Flow<CardInfo> =
        flow {
            val link = resolveLink()
            loadOrCreateCard(link)
            emit(link)
        }.flatMapLatest { link ->
            callbackFlow {
                val listener = cardRef(link).addSnapshotListener { snapshot, error ->
                    if (error != null) { close(error); return@addSnapshotListener }
                    snapshot?.toCardEntity()?.let { trySend(it.toDomain()) }
                }
                awaitClose { listener.remove() }
            }
        }

    override suspend fun setCardBlocked(isBlocked: Boolean): Result<CardInfo> = safeCall {
        val link = resolveLink()
        loadOrCreateCard(link)
        val ref = cardRef(link)
        ref.update(FIELD_IS_BLOCKED, isBlocked).await()
        checkNotNull(ref.get().await().toCardEntity()).toDomain()
    }

    private fun transactionsQuery(link: CardLink) =
        firestore.collection(COL_TRANSACTIONS).where(
            Filter.or(
                Filter.equalTo(FIELD_CARD_ID, link.cardId),
                Filter.equalTo(FIELD_USER_ID, link.userId)
            )
        )

    override suspend fun getTransactions(): Result<List<Transaction>> = safeCall {
        val link = resolveLink()
        transactionsQuery(link).get().await().documents
            .mapNotNull { it.toObject(TransactionEntity::class.java)?.toDomain() }
            .sortedByDescending { it.timestampMillis ?: 0L }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTransactionsFlow(): Flow<List<Transaction>> =
        flow { emit(resolveLink()) }.flatMapLatest { link ->
            callbackFlow {
                val listener = transactionsQuery(link).addSnapshotListener { snapshot, error ->
                    if (error != null) { close(error); return@addSnapshotListener }
                    val list = snapshot?.documents.orEmpty()
                        .mapNotNull { it.toObject(TransactionEntity::class.java)?.toDomain() }
                        .sortedByDescending { it.timestampMillis ?: 0L }
                    trySend(list)
                }
                awaitClose { listener.remove() }
            }
        }

    override suspend fun topUpBalance(amount: BigDecimal, sourceDescription: String): Result<CardInfo> = safeCall {
        check(amount > BigDecimal.ZERO) { context.getString(R.string.error_invalid_amount) }
        val link = resolveLink()
        loadOrCreateCard(link)

        val txId = UUID.randomUUID().toString()
        val transaction = TransactionEntity(
            id = txId,
            amount = amount.toDouble(),
            cardId = link.cardId,
            category = context.getString(R.string.tx_category_top_up),
            iconName = ICON_TOP_UP,
            isIncome = true,
            isDeclined = false,
            timestamp = Timestamp.now(),
            title = context.getString(R.string.tx_title_top_up, sourceDescription),
            userId = link.userId
        )

        val updated = changeBalance(link = link, delta = amount, transaction = transaction)
        updated.toDomain()
    }

    override suspend fun transferMoney(
        recipientCardNumber: String,
        amount: BigDecimal,
        comment: String
    ): Result<CardInfo> = safeCall {
        check(amount > BigDecimal.ZERO) { context.getString(R.string.error_invalid_amount) }
        val link = resolveLink()
        loadOrCreateCard(link)

        val digits = recipientCardNumber.filter { it.isDigit() }
        val recipientLabel = if (digits.length == CARD_DIGITS && recipientCardNumber.length <= CARD_INPUT_MAX_LENGTH) {
            context.getString(R.string.card_mask_format, digits.takeLast(4))
        } else {
            recipientCardNumber
        }

        val txId = UUID.randomUUID().toString()
        val transaction = TransactionEntity(
            id = txId,
            amount = amount.toDouble(),
            cardId = link.cardId,
            category = context.getString(R.string.tx_category_transfer),
            iconName = ICON_TRANSFER,
            isIncome = false,
            isDeclined = false,
            timestamp = Timestamp.now(),
            title = context.getString(R.string.tx_title_transfer, recipientLabel),
            userId = link.userId,
            comment = comment
        )

        val updated = changeBalance(link = link, delta = -amount, transaction = transaction)
        updated.toDomain()
    }

    private suspend fun changeBalance(
        link: CardLink,
        delta: BigDecimal,
        transaction: TransactionEntity
    ): CardEntity {
        val ref = cardRef(link)
        val historyRef = firestore.collection(COL_TRANSACTIONS).document(transaction.id)

        return firestore.runTransaction { tx ->
            val card = tx.get(ref).toCardEntity()
                ?: throw IllegalStateException(context.getString(R.string.error_card_not_found))
            if (card.isBlocked) {
                throw IllegalStateException(context.getString(R.string.error_card_blocked))
            }
            val currentBalance = card.balance.toBigDecimal()
            val newBalance = currentBalance + delta
            if (newBalance < BigDecimal.ZERO) {
                throw IllegalStateException(context.getString(R.string.error_insufficient_funds))
            }
            tx.update(ref, FIELD_BALANCE, newBalance.toDouble())
            tx.set(historyRef, transaction)
            card.copy(balance = newBalance.toDouble())
        }.await()
    }

    private inline fun <T> safeCall(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }

    private companion object {
        const val COL_CARDS = "cards"
        const val COL_TRANSACTIONS = "transactions"
        const val COL_ACCOUNT_LINKS = "account_links"

        const val FIELD_CARD_ID = "cardId"
        const val FIELD_USER_ID = "userId"
        const val FIELD_BALANCE = "balance"
        const val FIELD_IS_BLOCKED = "isBlocked"

        const val CARD_ID_PREFIX = "card_"
        const val ICON_TOP_UP = "ic_topup"
        const val ICON_TRANSFER = "ic_transfer"
        const val CARD_DIGITS = 16
        const val CARD_INPUT_MAX_LENGTH = 19
    }
}
