package com.onebingwa.app.apikeys.infrastructure.adapter

import com.onebingwa.app.apikeys.domain.model.ApiKey
import com.onebingwa.app.apikeys.domain.model.CreatedApiKey
import com.onebingwa.app.apikeys.domain.port.inbound.ApiKeysPort
import com.onebingwa.app.apikeys.domain.port.outbound.ApiKeysRemotePort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiKeysAdapter @Inject constructor(
    private val remote: ApiKeysRemotePort,
) : ApiKeysPort {

    override suspend fun listKeys(): List<ApiKey> = remote.list()

    override suspend fun createKey(
        name: String,
        scopes: List<String>,
        expiresAt: String?,
    ): CreatedApiKey = remote.create(name = name.trim(), scopes = scopes, expiresAt = expiresAt)

    override suspend fun updateKey(
        id: String,
        name: String?,
        scopes: List<String>?,
    ): ApiKey = remote.update(
        id = id,
        name = name?.trim(),
        scopes = scopes,
    )

    override suspend fun revokeKey(id: String) = remote.revoke(id)
}
