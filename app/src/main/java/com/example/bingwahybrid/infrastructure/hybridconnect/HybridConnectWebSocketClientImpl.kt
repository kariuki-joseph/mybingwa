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
import com.example.bingwahybrid.infrastructure.hybridconnect.network.HybridConnectWifiNetworkBinder
import com.example.bingwahybrid.infrastructure.hybridconnect.relay.contract.HybridConnectRelay
import com.example.bingwahybrid.infrastructure.hybridconnect.utils.toWsUrl
import com.google.gson.Gson
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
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
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeoutException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

private const val TAG = "HybridConnectWebSocketClientImpl"

@Singleton
class HybridConnectWebSocketClientImpl @Inject constructor(
    private val gson: Gson,
    private val settingsRepository: SettingsRepository,
    private val linkedDevicesRepository: LinkedDevicesRepository,
    private val connectionManager: ConnectionManager,
    private val relays: Set<@JvmSuppressWildcards HybridConnectRelay>,
    private val deviceIdProvider: DeviceIdProvider,
    private val deviceRepository: DeviceRepository,
    private val hybridConnectWifiNetworkBinder: HybridConnectWifiNetworkBinder,
) : HybridConnectWebSocketClient {

    private val client = HttpClient(OkHttp) {
        install(WebSockets) { pingInterval = 5.seconds }
        engine {
            preconfigured = OkHttpClient.Builder()
                .socketFactory(hybridConnectWifiNetworkBinder.wifiSocketFactory())
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val messageParser = DeviceMessageParser()

    private val connectionJobs = ConcurrentHashMap<String, Job>()
    private val sessions = ConcurrentHashMap<String, DefaultWebSocketSession>()
    private val reconnectFlags = ConcurrentHashMap<String, Boolean>()
    private val eventListeners = ConcurrentHashMap<String, MutableList<(DeviceMessage) -> Unit>>()

    init {
        relays.forEach { it.setup(this) }
    }

    override suspend fun connect(
        deviceId: String, wsUrl: String?, autoReconnect: Boolean
    ): Boolean {
        val urlToConnect = when {
            !wsUrl.isNullOrBlank() -> wsUrl.toWsUrl()
            else -> linkedDevicesRepository.getDevice(deviceId)?.url?.toWsUrl()
        }
        if (urlToConnect.isNullOrBlank()) return false

        connectionJobs.compute(deviceId) { _, existingJob ->
            if (existingJob != null && existingJob.isActive) {
                connectionManager.updateConnectionState(deviceId, ConnectionState.Reconnecting)
                reconnectFlags[deviceId] = true
                sessions[deviceId]?.cancel()
                return@compute existingJob
            }

            val newJob = scope.launch {
                try {
                    runConnectionLoop(deviceId, urlToConnect, autoReconnect)
                } finally {
                    connectionJobs.remove(deviceId, coroutineContext[Job])
                }
            }
            newJob
        }
        return true
    }

    private suspend fun runConnectionLoop(
        serverId: String,
        wsUrl: String?,
        autoReconnect: Boolean
    ) {
        var backoff = 1000L
        val maxBackoff = 5000L
        var reconnectEnabled = autoReconnect


        while (true) {
            var reconnectImmediately = false

            try {
                val rawUrl = linkedDevicesRepository.getDevice(serverId)?.url ?: wsUrl ?: break
                val currentUrl = rawUrl.toWsUrl()

                connectionManager.updateConnectionState(serverId, ConnectionState.Connecting)

                client.webSocket(urlString = currentUrl) {
                    val session = this
                    sessions[serverId] = session

                    try {
                        connectionManager.updateConnectionState(serverId, ConnectionState.Connected)
                        reconnectEnabled = true

                        relays.forEach { it.unregisterListeners() }
                        relays.forEach { it.registerListeners() }

                        sendConnectMessage(serverId, session)
                        backoff = 1000L
                        receiveLoop(serverId, session)
                    } finally {
                        sessions.remove(serverId, session)
                    }
                }

            } catch (e: CancellationException) {
                reconnectImmediately = reconnectFlags.remove(serverId) == true
                if (!reconnectImmediately) {
                    throw e
                }

                linkedDevicesRepository.getDevice(serverId)?.url ?: wsUrl ?: break
            } catch (e: Exception) {
                handleConnectionError(e, serverId)

                if (!reconnectEnabled) {
                    connectionManager.updateConnectionState(serverId, ConnectionState.Disconnected)
                    break
                }
            }

            if (!reconnectEnabled) break

            connectionManager.updateConnectionState(serverId, ConnectionState.Reconnecting)

            if (!reconnectImmediately) {
                delay(backoff)
                backoff = (backoff + 1000).coerceAtMost(maxBackoff)
            } else {
                backoff = 1000L
            }
        }

        connectionManager.updateConnectionState(serverId, ConnectionState.Disconnected)
    }

    private suspend fun receiveLoop(
        serverId: String, session: DefaultWebSocketSession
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

        val message = DeviceMessage.Builder().event("connect").source(deviceId, connectId)
            .destination(serverId).addPayload("deviceId", deviceId)
            .addPayload("connectId", connectId).addPayload("fcmToken", fcmToken)
            .addPayload("appName", appName).build()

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
        connectionJobs.remove(serverId)?.cancel()
        sessions.remove(serverId)?.let {
            try {
                it.close()
            } catch (_: Exception) {
            }
        }

        connectionManager.updateConnectionState(serverId, ConnectionState.Disconnected)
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

    private fun handleConnectionError(e: Exception, serverId: String) {
        when (e) {
            is SocketTimeoutException, is TimeoutException, is IOException -> {
                connectionManager.updateConnectionState(serverId, ConnectionState.Reconnecting)
            }

            else -> {
                connectionManager.updateConnectionState(
                    serverId, ConnectionState.FatalError(e.message ?: "Connection failed")
                )
            }
        }
    }

    private fun handleRemoteClose(serverId: String, reason: CloseReason?) {
        val code = reason?.code?.toInt()

        val state = if (code in 1000..1003 || code == 1006) ConnectionState.Disconnected
        else ConnectionState.FatalError("Connection closed by server")

        connectionManager.updateConnectionState(serverId, state)
    }

    override suspend fun reconnectAllLinkedDevices() {
        try {
            val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
            if (connectId.isBlank()) return

            val devices = linkedDevicesRepository.getAllLinkedDevices().first()
            for (device in devices) {
                if (device.url.isBlank()) continue
                runCatching {
                    connect(
                        deviceId = device.deviceId,
                        wsUrl = device.url.toWsUrl(),
                        autoReconnect = true,
                    )
                }.onFailure { e ->
                }
            }
        } catch (_: Exception) {
        }
    }

    override suspend fun cleanup() {
        disconnectAll()
        eventListeners.clear()
        scope.cancel()
        client.close()
    }
}