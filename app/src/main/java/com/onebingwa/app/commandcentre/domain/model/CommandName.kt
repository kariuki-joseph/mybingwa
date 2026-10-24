package com.onebingwa.app.commandcentre.domain.model

@JvmInline
value class CommandName private constructor(val value: String) {
    override fun toString(): String = value

    fun matches(other: CommandName): Boolean = value.equals(other.value, ignoreCase = true)

    fun matches(wireName: String): Boolean = value.equals(wireName, ignoreCase = true)

    companion object {
        fun create(raw: String): CommandName {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) { "command name is required" }
            return CommandName(trimmed)
        }

        fun reconstitute(value: String): CommandName = CommandName(value)
    }
}
