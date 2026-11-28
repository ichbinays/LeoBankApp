package com.example.leobank.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.leobank.domain.model.UserSession
import com.example.leobank.domain.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
) : SessionRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("leobank_session_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGGED_IN = "key_is_logged_in"
        private const val KEY_USER_ID = "key_user_id"
        private const val KEY_USER_PHONE = "key_user_phone"
        private const val KEY_USER_NAME = "key_user_name"
        private const val KEY_PROFILE_IMAGE_URL = "key_profile_image_url"
        private const val KEY_HASHED_PIN = "key_hashed_pin"
        private const val KEY_BIOMETRIC_ENABLED = "key_biometric_enabled"
        private const val KEY_CREATED_AT = "key_created_at"
        private const val KEY_APP_LANGUAGE = "key_app_language"
        private const val KEY_APP_THEME_MODE = "key_app_theme_mode"
        private const val KEY_SHOW_IN_CONTACTS = "key_show_in_contacts"
        private const val KEY_GOOGLE_LINKED = "key_google_linked"
        private const val KEY_USER_EMAIL = "key_user_email"
    }

    override fun saveUserSession(
        userId: String,
        phoneNumber: String,
        userName: String,
        profileImageUrl: String,
        createdAt: String
    ) {
        val regDate = createdAt.ifEmpty {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            sdf.format(Date())
        }
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_PHONE, phoneNumber)
            .putString(KEY_USER_NAME, userName)
            .putString(KEY_PROFILE_IMAGE_URL, profileImageUrl)
            .putString(KEY_CREATED_AT, regDate)
            .apply()
    }

    override fun getUserSession(): UserSession {
        return UserSession(
            isLoggedIn = isLoggedIn(),
            userId = getUserId(),
            userPhone = getUserPhone(),
            userName = getUserName(),
            userEmail = getUserEmail(),
            profileImageUrl = getProfileImageUri(),
            createdAt = prefs.getString(KEY_CREATED_AT, "") ?: "",
            isBiometricEnabled = isBiometricEnabled(),
            language = getAppLanguage(),
            themeMode = getAppThemeMode(),
            showInContacts = isShowInContacts(),
            isGoogleLinked = isGoogleLinked()
        )
    }

    override fun saveProfileImageUri(uri: String) {
        prefs.edit().putString(KEY_PROFILE_IMAGE_URL, uri).apply()
    }

    override fun getProfileImageUri(): String {
        return prefs.getString(KEY_PROFILE_IMAGE_URL, "") ?: ""
    }

    override fun savePin(pin: String) {
        val hashed = hashPin(pin)
        prefs.edit()
            .putString(KEY_HASHED_PIN, hashed)
            .apply()
    }

    override fun verifyPin(pin: String): Boolean {
        val storedHash = prefs.getString(KEY_HASHED_PIN, "") ?: ""
        return storedHash.isNotEmpty() && storedHash == hashPin(pin)
    }

    override fun hasPin(): Boolean = !prefs.getString(KEY_HASHED_PIN, "").isNullOrEmpty()

    override fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    override fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true)

    override fun saveAppLanguage(language: String) {
        prefs.edit().putString(KEY_APP_LANGUAGE, language).apply()
    }

    override fun getAppLanguage(): String = prefs.getString(KEY_APP_LANGUAGE, "Azərbaycan dili") ?: "Azərbaycan dili"

    private val _themeModeFlow = kotlinx.coroutines.flow.MutableStateFlow(getAppThemeMode())
    override val themeModeFlow: kotlinx.coroutines.flow.StateFlow<String> = _themeModeFlow.asStateFlow()

    override fun saveAppThemeMode(mode: String) {
        prefs.edit().putString(KEY_APP_THEME_MODE, mode).apply()
        _themeModeFlow.value = mode
    }

    override fun getAppThemeMode(): String = prefs.getString(KEY_APP_THEME_MODE, "SYSTEM") ?: "SYSTEM"

    override fun setShowInContacts(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_IN_CONTACTS, show).apply()
    }

    override fun isShowInContacts(): Boolean = prefs.getBoolean(KEY_SHOW_IN_CONTACTS, true)

    override fun setGoogleLinked(linked: Boolean) {
        prefs.edit().putBoolean(KEY_GOOGLE_LINKED, linked).apply()
    }

    override fun isGoogleLinked(): Boolean = prefs.getBoolean(KEY_GOOGLE_LINKED, false)

    override fun saveUserEmail(email: String) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply()
    }

    override fun getUserEmail(): String = prefs.getString(KEY_USER_EMAIL, "") ?: ""

    override fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    override fun getUserId(): String = prefs.getString(KEY_USER_ID, "") ?: ""

    override fun getUserPhone(): String = prefs.getString(KEY_USER_PHONE, "") ?: ""

    override fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""

    override fun clearSession() {
        prefs.edit().clear().apply()
    }

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
