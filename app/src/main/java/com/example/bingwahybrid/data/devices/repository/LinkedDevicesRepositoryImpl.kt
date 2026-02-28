package com.example.bingwahybrid.data.devices.repository

import android.util.Log
import com.example.bingwahybrid.data.local.preferences.SecurePreferencesManager
import com.example.bingwahybrid.domain.devices.model.LinkedDevice
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val LINKED_DEVICES_KEY = "linked_devices.v1"
private const val TAG = "LinkedDevicesRepositoryImpl"

@Singleton
class LinkedDevicesRepositoryImpl @Inject constructor(
    private val gson: Gson,
    private val securePrefs: SecurePreferencesManager,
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

    override fun updateServerUrl(deviceId: String, serverUrl: String) {
        try {
            val devices = _linkedDevicesFlow.value.toMutableList()
            val index = devices.indexOfFirst { it.deviceId == deviceId }

            if (index >= 0) {
                val device = devices[index]
                devices[index] = device.copy(url = serverUrl)
                saveLinkedDevices(devices)
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Failed to update server URL for device: $deviceId", e)
            throw e
        }
    }

    override suspend fun getDevice(deviceId: String): LinkedDevice? {
        return _linkedDevicesFlow.value.firstOrNull { it.deviceId == deviceId }
    }

    private fun loadLinkedDevices() {
        try {
            val json = securePrefs.getString(LINKED_DEVICES_KEY)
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
                securePrefs.remove(LINKED_DEVICES_KEY)
            } else {
                val json = gson.toJson(devices)
                securePrefs.putString(LINKED_DEVICES_KEY, json)
            }
            _linkedDevicesFlow.value = devices
        } catch (e: Exception) {
            throw Exception("Failed to save linked devices: ${e.message}", e)
        }
    }
}
