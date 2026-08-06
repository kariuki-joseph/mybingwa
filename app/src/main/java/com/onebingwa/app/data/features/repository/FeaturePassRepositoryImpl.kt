package com.onebingwa.app.data.features.repository

import com.onebingwa.app.data.mappers.toApiError
import com.onebingwa.app.data.features.mappers.toDomain
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.domain.features.model.FeaturePass
import com.onebingwa.app.domain.features.repository.FeaturePassRepository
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