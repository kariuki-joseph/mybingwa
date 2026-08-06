package com.onebingwa.app.data.auth.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class SignUpResponse(
    val userId: String,
    val token: String,
)
