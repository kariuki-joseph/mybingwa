package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.centrifugo.domain.port.outbound.UssdDialPort
import javax.inject.Inject

private const val TAG = "Centrifugo.UssdRunCommandHandler"

/**
 * Plain USSD dial with no offer inference.
 * Payload: { "command": "ussd.run", "data": { "ussd": "*144#", "sim_slot": 1 } }
 * `sim_slot` is optional (1 or 2). When omitted, the app's configured USSD SIM is used.
 */
class UssdRunCommandHandler @Inject constructor(
    private val ussdDialPort: UssdDialPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.USSD_RUN, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val ussdCode = context.data.stringOrNull(CommandDataKeys.USSD_CODE)

        if (ussdCode == null) {
            Log.w(TAG, "Missing data.ussd in payload: ${context.rawJson}")
            return
        }

        val simSlot = context.data.intOrNull(CommandDataKeys.SIM_SLOT)?.takeIf { it in 1..2 }

        try {
            Log.i(TAG, "Dialing plain USSD from Centrifugo: $ussdCode simSlot=$simSlot")
            ussdDialPort.dial(ussdCode, simSlot)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to dial ussd.run code=$ussdCode", e)
        }
    }
}
