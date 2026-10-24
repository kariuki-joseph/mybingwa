package com.onebingwa.app.offers.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commandcentre.infrastructure.stringOrNull
import com.onebingwa.app.worker.domain.GroupConfigSynchronizer
import javax.inject.Inject

private const val TAG = "Centrifugo.OffersSync"

/**
 * Server push to re-fetch one group's config and offers. Not polled.
 *
 * Payload: { "command_id": "<uuid>", "command": "offers.sync",
 *   "payload": { "cluster_id": "<uuid>", "offer_code": "250mbs.544" } }
 *
 * [cluster_id] is the local store namespace. Duplicate FCM+Centrifugo
 * deliveries share [command_id] and are skipped in [ReceiveCommandHandler].
 */
class OffersSyncCommandHandler @Inject constructor(
    private val groupConfig: GroupConfigSynchronizer,
) : PrioritizedCommandHandler {
    override val priority: Int = 90
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val offerCode = context.payload.stringOrNull(OfferCommandDataKeys.OFFER_CODE)
        val namespace = context.payload.commandNamespaceOrNull()
        Log.i(TAG, "Syncing group config (offerCode=$offerCode namespace=$namespace)")
        try {
            if (namespace != null) {
                groupConfig.syncGroup(namespace, offerCode)
            } else {
                groupConfig.syncAll(offerCode)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to sync group config", e)
        }
    }

    companion object {
        const val COMMAND = "offers.sync"
    }
}
