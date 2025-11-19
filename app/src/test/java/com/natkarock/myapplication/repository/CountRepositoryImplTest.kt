package com.natkarock.myapplication.repository

import com.natkarock.myapplication.frameworks.DataManager
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class CountRepositoryImplTest {
    private lateinit var dataManager: DataManager
    private lateinit var repository: CountRepositoryImpl

    @Before
    fun setup() {
        dataManager = mock()
        repository = CountRepositoryImpl(dataManager)
    }

    @Test
    fun `updateCount sets smileCount to provided count when greater than MIN_COUNT`() {
        val inputCount = 5
        val expected = 5
        // Просто возвращаем любой int по get, значения неважны для этого теста
        whenever(dataManager.smileCount).thenReturn(0)

        val result = repository.updateCount(inputCount)

        verify(dataManager).smileCount = expected
        assertEquals(expected, result)
    }

    @Test
    fun `updateCount sets smileCount to MIN_COUNT when provided count less than MIN_COUNT`() {
        val inputCount = -10
        val expected = 1 // MIN_COUNT
        whenever(dataManager.smileCount).thenReturn(0)

        val result = repository.updateCount(inputCount)

        verify(dataManager).smileCount = expected
        assertEquals(expected, result)
    }

    @Test
    fun `getCount returns value from dataManager`() {
        val expectedCount = 42
        whenever(dataManager.smileCount).thenReturn(expectedCount)

        val result = repository.getCount()
        assertEquals(expectedCount, result)
    }
}