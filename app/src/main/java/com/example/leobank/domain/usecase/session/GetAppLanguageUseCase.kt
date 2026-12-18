package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class GetAppLanguageUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): String {
        return sessionRepository.getAppLanguage()
    }
}
