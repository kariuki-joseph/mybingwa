package com.example.bingwahybrid.domain.usecase

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.repository.TransactionRepository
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

            val terminalStates = setOf(
                TransactionStatus.SUCCESS,
                TransactionStatus.FAILED,
                TransactionStatus.BLOCKED,
                TransactionStatus.FAILED_OFFER_DEACTIVATED
            )

            if (hasChanged && transaction.status in terminalStates) {
                emit(
                    Pair(
                        transaction.status == TransactionStatus.SUCCESS,
                        transaction.responseMessage
                    )
                )
            }
        }
    }
}
