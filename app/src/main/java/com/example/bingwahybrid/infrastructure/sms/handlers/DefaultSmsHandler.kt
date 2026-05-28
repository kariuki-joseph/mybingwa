package com.example.bingwahybrid.infrastructure.sms.handlers

import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.infrastructure.sms.processor.DefaultSmsProcessor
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
            subscriptionId = context.subscriptionId
        )
    }
}