package com.onebingwa.app.commandcentre.infrastructure.adapters.inbound.fcm

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.onebingwa.app.commandcentre.infrastructure.adapters.inbound.centrifugo.CentrifugoCommandIngressAdapter
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "FcmCommandIngress"

/**
 * FCM data keys from backend [toFcmData]: `command_id`, `command`, `payload` (JSON string).
 * Same envelope as Centrifugo, so duplicate FCM+websocket deliveries share `command_id`.
 */
@Singleton
class FcmCommandIngressAdapter @Inject constructor(
    private val commandIngress: CentrifugoCommandIngressAdapter,
    private val gson: Gson,
) {
    suspend fun onMessage(data: Map<String, String>) {
        val command = data[COMMAND]?.trim().orEmpty()
        if (command.isEmpty()) {
            val raw = data[MESSAGE]?.trim().orEmpty()
            if (raw.isEmpty()) {
                Log.w(TAG, "Ignoring FCM message without command")
                return
            }
            commandIngress.onPublication(data[CHANNEL].orEmpty(), raw)
            return
        }

        val payloadRaw = data[PAYLOAD]
        val payload = if (payloadRaw.isNullOrBlank()) {
            JsonObject()
        } else {
            runCatching { gson.fromJson(payloadRaw, JsonObject::class.java) }
                .getOrNull()
                ?.takeIf { it.isJsonObject }
                ?: JsonObject()
        }

        val envelope = JsonObject()
        envelope.addProperty(COMMAND, command)
        val commandId = data[COMMAND_ID]?.trim()?.takeIf { it.isNotBlank() }
            ?: data[COMMAND_ID_CAMEL]?.trim()?.takeIf { it.isNotBlank() }
        if (commandId != null) {
            envelope.addProperty(COMMAND_ID, commandId)
        }
        envelope.add(PAYLOAD, payload)
        commandIngress.onPublication(data[CHANNEL].orEmpty(), gson.toJson(envelope))
    }

    private companion object {
        const val COMMAND = "command"
        const val COMMAND_ID = "command_id"
        const val COMMAND_ID_CAMEL = "commandId"
        const val PAYLOAD = "payload"
        const val MESSAGE = "message"
        const val CHANNEL = "channel"
    }
}
