package com.example.bingwahybrid.infrastructure.hybridconnect

import android.util.Log
import com.example.bingwahybrid.data.local.preferences.EncryptedPreferencesManager
import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.example.bingwahybrid.domain.hybridconnect.HybridConnectWebSocketClient
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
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
import java.util.concurrent.TimeoutException

private const val TAG = "HybridConnectWSClient"

class HybridConnectWebSocketClientImpl(
    private val gson: Gson,
    private val encryptedPreferencesManager: EncryptedPreferencesManager,
    private val relays: Set<HybridConnectRelay> = emptySet()
) : HybridConnectWebSocketClient {

    private val client = HttpClient(CIO) {
        install(WebSockets)
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var session: DefaultWebSocketSession? = null
    private var connectionJob: Job? = null

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val eventListeners = mutableMapOf<String, MutableList<(JsonObject) -> Unit>>()

    override suspend fun connectFromQr(
        encryptedQrCode: String,
        connectId: String,
        appName: String
    ) {
        _connectionState.value = ConnectionState.Connecting
        try {
            val decryptedUrl = QRCodeDecryption.decrypt(encryptedQrCode)
            val wsUrl = normalizeUrl(decryptedUrl)
            encryptedPreferencesManager.saveHybridConnectWsUrl(wsUrl)
            connectInternal(wsUrl, connectId, appName, autoReconnect = false)
            
            try {
                withTimeout(10_000L) {
                    connectionState.first { it is ConnectionState.Connected }
                }
            } catch (e: TimeoutCancellationException) {
                connectionJob?.cancel()
                session?.close()
                session = null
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
        val storedUrl = encryptedPreferencesManager.getHybridConnectWsUrl() ?: return false
        connectInternal(storedUrl, connectId, appName)
        return true
    }

    private fun connectInternal(wsUrl: String, connectId: String, appName: String, autoReconnect: Boolean = true) {
        connectionJob?.cancel()
        connectionJob = scope.launch {
            var backoff = 1000L
            val maxBackoff = 5000L

            while (isActive) {
                try {
                    _connectionState.value = ConnectionState.Connecting
                    client.webSocket(urlString = wsUrl) {
                        session = this
                        _connectionState.value = ConnectionState.Connected

                        backoff = 1000L

                        relays.forEach { it.unregisterListeners() }
                        relays.forEach { it.registerListeners() }

                        sendConnectMessage(connectId, appName)

                        val pingJob = launch {
                            while (isActive) {
                                try {
                                    send(Frame.Ping(ByteArray(0)))
                                } catch (e: Exception) {
                                    _connectionState.value = ConnectionState.Disconnected
                                    break
                                }
                                delay(5000L)
                            }
                        }

                        try {
                            receiveLoop()
                        } finally {
                            pingJob.cancel()
                        }
                    }

                    if (autoReconnect) {
                        _connectionState.value = ConnectionState.Disconnected
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (autoReconnect) {
                        handleConnectionError(e)
                    }
                } finally {
                    session = null
                }

                if (!autoReconnect || !isActive) break

                if (!encryptedPreferencesManager.hasLinkedDevice()) {
                    Log.d(TAG, "No linked device found during reconnection, stopping")
                    _connectionState.value = ConnectionState.Disconnected
                    break
                }

                _connectionState.value = ConnectionState.Reconnecting
                delay(backoff)
                backoff = (backoff + 1000L).coerceAtMost(maxBackoff)
            }
        }
    }

    private suspend fun DefaultWebSocketSession.receiveLoop() {
        try {
            for (frame in incoming) {
                if (!scope.isActive) break
                when (frame) {
                    is Frame.Text -> handleMessage(frame.readText())
                    is Frame.Close -> {
                        handleRemoteClose(frame.readReason())
                        break
                    }

                    else -> Unit
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleConnectionError(e)
        }
    }

    private suspend fun DefaultWebSocketSession.sendConnectMessage(
        connectId: String,
        appName: String
    ) {
        val message = JsonObject().apply {
            addProperty("event", "connect")
            addProperty("connectId", connectId)
            addProperty("appName", appName)
        }
        send(Frame.Text(gson.toJson(message)))
    }

    private fun handleRemoteClose(reason: CloseReason?) {
        val code = reason?.code?.toInt()
        if (code != null && (code in 1000..1003 || code == 1006)) {
            _connectionState.value = ConnectionState.Disconnected
        } else {
            _connectionState.value = ConnectionState.FatalError("Connection closed by server")
        }
    }

    private fun handleConnectionError(e: Exception) {
        when (e) {
            is CancellationException -> throw e
            is SocketTimeoutException,
            is TimeoutException,
            is IOException -> {
                _connectionState.value = ConnectionState.Reconnecting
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
                _connectionState.value = ConnectionState.FatalError(message)
            }
        }
    }

    override suspend fun disconnect() {
        connectionJob?.cancel()
        session?.close()
        session = null
        _connectionState.value = ConnectionState.Disconnected
    }

    override suspend fun sendMessage(event: String, connectId: String, data: Any?) {
        val activeSession = session ?: return
        val message = JsonObject().apply {
            addProperty("event", event)
            addProperty("connectId", connectId)
            when (data) {
                null -> Unit
                is String -> runCatching {
                    add("data", JsonParser.parseString(data))
                }.getOrElse { addProperty("data", data) }

                is JsonObject -> add("data", data)
                else -> add("data", JsonParser.parseString(gson.toJson(data)))
            }
        }
        activeSession.send(Frame.Text(gson.toJson(message)))
    }

    override fun onEvent(event: String, listener: (JsonObject) -> Unit) {
        eventListeners.getOrPut(event) { mutableListOf() }.add(listener)
    }

    override fun offEvent(event: String) {
        eventListeners.remove(event)
    }

    private fun handleMessage(text: String) {
        val message = runCatching {
            JsonParser.parseString(text).asJsonObject
        }.getOrNull() ?: return

        Log.d(TAG, "Received message from HybridConnect: $message")

        val event = message.get("event")?.asString ?: return

        eventListeners[event]?.forEach { it(message) }
        eventListeners["*"]?.forEach { it(message) }
    }

    override suspend fun cleanup() {
        connectionJob?.cancel()
        scope.cancel()
        session?.close()
        eventListeners.clear()
        client.close()
        _connectionState.value = ConnectionState.Disconnected
    }

    private fun normalizeUrl(url: String): String {
        val secure = url.startsWith("https") || url.startsWith("wss")
        val protocol = if (secure) "wss://" else "ws://"
        val stripped = url.removePrefix("http://")
            .removePrefix("https://")
            .removePrefix("ws://")
            .removePrefix("wss://")

        val parts = stripped.split("/", limit = 2)
        val hostPort = parts[0]
        val path = if (parts.size > 1) "/${parts[1]}" else "/ws"

        val hostParts = hostPort.split(":")
        val host = hostParts[0]
        val port = hostParts.getOrNull(1) ?: if (secure) "443" else "80"

        return "$protocol$host:$port$path"
    }
}