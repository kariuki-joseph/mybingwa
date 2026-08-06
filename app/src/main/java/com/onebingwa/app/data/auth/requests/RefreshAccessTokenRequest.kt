package com.onebingwa.app.data.auth.requests

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class RefreshAccessTokenRequest(
    val refreshToken: String,
    val deviceId: String,
    val userAgent: String
)