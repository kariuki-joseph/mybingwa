package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.transactions.application.ports.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.model.SmsMessage
import com.onebingwa.app.transactions.application.service.ReportTransactionProgress
import com.onebingwa.app.transactions.domain.model.Transaction
import java.util.UUID
import javax.inject.Inject

/**
 * Creates a transaction from an inbound SMS. Customer/mpesa fields are not part of the
 * slim [Transaction] model — [namespace] partitions the row (from wire `cluster_id` when known).
 */
class CreateSmsTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionsPort,
    private val reportProgress: ReportTransactionProgress,
) {
    suspend operator fun invoke(
        namespace: String,
        offer: Offer?,
        sms: SmsMessage,
        remoteTransactionId: UUID? = null,
        commandId: String? = null,
    ): Transaction {
        val transaction = Transaction.create(
            namespace = namespace,
            time = sms.time,
            status = if (offer == null) TransactionStatus.UNMATCHED else TransactionStatus.SCHEDULED,
            responseMessage = "",
            offer = offer,
            type = TransactionType.TILL,
            remoteTransactionId = remoteTransactionId,
            commandId = commandId,
        )
        transactionRepository.createTransaction(transaction)
        reportProgress.reportStatus(transaction)
        return transaction
    }
}
