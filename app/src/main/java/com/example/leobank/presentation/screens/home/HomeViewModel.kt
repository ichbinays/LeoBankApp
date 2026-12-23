package com.example.leobank.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction
import com.example.leobank.domain.usecase.bank.GetCardFlowUseCase
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.bank.GetTransactionsFlowUseCase
import com.example.leobank.domain.usecase.bank.GetTransactionsUseCase
import com.example.leobank.domain.usecase.bank.SetCardBlockedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCardUseCase: GetCardUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getCardFlowUseCase: GetCardFlowUseCase,
    private val getTransactionsFlowUseCase: GetTransactionsFlowUseCase,
    private val setCardBlockedUseCase: SetCardBlockedUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isCardDetailVisible = MutableStateFlow(false)
    val isCardDetailVisible: StateFlow<Boolean> = _isCardDetailVisible.asStateFlow()

    init {
        fetchHomeData()
        observeRealtimeData()
    }

    fun setCardDetailVisible(visible: Boolean) {
        _isCardDetailVisible.value = visible
        _uiState.update { it.copy(isCardDetailVisible = visible) }
    }

    fun toggleCardBlock() {
        val currentCard = _uiState.value.card
        val targetState = !currentCard.isBlocked
        viewModelScope.launch {
            setCardBlockedUseCase(targetState).onSuccess { updatedCard ->
                updateCardUi(updatedCard)
            }
        }
    }

    private fun observeRealtimeData() {
        viewModelScope.launch {
            getCardFlowUseCase().collect { currentCard ->
                updateCardUi(currentCard)
            }
        }
        viewModelScope.launch {
            getTransactionsFlowUseCase().collect { rawTransactions ->
                updateTransactionsUi(rawTransactions)
            }
        }
    }

    private fun updateCardUi(currentCard: CardInfo) {
        val fullBalance = currentCard.balance
        val balanceStr = String.format(Locale.US, "%.2f", fullBalance)
        val parts = balanceStr.split(".")
        val intPart = parts.getOrNull(0) ?: "0"
        val fracPart = "." + (parts.getOrNull(1) ?: "00")

        _uiState.update {
            it.copy(
                card = currentCard,
                integerPart = intPart,
                fractionalPart = fracPart
            )
        }
    }

    private fun updateTransactionsUi(rawTransactions: List<Transaction>) {
        val groupedList = rawTransactions
            .groupBy { formatGroupKey(it.timestampMillis) }
            .map { (_, list) ->
                val firstTx = list.firstOrNull()
                val totalExpense = list.filter { !it.isIncome && !it.isDeclined }.fold(BigDecimal.ZERO) { acc, tx -> acc.add(tx.amount) }
                val totalStr = if (totalExpense.compareTo(BigDecimal.ZERO) > 0) String.format(Locale.US, "%.2f ₼", totalExpense) else null
                DateGroupData(
                    date = formatTimestamp(firstTx?.timestampMillis),
                    latestTimestamp = firstTx?.timestampMillis,
                    transactions = list,
                    totalAmount = totalStr
                )
            }
            .sortedByDescending { it.latestTimestamp ?: 0L }

        _uiState.update {
            it.copy(
                groupedTransactions = groupedList
            )
        }
    }

    fun fetchHomeData(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.card.cardNumber.isNotEmpty()) {
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorResId = null) }

            val cardDeferred = async { getCardUseCase() }
            val txDeferred = async { getTransactionsUseCase() }

            val cardResult = cardDeferred.await()
            val txResult = txDeferred.await()

            if (cardResult.isSuccess && txResult.isSuccess) {
                val currentCard = cardResult.getOrDefault(CardInfo())
                val rawTransactions = txResult.getOrDefault(emptyList())

                updateCardUi(currentCard)
                updateTransactionsUi(rawTransactions)
                _uiState.update { it.copy(isLoading = false) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorResId = com.example.leobank.R.string.error_data_load
                    )
                }
            }
        }
    }

    private fun formatGroupKey(timestampMillis: Long?): String {
        if (timestampMillis == null) return "today"
        val date = Date(timestampMillis)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(date)
    }

    private fun formatTimestamp(timestampMillis: Long?): String {
        if (timestampMillis == null) return "BU GÜN"
        val date = Date(timestampMillis)

        val now = Calendar.getInstance()
        val txCal = Calendar.getInstance().apply { time = date }

        return if (now.get(Calendar.YEAR) == txCal.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == txCal.get(Calendar.DAY_OF_YEAR)
        ) {
            "BU GÜN"
        } else {
            val formatter = SimpleDateFormat("d MMM", Locale.getDefault())
            formatter.format(date).uppercase()
        }
    }
}
