package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.customers.domain.repository.CustomerRepository
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.sms.domain.model.SmsMessage
import com.onebingwa.app.transactions.application.ports.inbound.TransactionsPort
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.service.ReportTransactionProgress
import com.onebingwa.app.transactions.domain.model.Transaction
import javax.inject.Inject

class CreateSmsTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionsPort,
    private val customerRepository: CustomerRepository,
    private val reportProgress: ReportTransactionProgress,
    private val activeJobLease: ActiveJobLeasePort,
) {
    suspend operator fun invoke(
        namespace: String,
        offer: Offer?,
        sms: SmsMessage,
        commandId: String? = null,
    ): Transaction {
        val customer = sms.senderPhone.trim().takeIf { it.isNotBlank() }?.let { phone ->
            customerRepository.getOrCreate(phone = phone, name = sms.senderName)
        }
        val transaction = Transaction.create(
            namespace = namespace,
            time = sms.time,
            status = if (offer == null) TransactionStatus.UNMATCHED else TransactionStatus.SCHEDULED,
            responseMessage = "",
            offer = offer,
            customer = customer,
            type = TransactionType.TILL,
        )
        transactionRepository.createTransaction(transaction)
        val leaseCommandId = commandId?.trim()?.takeIf { it.isNotBlank() }
        if (leaseCommandId != null && activeJobLease.active?.commandId == leaseCommandId) {
            activeJobLease.bindLocalTransaction(transaction.id)
        }
        reportProgress.reportStatus(transaction)
        return transaction
    }
}
