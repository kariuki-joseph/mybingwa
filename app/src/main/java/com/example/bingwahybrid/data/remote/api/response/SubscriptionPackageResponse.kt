package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class SubscriptionPackageResponse(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val amount: Int,
    val description: String,
    val limit: Double,
    val type: SubscriptionType,
    val updatedAt: String
)