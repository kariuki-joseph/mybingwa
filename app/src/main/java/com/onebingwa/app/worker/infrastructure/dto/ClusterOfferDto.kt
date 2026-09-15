package com.onebingwa.app.worker.infrastructure.dto

import com.google.gson.annotations.SerializedName
import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.offers.infrastructure.response.ApiOfferStep

@KeepApiModel
data class ClusterOfferDto(
    val id: String = "",
    @SerializedName("ussd_code")
    val ussdCode: String = "",
    val code: String? = null,
    val version: Int = 0,
    val steps: List<ApiOfferStep> = emptyList(),
)
