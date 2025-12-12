package com.example.bingwahybrid.data.auth.requests

data class SignUpRequest(
    val name: String,
    val email: String,
    val phone: String,
    val pin: String,
)