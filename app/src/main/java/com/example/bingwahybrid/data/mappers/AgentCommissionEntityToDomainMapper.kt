package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.domain.statistics.model.AgentCommission

fun AgentCommissionEntity.toDomain(): AgentCommission {
    return AgentCommission(
        date = this.date,
        amount = this.amount
    )
}