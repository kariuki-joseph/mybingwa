package com.example.bingwahybrid.infrastructure.hybridconnect

import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.domain.devices.ConnectionManager
import com.example.bingwahybrid.domain.devices.repository.LinkedDevicesRepository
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
import kotlin.time.Duration.Companion.seconds

private data class ConnectionInfo(
    val url: String,
    val serverId: String? = null,
    val session: DefaultWebSocketSession,
    val connectionJob: Job,
    val connectId: String,
    val appName: String,
    val connectionStateFlow: MutableStateFlow<ConnectionState>
)

class HybridConnectWebSocketClientImpl(
    private val gson: Gson,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val connectionManager: ConnectionManager,
    private val relays: Set<HybridConnectRelay> = emptySet()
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
    private val connections = ConcurrentHashMap<String, ConnectionInfo>() // keyed by urlHash
    private val connectionStatesMap = ConcurrentHashMap<String, MutableStateFlow<ConnectionState>>() // keyed by urlHash or deviceId
    private val sessionToServerId = ConcurrentHashMap<DefaultWebSocketSession, String>()
    private val reconnectJobs = ConcurrentHashMap<String, Job>() // keyed by deviceId or urlHash
    private val sessionToConnectionInfo = ConcurrentHashMap<DefaultWebSocketSession, ConnectionInfo>()

    override val connectionStates: Map<String, StateFlow<ConnectionState>>
        get() = connectionStatesMap.mapValues { it.value }

    private val eventListeners = ConcurrentHashMap<String, MutableList<(JsonObject) -> Unit>>()

    override suspend fun connectFromQr(
        encryptedQrCode: String,
        connectId: String,
        appName: String
    ) {
        connectionManager.updateQrConnectionState(ConnectionState.Connecting)
        try {
            val decryptedUrl = QRCodeDecryption.decrypt(encryptedQrCode)
            val wsUrl = ConnectionUtils.normalizeUrl(decryptedUrl)

            val connectionStateFlow =
                connectInternal(wsUrl, connectId, appName, autoReconnect = true)
            try {
                withTimeout(10_000L) {
                    connectionStateFlow.first { it is ConnectionState.Connected }
                }
                delay(1000L)
            } catch (_: TimeoutCancellationException) {
                val urlHashKey = ConnectionUtils.urlHash(wsUrl)
                connections[urlHashKey]?.let { info ->
                    try {
                        info.session.close()
                    } catch (e: Exception) {
                    }
                    sessionToServerId.remove(info.session)
                    connections.remove(urlHashKey)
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
    }

    override suspend fun connect(connectId: String, appName: String): Boolean {
        val linkedDevices = linkedDevicesRepository.getAllLinkedDevices().first()
        if (linkedDevices.isEmpty()) {
            val storedUrl = encryptedPreferencesManager.getHybridConnectWsUrl() ?: return false
            connectInternal(storedUrl, connectId, appName)
            return true
        }

        linkedDevices.forEach { device ->
            connectInternal(device.url, connectId, appName)
        }
        return true
    }

    private suspend fun connectInternal(
        wsUrl: String,
        connectId: String,
        appName: String,
        autoReconnect: Boolean = true
    ): MutableStateFlow<ConnectionState> {
        val storedServerId = linkedDevicesRepository.getAllLinkedDevices().first()
            .firstOrNull { device -> device.url == wsUrl }
            ?.deviceId

        val urlHashKey = ConnectionUtils.urlHash(wsUrl)
        val jobKey = storedServerId ?: urlHashKey

        val connectionStateFlow = if (storedServerId != null) {
            connectionStatesMap[storedServerId] ?: connectionStatesMap[urlHashKey]
            ?: MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
        } else {
            connectionStatesMap[urlHashKey]
                ?: MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
        }

        synchronized(reconnectJobs) {
            val existingJob = reconnectJobs[jobKey]
            if (existingJob != null && existingJob.isActive) {
                val existingStateFlow = if (storedServerId != null) {
                    connectionStatesMap[storedServerId] ?: connectionStatesMap[urlHashKey]
                } else {
                    connectionStatesMap[urlHashKey]
                }
                return existingStateFlow
                    ?: MutableStateFlow(ConnectionState.Disconnected)
            }

            val reconnectJob = scope.launch {
                var backoff = 1000L
                val maxBackoff = 5000L
                val connectionJob = this.coroutineContext[Job]!!
                var currentSession: DefaultWebSocketSession? = null

                reconnectJobs[jobKey] = connectionJob

                while (isActive) {
                    if (connectionStateFlow.value is ConnectionState.FatalError) {
                        break
                    }

                    if (storedServerId != null) {
                        val deviceExists = linkedDevicesRepository.getAllLinkedDevices().first()
                            .any { it.deviceId == storedServerId }
                        if (!deviceExists) {
                            break
                        }
                    }

                    try {
                        connectionStateFlow.value = ConnectionState.Connecting
                        val currentKey = storedServerId ?: urlHashKey
                        connectionManager.updateConnectionState(currentKey, ConnectionState.Connecting)
                        updateGlobalConnectionState()

                        client.webSocket(urlString = wsUrl) {
                            val session = this
                            currentSession = session
                            connectionStateFlow.value = ConnectionState.Connected
                            updateGlobalConnectionState()

                            backoff = 1000L

                            relays.forEach { it.unregisterListeners() }
                            relays.forEach { it.registerListeners() }

                            val connectionInfo = ConnectionInfo(
                                url = wsUrl,
                                serverId = storedServerId,
                                session = session,
                                connectionJob = connectionJob,
                                connectId = connectId,
                                appName = appName,
                                connectionStateFlow = connectionStateFlow
                            )

                            connections[urlHashKey] = connectionInfo
                            connectionStatesMap[urlHashKey] = connectionStateFlow
                            connectionManager.updateConnectionState(urlHashKey, ConnectionState.Connected)
                            
                            if (storedServerId != null) {
                                connectionStatesMap[storedServerId] = connectionStateFlow
                                connectionManager.updateConnectionState(storedServerId, ConnectionState.Connected)
                            }
                            
                            sessionToServerId[session] = storedServerId ?: ""
                            sessionToConnectionInfo[session] = connectionInfo

                            sendConnectMessage(session, connectId, appName)

                            receiveLoop(session, connectionStateFlow)
                        }

                        if (autoReconnect) {
                            connectionStateFlow.value = ConnectionState.Disconnected
                            val currentKey = storedServerId ?: urlHashKey
                            connectionManager.updateConnectionState(currentKey, ConnectionState.Disconnected)
                            updateGlobalConnectionState()
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        if (autoReconnect) {
                            val currentKey = storedServerId ?: urlHashKey
                            handleConnectionError(e, connectionStateFlow, currentKey)
                        }
                    } finally {
                        currentSession?.let { session ->
                            sessionToConnectionInfo[session]?.let { info ->
                                connections.remove(ConnectionUtils.urlHash(info.url))
                                sessionToServerId.remove(session)
                                sessionToConnectionInfo.remove(session)
                            }
                        }
                        currentSession = null
                    }

                    if (!autoReconnect || !isActive) break

                    connectionStateFlow.value = ConnectionState.Reconnecting
                    val currentKey = storedServerId ?: urlHashKey
                    connectionManager.updateConnectionState(currentKey, ConnectionState.Reconnecting)
                    updateGlobalConnectionState()
                    delay(backoff)
                    backoff = (backoff + 1000L).coerceAtMost(maxBackoff)
                }

                synchronized(reconnectJobs) {
                    reconnectJobs.remove(jobKey)
                }
            }
        }
        return connectionStateFlow
    }

    private fun updateGlobalConnectionState() {
        val states = connectionStatesMap.values.map { it.value }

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
        session: DefaultWebSocketSession,
        connectionStateFlow: MutableStateFlow<ConnectionState>
    ) {
        try {
            for (frame in session.incoming) {
                if (!scope.isActive) break
                when (frame) {
                    is Frame.Text -> handleIncomingMessage(session, frame.readText())
                    is Frame.Close -> {
                        val serverId = sessionToServerId[session]
                        val connectionInfo = sessionToConnectionInfo[session]
                        val urlHash = connectionInfo?.let { ConnectionUtils.urlHash(it.url) }
                        val key = serverId?.takeIf { it.isNotEmpty() } ?: urlHash
                        
                        if (serverId != null && serverId.isNotEmpty()) {
                            handleRemoteClose(serverId, frame.readReason(), connectionStateFlow, key)
                        } else {
                            val code = frame.readReason()?.code?.toInt()
                            val state = if (code != null && (code in 1000..1003 || code == 1006)) {
                                ConnectionState.Disconnected
                            } else {
                                ConnectionState.FatalError("Connection closed by server")
                            }
                            connectionStateFlow.value = state
                            key?.let { connectionManager.updateConnectionState(it, state) }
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
            val connectionInfo = sessionToConnectionInfo[session]
            val urlHash = connectionInfo?.let { ConnectionUtils.urlHash(it.url) }
            val serverId = sessionToServerId[session]?.takeIf { it.isNotEmpty() }
            val key = serverId ?: urlHash
            handleConnectionError(e, connectionStateFlow, key)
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
        }
    }

    private fun handleRemoteClose(
        serverId: String,
        reason: CloseReason?,
        connectionStateFlow: MutableStateFlow<ConnectionState>,
        key: String?
    ) {
        val code = reason?.code?.toInt()
        val state = if (code != null && (code in 1000..1003 || code == 1006)) {
            ConnectionState.Disconnected
        } else {
            ConnectionState.FatalError("Connection closed by server")
        }
        connectionStateFlow.value = state
        key?.let { connectionManager.updateConnectionState(it, state) }
        connectionManager.updateConnectionState(serverId, state)
        updateGlobalConnectionState()
    }

    private fun handleConnectionError(
        e: Exception,
        connectionStateFlow: MutableStateFlow<ConnectionState>?,
        key: String? = null
    ) {
        when (e) {
            is CancellationException -> throw e
            is SocketTimeoutException,
            is TimeoutException,
            is IOException -> {
                val state = ConnectionState.Reconnecting
                connectionStateFlow?.value = state
                key?.let { connectionManager.updateConnectionState(it, state) }
                updateGlobalConnectionState()
            }

            else -> {
                val message = when {
                    e.message?.contains("401", ignoreCase = true) == true -> "Authentication failed"
                    e.message?.contains("403", ignoreCase = true) == true -> "Access denied"
                    e.message?.contains("404", ignoreCase = true) == true -> "Server endpoint not found"
                    e.message?.contains("protocol", ignoreCase = true) == true -> "Protocol error"
                    e.message?.contains("version", ignoreCase = true) == true -> "Unsupported client version"
                    else -> "Connection failed"
                }
                val state = ConnectionState.FatalError(message)
                connectionStateFlow?.value = state
                key?.let { connectionManager.updateConnectionState(it, state) }
                updateGlobalConnectionState()
            }
        }
    }

    override suspend fun disconnect() {
        connections.values.forEach { connectionInfo ->
            connectionInfo.connectionJob.cancel()
            try {
                connectionInfo.session.close()
            } catch (e: Exception) {
            }
        }
        reconnectJobs.values.forEach { it.cancel() }
        connections.clear()
        connectionStatesMap.clear()
        reconnectJobs.clear()
        sessionToServerId.clear()
        sessionToConnectionInfo.clear()
        connectionManager.updateQrConnectionState(ConnectionState.Disconnected)
    }

    override suspend fun unlinkServer(serverId: String) {
        synchronized(reconnectJobs) {
            // Cancel reconnect job by serverId
            reconnectJobs[serverId]?.cancel()
            reconnectJobs.remove(serverId)
        }

        // Find all connections for this serverId
        val connectionsToRemove = connections.values.filter { it.serverId == serverId }
        
        connectionsToRemove.forEach { info ->
            val urlHashKey = ConnectionUtils.urlHash(info.url)
            
            // Cancel the connection job
            info.connectionJob.cancel()
            
            // Close the session
            try {
                info.session.close()
            } catch (e: Exception) {
                // Session might already be closed
            }
            
            // Remove from all maps
            connections.remove(urlHashKey)
            sessionToServerId.remove(info.session)
            sessionToConnectionInfo.remove(info.session)
            connectionStatesMap.remove(urlHashKey)
            connectionStatesMap.remove(serverId)
            
            // Also cancel reconnect job by urlHash if it exists
            synchronized(reconnectJobs) {
                reconnectJobs[urlHashKey]?.cancel()
                reconnectJobs.remove(urlHashKey)
            }
            
            // Update connection manager
            connectionManager.removeConnectionState(serverId)
            connectionManager.removeConnectionState(urlHashKey)
        }

        updateGlobalConnectionState()
    }

    override suspend fun sendMessage(event: String, connectId: String, data: Any?) {
        connections.values.forEach { connectionInfo ->
            sendMessageToConnection(connectionInfo, event, connectId, data)
        }
    }

    override suspend fun sendMessage(
        serverId: String,
        event: String,
        connectId: String,
        data: Any?
    ) {
        connectionStatesMap[serverId]?.let { stateFlow ->
            connections.values.find { it.connectionStateFlow == stateFlow }?.let { connectionInfo ->
                sendMessageToConnection(connectionInfo, event, connectId, data)
            }
        }
    }

    private suspend fun sendMessageToConnection(
        connectionInfo: ConnectionInfo,
        event: String,
        connectId: String,
        data: Any?
    ) {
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

        val existingServerId = sessionToServerId[session]
        if (existingServerId == null || existingServerId.isEmpty() || existingServerId != serverId) {
            migrateSessionToServerId(session, serverId)
        }

        eventListeners[event]?.forEach { it(message) }
        eventListeners["*"]?.forEach { it(message) }
    }

    private fun migrateSessionToServerId(session: DefaultWebSocketSession, serverId: String) {
        synchronized(this) {
            val connectionInfo = sessionToConnectionInfo[session] ?: return
            val urlHashKey = ConnectionUtils.urlHash(connectionInfo.url)

            connectionStatesMap[serverId]?.let { existingStateFlow ->
                if (existingStateFlow != connectionInfo.connectionStateFlow) {
                    val existingUrlHashKey =
                        connections.entries.find { it.value.connectionStateFlow == existingStateFlow }?.key
                    existingUrlHashKey?.let { key ->
                        connections[key]?.let { existingConnection ->
                            existingConnection.connectionJob.cancel()
                            scope.launch {
                                try {
                                    existingConnection.session.close()
                                } catch (e: Exception) {
                                }
                            }
                        }
                    }
                }
            }

            val updatedConnectionInfo = connectionInfo.copy(serverId = serverId)
            connections[urlHashKey] = updatedConnectionInfo
            sessionToConnectionInfo[session] = updatedConnectionInfo

            connectionStatesMap[urlHashKey] = connectionInfo.connectionStateFlow
            connectionStatesMap[serverId] = connectionInfo.connectionStateFlow

            sessionToServerId[session] = serverId

            // Migrate connection state from urlHash to deviceId in ConnectionManager
            connectionManager.migrateKey(urlHashKey, serverId)
            
            // Update ConnectionManager with current state
            connectionManager.updateConnectionState(serverId, connectionInfo.connectionStateFlow.value)

            updateGlobalConnectionState()
        }
    }

    override suspend fun getUrlForDeviceId(deviceId: String): String? {
        // First check active connections (for newly connected devices not yet in repository)
        connections.values.firstOrNull { it.serverId == deviceId }?.let {
            return it.url
        }
        // Fallback to repository for persisted devices
        return linkedDevicesRepository.getUrlForDeviceId(deviceId)
    }

    override suspend fun cleanup() {
        connections.values.forEach { connectionInfo ->
            connectionInfo.connectionJob.cancel()
            try {
                connectionInfo.session.close()
            } catch (e: Exception) {
            }
        }
        reconnectJobs.values.forEach { it.cancel() }
        connections.clear()
        connectionStatesMap.clear()
        reconnectJobs.clear()
        sessionToServerId.clear()
        sessionToConnectionInfo.clear()
        connectionManager.clearAll()
        scope.cancel()
        eventListeners.clear()
        client.close()
    }
}