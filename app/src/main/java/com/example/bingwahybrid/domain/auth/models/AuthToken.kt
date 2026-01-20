package com.example.bingwahybrid.domain.auth.models

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class AuthToken(
    val accessToken: String,
    val refreshToken: String
)