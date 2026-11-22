package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class SaveUserSessionUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(
        userId: String,
        phoneNumber: String,
        userName: String,
        profileImageUrl: String = "",
        createdAt: String = ""
    ) {
        sessionRepository.saveUserSession(
            userId = userId,
            phoneNumber = phoneNumber,
            userName = userName,
            profileImageUrl = profileImageUrl,
            createdAt = createdAt
        )
    }
}
