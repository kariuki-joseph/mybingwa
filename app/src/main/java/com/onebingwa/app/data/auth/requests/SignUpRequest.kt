package com.onebingwa.app.data.auth.requests

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class SignUpRequest(
    val name: String,
    val email: String,
    val phone: String,
    val pin: String,
)