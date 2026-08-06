package com.onebingwa.app.domain.auth.models

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class AuthDetails(
    val agent: Agent,
    val token: String,
    val refreshToken: String,
)