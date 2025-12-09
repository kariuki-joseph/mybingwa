package com.example.bingwahybrid.data.features.mappers

import com.example.bingwahybrid.data.features.response.FeatureResponse
import com.example.bingwahybrid.domain.features.model.Feature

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