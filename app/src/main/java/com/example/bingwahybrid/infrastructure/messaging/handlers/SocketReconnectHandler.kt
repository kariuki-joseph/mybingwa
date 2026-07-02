package com.example.bingwahybrid.infrastructure.messaging.handlers

import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.socket.SocketService
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.toWsUrl
import com.example.bingwahybrid.infrastructure.messaging.handlers.contract.FcmMessageHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SocketReconnectHandler"
private const val RECONNECT_SOCKET_EVENT = "reconnect.socket"

@Singleton
class SocketReconnectHandler @Inject constructor(
    private val socketService: SocketService,
    private val hybridConnectWebSocketClient: HybridConnectWebSocketClient,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val settingsRepository: SettingsRepository,
) : FcmMessageHandler {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun getSupportedEvents(): Set<String> = setOf(RECONNECT_SOCKET_EVENT)

    override fun handleMessage(message: DeviceMessage): Boolean {
        val targetDeviceId = message.source.deviceId
        val serverUrl = message.payload["serverUrl"] as? String

        scope.launch {
            launch { reconnectSocketIo() }
            launch { reconnectLinkedDevice(targetDeviceId, serverUrl) }
        }

        return true
    }

    private fun reconnectSocketIo() = runCatching {
        socketService.connect()
    }

    private suspend fun reconnectLinkedDevice(deviceId: String, serverUrl: String?) = runCatching {
        val device = linkedDevicesRepository.getDevice(deviceId) ?: return@runCatching

        val newUrl = serverUrl.takeIf { !it.isNullOrBlank() } ?: device.url
        val normalizedUrl = newUrl.toWsUrl()

        val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
        if (connectId.isBlank()) return@runCatching

        if (device.url != normalizedUrl) {
            linkedDevicesRepository.updateServerUrl(deviceId, normalizedUrl)
        }

        hybridConnectWebSocketClient.connect(
            deviceId = device.deviceId,
            wsUrl = normalizedUrl,
            autoReconnect = true,
        )
    }
}