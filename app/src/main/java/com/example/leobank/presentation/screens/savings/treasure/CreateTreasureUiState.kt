package com.example.leobank.presentation.screens.savings

import java.math.BigDecimal

data class TreasureAddedInfo(val treasureName: String, val amount: BigDecimal)

data class CreateTreasureUiState(
    val name: String = "",
    val targetAmount: String = "",
    val initialAmount: String = "",
    val availableBalance: BigDecimal = BigDecimal.ZERO,
    val isLoading: Boolean = false,
    val error: String? = null,
    val addedInfo: TreasureAddedInfo? = null
) {
    val isFormValid: Boolean
        get() = name.isNotBlank() && (targetAmount.toBigDecimalOrNull() ?: BigDecimal.ZERO).compareTo(BigDecimal.ZERO) > 0
}
