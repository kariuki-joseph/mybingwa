package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.remote.api.response.AccountHealthResponse
import com.example.bingwahybrid.domain.enums.AccountHealthStatus
import com.example.bingwahybrid.domain.model.AccountHealth

fun AccountHealthResponse.toDomain(): AccountHealth {
    val currentTime = System.currentTimeMillis()

    val healthStatus = runCatching {
        AccountHealthStatus.valueOf(this.healthStatus.uppercase())
    }.getOrDefault(AccountHealthStatus.HEALTHY)


    return AccountHealth(
        healthStatus = healthStatus,
        serverTime = this.serverTime,
        localTime = currentTime,
        lastCheckedAt = currentTime,
    )
}