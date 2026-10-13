package com.onebingwa.app.devices.domain.registry.repository

import com.onebingwa.app.devices.application.ports.inbound.DeviceRegistryPort

interface DeviceRepository : DeviceRegistryPort {
    override suspend fun updateDeviceToken(connectId: String, token: String)

    override fun getMyFcmToken(): String?
}