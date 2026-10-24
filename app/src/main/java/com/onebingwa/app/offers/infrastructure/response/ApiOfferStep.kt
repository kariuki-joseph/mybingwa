package com.onebingwa.app.offers.infrastructure.response

import com.onebingwa.app.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class ApiOfferStep(
    val type: String,
    val pattern: String? = null,
    @SerializedName("input_mode")
    val inputMode: String? = null,
    @SerializedName("input_value")
    val inputValue: String? = null,
    @SerializedName("input_key")
    val inputKey: String? = null,
    /** Tolerant: missing/null → empty when mapped. */
    val tags: List<String>? = null,
)