package com.onebingwa.app.offers.infrastructure.dto

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class StoredOfferDto(
    val id: String,
    val namespace: String,
    val ussdCode: String,
    val code: String,
    val version: Int = 0,
    val steps: List<StoredOfferStepDto> = emptyList(),
    val autoRetry: Boolean = true,
    val numberOfRetries: Int = 2,
)

@KeepApiModel
data class StoredOfferStepDto(
    val type: String,
    val pattern: String? = null,
    val inputMode: String? = null,
    val inputValue: String? = null,
    val inputKey: String? = null,
)
