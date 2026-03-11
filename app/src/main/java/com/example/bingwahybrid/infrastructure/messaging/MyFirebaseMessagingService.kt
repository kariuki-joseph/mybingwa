package com.example.bingwahybrid.infrastructure.messaging

import android.util.Log
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.infrastructure.messaging.handlers.contract.FcmMessageHandler
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "MyFirebaseMessagingService"

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {
    @Inject
    lateinit var settingsRepository: SettingsRepository

    @Inject
    lateinit var deviceRepository: DeviceRepository

    @Inject
    lateinit var messageHandlers: Set<@JvmSuppressWildcards FcmMessageHandler>

    val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onMessageReceived(message: RemoteMessage) {
        val messageJson = message.data["message"] ?: return

        Log.d(TAG, "FCM message: $messageJson")

        try {
            val domainMessage = Gson().fromJson(
                messageJson,
                DeviceMessage::class.java
            )

            val event = domainMessage.event
            if (event.isBlank()) return

            messageHandlers.forEach { handler ->
                try {
                    val supportedEvents = handler.getSupportedEvents()
                    if (supportedEvents.isEmpty() || event in supportedEvents) {
                        handler.handleMessage(domainMessage)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error in message handler for event: $event", e)
                }
            }

        } catch (e: Exception) {
            Log.e(TAG, "Invalid FCM message format", e)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        scope.launch {
            try {
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                if (connectId.isNotBlank()) {
                    deviceRepository.updateDeviceToken(connectId, token)
                }
                
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update device token", e)
            }
        }
    }
}