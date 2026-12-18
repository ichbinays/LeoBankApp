package com.example.leobank.presentation.screens.menu.profile

import android.content.Context
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.widget.Toast
import com.example.leobank.R
import com.example.leobank.domain.repository.GoogleAuthProvider
import com.example.leobank.domain.usecase.auth.GetUserByPhoneUseCase
import com.example.leobank.domain.usecase.auth.GoogleSignInUseCase
import com.example.leobank.domain.usecase.auth.LogoutUseCase
import com.example.leobank.domain.usecase.auth.SaveUserToFirestoreUseCase
import com.example.leobank.domain.usecase.session.CheckHasPinUseCase
import com.example.leobank.domain.usecase.session.GetUserSessionUseCase
import com.example.leobank.domain.usecase.session.SavePinUseCase
import com.example.leobank.domain.usecase.session.SaveUserEmailUseCase
import com.example.leobank.domain.usecase.session.SaveUserSessionUseCase
import com.example.leobank.domain.usecase.session.SetAppLanguageUseCase
import com.example.leobank.domain.usecase.session.SetAppThemeUseCase
import com.example.leobank.domain.usecase.session.SetBiometricEnabledUseCase
import com.example.leobank.domain.usecase.session.SetGoogleLinkedUseCase
import com.example.leobank.domain.usecase.session.SetShowInContactsUseCase
import com.example.leobank.domain.usecase.session.UpdateProfileImageUseCase
import com.example.leobank.domain.usecase.session.UpdateUserProfileUseCase
import com.example.leobank.domain.usecase.session.VerifyPinUseCase
import com.example.leobank.util.AppLockManager
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserSessionUseCase: GetUserSessionUseCase,
    private val getUserByPhoneUseCase: GetUserByPhoneUseCase,
    private val saveUserSessionUseCase: SaveUserSessionUseCase,
    private val saveUserToFirestoreUseCase: SaveUserToFirestoreUseCase,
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
    private val saveUserEmailUseCase: SaveUserEmailUseCase,
    private val setGoogleLinkedUseCase: SetGoogleLinkedUseCase,
    private val appLockManager: AppLockManager,
    private val googleAuthProvider: GoogleAuthProvider,
    private val firebaseAuth: FirebaseAuth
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
        val currentUser = firebaseAuth.currentUser
        val firebasePhoto = currentUser?.photoUrl?.toString().orEmpty()
        val firebaseEmail = currentUser?.email.orEmpty()
        val firebaseName = currentUser?.displayName.orEmpty()

        val phone = session.userPhone.ifEmpty { currentUser?.phoneNumber.orEmpty() }
        val cachedName = session.userName.ifEmpty { firebaseName }
        val photoUri = session.profileImageUrl.ifEmpty { firebasePhoto }
        val userEmail = session.userEmail.ifEmpty { firebaseEmail }
        val bioEnabled = session.isBiometricEnabled
        val lang = session.language
        val themeMode = session.themeMode
        val contactsEnabled = session.showInContacts
        val googleLinked = session.isGoogleLinked || firebaseEmail.isNotEmpty()

        _uiState.update {
            it.copy(
                userName = cachedName.ifEmpty { "İstifadəçi" },
                userPhone = phone,
                userEmail = userEmail,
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
                        val firestoreName = user.displayName.orEmpty()
                        val firestoreEmail = user.email.orEmpty()
                        val firestorePhoto = user.photoUrl.orEmpty()

                        val validUserId = session.userId.ifEmpty { user.uid }
                        val validName = cachedName.ifEmpty { firestoreName }
                        val validPhoto = photoUri.ifEmpty { firestorePhoto }
                        val validEmail = userEmail.ifEmpty { firestoreEmail }

                        saveUserSessionUseCase(
                            userId = validUserId,
                            phoneNumber = phone,
                            userName = validName,
                            profileImageUrl = validPhoto
                        )
                        if (validEmail.isNotEmpty()) {
                            saveUserEmailUseCase(validEmail)
                        }
                        _uiState.update { state ->
                            state.copy(
                                userName = validName,
                                userEmail = validEmail,
                                profileImageUri = validPhoto.ifEmpty { state.profileImageUri }
                            )
                        }
                    }
                }
            } catch (_: Exception) {}
        }
    }

    private fun syncProfileToFirestore() {
        viewModelScope.launch {
            try {
                val currentSession = getUserSessionUseCase()
                val uid = currentSession.userId.ifEmpty { firebaseAuth.currentUser?.uid ?: "" }
                if (uid.isNotEmpty()) {
                    saveUserToFirestoreUseCase(
                        uid = uid,
                        email = currentSession.userEmail,
                        name = currentSession.userName,
                        phone = currentSession.userPhone,
                        photoUrl = currentSession.profileImageUrl
                    )
                }
            } catch (_: Exception) {}
        }
    }

    fun onBiometricToggled(enabled: Boolean) {
        setBiometricEnabledUseCase(enabled)
        _uiState.update { it.copy(isBiometricEnabled = enabled) }
    }

    fun onLanguageSelected(lang: String) {
        setAppLanguageUseCase(lang)
        com.example.leobank.util.LocaleHelper.changeLanguage(lang)
        _uiState.update { it.copy(selectedLanguage = lang, showLanguageSheet = false) }
    }

    fun onThemeSelected(mode: String) {
        setAppThemeUseCase(mode)
        _uiState.update { it.copy(selectedThemeMode = mode) }
    }

    fun onShowInContactsToggled(show: Boolean) {
        setShowInContactsUseCase(show)
        _uiState.update { it.copy(showInContacts = show) }
    }

    fun onProfileImageSelected(uriString: String) {
        viewModelScope.launch {
            updateProfileImageUseCase(uriString)
            _uiState.update { it.copy(profileImageUri = uriString) }
            syncProfileToFirestore()
        }
    }

    fun syncContacts(context: Context) {
        _uiState.update { it.copy(syncedContactsCount = 42) }
    }

    fun onContactsToggled(show: Boolean) {
        setShowInContactsUseCase(show)
        _uiState.update { it.copy(showInContacts = show) }
    }

    fun setEditingField(field: String?) {
        _uiState.update { it.copy(editingField = field) }
    }

    fun showLanguageSheet(show: Boolean) {
        _uiState.update { it.copy(showLanguageSheet = show) }
    }

    fun showThemeSheet(show: Boolean) {
        _uiState.update { it.copy(showThemeSheet = show) }
    }

    fun saveUserName(name: String) {
        viewModelScope.launch {
            updateUserProfileUseCase(userName = name)
            _uiState.update { it.copy(userName = name, editingField = null) }
            syncProfileToFirestore()
        }
    }

    fun saveUserPhone(phone: String) {
        viewModelScope.launch {
            updateUserProfileUseCase(userPhone = phone)
            _uiState.update { it.copy(userPhone = phone, editingField = null) }
            syncProfileToFirestore()
        }
    }

    fun saveUserEmail(email: String) {
        viewModelScope.launch {
            saveUserEmailUseCase(email)
            _uiState.update { it.copy(userEmail = email, editingField = null) }
            syncProfileToFirestore()
        }
    }

    fun onThemeModeSelected(mode: String) {
        setAppThemeUseCase(mode)
        _uiState.update { it.copy(selectedThemeMode = mode, showThemeSheet = false) }
    }

    fun onPinKeyClick(key: String, activity: FragmentActivity?) {
        val current = _uiState.value.enteredPin
        val newPin = when (key) {
            "back" -> if (current.isNotEmpty()) current.dropLast(1) else current
            else -> if (current.length < 4) current + key else current
        }
        if (newPin.length == 4) {
            if (verifyPin(newPin)) {
                _uiState.update { it.copy(showPinPrompt = false, enteredPin = "", pinError = null) }
            } else {
                val err = activity?.getString(R.string.pin_error_incorrect_pin) ?: "Yanlış PIN"
                _uiState.update { it.copy(pinError = err, enteredPin = "") }
            }
        } else {
            _uiState.update { it.copy(enteredPin = newPin, pinError = null) }
        }
    }

    fun dismissPinPrompt() {
        _uiState.update { it.copy(showPinPrompt = false, enteredPin = "", pinError = null) }
    }

    fun verifyPin(pin: String): Boolean {
        return verifyPinUseCase(pin)
    }

    fun savePin(pin: String) {
        savePinUseCase(pin)
    }

    fun checkHasPin(): Boolean {
        return checkHasPinUseCase()
    }

    fun linkGoogleAccount(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleLoading = true) }
            val result = googleAuthProvider.signIn(context)

            result.fold(
                onSuccess = { idToken ->
                    val authResult = googleSignInUseCase(idToken)
                    authResult.fold(
                        onSuccess = { user ->
                            val email = user?.email ?: ""
                            val name = user?.displayName ?: ""
                            val googlePhoto = user?.photoUrl.orEmpty()
                            val firstName = if (name.isNotEmpty()) {
                                name.trim().split("\\s+".toRegex()).firstOrNull() ?: name
                            } else ""

                            setGoogleLinkedUseCase(true)
                            saveUserEmailUseCase(email)

                            val newUserName = if (firstName.isNotEmpty()) firstName else _uiState.value.userName
                            val newPhotoUri = googlePhoto.ifEmpty { _uiState.value.profileImageUri }

                            val currentSession = getUserSessionUseCase()
                            val validUserId = currentSession.userId.ifEmpty {
                                user?.uid ?: "user_${_uiState.value.userPhone.filter { it.isDigit() }}"
                            }

                            saveUserSessionUseCase(
                                userId = validUserId,
                                phoneNumber = _uiState.value.userPhone,
                                userName = newUserName,
                                profileImageUrl = newPhotoUri
                            )

                            _uiState.update { state ->
                                state.copy(
                                    isGoogleLinked = true,
                                    isGoogleLoading = false,
                                    userEmail = email.ifEmpty { state.userEmail },
                                    userName = newUserName,
                                    profileImageUri = newPhotoUri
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
                            setGoogleLinkedUseCase(false)
                            _uiState.update { it.copy(isGoogleLoading = false, isGoogleLinked = false) }
                            Toast.makeText(context, R.string.profile_google_link_failed, Toast.LENGTH_SHORT).show()
                        }
                    )
                },
                onFailure = {
                    setGoogleLinkedUseCase(false)
                    _uiState.update { it.copy(isGoogleLoading = false, isGoogleLinked = false) }
                    Toast.makeText(context, R.string.profile_google_not_selected, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    fun unlinkGoogleAccount(context: Context) {
        viewModelScope.launch {
            googleAuthProvider.signOut()
            setGoogleLinkedUseCase(false)
            saveUserEmailUseCase("")
            _uiState.update { it.copy(isGoogleLinked = false, userEmail = "") }
            Toast.makeText(context, R.string.profile_google_unlinked, Toast.LENGTH_SHORT).show()
        }
    }

    fun logout(onSuccess: () -> Unit) {
        logoutUseCase()
        appLockManager.resetLockState()
        onSuccess()
    }

    fun showContactsDialog(show: Boolean) {
        _uiState.update { it.copy(showContactsDialog = show) }
    }

    fun showSuccessMessage(message: String?) {
        _uiState.update { it.copy(successMessage = message) }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    fun showErrorMessage(message: String?) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
