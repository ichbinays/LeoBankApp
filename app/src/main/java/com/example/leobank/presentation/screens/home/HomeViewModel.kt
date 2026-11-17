package com.example.leobank.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.data.model.CardEntity
import com.example.leobank.data.model.TransactionEntity
import com.example.leobank.util.Resource
import com.example.leobank.util.safeApiCall
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _isCardDetailVisible = MutableStateFlow(false)
    val isCardDetailVisible: StateFlow<Boolean> = _isCardDetailVisible.asStateFlow()

    init {
        fetchFirebaseData()
    }

    fun setCardDetailVisible(visible: Boolean) {
        _isCardDetailVisible.value = visible
        _uiState.update { it.copy(isCardDetailVisible = visible) }
    }

    fun fetchFirebaseData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorResId = null) }

            val cardsResult = safeApiCall {
                val cardsSnapshot = firestore.collection("cards").get().await()
                cardsSnapshot.documents.mapNotNull { it.toObject(CardEntity::class.java) }
            }

            val txResult = safeApiCall {
                val txSnapshot = firestore.collection("transactions").get().await()
                txSnapshot.documents.mapNotNull { it.toObject(TransactionEntity::class.java) }
                    .sortedByDescending { it.timestamp?.toDate()?.time ?: 0L }
            }

            if (cardsResult is Resource.Success && txResult is Resource.Success) {
                val currentCard = cardsResult.data.firstOrNull() ?: CardEntity()
                val rawTransactions = txResult.data

                val groupedList = rawTransactions
                    .groupBy { formatGroupKey(it.timestamp) }
                    .map { (_, list) ->
                        val firstTx = list.firstOrNull()
                        val totalExpense = list.filter { !it.isIncome && !it.isDeclined }.sumOf { it.amount }
                        val totalStr = if (totalExpense > 0) String.format(Locale.US, "%.2f ₼", totalExpense) else null
                        DateGroupData(
                            date = formatTimestamp(firstTx?.timestamp),
                            latestTimestamp = firstTx?.timestamp,
                            transactions = list,
                            totalAmount = totalStr
                        )
                    }
                    .sortedByDescending { it.latestTimestamp?.toDate()?.time ?: 0L }

                val fullBalance = currentCard.balance
                val balanceStr = String.format(Locale.US, "%.2f", fullBalance)
                val parts = balanceStr.split(".")
                val intPart = parts.getOrNull(0) ?: "0"
                val fracPart = "." + (parts.getOrNull(1) ?: "00")

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        card = currentCard,
                        integerPart = intPart,
                        fractionalPart = fracPart,
                        groupedTransactions = groupedList,
                        errorResId = null
                    )
                }
            } else {
                val errorResId = (cardsResult as? Resource.Error)?.messageResId
                    ?: (txResult as? Resource.Error)?.messageResId
                    ?: com.example.leobank.R.string.error_data_load
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorResId = errorResId
                    )
                }
            }
        }
    }

    private fun formatGroupKey(timestamp: Timestamp?): String {
        if (timestamp == null) return "today"
        val date = timestamp.toDate()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(date)
    }

    private fun formatTimestamp(timestamp: Timestamp?): String {
        if (timestamp == null) return "BU GÜN"
        val date = timestamp.toDate()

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
