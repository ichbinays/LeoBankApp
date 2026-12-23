package com.example.leobank.presentation.screens.home.topup

import android.content.Context
import app.cash.turbine.test
import com.example.leobank.domain.model.CardInfo
import com.example.leobank.domain.usecase.bank.GetCardUseCase
import com.example.leobank.domain.usecase.bank.TopUpBalanceUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class TopUpViewModelTest {

    private val getCardUseCase: GetCardUseCase = mockk(relaxed = true)
    private val topUpBalanceUseCase: TopUpBalanceUseCase = mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { getCardUseCase() } returns Result.success(CardInfo(cardNumber = "1111 2222 3333 4444", balance = BigDecimal("100.0"), currency = "₼"))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state loads custom user card from use case`() = runTest {
        val viewModel = TopUpViewModel(getCardUseCase, topUpBalanceUseCase, context)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val state = awaitItem()
            assertEquals("1111 2222 3333 4444", state.userCardNumber)
        }
    }

    @Test
    fun `confirmTransaction handles failure state`() = runTest {
        val errorMessage = "Top-up failed"
        coEvery { topUpBalanceUseCase(any(), any()) } returns Result.failure(RuntimeException(errorMessage))

        val viewModel = TopUpViewModel(getCardUseCase, topUpBalanceUseCase, context)
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onAmountTextChanged("50")
        viewModel.confirmTransaction()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(errorMessage, state.errorMessage)
        assertEquals(false, state.isLoading)
    }
}
