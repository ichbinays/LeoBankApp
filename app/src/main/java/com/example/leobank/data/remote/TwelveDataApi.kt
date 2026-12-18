package com.example.leobank.data.remote

import com.example.leobank.data.remote.dto.ListingResponseDto
import com.example.leobank.data.remote.dto.LogoDto
import com.example.leobank.data.remote.dto.QuoteDto
import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Query

interface TwelveDataApi {

    @GET("quote")
    suspend fun getQuotes(
        @Query("symbol") symbols: String,
        @Query("dp") decimalPlaces: Int = 5
    ): JsonObject

    @GET("quote")
    suspend fun getQuote(
        @Query("symbol") symbol: String,
        @Query("dp") decimalPlaces: Int = 5
    ): QuoteDto

    @GET("stocks")
    suspend fun getStocks(
        @Query("country") country: String = "United States",
        @Query("type") type: String = "Common Stock"
    ): ListingResponseDto

    @GET("etfs")
    suspend fun getEtfs(
        @Query("country") country: String = "United States"
    ): ListingResponseDto

    @GET("cryptocurrencies")
    suspend fun getCryptos(
        @Query("currency_quote") currencyQuote: String = "USD"
    ): ListingResponseDto

    @GET("logo")
    suspend fun getLogo(@Query("symbol") symbol: String): LogoDto
}
