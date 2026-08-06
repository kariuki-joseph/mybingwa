package com.onebingwa.app.domain.devices.repository

import com.onebingwa.app.domain.devices.model.LinkedDevice
import kotlinx.coroutines.flow.Flow

interface LinkedDevicesRepository {
    fun getAllLinkedDevices(): Flow<List<LinkedDevice>>
    fun addLinkedDevice(device: LinkedDevice)
    fun deleteLinkedDevice(deviceId: String)
    fun updateServerUrl(deviceId: String, serverUrl: String)
    suspend fun getDevice(deviceId: String): LinkedDevice?
}