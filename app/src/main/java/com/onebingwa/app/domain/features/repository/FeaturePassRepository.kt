package com.onebingwa.app.domain.features.repository

import com.onebingwa.app.domain.features.model.FeaturePass

interface FeaturePassRepository {
    suspend fun getPassesForFeatureId(featureId: String): List<FeaturePass>
}