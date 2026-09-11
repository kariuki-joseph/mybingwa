package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.contacts.domain.usecase.SaveContactToPhoneBookUseCase
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.domain.model.TransactionContext
import javax.inject.Inject

class AutoSyncContactHandler @Inject constructor(
    private val saveContactToPhoneBookUseCase: SaveContactToPhoneBookUseCase,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain,
    ): TransactionContext? {
        try {
            val phone = context.transaction.customer.phone
            val name = context.transaction.customer.name.trim()
            saveContactToPhoneBookUseCase(phone, name)
        } catch (_: Exception) {
        }
        return context
    }
}
