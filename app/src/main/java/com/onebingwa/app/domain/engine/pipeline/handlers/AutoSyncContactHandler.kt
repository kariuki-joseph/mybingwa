package com.onebingwa.app.domain.engine.pipeline.handlers

import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.engine.pipeline.TransactionHandler
import com.onebingwa.app.domain.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.model.TransactionContext
import com.onebingwa.app.domain.usecase.customer.SaveContactToPhoneBookUseCase
import javax.inject.Inject

class AutoSyncContactHandler @Inject constructor(
    private val saveContactToPhoneBookUseCase: SaveContactToPhoneBookUseCase,
    private val customerRepositor: CustomerRepository
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain,
    ): TransactionContext? {
        try {
            val phone = context.transaction.customer.phone
            val transactionName = context.transaction.customer.name.trim()
            customerRepositor.updateCustomerNameByPhone(phone, transactionName)
            saveContactToPhoneBookUseCase(phone)
        } catch (_: Exception) {
        }
        return context
    }
}