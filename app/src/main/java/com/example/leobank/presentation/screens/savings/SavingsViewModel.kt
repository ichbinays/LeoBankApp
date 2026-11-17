package com.example.leobank.presentation.screens.savings

import com.example.leobank.R
import com.example.leobank.presentation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import javax.inject.Inject

@HiltViewModel
class SavingsViewModel @Inject constructor() : BaseViewModel<SavingsUiState, Unit>(SavingsUiState()) {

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
}
