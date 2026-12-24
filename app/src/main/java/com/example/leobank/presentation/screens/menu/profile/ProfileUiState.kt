package com.example.leobank.presentation.screens.menu.profile

data class ProfileUiState(
    val userName: String = "",
    val userPhone: String = "",
    val userEmail: String = "",
    val profileImageUri: String = "",
    val isGoogleLinked: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val isBiometricEnabled: Boolean = false,
    val showInContacts: Boolean = true,
    val isLoading: Boolean = false,
    val isImageLoading: Boolean = false,
    val showPinPrompt: Boolean = false,
    val enteredPin: String = "",
    val pinError: String? = null,
    val isBiometricLoading: Boolean = false,
    val selectedLanguage: String = "Azərbaycan dili",
    val showLanguageSheet: Boolean = false,
    val selectedThemeMode: String = "SYSTEM",
    val showThemeSheet: Boolean = false,
    val syncedContactsCount: Int = 0,
    val editingField: String? = null,
    val showContactsDialog: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
