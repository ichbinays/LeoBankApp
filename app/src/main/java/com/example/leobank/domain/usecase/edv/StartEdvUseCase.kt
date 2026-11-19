package com.example.leobank.domain.usecase.edv

import com.example.leobank.domain.repository.EdvRepository
import javax.inject.Inject

class StartEdvUseCase @Inject constructor(
    private val edvRepository: EdvRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return edvRepository.startEdvProcess()
    }
}
