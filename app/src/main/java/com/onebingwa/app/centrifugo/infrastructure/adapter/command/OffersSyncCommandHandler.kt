package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import javax.inject.Inject

private const val TAG = "Centrifugo.OffersSync"

/**
 * Payload: { "command": "offers.sync", "data": { "offer_code": "250mbs.544", "namespace": "..." } }
 * namespace (or legacy group_id) is optional. When set, only that partition is refreshed.
 */
class OffersSyncCommandHandler @Inject constructor(
    private val groupConfig: GroupConfigSynchronizer,
) : PrioritizedCommandHandler {
    override val priority: Int = 90

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.OFFERS_SYNC, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val offerCode = context.data.stringOrNull(CommandDataKeys.OFFER_CODE)
        val namespace = context.data.stringOrNull(CommandDataKeys.NAMESPACE)
            ?: context.data.stringOrNull(CommandDataKeys.GROUP_ID)
        Log.i(TAG, "Syncing saved offers (offerCode=$offerCode namespace=$namespace)")
        try {
            if (namespace != null) {
                groupConfig.syncGroup(namespace, offerCode)
            } else {
                groupConfig.syncAll(offerCode)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync offers", e)
        }
    }
}
