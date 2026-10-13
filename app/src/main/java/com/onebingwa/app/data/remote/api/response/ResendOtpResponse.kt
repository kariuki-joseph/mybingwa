package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.proguard.KeepApiModel

@KeepApiModel
data class ResendOtpResponse(
    val token: String,
)