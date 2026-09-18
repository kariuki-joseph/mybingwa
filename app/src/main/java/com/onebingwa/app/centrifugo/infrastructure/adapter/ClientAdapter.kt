package com.onebingwa.app.centrifugo.infrastructure.adapter

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.onebingwa.app.centrifugo.domain.dispatcher.CommandDispatcher
import com.onebingwa.app.centrifugo.domain.model.CentrifugoChannel
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.domain.model.Message
import com.onebingwa.app.ports.inbound.CentrifugoPort
import com.onebingwa.app.ports.outbound.TokenPort
import com.onebingwa.app.centrifugo.infrastructure.UserFacingErrors
import com.onebingwa.app.ports.inbound.DevicesPort
import com.onebingwa.app.kubelet.domain.Kubelet
import com.onebingwa.app.security.domain.JwtExpiry
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import com.onebingwa.app.successpatterns.application.ports.inbound.RefreshSuccessPatternConfig
import com.onebingwa.app.domain.utils.Constants
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.CommandDataKeys
import com.onebingwa.app.centrifugo.infrastructure.adapter.command.stringOrNull
import io.github.centrifugal.centrifuge.Client
import io.github.centrifugal.centrifuge.ConnectedEvent
import io.github.centrifugal.centrifuge.ConnectingEvent
import io.github.centrifugal.centrifuge.ConnectionTokenEvent
import io.github.centrifugal.centrifuge.ConnectionTokenGetter
import io.github.centrifugal.centrifuge.DisconnectedEvent
import io.github.centrifugal.centrifuge.ErrorEvent
import io.github.centrifugal.centrifuge.EventListener
import io.github.centrifugal.centrifuge.Options
import io.github.centrifugal.centrifuge.RPCResult
import io.github.centrifugal.centrifuge.ReplyError
import io.github.centrifugal.centrifuge.ResultCallback
import io.github.centrifugal.centrifuge.ServerPublicationEvent
import io.github.centrifugal.centrifuge.ServerSubscribedEvent
import io.github.centrifugal.centrifuge.ServerSubscribingEvent
import io.github.centrifugal.centrifuge.ServerUnsubscribedEvent
import io.github.centrifugal.centrifuge.TokenCallback
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.nio.charset.StandardCharsets
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

private const val TAG = "Centrifugo.ClientAdapter"
private const val MIN_RECONNECT_DELAY_MS = 500
private const val MAX_RECONNECT_DELAY_MS = 20_000
private const val APP_RECONNECT_BASE_MS = 1_000L
private const val APP_RECONNECT_MAX_MS = 30_000L
private const val ONLINE_LEASE_HEARTBEAT_MS = 20_000L

