package com.webupclose.carslist

import com.webupclose.carslist.data.repository.CarRepositoryImpl

import com.webupclose.carslist.data.model.CarModelDto
import com.webupclose.carslist.data.model.CarResponseDto
import com.webupclose.carslist.data.model.toDomain
import com.webupclose.carslist.data.remote.CarApiService
import com.webupclose.carslist.domain.model.CarModel
import com.webupclose.carslist.domain.utils.Resource
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@ExperimentalCoroutinesApi
class CarRepositoryImplTest {

    private val api = mockk<CarApiService>()
    private lateinit var repository: CarRepositoryImpl

    @Before
    fun setup() {
        repository = CarRepositoryImpl(api)
    }

    @Test
    fun `getCarModels returns Success when API returns data`() = runTest {
        // GIVEN
        val carDtos = listOf(
            CarModelDto(model_name = "Clio", model_make_id = "Renault"),
            CarModelDto(model_name = "Megane", model_make_id = "Renault")
        )
        val response = CarResponseDto(Models = carDtos)
        coEvery { api.getModels() } returns response

        // WHEN
        val result = repository.getCarModels()

        // THEN
        val expected = carDtos.map { it.toDomain() }
        assert(result is Resource.Success)
        assertEquals(expected, (result as Resource.Success).data)
    }

    @Test
    fun `getCarModels returns Error when API throws exception`() = runTest {
        // GIVEN
        val errorMessage = "Network error"
        coEvery { api.getModels() } throws Exception(errorMessage)

        // WHEN
        val result = repository.getCarModels()

        // THEN
        assert(result is Resource.Error)
        assertEquals(errorMessage, (result as Resource.Error).message)
    }
}
