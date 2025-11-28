package com.webupclose.carslist.domain.usecase

import com.webupclose.carslist.domain.model.CarModel
import com.webupclose.carslist.domain.repository.CarRepository
import com.webupclose.carslist.domain.utils.Resource
import javax.inject.Inject

class GetCarModelsUseCase @Inject constructor(
    private val repo: CarRepository
) {
    suspend operator fun invoke(): Resource<List<CarModel>> {
        return repo.getCarModels()
    }
}
