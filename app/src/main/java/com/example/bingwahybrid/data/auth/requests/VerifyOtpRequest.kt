package com.example.bingwahybrid.data.auth.requests

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class VerifyOtpRequest(
    val otp: String
)