package com.example.bingwahybrid.data.remote.socket

import com.example.bingwahybrid.domain.services.SocketService
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class SocketServiceImpl(serverUrl: String) : SocketService {
    private val socket: Socket = IO.socket(serverUrl)
    private val messageFlow = MutableSharedFlow<String>()

    override fun connect() {
        socket.on(Socket.EVENT_CONNECT) {
            println("Socket connected")
        }
        socket.on(Socket.EVENT_DISCONNECT) {
            println("Socket disconnected")
        }
        socket.on("message") { args ->
            if (args.isNotEmpty()) {
                messageFlow.tryEmit(args[0].toString())
            }
        }
        socket.connect()
    }

    override fun disconnect() {
        socket.disconnect()
    }

    override fun sendMessage(event: String, data: Any) {
        socket.emit(event, data)
    }

    override fun observeMessages(event: String) = messageFlow.asSharedFlow()
}
