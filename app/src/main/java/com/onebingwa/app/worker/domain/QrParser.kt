package com.onebingwa.app.worker.domain

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonSyntaxException
import com.onebingwa.app.domain.utils.Constants
import java.nio.charset.StandardCharsets
import java.util.Base64

class QrParseException(message: String) : IllegalArgumentException(message)

object QrParser {
    private val allowedKeys = setOf("v", "u", "t")
    private val forbiddenKeys = setOf(
        "credential", "apiKey", "api_key", "key", "secret", "scopes",
        "businessId", "business_id", "deviceId", "device_id", "webhookUrl",
        "webhook_url", "k", "groupId", "group_id", "clusterId", "cluster_id", "namespace",
    )
    private val nakedToken = Regex("^[0-9a-f]{8}\\.[A-Za-z0-9_-]+$", RegexOption.IGNORE_CASE)
    private val base64ish = Regex("^[A-Za-z0-9_\\-+/=\\s]+$")

    fun parse(raw: String, apiBase: String = defaultApiBase()): QrPayload {
        val text = unwrapPayload(raw.trim())
        if (text.isEmpty()) throw QrParseException("Paste the QR JSON from the portal.")
        if (nakedToken.matches(text)) {
            return QrPayload(v = 1, u = normalizeBase(apiBase) + "/device-cluster-enrollments", t = text)
        }
        val value = decodeObject(text)
        val keys = value.entrySet().map { it.key }.toSet()
        if (keys.any { it in forbiddenKeys } || (keys - allowedKeys).isNotEmpty()) {
            throw QrParseException("QR must be { v, u, t } only")
        }
        val u = value.getAsString("u")?.trim().orEmpty()
        val t = value.getAsString("t")?.trim().orEmpty()
        if (u.isEmpty() || t.isEmpty()) throw QrParseException("QR must include u and t.")
        if (looksLikeCredential(t) || looksLikeCredential(u)) {
            throw QrParseException("QR must not contain a credential")
        }
        val v = if (value.has("v") && !value.get("v").isJsonNull) {
            value.get("v").asInt
        } else {
            1
        }
        return QrPayload(v = v, u = u.trimEnd('/'), t = t)
    }

    /**
     * Portal QR values are Base64-encoded JSON (`{v,u,t}`).
     * Still accepts plain JSON / nested JSON string / naked join tokens for older codes.
     */
    private fun unwrapPayload(raw: String): String {
        if (raw.isEmpty()) return raw
        if (raw.startsWith("{") || raw.startsWith("\"")) return raw
        if (nakedToken.matches(raw)) return raw
        val decoded = decodeBase64(raw) ?: return raw
        val trimmed = decoded.trim()
        return trimmed.ifEmpty { raw }
    }

    private fun decodeBase64(raw: String): String? {
        if (!base64ish.matches(raw) || raw.length < 8) return null
        val compact = raw.replace("\\s".toRegex(), "")
        val attempts = listOf(
            runCatching { Base64.getDecoder().decode(compact) },
            runCatching { Base64.getUrlDecoder().decode(compact) },
            runCatching {
                val padded = compact + "=".repeat((4 - compact.length % 4) % 4)
                Base64.getDecoder().decode(padded)
            },
            runCatching {
                val padded = compact + "=".repeat((4 - compact.length % 4) % 4)
                Base64.getUrlDecoder().decode(padded)
            },
        )
        for (attempt in attempts) {
            val bytes = attempt.getOrNull() ?: continue
            val text = String(bytes, StandardCharsets.UTF_8).trim()
            if (text.startsWith("{") || text.startsWith("\"") || nakedToken.matches(text)) {
                return text
            }
        }
        return null
    }

    private fun decodeObject(text: String): JsonObject {
        val first = parseElement(text)
        val unwrapped = if (first.isJsonPrimitive && first.asJsonPrimitive.isString) {
            parseElement(first.asString)
        } else {
            first
        }
        if (!unwrapped.isJsonObject) throw QrParseException("That is not valid QR JSON.")
        return unwrapped.asJsonObject
    }

    private fun parseElement(text: String): JsonElement {
        return try {
            JsonParser.parseString(text)
        } catch (_: JsonSyntaxException) {
            throw QrParseException("That is not valid QR JSON.")
        }
    }

    private fun JsonObject.getAsString(key: String): String? {
        if (!has(key) || get(key).isJsonNull) return null
        val el = get(key)
        return if (el.isJsonPrimitive) el.asString else null
    }

    private fun looksLikeCredential(value: String): Boolean =
        value.startsWith("dk_live_") || value.startsWith("dk_test_")

    private fun normalizeBase(value: String): String =
        value.trim().ifBlank { defaultApiBase() }.trimEnd('/')

    private fun defaultApiBase(): String = Constants.BASE_URL.trimEnd('/') + "/api/v1"
}
