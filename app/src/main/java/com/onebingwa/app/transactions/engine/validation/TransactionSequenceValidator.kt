package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionSequenceValidator @Inject constructor(
    private val transitionPolicy: TransactionStatusTransitionPolicy,
) : TransactionValidator {

    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (!transitionPolicy.isTransitionAllowed(
                transactionId = transaction.id,
                offerId = transaction.offer?.id,
                targetStatus = TransactionStatus.PROCESSING,
            )
        ) {
            return ValidationResult.Failure(
                status = TransactionStatus.SUCCESS,
                message = TransactionStatusTransitionPolicy.ABORT_MESSAGE,
            )
        }

        return ValidationResult.Success
    }
}
