package com.onebingwa.app.domain.devices.repository

import com.onebingwa.app.domain.devices.model.Device

interface DeviceRepository {
    suspend fun getMyDevices(): List<Device>

    suspend fun updateDeviceToken(connectId: String, token: String)

    fun getMyFcmToken(): String?
}