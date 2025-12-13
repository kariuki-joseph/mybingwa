package com.example.bingwahybrid.domain.auth.models

data class AuthToken(
    val accessToken: String,
    val refreshToken: String
)