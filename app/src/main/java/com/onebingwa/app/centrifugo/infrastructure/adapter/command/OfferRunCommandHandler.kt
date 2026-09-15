package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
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

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.OFFER_RUN, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val data = context.data
        if (data == null) {
            Log.w(TAG, "Missing data in payload: ${context.rawJson}")
            return
        }

        val offerCode = data.stringOrNull(CommandDataKeys.OFFER_CODE)
        if (offerCode == null) {
            Log.w(TAG, "Missing data.offer_code in payload: ${context.rawJson}")
            return
        }

        val phoneNumbers = data.stringListOrEmpty(CommandDataKeys.PHONE_NUMBERS)
        if (phoneNumbers.isEmpty()) {
            Log.w(TAG, "Missing or empty data.phone_numbers in payload: ${context.rawJson}")
            return
        }

        val amount = data.intOrNull(CommandDataKeys.AMOUNT)
        val namespace = data.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing data.cluster_id in payload: ${context.rawJson}")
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
}
