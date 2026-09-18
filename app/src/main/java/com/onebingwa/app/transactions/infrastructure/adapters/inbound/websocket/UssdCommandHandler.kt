package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName
import com.onebingwa.app.commands.infrastructure.intOrNull
import com.onebingwa.app.commands.infrastructure.stringOrNull
import com.onebingwa.app.ports.outbound.UssdDialPort
import javax.inject.Inject

private const val TAG = "Centrifugo.UssdCommandHandler"

class UssdCommandHandler @Inject constructor(
    private val ussdDialPort: UssdDialPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val ussdCode = context.data.stringOrNull(UssdCommandDataKeys.USSD_CODE)

        if (ussdCode == null) {
            Log.w(TAG, "Missing data.ussd")
            return
        }

        val simSlot = context.data.intOrNull(UssdCommandDataKeys.SIM_SLOT)?.takeIf { it in 1..2 }

        try {
            Log.i(TAG, "Dialing USSD from Centrifugo: $ussdCode simSlot=$simSlot")
            ussdDialPort.dial(ussdCode, simSlot)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to dial ussd code=$ussdCode", e)
        }
    }

    companion object {
        const val COMMAND = "ussd"
    }
}
