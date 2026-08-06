package com.onebingwa.app.infrastructure.messaging

import android.util.Log
import com.onebingwa.app.domain.devices.repository.DeviceRepository
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.google.android.gms.tasks.Tasks
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "FcmTokenRegistrationHelper"

@Singleton
class FcmTokenRegistrationHelper @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val deviceRepository: DeviceRepository
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    fun registerFcmToken() {
        scope.launch {
            try {
                val tokenTask = FirebaseMessaging.getInstance().token
                val token = Tasks.await(tokenTask)

                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

                if (connectId.isNotBlank() && token.isNotBlank()) {
                    deviceRepository.updateDeviceToken(connectId, token)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to register FCM token", e)
            }
        }
    }
}
