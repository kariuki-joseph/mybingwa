package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.centrifugo.domain.port.outbound.ChannelIdentityPort
import com.onebingwa.app.devices.domain.port.inbound.DevicesPort
import com.onebingwa.app.worker.domain.WorkerCredentialPort
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthChannelIdentityAdapter @Inject constructor(
    private val workerCredentials: WorkerCredentialPort,
    private val devicesPort: DevicesPort,
) : ChannelIdentityPort {
    override suspend fun currentUserId(): String {
        if (!workerCredentials.hasCredential()) {
            throw Exception("Scan a group QR to join this device")
        }
        return devicesPort.getCachedCurrentDevice()?.deviceId?.toString()
            ?: throw Exception("Scan a group QR to join this device")
    }
}
