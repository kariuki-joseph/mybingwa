package com.onebingwa.app.commandcentre.domain.model

@JvmInline
value class EventType private constructor(val value: String) {
    override fun toString(): String = value

    fun matches(other: EventType): Boolean = value.equals(other.value, ignoreCase = true)

    fun matches(wireType: String): Boolean = value.equals(wireType, ignoreCase = true)

    companion object {
        fun create(raw: String): EventType {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) { "type is required" }
            return EventType(trimmed)
        }
    }
}
