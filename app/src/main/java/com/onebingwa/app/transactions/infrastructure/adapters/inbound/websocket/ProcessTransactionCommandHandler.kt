package com.onebingwa.app.transactions.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commandcentre.infrastructure.remoteTransactionIdOrNull
import com.onebingwa.app.commandcentre.infrastructure.stringOrNull
import com.onebingwa.app.sms.domain.dispatcher.SmsDispatcher
import com.onebingwa.app.sms.domain.fingerprinting.SmsFingerprintGenerator
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.domain.model.SmsSender
import javax.inject.Inject

private const val TAG = "Centrifugo.ProcessTransactionCommandHandler"

/** Handles `process_transaction` — dispatches relayed M-Pesa text via [SmsDispatcher]. */
class ProcessTransactionCommandHandler @Inject constructor(
    private val smsDispatcher: SmsDispatcher,
    private val smsFingerprintGenerator: SmsFingerprintGenerator,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val payload = context.payload
        val message = payload.stringOrNull(MESSAGE)
        if (message == null) {
            Log.w(TAG, "Missing payload.message")
            return
        }

        val sender = SmsSender.HYBRID_CONNECT
        val fingerprint = smsFingerprintGenerator.forMessage(message = message, sender = sender)
        val namespace = payload.commandNamespaceOrNull()
        val smsContext = SmsContext(
            message = message,
            sender = sender,
            simSlot = 1,
            fingerprint = fingerprint,
            namespace = namespace,
            offerId = payload.stringOrNull(OFFER_ID),
            remoteTransactionId = payload.remoteTransactionIdOrNull(),
            commandId = context.id?.value,
        )

        try {
            Log.d(TAG, "Dispatching process_transaction message=$message")
            smsDispatcher.dispatch(smsContext)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to process process_transaction", e)
        }
    }

    companion object {
        const val COMMAND = "process_transaction"
        private const val MESSAGE = "message"
        private const val OFFER_ID = "offer_id"
    }
}
