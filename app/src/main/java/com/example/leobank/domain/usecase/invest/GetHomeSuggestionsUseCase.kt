package com.example.leobank.domain.usecase.invest

import com.example.leobank.domain.model.Featured
import com.example.leobank.domain.model.HomeSuggestions
import com.example.leobank.domain.model.Instrument
import com.example.leobank.domain.model.SymbolCatalog
import com.example.leobank.domain.repository.InvestRepository
import javax.inject.Inject

class GetHomeSuggestionsUseCase @Inject constructor(
    private val repository: InvestRepository
) {
    suspend operator fun invoke(): Result<HomeSuggestions> {
        val featured = SymbolCatalog.startingStocks + SymbolCatalog.topPicks
        return repository.getQuotes(featured.map { it.apiSymbol }).map { quotes ->
            HomeSuggestions(
                startingStocks = quotes.pick(SymbolCatalog.startingStocks),
                topPicks = quotes.pick(SymbolCatalog.topPicks)
            )
        }
    }

    private fun List<Instrument>.pick(featured: List<Featured>): List<Instrument> =
        featured.mapNotNull { f ->
            firstOrNull { it.apiSymbol == f.apiSymbol }?.copy(name = f.title)
        }
}
