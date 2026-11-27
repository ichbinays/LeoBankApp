package com.example.leobank.domain.usecase.invest

import com.example.leobank.domain.model.InstrumentCategory
import com.example.leobank.domain.model.InstrumentPage
import com.example.leobank.domain.repository.InvestRepository
import javax.inject.Inject

class GetInstrumentsPageUseCase @Inject constructor(
    private val repository: InvestRepository
) {
    suspend operator fun invoke(
        category: InstrumentCategory,
        query: String,
        page: Int,
        pageSize: Int
    ): Result<InstrumentPage> = repository.getPage(category, query, page, pageSize)
}
