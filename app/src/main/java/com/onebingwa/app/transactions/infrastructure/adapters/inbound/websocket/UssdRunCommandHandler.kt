package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.intOrNull
import com.onebingwa.app.commandcentre.infrastructure.stringOrNull
import com.onebingwa.app.transactions.application.ports.outbound.UssdDialPort
import javax.inject.Inject

private const val TAG = "Centrifugo.UssdRunCommandHandler"

/**
 * Plain USSD dial with no offer inference.
 * Payload: { "command_id": "<uuid>", "command": "ussd.run", "payload": { "ussd": "*144#", "sim_slot": 1 } }
 * `sim_slot` is optional (1 or 2). When omitted, the app's configured USSD SIM is used.
 */
class UssdRunCommandHandler @Inject constructor(
    private val ussdDialPort: UssdDialPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val ussdCode = context.payload.stringOrNull(UssdCommandDataKeys.USSD_CODE)

        if (ussdCode == null) {
            Log.w(TAG, "Missing payload.ussd")
            return
        }

        val simSlot = context.payload.intOrNull(UssdCommandDataKeys.SIM_SLOT)?.takeIf { it in 1..2 }

        try {
            Log.i(TAG, "Dialing plain USSD from Centrifugo: $ussdCode simSlot=$simSlot")
            ussdDialPort.dial(ussdCode, simSlot)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to dial ussd.run code=$ussdCode", e)
        }
    }

    companion object {
        const val COMMAND = "ussd.run"
    }
}
