package com.onebingwa.app.centrifugo.application.ports.outbound

interface TokenPort {
    suspend fun fetchConnectionToken(channels: List<String> = emptyList()): String

    suspend fun getStoredConnectionToken(): String?

    suspend fun clearConnectionToken()
}
