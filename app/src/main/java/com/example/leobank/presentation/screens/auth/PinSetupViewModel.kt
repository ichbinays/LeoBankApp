package com.example.leobank.presentation.screens.auth

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.util.BiometricHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PinSetupViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PinSetupUiState())
    val uiState: StateFlow<PinSetupUiState> = _uiState.asStateFlow()

    fun onKeyClick(key: String) {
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
                handlePinEntered()
            }
        }
    }

    private fun handlePinEntered() {
        viewModelScope.launch {
            delay(150) // Ensure 4th paw print turns purple visibly before loading
            _uiState.update { it.copy(isLoading = true) }
            delay(800) // Show Leobank Lottie loading animation
            _uiState.update {
                it.copy(
                    isLoading = false,
                    showBiometricConfirmation = true,
                    errorResId = null
                )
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
            BiometricHelper.showBiometricPrompt(
                activity = activity,
                title = activity.getString(com.example.leobank.R.string.biometric_title),
                subtitle = activity.getString(com.example.leobank.R.string.biometric_desc),
                negativeButtonText = activity.getString(com.example.leobank.R.string.biometric_skip),
                onSuccess = { onNavigateHome() },
                onError = { onNavigateHome() }
            )
        } else {
            onNavigateHome()
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorResId = null) }
    }
}
