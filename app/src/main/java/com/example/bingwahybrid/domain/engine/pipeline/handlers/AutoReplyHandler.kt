package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.usecase.SendAutoReplyMessageUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AutoReplyHandler @Inject constructor(
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        if (!context.shouldSendAutoReply) return context

        val autoReplyType = context.autoReplyType ?: withContext(Dispatchers.IO) {
            try {
                determineAutoReplyType(context.transaction)
            } catch (_: Exception) {
                null
            }
        }

        autoReplyType?.let {
            sendAutoReplyMessageUseCase(context.transaction, it)
        }

        return context.copy(autoReplyType = autoReplyType)
    }

    private fun determineAutoReplyType(transaction: Transaction): AutoReplyType? {
        return when (transaction.status) {
            TransactionStatus.SUCCESS -> AutoReplyType.SUCCESS
            TransactionStatus.FAILED_ALREADY_RECOMMENDED -> AutoReplyType.ALREADY_RECOMMENDED
            TransactionStatus.FAILED -> AutoReplyType.FAILED
            TransactionStatus.PAUSED -> AutoReplyType.APP_PAUSED
            TransactionStatus.BLOCKED -> AutoReplyType.CUSTOMER_BLOCKED
            TransactionStatus.UNMATCHED -> AutoReplyType.OFFER_UNAVAILABLE
            else -> null
        }
    }
}