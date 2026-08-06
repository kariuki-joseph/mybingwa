package com.onebingwa.app.domain.engine.pipeline.handlers

import com.onebingwa.app.domain.engine.pipeline.TransactionHandler
import com.onebingwa.app.domain.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.model.TransactionContext
import com.onebingwa.app.domain.messaging.usecase.SendAutoReplyMessageUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoReplyHandler @Inject constructor(
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
) : TransactionHandler {
    private val scope = CoroutineScope(Dispatchers.IO)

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
            scope.launch {
                try {
                    sendAutoReplyMessageUseCase(context.transaction, it)
                } catch (_: Exception) {
                }
            }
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