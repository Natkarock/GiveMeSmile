package com.natkarock.myapplication.views.counter

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.natkarock.myapplication.features.UpdateSmileCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class CounterViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var updateSmileCount: UpdateSmileCount
    private lateinit var viewModel: CounterViewModel
    private val testDispatcher = StandardTestDispatcher(TestCoroutineScheduler())
    private lateinit var testScope: TestScope

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        updateSmileCount = mock()
        // Stub setup to immediately invoke the callback with an initial value if needed
        whenever(updateSmileCount.setup(any())).thenAnswer { invocation ->
            val callback = invocation.getArgument<(Int) -> Unit>(0)
            callback(0)
        }
        viewModel = CounterViewModel(updateSmileCount)
        testScope = TestScope(testDispatcher)
    }

    @Test
    fun `increment increases count by one`() = runTest {
        viewModel.count.value = 2
        viewModel.increment()
        testDispatcher.scheduler.advanceUntilIdle()
        // Result is delivered via postValue, so it affects the underlying LiveData
        assertEquals(3, viewModel.count.value)
    }

    @Test
    fun `decrement decreases count by one`() = runTest {
        viewModel.count.value = 2
        viewModel.decrement()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, viewModel.count.value)
    }

    @Test
    fun `decrement does not go below zero`() = runTest {
        viewModel.count.value = 0
        viewModel.decrement()
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, viewModel.count.value)
    }

    @Test
    fun `update invokes updateSmileCount update with current count and sets COMPLETE state`() = runTest {
        viewModel.count.value = 7
        val screenStateObserver = mock<Observer<CounterScreenState>>()
        viewModel.screenState.observeForever(screenStateObserver)
        viewModel.update()
        testDispatcher.scheduler.advanceUntilIdle()
        verify(updateSmileCount).update(7)
        verify(screenStateObserver).onChanged(CounterScreenState.COMPLETE)
        viewModel.screenState.removeObserver(screenStateObserver)
    }

    @Test
    fun `getCount invokes updateSmileCount getCount`() = runTest {
        viewModel.getCount()
        testDispatcher.scheduler.advanceUntilIdle()
        verify(updateSmileCount, atLeastOnce()).getCount()
    }

    @Test
    fun `init triggers setup and getCount`() = runTest {
        // setup in @Before already constructs the ViewModel
        verify(updateSmileCount).setup(any())
        verify(updateSmileCount).getCount()
    }
}
