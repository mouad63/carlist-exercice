package com.webupclose.carslist

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.webupclose.carslist.domain.model.CarModel
import com.webupclose.carslist.domain.usecase.GetCarModelsUseCase
import com.webupclose.carslist.domain.utils.Resource
import com.webupclose.carslist.presentation.carlist.CarListUiState
import com.webupclose.carslist.presentation.carlist.CarListViewModel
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
    val instantTaskExecutorRule = InstantTaskExecutorRule() // pour LiveData/State

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: CarListViewModel
    private val getCarModelsUseCase = mockk<GetCarModelsUseCase>()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadCars sets Success state when useCase returns data`() = runTest {
        // GIVEN
        val mockData = listOf(
            CarModel(name = "Clio", make = "Renault"),
            CarModel(name = "Megane", make = "Renault")
        )
        coEvery { getCarModelsUseCase() } returns Resource.Success(mockData)

        viewModel = CarListViewModel(getCarModelsUseCase)

        // WHEN
        viewModel.loadCars()
        testDispatcher.scheduler.advanceUntilIdle() // force la coroutine à s'exécuter

        // THEN
        assert(viewModel.uiState.value is CarListUiState.Success)
        val successState = viewModel.uiState.value as CarListUiState.Success
        assertEquals(mockData, successState.list)
    }
    @Test
    fun `loadCars sets Error state when useCase returns error`() = runTest {
        // GIVEN
        val errorMessage = "Network Error"
        coEvery { getCarModelsUseCase() } returns Resource.Error(errorMessage)

        viewModel = CarListViewModel(getCarModelsUseCase)

        // WHEN
        viewModel.loadCars()
        testDispatcher.scheduler.advanceUntilIdle()

        // THEN
        assert(viewModel.uiState.value is CarListUiState.Error)
        val errorState = viewModel.uiState.value as CarListUiState.Error
        assertEquals(errorMessage, errorState.message)
    }

    @Test
    fun `initial state is Loading`() = runTest {
        // GIVEN
        coEvery { getCarModelsUseCase() } returns Resource.Success(emptyList())

        viewModel = CarListViewModel(getCarModelsUseCase)

        // THEN
        assert(viewModel.uiState.value is CarListUiState.Loading)
    }
}