package com.example.bingwahybrid.data.auth.mappers

import com.example.bingwahybrid.data.auth.response.ApiAgent
import com.example.bingwahybrid.domain.auth.models.Agent
import java.util.UUID

fun ApiAgent.toDomain(): Agent {
    return Agent(
        id = UUID.fromString(this.userId),
        firstName = getFirstName(this.name),
        lastName = getLastName(this.name),
        phoneNumber = this.phone,
        email = this.email,
        isActive = this.isActive,
        isSuspended = this.isSuspended
    )
}

private fun getFirstName(name: String): String {
    return name.split(" ")[0]
}

private fun getLastName(name: String): String {
    if (!name.contains(" ")) return ""
    return name.split(" ")[1]
}