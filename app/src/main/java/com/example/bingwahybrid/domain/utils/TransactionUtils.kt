package com.example.bingwahybrid.domain.utils

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import java.util.UUID

suspend fun observeTransactionStatus(
    transactionsFlow: Flow<List<Transaction>>,
    transactionId: UUID, // Track a specific transaction
    callback: (success: Boolean, response: String) -> Unit,
) {
    var initialStatus: TransactionStatus? = null
    var hasChanged = false

    transactionsFlow.collect { transactions ->
        val transaction = transactions.find { it.id == transactionId } ?: return@collect

        // Capture the initial status when we start observing
        if (initialStatus == null) {
            initialStatus = transaction.status
            return@collect // Ignore the first emission
        }

        // Only process if the status has changed from the initial state
        if (transaction.status != initialStatus) {
            hasChanged = true
        }

        // If status has changed and is now SUCCESS or FAILED, process it
        if (hasChanged && (transaction.status == TransactionStatus.SUCCESS || transaction.status == TransactionStatus.FAILED)) {
            callback(transaction.status == TransactionStatus.SUCCESS, transaction.responseMessage)
        }
    }
}
