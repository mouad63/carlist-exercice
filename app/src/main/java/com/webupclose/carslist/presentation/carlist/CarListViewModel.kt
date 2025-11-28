package com.webupclose.carslist.presentation.carlist

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webupclose.carslist.domain.usecase.GetCarModelsUseCase
import com.webupclose.carslist.domain.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CarListViewModel @Inject constructor(
    private val getCars: GetCarModelsUseCase
) : ViewModel() {

    // 1. UI State: Holds the data/error/loading status for the main content
    var uiState = mutableStateOf<CarListUiState>(CarListUiState.Loading)
        private set

    // 2. Refreshing State: Separately tracks if the data is currently being fetched (for the Pull-to-Refresh indicator)
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadCars()
    }

    /**
     * Loads the list of cars.
     * @param isPullToRefresh True if this call originated from a pull-to-refresh gesture.
     */
    fun loadCars(isPullToRefresh: Boolean = false) {
        viewModelScope.launch {

            // Set the appropriate loading state
            if (isPullToRefresh) {
                _isRefreshing.value = true
            } else {
                uiState.value = CarListUiState.Loading
            }

            when (val result = getCars()) {
                is Resource.Success -> {
                    uiState.value = CarListUiState.Success(result.data)
                }

                is Resource.Error -> {
                    // Update main UI state with the error
                    uiState.value = CarListUiState.Error(result.message)
                }

                is Resource.Loading -> {
                    // Resource.Loading is usually transient; handled by initial state setting above.
                    // No action needed here unless you want to log it.
                }
            }

            // Always stop the refreshing indicator when the request is complete (success or error)
            _isRefreshing.value = false
        }
    }
}