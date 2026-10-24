package com.onebingwa.app.commandcentre.domain.model

@JvmInline
value class EventId private constructor(val value: String) {
    override fun toString(): String = value

    companion object {
        fun create(raw: String): EventId {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) { "id is required" }
            return EventId(trimmed)
        }
    }
}
