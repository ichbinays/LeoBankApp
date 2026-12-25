package com.example.leobank.domain.model

data class UserSession(
    val isLoggedIn: Boolean = false,
    val userId: String = "",
    val userPhone: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val profileImageUrl: String = "",
    val createdAt: String = "",
    val isBiometricEnabled: Boolean = false,
    val language: String = "Azərbaycan dili",
    val themeMode: String = "SYSTEM",
    val showInContacts: Boolean = true,
    val isGoogleLinked: Boolean = false,
    val cardHolderName: String = ""
)
