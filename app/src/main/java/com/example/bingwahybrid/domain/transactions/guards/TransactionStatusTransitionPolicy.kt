package com.example.bingwahybrid.domain.transactions.guards

import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.enums.isSuccessful
import com.example.bingwahybrid.domain.transactions.repository.TransactionRepository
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