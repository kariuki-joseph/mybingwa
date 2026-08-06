package com.onebingwa.app.data.auth.requests

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class UpdatePinRequest(
    val pin: String
)