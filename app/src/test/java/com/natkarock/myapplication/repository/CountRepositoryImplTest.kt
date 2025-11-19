package com.natkarock.myapplication.repository

import com.natkarock.myapplication.frameworks.DataManager
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.mockito.kotlin.argumentCaptor

class CountRepositoryImplTest {
    private lateinit var dataManager: DataManager
    private lateinit var repository: CountRepositoryImpl

    @Before
    fun setUp() {
        dataManager = mock()
        repository = CountRepositoryImpl(dataManager)
    }

    @Test
    fun `updateCount sets smileCount to value if above MIN_COUNT`() {
        // arrange
        whenever(dataManager.smileCount).thenReturn(10)

        // act
        val newValue = repository.updateCount(5)

        // assert
        val captor = argumentCaptor<Int>()
        verify(dataManager).smileCount = captor.capture()
        assertEquals(5, captor.firstValue)
        assertEquals(5, newValue)
    }

    @Test
    fun `updateCount sets smileCount to MIN_COUNT if count below MIN_COUNT`() {
        // arrange
        whenever(dataManager.smileCount).thenReturn(1)

        // act
        val newValue = repository.updateCount(0)

        // assert
        val captor = argumentCaptor<Int>()
        verify(dataManager).smileCount = captor.capture()
        assertEquals(1, captor.firstValue)
        assertEquals(1, newValue)
    }

    @Test
    fun `updateCount sets smileCount to MIN_COUNT if count equals MIN_COUNT`() {
        // arrange
        whenever(dataManager.smileCount).thenReturn(1)

        // act
        val newValue = repository.updateCount(1)

        // assert
        val captor = argumentCaptor<Int>()
        verify(dataManager).smileCount = captor.capture()
        assertEquals(1, captor.firstValue)
        assertEquals(1, newValue)
    }

    @Test
    fun `getCount returns current smileCount from DataManager`() {
        // arrange
        whenever(dataManager.smileCount).thenReturn(42)

        // act
        val value = repository.getCount()

        // assert
        assertEquals(42, value)
    }
}