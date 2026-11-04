package com.example.leobank.presentation.screens.home

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _isCardDetailVisible = MutableStateFlow(false)
    val isCardDetailVisible: StateFlow<Boolean> = _isCardDetailVisible.asStateFlow()

    fun setCardDetailVisible(visible: Boolean) {
        _isCardDetailVisible.value = visible
    }
}
