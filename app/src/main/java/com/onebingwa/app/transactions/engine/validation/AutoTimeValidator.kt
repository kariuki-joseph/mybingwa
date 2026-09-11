package com.onebingwa.app.transactions.engine.validation

import com.onebingwa.app.transactions.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.settings.domain.repository.DeviceSettingsRepository
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.domain.utils.Responses
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoTimeValidator @Inject constructor(
    private val deviceSettingsRepository: DeviceSettingsRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val updateTransactionUseCase: UpdateTransactionUseCase
) : TransactionValidator {
    override suspend fun validate(transaction: Transaction): ValidationResult {
        if (!deviceSettingsRepository.isAutoTimeEnabled()) {
            ongoingTransactionsRepository.snapshotQueued().forEach { queued ->
                updateTransactionUseCase(
                    queued.copy(
                        status = TransactionStatus.FAILED,
                        responseMessage = Responses.AUTOMATIC_TIME_DISABLED
                    )
                )
            }

            ongoingTransactionsRepository.clear()

            return ValidationResult.Failure(
                TransactionStatus.FAILED,
                Responses.AUTOMATIC_TIME_DISABLED
            )
        }
        return ValidationResult.Success
    }
}