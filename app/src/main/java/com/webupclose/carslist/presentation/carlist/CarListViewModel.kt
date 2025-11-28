package com.webupclose.carslist.presentation.carlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webupclose.carslist.domain.usecase.GetCarModelsUseCase
import com.webupclose.carslist.domain.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class CarListViewModel @Inject constructor(
    private val getCars: GetCarModelsUseCase
) : ViewModel() {

    // 1. UI State: Holds the data/error/loading status for the main content
    private val _uiState = MutableStateFlow<CarListUiState>(CarListUiState.Loading)
    val uiState: StateFlow<CarListUiState> = _uiState.asStateFlow()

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
            if (isPullToRefresh) {
                _isRefreshing.value = true
            } else {
                _uiState.value = CarListUiState.Loading
            }

            // Switch to IO dispatcher for network/database operations
            val result = withContext(Dispatchers.IO) {
                getCars()
            }

            // Back on Main dispatcher automatically, safe to update UI state
            when (result) {
                is Resource.Success -> _uiState.value = CarListUiState.Success(result.data)
                is Resource.Error -> _uiState.value = CarListUiState.Error(result.message)
                is Resource.Loading -> {} // Usually handled by initial state
            }

            _isRefreshing.value = false
        }
    }
}