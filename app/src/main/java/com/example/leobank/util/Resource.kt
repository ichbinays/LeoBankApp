package com.example.leobank.util

sealed interface Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>
    data class Error(
        val message: String? = null,
        val messageResId: Int? = null,
        val exception: Throwable? = null
    ) : Resource<Nothing>
    object Loading : Resource<Nothing>
    object Idle : Resource<Nothing>
}

inline fun <T> Resource<T>.onSuccess(action: (T) -> Unit): Resource<T> {
    if (this is Resource.Success) action(data)
    return this
}

inline fun <T> Resource<T>.onError(action: (message: String?, resId: Int?) -> Unit): Resource<T> {
    if (this is Resource.Error) action(message, messageResId)
    return this
}

inline fun <T> Resource<T>.onLoading(action: () -> Unit): Resource<T> {
    if (this is Resource.Loading) action()
    return this
}
