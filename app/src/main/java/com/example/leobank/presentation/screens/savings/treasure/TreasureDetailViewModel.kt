package com.example.leobank.presentation.screens.savings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.R
import com.example.leobank.domain.model.TreasureTransaction
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.savings.BreakTreasureUseCase
import com.example.leobank.domain.usecase.savings.GetTreasureByIdUseCase
import com.example.leobank.domain.usecase.savings.GetTreasureTransactionsUseCase
import com.example.leobank.domain.usecase.savings.TopUpTreasureUseCase
import com.example.leobank.domain.usecase.savings.WithdrawTreasureUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TreasureDetailViewModel @Inject constructor(
    private val getTreasureByIdUseCase: GetTreasureByIdUseCase,
    private val getCardUseCase: GetCardUseCase,
    private val getTreasureTransactionsUseCase: GetTreasureTransactionsUseCase,
    private val topUpTreasureUseCase: TopUpTreasureUseCase,
    private val withdrawTreasureUseCase: WithdrawTreasureUseCase,
    private val breakTreasureUseCase: BreakTreasureUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(TreasureDetailUiState())
    val uiState: StateFlow<TreasureDetailUiState> = _uiState.asStateFlow()

    fun loadTreasure(id: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val treasureResult = getTreasureByIdUseCase(id)
            val cardResult = getCardUseCase()
            val txResult = getTreasureTransactionsUseCase(id)

            val treasure = treasureResult.getOrNull()
            val cardBalance = cardResult.getOrNull()?.balance ?: BigDecimal.ZERO
            val transactions = txResult.getOrDefault(emptyList())

            val grouped = groupTransactionsByDate(transactions)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    treasure = treasure,
                    cardBalance = cardBalance,
                    transactions = transactions,
                    groupedTransactions = grouped
                )
            }
        }
    }

    private fun groupTransactionsByDate(list: List<TreasureTransaction>): Map<String, List<TreasureTransaction>> {
        val dateFormat = SimpleDateFormat("d MMM", Locale.getDefault())
        return list.groupBy { tx ->
            val dateStr = dateFormat.format(Date(tx.timestampMillis)).uppercase()
            val sum = list.filter { dateFormat.format(Date(it.timestampMillis)).uppercase() == dateStr }.fold(BigDecimal.ZERO) { acc, t -> acc.add(t.amount) }
            "$dateStr ${String.format(Locale.US, "%.2f", sum)} ₼"
        }
    }

    fun topUp(amount: BigDecimal) {
        val currentTreasure = _uiState.value.treasure ?: return
        _uiState.update { it.copy(isActionLoading = true) }
        viewModelScope.launch {
            val result = topUpTreasureUseCase(currentTreasure.id, amount)
            result.fold(
                onSuccess = {
                    loadTreasure(currentTreasure.id)
                    val formatted = String.format(Locale.US, "%.2f", amount)
                    val msg = context.getString(R.string.treasure_topup_success, formatted)
                    _uiState.update { it.copy(isActionLoading = false, successMessage = msg) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isActionLoading = false, error = error.message) }
                }
            )
        }
    }

    fun withdraw(amount: BigDecimal) {
        val currentTreasure = _uiState.value.treasure ?: return
        _uiState.update { it.copy(isActionLoading = true) }
        viewModelScope.launch {
            val result = withdrawTreasureUseCase(currentTreasure.id, amount)
            result.fold(
                onSuccess = {
                    loadTreasure(currentTreasure.id)
                    val formatted = String.format(Locale.US, "%.2f", amount)
                    val msg = context.getString(R.string.treasure_withdraw_success, formatted)
                    _uiState.update { it.copy(isActionLoading = false, successMessage = msg) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isActionLoading = false, error = error.message) }
                }
            )
        }
    }

    fun breakTreasure(onSuccess: () -> Unit) {
        val currentTreasure = _uiState.value.treasure ?: return
        _uiState.update { it.copy(isActionLoading = true) }
        viewModelScope.launch {
            val result = breakTreasureUseCase(currentTreasure.id)
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isActionLoading = false) }
                    onSuccess()
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isActionLoading = false, error = error.message) }
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }
}
