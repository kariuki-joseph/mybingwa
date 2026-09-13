package com.onebingwa.app.centrifugo.infrastructure.adapter.command

import android.util.Log
import com.onebingwa.app.centrifugo.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.centrifugo.domain.model.CommandContext
import com.onebingwa.app.centrifugo.domain.model.Commands
import com.onebingwa.app.domain.utils.MobileNumber
import com.onebingwa.app.messaging.domain.usecase.SendSmsUseCase
import com.onebingwa.app.ports.outbound.WorkerCredentialPort
import javax.inject.Inject

private const val TAG = "Centrifugo.SendSmsCommandHandler"

/**
 * Server-instructed SMS send. Templates live on the server; the device only delivers text.
 * Payload: { "command": "sms.send", "command_id": "<uuid>", "data": { "phone": "07…", "message": "…" } }
 */
class SendSmsCommandHandler @Inject constructor(
    private val sendSmsUseCase: SendSmsUseCase,
    private val workerCredentials: WorkerCredentialPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100

    override suspend fun canHandle(context: CommandContext): Boolean {
        return context.command.equals(Commands.SMS_SEND, ignoreCase = true)
    }

    override suspend fun handle(context: CommandContext) {
        if (!workerCredentials.memberships().canSendMessages()) {
            Log.w(TAG, "Ignoring sms.send: group lacks send_messages capability")
            return
        }

        val rawPhone = context.data.stringOrNull(CommandDataKeys.PHONE)
        if (rawPhone == null) {
            Log.w(TAG, "Missing data.phone in payload: ${context.rawJson}")
            return
        }

        val phone = MobileNumber.normalizeOrNull(rawPhone)
        if (phone == null) {
            Log.w(TAG, "Invalid data.phone='$rawPhone' in payload: ${context.rawJson}")
            return
        }

        val message = context.data.stringOrNull(CommandDataKeys.MESSAGE)
        if (message == null) {
            Log.w(TAG, "Missing data.message in payload: ${context.rawJson}")
            return
        }

        try {
            Log.i(TAG, "Sending SMS from Centrifugo to $phone")
            sendSmsUseCase(phone, message)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send sms.send to $phone", e)
        }
    }
}
