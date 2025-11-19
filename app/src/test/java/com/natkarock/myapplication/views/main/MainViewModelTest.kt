package com.natkarock.myapplication.views.main

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Observer
import com.natkarock.myapplication.repository.CountRepository
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations

class MainViewModelTest {
    
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    lateinit var countRepository: CountRepository

    @Mock
    lateinit var observer: Observer<MainScreenState>

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun `screenState is TO_CAMERA when countRepository returns count greater than 0`() {
        // arrange
        Mockito.`when`(countRepository.getCount()).thenReturn(5)
        val viewModel = MainViewModel(countRepository)

        // act
        viewModel.screenState.observeForever(observer)
        val value = viewModel.screenState.value

        // assert
        assertEquals(MainScreenState.TO_CAMERA, value)
    }

    @Test
    fun `screenState is TO_COUNTER when countRepository returns count 0`() {
        // arrange
        Mockito.`when`(countRepository.getCount()).thenReturn(0)
        val viewModel = MainViewModel(countRepository)

        // act
        viewModel.screenState.observeForever(observer)
        val value = viewModel.screenState.value

        // assert
        assertEquals(MainScreenState.TO_COUNTER, value)
    }

    @Test
    fun `screenState is TO_COUNTER when countRepository returns count less than 0`() {
        // arrange
        Mockito.`when`(countRepository.getCount()).thenReturn(-3)
        val viewModel = MainViewModel(countRepository)
        
        // act
        viewModel.screenState.observeForever(observer)
        val value = viewModel.screenState.value

        // assert
        assertEquals(MainScreenState.TO_COUNTER, value)
    }
}