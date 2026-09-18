package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.AckPolicy
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName
import com.onebingwa.app.commands.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commands.infrastructure.intOrNull
import com.onebingwa.app.commands.infrastructure.stringOrNull
import com.onebingwa.app.ports.outbound.SendMoneyPort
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
        val data = context.data

        val offerCode = data.stringOrNull(OFFER_CODE) ?: COMMAND
        val phone = data.stringOrNull(PHONE)
        if (phone == null) {
            Log.w(TAG, "Missing data.phone")
            return
        }

        val amount = data.intOrNull(AMOUNT)
        if (amount == null || amount <= 0) {
            Log.w(TAG, "Missing or invalid data.amount")
            return
        }

        val transferId = data.stringOrNull(TRANSFER_ID)
        if (transferId == null) {
            Log.w(TAG, "Missing data.transfer_id")
            return
        }

        val namespace = data.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing data.cluster_id")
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
