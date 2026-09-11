package com.onebingwa.app.devices.infrastructure.adapter

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.devices.domain.model.Device
import com.onebingwa.app.devices.domain.port.outbound.DeviceLocalStorePort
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
        val lastSeen = runCatching {
            JsonParser.parseString(json).asJsonObject.get("last_seen")
        }.getOrNull()
        val storedAsIso = lastSeen != null &&
            lastSeen.isJsonPrimitive &&
            lastSeen.asJsonPrimitive.isString

        return if (storedAsIso) {
            parseLegacyIso(json)
        } else {
            parseCachedMillis(json) ?: parseLegacyIso(json)
        }
    }

    override fun save(device: Device) {
        prefs.putString(KEY_CURRENT_DEVICE, gson.toJson(device.toCachedDto()))
    }

    override fun clear() {
        prefs.remove(KEY_CURRENT_DEVICE)
    }

    private fun parseCachedMillis(json: String): Device? =
        runCatching { gson.fromJson(json, CachedDeviceDto::class.java)?.toDomain() }.getOrNull()

    /** Older cache wrote API ISO strings onto [DeviceDto]. */
    private fun parseLegacyIso(json: String): Device? =
        runCatching { gson.fromJson(json, DeviceDto::class.java)?.toDomain() }.getOrNull()

    companion object {
        private const val KEY_CURRENT_DEVICE = "current_named_device"
    }
}
