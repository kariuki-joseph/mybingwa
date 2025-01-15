package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Offer
import com.example.bingwahybrid.domain.model.RescheduleInfo
import com.example.bingwahybrid.domain.model.Transaction
import javax.inject.Inject

class RescheduleTransactionUseCase @Inject constructor(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val decrementCustomerBalanceUseCase: DecrementCustomerBalanceUseCase,
    private val updateTransactionStatusUseCase: UpdateTransactionStatusUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val dialUssdUseCase: DialUssdUseCase,

    ) {
    suspend operator fun invoke(originalTransaction: Transaction, newOffer: Offer, time: Long) {
        val customer = originalTransaction.customer
        val ussdCode = formatUssdUseCase(newOffer.ussdCode, customer.phone)
        val scheduledTransaction = originalTransaction.copy(
            status = TransactionStatus.RESCHEDULED,
            offer = newOffer,
            rescheduleInfo = RescheduleInfo(time = time)
        )

        deleteTransactionUseCase(originalTransaction.id)
        createTransactionUseCase(scheduledTransaction)
        dialUssdUseCase(ussdCode, "${scheduledTransaction.id}", time)
        decrementCustomerBalanceUseCase(customer, newOffer.price)

        updateTransactionStatusUseCase(
            scheduledTransaction.id,
            TransactionStatus.RESCHEDULED
        )
    }
}