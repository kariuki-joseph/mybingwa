package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.domain.model.Agent

fun AgentEntity.toDomain(): Agent {
    return Agent(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phoneNumber,
        email = this.email,
        pin = this.pin
    )
}