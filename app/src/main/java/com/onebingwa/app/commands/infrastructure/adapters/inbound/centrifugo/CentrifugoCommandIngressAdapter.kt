package com.onebingwa.app.commands.infrastructure.adapters.inbound.centrifugo

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.onebingwa.app.commands.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commands.domain.model.Command
import com.onebingwa.app.commands.infrastructure.stringOrNull
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "CentrifugoCommandIngress"

@Singleton
class CentrifugoCommandIngressAdapter @Inject constructor(
    private val receiveCommand: ReceiveCommand,
    private val gson: Gson,
) {
    suspend fun onPublication(channel: String, rawJson: String) {
        val parsed = runCatching { gson.fromJson(rawJson, JsonObject::class.java) }.getOrNull()
        val commandName = parsed.stringOrNull("command")
        if (commandName.isNullOrBlank()) {
            Log.w(TAG, "Ignoring publication without command channel=$channel")
            return
        }

        val dataObject = parsed?.get("data")?.takeIf { it.isJsonObject }?.asJsonObject
        val rawCommandId = parsed.stringOrNull(COMMAND_ID)
            ?: dataObject.stringOrNull(COMMAND_ID)
            ?: dataObject.stringOrNull(TRANSFER_ID)
            ?: ""

        @Suppress("UNCHECKED_CAST")
        val dataMap: Map<String, Any?> = if (dataObject == null) {
            emptyMap()
        } else {
            gson.fromJson(dataObject, Map::class.java) as Map<String, Any?>
        }

        val command = try {
            Command.create(
                id = rawCommandId,
                name = commandName,
                data = dataMap,
            )
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Rejecting invalid command name=$commandName channel=$channel: ${e.message}")
            return
        }

        receiveCommand.execute(command)
    }

    private companion object {
        const val COMMAND_ID = "command_id"
        const val TRANSFER_ID = "transfer_id"
    }
}
