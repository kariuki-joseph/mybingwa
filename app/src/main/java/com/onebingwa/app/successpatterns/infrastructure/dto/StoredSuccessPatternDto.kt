package com.onebingwa.app.successpatterns.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class StoredSuccessPatternConfigDto(
    val version: Int,
    val patterns: List<StoredSuccessPatternDto> = emptyList(),
)

@KeepApiModel
data class StoredSuccessPatternDto(
    val id: String? = null,
    val regex: String? = null,
    val enabled: Boolean? = null,
    val priority: Int? = null,
    @SerializedName(value = "offerCodes", alternate = ["offer_codes"])
    val offerCodes: List<String>? = null,
)
