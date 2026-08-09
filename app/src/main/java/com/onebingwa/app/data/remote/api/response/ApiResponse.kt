package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class ApiResponse<T>(
    val success: Boolean,
    @SerializedName(value = "message", alternate = ["msg"])
    val message: String?,
    val data: T?,
)
