package com.onebingwa.app.offers.infrastructure.dto

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class StoredOfferDto(
    val id: String,
    val namespace: String,
    val ussdCode: String,
    val code: String,
    val version: Int = 0,
    val steps: List<StoredOfferStepDto> = emptyList(),
    /** Previous home of [StoredOfferSettingsDto.numberOfRetries]. Read once, then stored on settings. */
    val numberOfRetries: Int? = null,
    val settings: StoredOfferSettingsDto? = null,
)

@KeepApiModel
data class StoredOfferSettingsDto(
    val ussdTimeoutSeconds: Int? = null,
    val numberOfRetries: Int? = null,
)

@KeepApiModel
data class StoredOfferStepDto(
    val type: String,
    val pattern: String? = null,
    val inputMode: String? = null,
    val inputValue: String? = null,
    val inputKey: String? = null,
    val tags: List<String> = emptyList(),
)
