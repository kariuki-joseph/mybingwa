package com.example.bingwahybrid.data.features.response

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.example.bingwahybrid.domain.enums.SubscriptionType
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class FeaturePassResponse(
    @SerializedName("_id")
    val id: String,
    val name: String,
    val description: String,
    val limit: Double,
    val price: Int,
    val type: SubscriptionType,
    val isActive: Boolean
)