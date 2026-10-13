package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.transactions.application.ports.inbound.TransactionsPort
import com.onebingwa.app.transactions.domain.model.Transaction
import javax.inject.Inject

/**
 * Commission matching previously keyed off customer phone + offer.completionMessage.
 * Those fields were removed from the slim Transaction/Offer models — returns null for now.
 */
class FindMatchingAwaitingCommissionTransactionUseCase @Inject constructor(
    @Suppress("unused") private val transactionRepository: TransactionsPort,
) {
    suspend operator fun invoke(@Suppress("UNUSED_PARAMETER") smsMessage: String): Transaction? = null
}
