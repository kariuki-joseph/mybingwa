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
            val phone = context.transaction.customer.phone
            val transactionName = context.transaction.customer.name.trim()
            customerRepositor.updateCustomerNameByPhone(phone, transactionName)
            saveContactToPhoneBookUseCase(phone)
        } catch (_: Exception) {
        }
        return context
    }
}