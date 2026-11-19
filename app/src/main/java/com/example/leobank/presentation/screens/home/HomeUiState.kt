package com.example.leobank.presentation.screens.home

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.model.Transaction

data class DateGroupData(
    val date: String,
    val latestTimestamp: Long? = null,
    val transactions: List<Transaction> = emptyList(),
    val totalAmount: String? = null
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val isCardDetailVisible: Boolean = false,
    val integerPart: String = "0",
    val fractionalPart: String = ".00",
    val currency: String = "₼",
    val card: CardInfo = CardInfo(),
    val groupedTransactions: List<DateGroupData> = emptyList(),
    val errorResId: Int? = null
)
