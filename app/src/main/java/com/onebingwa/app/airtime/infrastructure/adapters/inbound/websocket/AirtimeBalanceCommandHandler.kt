package com.onebingwa.app.airtime.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.kubelet.domain.Kubelet
import javax.inject.Inject

private const val TAG = "Centrifugo.AirtimeBalance"

/**
 * Payload: { "command_id": "<uuid>", "command": "airtime.balance" }
 * Manual check-balance: force a USSD refresh regardless of the airtime diff.
 */
class AirtimeBalanceCommandHandler @Inject constructor(
    private val kubelet: Kubelet,
) : PrioritizedCommandHandler {
    override val priority: Int = 80
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        Log.i(TAG, "Manual airtime balance check")
        kubelet.reconcileAirtime(force = true)
    }

    companion object {
        const val COMMAND = "airtime.balance"
    }
}
