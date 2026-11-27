package com.example.leobank.presentation.screens.savings

data class TreasureAddedInfo(val treasureName: String, val amount: Double)

data class CreateTreasureUiState(
    val name: String = "",
    val targetAmount: String = "",
    val initialAmount: String = "",
    val availableBalance: Double = 0.0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val addedInfo: TreasureAddedInfo? = null
) {
    val isFormValid: Boolean
        get() = name.isNotBlank() && (targetAmount.toDoubleOrNull() ?: 0.0) > 0.0
}
