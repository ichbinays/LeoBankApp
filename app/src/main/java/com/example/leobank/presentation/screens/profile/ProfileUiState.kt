package com.example.leobank.presentation.screens.profile

data class ProfileUiState(
    val userName: String = "Ays",
    val userPhone: String = "+994 50 752 30 23",
    val userEmail: String = "aysunagazad@gmail.com",
    val profileImageUri: String = "",
    val isGoogleLinked: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val isBiometricEnabled: Boolean = true,
    val showInContacts: Boolean = true,
    val isLoading: Boolean = false,
    val isImageLoading: Boolean = false,
    val showPinPrompt: Boolean = false,
    val enteredPin: String = "",
    val pinError: String? = null,
    val isBiometricLoading: Boolean = false,
    val selectedLanguage: String = "Azərbaycan dili",
    val showLanguageSheet: Boolean = false,
    val selectedThemeMode: String = "SYSTEM", // "SYSTEM", "DARK", "LIGHT"
    val showThemeSheet: Boolean = false,
    val syncedContactsCount: Int = 0,
    val editingField: String? = null // "NAME", "PHONE", "EMAIL", or null
)
