package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class ActiveSubscriptionResponse(
    @SerializedName("id")
    val subscriptionId: String?,
    val expiryTime: Long,
)
