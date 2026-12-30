package com.example.leobank.domain.repository

import com.example.leobank.domain.model.UserSession
import kotlinx.coroutines.flow.StateFlow

interface SessionRepository {
    fun saveUserSession(
        userId: String,
        phoneNumber: String,
        userName: String,
        profileImageUrl: String = "",
        createdAt: String = "",
        cardHolderName: String = ""
    )
    fun getUserSession(): UserSession
    fun saveProfileImageUri(uri: String)
    fun getProfileImageUri(): String
    fun saveCardHolderName(name: String)
    fun getCardHolderName(): String
    fun savePin(pin: String)
    fun verifyPin(pin: String): Boolean
    fun hasPin(): Boolean
    fun setBiometricEnabled(enabled: Boolean)
    fun isBiometricEnabled(): Boolean
    fun saveAppLanguage(language: String)
    fun getAppLanguage(): String
    fun saveAppThemeMode(mode: String)
    fun getAppThemeMode(): String
    val themeModeFlow: StateFlow<String>
    val profileImageFlow: StateFlow<String>
    fun setShowInContacts(show: Boolean)
    fun isShowInContacts(): Boolean
    fun setGoogleLinked(linked: Boolean)
    fun isGoogleLinked(): Boolean
    fun saveUserEmail(email: String)
    fun getUserEmail(): String
    fun isLoggedIn(): Boolean
    fun getUserId(): String
    fun getUserPhone(): String
    fun getUserName(): String
    fun clearSession()
}
