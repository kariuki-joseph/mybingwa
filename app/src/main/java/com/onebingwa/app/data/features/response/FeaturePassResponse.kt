package com.onebingwa.app.data.features.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.onebingwa.app.domain.enums.SubscriptionType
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