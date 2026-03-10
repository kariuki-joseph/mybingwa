package com.example.bingwahybrid.domain.features.repository

import com.example.bingwahybrid.domain.features.model.Feature

interface FeatureRepository {
    suspend fun fetchAllFeatures(): List<Feature>
    suspend fun fetchFeatureByCode(code: String): Feature?
    fun getFeatureByCode(code: String): Feature?
    suspend fun saveFeatures(features: List<Feature>)
}