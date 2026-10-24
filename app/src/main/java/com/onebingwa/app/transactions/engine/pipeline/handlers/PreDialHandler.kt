package com.onebingwa.app.transactions.engine.pipeline.handlers

import android.util.Log
import com.onebingwa.app.offers.domain.enums.InputKey
import com.onebingwa.app.offers.domain.enums.InputMode
import com.onebingwa.app.offers.domain.enums.StepType
import com.onebingwa.app.offers.domain.model.OfferStep
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.enums.ProcessingMode
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.application.ports.outbound.ActiveJobLeasePort
import com.onebingwa.app.transactions.application.ports.outbound.LostLeaseAbandonPort
import com.onebingwa.app.transactions.application.ports.outbound.StaleAssignmentException
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.settings.domain.repository.SettingsRepository
import com.onebingwa.app.transactions.ussd.domain.repository.OfferSession
import com.onebingwa.app.transactions.ussd.domain.repository.UssdSessionManager
import com.onebingwa.app.transactions.domain.guards.TransactionStatusTransitionPolicy
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import javax.inject.Inject

private const val TAG = "PreDialHandler"

class PreDialHandler @Inject constructor(
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val transitionPolicy: TransactionStatusTransitionPolicy,
    private val ussdSessionManager: UssdSessionManager,
    private val offerSession: OfferSession,
    private val settingsRepository: SettingsRepository,
    private val activeJobLease: ActiveJobLeasePort,
    private val abandonLostLease: LostLeaseAbandonPort,
) : TransactionHandler {
    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain,
    ): TransactionContext? {
        if (!transitionPolicy.isTransitionAllowed(
                transaction = context.transaction,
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

        // Lease is commandId + fencingToken; renew when the queued job is about to run.
        renewLeaseOrAbandon(context)?.let { return it }

        val ussdCode = context.transaction.offer?.ussdCode.orEmpty()
        val offer = context.transaction.offer
        val isAdvancedMode = settingsRepository.processingMode.value == ProcessingMode.ADVANCED

        ussdSessionManager.resetSession()
        ussdSessionManager.setCurrentTransaction(context.transaction)

        val stepsToEnter = offerSession.stepsToEnter(
            if (context.isDryRun) emptyList() else offer?.steps.orEmpty(),
        )
        logOfferStepsToEnter(context.transaction, stepsToEnter)

        when {
            context.isDryRun -> {
                // Consume in-memory steps armed by OffersPort.dryRun.
                offerSession.start(emptyList())
                if (!offerSession.isActive() && !offerSession.isDryRun()) {
                    // Arming was lost; fail fast so UI is not stuck loading.
                    val failed = context.transaction.copy(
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

            offer != null && isAdvancedMode -> {
                if (offer.steps.isNotEmpty()) {
                    offerSession.start(offer.steps)
                } else {
                    offerSession.clear()
                }
            }

            else -> offerSession.clear()
        }

        val updatedTransaction = context.transaction.copy(
            status = TransactionStatus.PROCESSING
        )

        // Live-only dry runs have no DB row; updateTransactionFields patches live and no-ops Room.
        updateTransactionUseCase(updatedTransaction, persistResponse = false)

        return context.copy(
            transaction = updatedTransaction,
            ussdCode = ussdCode
        )
    }

    private suspend fun renewLeaseOrAbandon(context: TransactionContext): TransactionContext? {
        val lease = activeJobLease.leaseFor(context.transaction.id) ?: return null
        return try {
            activeJobLease.renewActive()
            null
        } catch (e: StaleAssignmentException) {
            Log.w(TAG, "Lease renew lost before dial commandId=${lease.commandId}", e)
            abandonLostLease.abandon(lease.commandId)
            context.copy(
                stopPipeline = true,
                stopReason = LostLeaseAbandonPort.MESSAGE,
            )
        } catch (e: Exception) {
            Log.w(TAG, "Lease renew failed before dial commandId=${lease.commandId}", e)
            abandonLostLease.abandon(lease.commandId)
            context.copy(
                stopPipeline = true,
                stopReason = LostLeaseAbandonPort.MESSAGE,
            )
        }
    }

    private fun logOfferStepsToEnter(transaction: Transaction, steps: List<OfferStep>) {
        val phone = transaction.customer?.phone
        Log.i(
            TAG,
            "Offer steps to enter (${steps.size}) before transaction=${transaction.id} " +
                "offer=${transaction.offer?.code} type=${transaction.type}",
        )
        steps.forEachIndexed { index, step ->
            Log.i(TAG, "  [$index] ${describeStepToEnter(step, phone)}")
        }
    }

    private fun describeStepToEnter(step: OfferStep, customerPhone: String?): String {
        val action = when (step.type) {
            StepType.SELECT -> "select=\"${step.pattern.orEmpty()}\""
            StepType.INPUT -> "enter=\"${inputToEnter(step, customerPhone)}\""
        }
        return "$action type=${step.type} pattern=${step.pattern} " +
            "inputMode=${step.inputMode} inputKey=${step.inputKey} " +
            "inputValue=${step.inputValue} tags=${step.tags}"
    }

    private fun inputToEnter(step: OfferStep, customerPhone: String?): String =
        when (step.inputMode) {
            InputMode.STATIC -> step.inputValue.orEmpty()
            InputMode.DYNAMIC -> when (step.inputKey) {
                InputKey.BH -> customerPhone.orEmpty()
                else -> ""
            }
            null -> ""
        }
}
