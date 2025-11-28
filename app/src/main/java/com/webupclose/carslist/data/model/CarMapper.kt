package com.webupclose.carslist.data.model

import com.webupclose.carslist.domain.model.CarModel

fun CarModelDto.toDomain(): CarModel {
    return CarModel(
        name = model_name,
        make = model_make_id
    )
}