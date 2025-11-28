package com.webupclose.carslist.data.model

data class CarModelDto(
    val model_name: String,
    val model_make_id: String
)

data class CarResponseDto(
    val Models: List<CarModelDto>
)