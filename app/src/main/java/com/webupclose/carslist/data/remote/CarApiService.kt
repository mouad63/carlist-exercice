package com.webupclose.carslist.data.remote

import com.webupclose.carslist.data.model.CarResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface CarApiService {

    @GET("?")
    suspend fun getModels(
        @Query("cmd") cmd: String = "getModels",
        @Query("make") make: String = "ford"
    ): CarResponseDto
}