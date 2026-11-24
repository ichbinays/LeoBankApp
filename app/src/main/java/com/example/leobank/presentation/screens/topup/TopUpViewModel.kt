package com.example.leobank.presentation.screens.topup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.bank.TopUpBalanceUseCase
import com.example.leobank.util.BankBinHelper
import com.example.leobank.util.BankCardInfo
import com.example.leobank.util.CardValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TopUpUiState(
    val userCardNumber: String = "4098 5844 7831 1465",
    val otherCardNumber: String = "",
    val expireDate: String = "",
    val cvv: String = "",
    val amountText: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val bankInfo: BankCardInfo = BankBinHelper.getBankInfo(""),
    val processStep: Int = 0
) {
    val isExpiryValid: Boolean get() = CardValidator.isExpiryValid(expireDate)
    val isCvvValid: Boolean get() = CardValidator.isCvvValid(cvv)
    val isCardNumberValid: Boolean get() = CardValidator.isCardNumberValid(otherCardNumber) && BankBinHelper.isKnownBin(otherCardNumber)

    val isCardFormValid: Boolean
        get() = isCardNumberValid && isExpiryValid && isCvvValid

    companion object {
        const val CARD_NUMBER_LENGTH = 16
        const val EXPIRY_LENGTH = 4
        const val CVV_LENGTH = 3
        const val MAX_AMOUNT_DIGITS = 8
    }
}

@HiltViewModel
class TopUpViewModel @Inject constructor(
    private val getCardUseCase: GetCardUseCase,
    private val topUpBalanceUseCase: TopUpBalanceUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TopUpUiState())
    val uiState: StateFlow<TopUpUiState> = _uiState.asStateFlow()

    init {
        loadUserCard()
    }

    fun loadUserCard() {
        viewModelScope.launch {
            getCardUseCase().onSuccess { cardInfo ->
                val rawNumber = cardInfo.cardNumber.replace(" ", "")
                val formattedNumber = if (rawNumber.length == 16) {
                    "${rawNumber.substring(0, 4)} ${rawNumber.substring(4, 8)} ${rawNumber.substring(8, 12)} ${rawNumber.substring(12, 16)}"
                } else {
                    cardInfo.cardNumber.ifEmpty { "4098 5844 7831 1465" }
                }
                _uiState.update { it.copy(userCardNumber = formattedNumber) }
            }
        }
    }

    fun onOtherCardNumberChanged(input: String) {
        val digits = input.digitsOnly(TopUpUiState.CARD_NUMBER_LENGTH)
        _uiState.update {
            it.copy(otherCardNumber = digits, bankInfo = BankBinHelper.getBankInfo(digits))
        }
    }

    fun onExpireDateChanged(input: String) {
        val digits = input.digitsOnly(TopUpUiState.EXPIRY_LENGTH)
        _uiState.update { it.copy(expireDate = digits) }
    }

    fun onCvvChanged(input: String) {
        _uiState.update { it.copy(cvv = input.digitsOnly(TopUpUiState.CVV_LENGTH)) }
    }

    private fun String.digitsOnly(maxLength: Int): String =
        filter(Char::isDigit).take(maxLength)

    fun onAmountTextChanged(amount: String) {
        val digitsOnly = amount.filter { it.isDigit() }.take(TopUpUiState.MAX_AMOUNT_DIGITS)
        _uiState.update { it.copy(amountText = digitsOnly) }
    }

    fun start3DSecureVerification() {
        val amount = _uiState.value.amountText.toDoubleOrNull() ?: 0.0
        if (amount <= 0) {
            _uiState.update { it.copy(errorMessage = "Düzgün məbləğ daxil edin") }
            return
        }
        _uiState.update { it.copy(processStep = 1, errorMessage = null) }
    }

    fun cancel3DSecure() {
        _uiState.update { it.copy(processStep = 0) }
    }

    fun confirmTransaction(sourceDescription: String = "Başqa kartdan") {
        val amount = _uiState.value.amountText.toDoubleOrNull() ?: 0.0
        if (amount <= 0) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            topUpBalanceUseCase(amount, sourceDescription)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            processStep = 2,
                            isSuccess = true,
                            cvv = ""
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            processStep = 0,
                            errorMessage = error.message ?: "Əməliyyat uğursuz oldu"
                        )
                    }
                }
        }
    }

    fun finishFlow(onComplete: () -> Unit) {
        _uiState.update { it.copy(processStep = 0) }
        onComplete()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
