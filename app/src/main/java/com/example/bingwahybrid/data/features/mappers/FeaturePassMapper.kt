package com.example.bingwahybrid.data.features.mappers

import com.example.bingwahybrid.data.features.response.FeaturePassResponse
import com.example.bingwahybrid.domain.features.model.FeaturePass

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
