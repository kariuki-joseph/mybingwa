package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.usecase.customer.SaveContactToPhoneBookUseCase
import javax.inject.Inject

class AutoSaveContactsHandler @Inject constructor(
    private val saveContactToPhoneBookUseCase: SaveContactToPhoneBookUseCase,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain,
    ): TransactionContext? {
        try {
            saveContactToPhoneBookUseCase(context.transaction.customer.phone)
        } catch (_: Exception) {
        }
        return context
    }
}
