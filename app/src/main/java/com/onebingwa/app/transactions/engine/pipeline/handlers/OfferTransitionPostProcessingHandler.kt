package com.onebingwa.app.transactions.engine.pipeline.handlers

import androidx.work.WorkManager
import com.onebingwa.app.transactions.engine.DialUssdUseCase
import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.engagebot.domain.usecase.StartEngageBotForTransactionUseCase
import com.onebingwa.app.featureflags.domain.FeatureFlags
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionContext
import com.onebingwa.app.offers.domain.model.Offer
import com.onebingwa.app.offers.domain.port.outbound.OfferStorePort
import com.onebingwa.app.offers.domain.model.OfferTransitionRule
import com.onebingwa.app.offers.domain.port.outbound.OfferTransitionRulePort
import com.onebingwa.app.offers.domain.workflows.requiredTopUpAmount
import com.onebingwa.app.offers.domain.workflows.selectTopUpCandidate
import com.onebingwa.app.offers.domain.workflows.sortedForTransitionExecution
import com.onebingwa.app.offers.domain.workflows.withoutTopUpRules
import com.onebingwa.app.transactions.domain.repository.OngoingTransactionsRepository
import com.onebingwa.app.transactions.domain.repository.TransactionRepository
import com.onebingwa.app.transactions.domain.usecases.CreateTransactionUseCase
import com.onebingwa.app.transactions.domain.usecases.UpdateTransactionUseCase
import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OfferTransitionPP"

