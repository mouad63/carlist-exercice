package com.webupclose.carslist.domain.repository

import com.webupclose.carslist.domain.model.CarModel
import com.webupclose.carslist.domain.utils.Resource

interface CarRepository {
    suspend fun getCarModels(): Resource<List<CarModel>>
}