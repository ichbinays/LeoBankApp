package com.example.leobank.presentation.screens.auth

data class PhoneLoginUiState(
    val phoneNumber: String = "",
    val isGoogleLoading: Boolean = false,
    val isSmsLoading: Boolean = false,
    val error: Int? = null,
    val isCodeSent: Boolean = false,
    val showConfirmationSheet: Boolean = false,
    val showLinkGoogleScreen: Boolean = false,
    val isLinkingMode: Boolean = false,
    val otpCode: String = "",
    val otpTimer: Int = 60,
    val isSuccess: Boolean = false,
    val needsCardHolderName: Boolean = false,
    val pendingGoogleName: String = "",
    val pendingGoogleEmail: String = "",
    val pendingGooglePhotoUrl: String = "",
    val pendingGoogleUid: String = ""
) {
    val isLoading: Boolean get() = isGoogleLoading || isSmsLoading
}
