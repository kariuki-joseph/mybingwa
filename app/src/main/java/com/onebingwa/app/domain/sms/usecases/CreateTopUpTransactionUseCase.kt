package com.onebingwa.app.domain.sms.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.sms.model.SmsMessage
import java.util.UUID
import javax.inject.Inject

class CreateTopUpTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend operator fun invoke(
        parentTransaction: Transaction,
        sms: SmsMessage,
        matchedOffer: Offer?,
    ): Transaction {
        if (transactionRepository.getTransactionByMpesaCode(sms.mpesaCode) != null) {
            throw IllegalStateException("Top-up M-Pesa code already recorded")
        }

        val topUpTransaction = Transaction(
            id = UUID.randomUUID(),
            mpesaCode = sms.mpesaCode,
            amount = sms.amount,
            time = sms.time,
            mpesaMessage = sms.message,
            responseMessage = "",
            status = TransactionStatus.SUCCESS,
            customer = parentTransaction.customer,
            offer = matchedOffer ?: parentTransaction.offer,
            type = TransactionType.TOP_UP,
            parentTransactionId = parentTransaction.id,
        )

        transactionRepository.createTransaction(topUpTransaction)
        return topUpTransaction
    }
}
