package com.example.leobank.presentation.screens.menu

import com.example.leobank.R
import com.example.leobank.domain.repository.AuthRepository
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.presentation.base.BaseViewModel
import com.example.leobank.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val getCardUseCase: GetCardUseCase,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : BaseViewModel<MenuUiState, Unit>(MenuUiState()) {

    init {
        fetchMenuData()
    }

    fun fetchMenuData() {
        val userImage = sessionManager.getProfileImageUrl().ifEmpty {
            if (sessionManager.getUserId() == "user_ays" || sessionManager.getUserPhone().contains("507523023")) {
                "https://i.pinimg.com/736x/8b/01/5e/8b015e135b91b5c464ef24cb5294a53e.jpg"
            } else ""
        }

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
        sessionManager.clearSession()
        authRepository.signOut()
        onSuccess()
    }
}
