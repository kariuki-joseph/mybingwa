package com.example.bingwahybrid.domain.hybridconnect

import com.example.bingwahybrid.domain.qr.model.ConnectionPayload
import com.google.gson.JsonObject

interface HybridConnectWebSocketClient {
    suspend fun connect(wsUrl: String, payload: ConnectionPayload, autoReconnect: Boolean = true): Boolean
    suspend fun disconnect(serverId: String)
    suspend fun unlinkServer(serverId: String)
    suspend fun sendMessage(serverId: String, event: String, data: Any? = null)
    fun onEvent(event: String, listener: (JsonObject) -> Unit)
    fun offEvent(event: String)
    suspend fun cleanup()
}
