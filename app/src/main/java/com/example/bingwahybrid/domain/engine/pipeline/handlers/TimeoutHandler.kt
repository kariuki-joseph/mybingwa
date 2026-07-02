package com.example.bingwahybrid.domain.engine.pipeline.handlers

import android.util.Log
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.AutoReplyType
import com.example.bingwahybrid.domain.enums.ProcessingMode
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.settings.repository.SettingsRepository
import com.example.bingwahybrid.domain.ussd.repository.UssdSessionManager
import com.example.bingwahybrid.domain.ussd.repository.UssdStepsRepository
import com.example.bingwahybrid.domain.transactions.usecases.UpdateTransactionUseCase
import javax.inject.Inject

private const val TAG = "TimeoutHandler"

class TimeoutHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val settingsRepository: SettingsRepository,
    private val ussdStepsRepository: UssdStepsRepository,
    private val ussdSessionManager: UssdSessionManager,
) : TransactionHandler {
    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        val updated = context.transaction.copy(
            status = TransactionStatus.FAILED,
            responseMessage = "Failed: Transaction timed out"
        )

        updateTransactionUseCase(updated)

        when (settingsRepository.processingMode.value) {
            ProcessingMode.ADVANCED -> {
                ussdStepsRepository.clearSteps()
                ussdSessionManager.resetSession()
            }

            else -> {}
        }

        return context.copy(
            transaction = updated,
            autoReplyType = AutoReplyType.FAILED
        )
    }
}
