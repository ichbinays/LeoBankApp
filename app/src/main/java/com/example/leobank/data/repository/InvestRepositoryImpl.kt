package com.example.leobank.data.repository

import com.example.leobank.data.mapper.toInstrument
import com.example.leobank.data.mapper.toListing
import com.example.leobank.data.remote.InvestRemoteDataSource
import com.example.leobank.domain.model.Instrument
import com.example.leobank.domain.model.InstrumentCategory
import com.example.leobank.domain.model.InstrumentPage
import com.example.leobank.domain.model.Listing
import com.example.leobank.domain.model.SymbolCatalog
import com.example.leobank.domain.repository.InvestRepository
import com.example.leobank.domain.util.runCatchingCancellable
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InvestRepositoryImpl @Inject constructor(
    private val remote: InvestRemoteDataSource
) : InvestRepository {

    private val catalog = mutableMapOf<InstrumentCategory, List<Listing>>()
    private val catalogMutex = Mutex()

    private val logoCache = ConcurrentHashMap<String, String>()

    override suspend fun getPage(
        category: InstrumentCategory,
        query: String,
        page: Int,
        pageSize: Int
    ): Result<InstrumentPage> = runCatchingCancellable {
        val q = query.trim()
        val all = listing(category)
        val filtered = if (q.isEmpty()) all else all.filter {
            it.symbol.contains(q, ignoreCase = true) || it.name.contains(q, ignoreCase = true)
        }
        val slice = filtered.drop(page * pageSize).take(pageSize)
        val items = if (slice.isEmpty()) emptyList() else {
            val quotes = remote.getQuotes(slice.map { it.apiSymbol })
            slice.mapNotNull { l -> quotes[l.apiSymbol]?.toInstrument(l.apiSymbol, l.name, l.isFeatured) }
        }
        InstrumentPage(items, endReached = slice.size < pageSize)
    }

    override suspend fun getQuotes(apiSymbols: List<String>): Result<List<Instrument>> =
        runCatchingCancellable {
            val quotes = remote.getQuotes(apiSymbols)
            apiSymbols.mapNotNull { s -> quotes[s]?.toInstrument(s) }
        }

    override suspend fun getLogoUrl(instrument: Instrument): String? {
        if (instrument.isCrypto) {
            return "https://logo.twelvedata.com/crypto/${instrument.symbol.lowercase()}.png"
        }
        logoCache[instrument.apiSymbol]?.let { return it.ifEmpty { null } }
        return try {
            val url = remote.getLogoUrl(instrument.apiSymbol)
            logoCache[instrument.apiSymbol] = url
            url.ifEmpty { null }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun listing(category: InstrumentCategory): List<Listing> =
        catalogMutex.withLock {
            catalog[category] ?: buildListing(category).also { catalog[category] = it }
        }

    private suspend fun buildListing(category: InstrumentCategory): List<Listing> {
        val all = remote.getListing(category)
            .mapNotNull { it.toListing(category) }
            .distinctBy { it.apiSymbol }
        val pinned = SymbolCatalog.pinned(category)
        val byApi = all.associateBy { it.apiSymbol }
        val featured = pinned.mapNotNull { byApi[it]?.copy(isFeatured = true) }
        val rest = all.filter { it.apiSymbol !in pinned }.sortedBy { it.name.lowercase() }
        return featured + rest
    }
}
