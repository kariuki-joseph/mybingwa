package com.example.bingwahybrid.domain.auth.models

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class AuthDetails(
    val agent: Agent,
    val token: String,
    val refreshToken: String,
)