@Singleton
class ClientAdapter @Inject constructor(
    private val tokenPort: TokenPort,
    private val devicesPort: DevicesPort,
    private val kubelet: Kubelet,
    private val workerCredentials: WorkerCredentialPort,
    private val groupConfig: GroupConfigSynchronizer,
    private val commandDispatcher: CommandDispatcher,
    private val networkReconnectMonitor: NetworkReconnectMonitor,
    private val refreshSuccessPatternConfig: RefreshSuccessPatternConfig,
) : CentrifugoPort {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, error ->
            Log.e(TAG, "Uncaught Centrifugo coroutine failure", error)
        },
    )
    private val gson = Gson()

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _statusMessage = MutableStateFlow("Not connected")
    override val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    private val _messages = MutableSharedFlow<Message>(extraBufferCapacity = 64)
    override val messages: SharedFlow<Message> = _messages.asSharedFlow()

    @Volatile
    private var client: Client? = null

    @Volatile
    private var subscribedChannels: List<String> = emptyList()

    private val wantConnected = AtomicBoolean(false)
    private val reconnectAttempts = AtomicInteger(0)
    private var reconnectJob: Job? = null
    private var onlineLeaseJob: Job? = null
    private val openConnectionMutex = Mutex()

    private val clientListener = object : EventListener() {
        override fun onConnecting(client: Client, event: ConnectingEvent) {
            if (!wantConnected.get()) return
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
            Log.d(TAG, "Connecting: ${event.reason}")
        }

        override fun onConnected(client: Client, event: ConnectedEvent) {
            if (!wantConnected.get()) return
            reconnectAttempts.set(0)
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
            Log.i(TAG, "Connected clientId=${event.client}")
        }

        override fun onDisconnected(client: Client, event: DisconnectedEvent) {
            Log.i(TAG, "Disconnected code=${event.code} reason=${event.reason}")
            stopOnlineLeaseRenewal()
            notifyServerOffline()
            if (!wantConnected.get()) {
                _connectionState.value = ConnectionState.DISCONNECTED
                _statusMessage.value = "Not connected"
                return
            }
            // Terminal disconnect from SDK — schedule our own reconnect.
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
            scheduleReconnect("disconnected:${event.code}")
        }

        override fun onError(client: Client, event: ErrorEvent) {
            // Do not tear down the client; the SDK reconnects on recoverable errors.
            Log.e(TAG, "Client error", event.error)
            if (wantConnected.get()) {
                _connectionState.value = ConnectionState.CONNECTING
                _statusMessage.value = "Connecting…"
            }
        }

        override fun onSubscribing(client: Client, event: ServerSubscribingEvent) {
            if (!wantConnected.get()) return
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
            Log.d(TAG, "Server subscribing to ${event.channel}")
        }

        override fun onSubscribed(client: Client, event: ServerSubscribedEvent) {
            if (!wantConnected.get()) return
            reconnectAttempts.set(0)
            cancelReconnect()
            _connectionState.value = ConnectionState.CONNECTED
            _statusMessage.value = "Connected"
            Log.i(TAG, "Server subscribed to ${event.channel}")
            startOnlineLeaseRenewal()
            scope.launch {
                runCatching { refreshSuccessPatternConfig.execute() }
                    .onFailure { Log.w(TAG, "Success patterns sync failed", it) }
            }
        }

        override fun onUnsubscribed(client: Client, event: ServerUnsubscribedEvent) {
            Log.d(TAG, "Server unsubscribed from ${event.channel}")
        }

        override fun onPublication(client: Client, event: ServerPublicationEvent) {
            val raw = runCatching {
                String(event.data, StandardCharsets.UTF_8)
            }.getOrElse { "<binary ${event.data.size} bytes>" }
            Log.d(
                TAG,
                "Centrifugo message received channel=${event.channel} " +
                        "bytes=${event.data.size} offset=${event.offset} payload=$raw",
            )
            handlePublication(event.channel, event.data)
        }
    }

    override suspend fun connect() {
        wantConnected.set(true)
        val previousState = _connectionState.value
        if (previousState != ConnectionState.CONNECTED) {
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
        }
        networkReconnectMonitor.start(::onNetworkAvailable)
        if (previousState == ConnectionState.CONNECTED) {
            return
        }
        if (previousState == ConnectionState.CONNECTING && client != null) {
            return
        }
        cancelReconnect()
        reconnectAttempts.set(0)
        openConnection()
    }

    override fun disconnect() {
        wantConnected.set(false)
        cancelReconnect()
        stopOnlineLeaseRenewal()
        notifyServerOffline()
        reconnectAttempts.set(0)
        networkReconnectMonitor.stop()
        disconnectInternal()
        scope.launch {
            runCatching { tokenPort.clearConnectionToken() }
        }
        _connectionState.value = ConnectionState.DISCONNECTED
        _statusMessage.value = "Not connected"
    }

    override suspend fun refreshConnectionTokenIfNeeded(windowMs: Long) {
        if (!wantConnected.get()) return

        val channels = subscribedChannels.ifEmpty {
            runCatching { resolveChannels() }.getOrNull() ?: return
        }

        val stored = tokenPort.getStoredConnectionToken()
        if (!JwtExpiry.expiresWithin(stored, windowMs)) {
            Log.d(TAG, "Centrifugo JWT still within validity (outside refresh window)")
            return
        }

        Log.i(TAG, "Centrifugo JWT within refresh window — requesting new join token")
        val token = try {
            tokenPort.fetchConnectionToken(channels)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Proactive Centrifugo JWT refresh failed", e)
            throw e
        }

        val liveClient = client
        if (liveClient != null) {
            liveClient.setToken(token)
            Log.i(TAG, "Applied refreshed Centrifugo JWT to live client")
        }
    }

    override suspend fun ackCommand(commandId: String) {
        val id = commandId.trim()
        if (id.isEmpty()) {
            throw IllegalArgumentException("command_id is required")
        }

        val liveClient = client
            ?: throw IllegalStateException("Centrifugo client is not connected")
        val payload = gson.toJson(mapOf("command_id" to id))
            .toByteArray(StandardCharsets.UTF_8)

        val result = CompletableDeferred<Unit>()
        liveClient.rpc(
            "command.ack",
            payload,
        ) { error, _ ->
            when {
                result.isCompleted -> Unit
                error != null -> result.completeExceptionally(error)
                else -> result.complete(Unit)
            }
        }
        result.await()
    }

    private fun onNetworkAvailable() {
        if (!wantConnected.get()) return
        if (_connectionState.value == ConnectionState.CONNECTED) return
        if (_connectionState.value == ConnectionState.CONNECTING) return

        Log.i(TAG, "Network available — reconnecting")
        cancelReconnect()
        reconnectAttempts.set(0)
        _connectionState.value = ConnectionState.CONNECTING
        _statusMessage.value = "Connecting…"
        scope.launch {
            try {
                openConnection()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Network-triggered reconnect failed", e)
                if (wantConnected.get()) {
                    scheduleReconnect("network-reconnect-failed")
                }
            }
        }
    }

    private suspend fun openConnection() = openConnectionMutex.withLock {
        if (!wantConnected.get()) return
        if (_connectionState.value == ConnectionState.CONNECTED && client != null) return

        _connectionState.value = ConnectionState.CONNECTING
        _statusMessage.value = "Connecting…"

        val channels = try {
            resolveChannels()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = UserFacingErrors.of(e.message, "Could not prepare realtime channels")
            markError(message)
            if (wantConnected.get()) scheduleReconnect("channel-error")
            throw Exception(message)
        }

        val token = try {
            tokenPort.fetchConnectionToken(channels)
        } catch (e: TimeoutCancellationException) {
            markError("Token request timed out. Please try again.")
            if (wantConnected.get()) scheduleReconnect("token-timeout")
            throw Exception("Token request timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = UserFacingErrors.of(
                e.message,
                "Could not get a realtime token. Please try again.",
            )
            markError(message)
            if (wantConnected.get()) scheduleReconnect("token-error")
            throw Exception(message)
        }

        if (!wantConnected.get()) return

        disconnectInternal()

        val options = Options().apply {
            setToken(token)
            setName(Constants.CLIENT_TYPE)
            setVersion(Constants.APP_VERSION)
            setMinReconnectDelay(MIN_RECONNECT_DELAY_MS)
            setMaxReconnectDelay(MAX_RECONNECT_DELAY_MS)
            setTokenGetter(object : ConnectionTokenGetter() {
                override fun getConnectionToken(event: ConnectionTokenEvent, cb: TokenCallback) {
                    try {
                        val refreshed = runBlocking {
                            val stored = tokenPort.getStoredConnectionToken()
                            if (!JwtExpiry.expiresWithin(stored, JwtExpiry.REFRESH_WINDOW_MS) &&
                                !stored.isNullOrBlank()
                            ) {
                                stored
                            } else {
                                Log.i(TAG, "SDK requested Centrifugo JWT — fetching new join token")
                                tokenPort.fetchConnectionToken(subscribedChannels)
                            }
                        }
                        cb.Done(null, refreshed)
                    } catch (e: Exception) {
                        Log.e(TAG, "Centrifugo JWT refresh via token getter failed", e)
                        cb.Done(Exception("Could not refresh realtime token"), "")
                    }
                }
            })
        }

        val newClient = Client(Constants.CENTRIFUGO_WS_URL, options, clientListener)
        client = newClient
        newClient.connect()
    }

    private fun scheduleReconnect(reason: String) {
        if (!wantConnected.get()) return
        if (reconnectJob?.isActive == true) return

        val attempt = reconnectAttempts.getAndIncrement()
        val delayMs = min(
            APP_RECONNECT_MAX_MS,
            APP_RECONNECT_BASE_MS * (1L shl min(attempt, 5)),
        )
        Log.i(TAG, "Scheduling reconnect in ${delayMs}ms (attempt=$attempt reason=$reason)")

        reconnectJob = scope.launch {
            delay(delayMs)
            if (!isActive || !wantConnected.get()) return@launch
            try {
                openConnection()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Reconnect attempt failed", e)
                if (wantConnected.get()) {
                    scheduleReconnect("reconnect-failed")
                }
            }
        }
    }

    private fun cancelReconnect() {
        reconnectJob?.cancel()
        reconnectJob = null
    }

    private fun startOnlineLeaseRenewal() {
        if (onlineLeaseJob?.isActive == true) return

        onlineLeaseJob = scope.launch {
            while (isActive && wantConnected.get() &&
                _connectionState.value == ConnectionState.CONNECTED
            ) {
                runCatching { devicesPort.renewOnlineLease() }
                    .onFailure {
                        Log.w(TAG, "Online lease renewal failed", it)
                        // Cannot keep the online claim — flip server presence off immediately.
                        notifyServerOffline()
                    }
                runCatching { groupConfig.refreshProfiles() }
                    .onFailure { Log.w(TAG, "Group profile refresh failed", it) }
                if (wantConnected.get() && _connectionState.value == ConnectionState.CONNECTED) {
                    scope.launch {
                        val refreshed = runCatching { kubelet.reconcileAirtime() }
                            .onFailure { Log.w(TAG, "Airtime reconcile failed", it) }
                            .getOrDefault(false)
                        if (refreshed && wantConnected.get()) {
                            runCatching { devicesPort.renewOnlineLease() }
                                .onFailure { Log.w(TAG, "Online lease renewal failed", it) }
                        }
                    }
                }
                delay(ONLINE_LEASE_HEARTBEAT_MS)
            }
        }
    }

    private fun stopOnlineLeaseRenewal() {
        onlineLeaseJob?.cancel()
        onlineLeaseJob = null
    }

    private fun notifyServerOffline() {
        scope.launch {
            runCatching { devicesPort.markOffline() }
                .onFailure { Log.w(TAG, "Mark device offline failed", it) }
        }
    }

    private fun resolveChannels(): List<String> {
        if (!workerCredentials.hasWorkerCredential()) {
            throw Exception("Scan a group QR to join this device")
        }

        val device = devicesPort.getCachedCurrentDevice()
            ?: throw Exception("Scan a group QR to join this device")

        val channels = listOf(
            CentrifugoChannel.public(),
            CentrifugoChannel.device(device.slug),
        )

        subscribedChannels = channels
        Log.i(TAG, "Realtime channels prepared: $channels")
        return channels
    }

    private fun markError(message: String) {
        _connectionState.value = ConnectionState.ERROR
        _statusMessage.value = message
    }

    private fun handlePublication(channel: String, data: ByteArray) {
        val normalizedChannel = CentrifugoChannel.normalize(channel)
        val raw = String(data, StandardCharsets.UTF_8)
        val parsed = runCatching { gson.fromJson(raw, JsonObject::class.java) }.getOrNull()
        val command = parsed?.get("command")?.takeIf { !it.isJsonNull }?.asString
        val dataElement = parsed?.get("data")
        val dataObject = dataElement?.takeIf { it.isJsonObject }?.asJsonObject
        val dataJson = dataElement?.takeIf { !it.isJsonNull }?.toString()
        val message = Message(
            channel = normalizedChannel,
            command = command,
            dataJson = dataJson,
            rawJson = raw,
        )
        Log.d(
            TAG,
            "Centrifugo parsed message channel=$normalizedChannel command=$command data=$dataJson raw=$raw"
        )
        scope.launch {
            _messages.emit(message)
            if (command.isNullOrBlank()) {
                Log.w(TAG, "Ignoring message without command channel=$normalizedChannel raw=$raw")
                return@launch
            }
            ackReceivedCommand(parsed, dataObject, afterApply = false)
            try {
                Log.d(TAG, "Dispatching Centrifugo command=$command channel=$normalizedChannel")
                commandDispatcher.dispatch(
                    CommandContext(
                        channel = normalizedChannel,
                        command = command,
                        data = dataObject,
                        rawJson = raw,
                    ),
                )
                ackReceivedCommand(parsed, dataObject, afterApply = true)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to dispatch command=$command channel=$normalizedChannel", e)
            }
        }
    }

    private fun ackReceivedCommand(
        parsed: JsonObject?,
        dataObject: JsonObject?,
        afterApply: Boolean,
    ) {
        val command = parsed.stringOrNull("command")
        if (!Commands.requiresDeliveryAck(command)) {
            return
        }
        val ackAfterApply = Commands.ackAfterApply(command)
        if (ackAfterApply != afterApply) {
            return
        }

        val commandId = parsed.stringOrNull(CommandDataKeys.COMMAND_ID)
            ?: if (ackAfterApply) {
                null
            } else {
                dataObject.stringOrNull(CommandDataKeys.COMMAND_ID)
                    ?: dataObject.stringOrNull(CommandDataKeys.TRANSFER_ID)
            }
            ?: return

        scope.launch {
            var delayMs = 500L
            repeat(5) { attempt ->
                try {
                    ackCommand(commandId)
                    Log.d(TAG, "Acked command_id=$commandId")
                    return@launch
                } catch (e: CancellationException) {
                    throw e
                } catch (e: ReplyError) {
                    Log.w(
                        TAG,
                        "command.ack rejected code=${e.code} command_id=$commandId: ${e.message}",
                    )
                    if (e.code == 403 || e.code == 404 || e.code == 400) {
                        return@launch
                    }
                    delay(delayMs)
                    delayMs = min(delayMs * 2, 5_000L)
                } catch (e: Exception) {
                    Log.w(
                        TAG,
                        "command.ack failed attempt=${attempt + 1} command_id=$commandId",
                        e,
                    )
                    delay(delayMs)
                    delayMs = min(delayMs * 2, 5_000L)
                }
            }
        }
    }

    private fun disconnectInternal() {
        val existing = client
        client = null
        if (existing != null) {
            try {
                existing.disconnect()
            } catch (_: Exception) {
            }
            try {
                existing.close(2_000)
            } catch (_: Exception) {
            }
        }
    }
}
