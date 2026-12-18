package com.example.leobank.data.remote.dto

import com.google.gson.annotations.SerializedName

data class QuoteDto(
    val symbol: String? = null,
    val name: String? = null,
    val close: String? = null,
    @SerializedName("percent_change") val percentChange: String? = null,
    val status: String? = null,
    val message: String? = null
)

data class ListingResponseDto(
    val data: List<ListingDto>? = null,
    val status: String? = null,
    val message: String? = null
)

data class ListingDto(
    val symbol: String? = null,
    val name: String? = null,
    @SerializedName("currency_base") val currencyBase: String? = null
)

data class LogoDto(
    val url: String? = null,
    val status: String? = null,
    val message: String? = null
)
