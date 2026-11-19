package com.example.leobank.presentation.screens.savings

import com.example.leobank.domain.model.SavingsInfo

data class SavingsUiState(
    val isScreenLoading: Boolean = true,
    val savingsInfo: SavingsInfo = SavingsInfo(),
    val errorResId: Int? = null
)
