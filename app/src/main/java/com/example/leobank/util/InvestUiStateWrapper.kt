package com.example.leobank.presentation.util

sealed interface InvestUiStateWrapper<out T> {
    data object Loading : InvestUiStateWrapper<Nothing>
    data class Success<T>(val data: T) : InvestUiStateWrapper<T>
    data class Error(val message: String) : InvestUiStateWrapper<Nothing>
}
