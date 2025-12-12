package com.example.bingwahybrid.data.auth.mappers

import com.example.bingwahybrid.data.auth.response.SignInResponse
import com.example.bingwahybrid.domain.auth.models.AuthDetails

fun SignInResponse.toAuthDetails(): AuthDetails {
    return AuthDetails(
        agent = this.agent.toDomain(),
        token = this.token,
        refreshToken = this.refreshToken,
    )
}