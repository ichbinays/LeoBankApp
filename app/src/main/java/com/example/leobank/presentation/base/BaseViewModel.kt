package com.example.leobank.presentation.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import com.example.leobank.util.ErrorHandler

abstract class BaseViewModel<State, Event>(initialState: State) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<State> = _uiState.asStateFlow()

    private val _eventChannel = Channel<Event>(Channel.BUFFERED)
    val events = _eventChannel.receiveAsFlow()

    protected fun updateState(reducer: (State) -> State) {
        _uiState.update(reducer)
    }

    protected fun sendEvent(event: Event) {
        viewModelScope.launch {
            _eventChannel.send(event)
        }
    }

    protected fun <T> executeSafe(
        call: suspend () -> T,
        onLoading: () -> Unit = {},
        onSuccess: (T) -> Unit,
        onError: (String?, Int?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            onLoading()
            try {
                val result = call()
                onSuccess(result)
            } catch (e: Exception) {
                val messageResId = ErrorHandler.getErrorMessageResId(e)
                onError(e.localizedMessage, messageResId)
            }
        }
    }
}
