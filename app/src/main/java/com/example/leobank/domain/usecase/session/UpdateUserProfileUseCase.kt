package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class UpdateUserProfileUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(userName: String? = null, userPhone: String? = null) {
        val current = sessionRepository.getUserSession()
        sessionRepository.saveUserSession(
            userId = current.userId,
            phoneNumber = userPhone ?: current.userPhone,
            userName = userName ?: current.userName,
            profileImageUrl = current.profileImageUrl,
            createdAt = current.createdAt
        )
    }
}
