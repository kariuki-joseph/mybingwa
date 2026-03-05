package com.example.bingwahybrid.domain.devices.repository

import com.example.bingwahybrid.domain.devices.model.Device

interface DeviceRepository {
    suspend fun getMyDevices(): List<Device>

    suspend fun updateDeviceToken(connectId: String, token: String)

    fun getMyFcmToken(): String?
}