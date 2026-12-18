package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class UpdateProfileImageUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(uri: String) {
        sessionRepository.saveProfileImageUri(uri)
    }
}
