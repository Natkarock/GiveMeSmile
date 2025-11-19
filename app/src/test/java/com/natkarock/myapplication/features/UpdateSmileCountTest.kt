package com.natkarock.myapplication.features

import com.natkarock.myapplication.frameworks.smileAlarm.SmileManager
import com.natkarock.myapplication.repository.CountRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateSmileCountTest {

    private lateinit var updateSmileCount: UpdateSmileCount
    private lateinit var countRepository: CountRepository
    private lateinit var smileManager: SmileManager

    @Before
    fun setup() {
        countRepository = mock()
        smileManager = mock()
        updateSmileCount = UpdateSmileCount(countRepository, smileManager)
    }

    @Test
    fun `update invokes repository, smileManager, and emits count`() = runTest {
        whenever(countRepository.updateCount(5)).thenReturn(6)

        var emittedCount: Int? = null
        val job = launch {
            updateSmileCount.setup { count ->
                emittedCount = count
                cancel() // Отменяем сбор после первого значения
            }
        }
        // запускаем update
        updateSmileCount.update(5)
        job.join()

        verify(countRepository).updateCount(5)
        verify(smileManager).setAlarmPerDay(5)
        assertEquals(6, emittedCount)
    }

    @Test
    fun `getCount fetches from repository and emits value`() = runTest {
        whenever(countRepository.getCount()).thenReturn(42)

        var collected: Int? = null
        val job = launch {
            updateSmileCount.setup { count ->
                collected = count
                cancel()
            }
        }
        // getCount срабатывает через onStart
        job.join()

        verify(countRepository).getCount()
        assertEquals(42, collected)
    }

    @Test
    fun `multiple update emits last updated count`() = runTest {
        whenever(countRepository.updateCount(any())).thenAnswer { it.arguments[0] as Int + 1 }

        val emitted = mutableListOf<Int>()
        val job = launch {
            updateSmileCount.setup { count ->
                emitted.add(count)
                if (emitted.size == 3) cancel()
            }
        }
        updateSmileCount.update(10)
        updateSmileCount.update(20)
        updateSmileCount.update(30)
        job.join()

        assertEquals(listOf(11, 21, 31), emitted)
    }

    @Test
    fun `update propagates correct arguments to dependencies`() = runTest {
        whenever(countRepository.updateCount(7)).thenReturn(8)
        updateSmileCount.update(7)
        verify(countRepository).updateCount(7)
        verify(smileManager).setAlarmPerDay(7)
    }

}
