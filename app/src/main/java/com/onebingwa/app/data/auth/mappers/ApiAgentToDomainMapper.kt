package com.onebingwa.app.data.auth.mappers

import com.onebingwa.app.data.auth.response.ApiUser
import com.onebingwa.app.domain.auth.models.Agent
import java.util.UUID

fun ApiUser.toDomain(): Agent {
    return Agent(
        id = UUID.fromString(this.id),
        firstName = this.firstName,
        lastName = this.lastName,
        phoneNumber = this.phone,
        email = this.email,
        isActive = true,
        isSuspended = false,
    )
}
