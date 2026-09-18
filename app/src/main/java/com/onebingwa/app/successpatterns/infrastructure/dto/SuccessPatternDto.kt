package com.onebingwa.app.successpatterns.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class SuccessPatternConfigDto(
    val version: Int,
    val patterns: List<SuccessPatternItemDto> = emptyList(),
)

@KeepApiModel
data class SuccessPatternItemDto(
    val id: String,
    val regex: String,
    val enabled: Boolean,
    val priority: Int,
    @SerializedName("offer_codes")
    val offerCodes: List<String>? = null,
)