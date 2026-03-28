package com.example.bingwahybrid.infrastructure.hybridconnect.utils

fun String.toWsUrl(): String {
    if (isBlank()) return this
    return try {
        val secure = startsWith("https") || startsWith("wss")
        val protocol = if (secure) "wss://" else "ws://"
        val stripped = removePrefix("http://")
            .removePrefix("https://")
            .removePrefix("ws://")
            .removePrefix("wss://")

        val parts = stripped.split("/", limit = 2)
        val hostPort = parts[0]
        val path = if (parts.size > 1) "/${parts[1]}" else "/ws"

        val hostParts = hostPort.split(":")
        val host = hostParts[0]
        val port = hostParts.getOrNull(1) ?: if (secure) "443" else "80"

        "$protocol$host:$port$path"
    } catch (_: Exception) {
        this
    }
}
