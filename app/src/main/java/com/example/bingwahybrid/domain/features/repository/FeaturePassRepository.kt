package com.example.bingwahybrid.domain.features.repository

import com.example.bingwahybrid.domain.features.model.FeaturePass

interface FeaturePassRepository {
    suspend fun getPassesForFeatureId(featureId: String): List<FeaturePass>
}