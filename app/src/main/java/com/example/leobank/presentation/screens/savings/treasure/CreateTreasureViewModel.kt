package com.example.leobank.presentation.screens.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.repository.TreasureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject



import com.example.leobank.domain.usecase.bank.GetCardUseCase

object TreasureColors {
    private val palette = listOf(
        "#F2C14E", "#E0606E", "#6DD3A0", "#6EA8FE", "#F59E42", "#B497E7", "#4FD1C5"
    )
    fun random(): String = palette.random()
}

@HiltViewModel
class CreateTreasureViewModel @Inject constructor(
    private val repository: TreasureRepository,
    private val getCardUseCase: GetCardUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateTreasureUiState())
    val uiState: StateFlow<CreateTreasureUiState> = _uiState.asStateFlow()

    private val _finished = Channel<Unit>(Channel.BUFFERED)
    val finished = _finished.receiveAsFlow()

    init {
        loadCardBalance()
    }

    private fun loadCardBalance() {
        viewModelScope.launch {
            getCardUseCase().onSuccess { cardInfo ->
                _uiState.update { it.copy(availableBalance = cardInfo.balance) }
            }
        }
    }

    fun onNameChanged(value: String) =
        _uiState.update { it.copy(name = value.take(MAX_NAME_LENGTH)) }

    fun onTargetChanged(value: String) =
        _uiState.update { it.copy(targetAmount = value.toAmountInput()) }

    fun onInitialChanged(value: String) =
        _uiState.update { it.copy(initialAmount = value.toAmountInput()) }

    fun onErrorDismissed() = _uiState.update { it.copy(error = null) }

    fun createTreasure(
        name: String,
        targetAmount: Double,
        balanceRounding: Double = 0.0,
        expenseRounding: Double = 0.0,
        expensePercentage: Double = 0.0,
        regularPayment: Double = 0.0,
        initialDeposit: Double = 0.0,
        onSuccess: (Treasure) -> Unit = {}
    ) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            repository.createTreasure(
                name = name,
                targetAmount = targetAmount,
                colorHex = TreasureColors.random(),
                initialAmount = initialDeposit
            ).onSuccess { treasure ->
                _uiState.update { it.copy(isLoading = false) }
                onSuccess(treasure)
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onCreateClick() {
        val state = _uiState.value
        if (!state.isFormValid || state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val initial = state.initialAmount.toDoubleOrNull() ?: 0.0

            repository.createTreasure(
                name = state.name.trim(),
                targetAmount = state.targetAmount.toDoubleOrNull() ?: 0.0,
                colorHex = TreasureColors.random(),
                initialAmount = initial
            ).onSuccess { treasure ->
                if (initial > 0.0) {
                    _uiState.update { it.copy(addedInfo = TreasureAddedInfo(treasure.name, initial)) }
                } else {
                    _finished.send(Unit)
                }
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.message) }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun String.toAmountInput(): String {
        val parts = replace(',', '.').filter { it.isDigit() || it == '.' }.split('.')
        return if (parts.size == 1) parts[0].take(9) else parts[0].take(9) + "." + parts[1].take(2)
    }

    private companion object {
        const val MAX_NAME_LENGTH = 30
    }
}
