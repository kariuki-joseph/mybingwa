package com.onebingwa.app.domain.engine.validation

import com.onebingwa.app.domain.engine.validation.enums.ValidationResult
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.settings.repository.DeviceSettingsRepository
import com.onebingwa.app.domain.transactions.repository.OngoingTransactionsRepository
import com.onebingwa.app.domain.transactions.usecases.UpdateTransactionUseCase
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