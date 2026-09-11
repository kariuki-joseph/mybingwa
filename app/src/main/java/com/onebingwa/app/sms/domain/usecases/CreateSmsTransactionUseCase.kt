package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.sms.domain.enums.SmsType
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.sms.domain.model.SmsMessage
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionParty
import com.onebingwa.app.transactions.domain.port.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.utils.getSmsType
import java.util.UUID
import javax.inject.Inject

class CreateSmsTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionsPort,
) {
    suspend operator fun invoke(
        customer: TransactionParty,
        offer: Offer?,
        sms: SmsMessage,
    ): Transaction {
        try {
            val existingMpesaTransaction =
                transactionRepository.getTransactionByMpesaCode(sms.mpesaCode)
            if (existingMpesaTransaction != null) {
                throw Exception(
                    "Cannot process transaction. Existing transaction with same M-Pesa code exists",
                )
            }

            val transactionType = when (val smsType = getSmsType(sms.message)) {
                SmsType.MPESA -> TransactionType.MPESA
                SmsType.TILL -> TransactionType.TILL
                SmsType.PAY_BILL -> TransactionType.PAY_BILL
                else -> throw Exception("Cannot create transaction from sms type: ${smsType?.name}")
            }

            val transaction = Transaction(
                id = UUID.randomUUID(),
                mpesaCode = sms.mpesaCode,
                amount = offer?.price ?: sms.amount,
                time = sms.time,
                mpesaMessage = sms.message,
                status = if (offer == null) TransactionStatus.UNMATCHED else TransactionStatus.SCHEDULED,
                responseMessage = "",
                customer = customer,
                offer = offer,
                type = transactionType,
            )
            transactionRepository.createTransaction(transaction)
            return transaction
        } catch (e: Exception) {
            throw e
        }
    }
}
