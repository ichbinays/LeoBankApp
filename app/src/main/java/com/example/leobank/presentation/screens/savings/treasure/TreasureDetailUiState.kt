package com.example.leobank.presentation.screens.savings

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.model.TreasureTransaction

data class TreasureDetailUiState(
    val treasure: Treasure? = null,
    val cardBalance: Double = 0.0,
    val transactions: List<TreasureTransaction> = emptyList(),
    val groupedTransactions: Map<String, List<TreasureTransaction>> = emptyMap(),
    val isLoading: Boolean = false,
    val isActionLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)
