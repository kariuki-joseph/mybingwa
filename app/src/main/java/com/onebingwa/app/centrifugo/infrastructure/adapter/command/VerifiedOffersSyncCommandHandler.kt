package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.offers.domain.port.inbound.OffersPort
import javax.inject.Inject

private const val TAG = "Centrifugo.VerifiedOffersSync"

/**
 * Payload: { "command": "verified_offers.sync", "data": { "offer_code": "250mbs.544" } }
 * data.offer_code is optional (logged only). Re-downloads remotes and refreshes every
 * locally saved verified offer, preserving each offer's name and price.
 */
class VerifiedOffersSyncCommandHandler @Inject constructor(
    private val offersPort: OffersPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 90

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.VERIFIED_OFFERS_SYNC, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val offerCode = context.data.stringOrNull(CommandDataKeys.OFFER_CODE)
        Log.i(TAG, "Syncing saved verified offers (offerCode=$offerCode)")
        try {
            offersPort.syncSavedVerifiedOffers(offerCode = offerCode)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync verified offers", e)
        }
    }
}
