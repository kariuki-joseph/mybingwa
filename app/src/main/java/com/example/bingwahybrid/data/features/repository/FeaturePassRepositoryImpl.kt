package com.example.bingwahybrid.data.features.repository

import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.features.mappers.toDomain
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.features.model.FeaturePass
import com.example.bingwahybrid.domain.features.repository.FeaturePassRepository
import javax.inject.Inject

class FeaturePassRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
) : FeaturePassRepository {
    override suspend fun getPassesForFeatureId(featureId: String): List<FeaturePass> {
        try {
            val response = apiService.getPassesForFeatureId(featureId)

            if (!response.isSuccessful) {
                throw Exception(
                    response.errorBody().toApiError()?.message
                        ?: "Error fetching feature passes for feature ID: $featureId"
                )
            }

            return response.body()?.data?.map { it.toDomain() } ?: emptyList()
        } catch (e: Exception) {
            throw e
        }
    }
}