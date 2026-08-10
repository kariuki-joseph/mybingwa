package com.onebingwa.app.devices.infrastructure.adapter

import com.google.gson.Gson
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.port.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import com.onebingwa.app.devices.infrastructure.mapper.toDomain
import com.onebingwa.app.devices.infrastructure.mapper.toDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureDeviceStoreAdapter @Inject constructor(
    private val prefs: SecurePreferencesManager,
    private val gson: Gson,
) : DeviceLocalStorePort {

    override fun get(): Device? {
        val json = prefs.getString(KEY_CURRENT_DEVICE)?.takeIf { it.isNotBlank() } ?: return null
        return runCatching {
            gson.fromJson(json, DeviceDto::class.java)?.toDomain()
                ?.takeIf { it.deviceId.isNotBlank() }
        }.getOrNull()
    }

    override fun save(device: Device) {
        prefs.putString(KEY_CURRENT_DEVICE, gson.toJson(device.toDto()))
    }

    override fun clear() {
        prefs.remove(KEY_CURRENT_DEVICE)
    }

    companion object {
        private const val KEY_CURRENT_DEVICE = "current_named_device"
    }
}
