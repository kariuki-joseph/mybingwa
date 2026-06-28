package com.example.bingwahybrid.domain.sms.usecases

import com.example.bingwahybrid.domain.customers.model.Customer
import com.example.bingwahybrid.domain.customers.usecases.GetOrCreateCustomerUseCase
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.sms.utils.CompletionMessageMatcher
import javax.inject.Inject

class FindMatchingAwaitingCommissionTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val getOrCreateCustomerUseCase: GetOrCreateCustomerUseCase,
) {
    suspend operator fun invoke(smsMessage: String): Transaction? {
        val candidatePhones = CompletionMessageMatcher.extractCandidatePhones(smsMessage)
        if (candidatePhones.isEmpty()) return null

        for (phone in candidatePhones) {
            val customer = getOrCreateCustomerUseCase(phone, phone)
            val match = findForCustomer(smsMessage, customer)
            if (match != null) return match
        }
        return null
    }

    private suspend fun findForCustomer(smsMessage: String, customer: Customer): Transaction? {
        val pending = transactionRepository.getPendingAwaitingCommissionForCustomer(customer)
        for (transaction in pending) {
            val template = transaction.offer?.completionMessage ?: continue
            if (CompletionMessageMatcher.matches(smsMessage, template)) {
                return transaction
            }
        }
        return null
    }
}