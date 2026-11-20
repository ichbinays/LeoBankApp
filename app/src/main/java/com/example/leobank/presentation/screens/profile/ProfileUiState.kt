package com.example.leobank.presentation.screens.profile

data class ProfileUiState(
    val userName: String = "Ays",
    val userPhone: String = "+994 50 752 30 23",
    val userEmail: String = "aysunagazad@gmail.com",
    val profileImageUri: String = "",
    val isGoogleLinked: Boolean = true,
    val isBiometricEnabled: Boolean = true,
    val showInContacts: Boolean = true,
    val isLoading: Boolean = false
)
