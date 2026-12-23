package com.example.leobank.presentation.screens.home.topup

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.R
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.bank.TopUpBalanceUseCase
import com.example.leobank.util.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

data class TopUpUiState(
    val userCardNumber: String = "4098 5844 7831 1465",
    val cardHolderName: String = "",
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
    private val topUpBalanceUseCase: TopUpBalanceUseCase,
    @ApplicationContext private val context: Context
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
                _uiState.update { 
                    it.copy(
                        userCardNumber = formattedNumber,
                        cardHolderName = cardInfo.cardHolderName
                    ) 
                }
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

    fun onAmountTextChanged(amount: String) {
        val cleanedAmount = amount.toAmountInput(maxIntegerDigits = TopUpUiState.MAX_AMOUNT_DIGITS, maxFractionDigits = 2)
        _uiState.update { it.copy(amountText = cleanedAmount) }
    }

    fun start3DSecureVerification() {
        val amount = _uiState.value.amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.topup_error_invalid_amount)) }
            return
        }
        _uiState.update { it.copy(processStep = 1, errorMessage = null) }
    }

    fun cancel3DSecure() {
        _uiState.update { it.copy(processStep = 0) }
    }

    fun confirmTransaction(sourceDescription: String = "") {
        val amount = _uiState.value.amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
        if (amount.compareTo(BigDecimal.ZERO) <= 0) return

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
                            errorMessage = error.message ?: context.getString(R.string.topup_error_generic)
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
