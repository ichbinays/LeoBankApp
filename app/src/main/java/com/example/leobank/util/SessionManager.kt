package com.example.leobank.util

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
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
    }

    fun saveUserSession(
        userId: String,
        phoneNumber: String,
        userName: String,
        profileImageUrl: String = "",
        createdAt: String = ""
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

    fun saveProfileImageUri(uri: String) {
        prefs.edit().putString(KEY_PROFILE_IMAGE_URL, uri).apply()
    }

    fun getProfileImageUri(): String {
        val uri = prefs.getString(KEY_PROFILE_IMAGE_URL, "") ?: ""
        if (uri.isNotEmpty()) return uri
        return if (getUserId() == "user_1" || getUserId() == "user_ays" || getUserPhone().contains("507523023")) {
            "https://i.pinimg.com/736x/8b/01/5e/8b015e135b91b5c464ef24cb5294a53e.jpg"
        } else ""
    }

    fun savePin(pin: String) {
        val hashed = hashPin(pin)
        prefs.edit()
            .putString(KEY_HASHED_PIN, hashed)
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val storedHash = prefs.getString(KEY_HASHED_PIN, "") ?: ""
        return storedHash.isNotEmpty() && storedHash == hashPin(pin)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BIOMETRIC_ENABLED, enabled).apply()
    }

    fun isBiometricEnabled(): Boolean = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true)

    fun saveAppLanguage(language: String) {
        prefs.edit().putString(KEY_APP_LANGUAGE, language).apply()
    }

    fun getAppLanguage(): String = prefs.getString(KEY_APP_LANGUAGE, "Azərbaycan dili") ?: "Azərbaycan dili"

    fun saveAppThemeMode(mode: String) {
        prefs.edit().putString(KEY_APP_THEME_MODE, mode).apply()
    }

    fun getAppThemeMode(): String = prefs.getString(KEY_APP_THEME_MODE, "SYSTEM") ?: "SYSTEM"

    fun setShowInContacts(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_IN_CONTACTS, show).apply()
    }

    fun isShowInContacts(): Boolean = prefs.getBoolean(KEY_SHOW_IN_CONTACTS, true)

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun hasPin(): Boolean = !(prefs.getString(KEY_HASHED_PIN, "").isNullOrEmpty())

    fun getUserId(): String = prefs.getString(KEY_USER_ID, "") ?: ""

    fun getUserPhone(): String = prefs.getString(KEY_USER_PHONE, "") ?: ""

    fun getUserName(): String = prefs.getString(KEY_USER_NAME, "") ?: ""

    fun getProfileImageUrl(): String = getProfileImageUri()

    fun getRegistrationDate(): String = prefs.getString(KEY_CREATED_AT, "") ?: ""

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    private fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
