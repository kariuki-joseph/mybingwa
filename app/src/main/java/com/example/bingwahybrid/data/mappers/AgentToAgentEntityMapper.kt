package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.local.entity.AgentEntity
import com.example.bingwahybrid.domain.model.Agent

fun Agent.toEntity(): AgentEntity {
    return AgentEntity(
        id = this.id,
        firstName = this.firstName,
        lastName = this.lastName,
        email = this.email,
        phoneNumber = this.phoneNumber,
        pin = this.pin
    )
}