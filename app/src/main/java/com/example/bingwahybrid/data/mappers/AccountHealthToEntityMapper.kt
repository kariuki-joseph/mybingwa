package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AccountHealthEntity
import com.example.bingwahybrid.domain.model.AccountHealth

fun AccountHealth.toEntity(): AccountHealthEntity {
    return AccountHealthEntity(
        id = this.id,
        healthStatus = this.healthStatus,
        serverTime = this.serverTime,
        localTime = this.localTime,
        lastCheckedAt = this.lastCheckedAt
    )
}