package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.repository.SettingsRepository
import com.example.bingwahybrid.domain.repository.UssdSessionManager
import com.example.bingwahybrid.domain.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

class TimeoutHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val settingsRepository: SettingsRepository,
    private val ussdStepsRepository: UssdStepsRepository,
    private val ussdSessionManager: UssdSessionManager,
) : TransactionHandler {
    override suspend fun handle(transaction: Transaction, chain: HandlerChain): Transaction? {
        val updated = transaction.copy(
            status = TransactionStatus.FAILED,
            responseMessage = "Failed: Transaction timed out"
        )

        updateTransactionUseCase(updated)

        when (settingsRepository.processingMode.value) {
            ProcessingMode.ADVANCED -> {
                ussdStepsRepository.clearSteps()
                ussdSessionManager.resetSession()
            }

            else -> {
            }
        }

        return updated
    }
}
