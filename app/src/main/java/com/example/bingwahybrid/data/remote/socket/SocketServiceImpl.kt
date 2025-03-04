package com.example.bingwahybrid.data.remote.socket

import android.util.Log
import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.enums.SocketEvent
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.services.SocketService
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TAG = "SocketServiceImpl"
private const val HEARTBEAT_INTERVAL = 10000L // Send heartbeat every 10 seconds
private const val HEARTBEAT_TIMEOUT = 30000L // Timeout if no response in 30 sec

class SocketServiceImpl(
    private val serverUrl: String,
    private val settingsRepository: SettingsRepository,
) : SocketService {
    private lateinit var socket: Socket
    private val eventListeners = mutableMapOf<String, (List<Any>) -> Unit>()
    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean>
        get() = _isConnected.asStateFlow()

    private var lastHeartbeatAckTime = System.currentTimeMillis()
    private var heartbeatJob: Job? = null

    override fun connect() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Trying to connect to socket...")
                val agentId = settingsRepository.getSetting(AppSetting.AGENT_ID)
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)
                if (agentId.isEmpty()) {
                    invokeListener(SocketEvent.EVENT_CONNECT_ERROR.name, listOf("You need to be logged in to use this feature"))
                    Log.d(TAG, "Agent not logged in. Could not connect")
                    throw Exception("Agent not logged in. Could not connect")
                }

                if (connectId.isEmpty()) {
                    invokeListener(SocketEvent.EVENT_CONNECT_ERROR.name, listOf("App cannot connect without a valid Connect ID"))
                    Log.d(TAG, "App Connect ID missing")
                    throw Exception("App cannot connect without a valid Connect ID")
                }

                val options = IO.Options().apply {
                    auth = mapOf(
                        "userId" to agentId,
                        "connectId" to connectId
                    )
                }

                Log.d(TAG, "Connecting to socket using params ${options.auth}")

                socket = IO.socket(serverUrl, options)

                socket.on(Socket.EVENT_CONNECT) {
                    Log.d(TAG, "Socket connected")
                    _isConnected.value = true
                    startHeartbeat()
                }
                socket.on(Socket.EVENT_DISCONNECT) {
                    println("Socket disconnected")
                    _isConnected.value = false
                    stopHeartbeat()
                }

                socket.on("heartbeat_ack") {
                    lastHeartbeatAckTime = System.currentTimeMillis()
                }

                registerDynamicEventListeners()
                socket.connect()
            } catch (e: Exception) {
                Log.e(TAG, e.message, e)
            }
        }
    }

    override fun disconnect() {
        if (::socket.isInitialized) {
            socket.disconnect()
        }
        stopHeartbeat()
    }

    override fun sendMessage(event: String, data: Any) {
        if (::socket.isInitialized) {
            socket.emit(event, data)
        }
    }

    private fun registerDynamicEventListeners() {
        eventListeners.forEach { (event, listener) ->
            socket.on(event) { args ->
                listener(args.toList())
            }
        }
    }

    override fun on(event: String, listener: (List<Any>) -> Unit) {
        if (!eventListeners.containsKey(event)) {
            Log.d(TAG,"Adding new socket event listener $event")
            eventListeners[event] = listener
            if (::socket.isInitialized && socket.connected()) {
                socket.on(event) { args ->
                    listener(args.toList())
                }
            } else {
                println("Socket is not connected yet. Event $event will be registered once connected.")
            }
        }
    }

    override fun off(event: String) {
        eventListeners.remove(event)
    }

    private fun invokeListener(event: String, data: List<Any>) {
        val listener = eventListeners[event]
        listener?.invoke(data)
    }

    private fun startHeartbeat() {
        heartbeatJob?.cancel() // Ensure only one job is running
        heartbeatJob = CoroutineScope(Dispatchers.IO).launch {
            while (isActive) {
                delay(HEARTBEAT_INTERVAL)
                if (::socket.isInitialized && socket.connected()) {
                    Log.d(TAG, "Sending heartbeat...")
                    socket.emit("heartbeat")

                    // Check if last heartbeat was acknowledged
                    if (System.currentTimeMillis() - lastHeartbeatAckTime > HEARTBEAT_TIMEOUT) {
                        Log.w(TAG, "Heartbeat timeout! Reconnecting...")
                        reconnect()
                    }
                }
            }
        }
    }

    private fun stopHeartbeat() {
        heartbeatJob?.cancel()
    }

    private fun reconnect() {
        disconnect()
        connect()
    }
}