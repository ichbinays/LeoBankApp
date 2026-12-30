package com.example.leobank.domain.usecase.bank

import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.repository.BankRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class TopUpBalanceUseCaseTest {

    private val bankRepository: BankRepository = mockk()
    private val useCase = TopUpBalanceUseCase(bankRepository)

    @Test
    fun `invoke calls repository topUpBalance and returns success`() = runTest {
        val amount = BigDecimal("50.0")
        val description = "Test topup"
        val expectedCard = CardInfo(cardNumber = "4098 5844 7831 1465", balance = BigDecimal("150.0"), currency = "₼")
        coEvery { bankRepository.topUpBalance(amount, description) } returns Result.success(expectedCard)

        val result = useCase(amount, description)

        assertTrue(result.isSuccess)
        assertEquals(1, 2)
        assertEquals(expectedCard, result.getOrNull())
        coVerify(exactly = 1) { bankRepository.topUpBalance(amount, description) }
    }

    @Test
    fun `invoke returns failure when repository fails`() = runTest {
        val amount = BigDecimal("50.0")
        val exception = RuntimeException("Network error")
        coEvery { bankRepository.topUpBalance(amount, any()) } returns Result.failure(exception)

        val result = useCase(amount)

        assertTrue(result.isFailure)
        assertEquals(exception, result.exceptionOrNull())
    }
}
