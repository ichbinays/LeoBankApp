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

class GetCardUseCaseTest {

    private val bankRepository: BankRepository = mockk()
    private val useCase = GetCardUseCase(bankRepository)

    @Test
    fun `invoke calls repository getCard and returns success`() = runTest {
        val expectedCard = CardInfo(cardNumber = "4098 5844 7831 1465", balance = BigDecimal("200.0"), currency = "₼")
        coEvery { bankRepository.getCard() } returns Result.success(expectedCard)

        val result = useCase()

        assertTrue(result.isSuccess)
        assertEquals(expectedCard, result.getOrNull())
        coVerify(exactly = 1) { bankRepository.getCard() }
    }
}
