package com.example.leobank.data.mapper

import com.example.leobank.data.remote.dto.ListingDto
import com.example.leobank.data.remote.dto.QuoteDto
import com.example.leobank.domain.model.Instrument
import com.example.leobank.domain.model.InstrumentCategory
import com.example.leobank.domain.model.Listing

internal fun QuoteDto.toInstrument(
    apiSymbol: String,
    nameOverride: String? = null,
    featured: Boolean = false
): Instrument? {
    val price = close?.toDoubleOrNull() ?: return null
    return Instrument(
        apiSymbol = apiSymbol,
        symbol = apiSymbol.substringBefore("/"),
        name = nameOverride ?: name ?: apiSymbol,
        price = price,
        changePercent = percentChange?.toDoubleOrNull() ?: 0.0,
        isFeatured = featured
    )
}

internal fun ListingDto.toListing(category: InstrumentCategory): Listing? {
    val sym = symbol ?: return null
    return when (category) {
        InstrumentCategory.CRYPTO ->
            if (!sym.endsWith("/USD")) null
            else Listing(apiSymbol = sym, symbol = sym.substringBefore("/"), name = currencyBase ?: sym)
        else -> Listing(apiSymbol = sym, symbol = sym, name = name ?: sym)
    }
}
