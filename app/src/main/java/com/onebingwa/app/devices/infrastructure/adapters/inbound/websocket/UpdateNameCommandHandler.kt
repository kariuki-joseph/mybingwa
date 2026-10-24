package com.onebingwa.app.devices.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.AckPolicy
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.stringOrNull
import com.onebingwa.app.devices.application.ports.inbound.DevicesPort
import javax.inject.Inject

private const val TAG = "Centrifugo.UpdateName"

/**
 * Payload: { "command_id": "<uuid>", "command": "update_device_name", "payload": { "display_name": "Cedar" } }
 * OnePortal owner renamed this device; apply the assigned display name locally.
 * Device identity comes from the local cache, not from payload.
 */
class UpdateNameCommandHandler @Inject constructor(
    private val devicesPort: DevicesPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 80
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)
    override val ackPolicy: AckPolicy = AckPolicy.AfterApply

    override suspend fun handle(context: CommandContext) {
        val name =
            context.payload.stringOrNull(DISPLAY_NAME)
                ?: context.payload.stringOrNull("name")
        if (name == null) {
            Log.w(TAG, "Missing payload.display_name")
            throw IllegalArgumentException("Missing payload.display_name in update_device_name payload")
        }
        Log.i(TAG, "Applying assigned device name")
        devicesPort.applyAssignedName(name)
    }

    companion object {
        const val COMMAND = "update_device_name"
        private const val DISPLAY_NAME = "display_name"
    }
}
