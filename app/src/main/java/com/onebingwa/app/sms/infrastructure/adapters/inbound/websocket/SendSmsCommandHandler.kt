package com.onebingwa.app.sms.infrastructure.adapters.inbound.websocket

import android.util.Log
import com.onebingwa.app.commandcentre.domain.handler.PrioritizedCommandHandler
import com.onebingwa.app.commandcentre.domain.model.CommandContext
import com.onebingwa.app.commandcentre.domain.model.CommandName
import com.onebingwa.app.commandcentre.infrastructure.commandNamespaceOrNull
import com.onebingwa.app.commandcentre.infrastructure.stringOrNull
import com.onebingwa.app.domain.utils.MobileNumber
import com.onebingwa.app.sms.application.ports.inbound.SendSms
import com.onebingwa.app.worker.application.ports.outbound.WorkerCredentialPort
import javax.inject.Inject

private const val TAG = "Centrifugo.SendSmsCommandHandler"

class SendSmsCommandHandler @Inject constructor(
    private val sendSms: SendSms,
    private val workerCredentials: WorkerCredentialPort,
) : PrioritizedCommandHandler {
    override val priority: Int = 100
    override val commandName: CommandName = CommandName.reconstitute(COMMAND)

    override suspend fun handle(context: CommandContext) {
        val namespace = context.payload.commandNamespaceOrNull()
        val allowed = if (namespace != null) {
            workerCredentials.getMembership(namespace)?.allowsSmsSend() == true
        } else {
            workerCredentials.memberships().canSendMessages()
        }
        if (!allowed) {
            Log.w(TAG, "Ignoring sms.send: cluster lacks send_messages")
            return
        }

        val rawPhone = context.payload.stringOrNull(PHONE)
        if (rawPhone == null) {
            Log.w(TAG, "Missing payload.phone")
            return
        }

        val phone = MobileNumber.normalizeOrNull(rawPhone)
        if (phone == null) {
            Log.w(TAG, "Invalid payload.phone='$rawPhone'")
            return
        }

        val message = context.payload.stringOrNull(MESSAGE)
        if (message == null) {
            Log.w(TAG, "Missing payload.message")
            return
        }

        try {
            Log.i(TAG, "Sending SMS from Centrifugo to $phone")
            sendSms(phone, message)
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
