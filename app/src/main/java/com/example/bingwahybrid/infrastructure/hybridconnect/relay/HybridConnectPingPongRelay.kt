package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import android.util.Log
import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.messaging.model.Destination
import com.example.bingwahybrid.domain.messaging.model.Source
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "HybridConnectPingPongRelay"

@Singleton
class HybridConnectPingPongRelay @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val deviceIdProvider: DeviceIdProvider,
    private val connectionManager: ConnectionManager
) : HybridConnectRelay {
    private var webSocketClient: HybridConnectWebSocketClient? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val connectId: String = runBlocking {
        settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
    }

    override fun setup(webSocketClient: HybridConnectWebSocketClient) {
        this.webSocketClient = webSocketClient
    }

    override fun registerListeners() {
        webSocketClient?.onEvent("ping") { message ->
            coroutineScope.launch {
                handlePing(message)
            }
        }

        webSocketClient?.onEvent("pong") { message ->
            coroutineScope.launch {
                handlePong(message)
            }
        }
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("ping")
        webSocketClient?.offEvent("pong")
    }

    private suspend fun handlePing(message: DeviceMessage) {
        val serverId = message.source.deviceId
        val deviceId = deviceIdProvider.getDeviceId()

        val deviceMessage = DeviceMessage(
            event = "pong",
            source = Source(
                connectId = connectId,
                deviceId = deviceId
            ),
            destination = Destination(
                deviceId = serverId
            ),
            payload = mapOf("timestamp" to System.currentTimeMillis())
        )

        webSocketClient?.sendMessage(serverId, deviceMessage)
    }

    private fun handlePong(message: DeviceMessage) {
        val serverId = message.source.deviceId

        connectionManager.updateConnectionState(serverId, ConnectionState.Connected)
        updateGlobalConnectionState()
        Log.d(TAG, "Received pong from $serverId - connection is alive")
    }

    private fun updateGlobalConnectionState() {
        val states = connectionManager.connectionStates.value.values

        val qrState = when {
            states.any { it is ConnectionState.FatalError } -> {
                states.first { it is ConnectionState.FatalError }
            }

            states.any { it is ConnectionState.Connected } -> {
                ConnectionState.Connected
            }

            states.any { it is ConnectionState.Connecting } -> ConnectionState.Connecting
            states.any { it is ConnectionState.Reconnecting } -> ConnectionState.Reconnecting
            else -> ConnectionState.Disconnected
        }

        connectionManager.updateQrConnectionState(qrState)
    }
}
