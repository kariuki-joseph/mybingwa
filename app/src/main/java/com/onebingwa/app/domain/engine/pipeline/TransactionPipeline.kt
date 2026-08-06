package com.onebingwa.app.domain.engine.pipeline

import com.onebingwa.app.domain.engine.pipeline.chains.HandlerChain
import com.onebingwa.app.domain.engine.pipeline.handlers.BranchingHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.PreDialHandler
import com.onebingwa.app.domain.engine.pipeline.handlers.TransactionStatusClassifier
import com.onebingwa.app.domain.engine.pipeline.handlers.UssdDialingHandler
import com.onebingwa.app.domain.model.Transaction
import com.onebingwa.app.domain.model.TransactionContext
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
        return pipeline.proceed(TransactionContext(transaction))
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