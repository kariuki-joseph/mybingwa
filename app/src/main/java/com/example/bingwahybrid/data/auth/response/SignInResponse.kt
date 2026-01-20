package com.example.bingwahybrid.data.auth.response

import com.example.bingwahybrid.core.proguard.KeepApiModel
import com.google.gson.annotations.SerializedName

@KeepApiModel
data class SignInResponse(
    val agent: ApiAgent,
    val token: String,
    val refreshToken: String,
)

@KeepApiModel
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