package com.onebingwa.app.data.auth.mappers

import com.onebingwa.app.data.auth.response.SignInResponse
import com.onebingwa.app.domain.auth.models.AuthDetails

fun SignInResponse.toAuthDetails(): AuthDetails {
    return AuthDetails(
        agent = this.agent.toDomain(),
        token = this.token,
        refreshToken = this.refreshToken,
    )
}