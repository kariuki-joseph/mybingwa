package com.onebingwa.app.infrastructure.hybridconnect.relay

import android.util.Log
import com.onebingwa.app.domain.devices.model.LinkedDevice
import com.onebingwa.app.domain.devices.repository.LinkedDevicesRepository
import com.onebingwa.app.domain.enums.AppSetting
import com.onebingwa.app.domain.enums.AppState
import com.onebingwa.app.domain.messaging.model.DeviceMessage
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.security.DeviceIdProvider
import com.onebingwa.app.domain.security.exceptions.TokenExpiredException
import com.onebingwa.app.domain.security.TokenRefreshService
import com.onebingwa.app.domain.security.repository.TokenRepository
import com.onebingwa.app.domain.app_lifecycle.interfaces.AppControl
import com.onebingwa.app.domain.hybridconnect.HybridConnectWebSocketClient
import com.onebingwa.app.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.onebingwa.app.infrastructure.hybridconnect.utils.toWsUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectAppRelay"

@Singleton
class HybridConnectAppRelay @Inject constructor(
    private val appControl: AppControl,
    private val settingsRepository: SettingsRepository,
    private val tokenRepository: TokenRepository,
    private val tokenRefreshService: TokenRefreshService,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val deviceIdProvider: DeviceIdProvider,
) : HybridConnectRelay {
    private var webSocketClient: HybridConnectWebSocketClient? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun setup(webSocketClient: HybridConnectWebSocketClient) {
        this.webSocketClient = webSocketClient
    }

    override fun registerListeners() {
        webSocketClient?.onEvent("app.status") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleAppStateQuery(serverId)
                }
            }
        }

        webSocketClient?.onEvent("command.app.set_state") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleAppStateSet(serverId, message)
                }
            }
        }

        webSocketClient?.onEvent("connected") { message ->
            coroutineScope.launch {
                extractServerId(message)?.let { serverId ->
                    handleConnected(serverId, message)
                }
            }
        }
    }

    private fun extractServerId(message: DeviceMessage): String? {
        return message.source.deviceId
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("app.status")
        webSocketClient?.offEvent("command.app.set_state")
        webSocketClient?.offEvent("connected")
    }

    init {
        coroutineScope.launch {
            appControl.appState.collect {
                val linkedDevices = linkedDevicesRepository.getAllLinkedDevices().first()
                linkedDevices.forEach { device ->
                    handleAppStateChanged(device.deviceId)
                }
            }
        }
    }

    private suspend fun handleAppStateQuery(serverId: String) {
        val currentState = appControl.appState.value
        val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val deviceId = deviceIdProvider.getDeviceId()

        val deviceMessage = DeviceMessage.Builder()
            .event("app.status")
            .source(connectId = connectId, deviceId = deviceId)
            .destination(deviceId = serverId)
            .addPayload("state", currentState.name)
            .build()

        webSocketClient?.sendMessage(serverId, deviceMessage)
    }

    private suspend fun handleAppStateSet(serverId: String, message: DeviceMessage) {
        try {
            val stateString = message.payload["state"] as? String ?: return

            when (AppState.fromString(stateString)) {
                AppState.STATE_RUNNING -> {
                    val currentState = appControl.appState.value
                    if (currentState == AppState.STATE_PAUSED || currentState == AppState.STATE_STOPPED) {
                        validateAndRefreshAccessToken()
                    }
                    appControl.startApp()
                }

                AppState.STATE_PAUSED -> appControl.pauseApp()
                AppState.STATE_STOPPED -> appControl.stopApp()
            }

            handleAppStateQuery(serverId)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Invalid app state", e)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to handle app state message", e)
        }
    }

    private suspend fun handleConnected(serverId: String, message: DeviceMessage) {
        try {
            val fcmToken = message.payload["fcmToken"] as? String
            val deviceName = message.payload["deviceName"] as? String
            val url = message.payload["url"] as? String

            val existingDevice = linkedDevicesRepository.getDevice(serverId)

            val finalUrl = url ?: existingDevice?.url ?: ""
            val finalFcmToken = fcmToken ?: existingDevice?.fcmToken
            val finalDeviceName = deviceName ?: existingDevice?.deviceName ?: ""

            if (finalUrl.isNotEmpty()) {
                val linkedDevice = LinkedDevice(
                    deviceId = serverId,
                    fcmToken = finalFcmToken,
                    deviceName = finalDeviceName,
                    url = finalUrl.toWsUrl()
                )
                linkedDevicesRepository.deleteLinkedDevice(serverId)
                linkedDevicesRepository.addLinkedDevice(linkedDevice)
            }

            handleAppStateQuery(serverId)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to handle connected event", e)
        }
    }

    private suspend fun handleAppStateChanged(serverId: String) {
        val currentState = appControl.appState.value
        val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        val deviceId = deviceIdProvider.getDeviceId()


        val deviceMessage = DeviceMessage.Builder()
            .event("app_state.changed")
            .source(connectId = connectId, deviceId = deviceId)
            .destination(deviceId = serverId)
            .addPayload("state", currentState.name)
            .build()

        webSocketClient?.sendMessage(serverId, deviceMessage)
    }

    private suspend fun validateAndRefreshAccessToken() {
        try {
            tokenRepository.validateAccessToken()
        } catch (_: TokenExpiredException) {
            try {
                if (!tokenRefreshService.refreshAccessToken()) {
                    throw Exception("Token refresh failed")
                }
            } catch (e: Exception) {
                throw e
            }
        } catch (e: Exception) {
            throw e
        }
    }
}
