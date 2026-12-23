package com.example.leobank.presentation.screens.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leobank.domain.usecase.savings.CanCreateTreasureUseCase
import com.example.leobank.domain.usecase.savings.GetSavingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

sealed interface SavingsEvent {
    data object OpenTreasureRules : SavingsEvent
}

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val getSavingsUseCase: GetSavingsUseCase,
    private val canCreateTreasureUseCase: CanCreateTreasureUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavingsUiState())
    val uiState: StateFlow<SavingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<SavingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadSavings()
    }

    fun loadSavings(forceRefresh: Boolean = false) {
        if (!forceRefresh && _uiState.value.savingsInfo.totalSavings.compareTo(BigDecimal.ZERO) > 0) {
            viewModelScope.launch {
                val result = getSavingsUseCase()
                result.onSuccess { savingsInfo ->
                    _uiState.update { it.copy(savingsInfo = savingsInfo) }
                }
            }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result = getSavingsUseCase()
            result.fold(
                onSuccess = { savingsInfo ->
                    _uiState.update { it.copy(isLoading = false, savingsInfo = savingsInfo) }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
            )
        }
    }

    fun onCreateTreasureClick() {
        if (_uiState.value.isCreateTreasureLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCreateTreasureLoading = true) }
            canCreateTreasureUseCase()
                .onSuccess { _events.send(SavingsEvent.OpenTreasureRules) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
            _uiState.update { it.copy(isCreateTreasureLoading = false) }
        }
    }
}
