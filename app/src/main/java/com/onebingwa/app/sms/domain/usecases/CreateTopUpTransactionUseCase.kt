package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.transactions.application.ports.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.model.SmsMessage
import com.onebingwa.app.transactions.domain.model.Transaction
import java.util.UUID
import javax.inject.Inject

/**
 * Records a top-up style follow-up as a slim [Transaction] in the parent namespace.
 * M-Pesa code / customer / parent linkage columns were removed from the transaction model.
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
            type = TransactionType.TILL,
        )

        transactionRepository.createTransaction(topUpTransaction)
        return topUpTransaction
    }
}
