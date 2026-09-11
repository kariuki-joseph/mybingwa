package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.transactions.engine.FormatUssdUseCase
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.offers.domain.port.outbound.OfferVerificationPort
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import javax.inject.Inject

class PreDialHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val transitionPolicy: TransactionStatusTransitionPolicy,
    private val formatUssdUseCase: FormatUssdUseCase,
    private val ussdSessionManager: UssdSessionManager,
    private val offerVerificationRepository: OfferVerificationPort,
    private val offerSession: OfferSession,
    private val settingsRepository: SettingsRepository
) : TransactionHandler {
    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain,
    ): TransactionContext? {

        if (!transitionPolicy.isTransitionAllowed(
                transactionId = context.transaction.id,
                offerId = context.transaction.offer?.id,
                targetStatus = TransactionStatus.PROCESSING,
            )
        ) {
            ongoingTransactionsRepository.remove(context.transaction.id)

            return context.copy(
                transaction = context.transaction.copy(
                    status = TransactionStatus.FAILED,
                    responseMessage = TransactionStatusTransitionPolicy.ABORT_MESSAGE,
                ),
                stopPipeline = true,
                stopReason = TransactionStatusTransitionPolicy.ABORT_MESSAGE,
            )
        }

        val ussdCode = context.transaction.let {
            formatUssdUseCase(
                it.offer?.ussdCode ?: "",
                it.customer.phone,
                it.amount
            )
        }

        val updatedTransaction = context.transaction.copy(
            status = TransactionStatus.PROCESSING
        )

        ussdSessionManager.resetSession()
        ussdSessionManager.setCurrentTransaction(context.transaction)

        // Live-only dry runs have no DB row; updateTransactionFields patches live and no-ops Room.
        updateTransactionUseCase(updatedTransaction, persistResponse = false)

        val offer = context.transaction.offer
        val isAdvancedMode = settingsRepository.processingMode.value == ProcessingMode.ADVANCED

        when {
            context.isDryRun -> {
                // Consume in-memory steps armed by OffersPort.dryRun.
                offerSession.start(emptyList())
                if (!offerSession.isActive() && !offerSession.isDryRun()) {
                    // Arming was lost; fail fast so UI is not stuck loading.
                    val failed = updatedTransaction.copy(
                        status = TransactionStatus.FAILED,
                        responseMessage = "Dry run steps were not armed. Please try again.",
                    )
                    updateTransactionUseCase(failed, persistResponse = true)
                    return context.copy(
                        transaction = failed,
                        ussdCode = ussdCode,
                        stopPipeline = true,
                        stopReason = failed.responseMessage,
                    )
                }
            }

            offer != null && offer.isVerified && isAdvancedMode -> {
                val verificationInfo = offerVerificationRepository.findByOfferId(offer.id)
                verificationInfo?.let { offerSession.start(it.steps) }
                    ?: offerSession.clear()
            }

            else -> offerSession.clear()
        }

        return context.copy(
            transaction = updatedTransaction,
            ussdCode = ussdCode
        )
    }
}
