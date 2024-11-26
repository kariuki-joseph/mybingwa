package com.example.bingwahybrid.data.remote.api.response

import com.google.gson.annotations.SerializedName

data class SignInResponse(
    @SerializedName("user_id")
    val userId: String,
    val token: String
)