package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.remote.api.response.AccountHealthResponse
import com.onebingwa.app.domain.enums.AccountHealthStatus
import com.onebingwa.app.domain.model.AccountHealth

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