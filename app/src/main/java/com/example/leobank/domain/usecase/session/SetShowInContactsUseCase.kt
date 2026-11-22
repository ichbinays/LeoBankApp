package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class SetShowInContactsUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(show: Boolean) {
        sessionRepository.setShowInContacts(show)
    }
}
