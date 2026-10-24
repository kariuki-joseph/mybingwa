package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class ApiError(
    val success: Boolean,
    val message: String,
)