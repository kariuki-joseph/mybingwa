package com.onebingwa.app.domain.auth.models

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class AuthToken(
    val accessToken: String,
    val refreshToken: String
)