package com.onebingwa.app.sms.infrastructure.handlers

import com.onebingwa.app.sms.domain.handler.PrioritizedSmsHandler
import com.onebingwa.app.sms.domain.model.SmsContext
import com.onebingwa.app.sms.infrastructure.processor.DefaultSmsProcessor
import javax.inject.Inject

class DefaultSmsHandler @Inject constructor(
    private val defaultSmsProcessor: DefaultSmsProcessor
) : PrioritizedSmsHandler {

    override val priority: Int = 0

    override suspend fun canHandle(context: SmsContext): Boolean = true

    override suspend fun handle(context: SmsContext) {
        defaultSmsProcessor.process(
            message = context.message,
            sender = context.sender,
            simSlot = context.simSlot,
            namespace = context.namespace,
            offerId = context.offerId,
            remoteTransactionId = context.remoteTransactionId,
            commandId = context.commandId,
        )
    }
}
