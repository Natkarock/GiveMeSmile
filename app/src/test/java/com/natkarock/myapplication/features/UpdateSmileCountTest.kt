package com.natkarock.myapplication.features

import com.natkarock.myapplication.frameworks.smileAlarm.SmileManager
import com.natkarock.myapplication.repository.CountRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateSmileCountTest {

    private lateinit var countRepository: CountRepository
    private lateinit var smileManager: SmileManager
    private lateinit var updateSmileCount: UpdateSmileCount
    private lateinit var testScope: TestScope

    @Before
    fun setUp() {
        countRepository = mockk()
        smileManager = mockk(relaxed = true)
        updateSmileCount = UpdateSmileCount(countRepository, smileManager)
    }

    @Test
    fun `getCount emits value from countRepository and calls callback`() = runTest {
        val testCount = 42
        coEvery { countRepository.getCount() } returns testCount
        var callbackInvokedWith: Int? = null
        val job = launch {
            updateSmileCount.setup {
                callbackInvokedWith = it
                cancel() // Stop collecting after first event
            }
        }
        // getCount is called from onStart, so triggering the flow emits it
        advanceUntilIdle()
        assertEquals(testCount, callbackInvokedWith)
        job.cancelAndJoin()
        coVerify(exactly = 1) { countRepository.getCount() }
    }

    @Test
    fun `update emits updated count and sets alarm`() = runTest {
        val startCount = 10
        val updatedCount = 15
        coEvery { countRepository.updateCount(updatedCount) } returns updatedCount
        // We don't care what getCount returns in this test
        coEvery { countRepository.getCount() } returns startCount
        var callbackValues = mutableListOf<Int>()
        val job = launch {
            updateSmileCount.setup {
                callbackValues.add(it)
                if (callbackValues.size == 2) {
                    cancel()
                }
            }
        }
        // Trigger update (after onStart/getCount is triggered)
        advanceUntilIdle()
        updateSmileCount.update(updatedCount)
        advanceUntilIdle()
        assertEquals(listOf(startCount, updatedCount), callbackValues)
        verify(exactly = 1) { smileManager.setAlarmPerDay(updatedCount) }
        coVerify(exactly = 1) { countRepository.updateCount(updatedCount) }
        job.cancelAndJoin()
    }

    @Test
    fun `getCount can be called directly and emits new value`() = runTest {
        val initCount = 5
        val secondCount = 77
        coEvery { countRepository.getCount() } returnsMany listOf(initCount, secondCount)
        var callbackValues = mutableListOf<Int>()
        val job = launch {
            updateSmileCount.setup {
                callbackValues.add(it)
                // Don't cancel: we want to collect both emissions
            }
        }
        advanceUntilIdle()
        updateSmileCount.getCount()
        advanceUntilIdle()
        assertEquals(listOf(initCount, secondCount), callbackValues)
        job.cancelAndJoin()
        coVerify(exactly = 2) { countRepository.getCount() }
    }
}