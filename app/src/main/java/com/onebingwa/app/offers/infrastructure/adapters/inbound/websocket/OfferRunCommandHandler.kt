package com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName
import com.onebingwa.app.commands.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commands.infrastructure.intOrNull
import com.onebingwa.app.commands.infrastructure.stringListOrEmpty
import com.onebingwa.app.commands.infrastructure.stringOrNull
import com.onebingwa.app.ports.outbound.OfferRunPort
import javax.inject.Inject

private const val TAG = "Centrifugo.OfferRunCommandHandler"

/**
 * Payload:
 * {
 *   "command": "offer.run",
 *   "data": {
 *     "offer_code": "ocr",
 *     "phone_numbers": ["0712345678"],
 *     "amount": 50,
 *     "cluster_id": "<uuid>"
 *   }
 * }
 *
 * Backend `cluster_id` is ingested as app-level [namespace].
 */
class OfferRunCommandHandler @Inject constructor(
    private val offerRunPort: OfferRunPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val data = context.data

        val offerCode = data.stringOrNull(OfferCommandDataKeys.OFFER_CODE)
        if (offerCode == null) {
            Log.w(TAG, "Missing data.offer_code")
            return
        }

        val phoneNumbers = data.stringListOrEmpty(OfferCommandDataKeys.PHONE_NUMBERS)
        if (phoneNumbers.isEmpty()) {
            Log.w(TAG, "Missing or empty data.phone_numbers")
            return
        }

        val amount = data.intOrNull(OfferCommandDataKeys.AMOUNT)
        val namespace = data.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing data.cluster_id")
            return
        }

        try {
            offerRunPort.run(
                offerCode = offerCode,
                phoneNumbers = phoneNumbers,
                amount = amount,
                namespace = namespace,
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to run offer code=$offerCode namespace=$namespace", e)
        }
    }

    companion object {
        const val COMMAND = "offer.run"
    }
}
