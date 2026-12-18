package com.example.leobank.data.repository

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EdvRepositoryImplTest {

    private val repository = EdvRepositoryImpl()

    @Test
    fun `getEdvInfo returns success with EdvInfo`() = runTest {
        val result = repository.getEdvInfo()
        assertTrue(result.isSuccess)
        assertNotNull(result.getOrNull())
    }

    @Test
    fun `startEdvProcess returns success`() = runTest {
        val result = repository.startEdvProcess()
        assertTrue(result.isSuccess)
    }
}
