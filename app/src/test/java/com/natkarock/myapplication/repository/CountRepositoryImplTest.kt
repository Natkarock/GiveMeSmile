package com.natkarock.myapplication.repository

import com.natkarock.myapplication.frameworks.DataManager
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.MockKAnnotations
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class CountRepositoryImplTest {
    private lateinit var dataManager: DataManager
    private lateinit var repository: CountRepositoryImpl

    @Before
    fun setUp() {
        dataManager = mock(relaxed = true)
        repository = CountRepositoryImpl(dataManager)
    }

    @Test
    fun `updateCount with value greater than MIN_COUNT sets and returns value`() {
        val input = 5
        val expected = 5
        // write will be called
        repository.updateCount(input)
        verify(dataManager).smileCount = expected
    }

    @Test
    fun `updateCount with value less than MIN_COUNT sets and returns MIN_COUNT`() {
        val input = -2
        val expected = 1
        val res = repository.updateCount(input)
        verify(dataManager).smileCount = expected
        assertEquals(expected, res)
    }

    @Test
    fun `getCount delegates to DataManager and returns its value`() {
        whenever(dataManager.smileCount).thenReturn(42)
        assertEquals(42, repository.getCount())
    }

    @Test
    fun `updateCount with MIN_COUNT itself returns MIN_COUNT`() {
        val input = 1
        val expected = 1
        val res = repository.updateCount(input)
        verify(dataManager).smileCount = expected
        assertEquals(expected, res)
    }
}