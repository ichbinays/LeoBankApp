package com.example.leobank.presentation.screens.auth

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.usecase.auth.LogoutUseCase
import com.example.leobank.domain.usecase.session.CheckHasPinUseCase
import com.example.leobank.domain.usecase.session.GetBiometricEnabledUseCase
import com.example.leobank.domain.usecase.session.GetUserSessionUseCase
import com.example.leobank.domain.usecase.session.SavePinUseCase
import com.example.leobank.domain.usecase.session.SetBiometricEnabledUseCase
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
class PinSetupViewModel @Inject constructor(
    private val checkHasPinUseCase: CheckHasPinUseCase,
    private val getBiometricEnabledUseCase: GetBiometricEnabledUseCase,
    private val setBiometricEnabledUseCase: SetBiometricEnabledUseCase,
    private val getUserSessionUseCase: GetUserSessionUseCase,
    private val verifyPinUseCase: VerifyPinUseCase,
    private val savePinUseCase: SavePinUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val appLockManager: AppLockManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PinSetupUiState())
    val uiState: StateFlow<PinSetupUiState> = _uiState.asStateFlow()

    val isUnlockMode: Boolean = checkHasPinUseCase()
    val isBiometricEnabled: Boolean = getBiometricEnabledUseCase()
    val userProfileImage: String = getUserSessionUseCase().profileImageUrl

    fun triggerBiometricUnlock(activity: FragmentActivity, onNavigateHome: () -> Unit) {
        if (isUnlockMode && BiometricHelper.isBiometricAvailable(activity)) {
            BiometricHelper.showBiometricPrompt(
                activity = activity,
                title = activity.getString(com.example.leobank.R.string.biometric_title),
                subtitle = activity.getString(com.example.leobank.R.string.biometric_desc),
                negativeButtonText = activity.getString(com.example.leobank.R.string.biometric_skip),
                onSuccess = {
                    _uiState.update { it.copy(isLoading = true) }
                    viewModelScope.launch {
                        delay(50.milliseconds)
                        onNavigateHome()
                    }
                },
                onError = {}
            )
        }
    }

    fun onKeyClick(key: String, activity: FragmentActivity? = null, onNavigateHome: () -> Unit = {}) {
        if (_uiState.value.isLoading) return
        val current = _uiState.value.pinCode
        if (key == "back") {
            if (current.isNotEmpty()) {
                _uiState.update { it.copy(pinCode = current.dropLast(1), errorResId = null) }
            }
        } else if (current.length < 4) {
            val newCode = current + key
            _uiState.update { it.copy(pinCode = newCode, errorResId = null) }

            if (newCode.length == 4) {
                if (isUnlockMode) {
                    handlePinUnlock(newCode, onNavigateHome)
                } else {
                    handlePinEntered(activity, onNavigateHome)
                }
            }
        }
    }

    private var failedAttempts = 0

    private fun handlePinUnlock(enteredPin: String, onNavigateHome: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorResId = null) }
            delay(300.milliseconds)

            if (verifyPinUseCase(enteredPin)) {
                failedAttempts = 0
                onNavigateHome()
            } else {
                failedAttempts++
                if (failedAttempts >= 5) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pinCode = "",
                            errorResId = com.example.leobank.R.string.pin_max_attempts_error
                        )
                    }
                    logoutUseCase()
                    appLockManager.resetLockState()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pinCode = "",
                            errorResId = com.example.leobank.R.string.pin_error_incorrect
                        )
                    }
                }
            }
        }
    }

    private fun handlePinEntered(activity: FragmentActivity?, onNavigateHome: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(300.milliseconds)

            savePinUseCase(_uiState.value.pinCode)

            val isBiometricAvailable = activity != null && BiometricHelper.isBiometricAvailable(activity)
            if (isBiometricAvailable) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        showBiometricConfirmation = true,
                        errorResId = null
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
                onNavigateHome()
            }
        }
    }

    fun onBiometricConfirmationChoice(
        accepted: Boolean,
        activity: FragmentActivity?,
        onNavigateHome: () -> Unit
    ) {
        _uiState.update { it.copy(showBiometricConfirmation = false) }

        if (accepted && activity != null && BiometricHelper.isBiometricAvailable(activity)) {
            setBiometricEnabledUseCase(true)
            BiometricHelper.showBiometricPrompt(
                activity = activity,
                title = activity.getString(com.example.leobank.R.string.biometric_title),
                subtitle = activity.getString(com.example.leobank.R.string.biometric_desc),
                negativeButtonText = activity.getString(com.example.leobank.R.string.biometric_skip),
                onSuccess = {
                    _uiState.update { it.copy(isLoading = true) }
                    viewModelScope.launch {
                        delay(100.milliseconds)
                        onNavigateHome()
                    }
                },
                onError = { onNavigateHome() }
            )
        } else {
            setBiometricEnabledUseCase(false)
            onNavigateHome()
        }
    }

    fun onForgotPinClick() {
        _uiState.update { it.copy(showForgotPinDialog = true) }
    }

    fun dismissForgotPinDialog() {
        _uiState.update { it.copy(showForgotPinDialog = false) }
    }

    fun confirmForgotPin(onNavigateToLogin: () -> Unit) {
        _uiState.update { it.copy(showForgotPinDialog = false) }
        logoutUseCase()
        appLockManager.resetLockState()
        onNavigateToLogin()
    }
}
