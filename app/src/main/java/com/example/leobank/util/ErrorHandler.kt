package com.example.leobank.util

import com.example.leobank.R
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

object ErrorHandler {

    fun getErrorMessageResId(throwable: Throwable?): Int {
        return when (throwable) {
            is SocketTimeoutException -> R.string.error_timeout
            is UnknownHostException, is IOException -> R.string.error_network
            is FirebaseAuthException -> R.string.error_auth_failed
            is FirebaseFirestoreException -> R.string.error_data_load
            is FirebaseException -> R.string.unknown_error
            else -> R.string.unknown_error
        }
    }
}
