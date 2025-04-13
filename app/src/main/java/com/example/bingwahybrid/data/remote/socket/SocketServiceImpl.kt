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

class SocketServiceImpl(
    private val serverUrl: String,
    private val settingsRepository: SettingsRepository,
) : SocketService {
    private lateinit var socket: Socket
    private val eventListeners = mutableMapOf<String, (List<Any>) -> Unit>()
    private val _isConnected = MutableStateFlow(false)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    override fun connect() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Trying to connect to socket...")
                val agentId = settingsRepository.getSetting(AppSetting.AGENT_ID)
                val connectId = settingsRepository.getSetting(AppSetting.APP_CONNECT_ID)

                if (agentId.isEmpty() || connectId.isEmpty()) {
                    val error = if (agentId.isEmpty())
                        "You need to be logged in to use this feature"
                    else
                        "App cannot connect without a valid Connect ID"

                    invokeListener(SocketEvent.EVENT_CONNECT_ERROR.name, listOf(error))
                    throw Exception(error)
                }

                val options = IO.Options().apply {
                    auth = mapOf(
                        "userId" to agentId,
                        "connectId" to connectId
                    )

                    reconnection = true
                    reconnectionAttempts = Int.MAX_VALUE
                    reconnectionDelay = 1000
                    reconnectionDelayMax = 10000
                    timeout = 20000
                }

                socket = IO.socket(serverUrl, options)

                socket.on(Socket.EVENT_CONNECT) {
                    Log.d(TAG, "Socket connected")
                    _isConnected.value = true
                }

                socket.on(Socket.EVENT_DISCONNECT) {
                    Log.d(TAG, "Socket disconnected")
                    _isConnected.value = false
                }

                socket.connect()
            } catch (e: Exception) {
                Log.e(TAG, "Socket connection error: ${e.message}", e)
            }
        }
    }

    override fun disconnect() {
        if (::socket.isInitialized) {
            socket.disconnect()
        }
    }

    override fun sendMessage(event: String, data: Any) {
        if (::socket.isInitialized) {
            socket.emit(event, data)
        }
    }

    override fun on(event: String, listener: (List<Any>) -> Unit) {
        if (!eventListeners.containsKey(event)) {
            eventListeners[event] = listener
            if (::socket.isInitialized && socket.connected()) {
                socket.on(event) { args ->
                    listener(args.toList())
                }
            }
        }
    }

    override fun off(event: String) {
        eventListeners.remove(event)
    }

    private fun invokeListener(event: String, data: List<Any>) {
        eventListeners[event]?.invoke(data)
    }
}