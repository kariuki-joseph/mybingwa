package com.onebingwa.app.apikeys.domain.port.inbound

import com.onebingwa.app.apikeys.domain.model.ApiKey
import com.onebingwa.app.apikeys.domain.model.CreatedApiKey

interface ApiKeysPort {
    suspend fun listKeys(): List<ApiKey>

    suspend fun createKey(
        name: String,
        scopes: List<String>,
        expiresAt: String? = null,
    ): CreatedApiKey

    suspend fun updateKey(
        id: String,
        name: String? = null,
        scopes: List<String>? = null,
    ): ApiKey

    suspend fun revokeKey(id: String)
}
