package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.centrifugo.domain.port.outbound.ChannelIdentityPort
import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.domain.auth.repository.AuthRepository
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthChannelIdentityAdapter @Inject constructor(
    private val authRepository: AuthRepository,
    private val workerCredentials: WorkerCredentialPort,
    private val devicesPort: DevicesPort,
) : ChannelIdentityPort {
    override suspend fun currentUserId(): String {
        if (workerCredentials.hasCredential()) {
            return devicesPort.getCachedCurrentDevice()?.deviceId?.toString()
                ?: throw Exception("Scan a group QR to join this device")
        }
        val agent = authRepository.agent.value
            ?: runCatching { authRepository.getLoggedInAgent() }.getOrNull()
            ?: throw Exception("Scan a group QR to join this device")
        return agent.id.toString()
    }
}
