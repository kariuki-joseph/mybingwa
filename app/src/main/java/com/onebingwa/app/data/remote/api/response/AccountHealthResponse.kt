package com.onebingwa.app.data.remote.api.response

import com.onebingwa.app.core.proguard.KeepApiModel

@KeepApiModel
data class AccountHealthResponse(
    val healthStatus: String,
    val serverTime: Long
)