package com.example.bingwahybrid.infrastructure.sms.handler

import com.example.bingwahybrid.domain.sms.handler.PrioritizedSmsHandler
import com.example.bingwahybrid.domain.sms.model.SmsContext
import com.example.bingwahybrid.infrastructure.sms.processor.TransactionFlowCoordinator
import javax.inject.Inject

class SmsTransactionHandler @Inject constructor(
    private val transactionFlowCoordinator: TransactionFlowCoordinator
) : PrioritizedSmsHandler {

    override val priority: Int = 0

    override suspend fun canHandle(context: SmsContext): Boolean = true

    override suspend fun handle(context: SmsContext) {
        transactionFlowCoordinator.process(
            message = context.message,
            sender = context.sender,
            simSlot = context.simSlot
        )
    }
}
