package com.example.leobank.domain.usecase.invest

import com.example.leobank.domain.model.Instrument
import com.example.leobank.domain.repository.InvestRepository
import javax.inject.Inject

class GetLogoUrlUseCase @Inject constructor(
    private val repository: InvestRepository
) {
    suspend operator fun invoke(instrument: Instrument): String? = repository.getLogoUrl(instrument)
}
