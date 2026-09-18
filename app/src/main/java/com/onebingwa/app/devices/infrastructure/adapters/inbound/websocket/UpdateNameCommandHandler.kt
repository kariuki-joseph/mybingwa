package com.onebingwa.app.devices.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.AckPolicy
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName
import com.onebingwa.app.commands.infrastructure.stringOrNull
import com.onebingwa.app.ports.inbound.DevicesPort
import javax.inject.Inject

private const val TAG = "Centrifugo.UpdateName"

/**
 * Payload: { "command": "update_device_name", "command_id": "<uuid>", "data": { "display_name": "Cedar" } }
 * OnePortal owner renamed this device; apply the assigned display name locally.
 * Device identity comes from the local cache / `device:{slug}` channel, not from data.
 */
class UpdateNameCommandHandler @Inject constructor(
    private val devicesPort: DevicesPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 80
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)
    override val ackPolicy: AckPolicy = AckPolicy.AfterApply

    override suspend fun handle(context: CommandContext) {
        val name =
            context.data.stringOrNull(DISPLAY_NAME)
                ?: context.data.stringOrNull("name")
        if (name == null) {
            Log.w(TAG, "Missing data.display_name")
            throw IllegalArgumentException("Missing data.display_name in update_device_name payload")
        }
        Log.i(TAG, "Applying assigned device name")
        devicesPort.applyAssignedName(name)
    }

    companion object {
        const val COMMAND = "update_device_name"
        private const val DISPLAY_NAME = "display_name"
    }
}
