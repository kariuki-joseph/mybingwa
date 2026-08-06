package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class ActiveSubscriptionResponse(
    @SerializedName("id")
    val subscriptionId: String?,
    val expiryTime: Long,
)
