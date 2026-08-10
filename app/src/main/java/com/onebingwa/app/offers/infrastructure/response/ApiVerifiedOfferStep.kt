package com.onebingwa.app.offers.infrastructure.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class ApiVerifiedOfferStep(
    val type: String,
    val pattern: String? = null,
    @SerializedName("input_mode")
    val inputMode: String? = null,
    @SerializedName("input_value")
    val inputValue: String? = null,
    @SerializedName("input_key")
    val inputKey: String? = null,
)
