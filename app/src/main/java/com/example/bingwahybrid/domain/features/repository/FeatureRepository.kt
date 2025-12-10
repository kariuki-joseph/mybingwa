package com.example.bingwahybrid.domain.features.repository

import com.example.bingwahybrid.domain.features.model.Feature

interface FeatureRepository {
    suspend fun getFeatureByCode(code: String): Feature?
}