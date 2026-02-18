package com.example.bingwahybrid.data.remote.api.response

import com.example.bingwahybrid.core.proguard.KeepApiModel

@KeepApiModel
data class AccountHealthResponse(
    val healthStatus: String,
    val serverTime: Long
)