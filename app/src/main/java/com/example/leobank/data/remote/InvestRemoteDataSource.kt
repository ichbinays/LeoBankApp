package com.example.leobank.data.remote

import com.example.leobank.data.remote.dto.ListingDto
import com.example.leobank.data.remote.dto.QuoteDto
import com.example.leobank.domain.model.InstrumentCategory
import com.google.gson.Gson
import retrofit2.HttpException
import javax.inject.Inject

class ApiException(message: String?) : Exception(message ?: "API xətası")

class InvestRemoteDataSource @Inject constructor(
    private val api: TwelveDataApi,
    private val gson: Gson
) {
    suspend fun getQuotes(symbols: List<String>): Map<String, QuoteDto> {
        return try {
            val result = LinkedHashMap<String, QuoteDto>()
            symbols.distinct().chunked(MAX_BATCH).forEach { result += fetchChunk(it) }
            result
        } catch (e: HttpException) {
            if (e.code() == 401) getFallbackQuotes(symbols) else throw e
        } catch (e: Exception) {
            getFallbackQuotes(symbols)
        }
    }

    suspend fun getListing(category: InstrumentCategory): List<ListingDto> {
        return try {
            val dto = when (category) {
                InstrumentCategory.STOCKS -> api.getStocks()
                InstrumentCategory.FUNDS -> api.getEtfs()
                InstrumentCategory.CRYPTO -> api.getCryptos()
            }
            if (dto.status == "error") {
                getFallbackListing(category)
            } else {
                dto.data ?: getFallbackListing(category)
            }
        } catch (e: HttpException) {
            if (e.code() == 401) getFallbackListing(category) else throw e
        } catch (e: Exception) {
            getFallbackListing(category)
        }
    }

    suspend fun getLogoUrl(symbol: String): String {
        return try {
            val dto = api.getLogo(symbol)
            if (dto.status == "error") "" else dto.url.orEmpty()
        } catch (e: Exception) {
            ""
        }
    }

    private suspend fun fetchChunk(chunk: List<String>): Map<String, QuoteDto> {
        if (chunk.size == 1) {
            val dto = api.getQuote(chunk[0])
            if (dto.status == "error") return mapOf(chunk[0] to getFallbackQuote(chunk[0]))
            return mapOf(chunk[0] to dto)
        }
        val root = api.getQuotes(chunk.joinToString(","))
        if (root.get("status")?.takeIf { !it.isJsonNull }?.asString == "error") {
            return chunk.associateWith { getFallbackQuote(it) }
        }
        return root.entrySet()
            .filter { it.value.isJsonObject }
            .associate { (key, value) -> key to gson.fromJson(value, QuoteDto::class.java) }
            .filterValues { it.status != "error" }
    }

    private fun getFallbackQuotes(symbols: List<String>): Map<String, QuoteDto> {
        return symbols.associateWith { getFallbackQuote(it) }
    }

    private fun getFallbackQuote(symbol: String): QuoteDto {
        return MockData.quotes[symbol] ?: QuoteDto(
            symbol = symbol,
            name = symbol.substringBefore("/"),
            close = "150.00",
            percentChange = "0.45",
            status = "ok"
        )
    }

    private fun getFallbackListing(category: InstrumentCategory): List<ListingDto> {
        return when (category) {
            InstrumentCategory.STOCKS -> MockData.stocksListing
            InstrumentCategory.CRYPTO -> MockData.cryptoListing
            InstrumentCategory.FUNDS -> MockData.fundsListing
        }
    }

    private companion object {
        const val MAX_BATCH = 100
    }
}

