package com.onebingwa.app.messaging.infrastructure.centrifugo.requests

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class MessagingTokenRequest(
    val channels: List<String>? = null,
)
