package com.example.bingwahybrid.data.auth.mappers

import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.domain.auth.models.Agent

fun AgentEntity.toDomain(): Agent {
    return Agent(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        email = this.email
    )
}