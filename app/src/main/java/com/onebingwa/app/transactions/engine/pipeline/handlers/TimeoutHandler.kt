package com.onebingwa.app.transactions.engine.pipeline.handlers

import android.util.Log
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.ussd.domain.repository.UssdStepsRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import com.onebingwa.app.transactions.engine.utils.TransactionFailureMessages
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
            responseMessage = TransactionFailureMessages.TIMED_OUT,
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

        return context.copy(transaction = updated)
    }
}
