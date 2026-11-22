package com.example.leobank.domain.usecase.auth

import com.example.leobank.domain.repository.AuthRepository
import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository
) {
    operator fun invoke() {
        sessionRepository.clearSession()
        authRepository.signOut()
    }
}
