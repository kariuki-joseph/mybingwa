package com.onebingwa.app.data.mappers

import com.onebingwa.app.data.local.entity.AgentCommissionEntity
import com.onebingwa.app.domain.statistics.model.AgentCommission

fun AgentCommissionEntity.toDomain(): AgentCommission {
    return AgentCommission(
        date = this.date,
        amount = this.amount
    )
}