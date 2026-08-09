package com.onebingwa.app.data.messaging.requests

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class MessagingTokenRequest(
    val channels: List<String>? = null,
)
