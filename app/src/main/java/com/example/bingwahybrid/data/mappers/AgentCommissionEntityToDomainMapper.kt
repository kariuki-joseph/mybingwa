package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.domain.model.AgentCommission

fun AgentCommissionEntity.toDomain(): AgentCommission {
    return AgentCommission(
        id = this.id,
        amount = this.amount,
        time = this.time
    )
}