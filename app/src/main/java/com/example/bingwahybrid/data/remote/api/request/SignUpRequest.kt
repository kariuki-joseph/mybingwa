package com.example.bingwahybrid.data.remote.api.request

data class SignUpRequest(
    val name: String,
    val email: String,
    val phone: String,
    val pin: String,
)