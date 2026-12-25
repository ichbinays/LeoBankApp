package com.example.leobank.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.R
import com.example.leobank.domain.usecase.auth.SaveUserToFirestoreUseCase
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.util.CardNameNormalizer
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

    private val blocklist = setOf(
        "TEST", "ADMIN", "USER", "DEFAULT", "NULL", "NONE", "ISTIFADECI", "KART", "SAHIBI",
        "ROOT", "SUPER", "SYSTEM", "MODERATOR", "BOT", "AXMAQ", "MAL", "PIDAS", "SERVER"
    )

    init {
        val currentSession = sessionRepository.getUserSession()
        if (currentSession.cardHolderName.isNotEmpty()) {
            _uiState.update { it.copy(name = currentSession.cardHolderName) }
        }
    }

    fun onNameChange(newName: String) {
        val normalized = CardNameNormalizer.normalize(newName)
        _uiState.update { it.copy(name = normalized, error = null) }
    }

    fun onSaveName() {
        val rawName = _uiState.value.name
        val normalized = CardNameNormalizer.normalize(rawName)

        val words = normalized.split(" ").filter { it.isNotEmpty() }
        if (words.size < 2 || words.any { it.length < 2 }) {
            _uiState.update { it.copy(error = R.string.card_holder_error_format) }
            return
        }

        if (!normalized.all { it in 'A'..'Z' || it.isWhitespace() }) {
            _uiState.update { it.copy(error = R.string.card_holder_error_latin) }
            return
        }

        if (Regex("(.)\\1{2,}").containsMatchIn(normalized)) {
            _uiState.update { it.copy(error = R.string.card_holder_error_repeated) }
            return
        }

        if (words.any { it in blocklist }) {
            _uiState.update { it.copy(error = R.string.card_holder_error_blocked) }
            return
        }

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

            saveUserToFirestoreUseCase(
                uid = session.userId,
                email = session.userEmail,
                name = session.userName.ifEmpty { normalized },
                phone = session.userPhone,
                photoUrl = session.profileImageUrl,
                cardHolderName = normalized
            )

            _uiState.update { it.copy(isLoading = false, isSuccess = true) }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
