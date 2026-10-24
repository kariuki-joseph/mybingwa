package com.onebingwa.app.commandcentre.domain.model

@JvmInline
value class CommandId private constructor(val value: String) {
    override fun toString(): String = value

    companion object {
        fun create(raw: String): CommandId {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) { "command_id is required" }
            return CommandId(trimmed)
        }

        fun reconstitute(value: String): CommandId = CommandId(value)
    }
}
