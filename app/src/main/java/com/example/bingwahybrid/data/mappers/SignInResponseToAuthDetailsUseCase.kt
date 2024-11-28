package com.example.bingwahybrid.data.mappers

import com.example.bingwahybrid.data.remote.api.response.SignInResponse
import com.example.bingwahybrid.domain.model.AuthDetails

fun SignInResponse.toAuthDetails(): AuthDetails {
    return AuthDetails(
        token = this.token,
        agent = this.agent.toDomain(),
        siteLink = this.agent.siteLink?.toDomain()
    )
}