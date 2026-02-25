package com.example.bingwahybrid.data.devices.repository

import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.domain.devices.model.LinkedDevice
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private const val LINKED_DEVICES_KEY = "linked_devices.v1"
private const val TAG = "LinkedDevicesRepositoryImpl"

@Singleton
class LinkedDevicesRepositoryImpl @Inject constructor(
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val gson: Gson
) : LinkedDevicesRepository {

    private val _linkedDevicesFlow = MutableStateFlow<List<LinkedDevice>>(emptyList())

    init {
        loadLinkedDevices()
    }

    override fun getAllLinkedDevices(): Flow<List<LinkedDevice>> {
        return _linkedDevicesFlow.asStateFlow()
    }

    override fun addLinkedDevice(device: LinkedDevice) {
        val devices = _linkedDevicesFlow.value.toMutableList()
        val existingIndex = devices.indexOfFirst { it.deviceId == device.deviceId }
        
        if (existingIndex >= 0) {
            devices[existingIndex] = device
        } else {
            devices.add(device)
        }
        
        saveLinkedDevices(devices)
    }

    override fun deleteLinkedDevice(deviceId: String) {
        val devices = _linkedDevicesFlow.value.toMutableList()
        devices.removeAll { it.deviceId == deviceId }
        saveLinkedDevices(devices)
    }

    override suspend fun getUrlForDeviceId(deviceId: String): String? {
        return getAllLinkedDevices().first()
            .firstOrNull { it.deviceId == deviceId }
            ?.url
    }

    private fun loadLinkedDevices() {
        try {
            val json = encryptedPreferencesManager.getString(LINKED_DEVICES_KEY)
            if (json.isNullOrBlank()) {
                _linkedDevicesFlow.value = emptyList()
                return
            }
            
            val type = object : TypeToken<List<LinkedDevice>>() {}.type
            val devices: List<LinkedDevice> = gson.fromJson(json, type) ?: emptyList()
            _linkedDevicesFlow.value = devices
        } catch (e: Exception) {
            _linkedDevicesFlow.value = emptyList()
        }
    }

    private fun saveLinkedDevices(devices: List<LinkedDevice>) {
        try {
            if (devices.isEmpty()) {
                encryptedPreferencesManager.remove(LINKED_DEVICES_KEY)
            } else {
                val json = gson.toJson(devices)
                encryptedPreferencesManager.putString(LINKED_DEVICES_KEY, json)
            }
            _linkedDevicesFlow.value = devices
        } catch (e: Exception) {
            throw Exception("Failed to save linked devices: ${e.message}", e)
        }
    }
}
