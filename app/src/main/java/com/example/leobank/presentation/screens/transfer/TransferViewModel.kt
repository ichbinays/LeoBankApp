package com.example.leobank.presentation.screens.transfer

import android.content.Context
import android.provider.ContactsContract
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.bank.TransferMoneyUseCase
import com.example.leobank.domain.usecase.session.GetShowInContactsUseCase
import com.example.leobank.domain.usecase.session.SetShowInContactsUseCase
import com.example.leobank.util.BankBinHelper
import com.example.leobank.util.BankCardInfo
import com.example.leobank.util.CardValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class TransferUiState(
    val recipientCardNumber: String = "",
    val amountText: String = "",
    val searchQuery: String = "",
    val availableBalance: Double = 0.0,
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
    private val setShowInContactsUseCase: SetShowInContactsUseCase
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

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onRecipientCardChanged(number: String) {
        val digitsOnly = number.filter { it.isDigit() }.take(16)
        _uiState.update {
            it.copy(
                recipientCardNumber = digitsOnly,
                bankInfo = BankBinHelper.getBankInfo(digitsOnly)
            )
        }
    }

    fun onAmountTextChanged(amount: String) {
        val digitsOnly = amount.filter { it.isDigit() }.take(8)
        val enteredAmount = digitsOnly.toDoubleOrNull() ?: 0.0
        val available = _uiState.value.availableBalance

        val error = if (enteredAmount > available && available > 0.0) {
            "Balansınızda kifayət qədər vəsait yoxdur"
        } else if (_uiState.value.errorMessage == "Balansınızda kifayət qədər vəsait yoxdur") {
            null
        } else {
            _uiState.value.errorMessage
        }

        _uiState.update { it.copy(amountText = digitsOnly, errorMessage = error) }
    }

    fun addQuickAmount(addValue: Long) {
        val currentAmount = _uiState.value.amountText.toLongOrNull() ?: 0L
        val newAmount = (currentAmount + addValue).coerceAtMost(99999999L)
        onAmountTextChanged(newAmount.toString())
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
        val amount = _uiState.value.amountText.toDoubleOrNull() ?: 0.0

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
            transferMoneyUseCase(recipientPhone, amount, comment)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, processStep = 1, isSuccess = true) }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Köçürmə uğursuz oldu") }
                }
        }
    }

    fun executeTransfer(onSuccess: () -> Unit) {
        val amount = _uiState.value.amountText.toDoubleOrNull() ?: 0.0
        val recipient = _uiState.value.recipientCardNumber

        if (recipient.length < 16) {
            _uiState.update { it.copy(errorMessage = "Kart nömrəsi tam daxil edilməyib") }
            return
        }

        if (!CardValidator.isCardNumberValid(recipient)) {
            _uiState.update { it.copy(errorMessage = "Kart nömrəsi yanlış daxil edilib") }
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
                    _uiState.update { it.copy(isLoading = false, processStep = 1, isSuccess = true) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message ?: "Köçürmə uğursuz oldu") }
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
