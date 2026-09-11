package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.centrifugo.domain.port.outbound.UssdDialPort
import javax.inject.Inject

private const val TAG = "Centrifugo.UssdCommandHandler"

class UssdCommandHandler @Inject constructor(
    private val ussdDialPort: UssdDialPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.USSD, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val ussdCode = context.data.stringOrNull(CommandDataKeys.USSD_CODE)

        if (ussdCode == null) {
            Log.w(TAG, "Missing data.ussd in payload: ${context.rawJson}")
            return
        }

        val simSlot = context.data.intOrNull(CommandDataKeys.SIM_SLOT)?.takeIf { it in 1..2 }

        try {
            Log.i(TAG, "Dialing USSD from Centrifugo: $ussdCode simSlot=$simSlot")
            ussdDialPort.dial(ussdCode, simSlot)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to dial ussd code=$ussdCode", e)
        }
    }
}
