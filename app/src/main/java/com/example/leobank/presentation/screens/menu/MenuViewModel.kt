package com.example.leobank.presentation.screens.menu

import com.example.leobank.R
import com.example.leobank.domain.usecase.auth.LogoutUseCase
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.session.GetUserSessionUseCase
import com.example.leobank.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val getCardUseCase: GetCardUseCase,
    private val getUserSessionUseCase: GetUserSessionUseCase,
    private val logoutUseCase: LogoutUseCase
) : BaseViewModel<MenuUiState, Unit>(MenuUiState()) {

    init {
        fetchMenuData()
    }

    fun fetchMenuData() {
        val userSession = getUserSessionUseCase()
        val userImage = userSession.profileImageUrl

        executeSafe(
            call = {
                val result = getCardUseCase()
                result.getOrThrow()
            },
            onLoading = {
                updateState { it.copy(isLoading = true, profileImageUrl = userImage, errorResId = null) }
            },
            onSuccess = { cardInfo ->
                updateState {
                    it.copy(
                        isLoading = false,
                        card = cardInfo,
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
