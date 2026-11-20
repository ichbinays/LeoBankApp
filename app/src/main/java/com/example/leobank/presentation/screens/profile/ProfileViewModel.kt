package com.example.leobank.presentation.screens.profile

import androidx.lifecycle.ViewModel
import com.example.leobank.domain.repository.AuthRepository
import com.example.leobank.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val name = sessionManager.getUserName().ifEmpty { "Ays" }
        val phone = sessionManager.getUserPhone().ifEmpty { "+994 50 752 30 23" }
        val photoUri = sessionManager.getProfileImageUri()
        val bioEnabled = sessionManager.isBiometricEnabled()

        _uiState.update {
            it.copy(
                userName = name,
                userPhone = phone,
                userEmail = "aysunagazad@gmail.com",
                profileImageUri = photoUri,
                isBiometricEnabled = bioEnabled
            )
        }
    }

    fun onProfileImageSelected(uri: String) {
        sessionManager.saveProfileImageUri(uri)
        _uiState.update { it.copy(profileImageUri = uri) }
    }

    fun onBiometricToggled(enabled: Boolean) {
        sessionManager.setBiometricEnabled(enabled)
        _uiState.update { it.copy(isBiometricEnabled = enabled) }
    }

    fun onGoogleLinkedToggled(linked: Boolean) {
        _uiState.update { it.copy(isGoogleLinked = linked) }
    }

    fun onContactsToggled(show: Boolean) {
        _uiState.update { it.copy(showInContacts = show) }
    }

    fun logout(onSuccess: () -> Unit) {
        sessionManager.clearSession()
        authRepository.signOut()
        onSuccess()
    }
}
