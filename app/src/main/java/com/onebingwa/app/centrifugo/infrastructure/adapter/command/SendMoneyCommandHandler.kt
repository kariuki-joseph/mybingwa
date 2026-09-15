package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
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

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.SEND_MONEY, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val data = context.data
        if (data == null) {
            Log.w(TAG, "Missing data in payload: ${context.rawJson}")
            return
        }

        val offerCode = data.stringOrNull(CommandDataKeys.OFFER_CODE) ?: Commands.SEND_MONEY
        val phone = data.stringOrNull(CommandDataKeys.PHONE)
        if (phone == null) {
            Log.w(TAG, "Missing data.phone in payload: ${context.rawJson}")
            return
        }

        val amount = data.intOrNull(CommandDataKeys.AMOUNT)
        if (amount == null || amount <= 0) {
            Log.w(TAG, "Missing or invalid data.amount in payload: ${context.rawJson}")
            return
        }

        val transferId = data.stringOrNull(CommandDataKeys.TRANSFER_ID)
        if (transferId == null) {
            Log.w(TAG, "Missing data.transfer_id in payload: ${context.rawJson}")
            return
        }

        val namespace = data.commandNamespaceOrNull()
        if (namespace == null) {
            Log.w(TAG, "Missing data.cluster_id in payload: ${context.rawJson}")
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
}
