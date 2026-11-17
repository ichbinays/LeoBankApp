package com.example.leobank.presentation.screens.menu

import com.example.leobank.data.model.CardEntity
import java.util.Locale

data class MenuUiState(
    val isLoading: Boolean = false,
    val card: CardEntity = CardEntity(),
    val errorResId: Int? = null
) {
    val mainBalanceFormatted: String
        get() = String.format(Locale.US, "%.2f ₼", card.balance)

    val cashbackBalanceFormatted: String
        get() = String.format(Locale.US, "%.2f ₼", card.cashbackBalance)

    val savingsBalanceFormatted: String
        get() = String.format(Locale.US, "%.2f ₼", card.savingsBalance)
}
