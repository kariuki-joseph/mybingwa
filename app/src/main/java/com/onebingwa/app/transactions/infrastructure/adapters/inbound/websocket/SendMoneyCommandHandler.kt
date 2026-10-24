package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commandcentre.infrastructure.intOrNull
import com.onebingwa.app.commandcentre.infrastructure.stringOrNull
import com.onebingwa.app.transactions.application.ports.outbound.SendMoneyPort
import javax.inject.Inject

private const val TAG = "Centrifugo.SendMoneyCommandHandler"

/**
 * Backend `cluster_id` is ingested as app-level [namespace].
 */
class SendMoneyCommandHandler @Inject constructor(
    private val sendMoneyPort: SendMoneyPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val payload = context.payload

        val offerCode = payload.stringOrNull(OFFER_CODE) ?: COMMAND
        val phone = payload.stringOrNull(PHONE)
        if (phone == null) {
            Log.w(TAG, "Missing payload.phone")
            return
        }

        val amount = payload.intOrNull(AMOUNT)
        if (amount == null || amount <= 0) {
            Log.w(TAG, "Missing or invalid payload.amount")
            return
        }

        val transferId = payload.stringOrNull(TRANSFER_ID)
        if (transferId == null) {
            Log.w(TAG, "Missing payload.transfer_id")
            return
        }

        val namespace = payload.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing payload.cluster_id")
            return
        }

        try {
            sendMoneyPort.send(
                offerCode = offerCode,
                phone = phone,
                amount = amount,
                transferId = transferId,
                namespace = namespace,
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send_money transfer_id=$transferId namespace=$namespace", e)
        }
    }

    companion object {
        const val COMMAND = "send_money"
        private const val OFFER_CODE = "offer_code"
        private const val PHONE = "phone"
        private const val AMOUNT = "amount"
        private const val TRANSFER_ID = "transfer_id"
    }
}
