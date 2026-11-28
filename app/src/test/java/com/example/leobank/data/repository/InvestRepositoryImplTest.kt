package com.example.leobank.data.repository

import com.example.leobank.data.remote.InvestRemoteDataSource
import com.example.leobank.data.remote.dto.ListingDto
import com.example.leobank.data.remote.dto.QuoteDto
import com.example.leobank.domain.model.InstrumentCategory
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InvestRepositoryImplTest {

    private val remoteDataSource: InvestRemoteDataSource = mockk()
    private val repository = InvestRepositoryImpl(remoteDataSource)

    @Test
    fun `getPage returns items and maps quotes successfully when data exists`() = runTest {
        coEvery { remoteDataSource.getListing(any()) } returns listOf(
            ListingDto("AAPL", "Apple Inc", "USD")
        )
        coEvery { remoteDataSource.getQuotes(any()) } returns mapOf(
            "AAPL" to QuoteDto(symbol = "AAPL", name = "Apple Inc", close = "150.0", percentChange = "1.5")
        )

        val result = repository.getPage(InstrumentCategory.STOCKS, "", 0, 10)
        assertTrue(result.isSuccess)
        val page = result.getOrNull()
        assertNotNull(page)
        assertEquals(1, page?.items?.size)
        assertEquals("AAPL", page?.items?.get(0)?.symbol)
        assertTrue(page?.endReached == true)
    }

    @Test
    fun `endReached is false when pageSize is smaller than listing size`() = runTest {
        coEvery { remoteDataSource.getListing(any()) } returns listOf(
            ListingDto("AAPL", "Apple Inc", "USD"),
            ListingDto("MSFT", "Microsoft Corp", "USD")
        )
        coEvery { remoteDataSource.getQuotes(any()) } returns mapOf(
            "AAPL" to QuoteDto(symbol = "AAPL", name = "Apple Inc", close = "150.0")
        )

        val result = repository.getPage(InstrumentCategory.STOCKS, "", 0, 1)
        assertTrue(result.isSuccess)
        val page = result.getOrNull()
        assertNotNull(page)
        assertEquals(1, page?.items?.size)
        assertTrue(page?.endReached == false)
    }

    @Test
    fun `getPage returns failure when remote listing throws exception`() = runTest {
        coEvery { remoteDataSource.getListing(any()) } throws RuntimeException("Network error")

        val result = repository.getPage(InstrumentCategory.STOCKS, "", 0, 10)
        assertTrue(result.isFailure)
    }
}
