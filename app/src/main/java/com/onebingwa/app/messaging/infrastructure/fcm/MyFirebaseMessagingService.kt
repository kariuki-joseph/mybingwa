package com.onebingwa.app.messaging.infrastructure.fcm

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.onebingwa.app.commandcentre.infrastructure.adapters.inbound.fcm.FcmCommandIngressAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "MyFirebaseMessagingService"

@AndroidEntryPoint
class MyFirebaseMessagingService : FirebaseMessagingService() {
    @Inject
    lateinit var fcmTokenRegistrationHelper: FcmTokenRegistrationHelper

    @Inject
    lateinit var commandIngress: FcmCommandIngressAdapter

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onMessageReceived(message: RemoteMessage) {
        val data = message.data
        if (data.isEmpty()) return
        Log.d(TAG, "Received FCM command=${data["command"]} command_id=${data["command_id"]}")
        scope.launch {
            try {
                commandIngress.onMessage(data)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to apply FCM command", e)
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        fcmTokenRegistrationHelper.registerFcmToken(token)
    }
}
