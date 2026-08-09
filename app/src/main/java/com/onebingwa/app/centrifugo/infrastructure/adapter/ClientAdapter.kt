package com.onebingwa.app.centrifugo.infrastructure.adapter

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.onebingwa.app.centrifugo.domain.dispatcher.CommandDispatcher
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.ConnectionState
import com.onebingwa.app.centrifugo.domain.model.Message
import com.onebingwa.app.centrifugo.domain.port.inbound.CentrifugoPort
import com.onebingwa.app.centrifugo.domain.port.outbound.ChannelIdentityPort
import com.onebingwa.app.centrifugo.domain.port.outbound.TokenPort
import com.onebingwa.app.centrifugo.infrastructure.UserFacingErrors
import com.onebingwa.app.domain.utils.Constants
import io.github.centrifugal.centrifuge.Client
import io.github.centrifugal.centrifuge.ConnectedEvent
import io.github.centrifugal.centrifuge.ConnectingEvent
import io.github.centrifugal.centrifuge.ConnectionTokenEvent
import io.github.centrifugal.centrifuge.ConnectionTokenGetter
import io.github.centrifugal.centrifuge.DisconnectedEvent
import io.github.centrifugal.centrifuge.ErrorEvent
import io.github.centrifugal.centrifuge.EventListener
import io.github.centrifugal.centrifuge.Options
import io.github.centrifugal.centrifuge.ServerPublicationEvent
import io.github.centrifugal.centrifuge.ServerSubscribedEvent
import io.github.centrifugal.centrifuge.ServerSubscribingEvent
import io.github.centrifugal.centrifuge.ServerUnsubscribedEvent
import io.github.centrifugal.centrifuge.TokenCallback
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.nio.charset.StandardCharsets
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "Centrifugo.ClientAdapter"

@Singleton
class ClientAdapter @Inject constructor(
    private val tokenPort: TokenPort,
    private val channelIdentityPort: ChannelIdentityPort,
    private val commandDispatcher: CommandDispatcher,
) : CentrifugoPort {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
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

    private val clientListener = object : EventListener() {
        override fun onConnecting(client: Client, event: ConnectingEvent) {
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
        }

        override fun onConnected(client: Client, event: ConnectedEvent) {
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
            Log.i(TAG, "Connected clientId=${event.client}")
        }

        override fun onDisconnected(client: Client, event: DisconnectedEvent) {
            _connectionState.value = ConnectionState.DISCONNECTED
            _statusMessage.value = "Disconnected"
        }

        override fun onError(client: Client, event: ErrorEvent) {
            Log.e(TAG, "Client error", event.error)
            failConnect(
                UserFacingErrors.of(
                    event.error?.message,
                    "Realtime connection failed. Please try again.",
                ),
            )
        }

        override fun onSubscribing(client: Client, event: ServerSubscribingEvent) {
            _connectionState.value = ConnectionState.CONNECTING
            _statusMessage.value = "Connecting…"
            Log.d(TAG, "Server subscribing to ${event.channel}")
        }

        override fun onSubscribed(client: Client, event: ServerSubscribedEvent) {
            _connectionState.value = ConnectionState.CONNECTED
            _statusMessage.value = "Connected"
            Log.i(TAG, "Server subscribed to ${event.channel}")
        }

        override fun onUnsubscribed(client: Client, event: ServerUnsubscribedEvent) {
            Log.d(TAG, "Server unsubscribed from ${event.channel}")
            if (_connectionState.value == ConnectionState.CONNECTED) {
                failConnect("Disconnected from realtime channel.")
            }
        }

        override fun onPublication(client: Client, event: ServerPublicationEvent) {
            handlePublication(event.channel, event.data)
        }
    }

    override suspend fun connect() {
        if (_connectionState.value == ConnectionState.CONNECTED ||
            _connectionState.value == ConnectionState.CONNECTING
        ) {
            return
        }

        val userId = channelIdentityPort.currentUserId()
        val channels = listOf("notifications:$userId")
        subscribedChannels = channels

        _connectionState.value = ConnectionState.CONNECTING
        _statusMessage.value = "Connecting…"

        val token = try {
            tokenPort.fetchConnectionToken(channels)
        } catch (e: TimeoutCancellationException) {
            failConnect("Token request timed out. Please try again.")
            throw Exception("Token request timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = UserFacingErrors.of(
                e.message,
                "Could not get a realtime token. Please try again.",
            )
            failConnect(message)
            throw Exception(message)
        }

        disconnectInternal()

        val options = Options().apply {
            setToken(token)
            setName(Constants.CLIENT_TYPE)
            setVersion(Constants.APP_VERSION)
            setTokenGetter(object : ConnectionTokenGetter() {
                override fun getConnectionToken(event: ConnectionTokenEvent, cb: TokenCallback) {
                    try {
                        val refreshed = runBlocking {
                            tokenPort.fetchConnectionToken(subscribedChannels)
                        }
                        cb.Done(null, refreshed)
                    } catch (e: Exception) {
                        Log.e(TAG, "Token refresh failed", e)
                        cb.Done(Exception("Could not refresh realtime token"), "")
                    }
                }
            })
        }

        val newClient = Client(Constants.CENTRIFUGO_WS_URL, options, clientListener)
        client = newClient
        newClient.connect()
    }

    override fun disconnect() {
        disconnectInternal()
        scope.launch {
            runCatching { tokenPort.clearConnectionToken() }
        }
        _connectionState.value = ConnectionState.DISCONNECTED
        _statusMessage.value = "Not connected"
    }

    private fun handlePublication(channel: String, data: ByteArray) {
        val raw = String(data, StandardCharsets.UTF_8)
        val parsed = runCatching { gson.fromJson(raw, JsonObject::class.java) }.getOrNull()
        val command = parsed?.get("command")?.takeIf { !it.isJsonNull }?.asString
        val dataElement = parsed?.get("data")
        val dataObject = dataElement?.takeIf { it.isJsonObject }?.asJsonObject
        val dataJson = dataElement?.takeIf { !it.isJsonNull }?.toString()
        val message = Message(
            channel = channel,
            command = command,
            dataJson = dataJson,
            rawJson = raw,
        )
        Log.i(TAG, "Message on $channel: $raw")
        scope.launch {
            _messages.emit(message)
            if (command.isNullOrBlank()) {
                Log.w(TAG, "Ignoring message without command")
                return@launch
            }
            try {
                commandDispatcher.dispatch(
                    CommandContext(
                        channel = channel,
                        command = command,
                        data = dataObject,
                        rawJson = raw,
                    ),
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to dispatch command=$command", e)
            }
        }
    }

    private fun failConnect(message: String) {
        disconnectInternal()
        scope.launch {
            runCatching { tokenPort.clearConnectionToken() }
        }
        _connectionState.value = ConnectionState.ERROR
        _statusMessage.value = message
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
