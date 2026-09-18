package com.onebingwa.app.messaging.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commands.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commands.domain.model.CommandContext
import com.onebingwa.app.commands.domain.model.CommandName
import com.onebingwa.app.commands.infrastructure.stringOrNull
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
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        if (!workerCredentials.memberships().canSendMessages()) {
            Log.w(TAG, "Ignoring sms.send: group lacks send_messages capability")
            return
        }

        val rawPhone = context.data.stringOrNull(PHONE)
        if (rawPhone == null) {
            Log.w(TAG, "Missing data.phone")
            return
        }

        val phone = MobileNumber.normalizeOrNull(rawPhone)
        if (phone == null) {
            Log.w(TAG, "Invalid data.phone='$rawPhone'")
            return
        }

        val message = context.data.stringOrNull(MESSAGE)
        if (message == null) {
            Log.w(TAG, "Missing data.message")
            return
        }

        try {
            Log.i(TAG, "Sending SMS from Centrifugo to $phone")
            sendSmsUseCase(phone, message)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send sms.send to $phone", e)
        }
    }

    companion object {
        const val COMMAND = "sms.send"
        private const val PHONE = "phone"
        private const val MESSAGE = "message"
    }
}
