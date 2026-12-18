package com.example.leobank.domain.usecase.edv

import com.example.leobank.domain.model.EdvInfo
import com.example.leobank.domain.repository.EdvRepository
import javax.inject.Inject

class GetEdvUseCase @Inject constructor(
    private val edvRepository: EdvRepository
) {
    suspend operator fun invoke(): Result<EdvInfo> {
        return edvRepository.getEdvInfo()
    }
}
