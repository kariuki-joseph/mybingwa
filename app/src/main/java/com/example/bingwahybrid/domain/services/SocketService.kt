package com.example.bingwahybrid.domain.services

import kotlinx.coroutines.flow.StateFlow

interface SocketService {
    val isConnected: StateFlow<Boolean>
    fun connect()
    fun disconnect()
    fun sendMessage(event: String, data: Any)
    fun on(event: String, listener: (List<Any>) -> Unit)
    fun off(event: String)
    fun setOnNewMessageListener(listener: (message: String) -> Unit)
    fun setOnNewSiteLinkMessageListener(listener: (transactionId: String, message: String) -> Unit)
    fun cleanup()
}