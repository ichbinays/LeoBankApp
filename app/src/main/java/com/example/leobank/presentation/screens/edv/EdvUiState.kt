package com.example.leobank.presentation.screens.edv

import com.example.leobank.domain.model.EdvInfo

data class EdvUiState(
    val isScreenLoading: Boolean = true,
    val isButtonLoading: Boolean = false,
    val edvInfo: EdvInfo = EdvInfo(),
    val errorResId: Int? = null
)
