package com.onebingwa.app.data.auth.mappers

import com.onebingwa.app.data.local.entity.AgentEntity
import com.onebingwa.app.domain.auth.models.Agent

fun AgentEntity.toDomain(): Agent {
    return Agent(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        email = this.email
    )
}