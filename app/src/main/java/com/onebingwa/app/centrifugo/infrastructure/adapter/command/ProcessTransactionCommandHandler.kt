package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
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

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.PROCESS_TRANSACTION, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        val data = context.data
        if (data == null) {
            Log.w(TAG, "Missing data in payload: ${context.rawJson}")
            return
        }

        val message = data.stringOrNull(CommandDataKeys.MESSAGE)
        if (message == null) {
            Log.w(TAG, "Missing data.message in payload: ${context.rawJson}")
            return
        }

        val sender = SmsSender.HYBRID_CONNECT
        val fingerprint = smsFingerprintGenerator.forMessage(message = message, sender = sender)
        val namespace = data.stringOrNull(CommandDataKeys.NAMESPACE)
            ?: data.stringOrNull(CommandDataKeys.CLUSTER_ID)
        val smsContext = SmsContext(
            message = message,
            sender = sender,
            simSlot = 1,
            fingerprint = fingerprint,
            namespace = namespace,
            offerId = data.stringOrNull(CommandDataKeys.OFFER_ID),
        )

        try {
            Log.d(TAG, "Dispatching process_transaction message=$message")
            smsDispatcher.dispatch(smsContext)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to process process_transaction", e)
        }
    }
}
