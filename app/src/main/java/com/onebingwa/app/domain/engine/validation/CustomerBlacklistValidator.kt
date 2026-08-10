package com.onebingwa.app.domain.engine.validation

import com.onebingwa.app.domain.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.messaging.usecase.SendAutoReplyMessageUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CustomerBlacklistValidator @Inject constructor(
    private val sendAutoReplyMessageUseCase: SendAutoReplyMessageUseCase,
) : TransactionValidator {
    private val excludedTypes =
        setOf(
            TransactionType.SUBSCRIPTION_RENEWAL,
            TransactionType.AIRTIME_BALANCE_CHECK,
            TransactionType.DRY_RUN,
        )

    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (transaction.type in excludedTypes) return ValidationResult.Success

        if (transaction.customer.isBlackListed) {
            val firstName = transaction.customer.name.split(" ").firstOrNull() ?: "Customer"
            
            CoroutineScope(Dispatchers.IO).launch {
                sendAutoReplyMessageUseCase(transaction, AutoReplyType.CUSTOMER_BLOCKED)
            }

            return ValidationResult.Failure(
                TransactionStatus.BLOCKED,
                "You have blacklisted $firstName from receiving offers"
            )
        }
        return ValidationResult.Success
    }
}