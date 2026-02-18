package com.example.bingwahybrid.data.auth.requests

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class SignUpRequest(
    val name: String,
    val email: String,
    val phone: String,
    val pin: String,
)