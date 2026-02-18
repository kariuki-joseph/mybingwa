package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class ResendOtpResponse(
    val token: String,
)