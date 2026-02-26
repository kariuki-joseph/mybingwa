package com.example.bingwahybrid.infrastructure.hybridconnect

import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.devices.model.LinkedDevice
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.domain.qr.model.ConnectionPayload
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.security.DeviceIdProvider
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.ConnectionUtils
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton
import com.google.gson.JsonObject
import com.google.gson.JsonParser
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
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeoutException
import kotlin.time.Duration.Companion.seconds

@Singleton
class HybridConnectWebSocketClientImpl @Inject constructor(
    private val gson: Gson,
    private val settingsRepository: SettingsRepository,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val connectionManager: ConnectionManager,
    private val relays: Set<@JvmSuppressWildcards HybridConnectRelay>,
    private val deviceIdProvider: DeviceIdProvider
) : HybridConnectWebSocketClient {

    private val client = HttpClient(CIO) {
        install(WebSockets) {
            pingInterval = 5.seconds
        }
        engine {
            requestTimeout = 10_000L
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val connectId: String = runBlocking {
        settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
    }
    private val sessions =
        ConcurrentHashMap<String, DefaultWebSocketSession>() // serverId -> session
    private val sessionToServerId =
        ConcurrentHashMap<DefaultWebSocketSession, String>() // session -> serverId
    private val reconnectJobs = ConcurrentHashMap<String, Job>() // serverId -> reconnect job

    private val eventListeners = ConcurrentHashMap<String, MutableList<(JsonObject) -> Unit>>()

    init {
        relays.forEach { it.setup(this) }
    }

    override suspend fun connect(
        wsUrl: String,
        payload: ConnectionPayload,
        autoReconnect: Boolean
    ): Boolean {
        connectionManager.updateQrConnectionState(ConnectionState.Connecting)

        try {
            val normalizedUrl = ConnectionUtils.normalizeUrl(wsUrl)
            connectInternal(normalizedUrl, payload, autoReconnect = autoReconnect)
            try {
                withTimeout(10_000L) {
                    while (true) {
                        val state = connectionManager.getConnectionState(payload.deviceId)
                        when (state) {
                            is ConnectionState.Connected -> return@withTimeout
                            is ConnectionState.FatalError -> throw TimeoutException(
                                state.message
                            )

                            else -> {
                                delay(100L)
                            }
                        }
                    }
                }
                delay(1000L)
            } catch (_: TimeoutCancellationException) {
                sessions[payload.deviceId]?.let { session ->
                    try {
                        session.close()
                    } catch (e: Exception) {
                    }
                    sessions.remove(payload.deviceId)
                    sessionToServerId.remove(session)
                }
                sessionToServerId.keys.forEach { session ->
                    try {
                        session.close()
                    } catch (e: Exception) {
                    }
                }
                throw TimeoutException("Connection timeout. Please check your network connection and try again.")
            }
        } catch (e: CancellationException) {
            connectionManager.updateQrConnectionState(ConnectionState.Disconnected)
            throw e
        } catch (e: TimeoutException) {
            throw e
        } catch (e: Exception) {
            connectionManager.updateQrConnectionState(ConnectionState.FatalError("Invalid HybridConnect QR Code"))
            throw e
        }
        return true
    }

    private suspend fun connectInternal(
        wsUrl: String,
        payload: ConnectionPayload,
        autoReconnect: Boolean = true
    ) {
        val serverId = payload.deviceId

        synchronized(reconnectJobs) {
            val existingJob = reconnectJobs[serverId]
            if (existingJob != null && existingJob.isActive) {
                return
            }

            val reconnectJob = scope.launch {
                var backoff = 1000L
                val maxBackoff = 5000L
                val connectionJob = this.coroutineContext[Job]!!
                var currentSession: DefaultWebSocketSession? = null

                reconnectJobs[serverId] = connectionJob

                while (isActive) {
                    if (connectionManager.getConnectionState(serverId) is ConnectionState.FatalError) {
                        break
                    }

                    val deviceExists = linkedDevicesRepository.getDevice(serverId) != null
                    if (!deviceExists && autoReconnect) {
                        break
                    }

                    val connectionUrl = linkedDevicesRepository.getDevice(serverId)?.url?.let {
                        ConnectionUtils.normalizeUrl(it)
                    } ?: wsUrl

                    try {
                        connectionManager.updateConnectionState(
                            serverId,
                            ConnectionState.Connecting
                        )

                        updateGlobalConnectionState()

                        client.webSocket(urlString = connectionUrl) {
                            val session = this
                            currentSession = session
                            connectionManager.updateConnectionState(
                                serverId,
                                ConnectionState.Connected
                            )

                            updateGlobalConnectionState()

                            // Update LinkedDevice on successful connection from QR payload
                            val linkedDevice = LinkedDevice(
                                deviceId = serverId,
                                fcmToken = payload.fcmToken,
                                deviceName = payload.deviceName,
                                url = payload.url
                            )

                            linkedDevicesRepository.addLinkedDevice(linkedDevice)

                            backoff = 1000L

                            relays.forEach { it.unregisterListeners() }
                            relays.forEach { it.registerListeners() }

                            // Store minimal state
                            sessions[serverId] = session
                            sessionToServerId[session] = serverId

                            sendConnectMessage(session, payload)

                            receiveLoop(session)
                        }

                        if (autoReconnect) {
                            connectionManager.updateConnectionState(
                                serverId,
                                ConnectionState.Disconnected
                            )

                            updateGlobalConnectionState()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (autoReconnect) {
                            handleConnectionError(e, serverId)
                        }
                    } finally {
                        currentSession?.let { session ->
                            sessions.remove(serverId)
                            sessionToServerId.remove(session)
                        }
                        currentSession = null
                    }

                    if (!autoReconnect || !isActive) break

                    connectionManager.updateConnectionState(serverId, ConnectionState.Reconnecting)
                    updateGlobalConnectionState()
                    delay(backoff)
                    backoff = (backoff + 1000L).coerceAtMost(maxBackoff)
                }

                synchronized(reconnectJobs) {
                    reconnectJobs.remove(serverId)
                }
            }
        }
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

    private suspend fun receiveLoop(
        session: DefaultWebSocketSession
    ) {
        try {
            for (frame in session.incoming) {
                if (!scope.isActive) break

                when (frame) {
                    is Frame.Text -> handleIncomingMessage(frame.readText())

                    is Frame.Close -> {
                        val serverId = sessionToServerId[session]
                        if (serverId != null && serverId.isNotEmpty()) {
                            handleRemoteClose(serverId, frame.readReason())
                        } else {
                            val code = frame.readReason()?.code?.toInt()
                            val state = if (code != null && (code in 1000..1003 || code == 1006)) {
                                ConnectionState.Disconnected
                            } else {
                                ConnectionState.FatalError("Connection closed by server")
                            }
                            serverId?.let { connectionManager.updateConnectionState(it, state) }
                            updateGlobalConnectionState()
                        }

                        break
                    }

                    else -> Unit
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val serverId = sessionToServerId[session]?.takeIf { it.isNotEmpty() }
            handleConnectionError(e, serverId)
        }
    }

    private suspend fun sendConnectMessage(
        session: DefaultWebSocketSession,
        payload: ConnectionPayload
    ) {
        val message = JsonObject().apply {
            addProperty("event", "connect")
            add("source", JsonObject().apply {
                addProperty("connectId", connectId)
                addProperty("deviceId", payload.deviceId)
            })
            add("destination", JsonObject().apply {
                addProperty("deviceId", "HybridConnect")
            })
            add("payload", JsonObject().apply {
                addProperty("deviceId", payload.deviceId)
                addProperty("connectId", connectId)
                addProperty("fcmToken", payload.fcmToken)
                addProperty("appName", payload.appName)
            })
        }

        try {
            session.send(Frame.Text(gson.toJson(message)))
        } catch (e: Exception) {
        }
    }

    private fun handleRemoteClose(
        serverId: String,
        reason: CloseReason?
    ) {
        val code = reason?.code?.toInt()
        val state = if (code != null && (code in 1000..1003 || code == 1006)) {
            ConnectionState.Disconnected
        } else {
            ConnectionState.FatalError("Connection closed by server")
        }

        connectionManager.updateConnectionState(serverId, state)

        updateGlobalConnectionState()
    }

    private fun handleConnectionError(
        e: Exception,
        key: String? = null
    ) {
        when (e) {
            is CancellationException -> throw e
            is SocketTimeoutException,
            is TimeoutException,
            is IOException -> {
                val state = ConnectionState.Reconnecting
                key?.let { connectionManager.updateConnectionState(it, state) }
                updateGlobalConnectionState()
            }

            else -> {
                val message = when {
                    e.message?.contains("401", ignoreCase = true) == true -> "Authentication failed"
                    e.message?.contains("403", ignoreCase = true) == true -> "Access denied"
                    e.message?.contains(
                        "404",
                        ignoreCase = true
                    ) == true -> "Server endpoint not found"

                    e.message?.contains("protocol", ignoreCase = true) == true -> "Protocol error"
                    e.message?.contains(
                        "version",
                        ignoreCase = true
                    ) == true -> "Unsupported client version"

                    else -> "Connection failed"
                }
                val state = ConnectionState.FatalError(message)
                key?.let { connectionManager.updateConnectionState(it, state) }
                updateGlobalConnectionState()
            }
        }
    }

    override suspend fun disconnect(serverId: String) {
        // Cancel reconnect job first
        reconnectJobs[serverId]?.cancel()
        reconnectJobs.remove(serverId)

        // Close session and clean up maps
        sessions[serverId]?.let { session ->
            try {
                session.close()
            } catch (e: Exception) {
            }
            sessions.remove(serverId)
            sessionToServerId.remove(session)
        }

        connectionManager.updateConnectionState(serverId, ConnectionState.Disconnected)
        updateGlobalConnectionState()
    }

    override suspend fun unlinkServer(serverId: String) {
        disconnect(serverId)
        connectionManager.removeConnectionState(serverId)
        linkedDevicesRepository.deleteLinkedDevice(serverId)
    }

    override suspend fun sendMessage(serverId: String, event: String, data: Any?) {
        val session = sessions[serverId] ?: return

        val message = JsonObject().apply {
            addProperty("event", event)
            add("source", JsonObject().apply {
                addProperty("connectId", connectId)
                addProperty("deviceId", deviceIdProvider.getDeviceId())
            })
            add("destination", JsonObject().apply {
                addProperty("deviceId", serverId)
            })
            data?.let {
                val element = (it as? String)?.let { str ->
                    runCatching { JsonParser.parseString(str) }.getOrNull()
                } ?: gson.toJsonTree(it)

                add("payload", element)
            }
        }

        try {
            session.send(Frame.Text(gson.toJson(message)))
        } catch (e: Exception) {
        }
    }

    override fun onEvent(event: String, listener: (JsonObject) -> Unit) {
        eventListeners.getOrPut(event) { mutableListOf() }.add(listener)
    }

    override fun offEvent(event: String) {
        eventListeners.remove(event)
    }

    private fun handleIncomingMessage(text: String) {
        val message = runCatching {
            JsonParser.parseString(text).asJsonObject
        }.getOrNull() ?: return

        val event = message.get("event")?.asString ?: return

        eventListeners[event]?.forEach { it(message) }
        eventListeners["*"]?.forEach { it(message) }
    }


    override suspend fun cleanup() {
        // Cancel all reconnect jobs
        reconnectJobs.values.forEach { it.cancel() }
        reconnectJobs.clear()

        // Close all sessions and clean up maps
        sessions.values.forEach { session ->
            try {
                session.close()
            } catch (e: Exception) {
            }
        }
        sessions.clear()
        sessionToServerId.clear()

        connectionManager.clearAll()
        scope.cancel()
        eventListeners.clear()
        client.close()
    }
}