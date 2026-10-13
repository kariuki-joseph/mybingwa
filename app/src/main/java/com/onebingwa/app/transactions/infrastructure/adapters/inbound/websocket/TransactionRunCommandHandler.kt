package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commandcentre.infrastructure.intOrNull
import com.onebingwa.app.commandcentre.infrastructure.remoteTransactionIdOrNull
import com.onebingwa.app.commandcentre.infrastructure.stringListOrEmpty
import com.onebingwa.app.commandcentre.infrastructure.stringOrNull
import com.onebingwa.app.offers.application.ports.outbound.OfferRunPort
import javax.inject.Inject

private const val TAG = "Centrifugo.TransactionRunCommandHandler"

/**
 * Payload:
 * {
 *   "command_id": "<uuid>",
 *   "command": "transaction.run",
 *   "payload": {
 *     "transaction_id": "<uuid>",
 *     "offer_code": "ocr",
 *     "phone_numbers": ["0712345678"],
 *     "amount": 50,
 *     "cluster_id": "<uuid>"
 *   }
 * }
 *
 * Payment-routed offer work. Backend `cluster_id` is ingested as app-level [namespace].
 * `transaction_id` is the durable server workload id; envelope `command_id` is the assignment lease.
 */
class TransactionRunCommandHandler @Inject constructor(
    private val offerRunPort: OfferRunPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val payload = context.payload

        val offerCode = payload.stringOrNull(OFFER_CODE)
        if (offerCode == null) {
            Log.w(TAG, "Missing payload.offer_code")
            return
        }

        val phoneNumbers = payload.stringListOrEmpty(PHONE_NUMBERS)
        if (phoneNumbers.isEmpty()) {
            Log.w(TAG, "Missing or empty payload.phone_numbers")
            return
        }

        val amount = payload.intOrNull(AMOUNT)
        val namespace = payload.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing payload.cluster_id")
            return
        }

        val remoteTransactionId = payload.remoteTransactionIdOrNull()
        val commandId = context.id?.value

        try {
            offerRunPort.run(
                offerCode = offerCode,
                phoneNumbers = phoneNumbers,
                amount = amount,
                namespace = namespace,
                remoteTransactionId = remoteTransactionId,
                commandId = commandId,
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to run offer code=$offerCode namespace=$namespace", e)
        }
    }

    companion object {
        const val COMMAND = "transaction.run"
        private const val OFFER_CODE = "offer_code"
        private const val PHONE_NUMBERS = "phone_numbers"
        private const val AMOUNT = "amount"
    }
}
