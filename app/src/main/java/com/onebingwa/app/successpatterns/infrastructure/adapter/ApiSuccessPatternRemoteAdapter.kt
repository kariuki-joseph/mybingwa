package com.onebingwa.app.successpatterns.infrastructure.adapter

import android.util.Log
import com.onebingwa.app.data.remote.api.mapper.toApiError
import com.onebingwa.app.data.remote.api.ApiService
import com.onebingwa.app.successpatterns.domain.model.SuccessPatternConfig
import com.onebingwa.app.successpatterns.domain.port.outbound.SuccessPatternRemotePort
import com.onebingwa.app.successpatterns.infrastructure.mapper.toDomain
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SuccessPatternRemote"

@Singleton
class ApiSuccessPatternRemoteAdapter @Inject constructor(
    private val apiService: ApiService,
) : SuccessPatternRemotePort {
    override suspend fun fetchConfig(): SuccessPatternConfig {
        val response = apiService.getSuccessPatterns()
        if (!response.isSuccessful) {
            val message = response.errorBody()?.toApiError()?.message
                ?: "Failed to fetch success patterns"
            throw Exception(message)
        }
        val body = response.body()?.data
            ?: throw Exception("Success patterns response was empty")
        Log.i(TAG, "Fetched success patterns version=${body.version} count=${body.patterns.size}")
        return body.toDomain()
    }
}
