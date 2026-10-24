package com.onebingwa.app.commandcentre.domain.model

class Command private constructor(
    val id: CommandId,
    val name: CommandName,
    val payload: Map<String, Any?>,
) {
    fun toContext(): CommandContext = CommandContext(
        command = name,
        payload = payload,
        id = id.takeIf { it.value.isNotBlank() },
    )

    companion object {
        fun create(
            id: String,
            name: String,
            payload: Map<String, Any?> = emptyMap(),
        ): Command = Command(
            id = CommandId.create(id),
            name = CommandName.create(name),
            payload = payload,
        )

        fun reconstitute(
            id: CommandId,
            name: CommandName,
            payload: Map<String, Any?> = emptyMap(),
        ): Command = Command(
            id = id,
            name = name,
            payload = payload,
        )
    }
}

data class CommandContext(
    val command: CommandName,
    val payload: Map<String, Any?>,
    /** Assignment/lease id for this scheduling decision; null when the envelope omitted it. */
    val id: CommandId? = null,
)