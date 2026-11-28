package com.example.leobank.domain.usecase.auth

import com.example.leobank.domain.model.User
import com.example.leobank.domain.repository.AuthRepository
import javax.inject.Inject

class SignInWithPhoneOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(verificationId: String, code: String): Result<User?> {
        return authRepository.signInWithPhoneOtp(verificationId, code)
    }
}
