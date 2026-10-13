package com.onebingwa.app.centrifugo.infrastructure.adapter

import com.onebingwa.app.offers.application.ports.outbound.OfferStorePort
import com.onebingwa.app.transactions.application.ports.outbound.SendMoneyPort
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SendMoneyAdapter @Inject constructor(
    private val offerRepository: OfferStorePort,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
) : SendMoneyPort {
    override suspend fun send(
        offerCode: String,
        phone: String,
        amount: Int,
        transferId: String,
        namespace: String,
    ) {
        val offer = offerRepository.findByCode(offerCode, namespace)
            ?: throw Exception("No offer found for code \"$offerCode\" in namespace \"$namespace\"")

        val transaction = Transaction.create(namespace = namespace, offer = offer)

        createTransactionUseCase(transaction)

        dialUssdUseCase(transaction, phone = phone, amount = amount)
    }
}
