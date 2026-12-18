package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class SetAppLanguageUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(language: String) {
        sessionRepository.saveAppLanguage(language)
    }
}
