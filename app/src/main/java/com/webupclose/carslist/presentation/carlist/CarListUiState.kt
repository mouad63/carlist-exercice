package com.webupclose.carslist.presentation.carlist

import com.webupclose.carslist.domain.model.CarModel

sealed class CarListUiState {
    object Loading : CarListUiState()
    data class Success(val list: List<CarModel>) : CarListUiState()
    data class Error(val message: String?) : CarListUiState()
}