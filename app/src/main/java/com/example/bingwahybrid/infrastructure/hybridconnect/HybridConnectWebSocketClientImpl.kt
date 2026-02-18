package com.example.bingwahybrid.infrastructure.hybridconnect

import android.util.Log
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.ConnectionUtils
import com.example.bingwahybrid.infrastructure.security.QRCodeDecryption
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.websocket.WebSockets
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeoutException

private const val TAG = "HybridConnectWSClient"

private data class ConnectionInfo(
    val url: String,
    val serverId: String? = null,
    val session: DefaultWebSocketSession,
    val connectionJob: Job,
    val pingJob: Job,
    val connectId: String,
    val appName: String,
    val connectionStateFlow: MutableStateFlow<ConnectionState>
)

class HybridConnectWebSocketClientImpl(
    private val gson: Gson,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val relays: Set<HybridConnectRelay> = emptySet()
) : HybridConnectWebSocketClient {

    private val client = HttpClient(CIO) {
        install(WebSockets)
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val connections = ConcurrentHashMap<String, ConnectionInfo>()
    private val connectionStatesMap = ConcurrentHashMap<String, MutableStateFlow<ConnectionState>>()
    private val sessionToServerId = ConcurrentHashMap<DefaultWebSocketSession, String>()

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    override val connectionStates: Map<String, StateFlow<ConnectionState>>
        get() = connectionStatesMap.mapValues { it.value }

    private val eventListeners = ConcurrentHashMap<String, MutableList<(JsonObject) -> Unit>>()

    override suspend fun connectFromQr(
        encryptedQrCode: String,
        connectId: String,
        appName: String
    ) {
        _connectionState.value = ConnectionState.Connecting
        try {
            val decryptedUrl = QRCodeDecryption.decrypt(encryptedQrCode)
            val wsUrl = ConnectionUtils.normalizeUrl(decryptedUrl)

            val connectionStateFlow =
                connectInternal(wsUrl, connectId, appName, autoReconnect = true)

            // Wait for connection to be established
            try {
                withTimeout(10_000L) {
                    connectionStateFlow.first { it is ConnectionState.Connected }
                }
                // Wait a bit for first message to arrive and serverId to be extracted
                delay(1000L)
            } catch (_: TimeoutCancellationException) {
                sessionToServerId.keys.forEach { session ->
                    try {
                        session.close()
                    } catch (e: Exception) {
                        Log.d(TAG, "Error closing session on timeout for $wsUrl", e)
                    }
                }
                connections.clear()
                connectionStatesMap.clear()
                sessionToServerId.clear()
                throw TimeoutException("Connection timeout. Please check your network connection and try again.")
            }
        } catch (e: CancellationException) {
            _connectionState.value = ConnectionState.Disconnected
            throw e
        } catch (e: TimeoutException) {
            throw e
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.FatalError("Invalid HybridConnect QR Code")
            throw e
        }
    }

    override suspend fun connect(connectId: String, appName: String): Boolean {
        val serverIds = encryptedPreferencesManager.getAllServerIds()
        if (serverIds.isEmpty()) {
            val storedUrl = encryptedPreferencesManager.getHybridConnectWsUrl() ?: return false
            connectInternal(storedUrl, connectId, appName)
            return true
        }

        // Connect to all stored servers using their URLs
        serverIds.forEach { serverId ->
            val url = encryptedPreferencesManager.getUrlForServerId(serverId)
            if (url != null) {
                connectInternal(url, connectId, appName)
            }
        }
        return true
    }

    private fun connectInternal(
        wsUrl: String,
        connectId: String,
        appName: String,
        autoReconnect: Boolean = true
    ): MutableStateFlow<ConnectionState> {
        val connectionStateFlow = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)

        scope.launch {
            var backoff = 1000L
            val maxBackoff = 5000L
            val connectionJob = this.coroutineContext[Job]!!
            var currentSession: DefaultWebSocketSession? = null

            while (isActive) {
                try {
                    connectionStateFlow.value = ConnectionState.Connecting
                    updateGlobalConnectionState()

                    client.webSocket(urlString = wsUrl) {
                        val session = this
                        currentSession = session
                        connectionStateFlow.value = ConnectionState.Connected
                        updateGlobalConnectionState()

                        backoff = 1000L

                        // Register listeners for this connection
                        relays.forEach { it.unregisterListeners() }
                        relays.forEach { it.registerListeners() }

                        val pingJob = launch {
                            while (isActive) {
                                try {
                                    send(Frame.Ping(ByteArray(0)))
                                } catch (e: Exception) {
                                    connectionStateFlow.value = ConnectionState.Disconnected
                                    updateGlobalConnectionState()
                                    break
                                }
                                delay(5000L)
                            }
                        }

                        val connectionInfo = ConnectionInfo(
                            url = wsUrl,
                            serverId = null,
                            session = session,
                            connectionJob = connectionJob,
                            pingJob = pingJob,
                            connectId = connectId,
                            appName = appName,
                            connectionStateFlow = connectionStateFlow
                        )
                        val tempKey = "temp_${session.hashCode()}"
                        connections[tempKey] = connectionInfo
                        connectionStatesMap[tempKey] = connectionStateFlow
                        sessionToServerId[session] = ""

                        sendConnectMessage(session, connectId, appName)

                        try {
                            receiveLoop(session)
                        } finally {
                            pingJob.cancel()
                        }
                    }

                    if (autoReconnect) {
                        connectionStateFlow.value = ConnectionState.Disconnected
                        updateGlobalConnectionState()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (autoReconnect) {
                        handleConnectionError(e, connectionStateFlow)
                    }
                } finally {
                    currentSession?.let { session ->
                        val serverId = sessionToServerId.remove(session)
                        if (serverId != null && serverId.isNotEmpty()) {
                            connections.remove(serverId)
                            connectionStatesMap.remove(serverId)
                        } else {
                            val tempKey =
                                connections.entries.find { it.value.session == session }?.key
                            connections.entries.removeIf { it.value.session == session }
                            tempKey?.let { connectionStatesMap.remove(it) }
                        }
                    }
                    currentSession = null
                }

                if (!autoReconnect || !isActive) break

                if (!encryptedPreferencesManager.hasAnyLinkedDevice()) {
                    Log.d(TAG, "No linked device found during reconnection, stopping")
                    connectionStateFlow.value = ConnectionState.Disconnected
                    updateGlobalConnectionState()
                    break
                }

                connectionStateFlow.value = ConnectionState.Reconnecting
                updateGlobalConnectionState()
                delay(backoff)
                backoff = (backoff + 1000L).coerceAtMost(maxBackoff)
            }
        }
        return connectionStateFlow
    }

    private fun updateGlobalConnectionState() {
        val states = connectionStatesMap.values.map { it.value }
        _connectionState.value = when {
            states.any { it is ConnectionState.Connected } -> ConnectionState.Connected
            states.any { it is ConnectionState.Connecting } -> ConnectionState.Connecting
            states.any { it is ConnectionState.Reconnecting } -> ConnectionState.Reconnecting
            states.any { it is ConnectionState.FatalError } -> states.first { it is ConnectionState.FatalError }
            else -> ConnectionState.Disconnected
        }
    }

    private suspend fun receiveLoop(session: DefaultWebSocketSession) {
        try {
            for (frame in session.incoming) {
                if (!scope.isActive) break
                when (frame) {
                    is Frame.Text -> handleIncomingMessage(session, frame.readText())
                    is Frame.Close -> {
                        val serverId = sessionToServerId[session]
                        if (serverId != null && serverId.isNotEmpty()) {
                            handleRemoteClose(serverId, frame.readReason())
                        }
                        break
                    }

                    else -> Unit
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val serverId = sessionToServerId[session]
            if (serverId != null && serverId.isNotEmpty()) {
                val connectionStateFlow = connectionStatesMap[serverId]
                handleConnectionError(e, connectionStateFlow)
            }
        }
    }

    private suspend fun sendConnectMessage(
        session: DefaultWebSocketSession,
        connectId: String,
        appName: String
    ) {
        val message = JsonObject().apply {
            addProperty("event", "connect")
            add("source", JsonObject().apply {
                addProperty("connectId", connectId)
            })
            add("destination", JsonObject().apply {
                addProperty("device", "HybridConnect")
            })
            add("payload", JsonObject().apply {
                addProperty("appName", appName)
            })
        }
        try {
            session.send(Frame.Text(gson.toJson(message)))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send connect message", e)
        }
    }

    private fun handleRemoteClose(serverId: String, reason: CloseReason?) {
        val connectionStateFlow = connectionStatesMap[serverId] ?: return
        val code = reason?.code?.toInt()
        if (code != null && (code in 1000..1003 || code == 1006)) {
            connectionStateFlow.value = ConnectionState.Disconnected
        } else {
            connectionStateFlow.value = ConnectionState.FatalError("Connection closed by server")
        }
        updateGlobalConnectionState()
    }

    private fun handleConnectionError(
        e: Exception,
        connectionStateFlow: MutableStateFlow<ConnectionState>?
    ) {
        when (e) {
            is CancellationException -> throw e
            is SocketTimeoutException,
            is TimeoutException,
            is IOException -> {
                connectionStateFlow?.value = ConnectionState.Reconnecting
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
                connectionStateFlow?.value = ConnectionState.FatalError(message)
                updateGlobalConnectionState()
            }
        }
    }

    override suspend fun disconnect() {
        connections.values.forEach { connectionInfo ->
            connectionInfo.connectionJob.cancel()
            connectionInfo.pingJob.cancel()
            try {
                connectionInfo.session.close()
            } catch (e: Exception) {
                Log.e(TAG, "Error closing session for ${connectionInfo.url}", e)
            }
        }
        connections.clear()
        connectionStatesMap.clear()
        _connectionState.value = ConnectionState.Disconnected
    }

    override suspend fun sendMessage(event: String, connectId: String, data: Any?) {
        connections.keys.forEach { serverId ->
            sendMessageToConnection(serverId, event, connectId, data)
        }
    }

    override suspend fun sendMessage(
        serverId: String,
        event: String,
        connectId: String,
        data: Any?
    ) {
        sendMessageToConnection(serverId, event, connectId, data)
    }

    private suspend fun sendMessageToConnection(
        serverId: String,
        event: String,
        connectId: String,
        data: Any?
    ) {
        val connectionInfo = connections[serverId] ?: return
        val message = JsonObject().apply {
            addProperty("event", event)
            add("source", JsonObject().apply {
                addProperty("connectId", connectId)
            })
            add("destination", JsonObject().apply {
                addProperty("device", "HybridConnect")
            })
            data?.let {
                val element = (it as? String)?.let { str ->
                    runCatching { JsonParser.parseString(str) }.getOrNull()
                } ?: gson.toJsonTree(it)

                add("payload", element)
            }
        }

        try {
            connectionInfo.session.send(Frame.Text(gson.toJson(message)))
        } catch (e: Exception) {
            val url = connectionInfo.url
            Log.e(TAG, "Failed to send message to server $serverId ($url)", e)
        }
    }

    override fun onEvent(event: String, listener: (JsonObject) -> Unit) {
        eventListeners.getOrPut(event) { mutableListOf() }.add(listener)
    }

    override fun offEvent(event: String) {
        eventListeners.remove(event)
    }

    private fun handleIncomingMessage(session: DefaultWebSocketSession, text: String) {
        val message = runCatching {
            JsonParser.parseString(text).asJsonObject
        }.getOrNull() ?: return

        val event = message.get("event")?.asString ?: return

        val source = message.get("source")?.asJsonObject
        val serverId = source?.get("connectId")?.asString

        if (serverId == null || serverId.isEmpty()) {
            return
        }

        // If this is the first message for this session, migrate connection to use serverId
        val existingServerId = sessionToServerId[session]
        if (existingServerId == null || existingServerId.isEmpty() || existingServerId != serverId) {
            migrateSessionToServerId(session, serverId)
        }

        eventListeners[event]?.forEach { it(message) }
        eventListeners["*"]?.forEach { it(message) }
    }

    private fun migrateSessionToServerId(session: DefaultWebSocketSession, serverId: String) {
        val connectionInfo = connections.values.find { it.session == session } ?: return
        val tempKey = connections.entries.find { it.value.session == session }?.key

        connections.entries.removeIf { it.value.session == session }

        if (tempKey != null) {
            connectionStatesMap.remove(tempKey)
        }

        connections[serverId]?.let { existingConnection ->
            existingConnection.connectionJob.cancel()
            existingConnection.pingJob.cancel()
            scope.launch {
                try {
                    existingConnection.session.close()
                } catch (e: Exception) {
                    Log.d(TAG, "Error closing existing session for serverId $serverId", e)
                }
            }
        }

        val updatedConnectionInfo = connectionInfo.copy(serverId = serverId)
        connections[serverId] = updatedConnectionInfo

        connectionStatesMap[serverId] = connectionInfo.connectionStateFlow

        sessionToServerId[session] = serverId

        encryptedPreferencesManager.saveServerUrl(serverId, connectionInfo.url)

        updateGlobalConnectionState()
    }

    override suspend fun cleanup() {
        connections.values.forEach { connectionInfo ->
            connectionInfo.connectionJob.cancel()
            connectionInfo.pingJob.cancel()
            try {
                connectionInfo.session.close()
            } catch (e: Exception) {
                Log.e(TAG, "Error closing session for ${connectionInfo.url}", e)
            }
        }
        connections.clear()
        connectionStatesMap.clear()
        sessionToServerId.clear()
        scope.cancel()
        eventListeners.clear()
        client.close()
        _connectionState.value = ConnectionState.Disconnected
    }
}