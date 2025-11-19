package com.natkarock.myapplication.views.counter

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.natkarock.myapplication.features.UpdateSmileCount
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CounterViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val testScheduler = TestCoroutineScheduler()
    private val dispatcher = StandardTestDispatcher(testScheduler)
    private val testScope = TestScope(dispatcher)

    private lateinit var updateSmileCount: UpdateSmileCount
    private lateinit var viewModel: CounterViewModel

    @Before
    fun setup() {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
        updateSmileCount = mock(UpdateSmileCount::class.java)
        // setup блокирует корутины, поэтому просто эмулируем выполнение setup и getCount
        whenever(updateSmileCount.setup(any())).thenAnswer {}
        whenever(updateSmileCount.getCount()).thenAnswer {}
        viewModel = CounterViewModel(updateSmileCount)
    }

    @After
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    @Test
    fun `increment increases count by 1`() {
        viewModel.count.value = 5
        viewModel.increment()
        testScope.runCurrent()
        assertEquals(6, viewModel.count.value)
    }

    @Test
    fun `decrement decreases count by 1 when value is greater than 0`() {
        viewModel.count.value = 5
        viewModel.decrement()
        testScope.runCurrent()
        assertEquals(4, viewModel.count.value)
    }

    @Test
    fun `decrement does not go below zero`() {
        viewModel.count.value = 0
        viewModel.decrement()
        testScope.runCurrent()
        // remains zero, not negative
        assertEquals(0, viewModel.count.value)
    }

    @Test
    fun `update calls updateSmileCount update and sets screen state COMPLETE`() {
        viewModel.count.value = 10
        viewModel.update()
        testScope.runCurrent()
        verify(updateSmileCount).update(10)
        assertEquals(CounterScreenState.COMPLETE, viewModel.screenState.value)
    }

    @Test
    fun `getCount calls updateSmileCount getCount`() {
        viewModel.getCount()
        testScope.runCurrent()
        verify(updateSmileCount, atLeastOnce()).getCount()
    }

    @Test
    fun `setup gets called in init`() {
        val callbackCaptor = argumentCaptor<(Int) -> Unit>()
        // We recreate VM to force init
        verify(updateSmileCount).setup(callbackCaptor.capture())
    }
}
