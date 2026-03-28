package com.example.bingwahybrid.domain.hybridconnect

import com.example.bingwahybrid.domain.messaging.model.DeviceMessage

interface HybridConnectWebSocketClient {
    suspend fun connect(
        deviceId: String,
        wsUrl: String? = null,
        autoReconnect: Boolean = true
    ): Boolean

    suspend fun disconnect(serverId: String)
    suspend fun disconnectAll()
    suspend fun unlinkServer(serverId: String)
    suspend fun sendMessage(serverId: String, message: DeviceMessage)
    fun onEvent(event: String, listener: (DeviceMessage) -> Unit)
    fun offEvent(event: String)
    suspend fun cleanup()
    suspend fun reconnectAllLinkedDevices()
}
