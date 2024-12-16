package com.example.bingwahybrid.data.remote.api.response

import com.google.gson.annotations.SerializedName

data class SignUpResponse(

    val userId: String,
    val token: String,
)
