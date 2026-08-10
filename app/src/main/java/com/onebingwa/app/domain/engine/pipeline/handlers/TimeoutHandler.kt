package com.onebingwa.app.domain.engine.pipeline.handlers

import android.util.Log
import com.onebingwa.app.domain.engine.pipeline.TransactionHandler
import com.onebingwa.app.domain.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.AutoReplyType
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.model.TransactionContext
import com.onebingwa.app.domain.settings.repository.SettingsRepository
import com.onebingwa.app.domain.ussd.repository.OfferSession
import com.onebingwa.app.domain.ussd.repository.UssdSessionManager
import com.onebingwa.app.domain.ussd.repository.UssdStepsRepository
import com.onebingwa.app.domain.transactions.usecases.UpdateTransactionUseCase
import javax.inject.Inject

private const val TAG = "TimeoutHandler"

class TimeoutHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val settingsRepository: SettingsRepository,
    private val ussdStepsRepository: UssdStepsRepository,
    private val ussdSessionManager: UssdSessionManager,
    private val offerSession: OfferSession,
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
                offerSession.clear()
            }

            else -> {}
        }

        return context.copy(
            transaction = updated,
            autoReplyType = AutoReplyType.FAILED
        )
    }
}
