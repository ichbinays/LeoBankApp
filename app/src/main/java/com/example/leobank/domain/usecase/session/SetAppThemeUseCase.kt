package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class SetAppThemeUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(themeMode: String) {
        sessionRepository.saveAppThemeMode(themeMode)
    }
}
