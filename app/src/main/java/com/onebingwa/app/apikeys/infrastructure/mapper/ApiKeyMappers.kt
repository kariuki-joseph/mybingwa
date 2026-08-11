package com.onebingwa.app.apikeys.infrastructure.mapper

import com.onebingwa.app.apikeys.domain.model.ApiKey
import com.onebingwa.app.apikeys.domain.model.CreatedApiKey
import com.onebingwa.app.apikeys.infrastructure.dto.ApiKeyResponseDto
import com.onebingwa.app.apikeys.infrastructure.dto.CreatedApiKeyResponseDto

fun ApiKeyResponseDto.toDomain(): ApiKey = ApiKey(
    id = id,
    name = name,
    keyPrefix = keyPrefix,
    scopes = scopes,
    lastUsedAt = lastUsedAt,
    expiresAt = expiresAt,
)

fun CreatedApiKeyResponseDto.toDomain(): CreatedApiKey = CreatedApiKey(
    apiKey = ApiKey(
        id = id,
        name = name,
        keyPrefix = keyPrefix,
        scopes = scopes,
        lastUsedAt = lastUsedAt,
        expiresAt = expiresAt,
    ),
    key = key,
)
