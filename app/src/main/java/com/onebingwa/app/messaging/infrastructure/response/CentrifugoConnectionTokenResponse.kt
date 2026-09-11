package com.onebingwa.app.messaging.infrastructure.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class CentrifugoConnectionTokenResponse(
    val token: String,
)