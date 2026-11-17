package com.example.leobank.util

suspend inline fun <T> safeApiCall(
    crossinline call: suspend () -> T
): Resource<T> {
    return try {
        Resource.Success(call())
    } catch (e: Exception) {
        val messageResId = ErrorHandler.getErrorMessageResId(e)
        Resource.Error(
            message = e.localizedMessage,
            messageResId = messageResId,
            exception = e
        )
    }
}
