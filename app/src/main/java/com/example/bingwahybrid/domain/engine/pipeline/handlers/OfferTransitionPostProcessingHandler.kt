package com.example.bingwahybrid.domain.engine.pipeline.handlers

import androidx.work.WorkManager
import com.example.bingwahybrid.domain.engine.DialUssdUseCase
import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.Transaction
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.offers.repository.OfferRepository
import com.example.bingwahybrid.domain.offers.workflows.repository.OfferTransitionRuleRepository
import com.example.bingwahybrid.domain.repository.TransactionRepository
import com.example.bingwahybrid.domain.usecase.CreateTransactionUseCase
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import android.content.Context
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject

private const val TAG = "OfferTransitionPP"

class OfferTransitionPostProcessingHandler @Inject constructor(
    private val offerTransitionRuleRepository: OfferTransitionRuleRepository,
    private val offerRepository: OfferRepository,
    private val transactionRepository: TransactionRepository,
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val dialUssdUseCase: DialUssdUseCase,
    @param:ApplicationContext private val appContext: Context,
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        @Suppress("UNUSED_PARAMETER") chain: HandlerChain,
    ): TransactionContext? {
        val txId = context.transaction.id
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

            val rules = offerTransitionRuleRepository.getNextRules(sourceOffer.id, snapshot.status)
            if (rules.isEmpty()) {
                Log.d(
                    TAG,
                    "skip: no transition rules for offerId=${sourceOffer.id} status=${snapshot.status}",
                )
                return context
            }

            val resolved = buildList {
                for (rule in rules) {
                    val next = offerRepository.getOfferById(rule.nextOfferId) ?: continue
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

            val originalMpesaCode = snapshot.mpesaCode
            WorkManager.getInstance(appContext).cancelAllWorkByTag(snapshot.id.toString())
            transactionRepository.ongoingTransactions.remove(snapshot.id)

            val firstOffer = resolved.first().second
            transactionRepository.updateTransactionOffer(snapshot.id, firstOffer.id)
            Log.d(
                TAG,
                "updated transaction $txId to nextOfferId=${firstOffer.id}, scheduling dial",
            )

            val afterOfferUpdate = transactionRepository.getTransactionById(snapshot.id) ?: run {
                Log.w(TAG, "abort: transaction $txId missing after updateTransactionOffer")
                return context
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
                return context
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
        } catch (e: Exception) {
            Log.e(TAG, "error processing offer transition for transactionId=$txId", e)
        }
        return context
    }

    private fun mpesaMessageForChild(parentMessage: String, originalMpesaCode: String?): String {
        if (originalMpesaCode.isNullOrBlank()) return parentMessage
        if (parentMessage.contains(originalMpesaCode)) return parentMessage
        return "${parentMessage.trimEnd()} M-Pesa:$originalMpesaCode".trim()
    }
}
