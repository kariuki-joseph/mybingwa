package com.example.bingwahybrid.domain.hybridconnect

import com.example.bingwahybrid.domain.hybridconnect.enums.ConnectionState
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.StateFlow

interface HybridConnectWebSocketClient {
    val connectionStates: Map<String, StateFlow<ConnectionState>>
    suspend fun connect(connectId: String, appName: String): Boolean
    suspend fun connectFromQr(encryptedQrCode: String, connectId: String, appName: String)
    suspend fun disconnect()
    suspend fun unlinkServer(serverId: String)
    suspend fun sendMessage(event: String, connectId: String, data: Any? = null)
    suspend fun sendMessage(serverId: String, event: String, connectId: String, data: Any? = null)
    fun onEvent(event: String, listener: (JsonObject) -> Unit)
    fun offEvent(event: String)
    suspend fun getUrlForDeviceId(deviceId: String): String?
    suspend fun cleanup()
}
