package com.example.bingwahybrid.data.remote.socket

import com.example.bingwahybrid.domain.enums.AppSetting
import com.example.bingwahybrid.domain.repository.PrefsRepository
import com.example.bingwahybrid.domain.services.SocketService
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SocketServiceImpl(
    private val serverUrl: String,
    private val prefsRepository: PrefsRepository,
) : SocketService {
    private lateinit var socket: Socket
    private val eventListeners = mutableMapOf<String, (List<Any>) -> Unit>()

    override fun connect() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val agentId = prefsRepository.getSetting(AppSetting.AGENT_ID)
                if (agentId.isEmpty()) {
                    throw Exception("You are not logged in. Could not connect to socket")
                }

                val options = IO.Options().apply {
                    auth = mapOf("userId" to agentId)
                }

                socket = IO.socket(serverUrl, options)

                socket.on(Socket.EVENT_CONNECT) {
                    println("Socket connected")
                }
                socket.on(Socket.EVENT_DISCONNECT) {
                    println("Socket disconnected")
                }
                registerDynamicEventListeners()
                socket.connect()
            } catch (e: Exception) {
                println("Error initializing socket: ${e.message}")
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

    private fun registerDynamicEventListeners() {
        eventListeners.forEach { (event, listener) ->
            socket.on(event) { args ->
                listener(args.toList())
            }
        }
    }

    override fun on(event: String, listener: (List<Any>) -> Unit) {
        if (!eventListeners.containsKey(event)) {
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
}