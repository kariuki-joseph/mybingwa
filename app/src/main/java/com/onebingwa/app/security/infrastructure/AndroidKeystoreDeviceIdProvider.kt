package com.onebingwa.app.security.infrastructure

import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.security.domain.DeviceIdProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidKeystoreDeviceIdProvider @Inject constructor(
    private val prefs: SecurePreferencesManager,
) : DeviceIdProvider {

    override fun getDeviceId(): String? =
        prefs.getString(KEY_DEVICE_ID)?.trim()?.takeIf { it.isNotEmpty() }

    override fun setDeviceId(deviceId: String) {
        val normalized = deviceId.trim()
        require(normalized.isNotEmpty()) { "deviceId must not be blank" }
        prefs.putString(KEY_DEVICE_ID, normalized)
    }

    override fun clearDeviceId() {
        prefs.remove(KEY_DEVICE_ID)
    }

    companion object {
        private const val KEY_DEVICE_ID = "claimed_device_id"
    }
}
