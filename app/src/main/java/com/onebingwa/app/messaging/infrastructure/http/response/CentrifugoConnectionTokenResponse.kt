package com.onebingwa.app.messaging.infrastructure.http.response

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class CentrifugoConnectionTokenResponse(
    val token: String,
)