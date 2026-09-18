package com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.api

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.infrastructure.mapper.toDomain
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiSuccessPatternConfigSource @Inject constructor(
    private val apiService: ApiService,
) : SuccessPatternConfigSource {
    override suspend fun fetch(): SuccessPatternConfig {
        val response = apiService.getSuccessPatterns()

        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Failed to fetch success patterns"
            throw Exception(message)
        }

        val body = response.body()?.data ?: throw Exception("Empty Response: ID12212")
        return body.toDomain()
    }
}