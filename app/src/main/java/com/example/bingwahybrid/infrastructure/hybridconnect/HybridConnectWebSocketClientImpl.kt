package com.example.bingwahybrid.infrastructure.hybridconnect

import android.util.Log
import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.devices.repository.DeviceRepository
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.messaging.model.DeviceMessage
import com.example.bingwahybrid.domain.messaging.model.DeviceMessageParser
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.domain.utils.DeviceUtils
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.ConnectionUtils
import com.google.gson.Gson
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.pingInterval
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.DefaultWebSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readReason
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeoutException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Singleton
class HybridConnectWebSocketClientImpl @Inject constructor(
    private val gson: Gson,
    private val settingsRepository: SettingsRepository,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val connectionManager: ConnectionManager,
    private val relays: Set<@JvmSuppressWildcards HybridConnectRelay>,
    private val deviceIdProvider: DeviceIdProvider,
    private val deviceRepository: DeviceRepository
) : HybridConnectWebSocketClient {

    private val client = HttpClient(CIO) {
        install(WebSockets) { pingInterval = 5.seconds }
        engine { requestTimeout = 10_000 }
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val messageParser = DeviceMessageParser()

    private val connectionJobs = ConcurrentHashMap<String, Job>()
    private val sessions = ConcurrentHashMap<String, DefaultWebSocketSession>()
    private val eventListeners =
        ConcurrentHashMap<String, MutableList<(DeviceMessage) -> Unit>>()

    init {
        relays.forEach { it.setup(this) }
    }

    override suspend fun connect(
        wsUrl: String,
        deviceId: String,
        autoReconnect: Boolean
    ): Boolean {
        val normalizedUrl = ConnectionUtils.normalizeUrl(wsUrl)
        disconnect(deviceId)
        startConnectionLoop(normalizedUrl, deviceId, autoReconnect)
        return true
    }

    private fun startConnectionLoop(
        wsUrl: String,
        serverId: String,
        autoReconnect: Boolean
    ) {
        val job = scope.launch {
            var backoff = 1000L
            val maxBackoff = 5000L
            var reconnectEnabled = autoReconnect

            while (isActive) {
                try {
                    connectionManager.updateConnectionState(
                        serverId,
                        ConnectionState.Connecting
                    )

                    client.webSocket(urlString = wsUrl) {

                        val session = this
                        sessions[serverId] = session

                        connectionManager.updateConnectionState(
                            serverId,
                            ConnectionState.Connected
                        )

                        reconnectEnabled = true

                        relays.forEach { it.unregisterListeners() }
                        relays.forEach { it.registerListeners() }

                        sendConnectMessage(serverId, session)
                        backoff = 1000

                        receiveLoop(serverId, session)
                    }

                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    handleConnectionError(e, serverId)

                    if (!reconnectEnabled) {
                        connectionManager.updateConnectionState(
                            serverId,
                            ConnectionState.Disconnected
                        )
                        break
                    }
                } finally {
                    sessions.remove(serverId)
                }

                if (!reconnectEnabled) break

                connectionManager.updateConnectionState(
                    serverId,
                    ConnectionState.Reconnecting
                )

                delay(backoff)
                backoff = (backoff + 1000).coerceAtMost(maxBackoff)
            }

            connectionManager.updateConnectionState(
                serverId,
                ConnectionState.Disconnected
            )

            connectionJobs.remove(serverId)
        }

        connectionJobs[serverId] = job
    }

    private suspend fun receiveLoop(
        serverId: String,
        session: DefaultWebSocketSession
    ) {
        for (frame in session.incoming) {
            when (frame) {
                is Frame.Text -> handleIncomingMessage(frame.readText())
                is Frame.Close -> {
                    handleRemoteClose(serverId, frame.readReason())
                    break
                }

                else -> {}
            }
        }
    }

    private suspend fun sendConnectMessage(
        serverId: String,
        session: DefaultWebSocketSession,
    ) {
        val deviceId = deviceIdProvider.getDeviceId()
        val appName = DeviceUtils.getDeviceModel()
        val fcmToken = deviceRepository.getMyFcmToken() ?: ""
        val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

        val message = DeviceMessage.Builder()
            .event("connect")
            .source(deviceId, connectId)
            .destination(serverId)
            .addPayload("deviceId", deviceId)
            .addPayload("connectId", connectId)
            .addPayload("fcmToken", fcmToken)
            .addPayload("appName", appName)
            .build()

        session.send(Frame.Text(messageParser.toJsonString(message)))
    }

    override suspend fun sendMessage(serverId: String, message: DeviceMessage) {
        val session = sessions[serverId] ?: return
        try {
            session.send(Frame.Text(gson.toJson(message)))
        } catch (_: Exception) {
        }
    }

    override suspend fun disconnect(serverId: String) {
        connectionJobs[serverId]?.cancel()
        connectionJobs.remove(serverId)

        sessions[serverId]?.let {
            try {
                it.close()
            } catch (_: Exception) {
            }
        }

        sessions.remove(serverId)

        connectionManager.updateConnectionState(
            serverId,
            ConnectionState.Disconnected
        )
    }

    override suspend fun disconnectAll() {
        connectionJobs.keys.toList().forEach {
            disconnect(it)
        }
    }

    override suspend fun unlinkServer(serverId: String) {
        disconnect(serverId)
        linkedDevicesRepository.deleteLinkedDevice(serverId)
        connectionManager.removeConnectionState(serverId)
    }

    override fun onEvent(event: String, listener: (DeviceMessage) -> Unit) {
        eventListeners.getOrPut(event) { mutableListOf() }.add(listener)
    }

    override fun offEvent(event: String) {
        eventListeners.remove(event)
    }

    private fun handleIncomingMessage(text: String) {
        val message = runCatching {
            gson.fromJson(text, DeviceMessage::class.java)
        }.getOrNull() ?: return

        eventListeners[message.event]?.forEach { it(message) }
        eventListeners["*"]?.forEach { it(message) }
    }

    private fun handleConnectionError(
        e: Exception,
        serverId: String
    ) {
        when (e) {
            is SocketTimeoutException,
            is TimeoutException,
            is IOException -> {
                connectionManager.updateConnectionState(
                    serverId,
                    ConnectionState.Reconnecting
                )
            }

            else -> {
                connectionManager.updateConnectionState(
                    serverId,
                    ConnectionState.FatalError(
                        e.message ?: "Connection failed"
                    )
                )
            }
        }
    }

    private fun handleRemoteClose(
        serverId: String,
        reason: CloseReason?
    ) {
        val code = reason?.code?.toInt()

        val state =
            if (code in 1000..1003 || code == 1006)
                ConnectionState.Disconnected
            else
                ConnectionState.FatalError("Connection closed by server")

        connectionManager.updateConnectionState(serverId, state)
    }

    override suspend fun cleanup() {
        disconnectAll()
        eventListeners.clear()
        scope.cancel()
        client.close()
    }
}