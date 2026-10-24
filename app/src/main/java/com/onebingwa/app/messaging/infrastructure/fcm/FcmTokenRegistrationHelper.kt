package com.onebingwa.app.messaging.infrastructure.fcm

import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.firebase.messaging.FirebaseMessaging
import com.onebingwa.app.devices.application.ports.inbound.DeviceRegistryPort
import com.onebingwa.app.devices.application.ports.outbound.DeviceRemotePort
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "FcmTokenRegistrationHelper"

@Singleton
class FcmTokenRegistrationHelper @Inject constructor(
    private val deviceRegistryPort: DeviceRegistryPort,
    private val deviceRemotePort: DeviceRemotePort,
    private val workerCredentials: WorkerCredentialPort,
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val registerMutex = Mutex()

    @Volatile
    private var lastRegisteredToken: String? = null

    init {
        scope.launch {
            var hadCredential = workerCredentials.hasCredential()
            workerCredentials.observeMemberships().collect {
                val hasCredential = workerCredentials.hasCredential()
                if (hasCredential && !hadCredential) {
                    val cached = deviceRegistryPort.getMyFcmToken()
                    if (!cached.isNullOrBlank()) {
                        registerToken(cached)
                    }
                }
                hadCredential = hasCredential
            }
        }
    }

    fun registerFcmToken() {
        scope.launch {
            val token = obtainToken() ?: return@launch
            registerToken(token)
        }
    }

    fun registerFcmToken(token: String) {
        scope.launch { registerToken(token) }
    }

    suspend fun registerToken(token: String) {
        registerMutex.withLock {
            val normalized = token.trim()
            if (normalized.isEmpty()) {
                Log.d(TAG, "Skipping empty FCM token")
                return
            }
            if (normalized.length > DEVICE_FCM_TOKEN_MAX_LENGTH) {
                Log.e(
                    TAG,
                    "FCM token exceeds max length $DEVICE_FCM_TOKEN_MAX_LENGTH (len=${normalized.length})",
                )
                return
            }

            deviceRegistryPort.updateDeviceToken("", normalized)

            if (!workerCredentials.hasCredential()) {
                Log.d(TAG, "FCM token cached; will register after enrollment")
                return
            }
            if (normalized == lastRegisteredToken) {
                return
            }

            try {
                deviceRemotePort.registerFcmToken(normalized)
                lastRegisteredToken = normalized
                Log.d(TAG, "FCM token registered (${preview(normalized)})")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to register FCM token (${preview(normalized)})", e)
            }
        }
    }

    private fun obtainToken(): String? {
        return try {
            val token = Tasks.await(FirebaseMessaging.getInstance().token).orEmpty().trim()
            token.takeIf { it.isNotEmpty() }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to obtain FCM token", e)
            deviceRegistryPort.getMyFcmToken()?.trim()?.takeIf { it.isNotEmpty() }
        }
    }

    private fun preview(token: String): String {
        if (token.length <= 8) return "***"
        return token.take(4) + "…" + token.takeLast(4)
    }

    private companion object {
        const val DEVICE_FCM_TOKEN_MAX_LENGTH = 512
    }
}
