package com.onebingwa.app.domain.sms.usecases

import com.onebingwa.app.domain.customers.model.Customer
import com.onebingwa.app.domain.customers.repository.CustomerRepository
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.transactions.repository.TransactionRepository
import com.onebingwa.app.domain.sms.utils.CompletionMessageMatcher
import com.onebingwa.app.domain.utils.formatPhoneToTenDigits
import javax.inject.Inject

class FindMatchingAwaitingCommissionTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val customerRepository: CustomerRepository,
) {
    companion object {
        private const val LOOKBACK_MS = 3 * 60 * 60 * 1000L
    }

    suspend operator fun invoke(smsMessage: String): Transaction? {
        val candidatePhones = CompletionMessageMatcher.extractCandidatePhones(smsMessage)
        if (candidatePhones.isEmpty()) return null

        for (phone in candidatePhones) {
            val customer = customerRepository.getCustomerByPhoneOrNull(formatPhoneToTenDigits(phone))
                ?: continue
            val match = findForCustomer(smsMessage, customer)
            if (match != null) return match
        }
        return null
    }

    private suspend fun findForCustomer(smsMessage: String, customer: Customer): Transaction? {
        val sinceMillis = System.currentTimeMillis() - LOOKBACK_MS
        val candidates = transactionRepository.getStrictModeCandidateTransactions(customer, sinceMillis)
        for (transaction in candidates) {
            val template = transaction.offer?.completionMessage ?: continue
            if (CompletionMessageMatcher.matches(smsMessage, template)) {
                return transaction
            }
        }
        return null
    }
}