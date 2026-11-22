package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class CheckUserLoggedInUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): Boolean {
        return sessionRepository.isLoggedIn()
    }
}
