package com.onebingwa.app.data.auth.mappers

import com.onebingwa.app.data.auth.response.AuthenticationResponse
import com.onebingwa.app.domain.auth.models.AuthDetails

fun AuthenticationResponse.toAuthDetails(): AuthDetails {
    return AuthDetails(
        agent = this.user.toDomain(),
        token = this.accessToken,
        refreshToken = this.refreshToken,
    )
}
