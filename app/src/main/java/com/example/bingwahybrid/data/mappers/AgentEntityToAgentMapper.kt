package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.domain.model.Agent

fun AgentEntity.toDomain(): Agent {
    return Agent(
        id = this.id,
        firstName = this.fullName.split(" ")[0],
        lastName = this.fullName.split(" ")[1],
        phoneNumber = this.phoneNumber,
        email = this.email,
        pin = this.pin
    )
}