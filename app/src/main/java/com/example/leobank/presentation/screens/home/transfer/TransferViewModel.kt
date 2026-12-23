package com.example.leobank.presentation.screens.home.transfer

import android.content.Context
import android.provider.ContactsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.R
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.bank.TransferMoneyUseCase
import com.example.leobank.domain.usecase.session.GetShowInContactsUseCase
import com.example.leobank.domain.usecase.session.SetShowInContactsUseCase
import com.example.leobank.util.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import javax.inject.Inject

data class TransferUiState(
    val recipientCardNumber: String = "",
    val amountText: String = "",
    val searchQuery: String = "",
    val availableBalance: BigDecimal = BigDecimal.ZERO,
    val cardHolderName: String = "",
    val cardNumber: String = "",
    val isLoading: Boolean = false,
    val isContactsLoading: Boolean = true,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val bankInfo: BankCardInfo = BankBinHelper.getBankInfo(""),
    val showContactsDialog: Boolean = false,
    val isContactsPermissionGranted: Boolean = false,
    val contactsList: List<Pair<String, String>> = emptyList(),
    val processStep: Int = 0
)

@HiltViewModel
class TransferViewModel @Inject constructor(
    private val getCardUseCase: GetCardUseCase,
    private val transferMoneyUseCase: TransferMoneyUseCase,
    private val getShowInContactsUseCase: GetShowInContactsUseCase,
    private val setShowInContactsUseCase: SetShowInContactsUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransferUiState())
    val uiState: StateFlow<TransferUiState> = _uiState.asStateFlow()

    init {
        loadCard()
    }

    fun loadCard() {
        viewModelScope.launch {
            getCardUseCase().onSuccess { cardInfo ->
                _uiState.update { 
                    it.copy(
                        availableBalance = cardInfo.balance,
                        cardHolderName = cardInfo.cardHolderName,
                        cardNumber = cardInfo.cardNumber
                    ) 
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onRecipientCardChanged(number: String) {
        val digits = number.digitsOnly(16)
        _uiState.update {
            it.copy(
                recipientCardNumber = digits,
                bankInfo = BankBinHelper.getBankInfo(digits)
            )
        }
    }

    fun onAmountTextChanged(amount: String) {
        val cleanedAmount = amount.toAmountInput(maxIntegerDigits = 8, maxFractionDigits = 2)
        val enteredAmount = cleanedAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val available = _uiState.value.availableBalance

        val insufficientMsg = context.getString(R.string.transfer_error_insufficient_balance)
        val error = if (enteredAmount.compareTo(available) > 0 && available.compareTo(BigDecimal.ZERO) > 0) {
            insufficientMsg
        } else if (_uiState.value.errorMessage == insufficientMsg) {
            null
        } else {
            _uiState.value.errorMessage
        }

        _uiState.update { it.copy(amountText = cleanedAmount, errorMessage = error) }
    }

    fun addQuickAmount(addValue: Long) {
        val currentAmount = _uiState.value.amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val newAmount = currentAmount.add(BigDecimal(addValue)).min(BigDecimal("99999999"))
        onAmountTextChanged(newAmount.toPlainString())
    }

    fun checkAndLoadContacts(context: Context, hasOSPermission: Boolean) {
        val isProfileEnabled = getShowInContactsUseCase()
        if (hasOSPermission && isProfileEnabled) {
            _uiState.update { it.copy(showContactsDialog = false, isContactsPermissionGranted = true) }
            loadContacts(context)
        } else {
            _uiState.update {
                it.copy(
                    showContactsDialog = true,
                    isContactsPermissionGranted = false,
                    isContactsLoading = false
                )
            }
        }
    }

    fun showContactsDialog(show: Boolean) {
        _uiState.update { it.copy(showContactsDialog = show) }
    }

    fun onPermissionResult(granted: Boolean, context: Context) {
        setShowInContactsUseCase(granted)
        _uiState.update { it.copy(showContactsDialog = false, isContactsPermissionGranted = granted) }
        if (granted) {
            loadContacts(context)
        } else {
            _uiState.update { it.copy(isContactsLoading = false) }
        }
    }

    fun loadContacts(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isContactsLoading = true) }
            val list = mutableListOf<Pair<String, String>>()
            val seenKeys = mutableSetOf<String>()
            try {
                val resolver = context.contentResolver
                val cursor = resolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null,
                    null,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
                )
                cursor?.use { c ->
                    val nameIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val numIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    while (c.moveToNext()) {
                        val name = if (nameIdx != -1) c.getString(nameIdx) ?: "Kontakt" else "Kontakt"
                        val number = if (numIdx != -1) c.getString(numIdx) ?: "" else ""
                        val normalizedNumber = number.filter { it.isDigit() }
                        if (normalizedNumber.isNotEmpty()) {
                            val key = "${name.trim().lowercase()}_$normalizedNumber"
                            if (seenKeys.add(key)) {
                                list.add(name to number)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        contactsList = list,
                        isContactsPermissionGranted = true,
                        isContactsLoading = false
                    )
                }
            }
        }
    }

    fun executeContactTransfer(recipientPhone: String, comment: String = "", onSuccess: () -> Unit = {}) {
        val amount = _uiState.value.amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.topup_error_invalid_amount)) }
            return
        }

        if (amount.compareTo(_uiState.value.availableBalance) > 0) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.transfer_error_insufficient_balance)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            transferMoneyUseCase(recipientPhone, amount, comment)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, processStep = 1, isSuccess = true) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: context.getString(R.string.transfer_error_generic)) }
                }
        }
    }

    fun executeTransfer(onSuccess: () -> Unit) {
        val amount = _uiState.value.amountText.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val recipient = _uiState.value.recipientCardNumber

        if (recipient.length < 16) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.transfer_error_incomplete_card)) }
            return
        }

        if (!CardValidator.isCardNumberValid(recipient)) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.transfer_error_invalid_card)) }
            return
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.topup_error_invalid_amount)) }
            return
        }

        if (amount.compareTo(_uiState.value.availableBalance) > 0) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.transfer_error_insufficient_balance)) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            transferMoneyUseCase(recipient, amount)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, processStep = 1, isSuccess = true) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: context.getString(R.string.transfer_error_generic)) }
                }
        }
    }

    fun finishTransferFlow(onComplete: () -> Unit) {
        _uiState.update { it.copy(processStep = 0) }
        onComplete()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
