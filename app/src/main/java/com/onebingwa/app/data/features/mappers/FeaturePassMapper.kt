package com.onebingwa.app.data.features.mappers

import com.onebingwa.app.data.features.response.FeaturePassResponse
import com.onebingwa.app.domain.features.model.FeaturePass

fun FeaturePassResponse.toDomain(): FeaturePass {
    return FeaturePass(
        id = id,
        name = name,
        description = description,
        limit = limit,
        price = price,
        type = type,
        isActive = isActive
    )
}
