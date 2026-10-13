package com.onebingwa.app.successpatterns.infrastructure.adapters.outbound.api

import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternConfigSource
import com.onebingwa.app.successpatterns.application.ports.outbound.SuccessPatternFetchResult
import com.onebingwa.app.successpatterns.infrastructure.mapper.toDomain
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiSuccessPatternConfigSource @Inject constructor(
    private val apiService: ApiService,
) : SuccessPatternConfigSource {
    override suspend fun fetch(ifNoneMatch: String?): SuccessPatternFetchResult {
        val response = apiService.getSuccessPatterns(ifNoneMatch = ifNoneMatch)

        if (response.code() == HTTP_NOT_MODIFIED) {
            return SuccessPatternFetchResult.NotModified
        }

        if (!response.isSuccessful) {
            val message =
                response.errorBody()?.toApiError()?.message ?: "Failed to fetch success patterns"
            throw Exception(message)
        }

        val body = response.body()?.data ?: throw Exception("Empty Response: ID12212")
        return SuccessPatternFetchResult.Updated(
            config = body.toDomain(),
            etag = response.headers()["ETag"]?.takeIf { it.isNotBlank() },
        )
    }

    private companion object {
        const val HTTP_NOT_MODIFIED = 304
    }
}
