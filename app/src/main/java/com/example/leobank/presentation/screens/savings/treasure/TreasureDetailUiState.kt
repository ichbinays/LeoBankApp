package com.example.leobank.presentation.screens.savings

import com.example.leobank.domain.model.Treasure
import com.example.leobank.domain.model.TreasureTransaction
import java.math.BigDecimal

data class TreasureDetailUiState(
    val treasure: Treasure? = null,
    val cardBalance: BigDecimal = BigDecimal.ZERO,
    val transactions: List<TreasureTransaction> = emptyList(),
    val groupedTransactions: Map<String, List<TreasureTransaction>> = emptyMap(),
    val isLoading: Boolean = false,
    val isActionLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)
