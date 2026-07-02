package com.example.bingwahybrid.domain.transactions.usecases

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.isTerminal
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject

class ObserveTransactionStatusUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    operator fun invoke(
        transactionId: UUID,
    ): Flow<Pair<Boolean, String>> = flow {
        var initialStatus: TransactionStatus? = null
        var hasChanged = false

        transactionRepository.liveTransactions.collect { transactionsMap ->
            val transaction =
                transactionsMap.values.find { it.id == transactionId } ?: return@collect

            if (initialStatus == null) {
                initialStatus = transaction.status
                return@collect
            }

            if (transaction.status != initialStatus) {
                hasChanged = true
            }

            if (hasChanged && transaction.status.isTerminal()) {
                emit(
                    Pair(
                        transaction.status == TransactionStatus.SUCCESS || 
                        transaction.status == TransactionStatus.PENDING_AWAITING_COMMISSION,
                        transaction.responseMessage
                    )
                )
            }
        }
    }
}
