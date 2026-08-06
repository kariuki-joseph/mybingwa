package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class AdminPhoneResponse(
    @SerializedName("_id")
    val id: String,
    val phone: String,
    val useCase: String,
    val isActive: Boolean = false
)
