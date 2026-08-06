package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.AccountHealthEntity
import com.onebingwa.app.domain.model.AccountHealth

fun AccountHealthEntity.toDomain(): AccountHealth {
    return AccountHealth(
        id = this.id,
        healthStatus = this.healthStatus,
        serverTime = this.serverTime,
        localTime = this.localTime,
        lastCheckedAt = this.lastCheckedAt
    )
}