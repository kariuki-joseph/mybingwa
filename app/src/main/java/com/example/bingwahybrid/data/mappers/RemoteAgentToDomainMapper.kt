package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.remote.api.response.RemoteAgent
import com.example.bingwahybrid.domain.model.Agent
import java.util.UUID

fun RemoteAgent.toDomain(): Agent {
    return Agent(
        id = UUID.fromString(this.id),
        firstName = this.name.split(" ")[0],
        lastName = this.name.split(" ")[1],
        phoneNumber = this.phone,
        email = this.email,
        pin = this.pin
    )
}