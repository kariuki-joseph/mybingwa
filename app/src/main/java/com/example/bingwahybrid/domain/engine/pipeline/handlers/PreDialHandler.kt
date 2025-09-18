package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

class PreDialHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val settingsRepository: SettingsRepository,
) : TransactionHandler {

    override suspend fun handle(
        transaction: Transaction,
        chain: HandlerChain,
    ): Transaction? {

        Log.d("PreDialHandler", "PreDialHandler invoked for transaction ${transaction.id}")

        val maxRetryCount = when (settingsRepository.processingMode.value) {
            ProcessingMode.EXPRESS -> 10
            ProcessingMode.ADVANCED -> 1
            ProcessingMode.HYBRID -> 5
        }
        Log.d("PreDialHandler", "Max retry count for mode ${settingsRepository.processingMode.value} is $maxRetryCount")

        // Stop early if max retries reached
        if (transaction.internalRetries >= maxRetryCount) {
            val failedTx = transaction.copy(
                status = TransactionStatus.FAILED,
                responseMessage = "Max retries reached"
            )
            updateTransactionUseCase(failedTx)
            return failedTx // return stops the chain here
        }

        // Update transaction for processing
        val updatedTransaction = transaction.copy(
            status = TransactionStatus.PROCESSING,
            internalRetries = transaction.internalRetries + 1
        )

        updateTransactionUseCase(updatedTransaction)

        Log.d("PreDialHandler", "Processing transaction ${transaction.id} inside PreDialHandler")

        return updatedTransaction
    }
}
