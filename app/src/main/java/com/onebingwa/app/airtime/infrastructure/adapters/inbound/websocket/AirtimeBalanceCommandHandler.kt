package com.onebingwa.app.airtime.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.kubelet.domain.Kubelet
import javax.inject.Inject

private const val TAG = "Centrifugo.AirtimeBalance"

class AirtimeBalanceCommandHandler @Inject constructor(
    private val kubelet: Kubelet,
) : PrioritizedCommandHandler {
    override val priority: Int = 80
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        Log.i(TAG, "Manual airtime balance check")
        kubelet.invalidateAirtime()
    }

    companion object {
        const val COMMAND = "airtime.balance"
    }
}
