package com.example.bingwahybrid.data.auth.response

data class RefreshAccessTokenResponse(
    val accessToken: String,
    val refreshToken: String,
)
