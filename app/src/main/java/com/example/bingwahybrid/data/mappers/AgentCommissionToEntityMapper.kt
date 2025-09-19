package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AgentCommissionEntity
import com.example.bingwahybrid.domain.statistics.model.AgentCommission

fun AgentCommission.toEntity(): AgentCommissionEntity {
    return AgentCommissionEntity(
        date = this.date,
        amount = this.amount
    )
}