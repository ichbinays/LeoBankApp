package com.example.leobank.domain.repository

import com.example.leobank.domain.model.Instrument
import com.example.leobank.domain.model.InstrumentCategory
import com.example.leobank.domain.model.InstrumentPage

interface InvestRepository {
    suspend fun getPage(
        category: InstrumentCategory,
        query: String,
        page: Int,
        pageSize: Int
    ): Result<InstrumentPage>

    suspend fun getQuotes(apiSymbols: List<String>): Result<List<Instrument>>

    suspend fun getLogoUrl(instrument: Instrument): String?
}
