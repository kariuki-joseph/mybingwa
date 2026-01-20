package com.example.bingwahybrid.data.auth.requests

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class RefreshAccessTokenRequest(
    val refreshToken: String,
    val deviceId: String,
    val userAgent: String
)