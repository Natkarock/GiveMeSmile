package com.natkarock.myapplication.features

import app.cash.turbine.test
import com.natkarock.myapplication.frameworks.smileAlarm.SmileManager
import com.natkarock.myapplication.repository.CountRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateSmileCountTest {
    private lateinit var countRepository: CountRepository
    private lateinit var smileManager: SmileManager
    private lateinit var updateSmileCount: UpdateSmileCount

    @Before
    fun setUp() {
        countRepository = mock()
        smileManager = mock()
        updateSmileCount = UpdateSmileCount(countRepository, smileManager)
    }

    @Test
    fun `update should update count, set alarm and emit new count`() = runTest {
        whenever(countRepository.updateCount(3)).thenReturn(3)
        val emitted = mutableListOf<Int>()
        val job = launch {
            updateSmileCount.setup { newCount -> emitted += newCount }
        }
        updateSmileCount.update(3)
        // плучаем updateCount, setAlarmPerDay и emit
        verify(countRepository).updateCount(3)
        verify(smileManager).setAlarmPerDay(3)
        // emit сработает
        advanceUntilIdle()
        assert(emitted.contains(3))
        job.cancel()
    }

    @Test
    fun `getCount should emit value from repository`() = runTest {
        whenever(countRepository.getCount()).thenReturn(42)
        val emitted = mutableListOf<Int>()
        val job = launch {
            updateSmileCount.setup { newCount -> emitted += newCount }
        }
        updateSmileCount.getCount()
        advanceUntilIdle()
        assert(emitted.contains(42))
        job.cancel()
    }

    @Test
    fun `setup should call getCount on start`() = runTest {
        whenever(countRepository.getCount()).thenReturn(17)
        val collected = mutableListOf<Int>()
        val job = launch {
            updateSmileCount.setup { count -> collected += count }
        }
        advanceUntilIdle()
        // По логике getCount вызывается в onStart, и эмитится 17
        assertEquals(true, collected.contains(17))
        job.cancel()
    }

    @Test
    fun `multiple update calls emit latest count`() = runTest {
        whenever(countRepository.updateCount(any())).thenReturn(1, 7)
        val emitted = mutableListOf<Int>()
        val job = launch {
            updateSmileCount.setup { newCount -> emitted += newCount }
        }
        updateSmileCount.update(1)
        updateSmileCount.update(7)
        advanceUntilIdle()
        assert(emitted.containsAll(listOf(1, 7)))
        job.cancel()
    }

    @Test
    fun `update does not emit if repository throws`() = runTest {
        whenever(countRepository.updateCount(any())).thenThrow(RuntimeException("fail"))
        val emitted = mutableListOf<Int>()
        val job = launch {
            try {
                updateSmileCount.setup { emitted += it }
            } catch (_: Exception) { /* ignore */ }
        }
        try {
            updateSmileCount.update(10)
        } catch (_: Exception) { /* swallow exception */}
        advanceUntilIdle()
        assert(emitted.isEmpty())
        job.cancel()
    }
}