class OfferTransitionPostProcessingHandler @Inject constructor(
    private val offerTransitionRuleRepository: OfferTransitionRulePort,
    private val offerRepository: OfferStorePort,
    private val transactionRepository: TransactionRepository,
    private val ongoingTransactionsRepository: OngoingTransactionsRepository,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    private val startEngageBotForTransactionUseCase: StartEngageBotForTransactionUseCase,
    private val featureFlags: FeatureFlags,
    @param:ApplicationContext private val appContext: Context,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        @Suppress("UNUSED_PARAMETER") chain: HandlerChain,
    ): TransactionContext? {
        val txId = context.transaction.id
        if (context.isDryRun || context.transaction.type == TransactionType.AIRTIME_BALANCE_CHECK) {
            return context
        }
        try {
            Log.d(TAG, "handle start transactionId=$txId")
            val snapshot = transactionRepository.getTransactionById(txId)
            if (snapshot == null) {
                Log.d(TAG, "skip: no transaction in DB for id=$txId")
                return context
            }
            val sourceOffer = snapshot.offer
            if (sourceOffer == null) {
                Log.d(TAG, "skip: transaction $txId has no offer")
                return context
            }

            val rules = offerTransitionRuleRepository
                .getNextRules(sourceOffer.id, snapshot.status, sourceOffer.namespace)
                .sortedForTransitionExecution()
            if (rules.isEmpty()) {
                Log.d(
                    TAG,
                    "skip: no transition rules for offerId=${sourceOffer.id} status=${snapshot.status}",
                )
                return context
            }

            val resolved = buildList {
                for (rule in rules) {
                    val next = offerRepository.getOffer(sourceOffer.namespace, rule.nextOfferId)
                        ?: offerRepository.getOfferById(rule.nextOfferId, sourceOffer.namespace)
                        ?: continue
                    add(rule to next)
                }
            }

            if (resolved.isEmpty()) {
                Log.d(
                    TAG,
                    "skip: ${rules.size} rule(s) from DB but no resolvable next offers (transactionId=$txId)",
                )
                return context
            }

            Log.d(
                TAG,
                "processing transactionId=$txId sourceOfferId=${sourceOffer.id} status=${snapshot.status} " +
                    "rules=${rules.size} resolved=${resolved.size} mpesaCode=${snapshot.mpesaCode}",
            )

            val autoTopUpEnabled = featureFlags.isAutoTopUpEnabled.first()
            val dialableRules = if (autoTopUpEnabled) {
                val topUpCandidate = resolved.selectTopUpCandidate(sourceOffer)
                if (topUpCandidate != null) {
                    val started = tryStartTopUpEngageBot(
                        snapshot = snapshot,
                        rule = topUpCandidate.first,
                        nextOffer = topUpCandidate.second,
                    )
                    if (started) {
                        Log.d(TAG, "started top-up EngageBot for transactionId=$txId")
                        return context
                    }
                    Log.d(
                        TAG,
                        "top-up EngageBot not started for transactionId=$txId; continuing with non-top-up rules",
                    )
                }

                resolved.withoutTopUpRules(sourceOffer)
            } else {
                Log.d(TAG, "auto-topup disabled; dialing alternative offers directly (transactionId=$txId)")
                resolved
            }

            if (dialableRules.isEmpty()) {
                Log.d(TAG, "skip: only top-up rules matched and EngageBot did not start (transactionId=$txId)")
                return context
            }

            processDialableTransitions(
                snapshot = snapshot,
                resolved = dialableRules,
            )
        } catch (e: Exception) {
            Log.e(TAG, "error processing offer transition for transactionId=$txId", e)
        }
        return context
    }

    private suspend fun tryStartTopUpEngageBot(
        snapshot: Transaction,
        rule: OfferTransitionRule,
        nextOffer: Offer,
    ): Boolean {
        val topUpAmount = requiredTopUpAmount(snapshot.amount, nextOffer)
        if (topUpAmount <= 0) {
            return false
        }

        val originalMpesaCode = snapshot.mpesaCode
        WorkManager.getInstance(appContext).cancelAllWorkByTag(snapshot.id.toString())
        ongoingTransactionsRepository.remove(snapshot.id)

        transactionRepository.swapOffer(snapshot.id, nextOffer.id)
        val afterOfferUpdate = transactionRepository.getTransactionById(snapshot.id) ?: return false

        val engageTransaction = afterOfferUpdate.copy(
            status = TransactionStatus.ENGAGE_BOT_ACTIVE,
            responseMessage = "EngageBot activated. Waiting for customer to top up Ksh.$topUpAmount for ${nextOffer.name}",
        )
        updateTransactionUseCase(engageTransaction)

        val sessionStarted = startEngageBotForTransactionUseCase.startTopUpSession(
            transaction = engageTransaction,
            engageMessage = rule.topUpMessage,
        )
        if (!sessionStarted) {
            updateTransactionUseCase(
                afterOfferUpdate.copy(
                    status = snapshot.status,
                    responseMessage = snapshot.responseMessage,
                ),
            )
            return false
        }

        Log.d(
            TAG,
            "top-up EngageBot session started transactionId=${snapshot.id} " +
                "nextOfferId=${nextOffer.id} topUpAmount=$topUpAmount mpesaCode=$originalMpesaCode",
        )
        return true
    }

    private suspend fun processDialableTransitions(
        snapshot: Transaction,
        resolved: List<Pair<OfferTransitionRule, Offer>>,
    ) {
        val txId = snapshot.id
        val originalMpesaCode = snapshot.mpesaCode
        WorkManager.getInstance(appContext).cancelAllWorkByTag(snapshot.id.toString())
        ongoingTransactionsRepository.remove(snapshot.id)

        val firstOffer = resolved.first().second
        transactionRepository.swapOffer(snapshot.id, firstOffer.id)
        Log.d(
            TAG,
            "updated transaction $txId to nextOfferId=${firstOffer.id}, scheduling dial",
        )

        val afterOfferUpdate = transactionRepository.getTransactionById(snapshot.id) ?: run {
            Log.w(TAG, "abort: transaction $txId missing after updateTransactionOffer")
            return
        }
        val toDialFirst = afterOfferUpdate.copy(
            status = TransactionStatus.SCHEDULED,
            internalRetries = 0,
            externalRetries = 0,
        )
        updateTransactionUseCase(toDialFirst)
        dialUssdUseCase(toDialFirst)

        if (resolved.size <= 1) {
            Log.d(TAG, "done: single rule path for transactionId=$txId")
            return
        }

        val template = afterOfferUpdate.copy(offer = firstOffer)
        Log.d(
            TAG,
            "creating ${resolved.size - 1} extra transaction(s) for multi-rule match parent=$txId",
        )
        for (i in 1 until resolved.size) {
            val nextOffer = resolved[i].second
            val child = Transaction(
                id = UUID.randomUUID(),
                mpesaCode = null,
                amount = template.amount,
                time = System.currentTimeMillis(),
                mpesaMessage = mpesaMessageForChild(template.mpesaMessage, originalMpesaCode),
                responseMessage = "",
                status = TransactionStatus.SCHEDULED,
                customer = template.customer,
                offer = nextOffer,
                recommendedSimForDialing = template.recommendedSimForDialing,
                type = template.type,
                internalRetries = 0,
                externalRetries = 0,
            )
            createTransactionUseCase(child)
            Log.d(
                TAG,
                "created child transactionId=${child.id} nextOfferId=${nextOffer.id} (no mpesaCode), dialing",
            )
            dialUssdUseCase(child)
        }
        Log.d(TAG, "done: multi-rule path for transactionId=$txId")
    }

    private fun mpesaMessageForChild(parentMessage: String, originalMpesaCode: String?): String {
        if (originalMpesaCode.isNullOrBlank()) return parentMessage
        if (parentMessage.contains(originalMpesaCode)) return parentMessage
        return "${parentMessage.trimEnd()} M-Pesa:$originalMpesaCode".trim()
    }
}
