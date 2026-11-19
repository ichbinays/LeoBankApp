package com.example.leobank.domain.usecase.savings

import com.example.leobank.domain.model.SavingsInfo
import com.example.leobank.domain.repository.SavingsRepository
import javax.inject.Inject

class GetSavingsUseCase @Inject constructor(
    private val savingsRepository: SavingsRepository
) {
    suspend operator fun invoke(): Result<SavingsInfo> {
        return savingsRepository.getSavingsInfo()
    }
}
