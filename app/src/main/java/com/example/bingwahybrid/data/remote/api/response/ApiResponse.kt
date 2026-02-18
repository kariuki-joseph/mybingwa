package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class ApiResponse<T>(
    val success: Boolean,
    val msg: String?,
    val data: T?
)