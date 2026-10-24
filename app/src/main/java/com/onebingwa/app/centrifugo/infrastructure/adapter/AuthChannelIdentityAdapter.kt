package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.centrifugo.application.ports.outbound.ChannelIdentityPort
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthChannelIdentityAdapter @Inject constructor(
    private val workerCredentials: WorkerCredentialPort,
    private val devicesPort: DevicesPort,
) : ChannelIdentityPort {
    override suspend fun currentUserId(): String {
        if (!workerCredentials.hasWorkerCredential()) {
            throw Exception("Scan a group QR to join this device")
        }
        return devicesPort.getCachedCurrentDevice()?.slug
            ?: throw Exception("Scan a group QR to join this device")
    }
}
