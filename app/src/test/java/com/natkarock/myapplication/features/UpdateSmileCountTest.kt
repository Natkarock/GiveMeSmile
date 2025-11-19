package com.natkarock.myapplication.features

import com.natkarock.myapplication.frameworks.smileAlarm.SmileManager
import com.natkarock.myapplication.repository.CountRepository
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateSmileCountTest {
    private lateinit var countRepository: CountRepository
    private lateinit var smileManager: SmileManager
    private lateinit var updateSmileCount: UpdateSmileCount

    @Before
    fun setUp() {
        countRepository = mockk()
        smileManager = mockk(relaxUnitFun = true)
        updateSmileCount = UpdateSmileCount(countRepository, smileManager)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `update should call repository and manager, then emit count`() = runTest {
        val testCount = 5
        val expectedUpdated = 13
        coEvery { countRepository.updateCount(testCount) } returns expectedUpdated
        coEvery { smileManager.setAlarmPerDay(testCount) } just Runs
        var actual: Int? = null
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            updateSmileCount.setup { actual = it }
        }
        updateSmileCount.update(testCount)
        // Slightly yield to allow emission in test
        testScheduler.advanceUntilIdle()
        assertEquals(expectedUpdated, actual)
        coVerify { countRepository.updateCount(testCount) }
        coVerify { smileManager.setAlarmPerDay(testCount) }
        job.cancel()
    }

    @Test
    fun `getCount emits value from repository`() = runTest {
        val repoCount = 42
        coEvery { countRepository.getCount() } returns repoCount
        var actual: Int? = null
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            updateSmileCount.setup { actual = it }
        }
        updateSmileCount.getCount()
        testScheduler.advanceUntilIdle()
        assertEquals(repoCount, actual)
        job.cancel()
    }

    @Test
    fun `setup emits start value from repository`() = runTest {
        val startCount = 101
        coEvery { countRepository.getCount() } returns startCount
        var received: Int? = null
        val job = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            updateSmileCount.setup { received = it }
        }
        testScheduler.advanceUntilIdle()
        assertEquals(startCount, received)
        job.cancel()
    }
}
