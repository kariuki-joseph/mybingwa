package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.sms.domain.model.SmsMessage
import com.onebingwa.app.transactions.application.ports.inbound.TransactionsPort
import com.onebingwa.app.transactions.domain.model.Transaction
import javax.inject.Inject

/**
 * Records a top-up follow-up in the parent namespace, reusing the parent's global customer.
 */
class CreateTopUpTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionsPort,
) {
    suspend operator fun invoke(
        parentTransaction: Transaction,
        sms: SmsMessage,
        matchedOffer: Offer?,
    ): Transaction {
        val topUpTransaction = Transaction.create(
            namespace = parentTransaction.namespace,
            time = sms.time,
            responseMessage = "",
            status = TransactionStatus.SUCCESS,
            offer = matchedOffer ?: parentTransaction.offer,
            customer = parentTransaction.customer,
            type = TransactionType.TILL,
        )

        transactionRepository.createTransaction(topUpTransaction)
        return topUpTransaction
    }
}
