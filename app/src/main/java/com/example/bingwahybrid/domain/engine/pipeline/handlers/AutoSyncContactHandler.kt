package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.customers.repository.CustomerRepository
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.usecase.customer.SaveContactToPhoneBookUseCase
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
            val existingCustomer =
                customerRepositor.getCustomerByPhone(context.transaction.customer.phone)

            if (existingCustomer.name != context.transaction.customer.name) {
                customerRepositor.updateCustomerInfo(existingCustomer.copy(name = context.transaction.customer.name))
            }

            saveContactToPhoneBookUseCase(context.transaction.customer.phone)
        } catch (_: Exception) {
        }
        return context
    }
}