package com.example.leobank.presentation.screens.edv

import com.example.leobank.R
import com.example.leobank.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class EdvViewModel @Inject constructor() : BaseViewModel<EdvUiState, Unit>(EdvUiState()) {

    init {
        loadScreenData()
    }

    fun loadScreenData() {
        executeSafe(
            call = {
                delay(1200)
            },
            onLoading = {
                updateState { it.copy(isScreenLoading = true, errorResId = null) }
            },
            onSuccess = {
                updateState { it.copy(isScreenLoading = false) }
            },
            onError = { _, resId ->
                updateState {
                    it.copy(
                        isScreenLoading = false,
                        errorResId = resId ?: R.string.unknown_error
                    )
                }
            }
        )
    }

    fun onStartClick(onSuccess: () -> Unit = {}) {
        if (uiState.value.isButtonLoading) return

        executeSafe(
            call = {
                delay(2000)
            },
            onLoading = {
                updateState { it.copy(isButtonLoading = true) }
            },
            onSuccess = {
                updateState { it.copy(isButtonLoading = false) }
                onSuccess()
            },
            onError = { _, resId ->
                updateState {
                    it.copy(
                        isButtonLoading = false,
                        errorResId = resId ?: R.string.unknown_error
                    )
                }
            }
        )
    }
}
