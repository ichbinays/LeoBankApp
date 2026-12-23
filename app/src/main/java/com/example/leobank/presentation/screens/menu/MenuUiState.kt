package com.example.leobank.presentation.screens.menu

import com.example.leobank.domain.model.CardInfo
import java.math.BigDecimal
import java.util.Locale

data class MenuUiState(
    val isLoading: Boolean = false,
    val card: CardInfo = CardInfo(),
    val totalSavings: BigDecimal = BigDecimal.ZERO,
    val profileImageUrl: String = "",
    val errorResId: Int? = null
) {
    val mainBalanceFormatted: String
        get() = String.format(Locale.US, "%.2f ₼", card.balance)

    val cashbackBalanceFormatted: String
        get() = String.format(Locale.US, "%.2f ₼", card.cashbackBalance)

    val savingsBalanceFormatted: String
        get() = String.format(Locale.US, "%.2f ₼", totalSavings)
}
