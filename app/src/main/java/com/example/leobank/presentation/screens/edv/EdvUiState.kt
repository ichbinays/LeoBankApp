package com.example.leobank.presentation.screens.edv

data class EdvUiState(
    val isScreenLoading: Boolean = true,
    val isButtonLoading: Boolean = false,
    val errorResId: Int? = null
)
