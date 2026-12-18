package com.example.leobank.domain.usecase.auth

import com.example.leobank.domain.repository.AuthRepository
import com.example.leobank.domain.repository.SessionRepository
import com.example.leobank.util.AppLockManager
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val appLockManager: AppLockManager
) {
    operator fun invoke() {
        sessionRepository.clearSession()
        authRepository.signOut()
        appLockManager.resetLockState()
    }
}
