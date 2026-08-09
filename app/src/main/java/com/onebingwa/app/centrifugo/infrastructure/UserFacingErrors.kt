package com.onebingwa.app.centrifugo.infrastructure

object UserFacingErrors {
    private val ipv4 = Regex("""\b(?:\d{1,3}\.){3}\d{1,3}\b""")
    private val ipv6 = Regex("""\b(?:[0-9a-fA-F]{0,4}:){2,7}[0-9a-fA-F]{0,4}\b""")
    private val javaPackage = Regex(
        """\b(?:io|com|org|net|java|javax|kotlin|androidx|android)\.[A-Za-z0-9_.$]+\b""",
    )
    private val hostname = Regex(
        """\b(?:[a-zA-Z0-9-]+\.)+(?:com|net|org|io|co|ke|dev|app|local)\b""",
        RegexOption.IGNORE_CASE,
    )

    fun of(raw: String?, fallback: String = "Something went wrong. Please try again."): String {
        val message = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return fallback
        val lower = message.lowercase()

        when {
            "timed out" in lower || "timeout" in lower ->
                return "Connection timed out. Please try again."
            "unknown channel" in lower ->
                return "Realtime channel is unavailable. Please try again later."
            "already subscribed" in lower ->
                return "Already connected to realtime channel."
            "permission denied" in lower ->
                return "Not allowed to join this channel."
            "unauthorized" in lower || "unauthorised" in lower || "401" in lower ->
                return "Session expired. Please sign in again."
            "empty centrifugo token" in lower || "empty messaging token" in lower ->
                return "Could not get a realtime token. Please try again."
            "failed to get centrifugo token" in lower || "failed to issue messaging token" in lower ->
                return "Could not get a realtime token. Please try again."
            "token request timed out" in lower ->
                return "Token request timed out. Please try again."
        }

        if (looksTechnical(message)) return fallback
        return message
    }

    private fun looksTechnical(message: String): Boolean {
        if (message.contains('\n')) return true
        if ("exception" in message.lowercase()) return true
        if ("caused by" in message.lowercase()) return true
        if (javaPackage.containsMatchIn(message)) return true
        if (ipv4.containsMatchIn(message)) return true
        if (ipv6.containsMatchIn(message)) return true
        if (hostname.containsMatchIn(message)) return true
        if (message.count { it == '.' } >= 3 && message.any { it.isWhitespace().not() && !it.isLetterOrDigit() && it !in " .:-'()" }) {
            return true
        }
        return false
    }
}
