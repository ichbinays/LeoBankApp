package com.example.leobank.domain.usecase.auth

import android.app.Activity
import com.example.leobank.domain.repository.AuthRepository
import javax.inject.Inject

class VerifyPhoneNumberUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        phone: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onVerificationCompleted: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        authRepository.verifyPhoneNumber(phone, activity, onCodeSent, onVerificationCompleted, onError)
    }
}
