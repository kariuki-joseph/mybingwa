package com.onebingwa.app.commands.domain.model

class Command private constructor(
    val id: CommandId,
    val name: CommandName,
    val data: Map<String, Any?>,
) {
    fun toContext(): CommandContext = CommandContext(command = name, data = data)

    companion object {
        fun create(
            id: String,
            name: String,
            data: Map<String, Any?> = emptyMap(),
        ): Command = Command(
            id = CommandId.create(id),
            name = CommandName.create(name),
            data = data,
        )

        fun reconstitute(
            id: CommandId,
            name: CommandName,
            data: Map<String, Any?> = emptyMap(),
        ): Command = Command(
            id = id,
            name = name,
            data = data,
        )
    }
}

data class CommandContext(
    val command: CommandName,
    val data: Map<String, Any?>,
)
