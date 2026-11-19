package com.example.leobank.presentation.screens.savings

import com.example.leobank.R
import com.example.leobank.domain.usecase.savings.GetSavingsUseCase
import com.example.leobank.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SavingsViewModel @Inject constructor(
    private val getSavingsUseCase: GetSavingsUseCase
) : BaseViewModel<SavingsUiState, Unit>(SavingsUiState()) {

    init {
        loadScreenData()
    }

    fun loadScreenData() {
        executeSafe(
            call = {
                val result = getSavingsUseCase()
                result.getOrThrow()
            },
            onLoading = {
                updateState { it.copy(isScreenLoading = true, errorResId = null) }
            },
            onSuccess = { savingsInfo ->
                updateState { it.copy(isScreenLoading = false, savingsInfo = savingsInfo) }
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
}
