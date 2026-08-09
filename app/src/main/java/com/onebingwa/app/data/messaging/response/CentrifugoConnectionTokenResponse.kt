package com.onebingwa.app.data.messaging.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class CentrifugoConnectionTokenResponse(
    val token: String,
)