package com.example.leobank.domain.usecase.auth

import com.example.leobank.domain.model.User
import com.example.leobank.domain.repository.AuthRepository
import javax.inject.Inject

class GoogleSignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<User?> {
        return authRepository.signInWithGoogleToken(idToken)
    }
}
