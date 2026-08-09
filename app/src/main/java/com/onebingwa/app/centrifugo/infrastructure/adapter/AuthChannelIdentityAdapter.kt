package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.centrifugo.domain.port.outbound.ChannelIdentityPort
import com.onebingwa.app.domain.auth.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthChannelIdentityAdapter @Inject constructor(
    private val authRepository: AuthRepository,
) : ChannelIdentityPort {
    override suspend fun currentUserId(): String {
        val agent = authRepository.agent.value
            ?: runCatching { authRepository.getLoggedInAgent() }.getOrNull()
            ?: throw Exception("Please login first")
        return agent.id.toString()
    }
}
