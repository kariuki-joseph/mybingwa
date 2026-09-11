package com.onebingwa.app.transactions.domain.usecases

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.isSuccessful
import com.onebingwa.app.domain.enums.isTerminal
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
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
                // Already terminal when observation starts (fast finish / validation failure).
                if (transaction.status.isTerminal()) {
                    emit(
                        Pair(
                            transaction.status.isSuccessful(),
                            transaction.responseMessage,
                        ),
                    )
                }
                return@collect
            }

            if (transaction.status != initialStatus) {
                hasChanged = true
            }

            if (hasChanged && transaction.status.isTerminal()) {
                emit(
                    Pair(
                        transaction.status.isSuccessful(),
                        transaction.responseMessage,
                    ),
                )
            }
        }
    }
}
