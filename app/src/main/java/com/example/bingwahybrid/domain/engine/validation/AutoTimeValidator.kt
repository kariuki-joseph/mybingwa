package com.example.bingwahybrid.domain.engine.validation

import com.example.bingwahybrid.domain.engine.validation.enums.ValidationResult
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.settings.repository.DeviceSettingsRepository
import com.example.bingwahybrid.domain.transactions.repository.OngoingTransactionsRepository
import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
import com.example.bingwahybrid.domain.utils.Responses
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