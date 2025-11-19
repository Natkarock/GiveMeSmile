package com.natkarock.myapplication.views.main

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.natkarock.myapplication.repository.CountRepository
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.verify
import org.mockito.kotlin.argumentCaptor

class MainViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule() // Позволяет LiveData постить значения синхронно

    @Test
    fun `screenState is TO_CAMERA when count is greater than 0`() {
        val mockRepo = mock<CountRepository>()
        whenever(mockRepo.getCount()).thenReturn(5)

        val viewModel = MainViewModel(mockRepo)
        val observer = mock<Observer<MainScreenState>>()
        viewModel.screenState.observeForever(observer)

        val captor = argumentCaptor<MainScreenState>()
        verify(observer).onChanged(captor.capture())
        assertEquals(MainScreenState.TO_CAMERA, captor.firstValue)

        viewModel.screenState.removeObserver(observer)
    }

    @Test
    fun `screenState is TO_COUNTER when count is 0`() {
        val mockRepo = mock<CountRepository>()
        whenever(mockRepo.getCount()).thenReturn(0)

        val viewModel = MainViewModel(mockRepo)
        val observer = mock<Observer<MainScreenState>>()
        viewModel.screenState.observeForever(observer)

        val captor = argumentCaptor<MainScreenState>()
        verify(observer).onChanged(captor.capture())
        assertEquals(MainScreenState.TO_COUNTER, captor.firstValue)

        viewModel.screenState.removeObserver(observer)
    }
}
