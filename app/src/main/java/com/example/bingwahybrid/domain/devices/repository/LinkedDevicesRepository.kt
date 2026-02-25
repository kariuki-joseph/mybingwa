package com.example.bingwahybrid.domain.devices.repository

import com.example.bingwahybrid.domain.devices.model.LinkedDevice
import kotlinx.coroutines.flow.Flow

interface LinkedDevicesRepository {
    fun getAllLinkedDevices(): Flow<List<LinkedDevice>>
    fun addLinkedDevice(device: LinkedDevice)
    fun deleteLinkedDevice(deviceId: String)
    suspend fun getUrlForDeviceId(deviceId: String): String?
}