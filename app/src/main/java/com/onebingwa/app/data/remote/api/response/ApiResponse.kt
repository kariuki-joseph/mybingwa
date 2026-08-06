package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class ApiResponse<T>(
    val success: Boolean,
    val msg: String?,
    val data: T?
)