package com.onebingwa.app.transactions.engine.pipeline.handlers

import com.onebingwa.app.transactions.engine.pipeline.TransactionHandler
import com.onebingwa.app.transactions.engine.pipeline.chains.AlreadyRecommendedChain
import com.onebingwa.app.transactions.engine.pipeline.chains.ExternalRetryChain
import com.onebingwa.app.transactions.engine.pipeline.chains.FailureChain
import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.engine.pipeline.chains.InternalRetryChain
import com.onebingwa.app.transactions.engine.pipeline.chains.SuccessChain
import com.onebingwa.app.domain.enums.TransactionStatus
import com.onebingwa.app.transactions.domain.model.TransactionContext
import javax.inject.Inject

private const val TAG = "BranchingHandler"

class BranchingHandler @Inject constructor(
    private val successChain: SuccessChain,
    private val failureChain: FailureChain,
    private val internalRetryChain: InternalRetryChain,
    private val externalRetryChain: ExternalRetryChain,
    private val alreadyRecommendedChain: AlreadyRecommendedChain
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
                // Dry runs must never retry/reschedule — persist terminal status via FailureChain.
                if (context.isDryRun) {
                    return failureChain.proceed(context)
                }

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
                if (context.isDryRun) {
                    return failureChain.proceed(context)
                }
                alreadyRecommendedChain.proceed(context)
            }

            TransactionStatus.PENDING_AWAITING_COMMISSION -> {
                successChain.proceed(context)
            }

            else -> {
                chain.proceed(context)
            }
        }
    }
}
