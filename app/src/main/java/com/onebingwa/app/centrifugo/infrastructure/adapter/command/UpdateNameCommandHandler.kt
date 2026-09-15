package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.ports.inbound.DevicesPort
import javax.inject.Inject

private const val TAG = "Centrifugo.UpdateName"

/**
 * Payload: { "command": "update_device_name", "command_id": "<uuid>", "data": { "display_name": "Cedar" } }
 * OnePortal owner renamed this device; apply the assigned display name locally.
 * Device identity comes from the local cache / `device:{slug}` channel, not from data.
 * ClientAdapter acks envelope [command_id] via Centrifugo RPC `command.ack` after this handler succeeds.
 */
class UpdateNameCommandHandler @Inject constructor(
    private val devicesPort: DevicesPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 80

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.UPDATE_DEVICE_NAME, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val name =
            context.data.stringOrNull(CommandDataKeys.DISPLAY_NAME)
                ?: context.data.stringOrNull("name")
        if (name == null) {
            Log.w(TAG, "Missing data.display_name in payload: ${context.rawJson}")
            throw IllegalArgumentException("Missing data.display_name in update_device_name payload")
        }
        Log.i(TAG, "Applying assigned device name")
        devicesPort.applyAssignedName(name)
    }
}
