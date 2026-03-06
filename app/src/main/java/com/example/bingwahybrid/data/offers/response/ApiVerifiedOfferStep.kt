package com.example.bingwahybrid.data.offers.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class ApiVerifiedOfferStep(
    val type: String,
    val pattern: String? = null,
    val inputMode: String? = null,
    val inputValue: String? = null,
    val inputKey: String? = null
)
