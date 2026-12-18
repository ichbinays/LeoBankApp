package com.example.leobank.domain.model

data class Instrument(
    val apiSymbol: String,
    val symbol: String,
    val name: String,
    val price: Double,
    val changePercent: Double,
    val isFeatured: Boolean = false
) {
    val isCrypto: Boolean get() = "/" in apiSymbol
    val isPositive: Boolean get() = changePercent >= 0
}

data class InstrumentPage(val items: List<Instrument>, val endReached: Boolean)

data class Listing(
    val apiSymbol: String,
    val symbol: String,
    val name: String,
    val isFeatured: Boolean = false
)

data class HomeSuggestions(
    val startingStocks: List<Instrument>,
    val topPicks: List<Instrument>
)
