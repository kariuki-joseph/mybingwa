package com.onebingwa.app.devices.infrastructure.adapter

import com.google.gson.Gson
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.application.ports.outbound.DeviceLocalStorePort
import com.onebingwa.app.devices.infrastructure.dto.CachedDeviceDto
import com.onebingwa.app.devices.infrastructure.dto.DeviceDto
import com.onebingwa.app.devices.infrastructure.mapper.toCachedDto
import com.onebingwa.app.devices.infrastructure.mapper.toDomain
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureDeviceStoreAdapter @Inject constructor(
    private val prefs: SecurePreferencesManager,
    private val gson: Gson,
) : DeviceLocalStorePort {

    override fun get(): Device? {
        val json = prefs.getString(KEY_CURRENT_DEVICE)?.takeIf { it.isNotBlank() } ?: return null
        return parseCached(json) ?: parseLegacyApiShape(json)
    }

    override fun save(device: Device) {
        prefs.putString(KEY_CURRENT_DEVICE, gson.toJson(device.toCachedDto()))
    }

    override fun clear() {
        prefs.remove(KEY_CURRENT_DEVICE)
    }

    private fun parseCached(json: String): Device? =
        runCatching { gson.fromJson(json, CachedDeviceDto::class.java)?.toDomain() }.getOrNull()

    /** Older cache may still match the API [DeviceDto] shape (extra presence keys ignored). */
    private fun parseLegacyApiShape(json: String): Device? =
        runCatching { gson.fromJson(json, DeviceDto::class.java)?.toDomain() }.getOrNull()

    companion object {
        private const val KEY_CURRENT_DEVICE = "current_named_device"
    }
}
