package com.example.leobank.presentation.screens.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.bank.TransferMoneyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransferUiState(
    val recipientCardNumber: String = "",
    val amountText: String = "",
    val availableBalance: Double = 0.0,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val getCardUseCase: GetCardUseCase,
    private val transferMoneyUseCase: TransferMoneyUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    init {
        loadCard()
    }

    fun loadCard() {
        viewModelScope.launch {
            getCardUseCase().onSuccess { cardInfo ->
                _uiState.update { it.copy(availableBalance = cardInfo.balance) }
            }
        }
    }

    fun onRecipientCardChanged(number: String) {
        val digitsOnly = number.filter { it.isDigit() }.take(16)
        _uiState.update { it.copy(recipientCardNumber = digitsOnly) }
    }

    fun onAmountTextChanged(amount: String) {
        _uiState.update { it.copy(amountText = amount) }
    }

    fun executeTransfer(onSuccess: () -> Unit) {
        val amount = _uiState.value.amountText.toDoubleOrNull() ?: 0.0
        val recipient = _uiState.value.recipientCardNumber

        if (recipient.length < 16) {
            _uiState.update { it.copy(errorMessage = "Kart nömrəsi 16 rəqəmli olmalıdır") }
            return
        }

        if (amount <= 0) {
            _uiState.update { it.copy(errorMessage = "Düzgün məbləğ daxil edin") }
            return
        }

        if (amount > _uiState.value.availableBalance) {
            _uiState.update { it.copy(errorMessage = "Balansınızda kifayət qədər vəsait yoxdur") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            transferMoneyUseCase(recipient, amount)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Köçürmə uğursuz oldu") }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
