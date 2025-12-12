package com.example.bingwahybrid.data.auth.requests

data class RefreshAccessTokenRequest(
    val refreshToken: String,
    val deviceId: String,
    val userAgent: String
)