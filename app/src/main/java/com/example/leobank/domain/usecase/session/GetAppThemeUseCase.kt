package com.example.leobank.domain.usecase.session

import com.example.leobank.domain.repository.SessionRepository
import javax.inject.Inject

class GetAppThemeUseCase @Inject constructor(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): String {
        return sessionRepository.getAppThemeMode()
    }
}
