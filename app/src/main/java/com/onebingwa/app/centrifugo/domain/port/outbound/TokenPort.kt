package com.onebingwa.app.centrifugo.domain.port.outbound

interface TokenPort {
    suspend fun fetchConnectionToken(channels: List<String> = emptyList()): String

    suspend fun getStoredConnectionToken(): String?

    suspend fun clearConnectionToken()
}
