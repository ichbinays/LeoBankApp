package com.example.leobank.presentation.screens.home

import com.example.leobank.data.model.CardEntity
import com.example.leobank.data.model.TransactionEntity
import com.google.firebase.Timestamp

data class DateGroupData(
    val date: String,
    val latestTimestamp: Timestamp? = null,
    val transactions: List<TransactionEntity> = emptyList(),
    val totalAmount: String? = null
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val isCardDetailVisible: Boolean = false,
    val integerPart: String = "0",
    val fractionalPart: String = ".00",
    val currency: String = "₼",
    val card: CardEntity = CardEntity(),
    val groupedTransactions: List<DateGroupData> = emptyList(),
    val errorMessage: String? = null
)
