package com.onebingwa.app.devices.infrastructure.registry.repository

import android.util.Log
import com.onebingwa.app.data.local.preferences.SecurePreferencesManager
import com.onebingwa.app.devices.domain.registry.repository.DeviceRepository
import javax.inject.Inject

private const val TAG = "DeviceRepositoryImpl"

class DeviceRepositoryImpl @Inject constructor(
    private val securePrefs: SecurePreferencesManager,
) : DeviceRepository {
    private companion object {
        const val KEY_FCM_TOKEN = "fcm_token"
    }

    /**
     * Persists the FCM token locally. Remote `devices/{connectId}/token` is not on OneBingwa.
     * [connectId] is ignored (kept for call-site compatibility with stored APP_CONNECT_ID readers).
     */
    override suspend fun updateDeviceToken(connectId: String, token: String) {
        securePrefs.putString(KEY_FCM_TOKEN, token)
        Log.d(TAG, "FCM token cached locally (remote connect-id registration removed)")
    }

    override fun getMyFcmToken(): String? {
        return securePrefs.getString(KEY_FCM_TOKEN)
    }
}
