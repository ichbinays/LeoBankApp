package com.example.leobank.presentation.screens.menu

import com.example.leobank.R
import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.domain.usecase.auth.LogoutUseCase
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.savings.GetSavingsUseCase
import com.example.leobank.domain.usecase.session.GetUserSessionUseCase
import com.example.leobank.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val getCardUseCase: GetCardUseCase,
    private val getSavingsUseCase: GetSavingsUseCase,
    private val getUserSessionUseCase: GetUserSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val sessionRepository: SessionRepository
) : BaseViewModel<MenuUiState, Unit>(MenuUiState()) {

    init {
        fetchMenuData()
        viewModelScope.launch {
            sessionRepository.profileImageFlow.collect { newImage ->
                updateState { it.copy(profileImageUrl = newImage) }
            }
        }
    }

    fun fetchMenuData(forceRefresh: Boolean = false) {
        val userSession = getUserSessionUseCase()
        val userImage = userSession.profileImageUrl

        if (!forceRefresh && uiState.value.card.cardNumber.isNotEmpty()) {
            return
        }

        executeSafe(
            call = {
                val cardResult = getCardUseCase()
                val savingsResult = getSavingsUseCase()
                val cardInfo = cardResult.getOrNull() ?: CardInfo()
                val savingsInfo = savingsResult.getOrNull()
                val totalSavings = savingsInfo?.totalSavings ?: cardInfo.savingsBalance
                cardInfo to totalSavings
            },
            onLoading = {
                updateState { it.copy(isLoading = true, profileImageUrl = userImage, errorResId = null) }
            },
            onSuccess = { (cardInfo, totalSavings) ->
                updateState {
                    it.copy(
                        isLoading = false,
                        card = cardInfo,
                        totalSavings = totalSavings,
                        profileImageUrl = userImage,
                        errorResId = null
                    )
                }
            },
            onError = { _, resId ->
                updateState {
                    it.copy(
                        isLoading = false,
                        profileImageUrl = userImage,
                        errorResId = resId ?: R.string.error_data_load
                    )
                }
            }
        )
    }

    fun logout(onSuccess: () -> Unit = {}) {
        logoutUseCase()
        onSuccess()
    }
}
