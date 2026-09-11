package com.onebingwa.app.sms.domain.usecases

import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.port.inbound.TransactionsPort
import com.onebingwa.app.sms.domain.utils.CompletionMessageMatcher
import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

class FindMatchingAwaitingCommissionTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionsPort,
) {
    companion object {
        private const val LOOKBACK_MS = 3 * 60 * 60 * 1000L
    }

    suspend operator fun invoke(smsMessage: String): Transaction? {
        val candidatePhones = CompletionMessageMatcher.extractCandidatePhones(smsMessage)
        if (candidatePhones.isEmpty()) return null

        for (phone in candidatePhones) {
            val match = findForPhone(smsMessage, formatPhoneToTenDigits(phone))
            if (match != null) return match
        }
        return null
    }

    private suspend fun findForPhone(smsMessage: String, customerPhone: String): Transaction? {
        val sinceMillis = System.currentTimeMillis() - LOOKBACK_MS
        val candidates =
            transactionRepository.getStrictModeCandidateTransactions(customerPhone, sinceMillis)
        for (transaction in candidates) {
            val template = transaction.offer?.completionMessage ?: continue
            if (CompletionMessageMatcher.matches(smsMessage, template)) {
                return transaction
            }
        }
        return null
    }
}
