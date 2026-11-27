package com.example.leobank.presentation.screens.menu.profile

import android.content.Context
import android.provider.ContactsContract
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.widget.Toast
import com.example.leobank.R
import com.example.leobank.data.auth.GoogleAuthClient
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.domain.usecase.auth.GetUserByPhoneUseCase
import com.example.leobank.domain.usecase.auth.GoogleSignInUseCase
import com.example.leobank.domain.usecase.auth.LogoutUseCase
import com.example.leobank.domain.usecase.session.CheckHasPinUseCase
import com.example.leobank.domain.usecase.session.GetUserSessionUseCase
import com.example.leobank.domain.usecase.session.SavePinUseCase
import com.example.leobank.domain.usecase.session.SaveUserSessionUseCase
import com.example.leobank.domain.usecase.session.SetAppLanguageUseCase
import com.example.leobank.domain.usecase.session.SetAppThemeUseCase
import com.example.leobank.domain.usecase.session.SetBiometricEnabledUseCase
import com.example.leobank.domain.usecase.session.SetShowInContactsUseCase
import com.example.leobank.domain.usecase.session.UpdateProfileImageUseCase
import com.example.leobank.domain.usecase.session.UpdateUserProfileUseCase
import com.example.leobank.domain.usecase.session.VerifyPinUseCase
import com.example.leobank.util.AppLockManager
import com.example.leobank.util.BiometricHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserSessionUseCase: GetUserSessionUseCase,
    private val getUserByPhoneUseCase: GetUserByPhoneUseCase,
    private val saveUserSessionUseCase: SaveUserSessionUseCase,
    private val updateProfileImageUseCase: UpdateProfileImageUseCase,
    private val updateUserProfileUseCase: UpdateUserProfileUseCase,
    private val verifyPinUseCase: VerifyPinUseCase,
    private val savePinUseCase: SavePinUseCase,
    private val checkHasPinUseCase: CheckHasPinUseCase,
    private val setBiometricEnabledUseCase: SetBiometricEnabledUseCase,
    private val setAppLanguageUseCase: SetAppLanguageUseCase,
    private val setAppThemeUseCase: SetAppThemeUseCase,
    private val setShowInContactsUseCase: SetShowInContactsUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val sessionRepository: SessionRepository,
    private val appLockManager: AppLockManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun markExternalFlow() {
        appLockManager.markExternalFlow()
    }

    fun loadProfile() {
        val session = getUserSessionUseCase()
        val phone = session.userPhone.ifEmpty { "+994" }
        val cachedName = session.userName
        val photoUri = session.profileImageUrl
        val bioEnabled = session.isBiometricEnabled
        val lang = session.language
        val themeMode = session.themeMode
        val contactsEnabled = session.showInContacts
        val googleLinked = session.isGoogleLinked

        _uiState.update {
            it.copy(
                userName = cachedName.ifEmpty { "İstifadəçi" },
                userPhone = phone,
                userEmail = session.userEmail,
                profileImageUri = photoUri,
                isGoogleLinked = googleLinked,
                isBiometricEnabled = bioEnabled,
                selectedLanguage = lang,
                selectedThemeMode = themeMode,
                showInContacts = contactsEnabled
            )
        }

        viewModelScope.launch {
            try {
                if (phone.isNotEmpty()) {
                    val result = getUserByPhoneUseCase(phone)
                    result.getOrNull()?.let { user ->
                        val firestoreName = user.displayName ?: ""
                        val firestoreEmail = user.email ?: ""
                        val firestorePhoto = user.photoUrl ?: ""

                        if (firestoreName.isNotEmpty()) {
                            saveUserSessionUseCase(
                                userId = session.userId.ifEmpty { user.uid },
                                phoneNumber = phone,
                                userName = firestoreName,
                                profileImageUrl = firestorePhoto.ifEmpty { photoUri }
                            )
                            val finalEmail = firestoreEmail.ifEmpty { session.userEmail }
                            if (finalEmail.isNotEmpty()) {
                                sessionRepository.saveUserEmail(finalEmail)
                            }
                            _uiState.update { state ->
                                state.copy(
                                    userName = firestoreName,
                                    userEmail = finalEmail,
                                    profileImageUri = if (state.profileImageUri.isEmpty()) firestorePhoto else state.profileImageUri
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onProfileImageSelected(uri: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImageLoading = true) }
            delay(600.milliseconds)
            updateProfileImageUseCase(uri)
            _uiState.update {
                it.copy(
                    profileImageUri = uri,
                    isImageLoading = false
                )
            }
        }
    }

    fun onBiometricToggled(enabled: Boolean) {
        if (!enabled) {
            setBiometricEnabledUseCase(false)
            _uiState.update { it.copy(isBiometricEnabled = false) }
        } else {
            _uiState.update {
                it.copy(
                    showPinPrompt = true,
                    enteredPin = "",
                    pinError = null
                )
            }
        }
    }

    fun onPinKeyClick(key: String, activity: FragmentActivity? = null) {
        if (_uiState.value.isBiometricLoading) return
        val currentPin = _uiState.value.enteredPin

        if (key == "back") {
            if (currentPin.isNotEmpty()) {
                _uiState.update { it.copy(enteredPin = currentPin.dropLast(1), pinError = null) }
            }
        } else if (currentPin.length < 4) {
            val newPin = currentPin + key
            _uiState.update { it.copy(enteredPin = newPin, pinError = null) }

            if (newPin.length == 4) {
                verifyPinAndEnableBiometrics(newPin, activity)
            }
        }
    }

    private fun verifyPinAndEnableBiometrics(enteredPin: String, activity: FragmentActivity? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBiometricLoading = true, pinError = null) }
            delay(300.milliseconds)

            val hasPin = checkHasPinUseCase()
            val isValid = verifyPinUseCase(enteredPin) || !hasPin
            if (isValid) {
                if (!hasPin) {
                    savePinUseCase(enteredPin)
                }

                if (activity != null && BiometricHelper.isBiometricAvailable(activity)) {
                    appLockManager.markExternalFlow()
                    BiometricHelper.showBiometricPrompt(
                        activity = activity,
                        title = activity.getString(R.string.biometric_prompt_title),
                        subtitle = activity.getString(R.string.biometric_prompt_subtitle),
                        negativeButtonText = activity.getString(R.string.profile_cancel),
                        onSuccess = {
                            setBiometricEnabledUseCase(true)
                            _uiState.update {
                                it.copy(
                                    isBiometricEnabled = true,
                                    showPinPrompt = false,
                                    isBiometricLoading = false,
                                    enteredPin = ""
                                )
                            }
                        },
                        onError = {
                            _uiState.update {
                                it.copy(
                                    isBiometricLoading = false,
                                    enteredPin = "",
                                    pinError = activity.getString(R.string.biometric_error)
                                )
                            }
                        }
                    )
                } else {
                    setBiometricEnabledUseCase(true)
                    _uiState.update {
                        it.copy(
                            isBiometricEnabled = true,
                            showPinPrompt = false,
                            isBiometricLoading = false,
                            enteredPin = ""
                        )
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        isBiometricLoading = false,
                        enteredPin = "",
                        pinError = activity?.getString(R.string.pin_error_incorrect) ?: "PIN-kod yanlışdır"
                    )
                }
            }
        }
    }

    fun dismissPinPrompt() {
        _uiState.update {
            it.copy(
                showPinPrompt = false,
                enteredPin = "",
                pinError = null
            )
        }
    }

    fun setEditingField(field: String?) {
        _uiState.update { it.copy(editingField = field) }
    }

    fun saveUserName(name: String) {
        updateUserProfileUseCase(userName = name)
        _uiState.update {
            it.copy(
                userName = name,
                editingField = null
            )
        }
    }

    fun saveUserPhone(phone: String) {
        updateUserProfileUseCase(userPhone = phone)
        _uiState.update {
            it.copy(
                userPhone = phone,
                editingField = null
            )
        }
    }

    fun saveUserEmail(email: String) {
        _uiState.update {
            it.copy(
                userEmail = email,
                editingField = null
            )
        }
    }

    fun showLanguageSheet(show: Boolean) {
        _uiState.update { it.copy(showLanguageSheet = show) }
    }

    fun onLanguageSelected(language: String) {
        setAppLanguageUseCase(language)
        val langTag = when (language) {
            "English" -> "en"
            "Русский" -> "ru"
            else -> "az"
        }
        val appLocales = LocaleListCompat.forLanguageTags(langTag)
        AppCompatDelegate.setApplicationLocales(appLocales)
        _uiState.update {
            it.copy(
                selectedLanguage = language,
                showLanguageSheet = false
            )
        }
    }

    fun showThemeSheet(show: Boolean) {
        _uiState.update { it.copy(showThemeSheet = show) }
    }

    fun onThemeModeSelected(mode: String) {
        setAppThemeUseCase(mode)
        val nightMode = when (mode) {
            "DARK" -> AppCompatDelegate.MODE_NIGHT_YES
            "LIGHT" -> AppCompatDelegate.MODE_NIGHT_NO
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(nightMode)
        _uiState.update {
            it.copy(
                selectedThemeMode = mode,
                showThemeSheet = false
            )
        }
    }

    fun onContactsToggled(show: Boolean, context: Context? = null) {
        if (show && context != null) {
            syncContacts(context)
        } else {
            setShowInContactsUseCase(false)
            _uiState.update { it.copy(showInContacts = false) }
        }
    }

    fun syncContacts(context: Context) {
        viewModelScope.launch {
            var count = 0
            try {
                val cursor = context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    null,
                    null,
                    null,
                    null
                )
                cursor?.use {
                    count = it.count
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            setShowInContactsUseCase(true)
            _uiState.update {
                it.copy(
                    showInContacts = true,
                    syncedContactsCount = count
                )
            }
        }
    }

    fun linkGoogleAccount(googleAuthClient: GoogleAuthClient, context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleLoading = true) }
            val result = googleAuthClient.signIn()
            result.fold(
                onSuccess = { idToken ->
                    val authResult = googleSignInUseCase(idToken)
                    authResult.fold(
                        onSuccess = { user ->
                            val email = user?.email ?: ""
                            val name = user?.displayName ?: ""
                            val firstName = if (name.isNotEmpty()) {
                                name.trim().split("\\s+".toRegex()).firstOrNull() ?: name
                            } else ""

                            sessionRepository.setGoogleLinked(true)
                            sessionRepository.saveUserEmail(email)

                            val newUserName = if (firstName.isNotEmpty()) firstName else _uiState.value.userName
                            if (firstName.isNotEmpty()) {
                                saveUserSessionUseCase(
                                    userId = _uiState.value.userPhone,
                                    phoneNumber = _uiState.value.userPhone,
                                    userName = firstName,
                                    profileImageUrl = _uiState.value.profileImageUri
                                )
                            }

                            _uiState.update { state ->
                                state.copy(
                                    isGoogleLinked = true,
                                    isGoogleLoading = false,
                                    userEmail = email.ifEmpty { state.userEmail },
                                    userName = newUserName
                                )
                            }
                            val msg = if (email.isNotEmpty()) {
                                context.getString(R.string.profile_google_linked_success, email)
                            } else {
                                context.getString(R.string.profile_google_linked_success_generic)
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        },
                        onFailure = {
                            sessionRepository.setGoogleLinked(false)
                            _uiState.update { it.copy(isGoogleLoading = false, isGoogleLinked = false) }
                            Toast.makeText(context, R.string.profile_google_link_failed, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                onFailure = {
                    sessionRepository.setGoogleLinked(false)
                    _uiState.update { it.copy(isGoogleLoading = false, isGoogleLinked = false) }
                    Toast.makeText(context, R.string.profile_google_not_selected, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    fun unlinkGoogleAccount(googleAuthClient: GoogleAuthClient, context: Context) {
        viewModelScope.launch {
            googleAuthClient.signOut()
            sessionRepository.setGoogleLinked(false)
            sessionRepository.saveUserEmail("")
            _uiState.update { it.copy(isGoogleLinked = false, userEmail = "") }
            Toast.makeText(context, R.string.profile_google_unlinked, Toast.LENGTH_SHORT).show()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        logoutUseCase()
        appLockManager.resetLockState()
        onSuccess()
    }
}
