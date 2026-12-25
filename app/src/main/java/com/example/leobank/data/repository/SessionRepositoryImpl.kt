package com.example.leobank.data.repository

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.leobank.domain.model.UserSession
import com.example.leobank.domain.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "leobank_session_prefs")

@Singleton
class SessionRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SessionRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("key_is_logged_in")
        private val KEY_USER_ID = stringPreferencesKey("key_user_id")
        private val KEY_USER_PHONE = stringPreferencesKey("key_user_phone")
        private val KEY_USER_NAME = stringPreferencesKey("key_user_name")
        private val KEY_PROFILE_IMAGE_URL = stringPreferencesKey("key_profile_image_url")
        private val KEY_HASHED_PIN = stringPreferencesKey("key_hashed_pin")
        private val KEY_PIN_SALT = stringPreferencesKey("key_pin_salt")
        private val KEY_BIOMETRIC_ENABLED = booleanPreferencesKey("key_biometric_enabled")
        private val KEY_CREATED_AT = stringPreferencesKey("key_created_at")
        private val KEY_APP_LANGUAGE = stringPreferencesKey("key_app_language")
        private val KEY_APP_THEME_MODE = stringPreferencesKey("key_app_theme_mode")
        private val KEY_SHOW_IN_CONTACTS = booleanPreferencesKey("key_show_in_contacts")
        private val KEY_GOOGLE_LINKED = booleanPreferencesKey("key_google_linked")
        private val KEY_USER_EMAIL = stringPreferencesKey("key_user_email")
        private val KEY_CARD_HOLDER_NAME = stringPreferencesKey("key_card_holder_name")
    }

    private val cachedPrefs = MutableStateFlow<Preferences>(emptyPreferences())
    private val _themeModeFlow = MutableStateFlow("SYSTEM")
    override val themeModeFlow: StateFlow<String> = _themeModeFlow.asStateFlow()

    private val _profileImageFlow = MutableStateFlow("")
    override val profileImageFlow: StateFlow<String> = _profileImageFlow.asStateFlow()

    init {
        try {
            val initial = kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                context.dataStore.data.first()
            }
            cachedPrefs.value = initial
            _profileImageFlow.value = getProfileImageUri()
            _themeModeFlow.value = getAppThemeMode()
        } catch (_: Exception) {}

        scope.launch {
            context.dataStore.data.collect { prefs ->
                cachedPrefs.value = prefs
                _profileImageFlow.value = getProfileImageUri()
                _themeModeFlow.value = getAppThemeMode()
            }
        }
    }

    private fun <T> getPref(key: Preferences.Key<T>, default: T): T {
        val current = cachedPrefs.value
        if (current == emptyPreferences()) {
            try {
                val initial = kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                    context.dataStore.data.first()
                }
                cachedPrefs.value = initial
                return initial[key] ?: default
            } catch (_: Exception) {}
        }
        return current[key] ?: default
    }

    private fun putPref(block: (MutablePreferences) -> Unit) {
        cachedPrefs.update { current ->
            val mutable = current.toMutablePreferences()
            block(mutable)
            mutable.toPreferences()
        }
        scope.launch {
            context.dataStore.edit { prefs ->
                block(prefs)
            }
        }
    }

    override fun saveUserSession(
        userId: String,
        phoneNumber: String,
        userName: String,
        profileImageUrl: String,
        createdAt: String,
        cardHolderName: String
    ) {
        val regDate = createdAt.ifEmpty {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            sdf.format(Date())
        }
        putPref { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USER_PHONE] = phoneNumber
            prefs[KEY_USER_NAME] = userName
            prefs[KEY_PROFILE_IMAGE_URL] = profileImageUrl
            prefs[KEY_CREATED_AT] = regDate
            if (cardHolderName.isNotEmpty()) {
                prefs[KEY_CARD_HOLDER_NAME] = cardHolderName
            }
        }
        _profileImageFlow.value = profileImageUrl
    }

    override fun getUserSession(): UserSession {
        return UserSession(
            isLoggedIn = isLoggedIn(),
            userId = getUserId(),
            userPhone = getUserPhone(),
            userName = getUserName(),
            userEmail = getUserEmail(),
            profileImageUrl = getProfileImageUri(),
            createdAt = getPref(KEY_CREATED_AT, ""),
            isBiometricEnabled = isBiometricEnabled(),
            language = getAppLanguage(),
            themeMode = getAppThemeMode(),
            showInContacts = isShowInContacts(),
            isGoogleLinked = isGoogleLinked(),
            cardHolderName = getCardHolderName()
        )
    }

    override fun saveProfileImageUri(uri: String) {
        putPref { it[KEY_PROFILE_IMAGE_URL] = uri }
        _profileImageFlow.value = uri
    }

    override fun getProfileImageUri(): String {
        return getPref(KEY_PROFILE_IMAGE_URL, "")
    }

    override fun saveCardHolderName(name: String) {
        putPref { it[KEY_CARD_HOLDER_NAME] = name }
    }

    override fun getCardHolderName(): String {
        return getPref(KEY_CARD_HOLDER_NAME, "")
    }

    override fun savePin(pin: String) {
        val salt = getPref(KEY_PIN_SALT, "")
        val actualSalt = if (salt.isEmpty()) {
            val newSalt = java.util.UUID.randomUUID().toString()
            putPref { it[KEY_PIN_SALT] = newSalt }
            newSalt
        } else {
            salt
        }
        val hashed = hashPinPbkdf2(pin, actualSalt)
        putPref { it[KEY_HASHED_PIN] = hashed }
    }

    override fun verifyPin(pin: String): Boolean {
        val storedHash = getPref(KEY_HASHED_PIN, "")
        val salt = getPref(KEY_PIN_SALT, "")
        if (storedHash.isEmpty()) return false

        try {
            val pbkdf2Hash = hashPinPbkdf2(pin, salt)
            if (storedHash == pbkdf2Hash) {
                return true
            }
        } catch (_: Exception) {}

        try {
            val sha256Hash = hashPinSha256(pin, salt)
            if (storedHash == sha256Hash) {
                savePin(pin)
                return true
            }
        } catch (_: Exception) {}

        return false
    }

    override fun hasPin(): Boolean = getPref(KEY_HASHED_PIN, "").isNotEmpty()

    override fun setBiometricEnabled(enabled: Boolean) {
        putPref { it[KEY_BIOMETRIC_ENABLED] = enabled }
    }

    override fun isBiometricEnabled(): Boolean = getPref(KEY_BIOMETRIC_ENABLED, false)

    override fun saveAppLanguage(language: String) {
        putPref { it[KEY_APP_LANGUAGE] = language }
    }

    override fun getAppLanguage(): String = getPref(KEY_APP_LANGUAGE, "Azərbaycan dili")


    override fun saveAppThemeMode(mode: String) {
        putPref { it[KEY_APP_THEME_MODE] = mode }
        _themeModeFlow.value = mode
    }

    override fun getAppThemeMode(): String = getPref(KEY_APP_THEME_MODE, "SYSTEM")

    override fun setShowInContacts(show: Boolean) {
        putPref { it[KEY_SHOW_IN_CONTACTS] = show }
    }

    override fun isShowInContacts(): Boolean = getPref(KEY_SHOW_IN_CONTACTS, true)

    override fun setGoogleLinked(linked: Boolean) {
        putPref { it[KEY_GOOGLE_LINKED] = linked}
    }

    override fun isGoogleLinked(): Boolean = getPref(KEY_GOOGLE_LINKED, false)

    override fun saveUserEmail(email: String) {
        putPref { it[KEY_USER_EMAIL] = email }
    }

    override fun getUserEmail(): String = getPref(KEY_USER_EMAIL, "")

    override fun isLoggedIn(): Boolean = getPref(KEY_IS_LOGGED_IN, false)

    override fun getUserId(): String {
        val rawId = getPref(KEY_USER_ID, "")
        if (rawId.startsWith("+") || rawId.contains(" ")) {
            val digits = rawId.filter { it.isDigit() }
            if (digits.isNotEmpty()) {
                val normalizedId = "user_$digits"
                putPref { it[KEY_USER_ID] = normalizedId }
                return normalizedId
            }
        }
        if (rawId.isEmpty()) {
            val phone = getUserPhone()
            val digits = phone.filter { it.isDigit() }
            if (digits.isNotEmpty()) {
                val fallbackId = "user_$digits"
                putPref { it[KEY_USER_ID] = fallbackId }
                return fallbackId
            }
        }
        return rawId
    }

    override fun getUserPhone(): String = getPref(KEY_USER_PHONE, "")

    override fun getUserName(): String = getPref(KEY_USER_NAME, "")

    override fun clearSession() {
        putPref { it.clear() }
        _profileImageFlow.value = ""
    }

    private fun hashPinPbkdf2(pin: String, salt: String): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt.toByteArray(), 10000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    private fun hashPinSha256(pin: String, salt: String): String {
        val combined = pin + salt
        val bytes = MessageDigest.getInstance("SHA-256").digest(combined.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
