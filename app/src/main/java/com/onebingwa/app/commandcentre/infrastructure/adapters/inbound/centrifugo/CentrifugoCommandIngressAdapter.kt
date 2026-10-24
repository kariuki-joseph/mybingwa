package com.onebingwa.app.commandcentre.infrastructure.adapters.inbound.centrifugo

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commandcentre.application.ports.inbound.ReceiveEvent
import com.onebingwa.app.commandcentre.infrastructure.InboundPublication
import com.onebingwa.app.commandcentre.infrastructure.parseInboundPublication
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "CentrifugoCommandIngress"

@Singleton
class CentrifugoCommandIngressAdapter @Inject constructor(
    private val receiveCommand: ReceiveCommand,
    private val receiveEvent: ReceiveEvent,
    private val gson: Gson,
) {
    suspend fun onPublication(channel: String, rawJson: String) {
        val parsed = runCatching { gson.fromJson(rawJson, JsonObject::class.java) }.getOrNull()
        val publication = try {
            parsed.parseInboundPublication(gson)
        } catch (e: IllegalArgumentException) {
            Log.e(TAG, "Rejecting invalid publication channel=$channel: ${e.message}")
            return
        }

        when (publication) {
            is InboundPublication.EventPublication -> receiveEvent.execute(publication.event)
            is InboundPublication.CommandPublication -> receiveCommand.execute(publication.command)
            null -> Log.w(TAG, "Ignoring publication channel=$channel")
        }
    }
}
