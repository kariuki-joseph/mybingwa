package com.onebingwa.app.data.features.mappers

import com.onebingwa.app.data.features.response.FeatureResponse
import com.onebingwa.app.domain.features.model.Feature

fun FeatureResponse.toDomain(): Feature {
    return Feature(
        id = id,
        code = code,
        name = name,
        description = description,
        requiresPurchase = requiresPurchase,
        isActive = isActive
    )
}