package com.onebingwa.app.worker.domain

import java.util.UUID

/**
 * Isolation key for per-cluster cached rows: `namespace/catalogOfferId`.
 * [namespace] is the joined group's UUID. Local (no current group) rows use [LOCAL].
 */
object GroupResourceId {
    const val LOCAL = ""

    fun encode(namespace: String, offerId: UUID): String =
        if (namespace.isBlank()) offerId.toString() else "$namespace/$offerId"

    fun parse(raw: String): Key? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        val slash = trimmed.indexOf('/')
        if (slash <= 0 || slash == trimmed.lastIndex) {
            val id = runCatching { UUID.fromString(trimmed) }.getOrNull() ?: return null
            return Key(namespace = LOCAL, offerId = id, namespaced = false)
        }
        val namespace = trimmed.substring(0, slash)
        val id = runCatching { UUID.fromString(trimmed.substring(slash + 1)) }.getOrNull()
            ?: return null
        return Key(namespace = namespace, offerId = id, namespaced = true)
    }

    data class Key(
        val namespace: String,
        val offerId: UUID,
        val namespaced: Boolean,
    )
}

/** Current isolation key: joined group UUID, or [GroupResourceId.LOCAL] when none. */
fun WorkerCredentialPort.currentNamespace(): String =
    getClusterId()?.takeIf { it.isNotBlank() } ?: GroupResourceId.LOCAL
