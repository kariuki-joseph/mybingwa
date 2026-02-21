package com.example.bingwahybrid.infrastructure.hybridconnect.utils
import java.security.MessageDigest

object ConnectionUtils {
    fun normalizeUrl(url: String): String {
        val secure = url.startsWith("https") || url.startsWith("wss")
        val protocol = if (secure) "wss://" else "ws://"
        val stripped = url.removePrefix("http://")
            .removePrefix("https://")
            .removePrefix("ws://")
            .removePrefix("wss://")

        val parts = stripped.split("/", limit = 2)
        val hostPort = parts[0]
        val path = if (parts.size > 1) "/${parts[1]}" else "/ws"

        val hostParts = hostPort.split(":")
        val host = hostParts[0]
        val port = hostParts.getOrNull(1) ?: if (secure) "443" else "80"

        return "$protocol$host:$port$path"
    }
    
    fun urlHash(wsUrl: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(wsUrl.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
}