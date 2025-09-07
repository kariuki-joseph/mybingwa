package com.example.bingwahybrid.domain.devices.repository

import com.example.bingwahybrid.domain.devices.model.Device

interface DeviceRepository {
    suspend fun getAgentDevices(): List<Device>
}