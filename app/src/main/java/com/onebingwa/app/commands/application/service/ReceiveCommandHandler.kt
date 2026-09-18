package com.onebingwa.app.commands.application.service

import android.util.Log
import com.onebingwa.app.commands.application.ports.inbound.ReceiveCommand
import com.onebingwa.app.commands.application.ports.outbound.CommandAckPort
import com.onebingwa.app.commands.domain.model.AckPolicy
import com.onebingwa.app.commands.domain.model.Command
import com.onebingwa.app.commands.domain.model.CommandId
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "ReceiveCommand"

@Singleton
class ReceiveCommandHandler @Inject constructor(
    private val dispatcher: CommandDispatcher,
    private val ackPort: CommandAckPort,
) : ReceiveCommand {
    override suspend fun execute(command: Command) {
        val context = command.toContext()
        val handler = dispatcher.findHandler(context)
        val policy = handler?.ackPolicy ?: AckPolicy.OnReceipt

        if (policy == AckPolicy.OnReceipt) {
            ackSafely(command.id)
        }

        try {
            if (handler != null) {
                handler.handle(context)
            } else {
                Log.w(TAG, "No handler for command=${command.name}")
            }
            if (policy == AckPolicy.AfterApply) {
                ackSafely(command.id)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to dispatch command=${command.name} id=${command.id}", e)
        }
    }

    private suspend fun ackSafely(commandId: CommandId) {
        try {
            ackPort.ack(commandId)
            Log.d(TAG, "Acked command_id=$commandId")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to ack command_id=$commandId", e)
        }
    }
}
