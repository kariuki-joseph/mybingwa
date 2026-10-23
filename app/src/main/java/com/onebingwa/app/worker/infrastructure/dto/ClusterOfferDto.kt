package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.proguard.KeepApiModel
import com.onebingwa.app.offers.infrastructure.response.ApiOfferStep

@KeepApiModel
data class ClusterOfferSettingsDto(
    @SerializedName("ussd_timeout_seconds")
    val ussdTimeoutSeconds: Double? = null,
)

@KeepApiModel
data class ClusterOfferDto(
    val id: String = "",
    @SerializedName("ussd_code")
    val ussdCode: String = "",
    val code: String? = null,
    val version: Int = 0,
    val settings: ClusterOfferSettingsDto? = null,
    val steps: List<ApiOfferStep> = emptyList(),
)
