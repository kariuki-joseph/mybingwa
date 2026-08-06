package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.AccountHealthEntity
import com.onebingwa.app.domain.model.AccountHealth

fun AccountHealth.toEntity(): AccountHealthEntity {
    return AccountHealthEntity(
        id = this.id,
        healthStatus = this.healthStatus,
        serverTime = this.serverTime,
        localTime = this.localTime,
        lastCheckedAt = this.lastCheckedAt
    )
}