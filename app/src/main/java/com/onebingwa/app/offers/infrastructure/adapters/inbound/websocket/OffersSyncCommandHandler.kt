package com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName
import com.onebingwa.app.commands.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commands.infrastructure.stringOrNull
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import javax.inject.Inject

private const val TAG = "Centrifugo.OffersSync"

/**
 * Payload: { "command": "offers.sync", "data": { "offer_code": "250mbs.544", "cluster_id": "..." } }
 * [cluster_id] is optional and maps to app-level namespace. When set, only that partition is refreshed.
 */
class OffersSyncCommandHandler @Inject constructor(
    private val groupConfig: GroupConfigSynchronizer,
) : PrioritizedCommandHandler {
    override val priority: Int = 90
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val offerCode = context.data.stringOrNull(OfferCommandDataKeys.OFFER_CODE)
        val namespace = context.data.commandNamespaceOrNull()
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

    companion object {
        const val COMMAND = "offers.sync"
    }
}
