package com.example.bingwahybrid.infrastructure.hybridconnect.relay

import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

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

    private val lastPongTimestamps = ConcurrentHashMap<String, Long>()

    /** Time of the earliest app-level ping not yet answered by a pong; only moves forward when pong catches up. */
    private val lastPingSentTimestamps = ConcurrentHashMap<String, Long>()
    private var pingPongJobs: Job? = null
    private val pingIntervalMillis = 5_000L
    private val pongTimeoutMillis = 10_000L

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

        pingPongJobs?.cancel()
        pingPongJobs = coroutineScope.launch {
            launch { monitorPongTimeouts() }
            launch { startPingingServer() }
        }
    }

    override fun unregisterListeners() {
        webSocketClient?.offEvent("ping")
        webSocketClient?.offEvent("pong")
        pingPongJobs?.cancel()
        pingPongJobs = null
        lastPingSentTimestamps.clear()
        lastPongTimestamps.clear()
    }

    private suspend fun handlePing(message: DeviceMessage) {
        val serverId = message.source.deviceId
        val deviceId = deviceIdProvider.getDeviceId()

        val deviceMessage = DeviceMessage.Builder()
            .event("pong")
            .source(deviceId = deviceId, connectId = connectId)
            .destination(deviceId = serverId)
            .payload(mapOf("timestamp" to System.currentTimeMillis()))
            .build()

        webSocketClient?.sendMessage(serverId, deviceMessage)
    }

    private fun handlePong(message: DeviceMessage) {
        val serverId = message.source.deviceId
        lastPongTimestamps[serverId] = System.currentTimeMillis()
        connectionManager.updateConnectionState(serverId, ConnectionState.Connected)
    }

    private suspend fun monitorPongTimeouts() {
        while (true) {
            try {
                delay(2_000L)
                val now = System.currentTimeMillis()
                for (serverId in lastPingSentTimestamps.keys.toList()) {
                    val lastPing = lastPingSentTimestamps[serverId] ?: continue
                    val lastPong = lastPongTimestamps[serverId] ?: 0L
                    if (lastPong < lastPing && now - lastPing > pongTimeoutMillis) {
                        connectionManager.updateConnectionState(
                            serverId,
                            ConnectionState.Disconnected
                        )
                        lastPingSentTimestamps.remove(serverId)
                        lastPongTimestamps.remove(serverId)
                        webSocketClient?.let { client ->
                            coroutineScope.launch {
                                runCatching {
                                    client.connect(
                                        deviceId = serverId,
                                        wsUrl = null,
                                        autoReconnect = true
                                    )
                                }
                            }
                        }
                    }
                }
            } catch (_: CancellationException) {
                break
            }
        }
    }

    private suspend fun startPingingServer() {
        val deviceId = deviceIdProvider.getDeviceId()
        while (true) {
            try {
                delay(pingIntervalMillis)
                connectionManager.connectionStates.value.forEach { (serverId, state) ->
                    if (state != ConnectionState.Connected) return@forEach

                    val pingMessage = DeviceMessage.Builder()
                        .event("ping")
                        .source(deviceId = deviceId, connectId = connectId)
                        .destination(deviceId = serverId)
                        .payload(mapOf("timestamp" to System.currentTimeMillis()))
                        .build()

                    webSocketClient?.sendMessage(serverId, pingMessage)
                    val now = System.currentTimeMillis()
                    val lastPong = lastPongTimestamps[serverId] ?: 0L
                    val awaitingSince = lastPingSentTimestamps[serverId]
                    if (awaitingSince == null || lastPong >= awaitingSince) {
                        lastPingSentTimestamps[serverId] = now
                    }
                }
            } catch (_: CancellationException) {
                break
            }
        }
    }
}
