package com.example.leobank.presentation.screens.auth

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.R
import com.example.leobank.data.auth.GoogleAuthClient
import com.example.leobank.domain.repository.AuthRepository
import com.example.leobank.domain.usecase.auth.GoogleSignInUseCase
import com.example.leobank.ui.theme.DarkTextSecondary
import com.example.leobank.util.PhoneNumberFormatter
import com.example.leobank.util.SessionManager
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
    private val authRepository: AuthRepository,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PhoneLoginUiState(phoneNumber = "+994"))
    val uiState: StateFlow<PhoneLoginUiState> = _uiState.asStateFlow()

    fun onKeyClick(key: String) {
        if (_uiState.value.isLoading) return
        _uiState.update { state ->
            val current = state.phoneNumber
            if (key == "back") {
                if (current.isNotEmpty()) {
                    state.copy(phoneNumber = current.dropLast(1), error = null)
                } else state
            } else {
                if (current.length < 13) {
                    state.copy(phoneNumber = current + key, error = null)
                } else state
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
        _uiState.update { it.copy(
            showLinkGoogleScreen = false,
            isLinkingMode = true,
            phoneNumber = "+994"
        ) }
    }

    fun onOtpKeyClick(key: String) {
        if (_uiState.value.isLoading) return
        _uiState.update { state ->
            val current = state.otpCode
            if (key == "back") {
                if (current.isNotEmpty()) state.copy(otpCode = current.dropLast(1)) else state
            } else {
                if (current.length < 4) {
                    val newCode = current + key
                    if (newCode.length == 4) {
                        viewModelScope.launch {
                            _uiState.update { it.copy(otpCode = newCode, isSmsLoading = true) }

                            val formattedPhone = _uiState.value.phoneNumber
                            val digitsOnly = formattedPhone.filter { it.isDigit() }

                            if (digitsOnly.contains("507523023")) {
                                sessionManager.saveUserSession(
                                    userId = "user_1",
                                    phoneNumber = "+994507523023",
                                    userName = "Ays",
                                    profileImageUrl = "https://i.pinimg.com/736x/8b/01/5e/8b015e135b91b5c464ef24cb5294a53e.jpg"
                                )
                            } else {
                                sessionManager.saveUserSession(
                                    userId = "user_2",
                                    phoneNumber = formattedPhone,
                                    userName = "User 2",
                                    profileImageUrl = ""
                                )
                            }

                            _uiState.update { it.copy(isSmsLoading = false, isSuccess = true) }
                        }
                        state.copy(otpCode = newCode)
                    } else {
                        state.copy(otpCode = newCode)
                    }
                } else state
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun onGoogleSignIn(googleAuthClient: GoogleAuthClient) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleLoading = true) }
            val result = googleAuthClient.signIn()
            
            result.fold(
                onSuccess = { idToken ->
                    val authResult = googleSignInUseCase(idToken)
                    authResult.fold(
                        onSuccess = { user ->
                            val isUser1 = (user?.email?.contains("aysunagazad") == true) || (user?.uid?.contains("ays") == true)
                            if (isUser1) {
                                sessionManager.saveUserSession(
                                    userId = "user_1",
                                    phoneNumber = "+994507523023",
                                    userName = user.displayName ?: "Ays",
                                    profileImageUrl = "https://i.pinimg.com/736x/8b/01/5e/8b015e135b91b5c464ef24cb5294a53e.jpg"
                                )
                            } else {
                                sessionManager.saveUserSession(
                                    userId = "user_2",
                                    phoneNumber = "+994500000000",
                                    userName = user?.displayName ?: "User 2",
                                    profileImageUrl = user?.photoUrl ?: ""
                                )
                            }
                            _uiState.update { it.copy(isGoogleLoading = false, showLinkGoogleScreen = true) }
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
