package com.example.bingwahybrid.data.auth.response

import com.google.gson.annotations.SerializedName

data class SignInResponse(
    val agent: ApiAgent,
    val token: String,
    val refreshToken: String,
)

data class ApiAgent(
    @SerializedName("_id")
    val userId: String,
    val name: String,
    val phone: String,
    val email: String,
    val role: String,
    val isActive: Boolean,
    val isVerified: Boolean,
    val isSuspended: Boolean,
)