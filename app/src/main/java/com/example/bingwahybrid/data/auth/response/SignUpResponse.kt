package com.example.bingwahybrid.data.auth.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class SignUpResponse(
    val userId: String,
    val token: String,
)
