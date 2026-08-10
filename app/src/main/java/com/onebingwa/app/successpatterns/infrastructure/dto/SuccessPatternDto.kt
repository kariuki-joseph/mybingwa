package com.onebingwa.app.successpatterns.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel

/**
 * Snake_case wire format for GET /api/v1/success-patterns `data`.
 */
@KeepApiModel
data class SuccessPatternConfigDto(
    val version: Int,
    @SerializedName("updated_at")
    val updatedAt: String,
    val patterns: List<SuccessPatternItemDto> = emptyList(),
)

@KeepApiModel
data class SuccessPatternItemDto(
    /** Server-generated UUID. */
    val id: String,
    val regex: String,
    val enabled: Boolean,
    val priority: Int,
    @SerializedName("offer_codes")
    val offerCodes: List<String>? = null,
)
