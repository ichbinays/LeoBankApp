package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class VerifyPinUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(pin: String): Boolean {
        return sessionRepository.verifyPin(pin)
    }
}
