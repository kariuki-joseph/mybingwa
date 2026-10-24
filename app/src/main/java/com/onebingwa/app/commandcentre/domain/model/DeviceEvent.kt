package com.onebingwa.app.commandcentre.domain.model

import java.time.Instant

class DeviceEvent private constructor(
    val id: EventId,
    val type: EventType,
    val timestamp: String,
    val payload: Map<String, Any?>,
) {
    companion object {
        fun create(
            id: String,
            type: String,
            timestamp: String,
            payload: Map<String, Any?> = emptyMap(),
        ): DeviceEvent {
            val trimmedTimestamp = timestamp.trim()
            require(trimmedTimestamp.isNotEmpty()) { "timestamp is required" }
            require(runCatching { Instant.parse(trimmedTimestamp) }.isSuccess) {
                "timestamp must be ISO-8601"
            }
            return DeviceEvent(
                id = EventId.create(id),
                type = EventType.create(type),
                timestamp = trimmedTimestamp,
                payload = payload,
            )
        }
    }
}
