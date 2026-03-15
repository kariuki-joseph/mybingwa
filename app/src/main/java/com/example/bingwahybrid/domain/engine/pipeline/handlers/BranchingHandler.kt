package com.example.bingwahybrid.domain.engine.pipeline.handlers

import com.example.bingwahybrid.domain.engine.pipeline.TransactionHandler
import com.example.bingwahybrid.domain.engine.pipeline.chains.AlreadyRecommendedChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.ExternalRetryChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.FailureChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.HandlerChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.InternalRetryChain
import com.example.bingwahybrid.domain.engine.pipeline.chains.SuccessChain
import com.example.bingwahybrid.domain.enums.TransactionStatus
import com.example.bingwahybrid.domain.model.TransactionContext
import com.example.bingwahybrid.domain.usecase.UpdateTransactionUseCase
import javax.inject.Inject

private const val TAG = "BranchingHandler"

class BranchingHandler @Inject constructor(
    private val successChain: SuccessChain,
    private val failureChain: FailureChain,
    private val internalRetryChain: InternalRetryChain,
    private val externalRetryChain: ExternalRetryChain,
    private val alreadyRecommendedChain: AlreadyRecommendedChain,
    private val updateTransactionUseCase: UpdateTransactionUseCase
) : TransactionHandler {

    override suspend fun handle(
        context: TransactionContext,
        chain: HandlerChain
    ): TransactionContext? {
        return when (context.transaction.status) {
            TransactionStatus.SUCCESS -> {
                successChain.proceed(context)
            }

            TransactionStatus.FAILED -> {
                var result = internalRetryChain.proceed(context)
                if (result == null || result.stopPipeline) {
                    return result
                }

                result = externalRetryChain.proceed(result)
                if (result == null || result.stopPipeline) {
                    return result
                }

                failureChain.proceed(result)
            }

            TransactionStatus.FAILED_ALREADY_RECOMMENDED -> {
                alreadyRecommendedChain.proceed(context)
            }

            TransactionStatus.PENDING_AWAITING_COMMISSION -> {
                updateTransactionUseCase(context.transaction)
                context.copy(stopPipeline = true)
            }

            else -> {
                chain.proceed(context)
            }
        }
    }
}
