package com.onebingwa.app.commands.infrastructure

import com.google.gson.JsonObject

fun JsonObject?.stringOrNull(key: String): String? {
    if (this == null) return null
    return get(key)?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asString?.trim()
        ?.takeIf { it.isNotBlank() }
}

fun Map<String, Any?>?.stringOrNull(key: String): String? {
    val value = this?.get(key) ?: return null
    return when (value) {
        is String -> value.trim().takeIf { it.isNotBlank() }
        is Number, is Boolean -> value.toString()
        else -> null
    }
}

fun Map<String, Any?>?.commandNamespaceOrNull(): String? =
    stringOrNull("cluster_id") ?: stringOrNull("namespace")

fun Map<String, Any?>?.intOrNull(key: String): Int? {
    val value = this?.get(key) ?: return null
    return when (value) {
        is Number -> value.toInt()
        is String -> value.trim().toIntOrNull()
        else -> null
    }
}

fun Map<String, Any?>?.stringListOrEmpty(key: String): List<String> {
    val value = this?.get(key) ?: return emptyList()
    return when (value) {
        is List<*> -> value.mapNotNull { item ->
            when (item) {
                is String -> item.trim().takeIf { it.isNotBlank() }
                is Number, is Boolean -> item.toString()
                else -> null
            }
        }

        is String -> value.trim().takeIf { it.isNotBlank() }?.let { listOf(it) }.orEmpty()
        else -> emptyList()
    }
}
