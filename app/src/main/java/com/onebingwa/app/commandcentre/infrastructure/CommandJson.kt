package com.onebingwa.app.commandcentre.infrastructure

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.onebingwa.app.commandcentre.domain.model.Command
import com.onebingwa.app.commandcentre.domain.model.CommandId
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.domain.model.DeviceEvent
import java.util.UUID

sealed interface InboundPublication {
    data class CommandPublication(val command: Command) : InboundPublication
    data class EventPublication(val event: DeviceEvent) : InboundPublication
}

fun JsonObject?.parseInboundPublication(gson: Gson): InboundPublication? {
    if (this == null) return null
    val commandName = stringOrNull("command")
    if (!commandName.isNullOrBlank()) {
        return InboundPublication.CommandPublication(parseCommand(commandName, gson))
    }
    val type = stringOrNull("type") ?: return null
    val event = parseEventOrNull(type, gson) ?: return null
    return InboundPublication.EventPublication(event)
}

private fun JsonObject.parseCommand(commandName: String, gson: Gson): Command {
    val name = CommandName.create(commandName)
    val payloadObject = get("payload")?.takeIf { it.isJsonObject }?.asJsonObject
    val rawCommandId = stringOrNull("command_id")
        ?: stringOrNull("commandId")
        ?: payloadObject.stringOrNull("command_id")
        ?: payloadObject.stringOrNull("commandId")
        ?: payloadObject.stringOrNull("transfer_id")
        ?: ""
    val payload = payloadObject.toPayloadMap(gson)
    return if (rawCommandId.isBlank()) {
        Command.reconstitute(
            id = CommandId.reconstitute(""),
            name = name,
            payload = payload,
        )
    } else {
        Command.create(
            id = rawCommandId,
            name = commandName,
            payload = payload,
        )
    }
}

private fun JsonObject.parseEventOrNull(type: String, gson: Gson): DeviceEvent? {
    val id = stringOrNull("id") ?: return null
    val timestamp = stringOrNull("timestamp") ?: return null
    if (has("payload") && get("payload")?.isJsonObject != true) return null
    return runCatching {
        DeviceEvent.create(
            id = id,
            type = type,
            timestamp = timestamp,
            payload = get("payload")?.takeIf { it.isJsonObject }?.asJsonObject.toPayloadMap(gson),
        )
    }.getOrNull()
}

private fun JsonObject?.toPayloadMap(gson: Gson): Map<String, Any?> {
    if (this == null) return emptyMap()
    @Suppress("UNCHECKED_CAST")
    return gson.fromJson(this, Map::class.java) as Map<String, Any?>
}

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

/** Server transaction id from command payload (`transaction_id` / `transactionId`). */
fun Map<String, Any?>?.remoteTransactionIdOrNull(): UUID? {
    val raw = stringOrNull("transaction_id") ?: stringOrNull("transactionId") ?: return null
    return runCatching { UUID.fromString(raw) }.getOrNull()
}

fun Map<String, Any?>?.commandNamespaceOrNull(): String? =
    stringOrNull("cluster_id") ?: stringOrNull("clusterId") ?: stringOrNull("namespace")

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
