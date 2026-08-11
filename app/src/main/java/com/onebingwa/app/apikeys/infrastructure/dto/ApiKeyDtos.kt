package com.onebingwa.app.apikeys.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class ApiKeyResponseDto(
    val id: String,
    val name: String,
    @SerializedName("key_prefix")
    val keyPrefix: String,
    val scopes: List<String>,
    @SerializedName("last_used_at")
    val lastUsedAt: String? = null,
    @SerializedName("expires_at")
    val expiresAt: String? = null,
)

@KeepApiModel
data class CreatedApiKeyResponseDto(
    val id: String,
    val name: String,
    @SerializedName("key_prefix")
    val keyPrefix: String,
    val scopes: List<String>,
    @SerializedName("last_used_at")
    val lastUsedAt: String? = null,
    @SerializedName("expires_at")
    val expiresAt: String? = null,
    val key: String,
)

@KeepApiModel
data class CreateApiKeyRequestDto(
    val name: String,
    val scopes: List<String>,
    @SerializedName("expires_at")
    val expiresAt: String? = null,
)

@KeepApiModel
data class UpdateApiKeyRequestDto(
    val name: String? = null,
    val scopes: List<String>? = null,
    @SerializedName("expires_at")
    val expiresAt: String? = null,
)
