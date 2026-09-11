package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.kubelet.domain.Kubelet
import javax.inject.Inject

private const val TAG = "Centrifugo.AirtimeBalance"

/**
 * Payload: { "command": "airtime.balance", "command_id": "<uuid>" }
 * Manual check-balance: force a USSD refresh regardless of the airtime diff.
 */
class AirtimeBalanceCommandHandler @Inject constructor(
    private val kubelet: Kubelet,
) : PrioritizedCommandHandler {
    override val priority: Int = 80

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.AIRTIME_BALANCE, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        Log.i(TAG, "Manual airtime balance check")
        kubelet.reconcileAirtime(force = true)
    }
}
