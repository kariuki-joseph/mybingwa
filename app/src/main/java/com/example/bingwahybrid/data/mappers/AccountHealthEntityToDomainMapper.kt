package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AccountHealthEntity
import com.example.bingwahybrid.domain.model.AccountHealth

fun AccountHealthEntity.toDomain(): AccountHealth {
    return AccountHealth(
        id = this.id,
        healthStatus = this.healthStatus,
        serverTime = this.serverTime,
        localTime = this.localTime,
        lastCheckedAt = this.lastCheckedAt
    )
}