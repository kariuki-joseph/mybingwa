package com.example.bingwahybrid.data.features.repository

import com.example.bingwahybrid.data.mappers.toApiError
import com.example.bingwahybrid.data.features.mappers.toDomain
import com.example.bingwahybrid.data.remote.api.ApiService
import com.example.bingwahybrid.domain.features.repository.FeatureRepository
import javax.inject.Inject

class FeatureRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
) : FeatureRepository {
    override suspend fun getFeatureByCode(code: String) = try {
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
}