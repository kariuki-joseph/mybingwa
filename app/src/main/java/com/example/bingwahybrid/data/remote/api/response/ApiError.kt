package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class ApiError(
    val success: Boolean,
    val message: String,
)