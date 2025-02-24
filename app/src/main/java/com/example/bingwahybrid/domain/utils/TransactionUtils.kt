package com.example.bingwahybrid.domain.utils

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.SortedMap
import java.util.UUID

fun observeTransactionStatus(
    transactionsFlow: Flow<SortedMap<Long, Transaction>>,
    transactionId: UUID
): Flow<Pair<Boolean, String>> = flow {
    var initialStatus: TransactionStatus? = null
    var hasChanged = false

    transactionsFlow.collect { transactionsMap ->
        val transaction = transactionsMap.values.find { it.id == transactionId } ?: return@collect

        if (initialStatus == null) {
            initialStatus = transaction.status
            return@collect
        }

        if (transaction.status != initialStatus) {
            hasChanged = true
        }

        if (hasChanged && (transaction.status == TransactionStatus.SUCCESS || transaction.status == TransactionStatus.FAILED)) {
            emit(Pair(transaction.status == TransactionStatus.SUCCESS, transaction.responseMessage))
        }
    }
}
