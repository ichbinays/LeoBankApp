package com.example.leobank.presentation.screens.savings

import com.example.leobank.domain.model.SavingsInfo

data class SavingsUiState(
    val isLoading: Boolean = false,
    val isCreateTreasureLoading: Boolean = false,
    val savingsInfo: SavingsInfo = SavingsInfo(),
    val error: String? = null
)
