package com.example.bingwahybrid.data.features.repository

import com.example.bingwahybrid.data.local.preferences.SecurePreferencesManager
import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.features.mappers.toDomain
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.features.model.Feature
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import javax.inject.Singleton

private const val FEATURES_CACHE_KEY = "features_cache"

@Singleton
class FeatureRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val securePrefs: SecurePreferencesManager,
    private val gson: Gson,
) : FeatureRepository {

    private val featuresCache: MutableMap<String, Feature> = mutableMapOf()

    init {
        loadFeaturesFromCache()
    }

    override suspend fun fetchAllFeatures() = try {
        val response = apiService.getAllFeatures()

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.toApiError()?.message
                    ?: "Error fetching features"
            )
        }

        response.body()?.data?.map { it.toDomain() } ?: emptyList()
    } catch (e: Exception) {
        throw e
    }

    override suspend fun fetchFeatureByCode(code: String) = try {
        val response = apiService.getFeatureByCode(code)

        if (!response.isSuccessful) {
            throw Exception(
                response.errorBody()?.toApiError()?.message
                    ?: "Error fetching feature with the given code"
            )
        }

        response.body()?.data?.toDomain()
    } catch (e: Exception) {
        throw e
    }

    override fun getFeatureByCode(code: String): Feature? {
        return featuresCache[code]
    }

    override suspend fun saveFeatures(features: List<Feature>) {
        try {
            features.forEach { feature ->
                featuresCache[feature.code] = feature
            }
            val json = gson.toJson(featuresCache)
            securePrefs.putString(FEATURES_CACHE_KEY, json)
        } catch (e: Exception) {
            android.util.Log.e("FeatureRepositoryImpl", "Failed to save features to cache: ${e.message}", e)
        }
    }

    private fun loadFeaturesFromCache() {
        try {
            val json = securePrefs.getString(FEATURES_CACHE_KEY)
            if (json.isNullOrBlank()) {
                featuresCache.clear()
                return
            }

            val type = object : TypeToken<Map<String, Feature>>() {}.type
            val cachedFeatures: Map<String, Feature> = gson.fromJson(json, type) ?: emptyMap()
            featuresCache.clear()
            featuresCache.putAll(cachedFeatures)
        } catch (e: Exception) {
            featuresCache.clear()
            android.util.Log.e("FeatureRepositoryImpl", "Failed to load features from cache: ${e.message}", e)
        }
    }
}