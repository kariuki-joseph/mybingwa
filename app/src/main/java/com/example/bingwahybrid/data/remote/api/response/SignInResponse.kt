package com.example.bingwahybrid.data.remote.api.response

import com.google.gson.annotations.SerializedName

data class SignInResponse(
    val token: String,
    val agent: RemoteAgent
)

data class RemoteAgent(
    @SerializedName("user_id")
    val id: String,
    val name: String,
    val phone: String,
    val email: String,
    val pin: String,
    @SerializedName("is_active")
    val isActive: Boolean,
    @SerializedName("is_verified")
    val isVerified: Boolean
)