package com.onebingwa.app.transactions.domain.guards

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.isSuccessful
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionStatusTransitionPolicy @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend fun isTransitionAllowed(
        transactionId: UUID,
        offerId: UUID?,
        targetStatus: TransactionStatus,
    ): Boolean {
        if (offerId == null || targetStatus.isSuccessful()) {
            return true
        }

        return !transactionRepository.hasSuccessfulHistoryForOffer(
            transactionId = transactionId,
            offerId = offerId,
        )
    }

    companion object {
        const val ABORT_MESSAGE = "Aborting. Cannot re-run a previously successful transaction"
    }
}