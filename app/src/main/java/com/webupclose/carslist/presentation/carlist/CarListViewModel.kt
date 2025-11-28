package com.webupclose.carslist.presentation.carlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webupclose.carslist.domain.usecase.GetCarModelsUseCase
import com.webupclose.carslist.domain.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class CarListViewModel @Inject constructor(
    private val getCars: GetCarModelsUseCase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO // inject dispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow<CarListUiState>(CarListUiState.Loading)
    val uiState: StateFlow<CarListUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadCars()
    }

    fun loadCars(isPullToRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isPullToRefresh) _isRefreshing.value = true
            else _uiState.value = CarListUiState.Loading

            val result = withContext(ioDispatcher) { getCars() }

            when (result) {
                is Resource.Success -> _uiState.value = CarListUiState.Success(result.data)
                is Resource.Error -> _uiState.value = CarListUiState.Error(result.message)
                else -> {}
            }

            _isRefreshing.value = false
        }
    }
}