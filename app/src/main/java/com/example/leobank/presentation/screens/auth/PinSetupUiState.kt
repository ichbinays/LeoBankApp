package com.example.leobank.presentation.screens.auth

data class PinSetupUiState(
    val pinCode: String = "",
    val showBiometricConfirmation: Boolean = false,
    val showForgotPinDialog: Boolean = false,
    val errorResId: Int? = null,
    val isLoading: Boolean = false
)
