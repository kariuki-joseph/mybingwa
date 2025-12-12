package com.example.bingwahybrid.domain.auth.models

data class AuthDetails(
    val agent: Agent,
    val token: String,
    val refreshToken: String,
)