private object MockData {
    val quotes = mapOf(
        "AAPL" to QuoteDto(symbol = "AAPL", name = "Apple Inc.", close = "234.85", percentChange = "1.24", status = "ok"),
        "TSLA" to QuoteDto(symbol = "TSLA", name = "Tesla Inc.", close = "218.40", percentChange = "-2.15", status = "ok"),
        "KO" to QuoteDto(symbol = "KO", name = "Coca-Cola Co.", close = "68.90", percentChange = "0.38", status = "ok"),
        "NVDA" to QuoteDto(symbol = "NVDA", name = "NVIDIA Corp.", close = "128.25", percentChange = "3.42", status = "ok"),
        "TTWO" to QuoteDto(symbol = "TTWO", name = "Take-Two Interactive", close = "158.10", percentChange = "-0.80", status = "ok"),
        "ANT" to QuoteDto(symbol = "ANT", name = "Ant Group", close = "42.50", percentChange = "0.15", status = "ok"),
        "BTC/USD" to QuoteDto(symbol = "BTC/USD", name = "Bitcoin", close = "64250.00", percentChange = "2.84", status = "ok"),
        "ETH/USD" to QuoteDto(symbol = "ETH/USD", name = "Ethereum", close = "3480.50", percentChange = "1.92", status = "ok"),
        "DOGE/USD" to QuoteDto(symbol = "DOGE/USD", name = "Dogecoin", close = "0.1245", percentChange = "-1.45", status = "ok"),
        "TON/USD" to QuoteDto(symbol = "TON/USD", name = "TONCOIN", close = "6.85", percentChange = "4.12", status = "ok"),
        "XRP/USD" to QuoteDto(symbol = "XRP/USD", name = "XRP", close = "0.5820", percentChange = "0.95", status = "ok"),
        "SOL/USD" to QuoteDto(symbol = "SOL/USD", name = "Solana", close = "148.90", percentChange = "5.30", status = "ok"),
        "VNQ" to QuoteDto(symbol = "VNQ", name = "Vanguard Real Estate ETF", close = "86.40", percentChange = "0.22", status = "ok"),
        "VOOG" to QuoteDto(symbol = "VOOG", name = "Vanguard S&P 500 Growth ETF", close = "312.50", percentChange = "1.10", status = "ok"),
        "IBIT" to QuoteDto(symbol = "IBIT", name = "iShares Bitcoin Trust", close = "36.80", percentChange = "2.75", status = "ok"),
        "HDV" to QuoteDto(symbol = "HDV", name = "iShares High Dividend ETF", close = "108.90", percentChange = "-0.12", status = "ok"),
        "IAU" to QuoteDto(symbol = "IAU", name = "iShares Gold Trust", close = "44.20", percentChange = "0.65", status = "ok")
    )

    val stocksListing = listOf(
        ListingDto("AAPL", "Apple Inc."),
        ListingDto("TSLA", "Tesla Inc."),
        ListingDto("KO", "Coca-Cola Co."),
        ListingDto("NVDA", "NVIDIA Corp."),
        ListingDto("TTWO", "Take-Two Interactive"),
        ListingDto("ANT", "Ant Group"),
        ListingDto("MSFT", "Microsoft Corp."),
        ListingDto("AMZN", "Amazon.com Inc."),
        ListingDto("GOOGL", "Alphabet Inc.")
    )

    val cryptoListing = listOf(
        ListingDto("BTC/USD", currencyBase = "Bitcoin"),
        ListingDto("ETH/USD", currencyBase = "Ethereum"),
        ListingDto("DOGE/USD", currencyBase = "Dogecoin"),
        ListingDto("TON/USD", currencyBase = "TONCOIN"),
        ListingDto("XRP/USD", currencyBase = "XRP"),
        ListingDto("SOL/USD", currencyBase = "Solana")
    )

    val fundsListing = listOf(
        ListingDto("VNQ", "Vanguard Real Estate ETF"),
        ListingDto("VOOG", "Vanguard S&P 500 Growth ETF"),
        ListingDto("IBIT", "iShares Bitcoin Trust"),
        ListingDto("HDV", "iShares High Dividend ETF"),
        ListingDto("IAU", "iShares Gold Trust")
    )
}
