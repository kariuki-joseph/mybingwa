package com.onebingwa.app.data.auth.mappers

import com.onebingwa.app.data.local.entity.AgentEntity
import com.onebingwa.app.domain.auth.models.Agent

fun Agent.toEntity(): AgentEntity {
    return AgentEntity(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        phoneNumber = this.phoneNumber,
        pin = ""
    )
}