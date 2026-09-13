package com.onebingwa.app.transactions.domain.guards

import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionStatusTransitionPolicy @Inject constructor(
    private val transactionRepository: TransactionRepository,
) {
    suspend fun isTransitionAllowed(
        transaction: Transaction,
        targetStatus: TransactionStatus,
    ): Boolean {
        val offerId = transaction.offer?.id
        val hadSuccessfulHistory = if (offerId == null) {
            false
        } else {
            transactionRepository.hasSuccessfulHistoryForOffer(
                transactionId = transaction.id,
                offerId = offerId,
            )
        }
        return transaction.canTransitionTo(targetStatus, hadSuccessfulHistory)
    }

    suspend fun isTransitionAllowed(
        transactionId: UUID,
        offerId: UUID?,
        targetStatus: TransactionStatus,
    ): Boolean {
        val hadSuccessfulHistory = if (offerId == null) {
            false
        } else {
            transactionRepository.hasSuccessfulHistoryForOffer(
                transactionId = transactionId,
                offerId = offerId,
            )
        }
        return Transaction.allowsTransition(
            offerPresent = offerId != null,
            targetStatus = targetStatus,
            hadSuccessfulHistoryForOffer = hadSuccessfulHistory,
        )
    }

    companion object {
        const val ABORT_MESSAGE = "Aborting. Cannot re-run a previously successful transaction"
    }
}
