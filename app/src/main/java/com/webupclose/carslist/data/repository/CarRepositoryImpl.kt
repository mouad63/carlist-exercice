package com.webupclose.carslist.data.repository



import com.webupclose.carslist.data.model.toDomain
import com.webupclose.carslist.data.remote.CarApiService
import com.webupclose.carslist.domain.model.CarModel
import com.webupclose.carslist.domain.repository.CarRepository
import com.webupclose.carslist.domain.utils.Resource
import javax.inject.Inject

class CarRepositoryImpl @Inject constructor(
    private val api: CarApiService
) : CarRepository {

    override suspend fun getCarModels(): Resource<List<CarModel>> {
        return try {
            val response = api.getModels()
            Resource.Success(response.Models.map { it.toDomain() })
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Erreur inconnue")
        }
    }
}
