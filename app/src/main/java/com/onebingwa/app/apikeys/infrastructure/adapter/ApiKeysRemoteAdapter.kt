package com.onebingwa.app.apikeys.infrastructure.adapter

import com.onebingwa.app.apikeys.domain.model.ApiKey
import com.onebingwa.app.apikeys.domain.model.CreatedApiKey
import com.onebingwa.app.apikeys.domain.port.outbound.ApiKeysRemotePort
import com.onebingwa.app.apikeys.infrastructure.UserFacingErrors
import com.onebingwa.app.apikeys.infrastructure.dto.CreateApiKeyRequestDto
import com.onebingwa.app.apikeys.infrastructure.dto.UpdateApiKeyRequestDto
import com.onebingwa.app.apikeys.infrastructure.mapper.toDomain
import com.onebingwa.app.data.mappers.toApiError
import com.onebingwa.app.data.remote.api.ApiService
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiKeysRemoteAdapter @Inject constructor(
    private val apiService: ApiService,
) : ApiKeysRemotePort {

    override suspend fun list(): List<ApiKey> {
        val response = apiService.listApiKeys()
        if (!response.isSuccessful) {
            throw Exception(
                UserFacingErrors.of(
                    response.errorBody()?.toApiError()?.message,
                    "Could not load API keys",
                ),
            )
        }
        return response.body()?.data?.map { it.toDomain() }.orEmpty()
    }

    override suspend fun create(
        name: String,
        scopes: List<String>,
        expiresAt: String?,
    ): CreatedApiKey {
        val response = apiService.createApiKey(
            CreateApiKeyRequestDto(
                name = name,
                scopes = scopes,
                expiresAt = expiresAt,
            ),
        )
        if (!response.isSuccessful) {
            throw Exception(
                UserFacingErrors.of(
                    response.errorBody()?.toApiError()?.message,
                    "Could not create API key",
                ),
            )
        }
        return response.body()?.data?.toDomain()
            ?: throw Exception("Could not create API key")
    }

    override suspend fun update(
        id: String,
        name: String?,
        scopes: List<String>?,
    ): ApiKey {
        val response = apiService.updateApiKey(
            id = id,
            request = UpdateApiKeyRequestDto(
                name = name,
                scopes = scopes,
            ),
        )
        if (!response.isSuccessful) {
            throw Exception(
                UserFacingErrors.of(
                    response.errorBody()?.toApiError()?.message,
                    "Could not update API key",
                ),
            )
        }
        return response.body()?.data?.toDomain()
            ?: throw Exception("Could not update API key")
    }

    override suspend fun revoke(id: String) {
        val response = apiService.revokeApiKey(id)
        if (!response.isSuccessful) {
            throw Exception(
                UserFacingErrors.of(
                    response.errorBody()?.toApiError()?.message,
                    "Could not revoke API key",
                ),
            )
        }
    }
}
