package com.onebingwa.app.transactions.engine.pipeline

import com.onebingwa.app.transactions.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.transactions.engine.pipeline.handlers.BranchingHandler
import com.onebingwa.app.transactions.engine.pipeline.handlers.PreDialHandler
import com.onebingwa.app.transactions.engine.pipeline.handlers.TransactionStatusClassifier
import com.onebingwa.app.transactions.engine.pipeline.handlers.UssdDialingHandler
import com.onebingwa.app.domain.enums.TransactionType
import com.onebingwa.app.transactions.domain.model.Transaction
import com.onebingwa.app.transactions.domain.model.TransactionContext
import javax.inject.Inject

class TransactionPipeline @Inject constructor(
    preDialHandler: PreDialHandler,
    ussdDialingHandler: UssdDialingHandler,
    transactionStatusClassifier: TransactionStatusClassifier,
    branchingHandler: BranchingHandler
) {
    private val pipeline: HandlerChain = PipelineBuilder()
        .addSequential(preDialHandler)
        .addSequential(ussdDialingHandler)
        .addSequential(transactionStatusClassifier)
        .addSequential(branchingHandler)
        .build()

    suspend fun execute(transaction: Transaction): TransactionContext? {
        val isDryRun = transaction.type == TransactionType.DRY_RUN
        return pipeline.proceed(
            TransactionContext(
                transaction = transaction,
                isDryRun = isDryRun,
            ),
        )
    }
}

private class PipelineBuilder {
    private val sequentialHandlers = mutableListOf<TransactionHandler>()
    private val parallelHandlers = mutableListOf<TransactionHandler>()

    fun addSequential(handler: TransactionHandler): PipelineBuilder {
        sequentialHandlers += handler
        return this
    }

    fun addParallel(handler: TransactionHandler): PipelineBuilder {
        parallelHandlers += handler
        return this
    }

    fun build(): HandlerChain {
        return HandlerChain(
            sequentialHandlers = sequentialHandlers,
            parallelHandlers = parallelHandlers
        )
    }
}