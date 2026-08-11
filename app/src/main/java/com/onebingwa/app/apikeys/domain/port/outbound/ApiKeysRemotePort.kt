package com.onebingwa.app.apikeys.domain.port.outbound

import com.onebingwa.app.apikeys.domain.model.ApiKey
import com.onebingwa.app.apikeys.domain.model.CreatedApiKey

interface ApiKeysRemotePort {
    suspend fun list(): List<ApiKey>

    suspend fun create(
        name: String,
        scopes: List<String>,
        expiresAt: String?,
    ): CreatedApiKey

    suspend fun update(
        id: String,
        name: String?,
        scopes: List<String>?,
    ): ApiKey

    suspend fun revoke(id: String)
}
