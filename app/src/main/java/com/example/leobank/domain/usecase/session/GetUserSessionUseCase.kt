package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.model.UserSession
import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class GetUserSessionUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): UserSession {
        return sessionRepository.getUserSession()
    }
}
