package com.example.leobank.presentation.screens.invest

import androidx.annotation.StringRes
import com.example.leobank.domain.model.HomeSuggestions
import com.example.leobank.domain.model.Instrument
import com.example.leobank.presentation.util.InvestUiStateWrapper

enum class InvestTab { PORTFOLIO, STOCKS, CRYPTO, FUNDS }

sealed interface ListStatus {
    data object Loading : ListStatus
    data object Content : ListStatus
    data class Error(val message: String) : ListStatus
}

data class InvestUiState(
    val tab: InvestTab = InvestTab.PORTFOLIO,
    val searchActive: Boolean = false,
    val query: String = "",

    val balance: Double = 0.0,
    val invested: Double = 0.0,
    val earned: Double = 0.0,

    val home: InvestUiStateWrapper<HomeSuggestions> = InvestUiStateWrapper.Loading,

    val items: List<Instrument> = emptyList(),
    val listStatus: ListStatus = ListStatus.Loading,
    val isLoadingMore: Boolean = false,
    val loadMoreError: String? = null,
    @StringRes val errorMessageResId: Int? = null,
    val endReached: Boolean = false,

    val logos: Map<String, String> = emptyMap()
)
