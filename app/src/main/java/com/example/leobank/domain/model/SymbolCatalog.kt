package com.example.leobank.domain.model

data class Featured(val apiSymbol: String, val title: String)

object SymbolCatalog {
    val startingStocks = listOf(
        Featured("AAPL", "Apple"),
        Featured("TSLA", "Tesla"),
        Featured("KO", "Coca-Cola")
    )
    val topPicks = listOf(
        Featured("BTC/USD", "Bitcoin"),
        Featured("ETH/USD", "Ethereum"),
        Featured("DOGE/USD", "Dogecoin"),
        Featured("TON/USD", "TONCOIN")
    )

    private val pinnedStocks = listOf("ANT", "AAPL", "NVDA", "TTWO", "TSLA")
    private val pinnedCrypto = listOf("BTC/USD", "DOGE/USD", "ETH/USD", "XRP/USD", "SOL/USD")
    private val pinnedFunds = listOf("VNQ", "VOOG", "IBIT", "HDV", "IAU")

    fun pinned(category: InstrumentCategory): List<String> = when (category) {
        InstrumentCategory.STOCKS -> pinnedStocks
        InstrumentCategory.CRYPTO -> pinnedCrypto
        InstrumentCategory.FUNDS -> pinnedFunds
    }
}
