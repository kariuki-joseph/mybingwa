package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class CommissionRateResponse(
    @SerializedName("_id") val id: String,
    val amount: Int,
    val rate: String,
    val updatedAt: String
)
