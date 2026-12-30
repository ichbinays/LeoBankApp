package com.example.leobank.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.R
import com.example.leobank.domain.usecase.auth.SaveUserToFirestoreUseCase
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.util.CardNameNormalizer
import com.example.leobank.util.CardNameValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CardHolderNameUiState(
    val name: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: Int? = null
)

@HiltViewModel
class CardHolderNameViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val saveUserToFirestoreUseCase: SaveUserToFirestoreUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CardHolderNameUiState())
    val uiState: StateFlow<CardHolderNameUiState> = _uiState.asStateFlow()

    init {
        val currentSession = sessionRepository.getUserSession()
        if (currentSession.cardHolderName.isNotEmpty()) {
            _uiState.update { it.copy(name = currentSession.cardHolderName) }
        }
    }

    fun onNameChange(newName: String) {
        val normalized = CardNameNormalizer.normalizeForTyping(newName)
        _uiState.update { it.copy(name = normalized, error = null) }
    }

    fun onSaveName() {
        val rawName = _uiState.value.name
        when (val validationResult = CardNameValidator.validate(rawName)) {
            is CardNameValidator.ValidationResult.Error -> {
                _uiState.update { it.copy(error = validationResult.messageResId) }
                return
            }
            is CardNameValidator.ValidationResult.Success -> {}
        }

        val normalized = CardNameNormalizer.normalize(rawName)
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val session = sessionRepository.getUserSession()
            sessionRepository.saveUserSession(
                userId = session.userId,
                phoneNumber = session.userPhone,
                userName = session.userName.ifEmpty { normalized },
                profileImageUrl = session.profileImageUrl,
                createdAt = session.createdAt,
                cardHolderName = normalized
            )

            val firestoreResult = saveUserToFirestoreUseCase(
                uid = session.userId,
                email = session.userEmail,
                name = session.userName.ifEmpty { normalized },
                phone = session.userPhone,
                photoUrl = session.profileImageUrl,
                cardHolderName = normalized
            )

            if (firestoreResult.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } else {
                _uiState.update { it.copy(isLoading = false, error = R.string.card_holder_save_error) }
                return@launch
            }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
