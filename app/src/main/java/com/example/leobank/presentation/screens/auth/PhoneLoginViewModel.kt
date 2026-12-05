package com.example.leobank.presentation.screens.auth

import android.content.Context
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.R
import com.example.leobank.domain.repository.GoogleAuthProvider
import com.example.leobank.domain.usecase.auth.GetUserByEmailUseCase
import com.example.leobank.domain.usecase.auth.GetUserByPhoneUseCase
import com.example.leobank.domain.usecase.auth.GoogleSignInUseCase
import com.example.leobank.domain.usecase.auth.SaveUserToFirestoreUseCase
import com.example.leobank.domain.usecase.session.IsGoogleLinkedUseCase
import com.example.leobank.domain.usecase.session.SaveUserEmailUseCase
import com.example.leobank.domain.usecase.session.SaveUserSessionUseCase
import com.example.leobank.domain.usecase.session.SetGoogleLinkedUseCase
import com.example.leobank.ui.theme.DarkTextSecondary
import com.example.leobank.util.PhoneNumberFormatter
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
class PhoneLoginViewModel @Inject constructor(
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val getUserByPhoneUseCase: GetUserByPhoneUseCase,
    private val saveUserSessionUseCase: SaveUserSessionUseCase,
    private val isGoogleLinkedUseCase: IsGoogleLinkedUseCase,
    private val saveUserEmailUseCase: SaveUserEmailUseCase,
    private val setGoogleLinkedUseCase: SetGoogleLinkedUseCase,
    private val getUserByEmailUseCase: GetUserByEmailUseCase,
    private val saveUserToFirestoreUseCase: SaveUserToFirestoreUseCase,
    private val googleAuthProvider: GoogleAuthProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhoneLoginUiState(phoneNumber = "+994"))
    val uiState: StateFlow<PhoneLoginUiState> = _uiState.asStateFlow()

    fun onKeyClick(key: String) {
        if (_uiState.value.isLoading) return
        _uiState.update { state ->
            val current = state.phoneNumber
            when (key) {
                "back" -> if (current.isNotEmpty()) state.copy(phoneNumber = current.dropLast(1), error = null) else state
                else -> if (current.length < 13) state.copy(phoneNumber = current + key, error = null) else state
            }
        }
    }

    fun onSendCode() {
        if (_uiState.value.isLoading) return
        val currentNumber = _uiState.value.phoneNumber
        val digitOnly = currentNumber.removePrefix("+").filter { it.isDigit() }

        if (currentNumber.startsWith("+994") && digitOnly.length == 12) {
            _uiState.update { it.copy(showConfirmationSheet = true, error = null) }
        } else {
            _uiState.update { it.copy(error = R.string.phone_login_error_format) }
        }
    }

    fun onConfirmNumber() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isSmsLoading = true, showConfirmationSheet = false) }
        viewModelScope.launch {
            delay(1000.milliseconds)
            _uiState.update { it.copy(isSmsLoading = false, isCodeSent = true, otpTimer = 60) }
            startOtpTimer()
        }
    }

    private fun startOtpTimer() {
        viewModelScope.launch {
            while (_uiState.value.otpTimer > 0) {
                delay(1000.milliseconds)
                _uiState.update { it.copy(otpTimer = it.otpTimer - 1) }
            }
        }
    }

    fun onEditClick() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(showConfirmationSheet = false) }
    }

    fun onBackFromOtp() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(isCodeSent = false, otpCode = "") }
    }

    fun hideLinkGoogleScreen() {
        if (_uiState.value.isLoading) return
        _uiState.update { it.copy(showLinkGoogleScreen = false) }
    }

    fun onProceedToLinking() {
        if (_uiState.value.isLoading) return
        _uiState.update {
            it.copy(
                showLinkGoogleScreen = false,
                isLinkingMode = true,
                phoneNumber = "+994"
            )
        }
    }

    fun onOtpKeyClick(key: String) {
        if (_uiState.value.isLoading) return
        _uiState.update { state ->
            val current = state.otpCode
            if (key == "back") {
                if (current.isNotEmpty()) state.copy(otpCode = current.dropLast(1)) else state
            } else if (current.length < 4) {
                val newCode = current + key
                if (newCode.length == 4) {
                    processOtpConfirmation(newCode)
                }
                state.copy(otpCode = newCode)
            } else state
        }
    }

    private fun processOtpConfirmation(code: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(otpCode = code, isSmsLoading = true) }
            delay(500.milliseconds)

            val formattedPhone = _uiState.value.phoneNumber
            val user = getUserByPhoneUseCase(formattedPhone).getOrNull()

            val currentState = _uiState.value
            val wasGoogleLinked = isGoogleLinkedUseCase() || currentState.isLinkingMode
            val googleName = currentState.pendingGoogleName
            val googleEmail = currentState.pendingGoogleEmail
            val googlePhoto = currentState.pendingGooglePhotoUrl
            val googleUid = currentState.pendingGoogleUid

            val finalName = googleName.ifEmpty { user?.displayName.orEmpty().ifEmpty { "İstifadəçi" } }
            val finalUserId = googleUid.ifEmpty { user?.uid ?: "user_${formattedPhone.filter { it.isDigit() }}" }
            val finalPhoto = googlePhoto.ifEmpty { user?.photoUrl.orEmpty() }

            saveUserSessionUseCase(
                userId = finalUserId,
                phoneNumber = formattedPhone,
                userName = finalName,
                profileImageUrl = finalPhoto
            )

            if (googleEmail.isNotEmpty()) {
                saveUserEmailUseCase(googleEmail)
            }

            setGoogleLinkedUseCase(wasGoogleLinked)

            saveUserToFirestoreUseCase(
                uid = finalUserId,
                email = googleEmail,
                name = finalName,
                phone = formattedPhone,
                photoUrl = finalPhoto
            )

            _uiState.update { it.copy(isSmsLoading = false, isSuccess = true) }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onGoogleSignIn(context: Context) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleLoading = true) }
            val result = googleAuthProvider.signIn(context)

            result.fold(
                onSuccess = { idToken ->
                    val authResult = googleSignInUseCase(idToken)
                    authResult.fold(
                        onSuccess = { user ->
                            val firstName = extractFirstName(user?.displayName)
                            val email = user?.email.orEmpty()
                            val uid = user?.uid ?: "google_user_${System.currentTimeMillis()}"
                            val photoUrl = user?.photoUrl.orEmpty()

                            saveUserEmailUseCase(email)
                            setGoogleLinkedUseCase(true)

                            val existingUser = getUserByEmailUseCase(email).getOrNull()
                            val existingPhone = existingUser?.phone ?: ""
                            val finalUid = existingUser?.uid ?: uid
                            val finalPhone = existingPhone.ifEmpty { _uiState.value.phoneNumber }

                            saveUserToFirestoreUseCase(
                                uid = finalUid,
                                email = email,
                                name = firstName,
                                phone = finalPhone,
                                photoUrl = photoUrl
                            )

                            if (existingPhone.isNotEmpty()) {
                                saveUserSessionUseCase(
                                    userId = finalUid,
                                    phoneNumber = existingPhone,
                                    userName = firstName,
                                    profileImageUrl = photoUrl
                                )
                                _uiState.update { it.copy(isGoogleLoading = false, isSuccess = true) }
                            } else {
                                saveUserSessionUseCase(
                                    userId = finalUid,
                                    phoneNumber = _uiState.value.phoneNumber,
                                    userName = firstName,
                                    profileImageUrl = photoUrl
                                )
                                _uiState.update {
                                    it.copy(
                                        isGoogleLoading = false,
                                        showLinkGoogleScreen = true,
                                        pendingGoogleName = firstName,
                                        pendingGoogleEmail = email,
                                        pendingGooglePhotoUrl = photoUrl,
                                        pendingGoogleUid = uid
                                    )
                                }
                            }
                        },
                        onFailure = {
                            _uiState.update { it.copy(isGoogleLoading = false, error = R.string.unknown_error) }
                        }
                    )
                },
                onFailure = {
                    _uiState.update { it.copy(isGoogleLoading = false, error = R.string.unknown_error) }
                }
            )
        }
    }

    private fun extractFirstName(fullName: String?): String {
        if (fullName.isNullOrBlank()) return "İstifadəçi"
        return fullName.trim().split("\\s+".toRegex()).firstOrNull() ?: fullName
    }
}

fun getFormattedDisplay(input: String): AnnotatedString {
    val formatted = PhoneNumberFormatter.getFormattedString(input)
    val mask = PhoneNumberFormatter.getMask()

    if (input.isEmpty()) {
        return buildAnnotatedString {
            withStyle(style = SpanStyle(color = DarkTextSecondary)) {
                append(mask)
            }
        }
    }

    return buildAnnotatedString {
        append(formatted)
    }
}
