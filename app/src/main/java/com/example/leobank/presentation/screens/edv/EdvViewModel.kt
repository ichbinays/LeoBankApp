package com.example.leobank.presentation.screens.edv

import com.example.leobank.R
import com.example.leobank.domain.usecase.edv.GetEdvUseCase
import com.example.leobank.domain.usecase.edv.StartEdvUseCase
import com.example.leobank.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EdvViewModel @Inject constructor(
    private val getEdvUseCase: GetEdvUseCase,
    private val startEdvUseCase: StartEdvUseCase
) : BaseViewModel<EdvUiState, Unit>(EdvUiState()) {

    init {
        loadScreenData()
    }

    fun loadScreenData() {
        executeSafe(
            call = {
                val result = getEdvUseCase()
                result.getOrThrow()
            },
            onLoading = {
                updateState { it.copy(isScreenLoading = true, errorResId = null) }
            },
            onSuccess = { edvInfo ->
                updateState { it.copy(isScreenLoading = false, edvInfo = edvInfo) }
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
                val result = startEdvUseCase()
                result.getOrThrow()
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
