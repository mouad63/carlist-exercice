package com.webupclose.carslist.presentation.carlist

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.webupclose.carslist.domain.model.CarModel
import com.webupclose.carslist.domain.usecase.GetCarModelsUseCase
import com.webupclose.carslist.domain.utils.Resource
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@ExperimentalCoroutinesApi
class CarListViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule() // for LiveData / StateFlow

    private val testDispatcher = StandardTestDispatcher()
    private val getCarModelsUseCase = mockk<GetCarModelsUseCase>()
    private lateinit var viewModel: CarListViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher) // override Main dispatcher
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadCars sets Success state when useCase returns data`() = runTest {
        // Arrange
        val mockData = listOf(
            CarModel(name = "Clio", make = "Renault"),
            CarModel(name = "Megane", make = "Renault")
        )
        coEvery { getCarModelsUseCase() } returns Resource.Success(mockData)

        viewModel = CarListViewModel(getCarModelsUseCase, testDispatcher)

        // Act
        viewModel.loadCars()
        testDispatcher.scheduler.advanceUntilIdle() // force coroutine to complete

        // Assert
        val state = viewModel.uiState.value
        assert(state is CarListUiState.Success)
        val successState = state as CarListUiState.Success
        assertEquals(mockData, successState.list)
    }

    @Test
    fun `loadCars sets Error state when useCase returns error`() = runTest {
        val errorMessage = "Network Error"
        coEvery { getCarModelsUseCase() } returns Resource.Error(errorMessage)

        viewModel = CarListViewModel(getCarModelsUseCase, testDispatcher)

        viewModel.loadCars()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assert(state is CarListUiState.Error)
        val errorState = state as CarListUiState.Error
        assertEquals(errorMessage, errorState.message)
    }

    @Test
    fun `initial state is Loading`() = runTest {
        coEvery { getCarModelsUseCase() } returns Resource.Success(emptyList())

        viewModel = CarListViewModel(getCarModelsUseCase, testDispatcher)

        val state = viewModel.uiState.value
        assert(state is CarListUiState.Loading)
    }
}